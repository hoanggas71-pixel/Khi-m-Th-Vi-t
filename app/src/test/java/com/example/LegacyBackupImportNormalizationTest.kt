package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class LegacyBackupImportNormalizationTest {

    private lateinit var context: Context
    private lateinit var store: SpaStore

    @Before
    fun setUp() {
        context = ApplicationProvider.getApplicationContext()
        context.getSharedPreferences(SpaStore.PREFS_NAME, Context.MODE_PRIVATE).edit().clear().commit()
        store = SpaStore(context)
    }

    @Test
    fun legacyBackupImportNormalizesConfirmedTicketsAndEpochTimestamps() {
        val sampleJson = """
            {
              "nvs": [
                { "id": "27308987833642", "ten": "Sớm", "gt": "Nam", "sdt": "0901112233", "gc": "" }
              ],
              "dvs": [
                { "id": "379695801677810", "ten": "trị liệu 90 phút", "phut": 90, "gia": 160000, "moTa": "", "ck": 100000 }
              ],
              "gois": [
                { "id": "676158327672947", "ten": "10 bé trị liệu", "dvIds": "379695801677810", "soBuoi": 10, "gia": 1400000 }
              ],
              "khs": [
                { "id": "29276360127006", "ten": "Anh Thắng", "sdt": "0988777666" }
              ],
              "dks": [
                { "id": "13219700524174", "khId": "29276360127006", "goiId": "676158327672947", "ngay": 1790793061831, "daDung": 9, "luotDaDung": "379695801677810:9" }
              ],
              "luots": [
                { "id": "29110273034777", "khId": "-1", "nvId": "27308987833642", "dvIds": "", "dvTrongGoi": "379695801677810", "dkId": -1, "tgbd": 1788262680000, "tgkt": 1788266280000, "thu": 160000, "xn": true }
              ],
              "tcs": [
                { "id": "29524240126182", "loai": "THU", "tien": 2200000, "lyDo": "Đăng ký gói 10 vé", "ngay": 1790793061831 }
              ]
            }
        """.trimIndent()

        val result = store.nhapDuLieuTuJsonBackup(sampleJson, ghiDeToanBo = true)
        assertTrue("Import legacy backup should succeed", result.isSuccess)

        val dateRegex = Regex("^\\d{4}-\\d{2}-\\d{2}$")
        val timeRegex = Regex("^\\d{2}:\\d{2}$")

        // 1. Confirmed legacy ticket (xn: true) must NOT end up in Chờ chốt
        assertEquals(1, store.luots.size)
        val luot = store.luots.first()
        assertTrue("Confirmed legacy ticket must set daXacNhan = true", luot.daXacNhan)
        assertFalse("Confirmed legacy ticket must not stay in choChot", luot.choChot)
        assertFalse("Confirmed legacy ticket must not be in dangLam", luot.dangLam)
        assertEquals("", luot.khId)
        assertEquals(listOf("379695801677810"), luot.dvIds)
        assertTrue("luot.ngay must be yyyy-MM-dd, was ${luot.ngay}", dateRegex.matches(luot.ngay))
        assertTrue("luot.tgbd must be HH:mm, was ${luot.tgbd}", timeRegex.matches(luot.tgbd))
        assertTrue("luot.tgkt must be HH:mm, was ${luot.tgkt}", timeRegex.matches(luot.tgkt))

        val expectedLuotNgay = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date(1788262680000L))
        assertEquals(expectedLuotNgay, luot.ngay)

        // Revenue from confirmed tickets must be counted (> 0) and synced to tcs
        val confirmedRevenue = store.luots.filter { it.daXacNhan }.sumOf { it.thu }
        assertEquals(160000L, confirmedRevenue)
        assertTrue("tcs should contain synced ticket revenue receipt", store.tcs.any { it.loai == LoaiTC.THU && it.tien == 160000L })

        // 2. tcs & dks epoch ms dates must be normalized to yyyy-MM-dd
        val legacyThu = store.tcs.first { it.id == "29524240126182" }
        assertTrue("tc.ngay must be yyyy-MM-dd, was ${legacyThu.ngay}", dateRegex.matches(legacyThu.ngay))
        val dk = store.dks.first { it.id == "13219700524174" }
        assertTrue("dk.ngay must be yyyy-MM-dd, was ${dk.ngay}", dateRegex.matches(dk.ngay))
        assertEquals(9, dk.luotDaDung)
        assertFalse(dk.daDung)
        assertEquals("10 vé trị liệu", store.gois.first().ten)
    }

    @Test
    fun autoRepairFixesAlreadyImportedCorruptedEpochRecords() {
        store.dks.add(DK(id = "dk_bad", khId = "kh_1", goiId = "goi_1", ngay = "1790793061831", daDung = false, luotDaDung = 2))
        store.tcs.add(TC(id = "tc_bad", loai = LoaiTC.CHI, tien = 5000000L, lyDo = "tiền nhà", ngay = "1790778508166"))
        store.luots.add(
            Luot(
                id = "ve_bad",
                khId = "",
                nvId = "nv_1",
                dvIds = listOf("dv_1"),
                dkId = "",
                tgbd = "1788262680000",
                tgkt = "1788266280000",
                thu = 160000L,
                daXacNhan = false,
                ngay = "2026-12-06"
            )
        )

        val repaired = store.chuanHoaDuLieuImportCuNeuCan()
        assertTrue("Auto-repair should detect and fix corrupted epoch records", repaired)

        val dateRegex = Regex("^\\d{4}-\\d{2}-\\d{2}$")
        val timeRegex = Regex("^\\d{2}:\\d{2}$")

        assertTrue(dateRegex.matches(store.dks.first { it.id == "dk_bad" }.ngay))
        assertTrue(dateRegex.matches(store.tcs.first { it.id == "tc_bad" }.ngay))

        val repairedVe = store.luots.first { it.id == "ve_bad" }
        assertTrue("Ticket with completed epoch tgkt must be promoted to daXacNhan = true", repairedVe.daXacNhan)
        assertFalse("Repaired ticket must not stay in Chờ chốt", repairedVe.choChot)
        assertTrue(timeRegex.matches(repairedVe.tgbd))
        assertTrue(timeRegex.matches(repairedVe.tgkt))
        val expectedVeNgay = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date(1788262680000L))
        assertEquals(expectedVeNgay, repairedVe.ngay)
    }
}
