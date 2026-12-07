package com.example

import android.content.Context
import androidx.sqlite.db.SupportSQLiteDatabase
import androidx.sqlite.db.SupportSQLiteOpenHelper
import androidx.sqlite.db.framework.FrameworkSQLiteOpenHelperFactory
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.SpaDatabase
import com.example.data.local.entity.toDomain
import com.example.data.local.entity.toEntity
import com.sun.net.httpserver.HttpServer
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import org.json.JSONObject
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import android.os.Looper
import java.net.InetSocketAddress
import java.util.concurrent.atomic.AtomicReference

/**
 * Black-box acceptance & regression tests for Milestone 3:
 * - Security hardening (no hardcoded Gemini key, no "1234"/"247208" tenant PIN backdoors, Root Admin preserved)
 * - Portal/AI sync URL order, post-login sync, empty-key clearing & HTTP 400 error classification
 * - R1.1 Accessibility preferences (FontScaleMode, ContrastThemeMode, audioHapticFeedbackEnabled)
 * - R1.2 Sổ Spa v1.5.0 features (0.5 quantity, Long promo pricing, Room MIGRATION_2_3, countdown timer, UTF-8 BOM CSV export)
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class SoSpaUpgradeAndAccessibilityTest {

    private lateinit var context: Context
    private lateinit var store: SpaStore
    private var server: HttpServer? = null

    @Before
    fun setUp() {
        context = ApplicationProvider.getApplicationContext()
        context.getSharedPreferences(SpaStore.PREFS_NAME, Context.MODE_PRIVATE).edit().clear().commit()
        store = SpaStore(context)
    }

    @After
    fun tearDown() {
        runCatching { shadowOf(Looper.getMainLooper()).idle() }
        runCatching { server?.stop(0) }
        server = null
        context.deleteDatabase("test_migration_2_3.db")
    }

    // -------------------------------------------------------------------------
    // 1. Security Hardening
    // -------------------------------------------------------------------------

    @Test
    fun securityHardening_noHardcodedGeminiKeyAndNoTenantPinBackdoors() {
        // Fresh store without user/system/BuildConfig key must return "" (and never placeholder)
        val initialKey = store.layGeminiApiKey()
        assertEquals("Fresh store must not contain a hardcoded fallback Gemini key", "", initialKey)

        // Placeholder values written into prefs must also be ignored
        context.getSharedPreferences(SpaStore.PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString("gemini_api_key", "YOUR_GEMINI_API_KEY")
            .putString("system_gemini_api_key", "REPLACE_WITH_KEY")
            .commit()
        assertEquals("", store.layGeminiApiKey())

        // Root Admin (0397772963 / 247208) offline login MUST remain intact on default tenant
        assertTrue("Root Admin offline login must remain intact", store.login(DEFAULT_ADMIN_PHONE, DEFAULT_ADMIN_PASS))
        assertTrue(store.currentUser.isDev())
        assertTrue(store.currentUser.isAdmin())
        store.logout()

        // Tenant owner & staff must NOT accept "1234" or "247208" backdoor PINs
        assertTrue(
            store.provisionAndLoginTenantOwner(
                tenantId = "spa_sec_check",
                shopName = "Spa Bảo Mật",
                ownerPhone = "0988777666",
                pass = "654321",
                planId = "Gói 1 Tháng",
                daysLeft = 30
            )
        )
        val nv = store.themNhanVien(
            ten = "KTV Lan",
            gt = "Nữ",
            sdt = "0911222333",
            gc = "",
            matKhauKhoiTao = "556677",
            laAdmin = false
        )
        assertNotNull(nv)
        assertNotNull(store.taiKhoans.firstOrNull { it.nvId == nv!!.id })
        store.logout()

        assertFalse("Owner must reject 247208 backdoor", store.login("0988777666", "247208"))
        assertFalse("Owner must reject 1234 backdoor", store.login("0988777666", "1234"))
        assertFalse("Owner must reject empty PIN", store.login("0988777666", ""))
        assertFalse("Staff must reject 1234 backdoor", store.login("0911222333", "1234"))
        assertFalse("Staff must reject 247208 backdoor", store.login("0911222333", "247208"))

        assertTrue("Owner real PIN must succeed", store.login("0988777666", "654321"))
        store.logout()
        assertTrue("Staff real PIN must succeed", store.login("0911222333", "556677"))
        store.logout()
    }

    // -------------------------------------------------------------------------
    // 2. Portal / AI Sync & HTTP 400 Classification
    // -------------------------------------------------------------------------

    @Test
    fun portalBaseUrlsPrioritizeProductionDomainAndExcludeDeadTryCloudflare() {
        context.getSharedPreferences(SpaStore.PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .remove(SpaStore.KEY_CUSTOM_PORTAL_URL)
            .putString("last_server_base_url", "https://dead-tunnel.trycloudflare.com")
            .commit()

        val urls = store.getPortalBaseUrlsForSync()
        assertTrue(urls.isNotEmpty())
        assertEquals("https://hoangdev08.id.vn", urls.first())
        assertFalse("Dead trycloudflare.com URL must never appear", urls.any { it.contains("trycloudflare.com") })
        assertFalse("Hardcoded LAN IP 192.168.1.105 must never appear", urls.any { it.contains("192.168.1.105") })
    }

    private fun waitUntil(timeoutMs: Long = 5000L, condition: () -> Boolean) {
        val deadline = System.currentTimeMillis() + timeoutMs
        while (System.currentTimeMillis() < deadline) {
            shadowOf(Looper.getMainLooper()).idle()
            if (condition()) return
            Thread.sleep(25)
        }
        shadowOf(Looper.getMainLooper()).idle()
    }

    @Test
    fun systemAiSyncCachesKeyAndClearsOnEmptyResponse() {
        val aiPayloadRef = AtomicReference(
            JSONObject().apply {
                put("success", true)
                put("configured", true)
                put("hasKey", true)
                put("apiKey", "AIzaSyMockSyncedKeyForAndroidTest123456")
                put("model", "gemini-2.5-flash")
            }.toString()
        )

        val http = HttpServer.create(InetSocketAddress("127.0.0.1", 0), 0)
        server = http
        http.createContext("/api/system/ai-config/sync") { ex ->
            val bytes = aiPayloadRef.get().toByteArray(Charsets.UTF_8)
            ex.responseHeaders.add("Content-Type", "application/json; charset=UTF-8")
            ex.sendResponseHeaders(200, bytes.size.toLong())
            ex.responseBody.use { it.write(bytes) }
        }
        http.start()
        val port = http.address.port

        context.getSharedPreferences(SpaStore.PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(SpaStore.KEY_CUSTOM_PORTAL_URL, "http://127.0.0.1:$port")
            .commit()

        // login() automatically triggers dongBoGeminiApiKeyTuServer() post-login
        assertTrue(store.login(DEFAULT_ADMIN_PHONE, DEFAULT_ADMIN_PASS))
        waitUntil { store.layGeminiApiKey() == "AIzaSyMockSyncedKeyForAndroidTest123456" && store.isGeminiConnected }

        assertEquals("AIzaSyMockSyncedKeyForAndroidTest123456", store.layGeminiApiKey())
        assertTrue(store.isGeminiConnected)

        // When Dev clears system key, 200 OK with apiKey="" must clear cached system_gemini_api_key
        aiPayloadRef.set(
            JSONObject().apply {
                put("success", true)
                put("configured", false)
                put("hasKey", false)
                put("apiKey", "")
                put("model", "gemini-2.5-flash")
            }.toString()
        )
        val clearedResult = AtomicReference<String?>(null)
        CoroutineScope(Dispatchers.IO).launch {
            clearedResult.set(store.fetchSystemAiConfigFromServer())
        }
        waitUntil { clearedResult.get() != null && !store.isGeminiConnected }

        assertEquals("", clearedResult.get())
        assertEquals("", store.layGeminiApiKey())
        assertFalse(store.isGeminiConnected)
    }

    @Test
    fun geminiHttpErrorClassificationSeparatesInvalidKeyFromInvalidModel() {
        val invalidKeyErr = """
            {"error":{"code":400,"message":"API key not valid. Please pass a valid API key.","status":"INVALID_ARGUMENT","details":[{"reason":"API_KEY_INVALID"}]}}
        """.trimIndent()
        val (k1, msg1) = store.phanLoaiLoiGeminiHttp(400, invalidKeyErr, "gemini-2.5-flash")
        assertEquals("INVALID_KEY", k1)
        assertTrue(msg1.contains("không hợp lệ", ignoreCase = true))

        val (kPerm, _) = store.phanLoaiLoiGeminiHttp(403, """{"error":{"code":403,"message":"Permission denied"}}""", "gemini-2.5-flash")
        assertEquals("INVALID_KEY", kPerm)

        val invalidModelErr = """
            {"error":{"code":400,"message":"models/gemini-3.8-flash is not found for API version v1beta, or is not supported for generateContent.","status":"INVALID_ARGUMENT"}}
        """.trimIndent()
        val (k2, msg2) = store.phanLoaiLoiGeminiHttp(400, invalidModelErr, "gemini-3.8-flash")
        assertEquals("INVALID_MODEL", k2)
        assertTrue(msg2.contains("gemini-3.8-flash"))

        val (k404, _) = store.phanLoaiLoiGeminiHttp(404, """{"error":{"code":404,"message":"Requested entity was not found."}}""", "gemini-3.8-flash")
        assertEquals("INVALID_MODEL", k404)

        val (k429, msg429) = store.phanLoaiLoiGeminiHttp(429, """{"error":{"code":429,"message":"Resource exhausted"}}""", "gemini-2.5-flash")
        assertEquals("QUOTA_EXCEEDED", k429)
        assertTrue(msg429.contains("429"))

        // Verify kiemTraGeminiApiKey delegates HTTP 400 API_KEY_INVALID through phanLoaiLoiGeminiHttp (structured Vietnamese message, no raw JSON)
        assertFalse(msg1.contains("INVALID_ARGUMENT"))
        assertTrue(msg1.contains("HTTP 400"))
        val emptyResult = kotlinx.coroutines.runBlocking { store.kiemTraGeminiApiKey("   ") }
        assertFalse(emptyResult.first)
        assertTrue(emptyResult.second.contains("không được để trống"))
    }

    // -------------------------------------------------------------------------
    // 3. R1.1 Accessibility & Feedback Persistence
    // -------------------------------------------------------------------------

    @Test
    fun accessibilityPreferencesAndFeedbackHelpersPersistAndRunSafely() {
        assertEquals(FontScaleMode.SYSTEM, store.fontScaleMode)
        assertEquals(ContrastThemeMode.DEFAULT, store.contrastThemeMode)
        assertTrue(store.audioHapticFeedbackEnabled)

        store.setFontScaleMode(FontScaleMode.XXLARGE_200)
        store.setContrastThemeMode(ContrastThemeMode.DARK_YELLOW)
        store.setAudioHapticFeedbackEnabled(false)

        assertEquals(2.0f, FontScaleMode.XXLARGE_200.multiplier, 0.001f)
        assertEquals(1.6f, FontScaleMode.XLARGE_160.multiplier, 0.001f)
        assertEquals(1.3f, FontScaleMode.LARGE_130.multiplier, 0.001f)

        val reloaded = SpaStore(context)
        assertEquals(FontScaleMode.XXLARGE_200, reloaded.fontScaleMode)
        assertEquals(ContrastThemeMode.DARK_YELLOW, reloaded.contrastThemeMode)
        assertFalse(reloaded.audioHapticFeedbackEnabled)

        reloaded.setContrastThemeMode(ContrastThemeMode.HIGH_CONTRAST)
        assertEquals(ContrastThemeMode.HIGH_CONTRAST, SpaStore(context).contrastThemeMode)

        // FeedbackHelper must execute safely under Robolectric
        FeedbackHelper.playSuccessConfirmFeedback(context, enabled = true)
        FeedbackHelper.playWarningDoubleFeedback(context, enabled = true)
        FeedbackHelper.playExpiredAlertFeedback(context, enabled = true)
        FeedbackHelper.playSuccessConfirmFeedback(context, enabled = false)
    }

    // -------------------------------------------------------------------------
    // 4. R1.2 Sổ Spa v1.5.0 Operational Features
    // -------------------------------------------------------------------------

    @Test
    fun fractionalQuantitiesPromotionsAndBackupRoundTrip() {
        assertTrue(store.login(DEFAULT_ADMIN_PHONE, DEFAULT_ADMIN_PASS))
        val nv = store.themNhanVien(ten = "KTV Minh", gt = "Nam", sdt = "0903334444", gc = "")!!
        val dv1 = store.luuDichVu(
            id = null,
            ten = "Xoa bóp cổ vai gáy",
            phut = 60,
            gia = 200_000L,
            moTa = "",
            chietKhauVnd = 80_000L,
            giamGiaVnd = 40_000L,
            khuyenMaiMoTa = "Giảm 40k giờ vàng"
        )!!
        assertEquals(160_000L, dv1.giaSauKhuyenMai())
        assertEquals("Giảm 40k giờ vàng", dv1.khuyenMaiMoTa)

        // Discount cannot exceed base price
        val clampedDv = DV(id = "x", ten = "Test", phut = 30, gia = 100_000L, chietKhauVnd = 30_000L, giamGiaVnd = 150_000L)
        assertEquals(0L, clampedDv.giaSauKhuyenMai())

        // 0.5-step quantity: 0.5 * 160,000 = 80,000đ; 0.5 * 60m = 30m; 0.5 * 80,000 = 40,000đ commission
        val ve = store.moVeMoi(
            nvId = nv.id,
            selectedDvIds = listOf(dv1.id),
            tgbd = "10:00",
            khTen = "Chị Hoa",
            khSdt = "0907778888",
            dvSoLuong = mapOf(dv1.id to 0.5)
        )!!
        assertEquals(80_000L, ve.thu)
        assertEquals(30, store.tinhThoiLuongPhut(ve.dvIds, ve.dvSoLuong))
        assertEquals("Xoa bóp cổ vai gáy (x0.5)", store.tenDichVuCuaVe(ve))
        assertNotNull(ve.henGioKetThucMs)

        // Confirm ticket and verify proportional commission (40,000đ)
        store.hoanThanhVe(luotId = ve.id, tgktInput = "10:30", thucThu = 80_000L, luuKhach = false)
        store.xacNhanChotVe(luotId = ve.id, luuKhach = false)
        val closed = store.luots.first { it.id == ve.id }
        assertEquals(40_000L, closed.hoaHongChot)

        // JSON backup export & restore preserves new fields
        val backupJson = store.buildBackupJsonObject().toString()
        val freshStore = SpaStore(context)
        freshStore.parseDataFromJson(backupJson)

        val restoredDv = freshStore.dvs.first { it.id == dv1.id }
        assertEquals(40_000L, restoredDv.giamGiaVnd)
        assertEquals("Giảm 40k giờ vàng", restoredDv.khuyenMaiMoTa)

        val restoredVe = freshStore.luots.first { it.id == ve.id }
        assertEquals(0.5, restoredVe.dvSoLuong[dv1.id] ?: 0.0, 0.001)
        assertEquals(ve.henGioKetThucMs, restoredVe.henGioKetThucMs)

        // Gate 2 regression: effectiveServiceQuantities clamps explicit 0.0 to 0.5
        val clampedQtyMap = store.effectiveServiceQuantities(listOf(dv1.id), mapOf(dv1.id to 0.0))
        assertEquals(0.5, clampedQtyMap[dv1.id] ?: 0.0, 0.001)

        // Gate 2 regression: suaToanBoVeAdmin recalculates thu, hoaHongChot (promo-aware), and henGioKetThucMs when dvSoLuongMoi changes
        val activeVe = store.moVeMoi(
            nvId = nv.id,
            selectedDvIds = listOf(dv1.id),
            tgbd = "13:00",
            khTen = "Chị Mai Admin Edit",
            dvSoLuong = mapOf(dv1.id to 1.0),
            batHenGio = true
        )!!
        val originalEndMs = activeVe.henGioKetThucMs!!
        assertEquals(160_000L, activeVe.thu)

        val edited15 = store.suaToanBoVeAdmin(
            veId = activeVe.id,
            dvIdsMoi = listOf(dv1.id),
            dvSoLuongMoi = mapOf(dv1.id to 1.5)
        )!!
        assertEquals(1.5, edited15.dvSoLuong[dv1.id] ?: 0.0, 0.001)
        assertEquals(240_000L, edited15.thu)
        assertEquals(120_000L, edited15.hoaHongChot)
        assertEquals(originalEndMs + 30L * 60_000L, edited15.henGioKetThucMs)

        val edited05 = store.suaToanBoVeAdmin(
            veId = activeVe.id,
            dvIdsMoi = listOf(dv1.id),
            dvSoLuongMoi = mapOf(dv1.id to 0.5)
        )!!
        assertEquals(0.5, edited05.dvSoLuong[dv1.id] ?: 0.0, 0.001)
        assertEquals(80_000L, edited05.thu)
        assertEquals(40_000L, edited05.hoaHongChot)
        assertEquals(originalEndMs - 30L * 60_000L, edited05.henGioKetThucMs)
    }

    @Test
    fun countdownTimerWarningsExpirationCapAndCancellation() {
        assertTrue(store.login(DEFAULT_ADMIN_PHONE, DEFAULT_ADMIN_PASS))
        store.luots.clear()
        val nv = store.themNhanVien(ten = "KTV Hùng", gt = "Nam", sdt = "0904445555", gc = "")!!
        val dvLong = store.luuDichVu(id = null, ten = "Liệu trình dài", phut = 200, gia = 500_000L, moTa = "", chietKhauVnd = 100_000L)!!

        // Duration cap at 300 minutes (2.0 * 200 = 400 -> clamped to 300)
        assertEquals(300, store.tinhThoiLuongPhut(listOf(dvLong.id), mapOf(dvLong.id to 2.0)))

        val dv60 = store.luuDichVu(id = null, ten = "Gội đầu", phut = 60, gia = 150_000L, moTa = "", chietKhauVnd = 50_000L)!!
        val ve = store.moVeMoi(
            nvId = nv.id,
            selectedDvIds = listOf(dv60.id),
            tgbd = "14:00",
            khTen = "Anh Tuấn",
            dvSoLuong = mapOf(dv60.id to 1.0),
            batHenGio = true
        )!!
        val endMs = ve.henGioKetThucMs!!

        // 1. > 5 min remaining -> no alert
        assertTrue(store.kiemTraCanhBaoHenGio(endMs - 400_000L).isEmpty())

        // 2. <= 5 min remaining -> WARNING_5_MIN emitted once
        val warn1 = store.kiemTraCanhBaoHenGio(endMs - 120_000L)
        assertEquals(1, warn1.size)
        assertEquals(TimerAlertType.WARNING_5_MIN, warn1[0].type)
        assertEquals("Anh Tuấn", warn1[0].khTen)
        assertTrue(store.luots.first { it.id == ve.id }.daCanhBao5Phut)
        assertTrue("5-min warning must not re-fire", store.kiemTraCanhBaoHenGio(endMs - 60_000L).isEmpty())

        // 3. <= 0 remaining -> EXPIRED emitted once
        val exp1 = store.kiemTraCanhBaoHenGio(endMs + 1_000L)
        assertEquals(1, exp1.size)
        assertEquals(TimerAlertType.EXPIRED, exp1[0].type)
        assertTrue(store.luots.first { it.id == ve.id }.daCanhBaoHetGio)
        assertTrue("Expired alert must not re-fire", store.kiemTraCanhBaoHenGio(endMs + 5_000L).isEmpty())

        // 4. Cancelled timer never fires alerts
        val veCancel = store.moVeMoi(nvId = nv.id, selectedDvIds = listOf(dv60.id), tgbd = "15:00", khTen = "Khách Hủy")!!
        val cancelEndMs = veCancel.henGioKetThucMs!!
        store.huyHenGioVe(veCancel.id)
        assertTrue(store.luots.first { it.id == veCancel.id }.henGioDaHuy)
        assertTrue(store.kiemTraCanhBaoHenGio(cancelEndMs + 5_000L).none { it.luotId == veCancel.id })
    }

    @Test
    fun roomMigration2To3PreservesExistingDataAndAddsNewColumns() {
        val dbName = "test_migration_2_3.db"
        val helper = FrameworkSQLiteOpenHelperFactory().create(
            SupportSQLiteOpenHelper.Configuration.builder(context)
                .name(dbName)
                .callback(object : SupportSQLiteOpenHelper.Callback(2) {
                    override fun onCreate(db: SupportSQLiteDatabase) {
                        db.execSQL(
                            """
                            CREATE TABLE IF NOT EXISTS services (
                                id TEXT NOT NULL PRIMARY KEY,
                                tenantId TEXT NOT NULL,
                                ten TEXT NOT NULL,
                                phut INTEGER NOT NULL,
                                gia INTEGER NOT NULL,
                                moTa TEXT NOT NULL,
                                chietKhauVnd INTEGER NOT NULL,
                                isSynced INTEGER NOT NULL,
                                updatedAt INTEGER NOT NULL
                            )
                            """.trimIndent()
                        )
                        db.execSQL(
                            """
                            CREATE TABLE IF NOT EXISTS tickets (
                                id TEXT NOT NULL PRIMARY KEY,
                                tenantId TEXT NOT NULL,
                                khId TEXT NOT NULL,
                                nvId TEXT NOT NULL,
                                dvIds TEXT NOT NULL,
                                dkId TEXT NOT NULL,
                                tgbd TEXT NOT NULL,
                                tgkt TEXT NOT NULL,
                                thu INTEGER NOT NULL,
                                daXacNhan INTEGER NOT NULL,
                                ngay TEXT NOT NULL,
                                dvNgoai TEXT NOT NULL,
                                hoaHongChot INTEGER,
                                phieuChiHoaHongId TEXT NOT NULL,
                                phieuThuVeId TEXT NOT NULL,
                                khTen TEXT NOT NULL,
                                khSdt TEXT NOT NULL,
                                isSynced INTEGER NOT NULL,
                                updatedAt INTEGER NOT NULL
                            )
                            """.trimIndent()
                        )
                        db.execSQL("INSERT INTO services (id, tenantId, ten, phut, gia, moTa, chietKhauVnd, isSynced, updatedAt) VALUES ('dv_old', 't1', 'Massage Cổ Truyền', 60, 200000, '', 70000, 0, 1000)")
                        db.execSQL("INSERT INTO tickets (id, tenantId, khId, nvId, dvIds, dkId, tgbd, tgkt, thu, daXacNhan, ngay, dvNgoai, hoaHongChot, phieuChiHoaHongId, phieuThuVeId, khTen, khSdt, isSynced, updatedAt) VALUES ('ve_old', 't1', 'kh1', 'nv1', '[\"dv_old\"]', '', '09:00', '10:00', 200000, 1, '2026-12-06', '', 70000, '', '', 'Khách Cũ', '0909', 0, 1000)")
                    }

                    override fun onUpgrade(db: SupportSQLiteDatabase, oldVersion: Int, newVersion: Int) {}
                })
                .build()
        )

        val db = helper.writableDatabase
        SpaDatabase.MIGRATION_2_3.migrate(db)

        // Verify new columns exist on services and tickets and old data survived
        db.query("SELECT id, ten, giamGiaVnd, khuyenMaiMoTa FROM services WHERE id = 'dv_old'").use { c ->
            assertTrue(c.moveToFirst())
            assertEquals("Massage Cổ Truyền", c.getString(1))
            assertEquals(0L, c.getLong(2))
            assertEquals("", c.getString(3))
        }
        db.query("SELECT id, khTen, dvSoLuongJson, henGioKetThucMs, daCanhBao5Phut, daCanhBaoHetGio, henGioDaHuy FROM tickets WHERE id = 've_old'").use { c ->
            assertTrue(c.moveToFirst())
            assertEquals("Khách Cũ", c.getString(1))
            assertEquals("{}", c.getString(2))
            assertTrue(c.isNull(3))
            assertEquals(0, c.getInt(4))
            assertEquals(0, c.getInt(5))
            assertEquals(0, c.getInt(6))
        }
        db.close()

        // Verify Domain <-> Entity mappers preserve new v3 fields
        val dv = DV(id = "dv_3", ten = "Body", phut = 60, gia = 300_000L, chietKhauVnd = 90_000L, giamGiaVnd = 50_000L, khuyenMaiMoTa = "Sale 50k")
        assertEquals(dv, dv.toEntity("t1").toDomain())

        val luot = Luot(
            id = "ve_3",
            khId = "kh_3",
            nvId = "nv_3",
            dvIds = listOf("dv_3"),
            tgbd = "10:00",
            dvSoLuong = mapOf("dv_3" to 1.5),
            henGioKetThucMs = 1_700_000_000_000L,
            daCanhBao5Phut = true,
            daCanhBaoHetGio = false,
            henGioDaHuy = false
        )
        val roundTripped = luot.toEntity("t1").toDomain()
        assertEquals(1.5, roundTripped.dvSoLuong["dv_3"] ?: 0.0, 0.001)
        assertEquals(1_700_000_000_000L, roundTripped.henGioKetThucMs)
        assertTrue(roundTripped.daCanhBao5Phut)
        assertFalse(roundTripped.daCanhBaoHetGio)
    }

    @Test
    fun csvReportExportIncludesUtf8BomEscapesRfc4180AndFiltersByPeriod() {
        assertTrue(store.login(DEFAULT_ADMIN_PHONE, DEFAULT_ADMIN_PASS))
        val nv = store.themNhanVien(ten = "KTV An", gt = "Nữ", sdt = "0908889999", gc = "")!!
        val dv = store.luuDichVu(id = null, ten = "Gội, \"Thư giãn\"", phut = 45, gia = 180_000L, moTa = "", chietKhauVnd = 60_000L)!!

        val veToday = store.moVeMoi(nvId = nv.id, selectedDvIds = listOf(dv.id), tgbd = "09:00", thuTuyChinh = 180_000L, khTen = "Chị \"Mai\", VIP")!!
        val idxToday = store.luots.indexOfFirst { it.id == veToday.id }
        store.luots[idxToday] = store.luots[idxToday].copy(ngay = "2026-12-06", tgkt = "09:45", daXacNhan = true, hoaHongChot = 60_000L)

        val veOtherMonth = store.moVeMoi(nvId = nv.id, selectedDvIds = listOf(dv.id), tgbd = "11:00", thuTuyChinh = 180_000L, khTen = "Khách Tháng Trước")!!
        val idxOther = store.luots.indexOfFirst { it.id == veOtherMonth.id }
        store.luots[idxOther] = store.luots[idxOther].copy(ngay = "2026-11-20", tgkt = "11:45", daXacNhan = true, hoaHongChot = 60_000L)

        val csvDay = store.taoNoiDungBaoCaoCsv(BoLocThoiGian.NGAY, "2026-12-06")
        assertTrue("CSV must start with UTF-8 BOM for Excel", csvDay.startsWith("\uFEFF"))
        assertTrue("RFC-4180 escaping must double-quote embedded quotes & commas", csvDay.contains("\"Chị \"\"Mai\"\", VIP\""))
        assertTrue(csvDay.contains("\"Gội, \"\"Thư giãn\"\"\""))
        assertTrue(csvDay.contains("BẢNG LƯƠNG & HOA HỒNG KTV"))
        assertFalse("Day filter must exclude 2026-11-20 ticket", csvDay.contains("Khách Tháng Trước"))

        val csvAll = store.taoNoiDungBaoCaoCsv(BoLocThoiGian.TAT_CA, "2026-12-06")
        assertTrue("TAT_CA filter must include both tickets", csvAll.contains("Khách Tháng Trước"))
    }
}
