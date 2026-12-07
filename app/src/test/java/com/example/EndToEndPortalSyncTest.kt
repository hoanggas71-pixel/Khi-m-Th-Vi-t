package com.example

import android.content.Context
import android.os.Looper
import androidx.test.core.app.ApplicationProvider
import com.sun.net.httpserver.HttpServer
import org.json.JSONObject
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import java.net.InetSocketAddress
import java.util.concurrent.atomic.AtomicReference

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class EndToEndPortalSyncTest {

    private lateinit var context: Context
    private lateinit var server: HttpServer
    private var port: Int = 0
    private val storedBackup = AtomicReference<String?>(null)

    @Before
    fun setUp() {
        context = ApplicationProvider.getApplicationContext()
        context.getSharedPreferences(SpaStore.PREFS_NAME, Context.MODE_PRIVATE).edit().clear().commit()

        server = HttpServer.create(InetSocketAddress("127.0.0.1", 0), 0)
        port = server.address.port

        server.createContext("/api/app-update") { ex ->
            val resp = JSONObject().apply {
                put("success", true)
                put("appUpdate", JSONObject().apply {
                    put("enabled", true)
                    put("version", "4.2.0")
                    put("title", "Đã có bản cập nhật mới v4.2.0")
                    put("message", "Lên website tải bản mới nhất ngay.")
                    put("downloadUrl", "https://hoangdev08.id.vn/KhiemThiViet-CaiDat.apk")
                    put("forceUpdate", false)
                    put("updatedAt", "2026-12-06T06:00:00Z")
                })
            }.toString().toByteArray(Charsets.UTF_8)
            ex.responseHeaders.add("Content-Type", "application/json; charset=UTF-8")
            ex.sendResponseHeaders(200, resp.size.toLong())
            ex.responseBody.use { it.write(resp) }
        }

        server.createContext("/api/tenants/backup") { ex ->
            val bodyText = ex.requestBody.bufferedReader(Charsets.UTF_8).readText()
            val req = JSONObject(bodyText)
            val backupJson = req.optString("backupJson", "")
            storedBackup.set(backupJson)
            val resp = JSONObject().apply {
                put("success", true)
                put("tenantId", req.optString("tenantId"))
                put("updatedAt", "2026-12-06T06:00:00Z")
            }.toString().toByteArray(Charsets.UTF_8)
            ex.responseHeaders.add("Content-Type", "application/json; charset=UTF-8")
            ex.sendResponseHeaders(200, resp.size.toLong())
            ex.responseBody.use { it.write(resp) }
        }

        server.createContext("/api/tenants/backup/download") { ex ->
            val backup = storedBackup.get()
            val resp = if (backup != null) {
                JSONObject().apply {
                    put("success", true)
                    put("backupJson", backup)
                }
            } else {
                JSONObject().apply {
                    put("success", false)
                    put("error", "Not found")
                }
            }.toString().toByteArray(Charsets.UTF_8)
            ex.responseHeaders.add("Content-Type", "application/json; charset=UTF-8")
            ex.sendResponseHeaders(if (backup != null) 200 else 404, resp.size.toLong())
            ex.responseBody.use { it.write(resp) }
        }

        server.start()
    }

    @After
    fun tearDown() {
        runCatching { server.stop(0) }
    }

    private fun waitUntil(timeoutMs: Long = 4000L, condition: () -> Boolean) {
        val deadline = System.currentTimeMillis() + timeoutMs
        while (System.currentTimeMillis() < deadline) {
            shadowOf(Looper.getMainLooper()).idle()
            if (condition()) return
            Thread.sleep(40)
        }
        shadowOf(Looper.getMainLooper()).idle()
    }

    @Test
    fun appReceivesAppUpdateNotificationOverHttpForSpaOwners() {
        context.getSharedPreferences(SpaStore.PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(SpaStore.KEY_CUSTOM_PORTAL_URL, "http://127.0.0.1:$port")
            .commit()

        val store = SpaStore(context)
        store.provisionAndLoginTenantOwner(
            tenantId = "spa_demo_owner",
            shopName = "Spa Minh Anh",
            ownerPhone = "0988123456",
            pass = "654321",
            planId = "Gói 1 Tháng",
            daysLeft = 30
        )

        store.checkAppUpdateFromServer()
        waitUntil { store.appUpdateAvailable }

        assertTrue("Spa owner app must detect enabled update broadcast over HTTP", store.appUpdateAvailable)
        assertEquals("4.2.0", store.appUpdateVersion)
        assertEquals("Đã có bản cập nhật mới v4.2.0", store.appUpdateTitle)
        assertEquals("https://hoangdev08.id.vn/KhiemThiViet-CaiDat.apk", store.appUpdateDownloadUrl)

        store.dismissAppUpdateNotice()
        assertFalse("Dismissing non-forced update hides dialog", store.appUpdateAvailable)
    }

    @Test
    fun appUploadsAndRestoresTenantBackupOverHttpWithoutGoogleSignIn() {
        context.getSharedPreferences(SpaStore.PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(SpaStore.KEY_CUSTOM_PORTAL_URL, "http://127.0.0.1:$port")
            .commit()

        val store = SpaStore(context)
        assertTrue(
            store.provisionAndLoginTenantOwner(
                tenantId = "spa_backup_e2e",
                shopName = "Spa Hoa Sen",
                ownerPhone = "0977555666",
                pass = "789123",
                planId = "Gói 1 Tháng",
                daysLeft = 30
            )
        )

        store.khs.add(KH(id = "kh_e2e_1", ten = "Chị Lan E2E", sdt = "0912345000"))
        store.saveToPrefs()

        var backupOk = false
        store.saoLuuLenServerPortal(silent = false) { ok, _ ->
            backupOk = ok
        }
        waitUntil { backupOk && storedBackup.get() != null }

        assertTrue("Backup upload to server must succeed", backupOk)
        assertTrue("Server must hold customer data", storedBackup.get()!!.contains("Chị Lan E2E"))

        // Simulate data loss on device
        store.khs.clear()
        assertEquals(0, store.khs.size)

        var restoreOk = false
        store.khoiPhucTuServerPortal { ok, _ ->
            restoreOk = ok
        }
        waitUntil { restoreOk }

        assertTrue("Restore from server must succeed", restoreOk)
        assertTrue("Restored store must recover lost customer", store.khs.any { it.ten == "Chị Lan E2E" })
    }
}
