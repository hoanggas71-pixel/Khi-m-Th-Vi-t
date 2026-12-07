package com.example

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.media.AudioManager
import android.media.ToneGenerator
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.util.Log
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import kotlin.math.roundToInt
import kotlin.math.roundToLong
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.google.firebase.Firebase
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.content
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.ListenerRegistration
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withContext
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withTimeout
import com.example.data.local.SpaDatabase
import com.example.data.local.entity.toEntity
import com.example.data.local.entity.toDomain
import com.example.fcm.SpaFirebaseMessagingService
import com.example.vietqr.ThongTinNganHang
import com.example.vietqr.VietQrHelper
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.UUID

enum class OperationType {
    GET, LIST, CREATE, UPDATE, DELETE, WRITE
}

fun handleFirestoreError(
    exception: Exception,
    operationType: OperationType,
    path: String?
) {
    val currentUser = runCatching { FirebaseAuth.getInstance().currentUser }.getOrNull()
    val providerInfo = JSONArray().apply {
        currentUser?.providerData?.forEach { profile ->
            put(JSONObject().apply {
                put("providerId", profile.providerId)
                put("displayName", profile.displayName)
                put("email", profile.email)
                put(" federatedId", profile.uid)
            })
        }
    }
    val authInfo = JSONObject().apply {
        put("userId", currentUser?.uid)
        put("email", currentUser?.email)
        put("displayName", currentUser?.displayName)
        put("emailVerified", currentUser?.isEmailVerified)
        put("isAnonymous", currentUser?.isAnonymous)
        put("providerInfo", providerInfo)
    }
    val errorInfo = JSONObject().apply {
        put("error", exception.message ?: "Unknown Firestore error")
        put("operationType", operationType.name.lowercase())
        put("path", path)
        put("authInfo", authInfo)
    }
    Log.e("FirestoreError", errorInfo.toString(), exception)
    throw exception
}

object SpaCloudRepository {
    const val WORKSPACE_COLLECTION = "spa_workspaces"
    const val USERS_COLLECTION = "users"
    const val SHARED_WORKSPACE_ID = "khiem_thi_viet_shared"

    suspend fun saveWorkspaceSnapshot(
        db: FirebaseFirestore,
        auth: FirebaseAuth,
        workspaceId: String = SHARED_WORKSPACE_ID,
        shopName: String = "KHIẾM THỊ VIỆT",
        payloadJson: String,
        accountsCount: Int,
        customersCount: Int,
        ticketsCount: Int,
        updatedByName: String,
        overrideUpdatedByUid: String? = null
    ) {
        val uid = overrideUpdatedByUid ?: auth.currentUser?.uid
            ?: throw IllegalStateException("User must be signed in to sync workspace")
        val path = "$WORKSPACE_COLLECTION/$workspaceId"
        val data = mapOf(
            "workspaceId" to workspaceId,
            "shopName" to shopName.take(200).ifBlank { "KHIẾM THỊ VIỆT" },
            "payloadJson" to payloadJson,
            "accountsCount" to accountsCount.coerceIn(1, 500),
            "customersCount" to customersCount.coerceIn(0, 10000),
            "ticketsCount" to ticketsCount.coerceIn(0, 50000),
            "updatedByUid" to uid,
            "updatedByName" to updatedByName.take(200).ifBlank { "Khiếm Thị Việt" },
            "updatedAt" to FieldValue.serverTimestamp()
        )
        try {
            db.collection(WORKSPACE_COLLECTION).document(workspaceId).set(data).await()
        } catch (e: FirebaseFirestoreException) {
            handleFirestoreError(e, OperationType.WRITE, path)
        }
    }

    suspend fun getWorkspaceSnapshot(
        db: FirebaseFirestore,
        workspaceId: String = SHARED_WORKSPACE_ID
    ): Map<String, Any?>? {
        val path = "$WORKSPACE_COLLECTION/$workspaceId"
        return try {
            val doc = db.collection(WORKSPACE_COLLECTION).document(workspaceId).get().await()
            if (doc.exists()) doc.data else null
        } catch (e: FirebaseFirestoreException) {
            handleFirestoreError(e, OperationType.GET, path)
            null
        }
    }

    suspend fun deleteWorkspaceSnapshot(
        db: FirebaseFirestore,
        workspaceId: String = SHARED_WORKSPACE_ID
    ) {
        val path = "$WORKSPACE_COLLECTION/$workspaceId"
        try {
            db.collection(WORKSPACE_COLLECTION).document(workspaceId).delete().await()
        } catch (e: FirebaseFirestoreException) {
            handleFirestoreError(e, OperationType.DELETE, path)
        }
    }

    suspend fun saveUserProfile(
        db: FirebaseFirestore,
        auth: FirebaseAuth,
        targetUserId: String? = null,
        displayName: String,
        email: String,
        spaPhone: String,
        spaRole: String
    ) {
        val uid = targetUserId ?: auth.currentUser?.uid
            ?: throw IllegalStateException("User must be signed in")
        val path = "$USERS_COLLECTION/$uid"
        val data = mapOf(
            "uid" to uid,
            "displayName" to displayName.take(150).ifBlank { "Nhân sự Khiếm Thị Việt" },
            "email" to email.take(254).ifBlank { "user@khiemthiviet.vn" },
            "spaPhone" to spaPhone.take(30),
            "spaRole" to if (spaRole == "ADMIN") "ADMIN" else "STAFF",
            "updatedAt" to FieldValue.serverTimestamp()
        )
        try {
            db.collection(USERS_COLLECTION).document(uid).set(data).await()
        } catch (e: FirebaseFirestoreException) {
            handleFirestoreError(e, OperationType.WRITE, path)
        }
    }

    suspend fun getUserProfile(
        db: FirebaseFirestore,
        userId: String
    ): Map<String, Any?>? {
        val path = "$USERS_COLLECTION/$userId"
        return try {
            val doc = db.collection(USERS_COLLECTION).document(userId).get().await()
            if (doc.exists()) doc.data else null
        } catch (e: FirebaseFirestoreException) {
            handleFirestoreError(e, OperationType.GET, path)
            null
        }
    }
}

data class KetQuaAiBot(
    val cauTraLoi: String,
    val hanhDongThucThi: String = "",
    val chuyenTab: Int? = null,
    val chuyenMucVe: Int? = null,
    val chuyenMucNguoi: Int? = null,
    val chuyenMucAdmin: Int? = null,
    val moChiTietLuongNvId: String? = null,
    val tuDongDongChat: Boolean = false
)

class SpaStore(context: Context) {
    private val appContext = context.applicationContext
    private val prefs = appContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    private val memoryVaultFile = File(appContext.filesDir, GEHIHI_VAULT_FILE_NAME)

    val taiKhoans = mutableStateListOf<TaiKhoan>()
    val nvs = mutableStateListOf<NV>()
    val dvs = mutableStateListOf<DV>()
    val gois = mutableStateListOf<Goi>()
    val khs = mutableStateListOf<KH>()
    val dks = mutableStateListOf<DK>()
    val luots = mutableStateListOf<Luot>()
    val tcs = mutableStateListOf<TC>()
    val aiMessages = mutableStateListOf<AiChatMessage>()
    val aiLongTermMemories = mutableStateListOf<String>()
    internal val accountChatCache = mutableMapOf<String, MutableList<AiChatMessage>>()
    var activeChatAccountKey: String? = null
    val deletedIds = mutableStateListOf<String>()

    var currentUser by mutableStateOf<TaiKhoan?>(null)
    var isGeminiConnected by mutableStateOf(false)
    var lastGeminiError by mutableStateOf<String?>(null)

    private var _fontScaleMode by mutableStateOf(
        runCatching {
            FontScaleMode.valueOf(prefs.getString(KEY_FONT_SCALE_MODE, FontScaleMode.SYSTEM.name).orEmpty())
        }.getOrDefault(FontScaleMode.SYSTEM)
    )
    val fontScaleMode: FontScaleMode get() = _fontScaleMode

    private var _contrastThemeMode by mutableStateOf(
        runCatching {
            ContrastThemeMode.valueOf(prefs.getString(KEY_CONTRAST_THEME_MODE, ContrastThemeMode.DEFAULT.name).orEmpty())
        }.getOrDefault(ContrastThemeMode.DEFAULT)
    )
    val contrastThemeMode: ContrastThemeMode get() = _contrastThemeMode

    private var _audioHapticFeedbackEnabled by mutableStateOf(
        prefs.getBoolean(KEY_AUDIO_HAPTIC_ENABLED, true)
    )
    val audioHapticFeedbackEnabled: Boolean get() = _audioHapticFeedbackEnabled

    fun setFontScaleMode(mode: FontScaleMode) {
        _fontScaleMode = mode
        prefs.edit().putString(KEY_FONT_SCALE_MODE, mode.name).apply()
    }

    fun setContrastThemeMode(mode: ContrastThemeMode) {
        _contrastThemeMode = mode
        prefs.edit().putString(KEY_CONTRAST_THEME_MODE, mode.name).apply()
    }

    fun setAudioHapticFeedbackEnabled(enabled: Boolean) {
        _audioHapticFeedbackEnabled = enabled
        prefs.edit().putBoolean(KEY_AUDIO_HAPTIC_ENABLED, enabled).apply()
    }

    // Multi-Tenant: Trạng thái tenant (Kill-Switch)
    var tenantInfo by mutableStateOf<TenantInfo?>(null)
        private set
    var isTenantLocked by mutableStateOf(false)
        private set
    var tenantLockReason by mutableStateOf("")
        private set
    var tenantLockQrUrl by mutableStateOf("")
        private set
    var facilityTerminationNotice by mutableStateOf<String?>(null)
    var lastAuthErrorMessage by mutableStateOf("")
    private var tenantStatusListener: ListenerRegistration? = null
    private var globalMaintenanceListener: ListenerRegistration? = null
    var isGlobalMaintenance by mutableStateOf(false)
        private set
    var globalMaintenanceMessage by mutableStateOf("")
        private set
    var appUpdateAvailable by mutableStateOf(false)
        private set
    var appUpdateVersion by mutableStateOf("")
        private set
    var appUpdateTitle by mutableStateOf("")
        private set
    var appUpdateMessage by mutableStateOf("")
        private set
    var appUpdateDownloadUrl by mutableStateOf("")
        private set
    var appUpdateForce by mutableStateOf(false)
        private set
    private var currentAppUpdateKey: String = ""
    var lastServerBackupAt by mutableStateOf(prefs.getString("last_server_backup_at", "") ?: "")
        private set

    val roomDb by lazy {
        SpaDatabase.getInstance(appContext)
    }

    var thongTinNganHang by mutableStateOf(
        ThongTinNganHang(
            bankCode = prefs.getString("bank_code", "MB") ?: "MB",
            soTaiKhoan = prefs.getString("bank_stk", "") ?: "",
            tenChuTaiKhoan = prefs.getString("bank_chutk", "") ?: ""
        )
    )
        private set

    fun capNhatThongTinNganHang(bankCode: String, stk: String, chuTk: String) {
        thongTinNganHang = ThongTinNganHang(bankCode.trim().uppercase(), stk.trim(), chuTk.trim().uppercase())
        prefs.edit()
            .putString("bank_code", thongTinNganHang.bankCode)
            .putString("bank_stk", thongTinNganHang.soTaiKhoan)
            .putString("bank_chutk", thongTinNganHang.tenChuTaiKhoan)
            .apply()
    }

    fun taoVietQrChoVe(ve: Luot, soTienTuyChinh: Long? = null): String {
        val amount = soTienTuyChinh ?: ve.thu
        return VietQrHelper.taoLinkVietQrDong(
            bankCode = thongTinNganHang.bankCode,
            soTaiKhoan = thongTinNganHang.soTaiKhoan,
            tenChuTaiKhoan = thongTinNganHang.tenChuTaiKhoan,
            soTien = amount,
            noiDung = VietQrHelper.taoNoiDungChuyenKhoanVe(ve.id)
        )
    }

    fun taoVietQrGiaHanTenant(tenantId: String, soTien: Long): String {
        return VietQrHelper.taoLinkVietQrDong(
            bankCode = "MB",
            soTaiKhoan = DEFAULT_ADMIN_PHONE,
            tenChuTaiKhoan = "KHIEM THI VIET DEV",
            soTien = soTien,
            noiDung = VietQrHelper.taoNoiDungGiaHanSaaS(tenantId)
        )
    }

    fun initFcmToken() {
        val fcmPrefs = appContext.getSharedPreferences(SpaFirebaseMessagingService.PREFS_FCM, Context.MODE_PRIVATE)
        val cachedToken = fcmPrefs.getString(SpaFirebaseMessagingService.KEY_DEVICE_TOKEN, null)
        if (!cachedToken.isNullOrBlank()) {
            syncFcmTokenToProfile(cachedToken)
        }
        runCatching {
            com.google.firebase.messaging.FirebaseMessaging.getInstance().token
                .addOnSuccessListener { token ->
                    if (!token.isNullOrBlank()) {
                        fcmPrefs.edit().putString(SpaFirebaseMessagingService.KEY_DEVICE_TOKEN, token).apply()
                        syncFcmTokenToProfile(token)
                    }
                }
        }
    }

    private fun syncFcmTokenToProfile(token: String) {
        val fbUser = firebaseAuth?.currentUser ?: return
        val db = firestoreDb ?: return
        db.collection(SpaCloudRepository.USERS_COLLECTION).document(fbUser.uid)
            .update("deviceTokenFcm", token)
            .addOnFailureListener {
                db.collection(SpaCloudRepository.USERS_COLLECTION).document(fbUser.uid)
                    .set(mapOf("deviceTokenFcm" to token), com.google.firebase.firestore.SetOptions.merge())
            }
    }

    val devAllTenants = mutableStateListOf<TenantInfo>()
    var isDevTenantsLoading by mutableStateOf(false)
        private set
    var devStatusMessage by mutableStateOf("")
        private set
    var activeTenantOverride by mutableStateOf<String?>(null)
        private set

    // Cập nhật currentTenantId hỗ trợ Dev chuyển đổi ngữ cảnh cơ sở
    val currentTenantId: String
        get() = activeTenantOverride ?: currentUser?.tenantId?.takeIf { it.isNotBlank() } ?: DEFAULT_TENANT_ID

    var aiIsLoading by mutableStateOf(false)
        private set

    // Điều khiển Tab con trong mục Quyền hạn (0: Cấp quyền & TK NV, 1: Sửa TK Admin gốc, 2: Backup Xuất / Nhập, 3: Dev Console)
    var requestedAdminSubTab by mutableIntStateOf(0)
        private set

    fun selectAdminSubTab(index: Int) {
        requestedAdminSubTab = index.coerceIn(0, 3)
    }

    // Lệnh THÊM / SỬA / XÓA đang chờ Admin xác nhận lại trước khi thực thi thật
    var pendingAiConfirmation by mutableStateOf<LenhChoXacNhanGehihi?>(null)
        internal set

    // Trợ lý AI gehihi: Khởi tạo lazy theo chuẩn Firebase AI Logic
    private val geminiFlashModel by lazy {
        Firebase.ai.generativeModel(modelName = "gemini-2.5-flash")
    }

    private val geminiLiteModel by lazy {
        Firebase.ai.generativeModel(modelName = "gemini-2.5-flash-lite")
    }

    // Trạng thái Đồng bộ Đám mây Thời gian thực (Firebase Cloud Firestore)
    var isCloudConnected by mutableStateOf(false)
        private set
    var cloudUserEmail by mutableStateOf("")
        private set
    var cloudUserName by mutableStateOf("")
        private set
    var cloudSyncStatus by mutableStateOf("Chưa kết nối đám mây Google")
        private set
    var lastCloudSyncTime by mutableStateOf("")
        private set

    private var isApplyingCloudSnapshot = false
    private var initialCloudCheckComplete = false
    private var workspaceListener: ListenerRegistration? = null

    private val firestoreDb: FirebaseFirestore? by lazy {
        runCatching {
            val dbId = appContext.getString(R.string.firestore_database_id)
            FirebaseFirestore.getInstance(dbId)
        }.onFailure { e ->
            Log.e(TAG, "Failed to get named FirebaseFirestore instance", e)
        }.getOrNull()
    }

    private val firebaseAuth: FirebaseAuth? by lazy {
        runCatching { FirebaseAuth.getInstance() }.getOrNull()
    }

    init {
        val savedTenant = prefs.getString(KEY_ACTIVE_TENANT_ID, null)
        if (!savedTenant.isNullOrBlank()) {
            activeTenantOverride = savedTenant
        }
        loadFromPrefs()
        // Nếu cache SharedPreferences bị trống hoặc lỗi, thử khôi phục từ Room SQLite trước
        if (taiKhoans.isEmpty() && currentTenantId == DEFAULT_TENANT_ID) {
            val restored = loadFromRoomDbIfEmpty()
            if (restored) {
                saveToPrefs() // Đồng bộ ngược dữ liệu Room đã khôi phục vào SharedPreferences
            }
        }
        loadGehihiMemoryVault()
        initFcmToken()
        if (taiKhoans.isEmpty() && currentTenantId == DEFAULT_TENANT_ID) {
            seedDefaultData()
            dongBoTatCaPhieuThuChiTuVeDaChot(luuNgay = false)
            saveToPrefs()
        } else {
            purgeMockDataForCustomTenants()
            migrateLegacyAccountsAndMenuIfNeeded()
            val repairedLegacy = chuanHoaDuLieuImportCuNeuCan()
            dongBoTatCaPhieuThuChiTuVeDaChot(luuNgay = true)
            if (repairedLegacy) saveToPrefs()
        }

        // Khôi phục tài khoản đã đăng nhập 1 lần duy nhất trên thiết bị
        val savedAccountId = prefs.getString(KEY_LOGGED_IN_ACCOUNT_ID, null)
        currentUser = if (!savedAccountId.isNullOrBlank()) {
            taiKhoans.firstOrNull { it.id == savedAccountId }
        } else {
            null
        }

        migrateGehihiChatHistoryIfNeeded()
        loadChatForAccount(currentUser)

        if (aiLongTermMemories.isEmpty()) {
            ghiNhoSuKienDaiHan(
                "Khởi tạo bộ nhớ vĩnh viễn cho gehihi: Đã nạp ${dvs.size} dịch vụ, ${gois.size} gói liệu trình, ${khs.size} khách hàng, ${nvs.size} nhân viên.",
                luuNgay = false
            )
        }

        // Tự động kích hoạt đồng bộ đám mây thời gian thực nếu máy đã kết nối Google Auth
        runCatching {
            if (firebaseAuth?.currentUser != null) {
                startRealtimeCloudSync()
            }
        }

        // Tự động kích hoạt giám sát trạng thái cơ sở (Kill-Switch / Deletion) nếu đã có phiên đăng nhập
        if (currentUser != null) {
            runCatching {
                startTenantStatusListener()
            }
        }

        // Tự động lắng nghe trạng thái bảo trì toàn hệ thống từ Firestore
        runCatching {
            startGlobalMaintenanceListener()
        }

        // Khởi tạo trạng thái kết nối Gemini và chỉ đồng bộ System Key từ Server khi đã đăng nhập
        runCatching {
            isGeminiConnected = layGeminiApiKey().isNotBlank()
            if (currentUser != null) {
                dongBoGeminiApiKeyTuServer()
            }
        }

        // Kiểm tra thông báo bản cập nhật App mới nhất từ Web Portal (.id.vn / Render)
        runCatching {
            checkAppUpdateFromServer()
        }
    }

    /**
     * Tự động nâng cấp tài khoản cũ và nạp 10 dịch vụ + 3 gói chuẩn từ file menu_mới_nhất_2.json
     * nếu dữ liệu đang là bộ mẫu cũ (dv_01..dv_04).
     */
    internal fun migrateLegacyAccountsAndMenuIfNeeded() {
        if (currentTenantId != DEFAULT_TENANT_ID) return
        var changed = false
        for (i in taiKhoans.indices) {
            val tk = taiKhoans[i]
            if (tk.id == "tk_admin" && tk.username.equals("admin", ignoreCase = true)) {
                taiKhoans[i] = tk.copy(
                    username = DEFAULT_ADMIN_PHONE,
                    matKhauHash = hashPassword(DEFAULT_ADMIN_PASS),
                    matKhauHienThi = DEFAULT_ADMIN_PASS,
                    hoTen = if (tk.hoTen.isBlank()) "Admin Quản trị" else tk.hoTen
                )
                changed = true
            } else if (tk.nvId.isNotBlank()) {
                val linkedNv = nvs.firstOrNull { it.id == tk.nvId }
                if (tk.username.isBlank()) {
                    val phoneDigits = linkedNv?.sdt?.filter { it.isDigit() }.orEmpty()
                    taiKhoans[i] = tk.copy(
                        username = if (phoneDigits.length >= 8) phoneDigits else (linkedNv?.sdt?.takeIf { it.isNotBlank() } ?: "090000000$i"),
                        matKhauHienThi = tk.matKhauHienThi.ifBlank { "123456" }
                    )
                    changed = true
                } else if (tk.matKhauHienThi.isBlank()) {
                    taiKhoans[i] = tk.copy(matKhauHienThi = "123456")
                    changed = true
                }
            }
        }

        // Nếu đang chứa dịch vụ mẫu cũ (dv_01..dv_04) -> Nâng cấp sang 10 dịch vụ từ menu_mới_nhất_2.json
        // Tuyệt đối không tự nạp khi dvs rỗng trên tài khoản/cơ sở mới
        if (dvs.any { it.id.startsWith("dv_0") }) {
            dvs.clear()
            dvs.addAll(danhSachDichVuMenuMoiNhat2())
            gois.clear()
            gois.addAll(danhSachGoiMenuMoiNhat2())

            // Cập nhật các vé mẫu cũ sang ID dịch vụ mới để hiển thị tên và hoa hồng chuẩn
            for (i in luots.indices) {
                val l = luots[i]
                val mappedDvs = l.dvIds.map { oldId ->
                    when (oldId) {
                        "dv_01" -> "379695801677810" // Trị liệu 60 phút
                        "dv_02" -> "380937271360462" // Trị liệu 90 phút
                        "dv_03" -> "379590571336652" // Trị liệu 30 phút
                        "dv_04" -> "382316401953581" // Xông hơi thảo dược
                        else -> oldId
                    }
                }
                luots[i] = l.copy(dvIds = mappedDvs)
            }
            for (i in dks.indices) {
                val dk = dks[i]
                val mappedGoi = when (dk.goiId) {
                    "goi_01" -> "676003166753527"
                    "goi_02" -> "676158327672947"
                    else -> dk.goiId
                }
                dks[i] = dk.copy(goiId = mappedGoi)
            }
            changed = true
        }

        // Tự động dọn dẹp triệt để tài khoản test cũ nếu còn tồn dư trên máy
        val removedTest = taiKhoans.removeAll { it.id == "tk_admin_test" || it.username == "0988888888" }
        if (removedTest) {
            changed = true
        }

        if (changed) {
            saveToPrefs()
        }
    }

    /**
     * Kiểm tra mật khẩu Admin hiện tại trước khi cho phép thực hiện thao tác nhạy cảm (Xóa tất cả dữ liệu ứng dụng).
     */
    fun xacThucMatKhauAdminHienTai(matKhauNhap: String): Boolean {
        val cur = currentUser ?: return false
        if (!cur.isAdmin()) return false
        val clean = matKhauNhap.trim()
        if (clean.isBlank()) return false
        val inputHash = hashPassword(clean)
        val rootAdmin = taiKhoans.firstOrNull { it.id == "tk_admin" }
        val matchCurrent = cur.matKhauHash == inputHash || (cur.matKhauHienThi.isNotBlank() && cur.matKhauHienThi == clean)
        val matchRoot = rootAdmin != null && (rootAdmin.matKhauHash == inputHash || (rootAdmin.matKhauHienThi.isNotBlank() && rootAdmin.matKhauHienThi == clean))
        return matchCurrent || matchRoot
    }

    /**
     * XÓA TẤT CẢ DỮ LIỆU ỨNG DỤNG (Chỉ duy nhất Admin thực hiện được):
     * Xóa sạch Vé, Gói khách, Gói mẫu, Nhân viên KTV, Dịch vụ, Khách hàng, Sổ quỹ, Lịch sử AI và Tài khoản Nhân viên
     * trên cả máy và Cloud Firestore, giữ lại duy nhất tài khoản Admin đang đăng nhập.
     */
    fun xoaTatCaDuLieuUngDungAdmin(
        matKhauNhap: String = "",
        boQuaKiemTraMatKhau: Boolean = false
    ): Result<String> {
        val cur = currentUser ?: return Result.failure(IllegalStateException("Chưa đăng nhập Admin!"))
        if (!cur.isAdmin()) {
            return Result.failure(SecurityException("Chỉ duy nhất tài khoản Admin mới có quyền xóa tất cả dữ liệu!"))
        }
        if (!boQuaKiemTraMatKhau && !xacThucMatKhauAdminHienTai(matKhauNhap)) {
            return Result.failure(IllegalArgumentException("Mật khẩu Admin không chính xác!"))
        }

        // Ghi nhận toàn bộ ID cũ vào deletedIds để các máy khác / Cloud không bao giờ tự gộp ngược lại dữ liệu cũ
        val allIdsToDelete = buildSet {
            addAll(SEED_SAMPLE_IDS)
            nvs.forEach { add(it.id) }
            dvs.forEach { add(it.id) }
            gois.forEach { add(it.id) }
            khs.forEach { add(it.id) }
            dks.forEach { add(it.id) }
            luots.forEach { add(it.id) }
            tcs.forEach { add(it.id) }
            taiKhoans.filter { it.id != "tk_admin" && it.id != cur.id }.forEach { add(it.id) }
        }
        allIdsToDelete.forEach { id ->
            if (id.isNotBlank() && !deletedIds.contains(id)) {
                deletedIds.add(id)
            }
        }

        val countVe = luots.size
        val countKh = khs.size
        val countNv = nvs.size
        val countDv = dvs.size
        val countGoi = gois.size
        val countTc = tcs.size

        // Giữ lại tài khoản Admin gốc và tài khoản Admin đang đăng nhập
        val keptAdmins = taiKhoans.filter { it.id == "tk_admin" || it.id == cur.id }
            .map { it.copy(nvId = "") }
            .distinctBy { it.id }

        nvs.clear()
        dvs.clear()
        gois.clear()
        khs.clear()
        dks.clear()
        luots.clear()
        tcs.clear()
        aiMessages.clear()
        aiLongTermMemories.clear()
        pendingAiConfirmation = null

        taiKhoans.clear()
        if (keptAdmins.isNotEmpty()) {
            taiKhoans.addAll(keptAdmins)
        } else {
            taiKhoans.add(cur.copy(nvId = ""))
        }
        currentUser = taiKhoans.firstOrNull { it.id == cur.id } ?: taiKhoans.firstOrNull()

        prefs.edit().putBoolean("user_wiped_data", true).apply()
        aiLongTermMemories.add("[${todayDateStr()} ${nowTimeStr()}] Admin đã thực hiện Xóa tất cả dữ liệu ứng dụng (Làm mới toàn bộ hệ thống).")
        aiMessages.add(
            AiChatMessage(
                id = "msg_${shortId()}",
                isUser = false,
                text = "Hệ thống đã được làm mới hoàn toàn theo lệnh của Admin. Toàn bộ vé, khách hàng, nhân viên, dịch vụ, gói và sổ quỹ cũ đã được xóa sạch trên cả máy và Đám mây. Tài khoản Admin của bạn vẫn được giữ nguyên.",
                actionNote = "Đã xóa sạch toàn bộ dữ liệu ứng dụng",
                thoiGian = "${todayDateStr()} ${nowTimeStr()}"
            )
        )

        saveToPrefs()
        forcePushCurrentStateToCloud()

        return Result.success(
            "Đã xóa sạch toàn bộ dữ liệu ứng dụng trên máy & Đám mây ($countVe vé, $countKh khách, $countNv KTV, $countDv dịch vụ, $countGoi gói, $countTc phiếu quỹ). Chỉ giữ lại tài khoản Admin!"
        )
    }

    /**
     * Bộ 10 dịch vụ chuẩn trích xuất từ file menu_mới_nhất_2.json của bạn
     */
    fun danhSachDichVuMenuMoiNhat2(): List<DV> = listOf(
        DV("379590571336652", "Trị liệu 30 phút", 30, 100_000L, "Trị liệu bấm huyệt 30 phút", 40_000L),
        DV("379695801677810", "Trị liệu 60 phút", 60, 160_000L, "Trị liệu bấm huyệt 60 phút", 70_000L),
        DV("380937271360462", "Trị liệu 90 phút", 90, 220_000L, "Trị liệu bấm huyệt 90 phút", 100_000L),
        DV("381066495200777", "Trị liệu 120 phút", 120, 280_000L, "Trị liệu bấm huyệt 120 phút", 130_000L),
        DV("381815666098668", "Trị liệu 30 phút + xông hơi", 30, 200_000L, "Kết hợp xông hơi thảo dược", 40_000L),
        DV("381921712080763", "Trị liệu 60 phút + xông hơi", 60, 250_000L, "Kết hợp xông hơi thảo dược", 70_000L),
        DV("382099540258195", "Trị liệu 90 phút + xông hơi", 90, 300_000L, "Kết hợp xông hơi thảo dược", 100_000L),
        DV("382206880583363", "Trị liệu 120 phút + xông hơi", 120, 360_000L, "Kết hợp xông hơi thảo dược", 130_000L),
        DV("382283862142448", "Cạo gió giác hơi", 20, 50_000L, "Giải cảm cạo gió giác hơi", 25_000L),
        DV("382316401953581", "Xông hơi thảo dược", 30, 120_000L, "Xông hơi thảo dược giải cảm", 0L)
    )

    /**
     * Bộ 3 gói liệu trình chuẩn trích xuất từ file menu_mới_nhất_2.json của bạn
     */
    fun danhSachGoiMenuMoiNhat2(): List<Goi> = listOf(
        Goi(
            id = "675809461302872",
            ten = "Liệu trình 10 vé trị liệu 30 phút (11 buổi)",
            dvIds = listOf("379590571336652"),
            soBuoi = 11,
            gia = 1_000_000L,
            chiTietLuot = "379590571336652:11",
            dvTangKem = ""
        ),
        Goi(
            id = "676003166753527",
            ten = "Liệu trình 10 vé trị liệu 60 phút (11 buổi + tặng xông hơi)",
            dvIds = listOf("379695801677810"),
            soBuoi = 11,
            gia = 1_600_000L,
            chiTietLuot = "379695801677810:11",
            dvTangKem = "382316401953581:1"
        ),
        Goi(
            id = "676158327672947",
            ten = "Liệu trình 10 vé trị liệu 90 phút (11 buổi + tặng xông hơi)",
            dvIds = listOf("380937271360462"),
            soBuoi = 11,
            gia = 2_200_000L,
            chiTietLuot = "380937271360462:11",
            dvTangKem = "382316401953581:1"
        )
    )

    fun login(phoneOrUsername: String, rawPassword: String, rememberMe: Boolean = true): Boolean {
        val cleanInput = phoneOrUsername.trim()
        val cleanLower = cleanInput.replace(" ", "").replace(".", "").lowercase()
        val normDigits = normalizePhoneDigits(cleanInput)
        val cleanPass = rawPassword.trim()
        val passHash = hashPassword(cleanPass)

        val matched = taiKhoans.firstOrNull { tk ->
            val tkUser = tk.username.trim().replace(" ", "").replace(".", "").lowercase()
            val tkDigits = normalizePhoneDigits(tk.username)
            val tkEmail = tk.email.trim().lowercase()
            val linkedNvPhoneRaw = nvs.firstOrNull { it.id == tk.nvId }?.sdt.orEmpty()
            val linkedNvDigits = normalizePhoneDigits(linkedNvPhoneRaw)

            val userMatches = (tkUser == cleanLower) ||
                (normDigits.length >= 7 && (tkDigits == normDigits || linkedNvDigits == normDigits)) ||
                (tkEmail.isNotBlank() && tkEmail == cleanLower)

            val passMatches = (tk.matKhauHash == passHash) ||
                (tk.matKhauHash == cleanPass) ||
                (tk.matKhauHienThi.isNotBlank() && tk.matKhauHienThi.trim() == cleanPass)

            userMatches && passMatches
        }

        if (matched != null) {
            // Nếu máy nhân viên đã kết nối Gmail mà tài khoản nhân viên chưa gắn Gmail -> tự động gắn Gmail cho lần sau
            val finalMatched = if (matched.email.isBlank() && cloudUserEmail.isNotBlank() && matched.id != "tk_admin") {
                val idx = taiKhoans.indexOfFirst { it.id == matched.id }
                val updated = matched.copy(email = cloudUserEmail.trim().lowercase())
                if (idx >= 0) {
                    taiKhoans[idx] = updated
                    saveToPrefs()
                }
                updated
            } else {
                matched
            }
            currentUser = finalMatched
            switchChatAccount(finalMatched)
            if (rememberMe) {
                prefs.edit().putString(KEY_LOGGED_IN_ACCOUNT_ID, finalMatched.id).apply()
            } else {
                prefs.edit().remove(KEY_LOGGED_IN_ACCOUNT_ID).apply()
            }
            facilityTerminationNotice = null
            syncCurrentUserProfileToCloud()
            startTenantStatusListener()
            dongBoGeminiApiKeyTuServer()
            return true
        }
        return false
    }

    /**
     * Tìm tài khoản nhân viên hoặc Admin khớp với Gmail đang kết nối đám mây trên máy
     */
    fun timTaiKhoanTheoGoogleEmail(email: String = cloudUserEmail): TaiKhoan? {
        val cleanEmail = email.trim().lowercase()
        if (cleanEmail.isBlank()) return null
        return taiKhoans.firstOrNull { it.email.trim().lowercase() == cleanEmail }
    }

    /**
     * Đăng nhập nhanh bằng tài khoản đã được Admin gắn sẵn Gmail
     */
    fun loginBangTaiKhoanDaGanEmail(tk: TaiKhoan): Boolean {
        currentUser = tk
        switchChatAccount(tk)
        prefs.edit().putString(KEY_LOGGED_IN_ACCOUNT_ID, tk.id).apply()
        syncCurrentUserProfileToCloud()
        startTenantStatusListener()
        startGlobalMaintenanceListener()
        dongBoGeminiApiKeyTuServer()
        return true
    }

    fun provisionAndLoginTenantOwner(
        tenantId: String,
        shopName: String,
        ownerPhone: String,
        pass: String,
        planId: String = "VIP 1 Năm",
        daysLeft: Int = 365,
        expiryDate: String = "",
        rememberMe: Boolean = true
    ): Boolean {
        val cleanPhone = normalizePhoneDigits(ownerPhone)
        val tkId = "tk_owner_$cleanPhone"
        unmarkTenantDeleted(tenantId, cleanPhone)

        // Lưu dữ liệu của tenant trước đó nếu đổi cơ sở
        val isDifferentTenant = (activeTenantOverride != null && activeTenantOverride != tenantId)
        if (isDifferentTenant) {
            saveToPrefs()
        }

        activeTenantOverride = tenantId
        prefs.edit().putString(KEY_ACTIVE_TENANT_ID, tenantId).apply()

        val tenantDataKey = "${KEY_DATA_JSON}_$tenantId"
        val savedTenantJson = prefs.getString(tenantDataKey, null)

        if (!savedTenantJson.isNullOrBlank()) {
            parseDataFromJson(savedTenantJson)
        } else {
            // CƠ SỞ MỚI ĐƯỢC TẠO TRÊN WEB DEV -> KHỞI TẠO DỮ LIỆU SẠCH 100%
            luots.clear()
            khs.clear()
            nvs.clear()
            tcs.clear()
            dks.clear()
            deletedIds.clear()

            // Cơ sở mới tạo có menu trắng hoàn toàn (0 dịch vụ, 0 gói)
            dvs.clear()
            gois.clear()

            // Khởi tạo DUY NHẤT tài khoản Chủ Spa (Admin cơ sở), gỡ bỏ tài khoản Dev khỏi danh sách
            taiKhoans.clear()
        }

        // Đảm bảo tài khoản Chủ Spa (Owner) luôn có trong danh sách tài khoản
        val existingOwnerIdx = taiKhoans.indexOfFirst { it.id == tkId || it.username == cleanPhone || it.quyen == VaiTro.OWNER }
        val newOwnerTk = TaiKhoan(
            id = tkId,
            username = cleanPhone,
            hoTen = "Chủ $shopName",
            quyen = VaiTro.OWNER,
            tenantId = tenantId,
            matKhauHash = hashPassword(pass),
            matKhauHienThi = pass,
            cacQuyenDuocCap = QuyenHan.entries.toSet()
        )
        if (existingOwnerIdx >= 0) {
            taiKhoans[existingOwnerIdx] = newOwnerTk
        } else {
            taiKhoans.add(0, newOwnerTk)
        }

        // Dọn sạch mọi dữ liệu mock mẫu nếu có sót
        purgeMockDataForCustomTenants()

        tenantInfo = TenantInfo(
            tenantId = tenantId,
            shopName = shopName,
            ownerPhone = cleanPhone,
            status = "ACTIVE",
            isLocked = false,
            planId = planId,
            subscriptionExpiresAt = System.currentTimeMillis() + daysLeft.toLong() * 86400000L
        )

        saveToPrefs()
        val ok = login(cleanPhone, pass, rememberMe = rememberMe)
        if (ok) {
            startTenantStatusListener()
        }
        return ok
    }

    fun isTenantMarkedDeleted(tenantIdOrPhone: String): Boolean {
        val clean = tenantIdOrPhone.trim()
        if (clean.isBlank() || clean == DEFAULT_TENANT_ID || clean == DEFAULT_ADMIN_PHONE) return false
        val deletedSet = prefs.getStringSet(KEY_DELETED_TENANT_IDS, emptySet()) ?: emptySet()
        val digits = normalizePhoneDigits(clean)
        return deletedSet.contains(clean) ||
            (digits.isNotBlank() && (deletedSet.contains(digits) || deletedSet.contains("spa_$digits")))
    }

    fun unmarkTenantDeleted(tenantId: String, ownerPhone: String = "") {
        val existing = prefs.getStringSet(KEY_DELETED_TENANT_IDS, emptySet())?.toMutableSet() ?: return
        val digits = normalizePhoneDigits(ownerPhone)
        val changed = existing.remove(tenantId) or
            (digits.isNotBlank() && (existing.remove(digits) or existing.remove("spa_$digits")))
        if (changed) {
            prefs.edit().putStringSet(KEY_DELETED_TENANT_IDS, existing).apply()
        }
    }

    /**
     * Xóa vĩnh viễn cache đăng nhập và dữ liệu cục bộ của một cơ sở đã bị xóa trên Web Portal
     * để tài khoản cũ (ví dụ 12345/12345) không bao giờ đăng nhập lại được dù tắt mạng.
     */
    fun clearDeletedTenantCache(tenantId: String, ownerPhone: String = "") {
        val cleanId = tenantId.trim()
        val digits = normalizePhoneDigits(ownerPhone)
        if (cleanId == DEFAULT_TENANT_ID || digits == DEFAULT_ADMIN_PHONE) return

        val updatedSet = prefs.getStringSet(KEY_DELETED_TENANT_IDS, emptySet())?.toMutableSet() ?: mutableSetOf()
        if (cleanId.isNotBlank()) updatedSet.add(cleanId)
        if (digits.isNotBlank()) {
            updatedSet.add(digits)
            updatedSet.add("spa_$digits")
        }

        val editor = prefs.edit().putStringSet(KEY_DELETED_TENANT_IDS, updatedSet)
        if (cleanId.isNotBlank()) {
            editor.remove("${KEY_DATA_JSON}_$cleanId")
        }
        if (digits.isNotBlank()) {
            editor.remove("${KEY_DATA_JSON}_spa_$digits")
        }
        val activeSaved = prefs.getString(KEY_ACTIVE_TENANT_ID, null)
        if (activeSaved == cleanId || (digits.isNotBlank() && activeSaved == "spa_$digits")) {
            editor.remove(KEY_ACTIVE_TENANT_ID)
            editor.remove(KEY_LOGGED_IN_ACCOUNT_ID)
            activeTenantOverride = null
        }
        editor.apply()

        taiKhoans.removeAll { tk ->
            tk.id != "tk_admin" && (
                (cleanId.isNotBlank() && tk.tenantId == cleanId) ||
                (digits.isNotBlank() && (normalizePhoneDigits(tk.username) == digits || tk.id == "tk_owner_$digits"))
            )
        }
    }

    internal fun getPortalBaseUrlsForSync(): List<String> = buildPortalBaseUrls()

    private fun buildPortalBaseUrls(): List<String> {
        val urls = mutableListOf<String>()
        val customUrl = prefs.getString(KEY_CUSTOM_PORTAL_URL, null)?.trim()?.trimEnd('/')
        if (!customUrl.isNullOrBlank()) urls.add(customUrl)
        val savedServerBase = prefs.getString("last_server_base_url", null)?.trim()?.trimEnd('/')
        if (!savedServerBase.isNullOrBlank() && !savedServerBase.contains("trycloudflare.com") && !urls.contains(savedServerBase)) {
            urls.add(savedServerBase)
        }
        if (!urls.contains(PRIMARY_PORTAL_BASE_URL)) {
            urls.add(PRIMARY_PORTAL_BASE_URL)
        }
        if (!urls.contains(FALLBACK_PORTAL_BASE_URL)) {
            urls.add(FALLBACK_PORTAL_BASE_URL)
        }
        urls.add("http://10.0.2.2:3000")
        urls.add("http://localhost:3000")
        urls.add("http://127.0.0.1:3000")
        return urls
    }

    /**
     * Khi máy phụ hoặc Chủ Spa mới tạo tài khoản trên Web Dev bấm Đăng nhập:
     * 1. Tài khoản Admin gốc (0397772963) luôn ưu tiên đăng nhập trực tiếp Offline trên máy (không bị chặn khi mất mạng).
     * 2. Với cơ sở Chủ Spa khách hàng: hỏi xác thực trực tiếp qua Web Portal API (.id.vn / Render) TRƯỚC với timeout đủ lớn (25s)
     *    để đợi server thức dậy; nếu server báo notFound (đã xóa) -> xóa sạch cache cục bộ và chặn đăng nhập tuyệt đối!
     * 3. Chỉ dùng fallback offline cục bộ nếu máy hoàn toàn mất mạng VÀ cơ sở chưa từng bị đánh dấu xóa.
     */
    suspend fun pullLatestFromCloudAndLogin(phoneOrUsername: String, rawPassword: String, rememberMe: Boolean = true): Boolean = withContext(Dispatchers.IO) {
        lastAuthErrorMessage = ""
        val cleanPhone = normalizePhoneDigits(phoneOrUsername)
        val cleanPass = rawPassword.trim()
        val isRootAdminAttempt = (cleanPhone == DEFAULT_ADMIN_PHONE || phoneOrUsername.trim().equals("admin", ignoreCase = true))

        // 1. Tài khoản Admin gốc hoặc nhân viên nội bộ cơ sở mặc định đăng nhập offline ngay lập tức
        if (isRootAdminAttempt) {
            if (login(phoneOrUsername, rawPassword, rememberMe = rememberMe)) return@withContext true
        }

        // 2. Xác thực trực tiếp qua Web Portal API (.id.vn / Render / Localhost)
        val baseUrls = buildPortalBaseUrls()
        var serverResponded = false
        for (baseUrl in baseUrls) {
            try {
                val apiUrl = "$baseUrl/api/tenants/auth?phone=${java.net.URLEncoder.encode(cleanPhone, "UTF-8")}&pin=${java.net.URLEncoder.encode(cleanPass, "UTF-8")}"
                val isRemoteHttps = baseUrl.startsWith("https://")
                val conn = (java.net.URL(apiUrl).openConnection() as java.net.HttpURLConnection).apply {
                    connectTimeout = if (isRemoteHttps) 12000 else 1500
                    readTimeout = if (isRemoteHttps) 25000 else 2000
                    requestMethod = "GET"
                    setRequestProperty("Accept", "application/json")
                }
                if (conn.responseCode == 200) {
                    serverResponded = true
                    val respText = conn.inputStream.bufferedReader().use { it.readText() }
                    val json = org.json.JSONObject(respText)
                    if (json.optBoolean("success", false)) {
                        runCatching {
                            prefs.edit().putString("last_server_base_url", baseUrl).apply()
                        }
                        val tObj = json.optJSONObject("tenant")
                        if (tObj != null) {
                            val tId = tObj.optString("id", "spa_$cleanPhone")
                            val sName = tObj.optString("name", "Spa $cleanPhone")
                            val plan = tObj.optString("plan", "VIP 1 Năm")
                            val days = tObj.optInt("daysLeft", 365)
                            val exp = tObj.optString("expiryDate", "")
                            return@withContext provisionAndLoginTenantOwner(
                                tenantId = tId,
                                shopName = sName,
                                ownerPhone = cleanPhone,
                                pass = cleanPass,
                                planId = plan,
                                daysLeft = days,
                                expiryDate = exp,
                                rememberMe = rememberMe
                            )
                        }
                    } else {
                        val msg = json.optString("message", "")
                        if (json.optBoolean("notFound", false)) {
                            // Xóa sạch cache cục bộ nếu cơ sở này từng đăng nhập trước đó trên máy (chặn 12345/12345)
                            clearDeletedTenantCache("spa_$cleanPhone", cleanPhone)
                            // Kiểm tra nếu là tài khoản nhân viên nội bộ của cơ sở hiện tại (không phải Chủ Spa)
                            if (currentTenantId == DEFAULT_TENANT_ID && login(phoneOrUsername, rawPassword, rememberMe = rememberMe)) {
                                return@withContext true
                            }
                            lastAuthErrorMessage = "Không tìm thấy cơ sở với SĐT này trên Web Portal (hoặc cơ sở đã bị xóa)!"
                        } else if (json.optBoolean("locked", false) || json.optBoolean("expired", false)) {
                            lastAuthErrorMessage = msg.ifBlank { "Cơ sở này đang bị tạm khóa hoặc đã hết hạn. Vui lòng gia hạn." }
                        } else if (msg.isNotBlank()) {
                            lastAuthErrorMessage = msg
                        } else {
                            lastAuthErrorMessage = "Sai số điện thoại hoặc mật khẩu!"
                        }
                        return@withContext false
                    }
                }
            } catch (e: Exception) {
                // Thử endpoint tiếp theo
            }
        }

        // 3. Nếu không kết nối được server (Offline), chỉ cho phép đăng nhập cục bộ nếu cơ sở CHƯA từng bị xóa
        if (!serverResponded) {
            if (isTenantMarkedDeleted(cleanPhone)) {
                lastAuthErrorMessage = "Tài khoản cơ sở này đã bị xóa khỏi hệ thống và không thể đăng nhập lại!"
                return@withContext false
            }
            if (login(phoneOrUsername, rawPassword, rememberMe = rememberMe)) return@withContext true
        }

        // 2. Kiểm tra qua Firestore Cloud Database nếu có kết nối
        val db = firestoreDb
        if (db != null) {
            try {
                val docId = "spa_$cleanPhone"
                val doc = db.collection("tenants").document(docId).get().await()
                if (doc.exists()) {
                    val status = doc.getString("status") ?: "ACTIVE"
                    val isLocked = doc.getBoolean("isLocked") ?: false
                    val pin = doc.getString("tempPin")?.trim().orEmpty()
                    if (status == "DELETED" || status == "DISABLED" || status == "INACTIVE") {
                        return@withContext false
                    }
                    if (!isLocked && status == "ACTIVE" && pin.isNotBlank() && cleanPass == pin) {
                        return@withContext provisionAndLoginTenantOwner(
                            tenantId = docId,
                            shopName = doc.getString("shopName") ?: "Spa",
                            ownerPhone = cleanPhone,
                            pass = cleanPass,
                            planId = doc.getString("planId") ?: "VIP 1 Năm",
                            daysLeft = doc.getLong("daysLeft")?.toInt() ?: 365,
                            expiryDate = doc.getString("expiryDate") ?: "",
                            rememberMe = rememberMe
                        )
                    }
                }
            } catch (e: Exception) {
                Log.w(TAG, "Firestore pull tenant error: ${e.message}")
            }
        }

        // 3. Fallback kéo snapshot đám mây cho tài khoản nhân viên (nếu máy đã kết nối Gmail)
        if (db != null && firebaseAuth?.currentUser != null) {
            try {
                val remoteMap = SpaCloudRepository.getWorkspaceSnapshot(db)
                val remotePayload = remoteMap?.get("payloadJson") as? String
                if (!remotePayload.isNullOrBlank()) {
                    val localAddedMore = mergeCloudPayloadJson(remotePayload)
                    if (localAddedMore) {
                        pushToCloudWorkspace()
                    }
                }
                return@withContext login(phoneOrUsername, rawPassword, rememberMe = rememberMe)
            } catch (e: Exception) {
                Log.e(TAG, "pullLatestFromCloudAndLogin fallback error", e)
            }
        }

        if (lastAuthErrorMessage.isBlank()) {
            lastAuthErrorMessage = if (!serverResponded) {
                "Không thể kết nối đến Máy chủ Web Portal (cổng 3000 hoặc mạng ngoại tuyến)!"
            } else {
                "Sai số điện thoại hoặc mật khẩu! Vui lòng thử lại"
            }
        }
        return@withContext false
    }

    /**
     * Chủ động tải dữ liệu mới nhất từ đám mây về máy ngay lập tức
     */
    suspend fun refreshFromCloudNow(): Boolean {
        val db = firestoreDb ?: return false
        if (firebaseAuth?.currentUser == null) return false
        return try {
            val remoteMap = SpaCloudRepository.getWorkspaceSnapshot(db)
            val remotePayload = remoteMap?.get("payloadJson") as? String
            if (!remotePayload.isNullOrBlank()) {
                val localHadNewItems = mergeCloudPayloadJson(remotePayload)
                if (localHadNewItems) {
                    pushToCloudWorkspace()
                }
                lastCloudSyncTime = "${todayDateStr()} ${nowTimeStr()}"
                cloudSyncStatus = "Đã đồng bộ 100% (${taiKhoans.size} TK • ${khs.size} KH • ${luots.size} vé)"
                true
            } else {
                forcePushCurrentStateToCloud()
                true
            }
        } catch (e: Exception) {
            Log.e(TAG, "refreshFromCloudNow error", e)
            false
        }
    }

    fun logout() {
        pendingAiConfirmation = null
        switchChatAccount(null)
        currentUser = null
        prefs.edit().remove(KEY_LOGGED_IN_ACCOUNT_ID).apply()
        tenantStatusListener?.remove()
        tenantStatusListener = null
        localTenantPollJob?.cancel()
        localTenantPollJob = null
        isTenantLocked = false
        tenantLockReason = ""
        tenantLockQrUrl = ""
        tenantInfo = null
        activeTenantOverride = null
        devAllTenants.clear()
        devStatusMessage = ""
    }

    /**
     * Ngắt kết nối tài khoản Google Đám mây hiện tại trên máy để chọn sang một tài khoản Google (Gmail) mới bất kỳ lúc nào.
     * Toàn bộ dữ liệu của quán trên máy và trên không gian chung (khiem_thi_viet_shared) vẫn được giữ nguyên 100%.
     */
    fun disconnectGoogleCloudForSwitch() {
        runCatching { workspaceListener?.remove() }
        workspaceListener = null
        runCatching { firebaseAuth?.signOut() }
        isCloudConnected = false
        cloudUserEmail = ""
        cloudUserName = ""
        cloudSyncStatus = "Đã ngắt Gmail cũ — Sẵn sàng chọn tài khoản Google mới"
    }

    /**
     * Bắt đầu lắng nghe và đồng bộ dữ liệu thời gian thực 100% giữa máy Admin và mọi máy Nhân viên
     * qua Firebase Cloud Firestore (collection spa_workspaces / document khiem_thi_viet_shared).
     */
    fun startRealtimeCloudSync() {
        val auth = firebaseAuth ?: return
        val fbUser = auth.currentUser ?: run {
            isCloudConnected = false
            cloudSyncStatus = "Chưa kết nối đám mây Google"
            return
        }
        val db = firestoreDb ?: return

        isCloudConnected = true
        cloudUserEmail = fbUser.email.orEmpty()
        cloudUserName = fbUser.displayName.orEmpty()
        cloudSyncStatus = "Đang kết nối đồng bộ thời gian thực..."

        syncCurrentUserProfileToCloud()
        startTenantStatusListener()
        startGlobalMaintenanceListener()

        workspaceListener?.remove()
        val docRef = db.collection(SpaCloudRepository.WORKSPACE_COLLECTION)
            .document(SpaCloudRepository.SHARED_WORKSPACE_ID)

        workspaceListener = docRef.addSnapshotListener { snapshot, error ->
            if (error != null) {
                try {
                    handleFirestoreError(
                        error,
                        OperationType.GET,
                        "${SpaCloudRepository.WORKSPACE_COLLECTION}/${SpaCloudRepository.SHARED_WORKSPACE_ID}"
                    )
                } catch (_: Exception) {
                }
                cloudSyncStatus = "Lỗi đồng bộ đám mây: ${error.localizedMessage ?: "Kiểm tra mạng"}"
                return@addSnapshotListener
            }

            if (snapshot != null && snapshot.exists()) {
                initialCloudCheckComplete = true
                val remotePayload = snapshot.getString("payloadJson").orEmpty()
                val updatedBy = snapshot.getString("updatedByName").orEmpty().ifBlank { "Máy khác" }
                if (remotePayload.isNotBlank()) {
                    val currentLocalPayload = prefs.getString(KEY_DATA_JSON, "").orEmpty()
                    if (remotePayload != currentLocalPayload) {
                        val localHadUnsyncedItems = mergeCloudPayloadJson(remotePayload)
                        if (localHadUnsyncedItems) {
                            // Nếu máy Admin vừa tạo tài khoản trước khi nối mây -> đẩy ngay bản gộp đầy đủ lên mây
                            pushToCloudWorkspace()
                        }
                    }
                    lastCloudSyncTime = "${todayDateStr()} ${nowTimeStr()}"
                    cloudSyncStatus = "Đã đồng bộ 100% (${taiKhoans.size} TK • ${khs.size} KH • ${luots.size} vé) • Cập nhật bởi: $updatedBy"
                }
            } else if (snapshot != null && !snapshot.exists()) {
                // Nếu trên đám mây chưa có dữ liệu cửa hàng -> Máy đầu tiên đẩy dữ liệu chuẩn lên đám mây
                initialCloudCheckComplete = true
                pushToCloudWorkspace()
            }
        }
    }

    private var localTenantPollJob: kotlinx.coroutines.Job? = null

    private var appUpdateCheckJob: kotlinx.coroutines.Job? = null
    private var dismissedUpdateKeyInSession: String = ""

    internal fun isVersionNewer(serverVersion: String, installedVersion: String = BuildConfig.VERSION_NAME): Boolean {
        val parseParts: (String) -> List<Int> = { raw ->
            raw.trim()
                .removePrefix("v")
                .removePrefix("V")
                .substringBefore("-")
                .split(".")
                .map { seg -> seg.filter { it.isDigit() }.toIntOrNull() ?: 0 }
        }
        val srv = parseParts(serverVersion)
        val cur = parseParts(installedVersion)
        val maxLen = maxOf(srv.size, cur.size)
        for (i in 0 until maxLen) {
            val s = srv.getOrElse(i) { 0 }
            val c = cur.getOrElse(i) { 0 }
            if (s != c) return s > c
        }
        return false
    }

    fun applyAppUpdatePayload(appObj: JSONObject?, installedVersion: String = BuildConfig.VERSION_NAME) {
        appUpdateForce = false
        if (appObj == null || !appObj.optBoolean("enabled", false)) {
            appUpdateAvailable = false
            return
        }
        val ver = appObj.optString("version", "4.1.0").trim().ifBlank { "4.1.0" }
        if (!isVersionNewer(ver, installedVersion)) {
            appUpdateAvailable = false
            return
        }
        val updatedAt = appObj.optString("updatedAt", "").trim()
        val updateKey = "$ver|$updatedAt"

        currentAppUpdateKey = updateKey
        appUpdateVersion = ver
        appUpdateTitle = appObj.optString("title", "Đã có bản cập nhật mới!").trim().ifBlank { "Đã có bản cập nhật mới!" }
        appUpdateMessage = appObj.optString("message", "Vui lòng lên website để tải và cài đặt phiên bản mới nhất.").trim()
        appUpdateDownloadUrl = appObj.optString("downloadUrl", "$PRIMARY_PORTAL_BASE_URL/KhiemThiViet-CaiDat.apk").trim()
            .ifBlank { "$PRIMARY_PORTAL_BASE_URL/KhiemThiViet-CaiDat.apk" }
        appUpdateAvailable = (dismissedUpdateKeyInSession != updateKey)
    }

    fun dismissAppUpdateNotice() {
        if (currentAppUpdateKey.isNotBlank()) {
            dismissedUpdateKeyInSession = currentAppUpdateKey
        }
        appUpdateAvailable = false
    }

    private suspend fun fetchPortalConfigFromBaseUrl(baseUrl: String): Boolean = withContext(Dispatchers.IO) {
        val urlStr = "$baseUrl/api/system/portal-config"
        try {
            val isRemoteHttps = urlStr.startsWith("https://")
            val conn = (java.net.URL(urlStr).openConnection() as java.net.HttpURLConnection).apply {
                connectTimeout = if (isRemoteHttps) 5000 else 1200
                readTimeout = if (isRemoteHttps) 5000 else 1200
                requestMethod = "GET"
                setRequestProperty("Accept", "application/json")
            }
            if (conn.responseCode == 200) {
                val res = conn.inputStream.bufferedReader().use { it.readText() }
                val json = org.json.JSONObject(res)
                if (!json.optBoolean("success", true)) return@withContext false
                val appObj = json.optJSONObject("appUpdate")
                val maintenance = json.optBoolean("globalMaintenance", false)
                val maintenanceMsg = json.optString("globalMaintenanceMsg", "").trim()
                val bankObj = json.optJSONObject("bankConfig")
                withContext(Dispatchers.Main) {
                    isGlobalMaintenance = maintenance
                    globalMaintenanceMessage = maintenanceMsg
                    applyAppUpdatePayload(appObj)
                    if (bankObj != null) {
                        val bCode = bankObj.optString("bankCode", "").trim()
                        val bAcc = bankObj.optString("accountNo", "").trim()
                        val bName = bankObj.optString("accountName", "").trim()
                        if (bCode.isNotBlank() && bAcc.isNotBlank() && thongTinNganHang.soTaiKhoan.isBlank()) {
                            capNhatThongTinNganHang(bCode, bAcc, bName)
                        }
                    }
                }
                return@withContext true
            }
        } catch (_: Exception) {}
        false
    }

    suspend fun fetchPortalConfigFromServer(): Boolean = withContext(Dispatchers.IO) {
        for (baseUrl in buildPortalBaseUrls()) {
            if (fetchPortalConfigFromBaseUrl(baseUrl)) {
                return@withContext true
            }
        }
        false
    }

    fun checkAppUpdateFromServer() {
        if (appUpdateCheckJob?.isActive == true) return
        appUpdateCheckJob = CoroutineScope(Dispatchers.IO).launch {
            for (baseUrl in buildPortalBaseUrls()) {
                if (fetchPortalConfigFromBaseUrl(baseUrl)) break
                val urlStr = "$baseUrl/api/app-update"
                try {
                    val isRemoteHttps = urlStr.startsWith("https://")
                    val conn = (java.net.URL(urlStr).openConnection() as java.net.HttpURLConnection).apply {
                        connectTimeout = if (isRemoteHttps) 5000 else 1200
                        readTimeout = if (isRemoteHttps) 5000 else 1200
                        requestMethod = "GET"
                    }
                    if (conn.responseCode == 200) {
                        val res = conn.inputStream.bufferedReader().use { it.readText() }
                        val json = org.json.JSONObject(res)
                        val appObj = json.optJSONObject("appUpdate")
                        withContext(Dispatchers.Main) {
                            applyAppUpdatePayload(appObj)
                        }
                        break
                    }
                } catch (_: Exception) {}
            }
        }
    }

    private fun resolveServerBackupCredentials(): Triple<String, String, String>? {
        val user = currentUser ?: return null
        if (!user.isAdmin()) return null
        val tId = currentTenantId
        if (tId == DEFAULT_TENANT_ID) {
            val phone = user.username.trim().ifBlank { DEFAULT_ADMIN_PHONE }
            val pin = user.matKhauHienThi.trim().ifBlank { DEFAULT_ADMIN_PASS }
            return Triple(tId, phone, pin)
        }
        val ownerTk = taiKhoans.firstOrNull { it.quyen == VaiTro.OWNER } ?: user
        val phone = tenantInfo?.ownerPhone?.trim()?.ifBlank { ownerTk.username } ?: ownerTk.username.trim()
        val pin = ownerTk.matKhauHienThi.trim()
        if (phone.isBlank() || pin.isBlank()) return null
        return Triple(tId, phone, pin)
    }

    private var serverBackupJob: kotlinx.coroutines.Job? = null
    private var lastAutoServerBackupMs: Long = prefs.getLong("last_auto_server_backup_ms", 0L)

    fun maybeAutoBackupToServer() {
        val now = System.currentTimeMillis()
        if (now - lastAutoServerBackupMs < 30 * 60 * 1000L) return
        if (luots.isEmpty() && khs.isEmpty() && tcs.isEmpty()) return
        if (resolveServerBackupCredentials() == null) return
        lastAutoServerBackupMs = now
        saoLuuLenServerPortal(silent = true)
    }

    fun saoLuuLenServerPortal(
        silent: Boolean = false,
        onResult: (Boolean, String) -> Unit = { _, _ -> }
    ) {
        val creds = resolveServerBackupCredentials()
        if (creds == null) {
            if (!silent) {
                onResult(false, "Chỉ Chủ Spa / Admin đang đăng nhập mới có quyền sao lưu cơ sở lên Server.")
            }
            return
        }
        if (silent && serverBackupJob?.isActive == true) return
        val (tenantId, phone, pin) = creds
        val backupJson = xuatDuLieuBackupJson()
        val summaryObj = JSONObject().apply {
            put("dvs", dvs.size)
            put("gois", gois.size)
            put("khs", khs.size)
            put("nvs", nvs.size)
            put("luots", luots.size)
            put("tcs", tcs.size)
        }
        val reqBody = JSONObject().apply {
            put("tenantId", tenantId)
            put("phone", phone)
            put("pin", pin)
            put("summary", summaryObj)
            put("backupJson", backupJson)
        }.toString()

        serverBackupJob = CoroutineScope(Dispatchers.IO).launch {
            val urls = buildPortalBaseUrls().map { "$it/api/tenants/backup" }
            var lastErr = "Không thể kết nối máy chủ."
            for (urlStr in urls) {
                try {
                    val isRemoteHttps = urlStr.startsWith("https://")
                    val conn = (java.net.URL(urlStr).openConnection() as java.net.HttpURLConnection).apply {
                        connectTimeout = if (isRemoteHttps) 8000 else 1500
                        readTimeout = if (isRemoteHttps) 12000 else 3000
                        requestMethod = "POST"
                        setRequestProperty("Content-Type", "application/json; charset=UTF-8")
                        doOutput = true
                    }
                    conn.outputStream.use { it.write(reqBody.toByteArray(Charsets.UTF_8)) }
                    val code = conn.responseCode
                    val respText = (if (code in 200..299) conn.inputStream else conn.errorStream)
                        ?.bufferedReader()?.use { it.readText() }.orEmpty()
                    val json = runCatching { JSONObject(respText) }.getOrNull()
                    if (code == 200 && json?.optBoolean("success", false) == true) {
                        val timeStamp = "${todayDateStr()} ${nowTimeStr()}"
                        val nowMs = System.currentTimeMillis()
                        prefs.edit()
                            .putString("last_server_backup_at", timeStamp)
                            .putLong("last_auto_server_backup_ms", nowMs)
                            .apply()
                        lastAutoServerBackupMs = nowMs
                        withContext(Dispatchers.Main) {
                            lastServerBackupAt = timeStamp
                            onResult(true, "☁️ Đã sao lưu an toàn lên Server lúc $timeStamp (${khs.size} khách • ${luots.size} vé • ${tcs.size} sổ quỹ)!")
                        }
                        return@launch
                    } else if (json != null) {
                        lastErr = json.optString("error", "Lỗi sao lưu ($code)")
                        if (code in 400..499) break
                    }
                } catch (e: Exception) {
                    lastErr = e.localizedMessage ?: "Lỗi mạng"
                }
            }
            if (!silent) {
                withContext(Dispatchers.Main) {
                    onResult(false, "⚠️ Sao lưu Server thất bại: $lastErr")
                }
            }
        }
    }

    fun khoiPhucTuServerPortal(onResult: (Boolean, String) -> Unit = { _, _ -> }) {
        val creds = resolveServerBackupCredentials()
        if (creds == null) {
            onResult(false, "Chỉ Chủ Spa / Admin mới có quyền khôi phục dữ liệu từ Server.")
            return
        }
        val (tenantId, phone, pin) = creds
        val reqBody = JSONObject().apply {
            put("tenantId", tenantId)
            put("phone", phone)
            put("pin", pin)
        }.toString()

        CoroutineScope(Dispatchers.IO).launch {
            val urls = buildPortalBaseUrls().map { "$it/api/tenants/backup/download" }
            var lastErr = "Không tìm thấy bản sao lưu trên Server."
            for (urlStr in urls) {
                try {
                    val isRemoteHttps = urlStr.startsWith("https://")
                    val conn = (java.net.URL(urlStr).openConnection() as java.net.HttpURLConnection).apply {
                        connectTimeout = if (isRemoteHttps) 8000 else 1500
                        readTimeout = if (isRemoteHttps) 12000 else 3000
                        requestMethod = "POST"
                        setRequestProperty("Content-Type", "application/json; charset=UTF-8")
                        doOutput = true
                    }
                    conn.outputStream.use { it.write(reqBody.toByteArray(Charsets.UTF_8)) }
                    val code = conn.responseCode
                    val respText = (if (code in 200..299) conn.inputStream else conn.errorStream)
                        ?.bufferedReader()?.use { it.readText() }.orEmpty()
                    val json = runCatching { JSONObject(respText) }.getOrNull()
                    if (code == 200 && json?.optBoolean("success", false) == true) {
                        val backupJson = json.optString("backupJson", "")
                        if (backupJson.isNotBlank()) {
                            withContext(Dispatchers.Main) {
                                isApplyingCloudSnapshot = true
                                val importRes = try {
                                    nhapDuLieuTuJsonBackup(backupJson, ghiDeToanBo = true)
                                } finally {
                                    isApplyingCloudSnapshot = false
                                }
                                if (importRes.isSuccess) {
                                    onResult(true, "✅ Đã khôi phục 100% dữ liệu từ Server: ${khs.size} khách • ${luots.size} vé • ${tcs.size} sổ quỹ!")
                                } else {
                                    onResult(false, "⚠️ Lỗi giải mã dữ liệu backup: ${importRes.exceptionOrNull()?.message}")
                                }
                            }
                            return@launch
                        }
                    } else if (json != null) {
                        lastErr = json.optString("error", "Lỗi tải backup ($code)")
                        if (code in 400..499 && code != 404) break
                    }
                } catch (e: Exception) {
                    lastErr = e.localizedMessage ?: "Lỗi mạng"
                }
            }
            withContext(Dispatchers.Main) {
                onResult(false, "⚠️ $lastErr")
            }
        }
    }

    fun startTenantStatusListener() {
        checkAppUpdateFromServer()
        val tId = currentTenantId
        val db = firestoreDb
        if (db != null) {
            tenantStatusListener?.remove()
            tenantStatusListener = db.collection("tenants")
                .document(tId)
                .addSnapshotListener { snap, err ->
                    if (err != null) return@addSnapshotListener
                    if (snap == null || !snap.exists()) {
                        // Nếu cơ sở tùy biến trước đó đã đăng nhập/đồng bộ nay bị xóa khỏi Cloud -> Ngắt phiên ngay lập tức
                        if (tId != DEFAULT_TENANT_ID && (tenantInfo != null || currentUser != null)) {
                            facilityTerminationNotice = "Tài khoản cơ sở này đã bị xóa hoặc hủy hoạt động trên Web Portal. Phiên làm việc đã kết thúc."
                            logout()
                        }
                        return@addSnapshotListener
                    }
                    val status = snap.getString("status") ?: "ACTIVE"
                    val isLocked = snap.getBoolean("isLocked") ?: false
                    val lockedReason = snap.getString("lockedReason") ?: ""
                    val qrUrl = snap.getString("qrPaymentUrl") ?: snap.getString("lockDetails.qrPaymentUrl") ?: ""

                    if (status == "DELETED" || status == "DISABLED" || status == "INACTIVE" || status == "CANCELLED") {
                        facilityTerminationNotice = "Tài khoản cơ sở này đã bị vô hiệu hóa hoặc ngừng hoạt động trên Web Portal. Phiên làm việc đã kết thúc."
                        logout()
                        return@addSnapshotListener
                    }

                    isTenantLocked = (status != "ACTIVE" || isLocked)
                    tenantLockReason = if (isTenantLocked) lockedReason.ifBlank { "Tài khoản đã bị tạm khóa. Vui lòng liên hệ hỗ trợ." } else ""
                    tenantLockQrUrl = qrUrl
                    tenantInfo = TenantInfo(
                        tenantId = tId,
                        shopName = snap.getString("shopName") ?: "Khiếm Thị Việt",
                        status = status,
                        isLocked = isLocked,
                        lockedReason = lockedReason,
                        subscriptionExpiresAt = snap.getLong("subscriptionExpiresAt") ?: 0L,
                        planId = snap.getString("planId") ?: "PLAN_FREE",
                        ownerPhone = snap.getString("ownerPhone") ?: "",
                        ownerEmail = snap.getString("ownerEmail") ?: "",
                        qrPaymentUrl = qrUrl,
                        accountsCount = snap.getLong("accountsCount")?.toInt() ?: 0,
                        ticketsCount = snap.getLong("ticketsCount")?.toInt() ?: 0,
                        customersCount = snap.getLong("customersCount")?.toInt() ?: 0,
                        createdAt = snap.getString("createdAt") ?: ""
                    )
                }
        }

        // 2. Định kỳ kiểm tra Local Server API (cổng 3000) & Cloud Tunnel để phát hiện tức thì khi Web Dev xóa hoặc khóa cơ sở
        localTenantPollJob?.cancel()
        val targetPhone = tenantInfo?.ownerPhone?.ifBlank {
            currentUser?.username?.let { normalizePhoneDigits(it) }
        }?.ifBlank { currentUser?.username } ?: return
        if (targetPhone.isBlank() || tId == DEFAULT_TENANT_ID) return

        localTenantPollJob = CoroutineScope(Dispatchers.IO).launch {
            while (isActive && currentUser != null) {
                kotlinx.coroutines.delay(3500L) // Kiểm tra mỗi 3.5 giây để phản hồi lập tức khi Web Admin xóa cơ sở
                val phone = tenantInfo?.ownerPhone?.ifBlank {
                    currentUser?.username?.let { normalizePhoneDigits(it) }
                }?.ifBlank { currentUser?.username } ?: break

                val endpoints = buildPortalBaseUrls().map { baseUrl ->
                    "$baseUrl/api/tenants/status?phone=${java.net.URLEncoder.encode(phone, "UTF-8")}&tenantId=${java.net.URLEncoder.encode(tId, "UTF-8")}"
                }

                for (urlStr in endpoints) {
                    try {
                        val isRemoteHttps = urlStr.startsWith("https://")
                        val conn = (java.net.URL(urlStr).openConnection() as java.net.HttpURLConnection).apply {
                            connectTimeout = if (isRemoteHttps) 8000 else 1500
                            readTimeout = if (isRemoteHttps) 12000 else 2000
                            requestMethod = "GET"
                        }
                        if (conn.responseCode == 200) {
                            val res = conn.inputStream.bufferedReader().use { it.readText() }
                            val json = org.json.JSONObject(res)
                            val ok = json.optBoolean("success", false)
                            val locked = json.optBoolean("locked", false) || json.optBoolean("expired", false)
                            val notFound = json.optBoolean("notFound", false) || res.contains("Không tìm thấy cơ sở")
                            val coldStartEmpty = json.optBoolean("coldStartEmpty", false)

                            if (locked) {
                                withContext(Dispatchers.Main) {
                                    isTenantLocked = true
                                    tenantLockReason = json.optString("message", "Cơ sở đang bị tạm khóa hoặc đã hết hạn. Vui lòng liên hệ Dev.")
                                }
                                break
                            } else if (notFound && !coldStartEmpty) {
                                // Chỉ ngắt phiên và XÓA SẠCH CACHE khi Web Portal xác nhận cơ sở đã bị xóa thật sự
                                withContext(Dispatchers.Main) {
                                    clearDeletedTenantCache(tId, phone)
                                    facilityTerminationNotice = "Tài khoản cơ sở này đã bị xóa khỏi hệ sinh thái Khiếm Thị Việt trên Web Portal. Phiên làm việc đã kết thúc."
                                    logout()
                                }
                                break
                            } else if (ok) {
                                // Cơ sở đang hoạt động bình thường -> đồng bộ hạn gói mới nhất (expiredAt / plan) & mở khóa nếu vừa gia hạn
                                val tObj = json.optJSONObject("tenant")
                                val serverExpAt = json.optLong("expiredAt", tObj?.optLong("expiredAt", 0L) ?: 0L)
                                val serverPlan = tObj?.optString("plan", "").orEmpty()
                                val serverShopName = tObj?.optString("name", "").orEmpty()
                                withContext(Dispatchers.Main) {
                                    if (isTenantLocked) {
                                        isTenantLocked = false
                                        tenantLockReason = ""
                                    }
                                    val curInfo = tenantInfo
                                    if (curInfo != null && (serverExpAt > 0L || serverPlan.isNotBlank() || serverShopName.isNotBlank())) {
                                        tenantInfo = curInfo.copy(
                                            shopName = serverShopName.ifBlank { curInfo.shopName },
                                            planId = serverPlan.ifBlank { curInfo.planId },
                                            subscriptionExpiresAt = if (serverExpAt > 0L) serverExpAt else curInfo.subscriptionExpiresAt,
                                            isLocked = false,
                                            status = "ACTIVE"
                                        )
                                    }
                                }
                                break
                            }
                        }
                    } catch (_: Exception) {}
                }
            }
        }
    }

    fun startGlobalMaintenanceListener() {
        val db = firestoreDb ?: return
        globalMaintenanceListener?.remove()
        globalMaintenanceListener = db.collection("system_status")
            .document("global")
            .addSnapshotListener { snap, err ->
                if (err != null || snap == null || !snap.exists()) return@addSnapshotListener
                val maintenance = snap.getBoolean("globalMaintenance") ?: false
                val msg = snap.getString("message") ?: ""
                isGlobalMaintenance = maintenance
                globalMaintenanceMessage = msg
            }
    }

    /**
     * Ép đẩy toàn bộ dữ liệu hiện tại của máy lên đám mây ngay lập tức (dành cho Admin hoặc sau khi nhập Backup)
     */
    fun forcePushCurrentStateToCloud() {
        initialCloudCheckComplete = true
        pushToCloudWorkspace()
    }

    /**
     * Tải và khôi phục ngay dữ liệu mới nhất từ Đám mây Firebase (dùng khi vừa cài lại app hoặc bấm nút Đồng bộ & Khôi phục ngay)
     */
    fun dongBoKhoiPhucTuDamMayNgay(onResult: (Boolean, String) -> Unit = { _, _ -> }) {
        val auth = firebaseAuth
        val fbUser = auth?.currentUser
        val db = firestoreDb
        if (fbUser == null || db == null) {
            onResult(false, "Chưa đăng nhập tài khoản Google. Vui lòng bấm Kết nối Google trước.")
            return
        }
        cloudSyncStatus = "Đang kiểm tra & tải bản sao lưu mới nhất từ Đám mây..."
        db.collection(SpaCloudRepository.WORKSPACE_COLLECTION)
            .document(SpaCloudRepository.SHARED_WORKSPACE_ID)
            .get()
            .addOnSuccessListener { snapshot ->
                initialCloudCheckComplete = true
                if (snapshot != null && snapshot.exists()) {
                    val remotePayload = snapshot.getString("payloadJson").orEmpty()
                    if (remotePayload.isNotBlank()) {
                        val localHadUnsynced = mergeCloudPayloadJson(remotePayload)
                        if (localHadUnsynced) {
                            pushToCloudWorkspace()
                        }
                        lastCloudSyncTime = "${todayDateStr()} ${nowTimeStr()}"
                        val msg = "Đã khôi phục & đồng bộ 100% từ Đám mây (${khs.size} khách • ${luots.size} vé • ${tcs.size} phiếu quỹ)!"
                        cloudSyncStatus = msg
                        onResult(true, msg)
                    } else {
                        pushToCloudWorkspace()
                        onResult(true, "Đã đẩy dữ liệu hiện tại lên Đám mây Google thành công!")
                    }
                } else {
                    pushToCloudWorkspace()
                    onResult(true, "Đã khởi tạo bản sao lưu đầu tiên trên Đám mây Google!")
                }
            }
            .addOnFailureListener { e ->
                val err = "Không thể kết nối Đám mây: ${e.localizedMessage ?: "Kiểm tra mạng Internet"}"
                cloudSyncStatus = err
                onResult(false, err)
            }
    }

    private fun syncCurrentUserProfileToCloud() {
        val auth = firebaseAuth ?: return
        val fbUser = auth.currentUser ?: return
        val db = firestoreDb ?: return
        val spaAcc = currentUser
        val path = "${SpaCloudRepository.USERS_COLLECTION}/${fbUser.uid}"
        val profileData = mapOf(
            "uid" to fbUser.uid,
            "displayName" to (spaAcc?.hoTen?.ifBlank { null } ?: fbUser.displayName ?: "Nhân sự Khiếm Thị Việt").take(150),
            "email" to (fbUser.email ?: "user@khiemthiviet.vn").take(254),
            "spaPhone" to (spaAcc?.username ?: "").take(30),
            "spaRole" to if (spaAcc?.isAdmin() == true) "ADMIN" else "STAFF",
            "updatedAt" to FieldValue.serverTimestamp()
        )
        db.collection(SpaCloudRepository.USERS_COLLECTION)
            .document(fbUser.uid)
            .set(profileData)
            .addOnFailureListener { e ->
                if (e is FirebaseFirestoreException) {
                    runCatching { handleFirestoreError(e, OperationType.WRITE, path) }
                }
            }
    }

    private fun pushToCloudWorkspace(payloadOverride: String? = null) {
        if (isApplyingCloudSnapshot) return
        val auth = firebaseAuth ?: return
        val fbUser = auth.currentUser ?: return
        val db = firestoreDb ?: return
        if (!initialCloudCheckComplete) return

        val payloadStr = payloadOverride ?: buildBackupJsonObject(forCloudSync = true).toString()
        val updaterName = currentUser?.hoTen?.takeIf { it.isNotBlank() }
            ?: fbUser.displayName?.takeIf { it.isNotBlank() }
            ?: fbUser.email?.takeIf { it.isNotBlank() }
            ?: "Thiết bị Khiếm Thị Việt"

        val path = "${SpaCloudRepository.WORKSPACE_COLLECTION}/${SpaCloudRepository.SHARED_WORKSPACE_ID}"
        val docData = mapOf(
            "workspaceId" to SpaCloudRepository.SHARED_WORKSPACE_ID,
            "shopName" to "KHIẾM THỊ VIỆT",
            "payloadJson" to payloadStr,
            "accountsCount" to taiKhoans.size.coerceIn(1, 500),
            "customersCount" to khs.size.coerceIn(0, 10000),
            "ticketsCount" to luots.size.coerceIn(0, 50000),
            "updatedByUid" to fbUser.uid,
            "updatedByName" to updaterName.take(200),
            "updatedAt" to FieldValue.serverTimestamp()
        )
        db.collection(SpaCloudRepository.WORKSPACE_COLLECTION)
            .document(SpaCloudRepository.SHARED_WORKSPACE_ID)
            .set(docData)
            .addOnSuccessListener {
                lastCloudSyncTime = "${todayDateStr()} ${nowTimeStr()}"
                cloudSyncStatus = "Đã đồng bộ 100% (${taiKhoans.size} TK • ${khs.size} KH • ${luots.size} vé)"
            }
            .addOnFailureListener { e ->
                if (e is FirebaseFirestoreException) {
                    runCatching { handleFirestoreError(e, OperationType.WRITE, path) }
                }
                cloudSyncStatus = "Chờ mạng để đồng bộ (${e.localizedMessage ?: "Offline"})"
            }
    }

    /**
     * Gộp thông minh dữ liệu từ đám mây với dữ liệu trên máy (Smart Cloud Merge):
     * - Không bao giờ làm mất tài khoản nhân viên hoặc vé mà Admin/Nhân viên vừa tạo trên máy trước khi nối mây.
     * - Cập nhật đầy đủ tài khoản mới, mật khẩu mới, vé mới, khách hàng mới từ máy khác gửi lên.
     * - Tôn trọng danh sách ID đã xóa chủ động (deletedIds).
     * @return true nếu máy hiện tại có thêm dữ liệu mới chưa có trong bản đám mây (cần đẩy ngược lên đám mây).
     */
    private fun mergeCloudPayloadJson(remotePayloadJson: String): Boolean {
        isApplyingCloudSnapshot = true
        try {
            val localTksBefore = taiKhoans.toList()
            val localNvsBefore = nvs.toList()
            val localDvsBefore = dvs.toList()
            val localGoisBefore = gois.toList()
            val localKhsBefore = khs.toList()
            val localDksBefore = dks.toList()
            val localLuotsBefore = luots.toList()
            val localTcsBefore = tcs.toList()
            val localMemoriesBefore = aiLongTermMemories.toList()
            val localMessagesBefore = aiMessages.toList()
            val localDeletedBefore = deletedIds.toSet()

            // Nếu máy hiện tại chỉ đang chứa dữ liệu mẫu mặc định lúc mới cài lại app (seed data),
            // khi tải dữ liệu thật từ Đám mây về sẽ loại bỏ hoàn toàn dữ liệu mẫu để khôi phục 100% bản gốc của quán!
            val isLocalOnlyDefaultSeed = localLuotsBefore.all { it.id in SEED_SAMPLE_IDS } &&
                localKhsBefore.all { it.id in SEED_SAMPLE_IDS }

            // Tạm nạp dữ liệu từ đám mây vào bộ nhớ
            prefs.edit().putString(KEY_DATA_JSON, remotePayloadJson).apply()
            loadFromPrefs()

            val allDeleted = (deletedIds.toSet() + localDeletedBefore).toSet()
            deletedIds.clear()
            deletedIds.addAll(allDeleted)

            val remoteTkIds = taiKhoans.map { it.id }.toSet()
            val remoteDkIds = dks.map { it.id }.toSet()
            val remoteLuotIds = luots.map { it.id }.toSet()
            val remoteTcIds = tcs.map { it.id }.toSet()

            var localHadUnsyncedItems = false

            if (!isLocalOnlyDefaultSeed) {
                // Giữ lại mọi Nhân viên được tạo trên máy này mà chưa có trên mây (và chưa bị xóa)
                for (localNv in localNvsBefore) {
                    if (localNv.id in allDeleted || localNv.id in SEED_SAMPLE_IDS) continue
                    val normPhone = normalizePhoneDigits(localNv.sdt)
                    val existsInRemote = nvs.any {
                        it.id == localNv.id || (normPhone.length >= 7 && normalizePhoneDigits(it.sdt) == normPhone)
                    }
                    if (!existsInRemote) {
                        nvs.add(localNv)
                        localHadUnsyncedItems = true
                    }
                }
                nvs.removeAll { it.id in allDeleted }

                // Giữ lại mọi Tài khoản được tạo trên máy này mà chưa có trên mây (và chưa bị xóa)
                for (localTk in localTksBefore) {
                    if (localTk.id in allDeleted || localTk.id in SEED_SAMPLE_IDS) continue
                    val normUser = normalizePhoneDigits(localTk.username)
                    val existingIdx = taiKhoans.indexOfFirst {
                        it.id == localTk.id || (normUser.length >= 7 && normalizePhoneDigits(it.username) == normUser)
                    }
                    if (existingIdx < 0) {
                        taiKhoans.add(localTk)
                        localHadUnsyncedItems = true
                    } else if (currentUser?.isAdmin() == true && localTk.id !in remoteTkIds) {
                        taiKhoans[existingIdx] = localTk
                        localHadUnsyncedItems = true
                    }
                }
                taiKhoans.removeAll { it.id in allDeleted && it.id != "tk_admin" }

                // Giữ lại Dịch vụ & Gói mới tạo trên máy
                for (localDv in localDvsBefore) {
                    if (localDv.id in allDeleted) continue
                    if (dvs.none { it.id == localDv.id }) {
                        dvs.add(localDv)
                        localHadUnsyncedItems = true
                    }
                }
                dvs.removeAll { it.id in allDeleted }

                for (localGoi in localGoisBefore) {
                    if (localGoi.id in allDeleted) continue
                    if (gois.none { it.id == localGoi.id }) {
                        gois.add(localGoi)
                        localHadUnsyncedItems = true
                    }
                }
                gois.removeAll { it.id in allDeleted }

                // Giữ lại Khách hàng mới tạo trên máy
                for (localKh in localKhsBefore) {
                    if (localKh.id in allDeleted || localKh.id in SEED_SAMPLE_IDS) continue
                    val normPhone = normalizePhoneDigits(localKh.sdt)
                    val existsInRemote = khs.any {
                        it.id == localKh.id || (normPhone.length >= 7 && normalizePhoneDigits(it.sdt) == normPhone)
                    }
                    if (!existsInRemote) {
                        khs.add(localKh)
                        localHadUnsyncedItems = true
                    }
                }
                khs.removeAll { it.id in allDeleted }

                // Giữ lại Đăng ký gói, Vé và Sổ quỹ mới tạo trên máy
                for (localDk in localDksBefore) {
                    if (localDk.id in allDeleted || localDk.id in SEED_SAMPLE_IDS) continue
                    if (localDk.id !in remoteDkIds) {
                        dks.add(localDk)
                        localHadUnsyncedItems = true
                    }
                }
                dks.removeAll { it.id in allDeleted }

                for (localLuot in localLuotsBefore) {
                    if (localLuot.id in allDeleted || localLuot.id in SEED_SAMPLE_IDS) continue
                    if (localLuot.id !in remoteLuotIds) {
                        luots.add(0, localLuot)
                        localHadUnsyncedItems = true
                    }
                }
                luots.removeAll { it.id in allDeleted }

                for (localTc in localTcsBefore) {
                    if (localTc.id in allDeleted || localTc.id in SEED_SAMPLE_IDS) continue
                    if (localTc.id !in remoteTcIds) {
                        tcs.add(0, localTc)
                        localHadUnsyncedItems = true
                    }
                }
                tcs.removeAll { it.id in allDeleted }
            }

            // Gộp bộ nhớ dài hạn và lịch sử chat trên máy (Local Vault) với bản Đám mây để không mất bất kỳ ký ức nào
            for (mem in localMemoriesBefore) {
                if (mem.isNotBlank() && !aiLongTermMemories.contains(mem)) {
                    aiLongTermMemories.add(mem)
                }
            }
            nenBoNhoDaiHanCuonChieu()

            val existingMsgIds = aiMessages.map { it.id }.toSet()
            for (msg in localMessagesBefore) {
                if (msg.id !in existingMsgIds && msg.id != "welcome") {
                    aiMessages.add(msg)
                }
            }
            nenTinNhanAiCuonChieu()

            dongBoTatCaPhieuThuChiTuVeDaChot(luuNgay = false)
            val mergedJson = buildBackupJsonObject().toString()
            prefs.edit().putString(KEY_DATA_JSON, mergedJson).apply()
            saveGehihiMemoryVault()

            // Cập nhật lại tham chiếu tài khoản đang đăng nhập trên máy (nếu Admin vừa sửa tên/quyền/mật khẩu)
            val loggedInId = currentUser?.id ?: prefs.getString(KEY_LOGGED_IN_ACCOUNT_ID, null)
            if (!loggedInId.isNullOrBlank()) {
                val updatedAccount = taiKhoans.firstOrNull { it.id == loggedInId }
                if (updatedAccount != null) {
                    currentUser = updatedAccount
                }
            }
            return localHadUnsyncedItems
        } catch (e: Exception) {
            Log.e(TAG, "Failed to merge cloud workspace payload", e)
            return false
        } finally {
            isApplyingCloudSnapshot = false
        }
    }

    // =========================================================================
    // 1. HỆ THỐNG BACKUP XUẤT / NHẬP DỮ LIỆU (HỖ TRỢ CẢ FILE BACKUP APP CŨ & MỚI)
    // =========================================================================

    /**
     * Xuất toàn bộ dữ liệu hiện tại ra chuỗi JSON chuẩn đẹp (tương thích cả 2 chiều)
     */
    fun xuatDuLieuBackupJson(): String {
        val root = buildBackupJsonObject()
        return root.toString(2)
    }

    /**
     * Khôi phục nhanh 10 dịch vụ và 3 gói liệu trình từ file menu_mới_nhất_2.json
     */
    fun napMenuChuanTuFileBackupCu(): String {
        val dsDvMoi = danhSachDichVuMenuMoiNhat2()
        val dsGoiMoi = danhSachGoiMenuMoiNhat2()

        dsDvMoi.forEach { dvMoi ->
            val idx = dvs.indexOfFirst { it.id == dvMoi.id || it.ten.equals(dvMoi.ten, ignoreCase = true) }
            if (idx >= 0) dvs[idx] = dvMoi else dvs.add(dvMoi)
        }
        dsGoiMoi.forEach { goiMoi ->
            val idx = gois.indexOfFirst { it.id == goiMoi.id || it.ten.equals(goiMoi.ten, ignoreCase = true) }
            if (idx >= 0) gois[idx] = goiMoi else gois.add(goiMoi)
        }
        saveToPrefs()
        return "Đã nạp thành công ${dsDvMoi.size} dịch vụ và ${dsGoiMoi.size} gói liệu trình từ menu_mới_nhất_2.json!"
    }

    /**
     * Nhập toàn bộ dữ liệu từ file JSON Backup (Hỗ trợ tự động cả cấu trúc Backup cũ menu_mới_nhất_2.json
     * với trường 'ck', 'tks', 'dvIds' dạng chuỗi VÀ cấu trúc Backup mới).
     */
    private fun parseEpochMillis(raw: Any?): Long? {
        if (raw == null || raw === JSONObject.NULL) return null
        val num = when (raw) {
            is Number -> raw.toLong()
            is String -> raw.trim().toLongOrNull()
            else -> raw.toString().trim().toLongOrNull()
        } ?: return null
        return when {
            num >= 1_000_000_000_000L -> num
            num >= 1_000_000_000L -> num * 1000L
            else -> null
        }
    }

    private fun chuanHoaNgayBackup(raw: Any?, fallbackEpochRaw: Any? = null): String {
        val epoch = parseEpochMillis(raw)
        if (epoch != null) {
            return SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date(epoch))
        }
        val str = if (raw == null || raw === JSONObject.NULL) "" else raw.toString().trim()
        if (Regex("^\\d{4}-\\d{2}-\\d{2}$").matches(str)) return str
        val dmyMatch = Regex("^(\\d{1,2})/(\\d{1,2})/(\\d{4})$").find(str)
        if (dmyMatch != null) {
            val (d, m, y) = dmyMatch.destructured
            return "%04d-%02d-%02d".format(y.toInt(), m.toInt(), d.toInt())
        }
        val fbEpoch = parseEpochMillis(fallbackEpochRaw)
        if (fbEpoch != null) {
            return SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date(fbEpoch))
        }
        return todayDateStr()
    }

    private fun chuanHoaGioBackup(raw: Any?, defaultValue: String = ""): String {
        if (raw == null || raw === JSONObject.NULL) return defaultValue
        val epoch = parseEpochMillis(raw)
        if (epoch != null) {
            return SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(epoch))
        }
        val str = raw.toString().trim()
        if (str.isBlank() || str == "0" || str == "-1") return defaultValue
        return str
    }

    /**
     * Tự động sửa dữ liệu cũ đã lỡ nhập trước đó (epoch ms trong ngay/tgbd/tgkt và vé lịch sử bị kẹt ở Chờ chốt).
     */
    fun chuanHoaDuLieuImportCuNeuCan(): Boolean {
        var changed = false
        for (i in dks.indices) {
            val dk = dks[i]
            if (parseEpochMillis(dk.ngay) != null) {
                dks[i] = dk.copy(ngay = chuanHoaNgayBackup(dk.ngay))
                changed = true
            }
        }
        for (i in luots.indices) {
            val ve = luots[i]
            val epochBd = parseEpochMillis(ve.tgbd)
            val epochKt = parseEpochMillis(ve.tgkt)
            val epochNgay = parseEpochMillis(ve.ngay)
            if (epochBd != null || epochKt != null || epochNgay != null) {
                val fixedNgay = when {
                    epochNgay != null -> chuanHoaNgayBackup(epochNgay)
                    Regex("^\\d{4}-\\d{2}-\\d{2}$").matches(ve.ngay.trim()) -> {
                        // Nếu ngay trước đó bị gán mặc định thành todayDateStr() do file cũ thiếu ngay, ưu tiên ngày thực từ tgbd/tgkt
                        if (epochBd != null || epochKt != null) chuanHoaNgayBackup(null, fallbackEpochRaw = epochBd ?: epochKt) else ve.ngay.trim()
                    }
                    else -> chuanHoaNgayBackup(ve.ngay, fallbackEpochRaw = epochBd ?: epochKt)
                }
                val fixedBd = chuanHoaGioBackup(ve.tgbd, ve.tgbd)
                val fixedKt = chuanHoaGioBackup(ve.tgkt, "")
                val fixedDaXacNhan = ve.daXacNhan || (epochKt != null && fixedKt.isNotBlank())
                luots[i] = ve.copy(
                    ngay = fixedNgay,
                    tgbd = fixedBd,
                    tgkt = fixedKt,
                    daXacNhan = fixedDaXacNhan
                )
                changed = true
            }
        }
        for (i in tcs.indices) {
            val tc = tcs[i]
            if (parseEpochMillis(tc.ngay) != null) {
                tcs[i] = tc.copy(ngay = chuanHoaNgayBackup(tc.ngay))
                changed = true
            }
        }
        return changed
    }

    fun nhapDuLieuTuJsonBackup(rawJson: String, ghiDeToanBo: Boolean = false): Result<String> {
        return try {
            val root = JSONObject(rawJson.trim())

            if (ghiDeToanBo) {
                nvs.clear()
                dvs.clear()
                gois.clear()
                khs.clear()
                dks.clear()
                luots.clear()
                tcs.clear()
                // Giữ lại tài khoản Admin gốc đang đăng nhập để không bị văng khỏi quyền Admin
                val adminRoot = taiKhoans.firstOrNull { it.id == "tk_admin" } ?: currentUser
                taiKhoans.clear()
                if (adminRoot != null) taiKhoans.add(adminRoot)
            }

            var countNv = 0
            var countDv = 0
            var countGoi = 0
            var countKh = 0
            var countDk = 0
            var countLuot = 0
            var countTc = 0

            // 1. Đọc Nhân viên (nvs)
            root.optJSONArray("nvs")?.let { arr ->
                for (i in 0 until arr.length()) {
                    val o = arr.optJSONObject(i) ?: continue
                    val id = o.opt("id")?.toString()?.trim().orEmpty().ifBlank { "nv_${shortId()}" }
                    val ten = o.optString("ten", "").trim()
                    if (ten.isBlank()) continue
                    val gt = o.optString("gt", "Nam").trim().ifBlank { "Nam" }
                    val sdt = o.optString("sdt", "").trim()
                    val gc = o.optString("gc", "").trim()
                    val nvItem = NV(id = id, ten = ten, gt = gt, sdt = sdt, gc = gc)
                    val existingIdx = nvs.indexOfFirst { it.id == id || (sdt.isNotBlank() && it.sdt == sdt) }
                    if (existingIdx >= 0) nvs[existingIdx] = nvItem else nvs.add(nvItem)
                    countNv++
                }
            }

            // 2. Đọc Dịch vụ (dvs) - Hỗ trợ cả 'chietKhauVnd' (mới) và 'ck' (file backup cũ)
            root.optJSONArray("dvs")?.let { arr ->
                for (i in 0 until arr.length()) {
                    val o = arr.optJSONObject(i) ?: continue
                    val id = o.opt("id")?.toString()?.trim().orEmpty().ifBlank { "dv_${shortId()}" }
                    val ten = o.optString("ten", "").trim()
                    if (ten.isBlank()) continue
                    val phut = o.optInt("phut", 60)
                    val gia = o.optLong("gia", 0L)
                    val moTa = o.optString("moTa", "").trim()
                    val ck = if (o.has("chietKhauVnd")) o.optLong("chietKhauVnd", 0L) else o.optLong("ck", 0L)
                    val giamGia = o.optLong("giamGiaVnd", 0L).coerceIn(0L, gia.coerceAtLeast(0L))
                    val kmMoTa = o.optString("khuyenMaiMoTa", "").trim()
                    val dvItem = DV(
                        id = id,
                        ten = ten,
                        phut = phut,
                        gia = gia,
                        moTa = moTa,
                        chietKhauVnd = ck,
                        giamGiaVnd = giamGia,
                        khuyenMaiMoTa = kmMoTa
                    )
                    val existingIdx = dvs.indexOfFirst { it.id == id || it.ten.equals(ten, ignoreCase = true) }
                    if (existingIdx >= 0) dvs[existingIdx] = dvItem else dvs.add(dvItem)
                    countDv++
                }
            }

            // 3. Đọc Gói liệu trình (gois) - Hỗ trợ cả dvIds dạng JSONArray (mới) và String "379590571336652" (cũ)
            root.optJSONArray("gois")?.let { arr ->
                for (i in 0 until arr.length()) {
                    val o = arr.optJSONObject(i) ?: continue
                    val id = o.opt("id")?.toString()?.trim().orEmpty().ifBlank { "goi_${shortId()}" }
                    val ten = o.optString("ten", "").trim().replace("10 bé", "10 vé")
                    if (ten.isBlank()) continue
                    val dvIdsList = mutableListOf<String>()
                    val rawDvIds = o.opt("dvIds")
                    when (rawDvIds) {
                        is JSONArray -> {
                            for (j in 0 until rawDvIds.length()) {
                                val item = rawDvIds.opt(j)?.toString()?.trim().orEmpty()
                                if (item.isNotBlank()) dvIdsList.add(item)
                            }
                        }
                        is String -> {
                            rawDvIds.split(",", ";", "|").map { it.trim() }.filter { it.isNotBlank() }.forEach {
                                dvIdsList.add(it.substringBefore(":"))
                            }
                        }
                    }
                    val soBuoi = o.optInt("soBuoi", 10)
                    val gia = o.optLong("gia", 0L)
                    val chiTietLuot = o.optString("chiTietLuot", "")
                    val dvTangKem = o.optString("dvTangKem", "")
                    val goiItem = Goi(
                        id = id,
                        ten = ten,
                        dvIds = dvIdsList,
                        soBuoi = soBuoi,
                        gia = gia,
                        chiTietLuot = chiTietLuot,
                        dvTangKem = dvTangKem
                    )
                    val existingIdx = gois.indexOfFirst { it.id == id || it.ten.equals(ten, ignoreCase = true) }
                    if (existingIdx >= 0) gois[existingIdx] = goiItem else gois.add(goiItem)
                    countGoi++
                }
            }

            // 4. Đọc Khách hàng (khs) - Định danh theo SĐT hoặc ID
            root.optJSONArray("khs")?.let { arr ->
                for (i in 0 until arr.length()) {
                    val o = arr.optJSONObject(i) ?: continue
                    val id = o.opt("id")?.toString()?.trim().orEmpty().ifBlank { "kh_${shortId()}" }
                    val ten = o.optString("ten", "").trim()
                    if (ten.isBlank()) continue
                    val sdt = o.optString("sdt", "").trim()
                    val khItem = KH(id = id, ten = ten, sdt = sdt)
                    val existingIdx = khs.indexOfFirst {
                        it.id == id || (sdt.length >= 7 && it.sdt.filter { c -> c.isDigit() } == sdt.filter { c -> c.isDigit() })
                    }
                    if (existingIdx >= 0) khs[existingIdx] = khItem else khs.add(khItem)
                    countKh++
                }
            }

            // 5. Đọc Đăng ký gói (dks) — Hỗ trợ cả định dạng mới (daDung: Boolean, luotDaDung: Int) và file cũ (ngay: epoch ms, daDung: Int, luotDaDung: "id:9,...")
            root.optJSONArray("dks")?.let { arr ->
                for (i in 0 until arr.length()) {
                    val o = arr.optJSONObject(i) ?: continue
                    val id = o.opt("id")?.toString()?.trim().orEmpty().ifBlank { "dk_${shortId()}" }
                    val khId = o.opt("khId")?.toString()?.trim().orEmpty()
                    val goiId = o.opt("goiId")?.toString()?.trim().orEmpty()
                    if (khId.isBlank() || goiId.isBlank()) continue
                    val ngay = chuanHoaNgayBackup(o.opt("ngay"))
                    val rawDaDung = o.opt("daDung")
                    val rawLuotDaDung = o.opt("luotDaDung")
                    val parsedLuotDaDung = when {
                        rawLuotDaDung is Number -> rawLuotDaDung.toInt()
                        rawDaDung is Number -> rawDaDung.toInt()
                        rawLuotDaDung is String && rawLuotDaDung.contains(":") -> {
                            rawLuotDaDung.split(",").sumOf { part ->
                                part.substringAfter(":", "0").trim().toIntOrNull() ?: 0
                            }
                        }
                        else -> o.optInt("luotDaDung", 0)
                    }
                    val goiSoBuoi = gois.firstOrNull { it.id == goiId }?.soBuoi ?: 10
                    val daDung = when (rawDaDung) {
                        is Boolean -> rawDaDung
                        is Number -> rawDaDung.toInt() >= goiSoBuoi
                        else -> parsedLuotDaDung >= goiSoBuoi
                    }
                    val dkItem = DK(id = id, khId = khId, goiId = goiId, ngay = ngay, daDung = daDung, luotDaDung = parsedLuotDaDung)
                    val existingIdx = dks.indexOfFirst { it.id == id }
                    if (existingIdx >= 0) dks[existingIdx] = dkItem else dks.add(dkItem)
                    countDk++
                }
            }

            // 6. Đọc Vé phục vụ (luots) — Hỗ trợ cả 'daXacNhan' (mới) và 'xn' (file cũ), chuẩn hóa epoch ms -> HH:mm & yyyy-MM-dd
            root.optJSONArray("luots")?.let { arr ->
                for (i in 0 until arr.length()) {
                    val o = arr.optJSONObject(i) ?: continue
                    val id = o.opt("id")?.toString()?.trim().orEmpty().ifBlank { "ve_${shortId()}" }
                    val khId = o.opt("khId")?.toString()?.trim().orEmpty().let { if (it == "-1" || it == "0") "" else it }
                    val nvId = o.opt("nvId")?.toString()?.trim().orEmpty()
                    val dvIdsList = mutableListOf<String>()
                    fun parseDvField(rawField: Any?) {
                        when (rawField) {
                            is JSONArray -> {
                                for (j in 0 until rawField.length()) {
                                    val s = rawField.opt(j)?.toString()?.trim().orEmpty()
                                    if (s.isNotBlank() && !dvIdsList.contains(s)) dvIdsList.add(s)
                                }
                            }
                            is String -> {
                                rawField.split(",", ";", "|").map { it.trim().substringBefore(":") }
                                    .filter { it.isNotBlank() }
                                    .forEach { if (!dvIdsList.contains(it)) dvIdsList.add(it) }
                            }
                        }
                    }
                    parseDvField(o.opt("dvIds"))
                    if (dvIdsList.isEmpty()) {
                        parseDvField(o.opt("dvTrongGoi"))
                    }
                    val dkId = o.opt("dkId")?.toString()?.trim().orEmpty().let { if (it == "-1" || it == "0") "" else it }
                    val rawTgbd = o.opt("tgbd")
                    val rawTgkt = o.opt("tgkt")
                    val tgbd = chuanHoaGioBackup(rawTgbd, nowTimeStr())
                    val tgkt = chuanHoaGioBackup(rawTgkt, "")
                    val thu = o.optLong("thu", 0L)
                    val daXacNhan = when {
                        o.has("daXacNhan") -> o.optBoolean("daXacNhan", false)
                        o.has("xn") -> o.optBoolean("xn", false)
                        else -> parseEpochMillis(rawTgkt) != null && tgkt.isNotBlank()
                    }
                    val ngay = chuanHoaNgayBackup(o.opt("ngay"), fallbackEpochRaw = rawTgbd ?: rawTgkt)
                    val dvNgoai = o.optString("dvNgoai", "").trim()
                    val hoaHongChot = if (o.has("hoaHongChot") && !o.isNull("hoaHongChot")) o.optLong("hoaHongChot") else null
                    val phieuChiHoaHongId = o.optString("phieuChiHoaHongId", "").trim()
                    val phieuThuVeId = o.optString("phieuThuVeId", "").trim()
                    val khTen = o.optString("khTen", "").trim()
                    val khSdt = o.optString("khSdt", "").trim()
                    val dvSoLuongMap = parseDvSoLuongFromJson(o.optJSONObject("dvSoLuong"))
                    val henGioKetThucMs = if (o.has("henGioKetThucMs") && !o.isNull("henGioKetThucMs")) {
                        o.optLong("henGioKetThucMs")
                    } else null
                    val daCanhBao5Phut = o.optBoolean("daCanhBao5Phut", false)
                    val daCanhBaoHetGio = o.optBoolean("daCanhBaoHetGio", false)
                    val henGioDaHuy = o.optBoolean("henGioDaHuy", false)
                    val luotItem = Luot(
                        id = id,
                        khId = khId,
                        nvId = nvId,
                        dvIds = dvIdsList,
                        dkId = dkId,
                        tgbd = tgbd,
                        tgkt = tgkt,
                        thu = thu,
                        daXacNhan = daXacNhan,
                        ngay = ngay,
                        dvNgoai = dvNgoai,
                        hoaHongChot = hoaHongChot,
                        phieuChiHoaHongId = phieuChiHoaHongId,
                        phieuThuVeId = phieuThuVeId,
                        khTen = khTen,
                        khSdt = khSdt,
                        dvSoLuong = dvSoLuongMap,
                        henGioKetThucMs = henGioKetThucMs,
                        daCanhBao5Phut = daCanhBao5Phut,
                        daCanhBaoHetGio = daCanhBaoHetGio,
                        henGioDaHuy = henGioDaHuy
                    )
                    val existingIdx = luots.indexOfFirst { it.id == id }
                    if (existingIdx >= 0) luots[existingIdx] = luotItem else luots.add(luotItem)
                    countLuot++
                }
            }

            // 7. Đọc Sổ quỹ Thu Chi (tcs) — Chuẩn hóa ngày epoch ms -> yyyy-MM-dd
            root.optJSONArray("tcs")?.let { arr ->
                for (i in 0 until arr.length()) {
                    val o = arr.optJSONObject(i) ?: continue
                    val id = o.opt("id")?.toString()?.trim().orEmpty().ifBlank { "tc_${shortId()}" }
                    val loaiStr = o.optString("loai", "THU").uppercase()
                    val loai = if (loaiStr.contains("CHI")) LoaiTC.CHI else LoaiTC.THU
                    val tien = o.optLong("tien", 0L)
                    val lyDo = o.optString("lyDo", "").trim()
                    val ngay = chuanHoaNgayBackup(o.opt("ngay"))
                    val tcItem = TC(id = id, loai = loai, tien = tien, lyDo = lyDo, ngay = ngay)
                    val existingIdx = tcs.indexOfFirst { it.id == id }
                    if (existingIdx >= 0) tcs[existingIdx] = tcItem else tcs.add(tcItem)
                    countTc++
                }
            }

            // 8. Đọc Tài khoản (Hỗ trợ cả 'taiKhoans' mới và 'tks' của app cũ)
            val tkArray = root.optJSONArray("taiKhoans") ?: root.optJSONArray("tks")
            tkArray?.let { arr ->
                for (i in 0 until arr.length()) {
                    val o = arr.optJSONObject(i) ?: continue
                    val rawUsername = o.optString("username", "").trim()
                    if (rawUsername.isBlank() || rawUsername.equals("admin", ignoreCase = true)) {
                        // Giữ nguyên tài khoản Admin gốc chuẩn 0397772963 / 247208
                        continue
                    }
                    val id = o.opt("id")?.toString()?.trim().orEmpty().ifBlank { "tk_${shortId()}" }
                    val nvIdRaw = o.opt("nvId")?.toString()?.trim().orEmpty().let { if (it == "-1" || it == "0") "" else it }
                    val quyenStr = o.optString("quyen", "STAFF").uppercase()
                    val quyen = if (quyenStr == "OWNER" || quyenStr == "ADMIN") VaiTro.OWNER else VaiTro.STAFF
                    val hoTen = o.optString("hoTen", rawUsername)
                    val perms = mutableSetOf<QuyenHan>()
                    o.optJSONArray("cacQuyenDuocCap")?.let { pArr ->
                        for (j in 0 until pArr.length()) {
                            runCatching { QuyenHan.valueOf(pArr.getString(j)) }.getOrNull()?.let { perms.add(it) }
                        }
                    }
                    val tkItem = TaiKhoan(
                        id = id,
                        username = rawUsername,
                        matKhauHash = o.optString("matKhauHash", hashPassword("123456")),
                        quyen = quyen,
                        nvId = nvIdRaw,
                        hoTen = hoTen,
                        cacQuyenDuocCap = perms,
                        matKhauHienThi = o.optString("matKhauHienThi", "123456")
                    )
                    val existingIdx = taiKhoans.indexOfFirst { it.id == id || it.username.equals(rawUsername, ignoreCase = true) }
                    if (existingIdx >= 0) taiKhoans[existingIdx] = tkItem else taiKhoans.add(tkItem)
                }
            }

            // Tự động đảm bảo mỗi nhân viên đều có 1 tài khoản đăng nhập bằng SĐT
            nvs.forEach { nv ->
                val hasTk = taiKhoans.any { it.nvId == nv.id || (nv.sdt.isNotBlank() && it.username == nv.sdt) }
                if (!hasTk) {
                    val phoneUser = normalizePhoneOrUsername(nv.sdt, nv.ten, taiKhoans.size + 1)
                    taiKhoans.add(
                        TaiKhoan(
                            id = "tk_${shortId()}",
                            username = phoneUser,
                            matKhauHash = hashPassword("123456"),
                            quyen = VaiTro.STAFF,
                            nvId = nv.id,
                            hoTen = nv.ten,
                            cacQuyenDuocCap = emptySet(),
                            matKhauHienThi = "123456"
                        )
                    )
                }
            }

            // Khôi phục cả lịch sử trò chuyện và bộ nhớ dài hạn của gehihi nếu có trong file Backup
            root.optJSONArray("aiLongTermMemories")?.let { mArr ->
                for (i in 0 until mArr.length()) {
                    val m = mArr.optString(i).trim()
                    if (m.isNotBlank() && !aiLongTermMemories.contains(m)) {
                        aiLongTermMemories.add(m)
                    }
                }
                nenBoNhoDaiHanCuonChieu()
            }
            root.optJSONArray("aiMessages")?.let { msgArr ->
                if (ghiDeToanBo && msgArr.length() > 0) aiMessages.clear()
                for (i in 0 until msgArr.length()) {
                    val o = msgArr.optJSONObject(i) ?: continue
                    val id = o.optString("id").ifBlank { "msg_${shortId()}" }
                    val text = o.optString("text")
                    if (text.isNotBlank() && aiMessages.none { it.id == id }) {
                        aiMessages.add(
                            AiChatMessage(
                                id = id,
                                isUser = o.optBoolean("isUser", false),
                                text = text,
                                actionNote = o.optString("actionNote", ""),
                                thoiGian = o.optString("thoiGian", "")
                            )
                        )
                    }
                }
                nenTinNhanAiCuonChieu()
            }

            dongBoTatCaPhieuThuChiTuVeDaChot(luuNgay = false)
            ghiNhoSuKienDaiHan("Nhập Backup thành công: $countDv DV, $countGoi gói, $countKh khách, $countNv KTV, $countLuot vé.", luuNgay = false)
            saveToPrefs()
            Result.success(
                "Đã nhập Backup thành công: $countDv dịch vụ, $countGoi gói liệu trình, $countKh khách hàng, $countNv nhân viên, $countLuot vé, ${tcs.size} giao dịch sổ quỹ."
            )
        } catch (e: Exception) {
            Log.e(TAG, "Backup import failed", e)
            Result.failure(e)
        }
    }

    // =========================================================================
    // 2. QUẢN TRỊ TÀI KHOẢN, NHÂN VIÊN & PHÂN QUYỀN (CHỈ ADMIN)
    // =========================================================================
    fun themNhanVien(
        ten: String,
        gt: String,
        sdt: String,
        gc: String,
        matKhauKhoiTao: String = "123456",
        laAdmin: Boolean = false,
        email: String = ""
    ): NV? {
        if (currentUser != null && !currentUser.isAdmin()) return null
        val cleanTen = ten.trim().ifBlank { "Nhân viên mới" }
        val cleanSdt = normalizePhoneDigits(sdt).ifBlank { sdt.trim().replace(" ", "") }
        val usernamePhone = normalizePhoneOrUsername(cleanSdt, cleanTen, nvs.size + 1)
        val cleanPass = matKhauKhoiTao.trim().ifBlank { "123456" }
        val cleanEmail = email.trim().lowercase()

        // Nếu số điện thoại này ĐÃ CÓ tài khoản hoặc nhân viên -> cập nhật lại đúng mật khẩu, tên, quyền và email cho SĐT đó
        // (Tuyệt đối không tạo hậu tố _2 ẩn làm nhân viên đăng nhập bị báo sai mật khẩu!)
        val existingTkIdx = taiKhoans.indexOfFirst {
            it.username.equals(usernamePhone, ignoreCase = true) ||
                (cleanSdt.length >= 7 && normalizePhoneDigits(it.username) == cleanSdt)
        }
        val existingNvIdx = nvs.indexOfFirst {
            it.sdt.equals(usernamePhone, ignoreCase = true) ||
                (cleanSdt.length >= 7 && normalizePhoneDigits(it.sdt) == cleanSdt)
        }

        val nv: NV
        if (existingNvIdx >= 0) {
            val oldNv = nvs[existingNvIdx]
            nv = oldNv.copy(
                ten = cleanTen,
                gt = gt.trim().ifBlank { oldNv.gt },
                sdt = usernamePhone,
                gc = gc.trim().ifBlank { oldNv.gc }
            )
            nvs[existingNvIdx] = nv
            deletedIds.remove(nv.id)
        } else {
            val nvId = if (existingTkIdx >= 0 && taiKhoans[existingTkIdx].nvId.isNotBlank()) {
                taiKhoans[existingTkIdx].nvId
            } else {
                "nv_${shortId()}"
            }
            nv = NV(
                id = nvId,
                ten = cleanTen,
                gt = gt.trim().ifBlank { "Nam" },
                sdt = usernamePhone,
                gc = gc.trim()
            )
            nvs.add(0, nv)
        }

        if (existingTkIdx >= 0) {
            val oldTk = taiKhoans[existingTkIdx]
            val updatedTk = oldTk.copy(
                username = usernamePhone,
                matKhauHash = hashPassword(cleanPass),
                quyen = if (laAdmin || oldTk.id == "tk_admin") VaiTro.OWNER else VaiTro.STAFF,
                nvId = nv.id,
                hoTen = cleanTen,
                cacQuyenDuocCap = if (laAdmin) QuyenHan.entries.toSet() else oldTk.cacQuyenDuocCap,
                matKhauHienThi = cleanPass,
                email = cleanEmail.ifBlank { oldTk.email }
            )
            taiKhoans[existingTkIdx] = updatedTk
            deletedIds.remove(updatedTk.id)
        } else {
            val tk = TaiKhoan(
                id = "tk_${shortId()}",
                username = usernamePhone,
                matKhauHash = hashPassword(cleanPass),
                quyen = if (laAdmin) VaiTro.OWNER else VaiTro.STAFF,
                nvId = nv.id,
                hoTen = cleanTen,
                cacQuyenDuocCap = if (laAdmin) QuyenHan.entries.toSet() else emptySet(),
                matKhauHienThi = cleanPass,
                email = cleanEmail
            )
            taiKhoans.add(tk)
        }

        saveToPrefs()
        return nv
    }

    fun themTaiKhoanMoi(
        hoTen: String,
        tenDangNhap: String,
        matKhau: String = "123456",
        laAdmin: Boolean = false,
        email: String = "",
        gioiTinh: String = "Nam",
        ghiChu: String = ""
    ): NV? {
        return themNhanVien(
            ten = hoTen,
            gt = gioiTinh,
            sdt = tenDangNhap,
            gc = ghiChu,
            matKhauKhoiTao = matKhau,
            laAdmin = laAdmin,
            email = email
        )
    }

    fun adminCapNhatTaiKhoanVaNhanVien(
        tkId: String,
        hoTenMoi: String,
        sdtDangNhapMoi: String,
        matKhauMoi: String,
        gtMoi: String = "Nam",
        ghiChuMoi: String = "",
        emailMoi: String? = null
    ): Boolean {
        if (!currentUser.isAdmin()) return false
        val tkIdx = taiKhoans.indexOfFirst { it.id == tkId }
        if (tkIdx < 0) return false
        val oldTk = taiKhoans[tkIdx]

        val cleanPhone = normalizePhoneDigits(sdtDangNhapMoi).ifBlank { sdtDangNhapMoi.trim().replace(" ", "") }
        if (cleanPhone.isBlank()) return false

        val duplicate = taiKhoans.any {
            it.id != tkId && (it.username.equals(cleanPhone, ignoreCase = true) ||
                (cleanPhone.length >= 7 && normalizePhoneDigits(it.username) == cleanPhone))
        }
        if (duplicate) return false

        val cleanName = hoTenMoi.trim().ifBlank { oldTk.hoTen }
        val cleanPass = matKhauMoi.trim()
        val newPassHash = if (cleanPass.isNotBlank()) hashPassword(cleanPass) else oldTk.matKhauHash
        val newPassDisplay = if (cleanPass.isNotBlank()) cleanPass else oldTk.matKhauHienThi
        val newEmail = emailMoi?.trim()?.lowercase() ?: oldTk.email

        val updatedTk = oldTk.copy(
            username = cleanPhone,
            hoTen = cleanName,
            matKhauHash = newPassHash,
            matKhauHienThi = newPassDisplay,
            email = newEmail
        )
        taiKhoans[tkIdx] = updatedTk
        if (currentUser?.id == tkId) {
            currentUser = updatedTk
        }

        if (oldTk.nvId.isNotBlank()) {
            val nvIdx = nvs.indexOfFirst { it.id == oldTk.nvId }
            if (nvIdx >= 0) {
                val oldNv = nvs[nvIdx]
                nvs[nvIdx] = oldNv.copy(
                    ten = cleanName,
                    sdt = cleanPhone,
                    gt = gtMoi.trim().ifBlank { oldNv.gt },
                    gc = ghiChuMoi.trim()
                )
            }
        }

        saveToPrefs()
        return true
    }

    fun toggleMacAdminChoTaiKhoan(tkId: String, capAdmin: Boolean): Boolean {
        if (!currentUser.isAdmin()) return false
        val idx = taiKhoans.indexOfFirst { it.id == tkId }
        if (idx < 0) return false

        if (!capAdmin) {
            val soAdminConLai = taiKhoans.count { it.id != tkId && it.isAdmin() }
            if (soAdminConLai == 0) return false
        }

        val tk = taiKhoans[idx]
        val updated = tk.copy(quyen = if (capAdmin) VaiTro.OWNER else VaiTro.STAFF)
        taiKhoans[idx] = updated
        if (currentUser?.id == tkId) currentUser = updated
        saveToPrefs()
        return true
    }

    fun toggleQuyenNhanVien(tkId: String, quyenHan: QuyenHan, enabled: Boolean) {
        if (!currentUser.isAdmin()) return
        val idx = taiKhoans.indexOfFirst { it.id == tkId }
        if (idx >= 0) {
            val tk = taiKhoans[idx]
            val updatedSet = tk.cacQuyenDuocCap.toMutableSet()
            if (enabled) updatedSet.add(quyenHan) else updatedSet.remove(quyenHan)
            val updatedTk = tk.copy(cacQuyenDuocCap = updatedSet)
            taiKhoans[idx] = updatedTk
            if (currentUser?.id == tkId) currentUser = updatedTk
            saveToPrefs()
        }
    }

    fun datTatCaQuyenNhanVien(tkId: String, capHet: Boolean) {
        if (!currentUser.isAdmin()) return
        val idx = taiKhoans.indexOfFirst { it.id == tkId }
        if (idx >= 0) {
            val tk = taiKhoans[idx]
            val updatedTk = tk.copy(
                cacQuyenDuocCap = if (capHet) QuyenHan.entries.toSet() else emptySet()
            )
            taiKhoans[idx] = updatedTk
            if (currentUser?.id == tkId) currentUser = updatedTk
            saveToPrefs()
        }
    }

    fun xoaNhanVien(nvId: String) {
        if (!currentUser.isAdmin()) return
        val linkedTk = taiKhoans.firstOrNull { it.nvId == nvId }
        if (linkedTk != null && linkedTk.id == currentUser?.id) return
        if (!deletedIds.contains(nvId)) deletedIds.add(nvId)
        taiKhoans.filter { it.nvId == nvId && it.id != "tk_admin" }.forEach {
            if (!deletedIds.contains(it.id)) deletedIds.add(it.id)
        }
        nvs.removeAll { it.id == nvId }
        taiKhoans.removeAll { it.nvId == nvId && it.id != "tk_admin" }
        saveToPrefs()
    }

    fun xoaTaiKhoanTheoId(tkId: String): Boolean {
        if (!currentUser.isAdmin()) return false
        val target = taiKhoans.firstOrNull { it.id == tkId } ?: return false
        if (target.id == currentUser?.id || target.id == "tk_admin") return false
        if (!deletedIds.contains(tkId)) deletedIds.add(tkId)
        if (target.nvId.isNotBlank()) {
            if (!deletedIds.contains(target.nvId)) deletedIds.add(target.nvId)
            nvs.removeAll { it.id == target.nvId }
        }
        taiKhoans.removeAll { it.id == tkId }
        val accountChatKey = getAccountChatKey(target)
        accountChatCache.remove(accountChatKey)
        runCatching { getAccountVaultFile(accountChatKey).delete() }
        prefs.edit().remove("${KEY_GEHIHI_CHAT_ACCOUNT_PREFIX}$accountChatKey").apply()
        saveToPrefs()
        return true
    }

    // =========================================================================
    // 3. KHÁCH HÀNG & ĐĂNG KÝ GÓI
    // =========================================================================
    fun themKhachHang(ten: String, sdt: String): KH? {
        if (currentUser == null) return null
        val cleanPhone = sdt.trim()
        // Nếu đã có khách trùng số điện thoại (định danh SĐT), cập nhật tên hoặc trả về khách đó
        if (cleanPhone.filter { it.isDigit() }.length >= 8) {
            val existingIdx = khs.indexOfFirst {
                it.sdt.filter { c -> c.isDigit() } == cleanPhone.filter { c -> c.isDigit() }
            }
            if (existingIdx >= 0) {
                val updated = khs[existingIdx].copy(ten = ten.trim().ifBlank { khs[existingIdx].ten })
                khs[existingIdx] = updated
                saveToPrefs()
                return updated
            }
        }
        val kh = KH(id = "kh_${shortId()}", ten = ten.trim(), sdt = cleanPhone)
        khs.add(0, kh)
        saveToPrefs()
        return kh
    }

    fun suaKhachHang(khId: String, tenMoi: String, sdtMoi: String): Boolean {
        if (!currentUser.hasPermission(QuyenHan.CAN_MANAGE_CUSTOMERS)) return false
        val idx = khs.indexOfFirst { it.id == khId }
        if (idx < 0) return false
        khs[idx] = khs[idx].copy(
            ten = tenMoi.trim().ifBlank { khs[idx].ten },
            sdt = sdtMoi.trim()
        )
        saveToPrefs()
        return true
    }

    fun xoaKhachHang(khId: String): Boolean {
        if (!currentUser.hasPermission(QuyenHan.CAN_MANAGE_CUSTOMERS)) return false
        khs.removeAll { it.id == khId }
        dks.removeAll { it.khId == khId }
        saveToPrefs()
        return true
    }

    /**
     * Tra cứu lịch sử làm dịch vụ của một khách hàng theo ID hoặc Số điện thoại chuẩn hóa.
     * Trả về danh sách vé sắp xếp theo ngày và giờ bắt đầu giảm dần.
     */
    fun layLichSuDichVuCuaKhach(khId: String, sdt: String = ""): List<Luot> {
        val cleanDigits = normalizePhoneDigits(sdt)
        return luots.filter { ve ->
            (khId.isNotBlank() && ve.khId == khId) ||
                (cleanDigits.length >= 8 && normalizePhoneDigits(ve.khSdt) == cleanDigits)
        }.sortedWith(compareByDescending<Luot> { it.ngay }.thenByDescending { it.tgbd })
    }

    fun dangKyGoiChoKhach(khId: String, goiId: String, giaTuyChinh: Long? = null): DK? {
        if (currentUser == null) return null
        val kh = khs.firstOrNull { it.id == khId } ?: return null
        val goi = gois.firstOrNull { it.id == goiId } ?: return null
        val soTienThu = giaTuyChinh?.coerceAtLeast(0L) ?: goi.gia
        val dk = DK(
            id = "dk_${shortId()}",
            khId = kh.id,
            goiId = goi.id,
            ngay = todayDateStr(),
            daDung = false,
            luotDaDung = 0
        )
        dks.add(0, dk)
        tcs.add(
            0,
            TC(
                id = "tc_${shortId()}",
                loai = LoaiTC.THU,
                tien = soTienThu,
                lyDo = "Đăng ký gói ${goi.ten} - KH ${kh.ten} (${kh.sdt})",
                ngay = todayDateStr()
            )
        )
        saveToPrefs()
        return dk
    }

    /**
     * Cho phép Admin (hoặc người có quyền khách hàng) sửa trực tiếp tiến độ số buổi đã dùng của gói khách hàng
     */
    fun suaDangKyGoiKhach(
        dkId: String,
        luotDaDungMoi: Int,
        ngayMoi: String? = null
    ): Boolean {
        if (!currentUser.hasPermission(QuyenHan.CAN_MANAGE_CUSTOMERS)) return false
        val idx = dks.indexOfFirst { it.id == dkId }
        if (idx < 0) return false
        val oldDk = dks[idx]
        val goi = gois.firstOrNull { it.id == oldDk.goiId }
        val maxBuoi = goi?.soBuoi ?: 999
        val clampedUsed = luotDaDungMoi.coerceIn(0, maxBuoi)
        dks[idx] = oldDk.copy(
            luotDaDung = clampedUsed,
            daDung = clampedUsed >= maxBuoi,
            ngay = ngayMoi?.trim()?.takeIf { it.isNotBlank() } ?: oldDk.ngay
        )
        saveToPrefs()
        return true
    }

    fun xoaDangKyGoiKhach(dkId: String): Boolean {
        if (!currentUser.hasPermission(QuyenHan.CAN_MANAGE_CUSTOMERS)) return false
        val removed = dks.any { it.id == dkId }
        if (removed) {
            if (!deletedIds.contains(dkId)) deletedIds.add(dkId)
            dks.removeAll { it.id == dkId }
            saveToPrefs()
        }
        return removed
    }

    // =========================================================================
    // 4. DỊCH VỤ LẺ & GÓI LIỆU TRÌNH
    // =========================================================================
    fun luuDichVu(
        id: String?,
        ten: String,
        phut: Int,
        gia: Long,
        moTa: String,
        chietKhauVnd: Long,
        giamGiaVnd: Long = 0L,
        khuyenMaiMoTa: String = ""
    ): DV? {
        if (!currentUser.hasPermission(QuyenHan.CAN_MANAGE_SERVICES)) return null
        val cleanGia = gia.coerceAtLeast(0L)
        val cleanDiscount = giamGiaVnd.coerceIn(0L, cleanGia)
        val cleanPromoDesc = khuyenMaiMoTa.trim()
        if (id == null) {
            val newDv = DV(
                id = "dv_${shortId()}",
                ten = ten.trim(),
                phut = phut.coerceAtLeast(5),
                gia = cleanGia,
                moTa = moTa.trim(),
                chietKhauVnd = chietKhauVnd.coerceAtLeast(0L),
                giamGiaVnd = cleanDiscount,
                khuyenMaiMoTa = cleanPromoDesc
            )
            dvs.add(0, newDv)
            saveToPrefs()
            return newDv
        } else {
            val idx = dvs.indexOfFirst { it.id == id }
            if (idx >= 0) {
                val updated = dvs[idx].copy(
                    ten = ten.trim(),
                    phut = phut.coerceAtLeast(5),
                    gia = cleanGia,
                    moTa = moTa.trim(),
                    chietKhauVnd = chietKhauVnd.coerceAtLeast(0L),
                    giamGiaVnd = cleanDiscount,
                    khuyenMaiMoTa = cleanPromoDesc
                )
                dvs[idx] = updated
                saveToPrefs()
                return updated
            }
            return dvs.firstOrNull()
        }
    }

    fun xoaDichVu(dvId: String) {
        if (!currentUser.hasPermission(QuyenHan.CAN_MANAGE_SERVICES)) return
        if (!deletedIds.contains(dvId)) deletedIds.add(dvId)
        dvs.removeAll { it.id == dvId }
        saveToPrefs()
    }

    fun luuGoiLieuTrinh(
        id: String?,
        ten: String,
        dvIds: List<String>,
        soBuoi: Int,
        gia: Long,
        chiTietLuot: String = "",
        dvTangKem: String = ""
    ): Goi? {
        if (!currentUser.hasPermission(QuyenHan.CAN_MANAGE_SERVICES)) return null
        val actualDvIds = dvIds.ifEmpty { listOfNotNull(dvs.firstOrNull()?.id) }
        val cleanBuoi = soBuoi.coerceAtLeast(1)
        val cleanGia = gia.coerceAtLeast(0L)
        val cleanTangKem = dvTangKem.trim()
        val finalChiTietLuot = chiTietLuot.trim().ifBlank { "${actualDvIds.firstOrNull().orEmpty()}:$cleanBuoi" }
        return if (id == null) {
            val goi = Goi(
                id = "goi_${shortId()}",
                ten = ten.trim(),
                dvIds = actualDvIds,
                soBuoi = cleanBuoi,
                gia = cleanGia,
                chiTietLuot = finalChiTietLuot,
                dvTangKem = cleanTangKem
            )
            gois.add(0, goi)
            saveToPrefs()
            goi
        } else {
            val idx = gois.indexOfFirst { it.id == id }
            if (idx >= 0) {
                val updated = gois[idx].copy(
                    ten = ten.trim().ifBlank { gois[idx].ten },
                    dvIds = actualDvIds,
                    soBuoi = cleanBuoi,
                    gia = cleanGia,
                    chiTietLuot = finalChiTietLuot,
                    dvTangKem = cleanTangKem
                )
                gois[idx] = updated
                saveToPrefs()
                updated
            } else null
        }
    }

    fun themGoiLieuTrinh(ten: String, dvIds: List<String>, soBuoi: Int, gia: Long, dvTangKem: String = ""): Goi? {
        return luuGoiLieuTrinh(null, ten, dvIds, soBuoi, gia, "", dvTangKem)
    }

    fun xoaGoiLieuTrinh(goiId: String) {
        if (!currentUser.hasPermission(QuyenHan.CAN_MANAGE_SERVICES)) return
        if (!deletedIds.contains(goiId)) deletedIds.add(goiId)
        gois.removeAll { it.id == goiId }
        saveToPrefs()
    }

    internal fun effectiveServiceQuantities(
        dvIds: List<String>,
        dvSoLuong: Map<String, Double> = emptyMap()
    ): Map<String, Double> {
        val counts = dvIds.groupingBy { it }.eachCount()
        val result = linkedMapOf<String, Double>()
        counts.forEach { (id, count) ->
            val explicit = dvSoLuong[id]
            val qty = if (explicit != null && !explicit.isNaN()) {
                (kotlin.math.round(explicit * 2.0) / 2.0).coerceAtLeast(0.5)
            } else {
                count.toDouble()
            }
            result[id] = qty
        }
        return result
    }

    fun tinhThoiLuongPhut(
        dvIds: List<String>,
        dvSoLuong: Map<String, Double> = emptyMap()
    ): Int {
        val total = effectiveServiceQuantities(dvIds, dvSoLuong).entries.sumOf { (id, qty) ->
            val phut = dvs.firstOrNull { it.id == id }?.phut ?: 0
            (phut * qty).roundToInt()
        }
        return total.coerceIn(0, 300)
    }

    fun tinhGiaTienDichVuVe(
        dvIds: List<String>,
        dvSoLuong: Map<String, Double> = emptyMap()
    ): Long {
        return effectiveServiceQuantities(dvIds, dvSoLuong).entries.sumOf { (id, qty) ->
            val dv = dvs.firstOrNull { it.id == id }
            val unitPrice = dv?.giaSauKhuyenMai() ?: 0L
            (unitPrice * qty).roundToLong()
        }
    }

    // =========================================================================
    // 5. VẬN HÀNH VÉ (LUOT) — HỖ TRỢ DỊCH VỤ LẺ, TRỪ GÓI (LT), TẶNG KÈM 🎁, DV NGOÀI & SNAPSHOT KẾ TOÁN
    // =========================================================================
    fun moVeMoi(
        khId: String = "",
        nvId: String,
        selectedDvIds: List<String>,
        dkId: String = "",
        tgbd: String = nowTimeStr(),
        dvNgoai: String = "",
        thuTuyChinh: Long? = null,
        hoaHongTuyChinh: Long? = null,
        khTen: String = "",
        khSdt: String = "",
        dvSoLuong: Map<String, Double> = emptyMap(),
        batHenGio: Boolean = true
    ): Luot? {
        if (nvId.isBlank()) return null
        val cleanDvNgoai = dvNgoai.trim()
        val actualDvIds: List<String>
        val duKienThu: Long

        val existingKh = if (khId.isNotBlank()) khs.firstOrNull { it.id == khId } else null
        val effectiveKhTen = khTen.trim().ifBlank { existingKh?.ten ?: "Khách lẻ" }
        val effectiveKhSdt = khSdt.trim().ifBlank { existingKh?.sdt ?: "" }

        if (dkId.isNotBlank()) {
            val dkIdx = dks.indexOfFirst { it.id == dkId }
            if (dkIdx < 0) return null
            val dk = dks[dkIdx]
            val goi = gois.firstOrNull { it.id == dk.goiId } ?: return null
            if (dk.daDung || dk.luotDaDung >= goi.soBuoi) return null

            val newCount = dk.luotDaDung + 1
            dks[dkIdx] = dk.copy(
                luotDaDung = newCount,
                daDung = newCount >= goi.soBuoi
            )
            actualDvIds = selectedDvIds.ifEmpty { goi.dvIds }
            duKienThu = thuTuyChinh?.coerceAtLeast(0L) ?: 0L
        } else {
            val fallbackDvIds = if (selectedDvIds.isEmpty() && cleanDvNgoai.isBlank()) {
                listOfNotNull(dvs.firstOrNull()?.id)
            } else {
                selectedDvIds
            }
            if (fallbackDvIds.isEmpty() && cleanDvNgoai.isBlank()) return null
            actualDvIds = fallbackDvIds
            duKienThu = thuTuyChinh?.coerceAtLeast(0L)
                ?: tinhGiaTienDichVuVe(actualDvIds, dvSoLuong)
        }

        val normalizedQtyMap = dvSoLuong.entries
            .filter { (id, qty) -> id in actualDvIds && !qty.isNaN() }
            .associate { (id, qty) -> id to (kotlin.math.round(qty * 2.0) / 2.0).coerceAtLeast(0.5) }
        val totalMinutes = tinhThoiLuongPhut(actualDvIds, normalizedQtyMap)
        val targetEndMs = if (batHenGio && totalMinutes in 1..300) {
            System.currentTimeMillis() + totalMinutes * 60_000L
        } else null

        val luot = Luot(
            id = "ve_${shortId()}",
            khId = khId,
            nvId = nvId,
            dvIds = actualDvIds,
            dkId = dkId,
            tgbd = tgbd.ifBlank { nowTimeStr() },
            tgkt = "",
            thu = duKienThu,
            daXacNhan = false,
            ngay = todayDateStr(),
            dvNgoai = cleanDvNgoai,
            hoaHongChot = hoaHongTuyChinh?.coerceAtLeast(0L),
            khTen = effectiveKhTen,
            khSdt = effectiveKhSdt,
            dvSoLuong = normalizedQtyMap,
            henGioKetThucMs = targetEndMs,
            daCanhBao5Phut = false,
            daCanhBaoHetGio = false,
            henGioDaHuy = false
        )
        luots.add(0, luot)
        saveToPrefs()
        return luot
    }

    fun huyHenGioVe(luotId: String) {
        val idx = luots.indexOfFirst { it.id == luotId }
        if (idx < 0) return
        val ve = luots[idx]
        if (!ve.dangLam) return
        luots[idx] = ve.copy(henGioDaHuy = true)
        TimerNotificationHelper.cancelTicketNotification(appContext, ve.id)
        saveToPrefs()
    }

    fun dieuChinhHenGioVe(luotId: String, deltaPhut: Int) {
        val idx = luots.indexOfFirst { it.id == luotId }
        if (idx < 0) return
        val ve = luots[idx]
        if (!ve.dangLam || ve.henGioDaHuy) return
        val now = System.currentTimeMillis()
        val baseEnd = ve.henGioKetThucMs ?: now
        val nextEnd = (baseEnd + deltaPhut * 60_000L).coerceAtLeast(now + 60_000L)
        val remaining = nextEnd - now
        luots[idx] = ve.copy(
            henGioKetThucMs = nextEnd,
            daCanhBao5Phut = remaining <= 300_000L && ve.daCanhBao5Phut,
            daCanhBaoHetGio = false
        )
        saveToPrefs()
    }

    fun kiemTraCanhBaoHenGio(nowMs: Long = System.currentTimeMillis()): List<TimerAlertEvent> {
        val events = mutableListOf<TimerAlertEvent>()
        var changed = false
        for (i in luots.indices) {
            val ve = luots[i]
            val targetEnd = ve.henGioKetThucMs ?: continue
            if (!ve.dangLam || ve.henGioDaHuy) continue
            val remainingMs = targetEnd - nowMs
            val khDisplay = khs.firstOrNull { it.id == ve.khId }?.ten
                ?: ve.khTen.ifBlank { "Khách lẻ" }
            if (remainingMs <= 0L && !ve.daCanhBaoHetGio) {
                luots[i] = ve.copy(daCanhBaoHetGio = true, daCanhBao5Phut = true)
                events.add(TimerAlertEvent(ve.id, khDisplay, ve.nvId, TimerAlertType.EXPIRED))
                changed = true
            } else if (remainingMs in 1L..300_000L && !ve.daCanhBao5Phut) {
                luots[i] = ve.copy(daCanhBao5Phut = true)
                events.add(TimerAlertEvent(ve.id, khDisplay, ve.nvId, TimerAlertType.WARNING_5_MIN))
                changed = true
            }
        }
        if (changed) {
            saveToPrefs()
        }
        return events
    }

    fun hoanThanhVe(
        luotId: String,
        tgktInput: String,
        thucThu: Long,
        luuKhach: Boolean = false,
        tenKhachMoi: String? = null,
        sdtKhachMoi: String? = null
    ) {
        val idx = luots.indexOfFirst { it.id == luotId }
        if (idx < 0) return
        val cur = luots[idx]
        if (!cur.dangLam && !currentUser.canModifyCompletedTicket(cur)) return

        var updatedKhId = cur.khId
        var updatedKhTen = cur.khTen
        var updatedKhSdt = cur.khSdt

        if (luuKhach) {
            val cleanName = tenKhachMoi?.trim()?.takeIf { it.isNotBlank() }
                ?: cur.khTen.takeIf { it.isNotBlank() }
                ?: khs.firstOrNull { it.id == cur.khId }?.ten
                ?: "Khách mới"
            val cleanPhone = sdtKhachMoi?.trim()?.takeIf { it.isNotBlank() }
                ?: cur.khSdt.takeIf { it.isNotBlank() }
                ?: khs.firstOrNull { it.id == cur.khId }?.sdt
                ?: ""
            val savedKh = themKhachHang(cleanName, cleanPhone)
            if (savedKh != null) {
                updatedKhId = savedKh.id
                updatedKhTen = savedKh.ten
                updatedKhSdt = savedKh.sdt
            }
        } else {
            if (!tenKhachMoi.isNullOrBlank()) updatedKhTen = tenKhachMoi.trim()
            if (!sdtKhachMoi.isNullOrBlank()) updatedKhSdt = sdtKhachMoi.trim()
        }

        val finalTgkt = if (currentUser.hasPermission(QuyenHan.CAN_EDIT_TIME) && tgktInput.isNotBlank()) {
            tgktInput.trim()
        } else {
            nowTimeStr()
        }
        luots[idx] = cur.copy(
            khId = updatedKhId,
            khTen = updatedKhTen,
            khSdt = updatedKhSdt,
            tgkt = finalTgkt,
            thu = if (cur.dungGoi && !currentUser.isAdmin()) 0L else thucThu.coerceAtLeast(0L)
        )
        TimerNotificationHelper.cancelTicketNotification(appContext, cur.id)
        saveToPrefs()
    }

    fun capNhatGioVaTienVe(
        luotId: String,
        tgbdMoi: String,
        tgktMoi: String,
        thuMoi: Long? = null,
        hoaHongMoi: Long? = null
    ) {
        val idx = luots.indexOfFirst { it.id == luotId }
        if (idx < 0) return
        val ve = luots[idx]

        if (!ve.dangLam && !currentUser.canModifyCompletedTicket(ve)) return
        if (ve.dangLam && !currentUser.hasPermission(QuyenHan.CAN_EDIT_TIME) && !currentUser.isAdmin()) return

        val newThu = if (thuMoi != null) {
            if (ve.dungGoi && !currentUser.isAdmin()) 0L else thuMoi.coerceAtLeast(0L)
        } else ve.thu

        val newHhChot = hoaHongMoi?.coerceAtLeast(0L) ?: ve.hoaHongChot
        val updatedVe = ve.copy(
            tgbd = tgbdMoi.trim().ifBlank { ve.tgbd },
            tgkt = tgktMoi.trim(),
            thu = newThu,
            hoaHongChot = newHhChot
        )
        luots[idx] = updatedVe
        if (updatedVe.daXacNhan) {
            dongBoPhieuThuChiCuaVeDaChot(idx, updatedVe)
        }
        if (updatedVe.tgkt.isNotBlank()) {
            TimerNotificationHelper.cancelTicketNotification(appContext, updatedVe.id)
        }
        saveToPrefs()
    }

    /**
     * Dành cho Admin hoặc trợ lý gehihi sửa toàn diện bất kỳ vé nào (Khách, KTV, Dịch vụ, DV ngoài, Giờ, Ngày ca, Giá thu, Hoa hồng KTV).
     * Nếu vé đã chốt, tự động cập nhật đồng bộ cả phiếu THU vé khách và phiếu CHI hoa hồng trong Sổ quỹ và Bảng lương!
     */
    fun suaToanBoVeAdmin(
        veId: String,
        khIdMoi: String? = null,
        nvIdMoi: String? = null,
        dvIdsMoi: List<String>? = null,
        dkIdMoi: String? = null,
        dvNgoaiMoi: String? = null,
        tgbdMoi: String? = null,
        tgktMoi: String? = null,
        ngayMoi: String? = null,
        thuMoi: Long? = null,
        hoaHongMoi: Long? = null,
        dvSoLuongMoi: Map<String, Double>? = null
    ): Luot? {
        val idx = luots.indexOfFirst { it.id == veId }
        if (idx < 0) return null
        val ve = luots[idx]
        if (!currentUser.isAdmin() && !currentUser.canModifyCompletedTicket(ve)) return null

        val finalDvIds = dvIdsMoi ?: ve.dvIds
        val finalDvSoLuong = when {
            dvSoLuongMoi != null -> dvSoLuongMoi.entries
                .filter { (id, qty) -> id in finalDvIds && !qty.isNaN() }
                .associate { (id, qty) -> id to (kotlin.math.round(qty * 2.0) / 2.0).coerceAtLeast(0.5) }
            dvIdsMoi != null -> ve.dvSoLuong.filterKeys { it in finalDvIds }
            else -> ve.dvSoLuong
        }
        val finalDkId = dkIdMoi ?: ve.dkId
        val finalDvNgoai = dvNgoaiMoi?.trim() ?: ve.dvNgoai
        val finalThu = thuMoi?.coerceAtLeast(0L) ?: when {
            dvIdsMoi != null || dvSoLuongMoi != null -> if (finalDkId.isNotBlank()) 0L else tinhGiaTienDichVuVe(finalDvIds, finalDvSoLuong)
            else -> ve.thu
        }

        val finalHoaHongChot: Long? = when {
            hoaHongMoi != null -> hoaHongMoi.coerceAtLeast(0L)
            dvIdsMoi != null || dvSoLuongMoi != null -> effectiveServiceQuantities(finalDvIds, finalDvSoLuong).entries.sumOf { (id, qty) ->
                val ck = dvs.firstOrNull { it.id == id }?.chietKhauVnd ?: 0L
                (ck * qty).roundToLong()
            }
            else -> ve.hoaHongChot
        }

        val finalTgbd = tgbdMoi?.trim()?.takeIf { it.isNotBlank() } ?: ve.tgbd
        val finalTgkt = tgktMoi?.trim() ?: ve.tgkt

        var updatedHenGioKetThucMs = ve.henGioKetThucMs
        var updatedWarn5 = ve.daCanhBao5Phut
        var updatedExpired = ve.daCanhBaoHetGio
        if (finalTgkt.isBlank() && !ve.henGioDaHuy && ve.henGioKetThucMs != null &&
            (tgbdMoi != null || dvIdsMoi != null || dvSoLuongMoi != null)
        ) {
            val oldMinutes = tinhThoiLuongPhut(ve.dvIds, ve.dvSoLuong)
            val baseStartMs = if (oldMinutes > 0) {
                ve.henGioKetThucMs - oldMinutes * 60_000L
            } else {
                System.currentTimeMillis()
            }
            val startShiftMs = runCatching {
                val pOld = ve.tgbd.trim().split(":")
                val pNew = finalTgbd.trim().split(":")
                if (pOld.size >= 2 && pNew.size >= 2) {
                    val mOld = pOld[0].toInt() * 60 + pOld[1].toInt()
                    val mNew = pNew[0].toInt() * 60 + pNew[1].toInt()
                    (mNew - mOld) * 60_000L
                } else 0L
            }.getOrDefault(0L)
            val newTotalMinutes = tinhThoiLuongPhut(finalDvIds, finalDvSoLuong)
            updatedHenGioKetThucMs = if (newTotalMinutes in 1..300) {
                (baseStartMs + startShiftMs) + newTotalMinutes * 60_000L
            } else {
                null
            }
            val nowMs = System.currentTimeMillis()
            val rem = updatedHenGioKetThucMs?.minus(nowMs) ?: Long.MAX_VALUE
            updatedWarn5 = rem in 1L..300_000L && ve.daCanhBao5Phut
            updatedExpired = rem <= 0L && ve.daCanhBaoHetGio
        } else if (finalTgkt.isNotBlank()) {
            TimerNotificationHelper.cancelTicketNotification(appContext, ve.id)
        }

        val updated = ve.copy(
            khId = khIdMoi?.takeIf { it.isNotBlank() } ?: ve.khId,
            nvId = nvIdMoi?.takeIf { it.isNotBlank() } ?: ve.nvId,
            dvIds = finalDvIds,
            dkId = finalDkId,
            dvNgoai = finalDvNgoai,
            tgbd = finalTgbd,
            tgkt = finalTgkt,
            ngay = ngayMoi?.trim()?.takeIf { it.isNotBlank() } ?: ve.ngay,
            thu = finalThu,
            hoaHongChot = finalHoaHongChot,
            dvSoLuong = finalDvSoLuong,
            henGioKetThucMs = updatedHenGioKetThucMs,
            daCanhBao5Phut = updatedWarn5,
            daCanhBaoHetGio = updatedExpired
        )
        luots[idx] = updated
        if (updated.daXacNhan) {
            dongBoPhieuThuChiCuaVeDaChot(idx, updated)
        }
        saveToPrefs()
        return luots[idx]
    }

    private fun taoLyDoPhieuThuVe(ve: Luot): String {
        val tenKtv = nvs.firstOrNull { it.id == ve.nvId }?.ten ?: "KTV"
        val tenKh = khs.firstOrNull { it.id == ve.khId }?.ten ?: ve.khTen.ifBlank { "Khách lẻ" }
        val tenDv = tenDichVuCuaVe(ve)
        return "Thu vé khách — Khách $tenKh ($tenDv, NV $tenKtv)"
    }

    private fun taoLyDoPhieuChiHoaHong(ve: Luot): String {
        val tenKtv = nvs.firstOrNull { it.id == ve.nvId }?.ten ?: "KTV"
        val tenKh = khs.firstOrNull { it.id == ve.khId }?.ten ?: ve.khTen.ifBlank { "Khách" }
        return if (ve.dungGoi) {
            "Chiết khấu DV trong gói liệu trình — NV $tenKtv (Khách $tenKh)"
        } else {
            "Chiết khấu DV lẻ — NV $tenKtv (Khách $tenKh)"
        }
    }

    /**
     * Kiểm tra một phiếu Sổ quỹ có phải là phiếu THU tự động từ vé khách hay không
     */
    fun laPhieuThuTuVe(tc: TC): Boolean {
        if (tc.loai != LoaiTC.THU) return false
        return tc.lyDo.startsWith("Thu vé khách", ignoreCase = true) ||
            tc.lyDo.startsWith("Thu vé lẻ", ignoreCase = true) ||
            luots.any { it.phieuThuVeId == tc.id }
    }

    /**
     * Kiểm tra một phiếu Sổ quỹ có phải là phiếu CHI hoa hồng / chiết khấu cho KTV hay không
     */
    fun laPhieuChiHoaHongKtv(tc: TC): Boolean {
        if (tc.loai != LoaiTC.CHI) return false
        return tc.lyDo.contains("Chiết khấu DV", ignoreCase = true) ||
            tc.lyDo.contains("Hoa hồng KTV", ignoreCase = true) ||
            tc.lyDo.contains("Hoa hồng nhân viên", ignoreCase = true) ||
            luots.any { it.phieuChiHoaHongId == tc.id }
    }

    /**
     * Tự động đồng bộ cả phiếu THU vé khách (nếu thu > 0đ) và phiếu CHI hoa hồng KTV (nếu hoa hồng > 0đ)
     * cho một vé đã chốt trong Sổ quỹ (tcs).
     */
    private fun dongBoPhieuThuChiCuaVeDaChot(luotIdx: Int, veInput: Luot) {
        var ve = veInput
        val ngayChuan = ve.ngay.ifBlank { todayDateStr() }

        // 1. ĐỒNG BỘ PHIẾU THU VÉ KHÁCH (+150.000đ...)
        val tienThu = ve.thu.coerceAtLeast(0L)
        val lyDoThuChuan = taoLyDoPhieuThuVe(ve)
        val existingThuIdx = if (ve.phieuThuVeId.isNotBlank()) {
            tcs.indexOfFirst { it.id == ve.phieuThuVeId }
        } else {
            val tenKtv = nvs.firstOrNull { it.id == ve.nvId }?.ten.orEmpty()
            val tenKh = khs.firstOrNull { it.id == ve.khId }?.ten.orEmpty()
            tcs.indexOfFirst { tc ->
                tc.loai == LoaiTC.THU &&
                    tc.ngay == ngayChuan &&
                    tc.tien == tienThu &&
                    tc.lyDo.startsWith("Thu vé khách", ignoreCase = true) &&
                    (tenKh.isBlank() || tc.lyDo.contains(tenKh, ignoreCase = true)) &&
                    (tenKtv.isBlank() || tc.lyDo.contains(tenKtv, ignoreCase = true)) &&
                    luots.none { l -> l.id != ve.id && l.phieuThuVeId == tc.id }
            }
        }

        if (tienThu > 0L) {
            if (existingThuIdx >= 0) {
                val oldThu = tcs[existingThuIdx]
                tcs[existingThuIdx] = oldThu.copy(
                    loai = LoaiTC.THU,
                    tien = tienThu,
                    lyDo = lyDoThuChuan,
                    ngay = ngayChuan
                )
                if (ve.phieuThuVeId != oldThu.id) {
                    ve = ve.copy(phieuThuVeId = oldThu.id)
                }
            } else {
                val newThuId = "tc_thu_${ve.id.removePrefix("ve_")}"
                tcs.removeAll { it.id == newThuId }
                tcs.add(
                    0,
                    TC(
                        id = newThuId,
                        loai = LoaiTC.THU,
                        tien = tienThu,
                        lyDo = lyDoThuChuan,
                        ngay = ngayChuan
                    )
                )
                ve = ve.copy(phieuThuVeId = newThuId)
            }
        } else if (existingThuIdx >= 0) {
            val removedId = tcs[existingThuIdx].id
            if (!deletedIds.contains(removedId)) deletedIds.add(removedId)
            tcs.removeAt(existingThuIdx)
            ve = ve.copy(phieuThuVeId = "")
        }

        // 2. ĐỒNG BỘ PHIẾU CHI HOA HỒNG KTV (-70.000đ...)
        var hoaHong = tinhHoaHongVe(ve)
        val lyDoChiChuan = taoLyDoPhieuChiHoaHong(ve)
        val existingChiIdx = if (ve.phieuChiHoaHongId.isNotBlank()) {
            tcs.indexOfFirst { it.id == ve.phieuChiHoaHongId }
        } else {
            val tenKtv = nvs.firstOrNull { it.id == ve.nvId }?.ten.orEmpty()
            val tenKh = khs.firstOrNull { it.id == ve.khId }?.ten.orEmpty()
            tcs.indexOfFirst { tc ->
                tc.loai == LoaiTC.CHI &&
                    tc.ngay == ngayChuan &&
                    (tenKtv.isNotBlank() && tc.lyDo.contains(tenKtv, ignoreCase = true)) &&
                    (tenKh.isBlank() || tc.lyDo.contains(tenKh, ignoreCase = true)) &&
                    (tc.lyDo.contains("Hoa hồng", ignoreCase = true) || tc.lyDo.contains("Chiết khấu", ignoreCase = true)) &&
                    luots.none { l -> l.id != ve.id && l.phieuChiHoaHongId == tc.id }
            }
        }

        if (hoaHong == 0L && existingChiIdx >= 0 && tcs[existingChiIdx].tien > 0L && ve.hoaHongChot == null && ve.dvIds.isNotEmpty() && ve.dvIds.none { id -> dvs.any { it.id == id } }) {
            // Giữ lại phiếu chi hoa hồng lịch sử nếu vé cũ tham chiếu dịch vụ đã xóa khỏi menu hiện tại
            val legacyChi = tcs[existingChiIdx]
            hoaHong = legacyChi.tien
            ve = ve.copy(phieuChiHoaHongId = legacyChi.id, hoaHongChot = legacyChi.tien)
        }

        if (hoaHong > 0L) {
            if (existingChiIdx >= 0) {
                val oldChi = tcs[existingChiIdx]
                tcs[existingChiIdx] = oldChi.copy(
                    loai = LoaiTC.CHI,
                    tien = hoaHong,
                    lyDo = lyDoChiChuan,
                    ngay = ngayChuan
                )
                ve = ve.copy(phieuChiHoaHongId = oldChi.id, hoaHongChot = hoaHong)
            } else {
                val newChiId = "tc_chi_${ve.id.removePrefix("ve_")}"
                tcs.removeAll { it.id == newChiId }
                tcs.add(
                    0,
                    TC(
                        id = newChiId,
                        loai = LoaiTC.CHI,
                        tien = hoaHong,
                        lyDo = lyDoChiChuan,
                        ngay = ngayChuan
                    )
                )
                ve = ve.copy(phieuChiHoaHongId = newChiId, hoaHongChot = hoaHong)
            }
        } else if (existingChiIdx >= 0) {
            val removedId = tcs[existingChiIdx].id
            if (!deletedIds.contains(removedId)) deletedIds.add(removedId)
            tcs.removeAt(existingChiIdx)
            ve = ve.copy(phieuChiHoaHongId = "", hoaHongChot = 0L)
        }

        luots[luotIdx] = ve
    }

    /**
     * Quét toàn bộ các vé đã chốt (daXacNhan == true) để đảm bảo mọi vé lẻ có thu tiền (thu > 0đ)
     * đều có đầy đủ phiếu THU vé khách song song với phiếu CHI hoa hồng KTV trong Sổ quỹ.
     */
    fun dongBoTatCaPhieuThuChiTuVeDaChot(luuNgay: Boolean = false) {
        var modified = false
        for (i in luots.indices) {
            val ve = luots[i]
            if (ve.daXacNhan) {
                val oldThuId = ve.phieuThuVeId
                val oldChiId = ve.phieuChiHoaHongId
                val hadThuInTc = oldThuId.isNotBlank() && tcs.any { it.id == oldThuId }
                val hadChiInTc = oldChiId.isNotBlank() && tcs.any { it.id == oldChiId }
                dongBoPhieuThuChiCuaVeDaChot(i, ve)
                val updated = luots[i]
                if (updated != ve || (ve.thu > 0L && !hadThuInTc) || (tinhHoaHongVe(ve) > 0L && !hadChiInTc)) {
                    modified = true
                }
            }
        }
        if (modified && luuNgay) {
            saveToPrefs()
        }
    }

    fun xacNhanChotVe(
        luotId: String,
        luuKhach: Boolean = false,
        tenKhachMoi: String? = null,
        sdtKhachMoi: String? = null
    ): KH? {
        val idx = luots.indexOfFirst { it.id == luotId }
        if (idx < 0) return null
        val ve = luots[idx]
        if (!currentUser.canModifyCompletedTicket(ve)) return null
        if (ve.daXacNhan) return null

        var updatedKhId = ve.khId
        var updatedKhTen = ve.khTen
        var updatedKhSdt = ve.khSdt
        var resultKh: KH? = null

        if (luuKhach) {
            val targetName = tenKhachMoi?.trim()?.takeIf { it.isNotBlank() }
                ?: ve.khTen.takeIf { it.isNotBlank() }
                ?: khs.firstOrNull { it.id == ve.khId }?.ten
                ?: "Khách mới"
            val targetPhone = sdtKhachMoi?.trim()?.takeIf { it.isNotBlank() }
                ?: ve.khSdt.takeIf { it.isNotBlank() }
                ?: khs.firstOrNull { it.id == ve.khId }?.sdt
                ?: ""

            resultKh = themKhachHang(targetName, targetPhone)
            if (resultKh != null) {
                updatedKhId = resultKh.id
                updatedKhTen = resultKh.ten
                updatedKhSdt = resultKh.sdt
            }
        } else {
            if (!tenKhachMoi.isNullOrBlank()) updatedKhTen = tenKhachMoi.trim()
            if (!sdtKhachMoi.isNullOrBlank()) updatedKhSdt = sdtKhachMoi.trim()
        }

        val finalTgkt = ve.tgkt.ifBlank { nowTimeStr() }
        val hoaHong = tinhHoaHongVe(ve)
        val confirmedVe = ve.copy(
            khId = updatedKhId,
            khTen = updatedKhTen,
            khSdt = updatedKhSdt,
            tgkt = finalTgkt,
            daXacNhan = true,
            hoaHongChot = hoaHong
        )
        luots[idx] = confirmedVe
        TimerNotificationHelper.cancelTicketNotification(appContext, confirmedVe.id)
        dongBoPhieuThuChiCuaVeDaChot(idx, confirmedVe)
        saveToPrefs()
        return resultKh
    }

    fun xoaVe(luotId: String): Boolean {
        val ve = luots.firstOrNull { it.id == luotId } ?: return false
        if (!currentUser.canDeleteTicket(ve)) return false

        hoanLaiBuoiGoiNeuVeDangLam(ve)
        if (ve.phieuThuVeId.isNotBlank()) {
            if (!deletedIds.contains(ve.phieuThuVeId)) deletedIds.add(ve.phieuThuVeId)
            tcs.removeAll { it.id == ve.phieuThuVeId }
        }
        if (ve.phieuChiHoaHongId.isNotBlank()) {
            if (!deletedIds.contains(ve.phieuChiHoaHongId)) deletedIds.add(ve.phieuChiHoaHongId)
            tcs.removeAll { it.id == ve.phieuChiHoaHongId }
        }
        if (!deletedIds.contains(luotId)) deletedIds.add(luotId)
        luots.removeAll { it.id == luotId }
        TimerNotificationHelper.cancelTicketNotification(appContext, luotId)
        saveToPrefs()
        return true
    }

    /**
     * Xóa hàng loạt vé theo phạm vi (DANG_LAM / CHO_CHOT / DA_CHOT / TAT_CA) - Dành cho Admin & gehihi
     */
    fun xoaHangLoatVeAdmin(phamVi: String): Int {
        if (!currentUser.isAdmin()) return 0
        val toDelete = when (phamVi.uppercase()) {
            "DANG_LAM" -> luots.filter { it.dangLam }
            "CHO_CHOT" -> luots.filter { it.choChot }
            "DA_CHOT" -> luots.filter { it.daHoanTat }
            else -> luots.toList()
        }
        if (toDelete.isEmpty()) return 0
        toDelete.forEach { ve ->
            if (ve.dangLam) hoanLaiBuoiGoiNeuVeDangLam(ve)
            if (ve.phieuThuVeId.isNotBlank()) {
                if (!deletedIds.contains(ve.phieuThuVeId)) deletedIds.add(ve.phieuThuVeId)
                tcs.removeAll { it.id == ve.phieuThuVeId }
            }
            if (ve.phieuChiHoaHongId.isNotBlank()) {
                if (!deletedIds.contains(ve.phieuChiHoaHongId)) deletedIds.add(ve.phieuChiHoaHongId)
                tcs.removeAll { it.id == ve.phieuChiHoaHongId }
            }
        }
        val ids = toDelete.map { it.id }.toSet()
        ids.forEach { id ->
            if (!deletedIds.contains(id)) deletedIds.add(id)
            TimerNotificationHelper.cancelTicketNotification(appContext, id)
        }
        luots.removeAll { it.id in ids }
        saveToPrefs()
        return toDelete.size
    }

    private fun hoanLaiBuoiGoiNeuVeDangLam(ve: Luot) {
        if (ve.dangLam && ve.dkId.isNotBlank()) {
            val dkIdx = dks.indexOfFirst { it.id == ve.dkId }
            if (dkIdx >= 0) {
                val dk = dks[dkIdx]
                val newUsed = (dk.luotDaDung - 1).coerceAtLeast(0)
                dks[dkIdx] = dk.copy(luotDaDung = newUsed, daDung = false)
            }
        }
    }

    /**
     * Tính hoa hồng (chiết khấu VNĐ) cho nhân viên KTV:
     * - Nếu vé đã chốt hoặc đã được Admin chỉnh sửa hoa hồng riêng (hoaHongChot != null) -> trả về đúng số tiền tại thời điểm đó.
     * - Nếu chưa chốt -> cộng chietKhauVnd của tất cả DV trong vé (kể cả DV tặng kèm trong gói; DV ngoài nhập tay = 0đ).
     */
    fun tinhHoaHongVe(ve: Luot): Long {
        ve.hoaHongChot?.let { return it }
        return effectiveServiceQuantities(ve.dvIds, ve.dvSoLuong).entries.sumOf { (dvId, qty) ->
            val ck = dvs.firstOrNull { it.id == dvId }?.chietKhauVnd ?: 0L
            (ck * qty).roundToLong()
        }
    }

    /**
     * Hiển thị tên các dịch vụ trong vé (hỗ trợ gom số lượng như "2x Trị liệu 60 phút" hoặc "Xoa bóp (x0.5)", kèm "(LT)" nếu làm gói và "DV ngoài")
     */
    fun tenDichVuCuaVe(ve: Luot): String {
        val qtyMap = effectiveServiceQuantities(ve.dvIds, ve.dvSoLuong)
        val sysNames = qtyMap.entries.mapNotNull { (dvId, qty) ->
            val dv = dvs.firstOrNull { it.id == dvId } ?: return@mapNotNull null
            when {
                qty == 1.0 -> dv.ten
                qty % 1.0 == 0.0 -> "${qty.toInt()}x ${dv.ten}"
                else -> "${dv.ten} (x${formatSoLuongDichVu(qty)})"
            }
        }
        val parts = mutableListOf<String>()
        if (sysNames.isNotEmpty()) parts.add(sysNames.joinToString(", "))
        if (ve.dvNgoai.isNotBlank()) parts.add("DV ngoài: ${ve.dvNgoai}")
        val base = parts.joinToString(" + ").ifBlank {
            if (ve.dungGoi) "Gói liệu trình" else "Dịch vụ lẻ"
        }
        return if (ve.dungGoi) "$base (LT)" else base
    }

    // =========================================================================
    // 6. BÁO CÁO Ô LỊCH (CALENDAR GRID), THU NHẬP KTV & BẢNG KHÁCH HÀNG + GEHIHI SEARCH
    // =========================================================================

    /**
     * Kiểm tra một ngày (yyyy-MM-dd) có khớp với kỳ thời gian (hoặc ô lịch đang chọn) hay không
     */
    fun khopThoiGianBaoCao(dateStr: String, filter: BoLocThoiGian, refDate: String, selectedCellKey: String?): Boolean {
        val cleanDate = dateStr.trim()
        if (!selectedCellKey.isNullOrBlank() && selectedCellKey != "ALL") {
            return cleanDate.startsWith(selectedCellKey)
        }
        return matchesTimeFilter(cleanDate, filter, refDate)
    }

    private fun escapeCsvField(raw: String): String {
        val needsQuote = raw.contains(',') || raw.contains('"') || raw.contains('\n') || raw.contains('\r')
        return if (needsQuote) {
            "\"${raw.replace("\"", "\"\"")}\""
        } else {
            raw
        }
    }

    fun taoNoiDungBaoCaoCsv(
        filter: BoLocThoiGian,
        referenceDate: String = todayDateStr(),
        selectedCellKey: String? = null
    ): String {
        val periodLabel = formatPeriodLabel(referenceDate, filter)
        val veDaChot = luots.filter { it.daXacNhan && khopThoiGianBaoCao(it.ngay, filter, referenceDate, selectedCellKey) }
        val thuVe = veDaChot.sumOf { it.thu }
        val thuNgoaiVeList = tcs.filter {
            it.loai == LoaiTC.THU && !laPhieuThuTuVe(it) && khopThoiGianBaoCao(it.ngay, filter, referenceDate, selectedCellKey)
        }
        val thuNgoaiVe = thuNgoaiVeList.sumOf { it.tien }
        val tongDoanhThu = thuVe + thuNgoaiVe

        val bangLuongList = layBangLuongChiTiet(filter, referenceDate, selectedCellKey)
        val tongHoaHongKtv = bangLuongList.sumOf { it.tongHoaHong }
        val chiNgoaiList = tcs.filter {
            it.loai == LoaiTC.CHI && !laPhieuChiHoaHongKtv(it) && khopThoiGianBaoCao(it.ngay, filter, referenceDate, selectedCellKey)
        }
        val chiNgoaiKtv = chiNgoaiList.sumOf { it.tien }
        val tongChiPhi = tongHoaHongKtv + chiNgoaiKtv
        val thucNhan = tongDoanhThu - tongChiPhi

        val sb = StringBuilder()
        sb.append('\uFEFF')
        fun row(vararg cols: String) {
            sb.append(cols.joinToString(",") { escapeCsvField(it) }).append("\r\n")
        }

        row("BÁO CÁO DOANH THU & BẢNG LƯƠNG SPA", tenantInfo?.shopName?.ifBlank { "Khiếm Thị Việt" } ?: "Khiếm Thị Việt")
        row("Kỳ báo cáo", periodLabel)
        row("Ngày xuất", "${todayDateStr()} ${nowTimeStr()}")
        sb.append("\r\n")

        row("CHỈ SỐ TỔNG HỢP", "GIÁ TRỊ")
        row("Tổng doanh thu (VNĐ)", tongDoanhThu.toString())
        row("Thu vé dịch vụ (VNĐ)", thuVe.toString())
        row("Thu ngoài vé / bán gói (VNĐ)", thuNgoaiVe.toString())
        row("Tổng chi phí (VNĐ)", tongChiPhi.toString())
        row("Hoa hồng KTV (VNĐ)", tongHoaHongKtv.toString())
        row("Chi phí khác (VNĐ)", chiNgoaiKtv.toString())
        row("Thực nhận / Lãi ròng (VNĐ)", thucNhan.toString())
        row("Tổng số lượt đã chốt", veDaChot.size.toString())
        sb.append("\r\n")

        row("CHI TIẾT VÉ & GIAO DỊCH")
        row("Loại", "Mã", "Ngày", "Khung giờ", "Khách hàng", "KTV", "Dịch vụ / Lý do", "Số tiền (VNĐ)", "Hoa hồng KTV (VNĐ)")
        veDaChot.forEach { ve ->
            val khName = khs.firstOrNull { it.id == ve.khId }?.ten ?: ve.khTen.ifBlank { "Khách lẻ" }
            val nvName = nvs.firstOrNull { it.id == ve.nvId }?.ten ?: "Chưa rõ"
            val dvName = tenDichVuCuaVe(ve)
            val hh = tinhHoaHongVe(ve)
            row("Vé dịch vụ", ve.id, ve.ngay, "${ve.tgbd}-${ve.tgkt}", khName, nvName, dvName, ve.thu.toString(), hh.toString())
        }
        thuNgoaiVeList.forEach { tc ->
            row("Thu ngoài", tc.id, tc.ngay, "", "", "", tc.lyDo, tc.tien.toString(), "0")
        }
        chiNgoaiList.forEach { tc ->
            row("Chi ngoài", tc.id, tc.ngay, "", "", "", tc.lyDo, (-tc.tien).toString(), "0")
        }
        sb.append("\r\n")

        row("BẢNG LƯƠNG & HOA HỒNG KTV")
        row("Nhân viên KTV", "SĐT", "Số lượt", "Tổng phút", "Tổng hoa hồng (VNĐ)")
        bangLuongList.forEach { item ->
            row(item.nv.ten, item.nv.sdt, item.tongSoLuot.toString(), item.tongPhutLam.toString(), item.tongHoaHong.toString())
        }

        return sb.toString()
    }

    /**
     * Tính danh sách các Ô lịch (Calendar Grid) hiển thị trực tiếp số doanh thu sau khi trừ hết phí
     */
    fun layDanhSachOLichBaoCao(
        filter: BoLocThoiGian,
        refDate: String = todayDateStr(),
        selectedCellKey: String? = null
    ): List<OLichBaoCaoItem> {
        val cleanRef = refDate.trim().ifBlank { todayDateStr() }
        val yearStr = cleanRef.take(4)
        val yearMonthStr = cleanRef.take(7)

        return when (filter) {
            BoLocThoiGian.NGAY -> {
                // Hiển thị 7 ô lịch ngày xung quanh ngày đang chọn (-3 .. +3 ngày)
                (-3..3).map { delta ->
                    val dStr = shiftReferenceDate(cleanRef, BoLocThoiGian.NGAY, delta)
                    val dayPart = dStr.takeLast(2)
                    val monthPart = dStr.substring(5, 7)
                    tinhOLichChoPrefix(
                        prefix = dStr,
                        tieuDe = "$dayPart/$monthPart",
                        moTaDayDu = "Ngày $dayPart tháng $monthPart năm ${dStr.take(4)}",
                        dangChon = (selectedCellKey ?: cleanRef) == dStr
                    )
                }
            }

            BoLocThoiGian.THANG -> {
                // Hiển thị lưới toàn bộ các ngày trong tháng (01 .. 28/29/30/31)
                val maxDay = getDaysInMonth(cleanRef)
                val monthNum = cleanRef.substring(5, 7)
                (1..maxDay).map { day ->
                    val dayStr = "%02d".format(day)
                    val fullDate = "$yearMonthStr-$dayStr"
                    tinhOLichChoPrefix(
                        prefix = fullDate,
                        tieuDe = "Ng $day",
                        moTaDayDu = "Ngày $day tháng $monthNum năm $yearStr",
                        dangChon = selectedCellKey == fullDate
                    )
                }
            }

            BoLocThoiGian.NAM -> {
                // Hiển thị lưới 12 ô Tháng trong năm (Tháng 1 .. Tháng 12)
                (1..12).map { m ->
                    val mStr = "%02d".format(m)
                    val ymPrefix = "$yearStr-$mStr"
                    tinhOLichChoPrefix(
                        prefix = ymPrefix,
                        tieuDe = "Thg $m",
                        moTaDayDu = "Tháng $m năm $yearStr",
                        dangChon = selectedCellKey == ymPrefix
                    )
                }
            }

            BoLocThoiGian.TAT_CA -> {
                // Hiển thị các ô Năm có dữ liệu + Ô Tổng toàn bộ từ trước đến giờ
                val years = (luots.map { it.ngay.take(4) } + tcs.map { it.ngay.take(4) } + listOf(todayDateStr().take(4)))
                    .filter { it.length == 4 && it.all { c -> c.isDigit() } }
                    .distinct()
                    .sorted()

                val yearCells = years.map { y ->
                    tinhOLichChoPrefix(
                        prefix = y,
                        tieuDe = "Năm $y",
                        moTaDayDu = "Cả năm $y",
                        dangChon = selectedCellKey == y
                    )
                }
                val allCell = tinhOLichChoPrefix(
                    prefix = "ALL",
                    tieuDe = "Tất cả",
                    moTaDayDu = "Từ trước đến giờ",
                    dangChon = selectedCellKey == null || selectedCellKey == "ALL"
                )
                listOf(allCell) + yearCells
            }
        }
    }

    private fun tinhOLichChoPrefix(
        prefix: String,
        tieuDe: String,
        moTaDayDu: String,
        dangChon: Boolean
    ): OLichBaoCaoItem {
        val veChot = if (prefix == "ALL") {
            luots.filter { it.daXacNhan }
        } else {
            luots.filter { it.daXacNhan && it.ngay.startsWith(prefix) }
        }
        val thuVe = veChot.sumOf { it.thu }
        // Chỉ cộng các khoản THU ngoài vé lẻ (mua gói, thu khác) để không bao giờ tính trùng với thuVe
        val thuNgoaiVe = if (prefix == "ALL") {
            tcs.filter { it.loai == LoaiTC.THU && !laPhieuThuTuVe(it) }.sumOf { it.tien }
        } else {
            tcs.filter { it.loai == LoaiTC.THU && !laPhieuThuTuVe(it) && it.ngay.startsWith(prefix) }.sumOf { it.tien }
        }
        val tongChi = if (prefix == "ALL") {
            tcs.filter { it.loai == LoaiTC.CHI }.sumOf { it.tien }
        } else {
            tcs.filter { it.loai == LoaiTC.CHI && it.ngay.startsWith(prefix) }.sumOf { it.tien }
        }
        val tongThu = thuVe + thuNgoaiVe
        val sauTruPhi = tongThu - tongChi

        return OLichBaoCaoItem(
            keyDate = prefix,
            tieuDeO = tieuDe,
            moTaDayDu = moTaDayDu,
            tongThu = tongThu,
            tongPhiChi = tongChi,
            doanhThuSauTruPhi = sauTruPhi,
            soVeDaChot = veChot.size,
            dangChon = dangChon
        )
    }

    /**
     * Bảng thu nhập nhân viên KTV kèm chi tiết làm dịch vụ nào, hoa hồng như nào
     * trong khoảng thời gian (1 Ngày, 1 Tháng, 1 Năm, Từ trước đến giờ, hoặc Ô lịch đang chọn)
     */
    fun layBangLuongChiTiet(
        filter: BoLocThoiGian,
        refDate: String = todayDateStr(),
        selectedCellKey: String? = null
    ): List<BangLuongKtvSummary> {
        val veDaChotKy = luots.filter {
            it.daXacNhan && khopThoiGianBaoCao(it.ngay, filter, refDate, selectedCellKey)
        }
        return nvs.map { nv ->
            val veCuaNv = veDaChotKy.filter { it.nvId == nv.id }
            val chiTietList = veCuaNv.map { ve ->
                val kh = khs.firstOrNull { it.id == ve.khId }
                val tenDv = tenDichVuCuaVe(ve)
                val phut = calcDurationMinutes(ve.tgbd, ve.tgkt, 60)
                val hh = tinhHoaHongVe(ve)
                ChiTietLuotKtv(
                    luotId = ve.id,
                    ngay = ve.ngay,
                    khungGio = "${ve.tgbd} - ${ve.tgkt}",
                    soPhut = phut,
                    tenKhach = kh?.ten ?: "Khách lẻ",
                    sdtKhach = kh?.sdt ?: "",
                    tenDichVu = tenDv,
                    loaiVe = if (ve.dungGoi) "Liệu trình (LT - 0đ)" else "Vé lẻ",
                    tienThuVe = ve.thu,
                    hoaHongKtv = hh
                )
            }
            BangLuongKtvSummary(
                nv = nv,
                tongSoLuot = chiTietList.size,
                tongHoaHong = chiTietList.sumOf { it.hoaHongKtv },
                tongPhutLam = chiTietList.sumOf { it.soPhut },
                danhSachLuot = chiTietList
            )
        }
    }

    /**
     * Bảng thống kê Khách hàng định danh theo Số điện thoại:
     * Lưu tên, SĐT, số lượt dùng dịch vụ lẻ, số lượt dùng gói dịch vụ, tổng tiền khách chi
     * trong khoảng thời gian xác định + tìm kiếm gần đúng hỗ trợ bởi gehihi.
     */
    fun layThongKeKhachHang(
        filter: BoLocThoiGian,
        refDate: String = todayDateStr(),
        selectedCellKey: String? = null,
        searchQuery: String = ""
    ): List<ThongKeKhachHangItem> {
        val veTrongKy = luots.filter {
            it.daXacNhan && khopThoiGianBaoCao(it.ngay, filter, refDate, selectedCellKey)
        }
        val dkTrongKy = dks.filter {
            khopThoiGianBaoCao(it.ngay, filter, refDate, selectedCellKey)
        }

        val allItems = khs.map { kh ->
            val phoneClean = kh.sdt.trim().ifBlank { "Chưa có SĐT" }
            // Gộp các khách cùng SĐT nếu có bản ghi trùng SĐT
            val matchingKhIds = if (phoneClean.filter { it.isDigit() }.length >= 8) {
                khs.filter { it.sdt.filter { c -> c.isDigit() } == phoneClean.filter { c -> c.isDigit() } }
                    .map { it.id }
                    .toSet()
            } else {
                setOf(kh.id)
            }

            val veCuaKhach = veTrongKy.filter { it.khId in matchingKhIds }
            val dkCuaKhach = dkTrongKy.filter { it.khId in matchingKhIds }

            val soLuotLe = veCuaKhach.count { !it.dungGoi }
            val soLuotGoi = veCuaKhach.count { it.dungGoi }
            val tienVeLe = veCuaKhach.sumOf { it.thu }
            val tienMuaGoi = dkCuaKhach.sumOf { dk ->
                gois.firstOrNull { it.id == dk.goiId }?.gia ?: 0L
            }
            val tongChiTieu = tienVeLe + tienMuaGoi

            val chiTietDv = buildList {
                veCuaKhach.forEach { ve ->
                    val dvNames = tenDichVuCuaVe(ve)
                    add("${ve.ngay}: $dvNames (${if (ve.dungGoi) "Trừ gói 0đ (LT)" else formatVnd(ve.thu)})")
                }
                dkCuaKhach.forEach { dk ->
                    val goi = gois.firstOrNull { it.id == dk.goiId }
                    if (goi != null) {
                        add("${dk.ngay}: Mua ${goi.ten} (${formatVnd(goi.gia)} - Đã dùng ${dk.luotDaDung}/${goi.soBuoi} buổi)")
                    }
                }
            }

            val score = tinhDiemTimKiemKhachHang(searchQuery, kh.ten, phoneClean)

            ThongKeKhachHangItem(
                kh = kh,
                sdtDinhDanh = phoneClean,
                soLuotDichVuLe = soLuotLe,
                soLuotDungGoi = soLuotGoi,
                soGoiDangMua = dkCuaKhach.size,
                tongTienDaChi = tongChiTieu,
                chiTietDichVuDaDung = chiTietDv,
                diemKhopTimKiem = score
            )
        }
            // Loại bỏ trùng lặp theo SĐT định danh
            .distinctBy { item ->
                val digits = item.sdtDinhDanh.filter { it.isDigit() }
                if (digits.length >= 8) digits else item.kh.id
            }

        return if (searchQuery.isBlank()) {
            allItems.sortedByDescending { it.tongTienDaChi }
        } else {
            allItems.filter { it.diemKhopTimKiem >= 55 }
                .sortedWith(compareByDescending<ThongKeKhachHangItem> { it.diemKhopTimKiem }.thenByDescending { it.tongTienDaChi })
        }
    }

    /**
     * Gợi ý thông minh của gehihi khi người dùng nhập tên khách viết sai chính tả hoặc gần đúng
     */
    fun goiYTimKiemKhachHangGehihi(searchQuery: String): String {
        val clean = searchQuery.trim()
        if (clean.isBlank()) return ""

        val scored = khs.map { kh ->
            kh to tinhDiemTimKiemKhachHang(clean, kh.ten, kh.sdt)
        }.filter { it.second >= 55 }.sortedByDescending { it.second }

        if (scored.isEmpty()) {
            return "gehihi không tìm thấy khách nào khớp với '$clean'. Hãy thử nhập một phần số điện thoại hoặc họ tên khác."
        }

        val topMatches = scored.take(3).joinToString(", ") { (kh, score) ->
            "${kh.ten} (SĐT: ${kh.sdt}${if (score < 90) " - gần đúng" else ""})"
        }
        return "gehihi gợi ý khách khớp với '$clean': $topMatches"
    }

    // =========================================================================
    // 7. SỔ QUỸ THU / CHI
    // =========================================================================
    fun themGiaoDichSoQuy(loai: LoaiTC, tien: Long, lyDo: String): TC? {
        if (!currentUser.hasPermission(QuyenHan.CAN_MANAGE_FINANCE)) return null
        val tc = TC(
            id = "tc_${shortId()}",
            loai = loai,
            tien = tien.coerceAtLeast(0L),
            lyDo = lyDo.trim(),
            ngay = todayDateStr()
        )
        tcs.add(0, tc)
        saveToPrefs()
        return tc
    }

    fun suaGiaoDichSoQuy(
        tcId: String,
        loaiMoi: LoaiTC,
        tienMoi: Long,
        lyDoMoi: String,
        ngayMoi: String? = null
    ): Boolean {
        if (!currentUser.hasPermission(QuyenHan.CAN_MANAGE_FINANCE)) return false
        val idx = tcs.indexOfFirst { it.id == tcId }
        if (idx < 0) return false
        val old = tcs[idx]
        val cleanTien = tienMoi.coerceAtLeast(0L)
        val cleanNgay = ngayMoi?.trim()?.takeIf { it.isNotBlank() } ?: old.ngay
        tcs[idx] = old.copy(
            loai = loaiMoi,
            tien = cleanTien,
            lyDo = lyDoMoi.trim().ifBlank { old.lyDo },
            ngay = cleanNgay
        )
        // Đồng bộ ngược lại vào vé nếu đây là phiếu THU vé khách hoặc phiếu CHI hoa hồng KTV của vé
        val veThuIdx = luots.indexOfFirst { it.phieuThuVeId == tcId }
        if (veThuIdx >= 0) {
            luots[veThuIdx] = luots[veThuIdx].copy(thu = cleanTien, ngay = cleanNgay)
        }
        val veChiIdx = luots.indexOfFirst { it.phieuChiHoaHongId == tcId }
        if (veChiIdx >= 0) {
            luots[veChiIdx] = luots[veChiIdx].copy(hoaHongChot = cleanTien, ngay = cleanNgay)
        }
        saveToPrefs()
        return true
    }

    fun xoaGiaoDichSoQuy(tcId: String) {
        if (!currentUser.hasPermission(QuyenHan.CAN_MANAGE_FINANCE)) return
        if (!deletedIds.contains(tcId)) deletedIds.add(tcId)
        val veThuIdx = luots.indexOfFirst { it.phieuThuVeId == tcId }
        if (veThuIdx >= 0) {
            luots[veThuIdx] = luots[veThuIdx].copy(thu = 0L, phieuThuVeId = "")
        }
        val veChiIdx = luots.indexOfFirst { it.phieuChiHoaHongId == tcId }
        if (veChiIdx >= 0) {
            luots[veChiIdx] = luots[veChiIdx].copy(hoaHongChot = 0L, phieuChiHoaHongId = "")
        }
        tcs.removeAll { it.id == tcId }
        saveToPrefs()
    }

    // =========================================================================
    // 8. TRỢ LÝ AI "GEHIHI" — FULL QUYỀN 100%, CÓ XÁC NHẬN LẠI KHI THÊM/XÓA & BỘ NHỚ VĨNH VIỄN
    // =========================================================================

    /**
     * Lưu một sự kiện hoặc ghi chú quan trọng vào bộ nhớ dài hạn của gehihi (với cơ chế tự động nén cuốn chiếu tại mốc 300 mục),
     * đảm bảo ghi chú của Admin được ghim cố định không bao giờ mất, và các nhật ký thao tác cũ được gộp thành bản tóm tắt.
     */
    fun ghiNhoSuKienDaiHan(noiDung: String, luuNgay: Boolean = true) {
        val clean = noiDung.trim()
        if (clean.isBlank()) return
        val timestamped = "[${todayDateStr()} ${nowTimeStr()}] $clean"
        aiLongTermMemories.removeAll { it.endsWith(clean) }
        aiLongTermMemories.add(timestamped)
        nenBoNhoDaiHanCuonChieu()
        if (luuNgay) {
            saveGehihiMemoryVault()
        }
    }

    /**
     * Khi chạm ngưỡng 300 sự kiện:
     * - Giữ nguyên 100% các "Ghi chú Admin" đã dặn (được ghim vĩnh viễn).
     * - Tự động gộp 30 nhật ký thao tác thường ngày cũ nhất thành 1 dòng "[NÉN KÝ ỨC]" cô đọng để giải phóng ô nhớ mà không mất lịch sử.
     */
    private fun nenBoNhoDaiHanCuonChieu() {
        while (aiLongTermMemories.size > MAX_LONG_TERM_MEMORIES) {
            val regularIndices = aiLongTermMemories.indices.filter { idx ->
                val item = aiLongTermMemories[idx]
                !item.contains("Ghi chú Admin", ignoreCase = true) &&
                    !item.contains("[NÉN KÝ ỨC]", ignoreCase = true)
            }
            if (regularIndices.size >= 10) {
                val batchIndices = regularIndices.take(30)
                val batchItems = batchIndices.map { aiLongTermMemories[it] }
                val firstTime = batchItems.firstOrNull()?.substringAfter("[", "")?.substringBefore("]", "") ?: todayDateStr()
                val lastTime = batchItems.lastOrNull()?.substringAfter("[", "")?.substringBefore("]", "") ?: todayDateStr()
                val highlights = batchItems.takeLast(3).joinToString(" | ") {
                    it.substringAfter("] ").take(45)
                }
                val summaryLine = "[$lastTime] [NÉN KÝ ỨC] Đã gộp ${batchItems.size} sự kiện ($firstTime → $lastTime): $highlights..."
                for (i in batchIndices.reversed()) {
                    aiLongTermMemories.removeAt(i)
                }
                aiLongTermMemories.add(0, summaryLine)
            } else {
                // Trường hợp hy hữu toàn bộ đều là bản nén hoặc ghi chú thì gộp 2 mục đầu tiên thành 1
                val first = aiLongTermMemories.removeAt(0)
                val second = aiLongTermMemories.removeAt(0)
                aiLongTermMemories.add(
                    0,
                    "[${todayDateStr()}] [NÉN KÝ ỨC] ${first.substringAfter("] ").take(60)} + ${second.substringAfter("] ").take(60)}"
                )
            }
        }
    }

    private fun themTinNhanAi(isUser: Boolean, text: String, actionNote: String = "") {
        val user = currentUser
        aiMessages.add(
            AiChatMessage(
                id = "msg_${shortId()}",
                isUser = isUser,
                text = text,
                actionNote = actionNote,
                thoiGian = "${todayDateStr()} ${nowTimeStr()}",
                accountId = user?.id.orEmpty()
            )
        )
        nenTinNhanAiCuonChieu()
        saveGehihiMemoryVault()
    }

    internal fun themTinNhanAiKiemThu(isUser: Boolean, text: String, actionNote: String = "") {
        themTinNhanAi(isUser = isUser, text = text, actionNote = actionNote)
    }

    /**
     * Giới hạn tin nhắn theo từng tài khoản: MAX_AI_MESSAGES_PER_ACCOUNT (100 tin).
     * Áp dụng cơ chế FIFO rolling window: tự động loại bỏ tin nhắn cũ nhất khi vượt ngưỡng.
     */
    private fun nenTinNhanAiCuonChieu() {
        while (aiMessages.size > MAX_AI_MESSAGES_PER_ACCOUNT) {
            aiMessages.removeAt(0)
        }
    }

    /**
     * Đóng gói một thao tác THÊM hoặc XÓA vào hàng chờ xác nhận để Admin bấm nút hoặc gõ "Xác nhận" / "Hủy".
     */
    private fun taoYeuCauXacNhanGehihi(
        loai: LoaiLenhChoXacNhan,
        tieuDeTomTat: String,
        chiTietXacNhan: String,
        thucThiBlock: () -> KetQuaAiBot
    ): KetQuaAiBot {
        val pending = LenhChoXacNhanGehihi(
            id = "confirm_${shortId()}",
            loai = loai,
            tieuDeTomTat = tieuDeTomTat,
            chiTietXacNhan = chiTietXacNhan,
            thucThi = thucThiBlock
        )
        pendingAiConfirmation = pending
        return KetQuaAiBot(
            cauTraLoi = "⚠️ XÁC NHẬN LỆNH ${loai.tenHienThi}: $chiTietXacNhan\n\n👉 Để tránh thao tác nhầm, Admin vui lòng bấm nút \"Xác nhận thực hiện\" bên dưới (hoặc nhắn \"xác nhận\" / \"đồng ý\"), hoặc bấm \"Hủy lệnh\" nếu muốn hủy.",
            hanhDongThucThi = "Đang chờ xác nhận: $tieuDeTomTat"
        )
    }

    /**
     * Thực thi lệnh THÊM / XÓA đang chờ sau khi Admin bấm nút "Xác nhận thực hiện" hoặc nhắn "xác nhận".
     */
    fun xacNhanThucThiLenhGehihi(
        onNavigateTab: (Int) -> Unit = {},
        onSwitchTicketSubTab: (Int) -> Unit = {},
        onSwitchPeopleSubTab: (Int) -> Unit = {},
        onInspectStaffPayroll: (String) -> Unit = {},
        onCloseDialogOnAction: (String) -> Unit = {}
    ): KetQuaAiBot? {
        if (currentUser?.isAdmin() != true) {
            pendingAiConfirmation = null
            return null
        }
        val pending = pendingAiConfirmation ?: return null
        pendingAiConfirmation = null
        val kq = pending.thucThi.invoke()
        ghiNhoSuKienDaiHan("Đã xác nhận & thực thi lệnh ${pending.loai.tenHienThi}: ${pending.tieuDeTomTat} -> ${kq.hanhDongThucThi.ifBlank { kq.cauTraLoi }}", luuNgay = false)
        apDungDieuHuong(kq, onNavigateTab, onSwitchTicketSubTab, onSwitchPeopleSubTab, onInspectStaffPayroll)
        val actionSummary = kq.hanhDongThucThi.ifBlank { "Đã thực thi: ${pending.tieuDeTomTat}" }
        themTinNhanAi(
            isUser = false,
            text = "✅ ĐÃ XÁC NHẬN & THỰC THI: ${kq.cauTraLoi}",
            actionNote = actionSummary
        )
        saveToPrefs()
        if (kq.chuyenTab != null || kq.tuDongDongChat) {
            onCloseDialogOnAction(actionSummary)
        }
        return kq
    }

    /**
     * Hủy bỏ lệnh THÊM / XÓA đang chờ xác nhận.
     */
    fun huyBoLenhChoXacNhanGehihi(): KetQuaAiBot? {
        val pending = pendingAiConfirmation ?: return null
        pendingAiConfirmation = null
        val kq = KetQuaAiBot(
            cauTraLoi = "❎ Đã hủy lệnh ${pending.loai.tenHienThi} (${pending.tieuDeTomTat}). Dữ liệu trên ứng dụng được giữ nguyên an toàn.",
            hanhDongThucThi = "Đã hủy lệnh: ${pending.tieuDeTomTat}"
        )
        themTinNhanAi(
            isUser = false,
            text = kq.cauTraLoi,
            actionNote = kq.hanhDongThucThi
        )
        return kq
    }

    suspend fun guiYeuCauAiBot(
        userPrompt: String,
        onNavigateTab: (Int) -> Unit = {},
        onSwitchTicketSubTab: (Int) -> Unit = {},
        onSwitchPeopleSubTab: (Int) -> Unit = {},
        onInspectStaffPayroll: (String) -> Unit = {},
        onCloseDialogOnAction: (String) -> Unit = {},
        attachedBitmap: Bitmap? = null,
        attachedFileName: String = "",
        attachedFileContent: String = ""
    ) {
        val user = currentUser ?: return
        if (!user.isAdmin()) {
            themTinNhanAi(
                isUser = false,
                text = "Trợ lý AI gehihi chỉ dành riêng cho Chủ Spa (Admin) và người được phân quyền Quản trị.",
                actionNote = "Từ chối quyền truy cập AI"
            )
            aiIsLoading = false
            return
        }
        val rawPrompt = userPrompt.trim()
        val cleanPrompt = when {
            rawPrompt.isNotBlank() -> rawPrompt
            attachedBitmap != null -> "Hãy đọc hình ảnh này và báo cáo hoặc thực hiện yêu cầu phù hợp."
            attachedFileContent.isNotBlank() -> "Hãy kiểm tra và khôi phục dữ liệu từ file $attachedFileName"
            else -> return
        }

        val displayUserText = buildString {
            if (attachedBitmap != null) append("🖼️ [Đính kèm ảnh] ")
            if (attachedFileName.isNotBlank()) append("📄 [File: $attachedFileName] ")
            append(cleanPrompt)
        }
        themTinNhanAi(isUser = true, text = displayUserText)
        aiIsLoading = true

        try {
            val normPrompt = normalizeVietnameseText(cleanPrompt).trim()

            // Nếu đính kèm file JSON Backup (từ nút +), chỉ Admin mới được nạp
            if (attachedFileContent.isNotBlank()) {
                if (!user.isAdmin()) {
                    themTinNhanAi(
                        isUser = false,
                        text = "Chức năng nạp file sao lưu chỉ dành riêng cho Chủ Spa (Admin). Kỹ thuật viên không thể can thiệp dữ liệu này.",
                        actionNote = "Từ chối quyền nạp file"
                    )
                    aiIsLoading = false
                    return
                }
                val rawJson = attachedFileContent.trim()
                if (rawJson.startsWith("{")) {
                    val previewObj = runCatching { JSONObject(rawJson) }.getOrNull()
                    if (previewObj != null) {
                        val cDv = previewObj.optJSONArray("dvs")?.length() ?: 0
                        val cGoi = previewObj.optJSONArray("gois")?.length() ?: 0
                        val cKh = previewObj.optJSONArray("khs")?.length() ?: 0
                        val cNv = previewObj.optJSONArray("nvs")?.length() ?: 0
                        val cVe = previewObj.optJSONArray("luots")?.length() ?: 0
                        val cTc = previewObj.optJSONArray("tcs")?.length() ?: 0
                        val ghiDe = normPrompt.contains("ghi de") || normPrompt.contains("thay the")
                        val confirmRes = taoYeuCauXacNhanGehihi(
                            loai = LoaiLenhChoXacNhan.THEM,
                            tieuDeTomTat = "Nhập dữ liệu từ file $attachedFileName",
                            chiTietXacNhan = "gehihi đã đọc file \"$attachedFileName\":\n" +
                                "• Gồm: $cDv dịch vụ, $cGoi gói, $cKh khách hàng, $cNv nhân viên KTV, $cVe vé, $cTc phiếu quỹ.\n" +
                                "• Chế độ: ${if (ghiDe) "Ghi đè toàn bộ" else "Gộp thông minh vào dữ liệu hiện có"}.\n" +
                                "Bấm Xác nhận bên dưới để nạp ngay vào ứng dụng!"
                        ) {
                            val importRes = nhapDuLieuTuJsonBackup(rawJson, ghiDe)
                            val msg = importRes.getOrElse { "Lỗi nạp file JSON: ${it.message}" }
                            KetQuaAiBot(
                                cauTraLoi = "gehihi: $msg",
                                hanhDongThucThi = "Đã nạp file $attachedFileName",
                                chuyenTab = 2
                            )
                        }
                        themTinNhanAi(
                            isUser = false,
                            text = confirmRes.cauTraLoi,
                            actionNote = confirmRes.hanhDongThucThi
                        )
                        saveToPrefs()
                        aiIsLoading = false
                        return
                    }
                }
            }

            // BƯỚC 0: Kiểm tra nếu đang có lệnh chờ xác nhận và Admin trả lời Xác nhận hoặc Hủy bằng chữ
            if (pendingAiConfirmation != null && attachedBitmap == null) {
                val laDongY = normPrompt == "xac nhan" ||
                    normPrompt == "dong y" ||
                    normPrompt == "ok" ||
                    normPrompt == "oke" ||
                    normPrompt == "co" ||
                    normPrompt == "yes" ||
                    normPrompt == "chac chan" ||
                    normPrompt == "thuc hien" ||
                    normPrompt == "thuc hien di" ||
                    normPrompt == "lam di" ||
                    normPrompt.startsWith("xac nhan ") ||
                    normPrompt.startsWith("dong y ")

                val laHuyBo = normPrompt == "huy" ||
                    normPrompt == "huy bo" ||
                    normPrompt == "huy lenh" ||
                    normPrompt == "khong" ||
                    normPrompt == "thoi" ||
                    normPrompt == "bo qua" ||
                    normPrompt == "no" ||
                    normPrompt == "cancel"

                if (laDongY) {
                    xacNhanThucThiLenhGehihi(
                        onNavigateTab = onNavigateTab,
                        onSwitchTicketSubTab = onSwitchTicketSubTab,
                        onSwitchPeopleSubTab = onSwitchPeopleSubTab,
                        onInspectStaffPayroll = onInspectStaffPayroll,
                        onCloseDialogOnAction = onCloseDialogOnAction
                    )
                    aiIsLoading = false
                    return
                }
                if (laHuyBo) {
                    huyBoLenhChoXacNhanGehihi()
                    aiIsLoading = false
                    return
                }

                // Nếu người dùng nhập một câu lệnh mới hoặc nói chuyện khác, tự động xóa lệnh chờ cũ để tránh kẹt thẻ
                pendingAiConfirmation = null
            }

            // BƯỚC 0.5: Lệnh dạy gehihi ghi nhớ thông tin dài hạn (VD: "ghi nhớ ...", "hãy nhớ rằng ...")
            if (attachedBitmap == null && (normPrompt.startsWith("ghi nho") || normPrompt.startsWith("hay nho") || normPrompt.startsWith("luu nho"))) {
                val note = cleanPrompt.replaceFirst(Regex("(?i)^(ghi nhớ|ghi nho|hãy nhớ rằng|hay nho rang|hãy nhớ|hay nho|lưu nhớ|luu nho)\\s*[:,-]?\\s*"), "").trim()
                if (note.isNotBlank()) {
                    ghiNhoSuKienDaiHan("Ghi chú Admin dặn: $note")
                    themTinNhanAi(
                        isUser = false,
                        text = "🧠 gehihi đã lưu vào Bộ nhớ vĩnh viễn: \"$note\". Dù bạn thoát ứng dụng hay lâu ngày mới mở lại, gehihi vẫn luôn nhớ thông tin này!",
                        actionNote = "Đã lưu vào Bộ nhớ vĩnh viễn (${aiLongTermMemories.size}/$MAX_LONG_TERM_MEMORIES)"
                    )
                    saveToPrefs()
                    aiIsLoading = false
                    return
                }
            }

            if (attachedBitmap == null) {
                // Tính toán biểu thức toán học nhanh nếu người dùng chỉ nhập phép tính thuần
                val mathResult = tinhBieuThucToanHoc(cleanPrompt)
                if (mathResult != null) {
                    themTinNhanAi(isUser = false, text = mathResult)
                    aiIsLoading = false
                    return
                }

                // OFFLINE-FIRST FAST PATH (<5ms):
                // Định tuyến câu hỏi qua OnDeviceSpaQueryEngine trước. Nếu được nhận diện là câu hỏi nghiệp vụ Spa
                // (Doanh thu, Sổ quỹ, Khách hàng, Gói liệu trình, KTV bận/rảnh, Dịch vụ bán chạy, So sánh đa kỳ),
                // phản hồi ngay lập tức trên máy mà không cần chờ timeout mạng và không cần Gemini API Key!
                val onDeviceReply = OnDeviceSpaQueryEngine.xuLyTruyVanNgoaiTuyen(cleanPrompt, this)
                if (onDeviceReply != null) {
                    apDungDieuHuong(onDeviceReply, onNavigateTab, onSwitchTicketSubTab, onSwitchPeopleSubTab, onInspectStaffPayroll)
                    themTinNhanAi(
                        isUser = false,
                        text = onDeviceReply.cauTraLoi.replace("**", ""),
                        actionNote = onDeviceReply.hanhDongThucThi
                    )
                    saveToPrefs()
                    if (onDeviceReply.tuDongDongChat && pendingAiConfirmation == null) {
                        onCloseDialogOnAction(onDeviceReply.hanhDongThucThi.ifBlank { onDeviceReply.cauTraLoi })
                    }
                    aiIsLoading = false
                    return
                }
            }

            // BƯỚC 3: Gọi gehihi (gemini-2.5-flash -> dự phòng gemini-2.5-flash-lite / gemini-flash-latest) hỗ trợ cả văn bản & Hình ảnh (Multimodal)
            val fullPrompt = buildGehihiPrompt(cleanPrompt, attachedFileName, attachedFileContent)
            val rawResponseText = goiGeminiVoiDuPhong(fullPrompt, attachedBitmap)

            if (!rawResponseText.isNullOrBlank()) {
                val parsed = phanTichPhanHoiGeminiVaThucThi(rawResponseText, cleanPrompt)
                apDungDieuHuong(parsed, onNavigateTab, onSwitchTicketSubTab, onSwitchPeopleSubTab, onInspectStaffPayroll)
                themTinNhanAi(
                    isUser = false,
                    text = parsed.cauTraLoi.replace("**", ""),
                    actionNote = parsed.hanhDongThucThi
                )
                saveToPrefs()
                if (parsed.tuDongDongChat && pendingAiConfirmation == null) {
                    onCloseDialogOnAction(parsed.hanhDongThucThi.ifBlank { parsed.cauTraLoi })
                }
            } else {
                val localReply = traLoiThongMinhNoiBo(cleanPrompt)
                apDungDieuHuong(localReply, onNavigateTab, onSwitchTicketSubTab, onSwitchPeopleSubTab, onInspectStaffPayroll)
                themTinNhanAi(
                    isUser = false,
                    text = localReply.cauTraLoi.replace("**", ""),
                    actionNote = localReply.hanhDongThucThi
                )
            }
        } catch (e: CancellationException) {
            if (e !is TimeoutCancellationException) throw e
            val localReply = traLoiThongMinhNoiBo(cleanPrompt)
            apDungDieuHuong(localReply, onNavigateTab, onSwitchTicketSubTab, onSwitchPeopleSubTab, onInspectStaffPayroll)
            themTinNhanAi(
                isUser = false,
                text = localReply.cauTraLoi.replace("**", ""),
                actionNote = localReply.hanhDongThucThi
            )
        } catch (e: Exception) {
            Log.e(TAG, "gehihi error, using smart responder", e)
            val localReply = traLoiThongMinhNoiBo(cleanPrompt)
            apDungDieuHuong(localReply, onNavigateTab, onSwitchTicketSubTab, onSwitchPeopleSubTab, onInspectStaffPayroll)
            themTinNhanAi(
                isUser = false,
                text = localReply.cauTraLoi.replace("**", ""),
                actionNote = localReply.hanhDongThucThi
            )
        } finally {
            aiIsLoading = false
        }
    }

    private fun apDungDieuHuong(
        kq: KetQuaAiBot,
        onNavigateTab: (Int) -> Unit,
        onSwitchTicketSubTab: (Int) -> Unit,
        onSwitchPeopleSubTab: (Int) -> Unit,
        onInspectStaffPayroll: (String) -> Unit
    ) {
        kq.chuyenMucVe?.let { onSwitchTicketSubTab(it) }
        kq.chuyenMucNguoi?.let { onSwitchPeopleSubTab(it) }
        kq.chuyenMucAdmin?.let { requestedAdminSubTab = it.coerceIn(0, 2) }
        kq.chuyenTab?.let { onNavigateTab(it) }
        kq.moChiTietLuongNvId?.let { onInspectStaffPayroll(it) }
    }

    private fun isPlaceholderGeminiKey(raw: String): Boolean {
        val upper = raw.trim().uppercase(Locale.US)
        return upper.isBlank() ||
            upper == "YOUR_GEMINI_API_KEY" ||
            upper.startsWith("YOUR_") ||
            upper.startsWith("REPLACE_")
    }

    fun layGeminiApiKey(): String {
        // 1. Thử lấy từ SharedPreferences cục bộ do người dùng cấu hình
        val prefKey = prefs.getString("gemini_api_key", "").orEmpty().trim()
        if (!isPlaceholderGeminiKey(prefKey)) {
            return prefKey
        }

        // 2. Thử lấy từ System Key đồng bộ từ Web Portal Server
        val sysKey = prefs.getString("system_gemini_api_key", "").orEmpty().trim()
        if (!isPlaceholderGeminiKey(sysKey)) {
            return sysKey
        }

        // 3. Thử lấy từ BuildConfig (do Secrets Gradle Plugin sinh ra từ .env / .env.example)
        val buildKey = runCatching {
            val field = BuildConfig::class.java.getField("GEMINI_API_KEY")
            field.get(null) as? String
        }.getOrNull().orEmpty().trim()

        if (!isPlaceholderGeminiKey(buildKey)) {
            return buildKey
        }

        // 4. Thử lấy từ biến môi trường của hệ thống
        val envKey = runCatching { System.getenv("GEMINI_API_KEY") }.getOrNull().orEmpty().trim()
        if (!isPlaceholderGeminiKey(envKey)) {
            return envKey
        }

        return ""
    }

    fun luuGeminiApiKey(key: String): Boolean {
        if (!currentUser.isAdmin()) return false
        val cleaned = key.trim()
        if (cleaned.isNotBlank()) {
            prefs.edit().putString("gemini_api_key", cleaned).apply()
            isGeminiConnected = true
            return true
        } else {
            return xoaGeminiApiKey()
        }
    }

    fun xoaGeminiApiKey(): Boolean {
        if (!currentUser.isAdmin()) return false
        prefs.edit().remove("gemini_api_key").apply()
        isGeminiConnected = false
        return true
    }

    suspend fun kiemTraGeminiApiKey(key: String): Pair<Boolean, String> = withContext(Dispatchers.IO) {
        val cleanKey = key.trim()
        if (cleanKey.isBlank()) {
            return@withContext Pair(false, "Mã khóa API không được để trống")
        }
        val modelToTest = prefs.getString("system_gemini_model", "").orEmpty().trim()
            .takeIf { it.isNotBlank() && it != "gemini-3.8-flash" }
            ?: "gemini-2.5-flash"
        try {
            val url = java.net.URL("https://generativelanguage.googleapis.com/v1beta/models/$modelToTest?key=$cleanKey")
            val conn = (url.openConnection() as java.net.HttpURLConnection).apply {
                requestMethod = "GET"
                setRequestProperty("X-goog-api-key", cleanKey)
                connectTimeout = 8000
                readTimeout = 8000
            }
            val code = conn.responseCode
            if (code == 200) {
                Pair(true, "Kết nối thành công (200 OK)! Gemini API ($modelToTest) đã sẵn sàng.")
            } else {
                val err = conn.errorStream?.bufferedReader()?.use { it.readText() }.orEmpty()
                val (_, structuredMsg) = phanLoaiLoiGeminiHttp(code, err, modelToTest)
                Pair(false, structuredMsg)
            }
        } catch (e: Exception) {
            Pair(false, "Không thể kết nối đến máy chủ Google: ${e.message}")
        }
    }

    fun xoaLichSuTroChuyenGehihi() {
        val currentKey = activeChatAccountKey ?: getAccountChatKey(currentUser)
        aiMessages.clear()
        if (currentKey != "anonymous") {
            accountChatCache.remove(currentKey)
            runCatching { getAccountVaultFile(currentKey).delete() }
            prefs.edit().remove("${KEY_GEHIHI_CHAT_ACCOUNT_PREFIX}$currentKey").apply()
        }
        if (currentUser?.isAdmin() == true) {
            loadChatForAccount(currentUser)
        } else {
            saveGehihiMemoryVault()
        }
    }

    private fun resolveAiSyncCredentials(): Triple<String, String, String>? {
        val user = currentUser ?: return null
        val tId = currentTenantId
        if (tId == DEFAULT_TENANT_ID || user.isDev()) {
            val rootAdmin = taiKhoans.firstOrNull { it.id == "tk_admin" || it.username == DEFAULT_ADMIN_PHONE }
            val phone = rootAdmin?.username?.trim()?.ifBlank { DEFAULT_ADMIN_PHONE } ?: DEFAULT_ADMIN_PHONE
            val pin = rootAdmin?.matKhauHienThi?.trim()?.ifBlank { DEFAULT_ADMIN_PASS } ?: DEFAULT_ADMIN_PASS
            return Triple(tId, phone, pin)
        }
        val ownerTk = taiKhoans.firstOrNull { it.quyen == VaiTro.OWNER } ?: user
        val phone = tenantInfo?.ownerPhone?.trim()?.ifBlank { ownerTk.username } ?: ownerTk.username.trim()
        val pin = ownerTk.matKhauHienThi.trim()
        if (phone.isBlank() || pin.isBlank()) return null
        return Triple(tId, phone, pin)
    }

    suspend fun fetchSystemAiConfigFromServer(): String? = withContext(Dispatchers.IO) {
        val creds = resolveAiSyncCredentials() ?: return@withContext null
        val (tenantId, phone, pin) = creds
        val reqBody = JSONObject().apply {
            put("tenantId", tenantId)
            put("phone", phone)
            put("pin", pin)
        }.toString()

        val endpoints = buildPortalBaseUrls().map { "$it/api/system/ai-config/sync" }
        for (ep in endpoints) {
            try {
                val isRemoteHttps = ep.startsWith("https://")
                val conn = (java.net.URL(ep).openConnection() as java.net.HttpURLConnection).apply {
                    requestMethod = "POST"
                    setRequestProperty("Content-Type", "application/json; charset=UTF-8")
                    setRequestProperty("Accept", "application/json")
                    connectTimeout = if (isRemoteHttps) 8000 else 1800
                    readTimeout = if (isRemoteHttps) 10000 else 2500
                    doOutput = true
                }
                conn.outputStream.use { it.write(reqBody.toByteArray(Charsets.UTF_8)) }
                val code = conn.responseCode
                if (code == 200) {
                    val resp = conn.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
                    val json = JSONObject(resp)
                    val sysKey = json.optString("apiKey", "").trim()
                    val configured = json.optBoolean("configured", sysKey.isNotBlank())
                    val sysModel = json.optString("model", "gemini-2.5-flash").trim()
                    if (sysModel.isNotBlank() && sysModel != "gemini-3.8-flash") {
                        prefs.edit().putString("system_gemini_model", sysModel).apply()
                    }
                    if (!configured || isPlaceholderGeminiKey(sysKey)) {
                        prefs.edit().remove("system_gemini_api_key").apply()
                        withContext(Dispatchers.Main) {
                            isGeminiConnected = layGeminiApiKey().isNotBlank()
                        }
                        return@withContext ""
                    } else {
                        prefs.edit().putString("system_gemini_api_key", sysKey).apply()
                        withContext(Dispatchers.Main) {
                            isGeminiConnected = layGeminiApiKey().isNotBlank()
                        }
                        return@withContext sysKey
                    }
                } else if (code == 401 || code == 403) {
                    return@withContext null
                }
            } catch (_: Exception) {}
        }
        null
    }

    fun dongBoGeminiApiKeyTuServer() {
        if (currentUser == null) return
        val currentKey = prefs.getString("gemini_api_key", "").orEmpty().trim()
        if (!isPlaceholderGeminiKey(currentKey)) {
            isGeminiConnected = true
            return
        }
        CoroutineScope(Dispatchers.IO).launch {
            fetchSystemAiConfigFromServer()
            withContext(Dispatchers.Main) {
                isGeminiConnected = layGeminiApiKey().isNotBlank()
            }
        }
    }

    internal fun phanLoaiLoiGeminiHttp(code: Int, errorBody: String, modelName: String): Pair<String, String> {
        val parsedMsg = runCatching {
            JSONObject(errorBody).optJSONObject("error")?.optString("message", "").orEmpty()
        }.getOrDefault("").ifBlank { errorBody }
        val parsedStatus = runCatching {
            JSONObject(errorBody).optJSONObject("error")?.optString("status", "").orEmpty()
        }.getOrDefault("")
        val parsedReason = runCatching {
            val details = JSONObject(errorBody).optJSONObject("error")?.optJSONArray("details")
            buildString {
                if (details != null) {
                    for (i in 0 until details.length()) {
                        append(details.optJSONObject(i)?.optString("reason", "").orEmpty()).append(' ')
                    }
                }
            }
        }.getOrDefault("")

        val combined = "$parsedStatus $parsedReason $parsedMsg".lowercase(Locale.US)
        return when {
            code == 429 || combined.contains("quota") || combined.contains("rate_limit") || combined.contains("resource_exhausted") -> {
                "QUOTA_EXCEEDED" to "Khóa Gemini tạm vượt hạn mức gọi (HTTP 429). Vui lòng thử lại sau ít phút."
            }
            (code == 400 || code == 403) && (
                combined.contains("api_key_invalid") ||
                combined.contains("api key not valid") ||
                combined.contains("api_key_service_blocked") ||
                combined.contains("permission_denied") ||
                (code == 403 && !combined.contains("model"))
            ) -> {
                "INVALID_KEY" to "Khóa Gemini API không hợp lệ hoặc đã bị thu hồi (HTTP $code). Vui lòng kiểm tra và cập nhật khóa tại Cài đặt API Key hoặc Dev Portal."
            }
            code == 404 || (code == 400 && (
                combined.contains("not found") ||
                combined.contains("not supported") ||
                combined.contains("models/") ||
                combined.contains("model")
            )) -> {
                "INVALID_MODEL" to "Model AI '$modelName' không tồn tại hoặc không hỗ trợ (HTTP $code)."
            }
            else -> {
                "OTHER" to "Lỗi phản hồi Google AI (HTTP $code): ${parsedMsg.take(160)}"
            }
        }
    }

    private suspend fun goiGeminiApiDirect(
        prompt: String,
        bitmap: Bitmap? = null,
        modelName: String = "gemini-2.5-flash"
    ): Pair<String?, String> = withContext(Dispatchers.IO) {
        val apiKey = layGeminiApiKey()
        if (apiKey.isBlank()) {
            lastGeminiError = "Chưa cài đặt mã khóa GEMINI_API_KEY"
            return@withContext Pair(null, "NO_KEY")
        }

        var conn: java.net.HttpURLConnection? = null
        try {
            val endpoint = "https://generativelanguage.googleapis.com/v1beta/models/$modelName:generateContent?key=$apiKey"
            val url = java.net.URL(endpoint)
            conn = (url.openConnection() as java.net.HttpURLConnection).apply {
                requestMethod = "POST"
                setRequestProperty("Content-Type", "application/json; charset=UTF-8")
                setRequestProperty("X-goog-api-key", apiKey)
                connectTimeout = 8_000
                readTimeout = 18_000
                doOutput = true
                doInput = true
            }

            val payload = JSONObject().apply {
                val parts = JSONArray().apply {
                    put(JSONObject().apply { put("text", prompt) })
                    if (bitmap != null) {
                        val stream = java.io.ByteArrayOutputStream()
                        bitmap.compress(Bitmap.CompressFormat.JPEG, 85, stream)
                        val base64 = android.util.Base64.encodeToString(stream.toByteArray(), android.util.Base64.NO_WRAP)
                        put(JSONObject().apply {
                            put("inlineData", JSONObject().apply {
                                put("mimeType", "image/jpeg")
                                put("data", base64)
                            })
                        })
                    }
                }
                val contents = JSONArray().apply {
                    put(JSONObject().apply { put("parts", parts) })
                }
                put("contents", contents)
            }

            conn.outputStream.use { os ->
                os.write(payload.toString().toByteArray(Charsets.UTF_8))
                os.flush()
            }

            val code = conn.responseCode
            if (code == 200) {
                lastGeminiError = null
                val resp = conn.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
                val json = JSONObject(resp)
                val candidate = json.optJSONArray("candidates")?.optJSONObject(0)
                val content = candidate?.optJSONObject("content")
                val partsArr = content?.optJSONArray("parts")
                val textBuilder = StringBuilder()
                if (partsArr != null) {
                    for (i in 0 until partsArr.length()) {
                        val p = partsArr.optJSONObject(i)
                        if (p != null && !p.optBoolean("thought", false)) {
                            val t = p.optString("text")
                            if (t.isNotBlank()) textBuilder.append(t)
                        }
                    }
                }
                val resultText = textBuilder.toString().ifBlank {
                    partsArr?.optJSONObject(0)?.optString("text").orEmpty()
                }
                Pair(resultText.takeIf { it.isNotBlank() }, "OK")
            } else {
                val err = conn.errorStream?.bufferedReader(Charsets.UTF_8)?.use { it.readText() }.orEmpty()
                Log.w(TAG, "Gemini REST API ($modelName) returned code $code: $err")
                val (kind, message) = phanLoaiLoiGeminiHttp(code, err, modelName)
                lastGeminiError = message
                Pair(null, kind)
            }
        } catch (e: Exception) {
            Log.w(TAG, "Gemini REST API call failed ($modelName): ${e.message}")
            if (lastGeminiError == null) {
                lastGeminiError = "Không thể kết nối đến máy chủ Google: ${e.message}"
            }
            Pair(null, "NETWORK")
        } finally {
            conn?.disconnect()
        }
    }

    private suspend fun goiGeminiVoiDuPhong(prompt: String, bitmap: Bitmap? = null): String? {
        val configuredModel = prefs.getString("system_gemini_model", "").orEmpty().trim()
        val candidateModels = listOfNotNull(
            configuredModel.takeIf { it.isNotBlank() && it != "gemini-3.8-flash" },
            "gemini-2.5-flash",
            "gemini-2.5-flash-lite",
            "gemini-flash-latest"
        ).distinct()

        for (model in candidateModels) {
            val (res, kind) = goiGeminiApiDirect(prompt, bitmap, model)
            if (!res.isNullOrBlank()) {
                return res
            }
            if (kind == "INVALID_KEY" || kind == "NO_KEY") {
                return null
            }
        }

        // 3. Dự phòng qua Firebase Vertex AI nếu có App Check & Firebase AI SDK
        return try {
            withTimeout(15_000L) {
                if (bitmap != null) {
                    val inputContent = content {
                        image(bitmap)
                        text(prompt)
                    }
                    geminiFlashModel.generateContent(inputContent).text
                } else {
                    geminiFlashModel.generateContent(prompt).text
                }
            }
        } catch (e: CancellationException) {
            if (e !is TimeoutCancellationException) throw e
            null
        } catch (e1: Exception) {
            try {
                withTimeout(10_000L) {
                    if (bitmap != null) {
                        val inputContent = content {
                            image(bitmap)
                            text(prompt)
                        }
                        geminiLiteModel.generateContent(inputContent).text
                    } else {
                        geminiLiteModel.generateContent(prompt).text
                    }
                }
            } catch (e2: CancellationException) {
                if (e2 !is TimeoutCancellationException) throw e2
                null
            } catch (e2: Exception) {
                Log.w(TAG, "All Gemini invocation methods completed with no response", e2)
                null
            }
        }
    }

    /**
     * Bộ thực thi lệnh trực tiếp FULL QUYỀN 100% của gehihi trên App:
     * Tất cả lệnh XÓA, THÊM và SỬA đều yêu cầu xác nhận lại trước khi thực sự thay đổi dữ liệu.
     */
    private fun thucThiLenhTrucTiepTrenApp(prompt: String): KetQuaAiBot? {
        val user = currentUser
        if (user?.isAdmin() != true) {
            // Kỹ thuật viên không được can thiệp vào các lệnh quản trị cơ sở
            return null
        }
        val norm = normalizeVietnameseText(prompt).trim()

        // 0. LỆNH XÓA / SỬA (YÊU CẦU XÁC NHẬN LẠI TRƯỚC KHI THỰC THI)
        val laLenhThem = (norm.contains("them ") || norm.startsWith("them") ||
            norm.contains("tao ") || norm.startsWith("tao") ||
            norm.contains("mo ve") || norm.contains("lap ve")) &&
            !norm.contains("xoa") && !norm.contains("huy bo")

        val coTuHuyThucSu = Regex("\\b(?:huy bo|huy ve|huy lenh|huy quyen|huy boi|huy don)\\b").containsMatchIn(norm) ||
            (Regex("\\bhuy\\b").containsMatchIn(norm) &&
                !norm.contains("ten huy") && !norm.contains("nhan vien huy") &&
                !norm.contains("ktv huy") && !norm.contains("nv huy") &&
                !norm.contains("bam huyet") && !norm.contains("huyet") && !laLenhThem)

        val coTuXoa = !laLenhThem && (norm.contains("xoa") || coTuHuyThucSu || norm.contains("don sach") ||
            norm.contains("clear") || norm.contains("bo bot") || norm.contains("loai bo") ||
            norm.contains("cho nghi") || norm.contains("sa thai"))
        val coTuSua = !laLenhThem && (norm.contains("sua ") || norm.startsWith("sua") ||
            (norm.contains("cap nhat") && !norm.contains("chua cap nhat") && !norm.contains("chua co")) ||
            norm.contains("doi gia") || norm.contains("doi hoa hong") || norm.contains("doi chiet khau") ||
            norm.contains("chinh gia") || norm.contains("chinh hoa hong") || norm.contains("dieu chinh") ||
            norm.contains("thay doi") || norm.contains("doi ten") || norm.contains("doi sdt"))

        if (coTuXoa && Regex("\\bve\\b").containsMatchIn(norm)) {
            if (luots.isEmpty()) {
                return KetQuaAiBot("Hiện tại danh sách vé đang trống, không có vé nào để xóa.", chuyenTab = 0)
            }

            if (norm.contains("dang lam")) {
                val soVe = luots.count { it.dangLam }
                if (soVe == 0) {
                    return KetQuaAiBot("Hiện không có vé nào ở mục Đang làm để xóa.", chuyenTab = 0, chuyenMucVe = 0)
                }
                return taoYeuCauXacNhanGehihi(
                    loai = LoaiLenhChoXacNhan.XOA,
                    tieuDeTomTat = "Xóa toàn bộ $soVe vé đang làm",
                    chiTietXacNhan = "Bạn đang yêu cầu xóa toàn bộ $soVe vé ở mục Đang làm."
                ) {
                    val count = xoaHangLoatVeAdmin("DANG_LAM")
                    KetQuaAiBot(
                        cauTraLoi = "gehihi đã xóa sạch toàn bộ $count vé đang làm theo lệnh của Admin!",
                        hanhDongThucThi = "Đã xóa $count vé đang làm",
                        chuyenTab = 0,
                        chuyenMucVe = 0
                    )
                }
            }

            if (norm.contains("cho chot")) {
                val soVe = luots.count { it.choChot }
                if (soVe == 0) {
                    return KetQuaAiBot("Hiện không có vé nào ở mục Chờ chốt để xóa.", chuyenTab = 0, chuyenMucVe = 1)
                }
                return taoYeuCauXacNhanGehihi(
                    loai = LoaiLenhChoXacNhan.XOA,
                    tieuDeTomTat = "Xóa toàn bộ $soVe vé chờ chốt",
                    chiTietXacNhan = "Bạn đang yêu cầu xóa toàn bộ $soVe vé ở mục Chờ chốt."
                ) {
                    val count = xoaHangLoatVeAdmin("CHO_CHOT")
                    KetQuaAiBot(
                        cauTraLoi = "gehihi đã xóa toàn bộ $count vé chờ chốt!",
                        hanhDongThucThi = "Đã xóa $count vé chờ chốt",
                        chuyenTab = 0,
                        chuyenMucVe = 1
                    )
                }
            }

            if (norm.contains("da chot") || norm.contains("hoan thanh")) {
                val soVe = luots.count { it.daHoanTat }
                if (soVe == 0) {
                    return KetQuaAiBot("Hiện không có vé nào ở mục Đã chốt để xóa.", chuyenTab = 0, chuyenMucVe = 2)
                }
                return taoYeuCauXacNhanGehihi(
                    loai = LoaiLenhChoXacNhan.XOA,
                    tieuDeTomTat = "Xóa toàn bộ $soVe vé đã chốt",
                    chiTietXacNhan = "Bạn đang yêu cầu xóa toàn bộ $soVe vé ở mục Đã chốt."
                ) {
                    val count = xoaHangLoatVeAdmin("DA_CHOT")
                    KetQuaAiBot(
                        cauTraLoi = "gehihi đã xóa toàn bộ $count vé đã chốt!",
                        hanhDongThucThi = "Đã xóa $count vé đã chốt",
                        chuyenTab = 0,
                        chuyenMucVe = 2
                    )
                }
            }

            if (norm.contains("tat ca") || norm.contains("het") || norm.contains("toan bo") || norm.contains("sach")) {
                val soVe = luots.size
                return taoYeuCauXacNhanGehihi(
                    loai = LoaiLenhChoXacNhan.XOA,
                    tieuDeTomTat = "Xóa tất cả $soVe vé trong hệ thống",
                    chiTietXacNhan = "Bạn đang yêu cầu xóa sạch toàn bộ $soVe vé (bao gồm Đang làm, Chờ chốt và Đã chốt)."
                ) {
                    val count = xoaHangLoatVeAdmin("TAT_CA")
                    KetQuaAiBot(
                        cauTraLoi = "gehihi đã xóa toàn bộ $count vé trong danh sách theo lệnh của Admin!",
                        hanhDongThucThi = "Đã xóa toàn bộ $count vé",
                        chuyenTab = 0,
                        chuyenMucVe = 0
                    )
                }
            }

            val target = timVeTheoTenTrongCau(luots, norm) ?: luots.first()
            val khTen = khs.firstOrNull { it.id == target.khId }?.ten ?: "Khách"
            val nvTen = nvs.firstOrNull { it.id == target.nvId }?.ten ?: "KTV"
            val targetId = target.id
            return taoYeuCauXacNhanGehihi(
                loai = LoaiLenhChoXacNhan.XOA,
                tieuDeTomTat = "Xóa vé của khách $khTen (KTV $nvTen)",
                chiTietXacNhan = "Bạn đang yêu cầu xóa vé #${target.id} của khách $khTen (KTV $nvTen, giờ vào ${target.tgbd})."
            ) {
                xoaVe(targetId)
                KetQuaAiBot(
                    cauTraLoi = "gehihi đã xóa vé của khách $khTen khỏi hệ thống.",
                    hanhDongThucThi = "Đã xóa vé khách $khTen",
                    chuyenTab = 0
                )
            }
        }

        // 0A. LỆNH CẤP QUYỀN ADMIN / FULL QUYỀN HOẶC THU HỒI QUYỀN
        if ((norm.contains("cap quyen") || norm.contains("gan mac admin") || norm.contains("len admin") || norm.contains("full quyen") || norm.contains("mo quyen")) &&
            !norm.contains("tao nhan vien") && !norm.contains("tao tai khoan")
        ) {
            val targetTk = taiKhoans.firstOrNull { tk ->
                val shortName = normalizeVietnameseText(tk.hoTen).substringAfterLast(" ")
                (shortName.length >= 2 && norm.contains(shortName)) || norm.contains(tk.username.lowercase())
            }
            if (targetTk != null) {
                val capMacAdmin = norm.contains("admin") || norm.contains("ngang bang") || norm.contains("toan quyen")
                return taoYeuCauXacNhanGehihi(
                    loai = LoaiLenhChoXacNhan.SUA,
                    tieuDeTomTat = if (capMacAdmin) "Cấp mác Admin cho ${targetTk.hoTen}" else "Mở đủ 6 quyền cho ${targetTk.hoTen}",
                    chiTietXacNhan = if (capMacAdmin) {
                        "Bạn đang yêu cầu cấp quyền Admin toàn hệ thống cho tài khoản ${targetTk.hoTen} (SĐT: ${targetTk.username})."
                    } else {
                        "Bạn đang yêu cầu bật đủ 6 quyền chi tiết cho nhân viên ${targetTk.hoTen} (SĐT: ${targetTk.username})."
                    }
                ) {
                    if (capMacAdmin) {
                        toggleMacAdminChoTaiKhoan(targetTk.id, true)
                        KetQuaAiBot(
                            cauTraLoi = "gehihi đã cấp quyền ngang bằng Admin (gắn mác Admin) cho tài khoản ${targetTk.hoTen} (SĐT đăng nhập: ${targetTk.username}).",
                            hanhDongThucThi = "Đã cấp mác Admin cho ${targetTk.hoTen}",
                            chuyenTab = 5
                        )
                    } else {
                        datTatCaQuyenNhanVien(targetTk.id, true)
                        KetQuaAiBot(
                            cauTraLoi = "gehihi đã bật toàn bộ 6 quyền chi tiết cho nhân viên ${targetTk.hoTen} (${targetTk.username}).",
                            hanhDongThucThi = "Đã mở đủ 6 quyền cho ${targetTk.hoTen}",
                            chuyenTab = 5
                        )
                    }
                }
            }
        }

        if (norm.contains("thu hoi quyen") || norm.contains("go mac admin") || norm.contains("huy quyen") || norm.contains("khoa quyen")) {
            val targetTk = taiKhoans.firstOrNull { tk ->
                val shortName = normalizeVietnameseText(tk.hoTen).substringAfterLast(" ")
                (shortName.length >= 2 && norm.contains(shortName)) || norm.contains(tk.username.lowercase())
            }
            if (targetTk != null) {
                return taoYeuCauXacNhanGehihi(
                    loai = LoaiLenhChoXacNhan.SUA,
                    tieuDeTomTat = "Thu hồi quyền của ${targetTk.hoTen}",
                    chiTietXacNhan = "Bạn đang yêu cầu gỡ mác Admin và thu hồi các quyền phụ của tài khoản ${targetTk.hoTen} (${targetTk.username})."
                ) {
                    toggleMacAdminChoTaiKhoan(targetTk.id, false)
                    datTatCaQuyenNhanVien(targetTk.id, false)
                    KetQuaAiBot(
                        cauTraLoi = "gehihi đã thu hồi quyền Admin và khóa các quyền phụ của ${targetTk.hoTen} (${targetTk.username}), đưa về nhân viên mặc định.",
                        hanhDongThucThi = "Đã thu hồi quyền của ${targetTk.hoTen}",
                        chuyenTab = 5
                    )
                }
            }
        }

        // 0B. LỆNH SỬA / ĐỔI EMAIL (GMAIL), SỐ ĐIỆN THOẠI, MẬT KHẨU HOẶC HỌ TÊN CỦA ADMIN & NHÂN VIÊN
        val laLenhSuaTaiKhoan = !laLenhThem && (coTuSua || norm.contains("doi ") || norm.startsWith("doi")) &&
            !norm.contains("chua cap nhat") && !norm.contains("chua co") &&
            (norm.contains("mail") || norm.contains("gmail") || norm.contains("email") ||
                norm.contains("mat khau") || norm.contains("mk") || norm.contains("pass") ||
                ((norm.contains("sdt") || norm.contains("so dien thoai") || norm.contains("tai khoan")) && !norm.contains("khach")))

        if (laLenhSuaTaiKhoan && !coTuXoa) {
            val normWithoutGender = norm.replace("gioi tinh nam", "").replace("gioi tinh nu", "")
                .replace("gt nam", "").replace("gt nu", "")
            val staffMatched = taiKhoans.firstOrNull { tk ->
                if (tk.id == "tk_admin") false
                else {
                    val shortName = normalizeVietnameseText(tk.hoTen).substringAfterLast(" ")
                    (shortName.length >= 2 && Regex("\\b$shortName\\b").containsMatchIn(normWithoutGender)) ||
                        (tk.username.isNotBlank() && normWithoutGender.contains(tk.username.lowercase()))
                }
            }
            val targetTk = if (norm.contains("admin") || norm.contains("chu quan") || norm.contains("cua toi")) {
                taiKhoans.firstOrNull { it.id == "tk_admin" } ?: currentUser
            } else {
                staffMatched
            }

            if (targetTk != null) {
                val isRootAdmin = targetTk.id == "tk_admin"
                val subTabTarget = if (isRootAdmin) 1 else 0
                val linkedNv = nvs.firstOrNull { it.id == targetTk.nvId }

                val emailFound = Regex("[a-zA-Z0-9._%+\\-]+@[a-zA-Z0-9.\\-]+\\.[a-zA-Z]{2,}")
                    .find(prompt)?.value?.trim()?.lowercase()
                val phoneFound = Regex("(0\\d{8,10})")
                    .findAll(norm).map { it.value }.lastOrNull { it != targetTk.username }
                val passFound = if (norm.contains("mat khau") || norm.contains("mk") || norm.contains("pass")) {
                    Regex("(?i)(?:mat khau|mật khẩu|mk|pass|password|thanh|thành|la|là|moi|mới|:|=)\\s*([a-zA-Z0-9_@#\$%^&*!.-]{3,30})\\s*$")
                        .find(prompt)?.groupValues?.get(1)
                } else null
                val nameFound = Regex("(?i)(?:tên thành|ten thanh|tên mới là|ten moi la|đổi tên là|doi ten la)\\s+([\\p{L}\\s]{2,25})")
                    .find(prompt)?.groupValues?.get(1)?.trim()?.takeIf { it.isNotBlank() }

                // Nếu Admin ra lệnh "sửa mail", "đổi gmail", "sửa tài khoản admin" nhưng chưa gõ giá trị mới trong câu
                if (emailFound == null && phoneFound == null && passFound == null && nameFound == null) {
                    val currentMailDisplay = targetTk.email.ifBlank {
                        if (isRootAdmin && cloudUserEmail.isNotBlank()) cloudUserEmail else "chưa gắn Gmail"
                    }
                    return taoYeuCauXacNhanGehihi(
                        loai = LoaiLenhChoXacNhan.SUA,
                        tieuDeTomTat = "Mở màn hình Sửa ${if (isRootAdmin) "Tài khoản Admin gốc (Gmail / SĐT / MK)" else "Tài khoản ${targetTk.hoTen}"}",
                        chiTietXacNhan = "Tài khoản ${targetTk.hoTen} hiện tại:\n" +
                            "• SĐT đăng nhập: ${targetTk.username}\n" +
                            "• Gmail liên kết: $currentMailDisplay\n" +
                            "• Mật khẩu: ${targetTk.matKhauHienThi.ifBlank { DEFAULT_ADMIN_PASS }}\n\n" +
                            "👉 Bạn có thể nhắn trực tiếp: \"Sửa mail admin thành ten_moi@gmail.com\" HOẶC bấm \"Xác nhận thực hiện\" bên dưới để gehihi chuyển thẳng màn hình tới mục ${if (isRootAdmin) "Sửa TK Admin gốc" else "Quản lý TK Nhân viên"} cho bạn đổi ngay!"
                    ) {
                        KetQuaAiBot(
                            cauTraLoi = "gehihi đã chuyển màn hình tới mục ${if (isRootAdmin) "Sửa TK Admin gốc (để bạn đổi Gmail, SĐT hoặc chọn tài khoản Google mới)" else "Cấp quyền & Tài khoản Nhân viên"}.",
                            hanhDongThucThi = "Đã mở mục ${if (isRootAdmin) "Sửa TK Admin gốc" else "Sửa TK ${targetTk.hoTen}"}",
                            chuyenTab = 5,
                            chuyenMucAdmin = subTabTarget,
                            tuDongDongChat = true
                        )
                    }
                }

                val hoTenMoi = nameFound ?: targetTk.hoTen
                val sdtMoi = phoneFound ?: targetTk.username
                val emailMoi = emailFound ?: targetTk.email
                val matKhauMoi = passFound ?: targetTk.matKhauHienThi.ifBlank {
                    if (isRootAdmin) DEFAULT_ADMIN_PASS else "123456"
                }

                val changesDesc = buildList {
                    if (emailFound != null) add("Gmail: ${targetTk.email.ifBlank { "chưa gắn" }} ➔ $emailMoi")
                    if (phoneFound != null) add("SĐT đăng nhập: ${targetTk.username} ➔ $sdtMoi")
                    if (passFound != null) add("Mật khẩu: ${targetTk.matKhauHienThi.ifBlank { "***" }} ➔ $matKhauMoi")
                    if (nameFound != null) add("Họ tên: ${targetTk.hoTen} ➔ $hoTenMoi")
                }.joinToString("\n• ", prefix = "• ")

                return taoYeuCauXacNhanGehihi(
                    loai = LoaiLenhChoXacNhan.SUA,
                    tieuDeTomTat = "Sửa TK ${targetTk.hoTen}: ${emailFound ?: phoneFound ?: passFound ?: hoTenMoi}",
                    chiTietXacNhan = "Bạn đang yêu cầu sửa tài khoản ${targetTk.hoTen}:\n$changesDesc\n\nSau khi xác nhận, màn hình sẽ tự động chuyển tới mục ${if (isRootAdmin) "Sửa TK Admin gốc" else "Cấp quyền & TK Nhân viên"} để bạn kiểm tra."
                ) {
                    adminCapNhatTaiKhoanVaNhanVien(
                        tkId = targetTk.id,
                        hoTenMoi = hoTenMoi,
                        sdtDangNhapMoi = sdtMoi,
                        matKhauMoi = matKhauMoi,
                        gtMoi = linkedNv?.gt ?: "Nam",
                        ghiChuMoi = linkedNv?.gc ?: "",
                        emailMoi = emailMoi
                    )
                    KetQuaAiBot(
                        cauTraLoi = "gehihi đã cập nhật tài khoản ${hoTenMoi}: SĐT $sdtMoi, Gmail ${emailMoi.ifBlank { "chưa gắn" }}, mật khẩu $matKhauMoi.",
                        hanhDongThucThi = "Đã sửa TK $hoTenMoi (${emailFound ?: phoneFound ?: "đã cập nhật"})",
                        chuyenTab = 5,
                        chuyenMucAdmin = subTabTarget,
                        tuDongDongChat = true
                    )
                }
            }
        }

        // 0C. LỆNH NẠP DỮ LIỆU MENU BACKUP CŨ
        if (norm.contains("nap menu") || norm.contains("khoi phuc menu") || norm.contains("menu moi nhat")) {
            val msg = napMenuChuanTuFileBackupCu()
            ghiNhoSuKienDaiHan("Khôi phục 10 dịch vụ & 3 gói từ menu_mới_nhất_2.json", luuNgay = false)
            return KetQuaAiBot(
                cauTraLoi = "gehihi: $msg",
                hanhDongThucThi = "Đã nạp 10 dịch vụ & 3 gói từ menu_mới_nhất_2.json",
                chuyenTab = 2
            )
        }

        // =====================================================================
        // 0D. CÁC LỆNH SỬA TRỰC TIẾP MỌI DỮ LIỆU (DỊCH VỤ, GÓI, VÉ, KHÁCH, SỔ QUỸ, KTV)
        // Tất cả đều qua bước XÁC NHẬN LỆNH SỬA DỮ LIỆU (LoaiLenhChoXacNhan.SUA)
        // =====================================================================
        if (coTuSua && !coTuXoa) {
            // 1) SỬA DỊCH VỤ (VD: "sửa dịch vụ chườm đá nóng giá 80k hoa hồng 30k", "đổi hoa hồng trị liệu 60 phút thành 80k")
            val matchedDv = timDichVuTheoCauLenh(norm)
            if (matchedDv != null && (norm.contains("dich vu") || norm.contains("hoa hong") || norm.contains("chiet khau") || norm.contains("gia ") || norm.contains("bang gia") || !Regex("\\bve\\b").containsMatchIn(norm))) {
                val allAmounts = trichXuatDanhSachSoTien(norm)
                var giaMoi = matchedDv.gia
                var hoaHongMoi = matchedDv.chietKhauVnd

                val giaMatch = Regex("(?:gia|gia ve|gia goc|ve goc)\\s*(?:la|thanh|=|:)?\\s*(\\d+\\s*(?:k|nghin|ngan|tr|trieu|\\d{3,}))").find(norm)
                val hhMatch = Regex("(?:hoa hong|chiet khau|ck)\\s*(?:la|thanh|=|:)?\\s*(\\d+\\s*(?:k|nghin|ngan|tr|trieu|\\d{3,}))").find(norm)

                if (giaMatch != null) {
                    trichXuatSoTien(giaMatch.groupValues[1])?.let { giaMoi = it }
                }
                if (hhMatch != null) {
                    trichXuatSoTien(hhMatch.groupValues[1])?.let { hoaHongMoi = it }
                }
                if (giaMatch == null && hhMatch == null && allAmounts.isNotEmpty()) {
                    if (norm.contains("hoa hong") || norm.contains("chiet khau")) {
                        hoaHongMoi = allAmounts.first()
                        if (allAmounts.size >= 2) giaMoi = allAmounts[1]
                    } else {
                        giaMoi = allAmounts.first()
                        if (allAmounts.size >= 2) hoaHongMoi = allAmounts[1]
                    }
                }
                val phutMoi = Regex("(\\d{2,3})\\s*(?:phut|p)\\b").find(norm)?.groupValues?.get(1)?.toIntOrNull() ?: matchedDv.phut
                val tenMoiMatch = Regex("(?i)(?:đổi tên thành|doi ten thanh|tên mới là|ten moi la)\\s+([^,.;]+)").find(prompt)
                val tenMoi = tenMoiMatch?.groupValues?.get(1)?.trim()?.takeIf { it.isNotBlank() } ?: matchedDv.ten

                return taoYeuCauXacNhanGehihi(
                    loai = LoaiLenhChoXacNhan.SUA,
                    tieuDeTomTat = "Sửa dịch vụ ${matchedDv.ten}: Giá ${formatVnd(giaMoi)}, Hoa hồng ${formatVnd(hoaHongMoi)}",
                    chiTietXacNhan = "Bạn đang yêu cầu sửa dịch vụ \"${matchedDv.ten}\" (áp dụng từ thời điểm này trở đi):\n" +
                        "• Tên dịch vụ: $tenMoi ($phutMoi phút)\n" +
                        "• Giá dịch vụ: ${formatVnd(matchedDv.gia)} ➔ ${formatVnd(giaMoi)}\n" +
                        "• Hoa hồng KTV: ${formatVnd(matchedDv.chietKhauVnd)} ➔ ${formatVnd(hoaHongMoi)}"
                ) {
                    luuDichVu(
                        id = matchedDv.id,
                        ten = tenMoi,
                        phut = phutMoi,
                        gia = giaMoi,
                        moTa = matchedDv.moTa,
                        chietKhauVnd = hoaHongMoi
                    )
                    KetQuaAiBot(
                        cauTraLoi = "gehihi đã cập nhật dịch vụ \"$tenMoi\": Giá mới ${formatVndSpeakable(giaMoi)}, hoa hồng KTV mới ${formatVndSpeakable(hoaHongMoi)} (áp dụng từ thời điểm hiện tại trở đi).",
                        hanhDongThucThi = "Đã sửa DV $tenMoi: Giá ${formatVnd(giaMoi)} • CK ${formatVnd(hoaHongMoi)}",
                        chuyenTab = 2
                    )
                }
            }

            // 2) SỬA GÓI LIỆU TRÌNH HOẶC SỐ BUỔI GÓI CỦA KHÁCH
            if (norm.contains("goi")) {
                val matchedKh = khs.firstOrNull {
                    val shortName = normalizeVietnameseText(it.ten).substringAfterLast(" ")
                    (shortName.length >= 2 && norm.contains(shortName)) || (it.sdt.isNotBlank() && norm.contains(it.sdt))
                }
                val dkCuaKhach = if (matchedKh != null) dks.firstOrNull { it.khId == matchedKh.id } else null
                val soBuoiMatch = Regex("(\\d{1,2})\\s*(?:buoi|luot|ve)").find(norm)?.groupValues?.get(1)?.toIntOrNull()

                if (matchedKh != null && dkCuaKhach != null && soBuoiMatch != null) {
                    val goiInfo = gois.firstOrNull { it.id == dkCuaKhach.goiId }
                    val tongBuoi = goiInfo?.soBuoi ?: 10
                    val luotDungMoi = if (norm.contains("con lai") || norm.contains("con ")) {
                        (tongBuoi - soBuoiMatch).coerceIn(0, tongBuoi)
                    } else {
                        soBuoiMatch.coerceIn(0, tongBuoi)
                    }
                    return taoYeuCauXacNhanGehihi(
                        loai = LoaiLenhChoXacNhan.SUA,
                        tieuDeTomTat = "Sửa tiến độ gói của ${matchedKh.ten}: Đã dùng $luotDungMoi/$tongBuoi buổi",
                        chiTietXacNhan = "Bạn đang yêu cầu sửa số buổi đã dùng trong gói \"${goiInfo?.ten ?: "Liệu trình"}\" của khách ${matchedKh.ten}:\n" +
                            "• Đã dùng: ${dkCuaKhach.luotDaDung}/$tongBuoi buổi ➔ $luotDungMoi/$tongBuoi buổi (Còn lại ${tongBuoi - luotDungMoi} buổi)"
                    ) {
                        suaDangKyGoiKhach(dkCuaKhach.id, luotDungMoi)
                        KetQuaAiBot(
                            cauTraLoi = "gehihi đã cập nhật gói của khách ${matchedKh.ten}: Đã dùng $luotDungMoi/$tongBuoi buổi (còn ${tongBuoi - luotDungMoi} buổi).",
                            hanhDongThucThi = "Đã sửa gói KH ${matchedKh.ten}: $luotDungMoi/$tongBuoi buổi",
                            chuyenTab = 1,
                            chuyenMucNguoi = 0
                        )
                    }
                }

                val matchedGoi = gois.firstOrNull { norm.contains(normalizeVietnameseText(it.ten)) } ?: gois.firstOrNull()
                if (matchedGoi != null) {
                    val giaMoi = trichXuatSoTien(norm) ?: matchedGoi.gia
                    val soBuoiGoiMoi = soBuoiMatch ?: matchedGoi.soBuoi
                    return taoYeuCauXacNhanGehihi(
                        loai = LoaiLenhChoXacNhan.SUA,
                        tieuDeTomTat = "Sửa gói ${matchedGoi.ten}: $soBuoiGoiMoi buổi - ${formatVnd(giaMoi)}",
                        chiTietXacNhan = "Bạn đang yêu cầu sửa gói liệu trình \"${matchedGoi.ten}\":\n" +
                            "• Số buổi: ${matchedGoi.soBuoi} ➔ $soBuoiGoiMoi buổi\n" +
                            "• Giá gói: ${formatVnd(matchedGoi.gia)} ➔ ${formatVnd(giaMoi)}"
                    ) {
                        luuGoiLieuTrinh(
                            id = matchedGoi.id,
                            ten = matchedGoi.ten,
                            dvIds = matchedGoi.dvIds,
                            soBuoi = soBuoiGoiMoi,
                            gia = giaMoi,
                            chiTietLuot = matchedGoi.chiTietLuot,
                            dvTangKem = matchedGoi.dvTangKem
                        )
                        KetQuaAiBot(
                            cauTraLoi = "gehihi đã cập nhật gói \"${matchedGoi.ten}\": $soBuoiGoiMoi buổi, giá ${formatVndSpeakable(giaMoi)}.",
                            hanhDongThucThi = "Đã sửa gói ${matchedGoi.ten}: ${formatVnd(giaMoi)}",
                            chuyenTab = 2
                        )
                    }
                }
            }

            // 3) SỬA VÉ (GIÁ VÉ, HOA HỒNG RIÊNG CỦA VÉ, KTV, KHÁCH, GIỜ VÀO/RA)
            if (Regex("\\bve\\b").containsMatchIn(norm) || norm.contains("gia ve") || norm.contains("hoa hong ve")) {
                val targetVe = timVeTheoTenTrongCau(luots, norm) ?: luots.firstOrNull()
                if (targetVe == null) {
                    return KetQuaAiBot("Hiện chưa có vé nào trong danh sách để sửa.", chuyenTab = 0)
                }
                val khHienTai = khs.firstOrNull { it.id == targetVe.khId }
                val nvHienTai = nvs.firstOrNull { it.id == targetVe.nvId }
                val hoaHongHienTai = tinhHoaHongVe(targetVe)

                val allAmounts = trichXuatDanhSachSoTien(norm)
                var thuMoi = targetVe.thu
                var hoaHongMoi: Long? = targetVe.hoaHongChot ?: hoaHongHienTai

                val giaMatch = Regex("(?:gia|gia ve|thu|tien ve)\\s*(?:la|thanh|=|:)?\\s*(\\d+\\s*(?:k|nghin|ngan|tr|trieu|\\d{3,}))").find(norm)
                val hhMatch = Regex("(?:hoa hong|chiet khau|ck)\\s*(?:la|thanh|=|:)?\\s*(\\d+\\s*(?:k|nghin|ngan|tr|trieu|\\d{3,}))").find(norm)

                if (giaMatch != null) {
                    trichXuatSoTien(giaMatch.groupValues[1])?.let { thuMoi = it }
                }
                if (hhMatch != null) {
                    trichXuatSoTien(hhMatch.groupValues[1])?.let { hoaHongMoi = it }
                }
                if (giaMatch == null && hhMatch == null && allAmounts.isNotEmpty()) {
                    if (norm.contains("hoa hong") || norm.contains("chiet khau")) {
                        hoaHongMoi = allAmounts.first()
                    } else {
                        thuMoi = allAmounts.first()
                        if (allAmounts.size >= 2) hoaHongMoi = allAmounts[1]
                    }
                }

                val nvMoi = nvs.firstOrNull { nv ->
                    val shortName = normalizeVietnameseText(nv.ten).substringAfterLast(" ")
                    nv.id != targetVe.nvId && shortName.length >= 2 && (norm.contains("ktv $shortName") || norm.contains("nhan vien $shortName") || norm.contains("sang $shortName"))
                } ?: nvHienTai

                val timesFound = Regex("\\b([01]?\\d|2[0-3]):([0-5]\\d)\\b").findAll(norm).map { it.value }.toList()
                val tgbdMoi = timesFound.getOrNull(0) ?: targetVe.tgbd
                val tgktMoi = timesFound.getOrNull(1) ?: targetVe.tgkt

                return taoYeuCauXacNhanGehihi(
                    loai = LoaiLenhChoXacNhan.SUA,
                    tieuDeTomTat = "Sửa vé khách ${khHienTai?.ten ?: "Khách"}: Thu ${formatVnd(thuMoi)}, Hoa hồng ${formatVnd(hoaHongMoi ?: 0L)}",
                    chiTietXacNhan = "Bạn đang yêu cầu sửa vé #${targetVe.id} của khách ${khHienTai?.ten ?: "Khách"}:\n" +
                        "• KTV phụ trách: ${nvHienTai?.ten ?: "KTV"} ➔ ${nvMoi?.ten ?: "KTV"}\n" +
                        "• Giờ làm: ${targetVe.tgbd}${if (targetVe.tgkt.isNotBlank()) " - ${targetVe.tgkt}" else ""} ➔ $tgbdMoi${if (tgktMoi.isNotBlank()) " - $tgktMoi" else ""}\n" +
                        "• Tiền thu vé: ${formatVnd(targetVe.thu)} ➔ ${formatVnd(thuMoi)}\n" +
                        "• Hoa hồng KTV: ${formatVnd(hoaHongHienTai)} ➔ ${formatVnd(hoaHongMoi ?: 0L)}"
                ) {
                    suaToanBoVeAdmin(
                        veId = targetVe.id,
                        khIdMoi = targetVe.khId,
                        nvIdMoi = nvMoi?.id ?: targetVe.nvId,
                        dvIdsMoi = targetVe.dvIds,
                        dkIdMoi = targetVe.dkId,
                        dvNgoaiMoi = targetVe.dvNgoai,
                        tgbdMoi = tgbdMoi,
                        tgktMoi = tgktMoi,
                        ngayMoi = targetVe.ngay,
                        thuMoi = thuMoi,
                        hoaHongMoi = hoaHongMoi
                    )
                    val subTabVeTarget = when {
                        targetVe.dangLam -> 0
                        targetVe.choChot -> 1
                        else -> 2
                    }
                    KetQuaAiBot(
                        cauTraLoi = "gehihi đã cập nhật vé của khách ${khHienTai?.ten ?: "Khách"}: Tiền thu ${formatVndSpeakable(thuMoi)}, hoa hồng KTV ${formatVndSpeakable(hoaHongMoi ?: 0L)} (đã đồng bộ sổ quỹ & bảng lương).",
                        hanhDongThucThi = "Đã sửa vé #${targetVe.id}: Thu ${formatVnd(thuMoi)} • CK ${formatVnd(hoaHongMoi ?: 0L)}",
                        chuyenTab = 0,
                        chuyenMucVe = subTabVeTarget,
                        tuDongDongChat = true
                    )
                }
            }

            // 4) SỬA THÔNG TIN KHÁCH HÀNG
            if (norm.contains("khach")) {
                val matchedKh = khs.firstOrNull {
                    val shortName = normalizeVietnameseText(it.ten).substringAfterLast(" ")
                    (shortName.length >= 2 && norm.contains(shortName)) || (it.sdt.isNotBlank() && norm.contains(it.sdt))
                } ?: khs.firstOrNull()
                if (matchedKh != null) {
                    val newPhone = Regex("(0\\d{8,10})").findAll(norm).map { it.value }.lastOrNull { it != matchedKh.sdt } ?: matchedKh.sdt
                    val nameMatch = Regex("(?i)(?:tên thành|ten thanh|tên mới là|ten moi la|thành|thanh)\\s+([\\p{L}\\s]{2,25})").find(prompt)
                    val newName = nameMatch?.groupValues?.get(1)?.trim()?.takeIf { it.isNotBlank() } ?: matchedKh.ten
                    return taoYeuCauXacNhanGehihi(
                        loai = LoaiLenhChoXacNhan.SUA,
                        tieuDeTomTat = "Sửa khách hàng ${matchedKh.ten} ➔ $newName ($newPhone)",
                        chiTietXacNhan = "Bạn đang yêu cầu sửa thông tin khách hàng:\n" +
                            "• Họ tên: ${matchedKh.ten} ➔ $newName\n" +
                            "• Số điện thoại: ${matchedKh.sdt} ➔ $newPhone"
                    ) {
                        suaKhachHang(matchedKh.id, newName, newPhone)
                        KetQuaAiBot(
                            cauTraLoi = "gehihi đã cập nhật thông tin khách hàng thành: $newName (SĐT: $newPhone).",
                            hanhDongThucThi = "Đã sửa KH: $newName ($newPhone)",
                            chuyenTab = 1,
                            chuyenMucNguoi = 0,
                            tuDongDongChat = true
                        )
                    }
                }
            }

            // 5) SỬA GIAO DỊCH SỔ QUỸ THU / CHI
            if (norm.contains("so quy") || norm.contains("phieu thu") || norm.contains("phieu chi") || norm.contains("giao dich")) {
                val targetTc = tcs.firstOrNull { norm.contains(normalizeVietnameseText(it.lyDo)) } ?: tcs.firstOrNull()
                val tienMoi = trichXuatSoTien(norm) ?: targetTc?.tien ?: 0L
                if (targetTc != null && tienMoi > 0L) {
                    val loaiMoi = when {
                        norm.contains("phieu thu") || norm.contains("sang thu") -> LoaiTC.THU
                        norm.contains("phieu chi") || norm.contains("sang chi") -> LoaiTC.CHI
                        else -> targetTc.loai
                    }
                    return taoYeuCauXacNhanGehihi(
                        loai = LoaiLenhChoXacNhan.SUA,
                        tieuDeTomTat = "Sửa giao dịch sổ quỹ: ${targetTc.lyDo} ➔ ${formatVnd(tienMoi)}",
                        chiTietXacNhan = "Bạn đang yêu cầu sửa giao dịch Sổ quỹ:\n" +
                            "• Nội dung: ${targetTc.lyDo}\n" +
                            "• Loại phiếu: ${targetTc.loai.name} ➔ ${loaiMoi.name}\n" +
                            "• Số tiền: ${formatVnd(targetTc.tien)} ➔ ${formatVnd(tienMoi)}"
                    ) {
                        suaGiaoDichSoQuy(targetTc.id, loaiMoi, tienMoi, targetTc.lyDo, targetTc.ngay)
                        KetQuaAiBot(
                            cauTraLoi = "gehihi đã cập nhật giao dịch Sổ quỹ \"${targetTc.lyDo}\" thành ${formatVndSpeakable(tienMoi)}.",
                            hanhDongThucThi = "Đã sửa Sổ quỹ: ${formatVnd(tienMoi)}",
                            chuyenTab = 3,
                            tuDongDongChat = true
                        )
                    }
                }
            }

            // 6) SỬA THÔNG TIN NHÂN VIÊN KTV (HỌ TÊN, SĐT, GIỚI TÍNH, CHUYÊN MÔN)
            if (norm.contains("nhan vien") || norm.contains("ktv")) {
                val matchedNv = nvs.firstOrNull { nv ->
                    val shortName = normalizeVietnameseText(nv.ten).substringAfterLast(" ")
                    (shortName.length >= 2 && norm.contains(shortName)) || (nv.sdt.isNotBlank() && norm.contains(nv.sdt))
                } ?: nvs.firstOrNull()
                if (matchedNv != null) {
                    val newPhone = Regex("(0\\d{8,10})").findAll(norm).map { it.value }.lastOrNull { it != matchedNv.sdt } ?: matchedNv.sdt
                    val nameMatch = Regex("(?i)(?:tên thành|ten thanh|tên mới là|ten moi la|đổi tên là|doi ten la|thành|thanh)\\s+([\\p{L}\\s]{2,25})").find(prompt)
                    val newName = nameMatch?.groupValues?.get(1)?.trim()?.takeIf { it.isNotBlank() } ?: matchedNv.ten
                    val newGt = when {
                        norm.contains("sang nu") || norm.endsWith(" nu") -> "Nữ"
                        norm.contains("sang nam") || norm.endsWith(" nam") -> "Nam"
                        else -> matchedNv.gt
                    }
                    val linkedTk = taiKhoans.firstOrNull { it.nvId == matchedNv.id }
                    return taoYeuCauXacNhanGehihi(
                        loai = LoaiLenhChoXacNhan.SUA,
                        tieuDeTomTat = "Sửa KTV ${matchedNv.ten} ➔ $newName ($newPhone)",
                        chiTietXacNhan = "Bạn đang yêu cầu sửa thông tin Nhân viên KTV:\n" +
                            "• Họ tên: ${matchedNv.ten} ➔ $newName ($newGt)\n" +
                            "• Số điện thoại: ${matchedNv.sdt} ➔ $newPhone"
                    ) {
                        if (linkedTk != null) {
                            adminCapNhatTaiKhoanVaNhanVien(
                                tkId = linkedTk.id,
                                hoTenMoi = newName,
                                sdtDangNhapMoi = newPhone,
                                matKhauMoi = linkedTk.matKhauHienThi.ifBlank { "123456" },
                                gtMoi = newGt,
                                ghiChuMoi = matchedNv.gc,
                                emailMoi = linkedTk.email
                            )
                        } else {
                            val idx = nvs.indexOfFirst { it.id == matchedNv.id }
                            if (idx >= 0) {
                                nvs[idx] = nvs[idx].copy(ten = newName, sdt = newPhone, gt = newGt)
                                saveToPrefs()
                            }
                        }
                        KetQuaAiBot(
                            cauTraLoi = "gehihi đã cập nhật nhân viên KTV thành: $newName (SĐT: $newPhone, $newGt).",
                            hanhDongThucThi = "Đã sửa KTV: $newName ($newPhone)",
                            chuyenTab = 1,
                            chuyenMucNguoi = 1,
                            tuDongDongChat = true
                        )
                    }
                }
            }
        }

        // 0E. LỆNH ĐIỀU HƯỚNG / CHUYỂN HƯỚNG TỚI MỌI TAB & MỤC CON (ƯU TIÊN TRƯỚC KHI RƠI XUỐNG HỎI ĐÁP)
        val coTuDieuHuong = norm.contains("chuyen huong") ||
            norm.startsWith("chuyen sang") ||
            norm.startsWith("chuyen toi") ||
            norm.startsWith("chuyen den") ||
            norm.startsWith("chuyen qua") ||
            norm.startsWith("di toi") ||
            norm.startsWith("di den") ||
            norm.startsWith("vao muc") ||
            norm.startsWith("vao tab") ||
            norm.startsWith("vao trang") ||
            norm.startsWith("mo muc") ||
            norm.startsWith("mo tab") ||
            norm.startsWith("mo trang") ||
            norm.startsWith("mo man hinh") ||
            norm.startsWith("mo danh sach") ||
            norm.startsWith("xem muc") ||
            norm.startsWith("xem tab") ||
            norm.startsWith("dua toi") ||
            norm.startsWith("quay ve") ||
            norm == "ve trang chu" ||
            norm == "trang chu"

        if (coTuDieuHuong && !coTuXoa && !coTuSua && !norm.contains("them ") && !norm.contains("tao ")) {
            return when {
                (norm.contains("nhan vien") || norm.contains("ktv") || norm.contains("nhan su")) &&
                    (norm.contains("quyen") || norm.contains("phan quyen") || norm.contains("tai khoan")) ->
                    KetQuaAiBot(
                        cauTraLoi = "gehihi đã chuyển hướng tới mục Quản lý Tài khoản & Cấp quyền Nhân viên.",
                        hanhDongThucThi = "Chuyển tới mục Cấp quyền & TK Nhân viên",
                        chuyenTab = 5,
                        chuyenMucAdmin = 0,
                        tuDongDongChat = true
                    )
                norm.contains("nhan vien") || norm.contains("ktv") || norm.contains("nhan su") || norm.contains("ky thuat vien") ->
                    KetQuaAiBot(
                        cauTraLoi = "gehihi đã chuyển hướng tới mục Danh sách Nhân viên KTV.",
                        hanhDongThucThi = "Chuyển tới mục Nhân viên KTV",
                        chuyenTab = 1,
                        chuyenMucNguoi = 1,
                        tuDongDongChat = true
                    )
                norm.contains("khach") || norm.contains("the goi") || norm.contains("goi khach") ->
                    KetQuaAiBot(
                        cauTraLoi = "gehihi đã chuyển hướng tới mục Khách hàng & Thẻ gói.",
                        hanhDongThucThi = "Chuyển tới mục Khách hàng & Gói",
                        chuyenTab = 1,
                        chuyenMucNguoi = 0,
                        tuDongDongChat = true
                    )
                norm.contains("sao luu") || norm.contains("backup") || norm.contains("khoi phuc") || norm.contains("xoa du lieu") ->
                    KetQuaAiBot(
                        cauTraLoi = "gehihi đã chuyển hướng tới mục Sao lưu, Khôi phục & Xóa dữ liệu.",
                        hanhDongThucThi = "Chuyển tới mục Sao lưu & Khôi phục",
                        chuyenTab = 5,
                        chuyenMucAdmin = 2,
                        tuDongDongChat = true
                    )
                norm.contains("admin") || norm.contains("mail") || norm.contains("gmail") ->
                    KetQuaAiBot(
                        cauTraLoi = "gehihi đã chuyển hướng tới mục Sửa Tài khoản Admin gốc.",
                        hanhDongThucThi = "Chuyển tới mục Sửa TK Admin gốc",
                        chuyenTab = 5,
                        chuyenMucAdmin = 1,
                        tuDongDongChat = true
                    )
                norm.contains("quyen") || norm.contains("tai khoan") || norm.contains("quan tri") ->
                    KetQuaAiBot(
                        cauTraLoi = "gehihi đã chuyển hướng tới tab Quyền hạn & Tài khoản.",
                        hanhDongThucThi = "Chuyển tới Tab Quyền hạn",
                        chuyenTab = 5,
                        chuyenMucAdmin = 0,
                        tuDongDongChat = true
                    )
                norm.contains("so quy") || norm.contains("thu chi") || norm.contains("phieu thu") || norm.contains("phieu chi") || norm.contains("quy") ->
                    KetQuaAiBot(
                        cauTraLoi = "gehihi đã chuyển hướng tới tab Sổ quỹ Thu Chi.",
                        hanhDongThucThi = "Chuyển tới Tab Sổ quỹ",
                        chuyenTab = 3,
                        tuDongDongChat = true
                    )
                norm.contains("bao cao") || norm.contains("doanh thu") || norm.contains("bang luong") || norm.contains("luong") || norm.contains("hoa hong") || norm.contains("lai rong") ->
                    KetQuaAiBot(
                        cauTraLoi = "gehihi đã chuyển hướng tới tab Báo cáo Doanh thu & Bảng lương.",
                        hanhDongThucThi = "Chuyển tới Tab Báo cáo",
                        chuyenTab = 4,
                        tuDongDongChat = true
                    )
                norm.contains("menu") || norm.contains("bang gia") || norm.contains("dich vu") || norm.contains("goi") ->
                    KetQuaAiBot(
                        cauTraLoi = "gehihi đã chuyển hướng tới tab Dịch vụ & Gói liệu trình.",
                        hanhDongThucThi = "Chuyển tới Tab Dịch vụ",
                        chuyenTab = 2,
                        tuDongDongChat = true
                    )
                norm.contains("cho chot") ->
                    KetQuaAiBot(
                        cauTraLoi = "gehihi đã chuyển hướng tới mục Vé Chờ chốt.",
                        hanhDongThucThi = "Chuyển tới mục Vé Chờ chốt",
                        chuyenTab = 0,
                        chuyenMucVe = 1,
                        tuDongDongChat = true
                    )
                norm.contains("da chot") || norm.contains("lich su ve") ->
                    KetQuaAiBot(
                        cauTraLoi = "gehihi đã chuyển hướng tới mục Vé Đã chốt.",
                        hanhDongThucThi = "Chuyển tới mục Vé Đã chốt",
                        chuyenTab = 0,
                        chuyenMucVe = 2,
                        tuDongDongChat = true
                    )
                else ->
                    KetQuaAiBot(
                        cauTraLoi = "gehihi đã chuyển hướng về trang chủ Vận hành Vé.",
                        hanhDongThucThi = "Chuyển tới Trang chủ Vé",
                        chuyenTab = 0,
                        chuyenMucVe = 0,
                        tuDongDongChat = true
                    )
            }
        }

        // 1. LỆNH MỞ VÉ / TẠO VÉ / THÊM VÉ / LÊN VÉ / ĐẶT VÉ (YÊU CẦU XÁC NHẬN LẠI TRƯỚC KHI THÊM)
        val laLenhTaoVe = norm.contains("them ve") ||
            norm.contains("mo ve") ||
            norm.contains("tao ve") ||
            norm.contains("len ve") ||
            norm.contains("dat ve") ||
            norm.startsWith("ve moi")
        if (laLenhTaoVe) {
            return chuanBiXacNhanTaoVeTuCauLenh(prompt, norm)
        }

        // 2. LỆNH CHỐT VÉ / XÁC NHẬN VÉ
        val laLenhChotVe = norm.contains("chot ve") ||
            norm.contains("chot tat ca") ||
            norm.contains("chot het") ||
            norm.contains("xac nhan ve")
        if (laLenhChotVe) {
            val choChot = luots.filter { it.choChot }
            if (choChot.isNotEmpty()) {
                val matched = timVeTheoTenTrongCau(choChot, norm)
                val dsCanChot = if (norm.contains("tat ca") || norm.contains("het") || matched == null) choChot else listOf(matched)
                var tongHoaHong = 0L
                dsCanChot.forEach { ve ->
                    tongHoaHong += tinhHoaHongVe(ve)
                    xacNhanChotVe(ve.id)
                }
                ghiNhoSuKienDaiHan("Chốt ${dsCanChot.size} vé, trích hoa hồng ${formatVnd(tongHoaHong)}", luuNgay = false)
                return KetQuaAiBot(
                    cauTraLoi = "gehihi đã chốt thành công ${dsCanChot.size} vé và tự động trích ${formatVndSpeakable(tongHoaHong)} tiền hoa hồng KTV vào Sổ quỹ.",
                    hanhDongThucThi = "Đã chốt ${dsCanChot.size} vé (Chuyển sang mục Đã chốt)",
                    chuyenTab = 0,
                    chuyenMucVe = 2
                )
            }
            val dangLam = luots.filter { it.dangLam }
            if (dangLam.isNotEmpty()) {
                val matched = timVeTheoTenTrongCau(dangLam, norm)
                val dsCanChot = if (norm.contains("tat ca") || norm.contains("het") || matched == null) dangLam else listOf(matched)
                var tongHoaHong = 0L
                dsCanChot.forEach { ve ->
                    hoanThanhVe(ve.id, nowTimeStr(), ve.thu)
                    tongHoaHong += tinhHoaHongVe(ve)
                    xacNhanChotVe(ve.id)
                }
                ghiNhoSuKienDaiHan("Hoàn thành & chốt ${dsCanChot.size} vé, hoa hồng ${formatVnd(tongHoaHong)}", luuNgay = false)
                return KetQuaAiBot(
                    cauTraLoi = "gehihi đã hoàn thành và chốt luôn ${dsCanChot.size} vé đang làm, trích tổng hoa hồng ${formatVndSpeakable(tongHoaHong)} cho KTV.",
                    hanhDongThucThi = "Đã hoàn thành & chốt ${dsCanChot.size} vé",
                    chuyenTab = 0,
                    chuyenMucVe = 2
                )
            }
            return KetQuaAiBot(
                cauTraLoi = "Hiện tại không có vé nào đang chờ chốt hoặc đang làm.",
                chuyenTab = 0
            )
        }

        // 3. LỆNH HOÀN THÀNH VÉ / XONG VÉ / KẾT THÚC VÉ
        val laLenhHoanThanhVe = norm.contains("hoan thanh") ||
            norm.contains("ket thuc ve") ||
            norm.contains("xong ve")
        if (laLenhHoanThanhVe && (norm.contains("ve") || norm.contains("tat ca") || norm.contains("het"))) {
            val dangLam = luots.filter { it.dangLam }
            if (dangLam.isEmpty()) {
                return KetQuaAiBot(
                    cauTraLoi = "Hiện không có vé nào đang làm để hoàn thành.",
                    chuyenTab = 0,
                    chuyenMucVe = 0
                )
            }
            val matched = timVeTheoTenTrongCau(dangLam, norm)
            val dsCanHoanThanh = if (norm.contains("tat ca") || norm.contains("het") || matched == null) dangLam else listOf(matched)
            dsCanHoanThanh.forEach { ve ->
                hoanThanhVe(ve.id, nowTimeStr(), ve.thu)
            }
            ghiNhoSuKienDaiHan("Hoàn thành ${dsCanHoanThanh.size} vé đang làm", luuNgay = false)
            return KetQuaAiBot(
                cauTraLoi = "gehihi đã hoàn thành ${dsCanHoanThanh.size} vé đang làm và chuyển sang mục Chờ chốt.",
                hanhDongThucThi = "Đã hoàn thành ${dsCanHoanThanh.size} vé (Mục Chờ chốt)",
                chuyenTab = 0,
                chuyenMucVe = 1
            )
        }

        // 4. LỆNH XÓA ĐƠN LẺ / XÓA NGẪU NHIÊN / XÓA CẢ CỤM DỮ LIỆU (KHÁCH, NHÂN VIÊN, DỊCH VỤ, GÓI, SỔ QUỸ, TOÀN BỘ APP)
        val coTuTatCa = norm.contains("tat ca") || norm.contains("toan bo") || norm.contains("het") || norm.contains("sach") || norm.contains("ca cum")
        val coTuNgauNhien = norm.contains("ngau nhien") || norm.contains("bat ky") || norm.contains("bot 1") || norm.contains("1 nguoi") || norm.contains("mot nguoi") || norm.contains("1 nhan vien") || norm.contains("mot nhan vien")
        val giuKhungChatDeBaoCao = norm.contains("bao cao ra day") || norm.contains("bao cao tai day") || norm.contains("ra day")

        if (coTuXoa && (norm.contains("lich su chat") || norm.contains("tin nhan chat") || norm.contains("doan chat"))) {
            aiMessages.clear()
            aiMessages.add(
                AiChatMessage(
                    id = "msg_welcome",
                    isUser = false,
                    text = "Đã làm sạch khung trò chuyện. Bộ nhớ sự kiện dài hạn (${aiLongTermMemories.size} ghi nhớ) vẫn được bảo toàn.",
                    actionNote = "Đã làm mới khung chat",
                    thoiGian = "${todayDateStr()} ${nowTimeStr()}"
                )
            )
            saveGehihiMemoryVault()
            return KetQuaAiBot(
                cauTraLoi = "gehihi đã dọn sạch các tin nhắn cũ trong khung trò chuyện.",
                hanhDongThucThi = "Đã dọn lịch sử chat"
            )
        }

        if (coTuXoa && (norm.contains("du lieu") || norm.contains("tat ca du lieu") || norm.contains("toan bo du lieu") ||
            norm.contains("sach du lieu") || norm.contains("reset app") || norm.contains("du lieu ung dung") ||
            norm.contains("het du lieu") || norm.contains("du lieu goc"))) {
            return taoYeuCauXacNhanGehihi(
                loai = LoaiLenhChoXacNhan.XOA,
                tieuDeTomTat = "XÓA SẠCH TẤT CẢ DỮ LIỆU ỨNG DỤNG (Vé, Khách, KTV, Dịch vụ, Gói, Sổ quỹ)",
                chiTietXacNhan = "⚠️ CẢNH BÁO QUAN TRỌNG:\nBạn đang yêu cầu gehihi xóa sạch toàn bộ dữ liệu trên cả máy và Cloud (Vé: ${luots.size}, Khách: ${khs.size}, KTV: ${nvs.size}, Dịch vụ: ${dvs.size}, Gói: ${gois.size}, Sổ quỹ: ${tcs.size}), chỉ giữ lại tài khoản Admin đang đăng nhập."
            ) {
                val res = xoaTatCaDuLieuUngDungAdmin(matKhauNhap = "", boQuaKiemTraMatKhau = true)
                KetQuaAiBot(
                    cauTraLoi = res.getOrElse { "Không thể xóa toàn bộ dữ liệu: ${it.message}" },
                    hanhDongThucThi = "Đã xóa sạch toàn bộ dữ liệu ứng dụng",
                    chuyenTab = 5,
                    chuyenMucAdmin = 2
                )
            }
        }

        if (coTuXoa && (norm.contains("nhan vien") || norm.contains("ktv") || norm.contains("tai khoan"))) {
            if (coTuTatCa) {
                val count = nvs.size
                if (count == 0) return KetQuaAiBot("Danh sách nhân viên KTV hiện đang trống.", chuyenTab = 1, chuyenMucNguoi = 1)
                return taoYeuCauXacNhanGehihi(
                    loai = LoaiLenhChoXacNhan.XOA,
                    tieuDeTomTat = "Xóa toàn bộ $count nhân viên KTV & tài khoản nhân viên",
                    chiTietXacNhan = "Bạn đang yêu cầu xóa toàn bộ $count nhân viên KTV (${nvs.joinToString { it.ten }}) và các tài khoản đăng nhập nhân viên (giữ nguyên tài khoản Admin gốc)."
                ) {
                    val dsTen = nvs.map { it.ten }
                    nvs.toList().forEach { xoaNhanVien(it.id) }
                    KetQuaAiBot(
                        cauTraLoi = "gehihi đã xóa toàn bộ ${dsTen.size} nhân viên KTV (${dsTen.joinToString()}). Hiện danh sách KTV còn 0 người.",
                        hanhDongThucThi = "Đã xóa toàn bộ ${dsTen.size} KTV",
                        chuyenTab = if (giuKhungChatDeBaoCao) null else 1,
                        chuyenMucNguoi = 1
                    )
                }
            }
            val matchedNv = nvs.firstOrNull { nv ->
                val fullNorm = normalizeVietnameseText(nv.ten)
                val shortName = fullNorm.substringAfterLast(" ")
                norm.contains(fullNorm) ||
                    (shortName.length >= 2 && Regex("\\b$shortName\\b").containsMatchIn(norm)) ||
                    (nv.sdt.isNotBlank() && norm.contains(nv.sdt))
            } ?: if (coTuNgauNhien) {
                nvs.randomOrNull()
            } else null

            if (matchedNv != null) {
                return taoYeuCauXacNhanGehihi(
                    loai = LoaiLenhChoXacNhan.XOA,
                    tieuDeTomTat = "Xóa nhân viên & tài khoản: ${matchedNv.ten} (${matchedNv.sdt})",
                    chiTietXacNhan = "Bạn đang yêu cầu xóa nhân viên KTV ${matchedNv.ten} (SĐT: ${matchedNv.sdt}) cùng tài khoản đăng nhập của nhân viên này.\nSau khi xác nhận, gehihi sẽ xóa và báo cáo danh sách nhân viên còn lại."
                ) {
                    val tenDaXoa = matchedNv.ten
                    val sdtDaXoa = matchedNv.sdt
                    xoaNhanVien(matchedNv.id)
                    val conLai = if (nvs.isEmpty()) "Không còn nhân viên nào" else nvs.joinToString(", ") { "${it.ten} (${it.sdt})" }
                    onSwitchPeopleSubTabInternal(1)
                    KetQuaAiBot(
                        cauTraLoi = "gehihi đã xóa nhân viên KTV $tenDaXoa (SĐT: $sdtDaXoa).\n• Báo cáo nhân sự còn lại (${nvs.size} KTV): $conLai.",
                        hanhDongThucThi = "Đã xóa KTV $tenDaXoa (Còn ${nvs.size} KTV)",
                        chuyenTab = if (giuKhungChatDeBaoCao) null else 1,
                        chuyenMucNguoi = 1
                    )
                }
            } else {
                return KetQuaAiBot("Không tìm thấy nhân viên KTV nào phù hợp với yêu cầu xóa. Vui lòng nói rõ tên hoặc SĐT nhân viên.", chuyenTab = 1, chuyenMucNguoi = 1)
            }
        }

        if (coTuXoa && norm.contains("khach")) {
            if (coTuTatCa) {
                val count = khs.size
                if (count == 0) return KetQuaAiBot("Danh sách khách hàng đang trống.", chuyenTab = 1, chuyenMucNguoi = 0)
                return taoYeuCauXacNhanGehihi(
                    loai = LoaiLenhChoXacNhan.XOA,
                    tieuDeTomTat = "Xóa toàn bộ $count khách hàng",
                    chiTietXacNhan = "Bạn đang yêu cầu xóa toàn bộ $count khách hàng và gói đăng ký liên quan."
                ) {
                    val c = khs.size
                    khs.clear()
                    dks.clear()
                    saveToPrefs()
                    KetQuaAiBot("gehihi đã xóa toàn bộ $c khách hàng.", "Đã xóa $c khách hàng", chuyenTab = 1, chuyenMucNguoi = 0)
                }
            }
            val matchedKh = khs.firstOrNull {
                norm.contains(normalizeVietnameseText(it.ten.substringAfterLast(" "))) || (it.sdt.isNotBlank() && norm.contains(it.sdt))
            } ?: if (coTuNgauNhien) khs.randomOrNull() else khs.firstOrNull()
            if (matchedKh != null) {
                return taoYeuCauXacNhanGehihi(
                    loai = LoaiLenhChoXacNhan.XOA,
                    tieuDeTomTat = "Xóa khách hàng ${matchedKh.ten} (${matchedKh.sdt})",
                    chiTietXacNhan = "Bạn đang yêu cầu xóa khách hàng ${matchedKh.ten} (SĐT: ${matchedKh.sdt})."
                ) {
                    xoaKhachHang(matchedKh.id)
                    KetQuaAiBot(
                        cauTraLoi = "gehihi đã xóa khách hàng ${matchedKh.ten} (${matchedKh.sdt}). Danh sách khách hiện còn ${khs.size} người.",
                        hanhDongThucThi = "Đã xóa khách ${matchedKh.ten}",
                        chuyenTab = 1,
                        chuyenMucNguoi = 0
                    )
                }
            } else {
                return KetQuaAiBot("Danh sách khách hàng hiện đang trống.", chuyenTab = 1, chuyenMucNguoi = 0)
            }
        }

        if (coTuXoa && (norm.contains("dich vu") || norm.contains("menu"))) {
            if (coTuTatCa) {
                val count = dvs.size
                if (count == 0) return KetQuaAiBot("Menu dịch vụ hiện đang trống.", chuyenTab = 2)
                return taoYeuCauXacNhanGehihi(
                    loai = LoaiLenhChoXacNhan.XOA,
                    tieuDeTomTat = "Xóa toàn bộ $count dịch vụ trong Menu",
                    chiTietXacNhan = "Bạn đang yêu cầu xóa sạch toàn bộ $count dịch vụ trong Menu của quán."
                ) {
                    val c = dvs.size
                    dvs.clear()
                    prefs.edit().putBoolean("user_wiped_data", true).apply()
                    saveToPrefs()
                    KetQuaAiBot("gehihi đã xóa sạch toàn bộ $c dịch vụ trong Menu.", "Đã xóa toàn bộ $c dịch vụ", chuyenTab = 2)
                }
            }
            val matchedDv = timDichVuTheoCauLenh(norm) ?: if (coTuNgauNhien) dvs.randomOrNull() else dvs.firstOrNull()
            if (matchedDv != null) {
                return taoYeuCauXacNhanGehihi(
                    loai = LoaiLenhChoXacNhan.XOA,
                    tieuDeTomTat = "Xóa dịch vụ ${matchedDv.ten}",
                    chiTietXacNhan = "Bạn đang yêu cầu xóa dịch vụ ${matchedDv.ten} (Giá ${formatVnd(matchedDv.gia)})."
                ) {
                    xoaDichVu(matchedDv.id)
                    KetQuaAiBot("gehihi đã xóa dịch vụ ${matchedDv.ten}. Menu hiện còn ${dvs.size} dịch vụ.", "Đã xóa dịch vụ ${matchedDv.ten}", chuyenTab = 2)
                }
            }
        }

        if (coTuXoa && norm.contains("goi")) {
            if (coTuTatCa) {
                val totalGoi = gois.size
                val totalDk = dks.size
                if (totalGoi == 0 && totalDk == 0) return KetQuaAiBot("Hiện không có gói liệu trình nào để xóa.", chuyenTab = 2)
                return taoYeuCauXacNhanGehihi(
                    loai = LoaiLenhChoXacNhan.XOA,
                    tieuDeTomTat = "Xóa toàn bộ $totalGoi gói mẫu & $totalDk gói khách đăng ký",
                    chiTietXacNhan = "Bạn đang yêu cầu xóa sạch toàn bộ $totalGoi gói liệu trình và $totalDk thẻ gói của khách."
                ) {
                    gois.clear()
                    dks.clear()
                    saveToPrefs()
                    KetQuaAiBot("gehihi đã xóa toàn bộ $totalGoi gói liệu trình và $totalDk thẻ gói của khách.", "Đã xóa toàn bộ gói liệu trình", chuyenTab = 2)
                }
            }
            val matchedGoi = gois.firstOrNull { norm.contains(normalizeVietnameseText(it.ten)) } ?: gois.firstOrNull()
            if (matchedGoi != null) {
                return taoYeuCauXacNhanGehihi(
                    loai = LoaiLenhChoXacNhan.XOA,
                    tieuDeTomTat = "Xóa gói liệu trình ${matchedGoi.ten}",
                    chiTietXacNhan = "Bạn đang yêu cầu xóa gói liệu trình ${matchedGoi.ten} (${matchedGoi.soBuoi} buổi - ${formatVnd(matchedGoi.gia)})."
                ) {
                    xoaGoiLieuTrinh(matchedGoi.id)
                    KetQuaAiBot("gehihi đã xóa gói liệu trình ${matchedGoi.ten}.", "Đã xóa gói ${matchedGoi.ten}", chuyenTab = 2)
                }
            }
        }

        if (coTuXoa && (norm.contains("so quy") || norm.contains("giao dich") || norm.contains("thu chi") || norm.contains("phieu thu") || norm.contains("phieu chi"))) {
            if (coTuTatCa || norm.contains("phieu thu") || norm.contains("phieu chi")) {
                val chiXoaThu = norm.contains("phieu thu") && !norm.contains("phieu chi")
                val chiXoaChi = norm.contains("phieu chi") && !norm.contains("phieu thu")
                val targetList = when {
                    chiXoaThu -> tcs.filter { it.loai == LoaiTC.THU }
                    chiXoaChi -> tcs.filter { it.loai == LoaiTC.CHI }
                    else -> tcs.toList()
                }
                if (targetList.isEmpty()) return KetQuaAiBot("Không có giao dịch Sổ quỹ nào phù hợp để xóa.", chuyenTab = 3)
                val label = when {
                    chiXoaThu -> "toàn bộ ${targetList.size} phiếu THU"
                    chiXoaChi -> "toàn bộ ${targetList.size} phiếu CHI"
                    else -> "toàn bộ ${targetList.size} giao dịch Sổ quỹ"
                }
                return taoYeuCauXacNhanGehihi(
                    loai = LoaiLenhChoXacNhan.XOA,
                    tieuDeTomTat = "Xóa $label",
                    chiTietXacNhan = "Bạn đang yêu cầu xóa $label trong Sổ quỹ."
                ) {
                    val ids = targetList.map { it.id }.toSet()
                    tcs.removeAll { it.id in ids }
                    saveToPrefs()
                    KetQuaAiBot("gehihi đã xóa $label.", "Đã xóa $label", chuyenTab = 3)
                }
            }
            val latest = tcs.firstOrNull()
            if (latest != null) {
                return taoYeuCauXacNhanGehihi(
                    loai = LoaiLenhChoXacNhan.XOA,
                    tieuDeTomTat = "Xóa giao dịch sổ quỹ: ${latest.lyDo}",
                    chiTietXacNhan = "Bạn đang yêu cầu xóa giao dịch gần nhất: ${latest.lyDo} (${formatVnd(latest.tien)})."
                ) {
                    xoaGiaoDichSoQuy(latest.id)
                    KetQuaAiBot("gehihi đã xóa giao dịch sổ quỹ gần nhất: ${latest.lyDo}.", "Đã xóa giao dịch sổ quỹ", chuyenTab = 3)
                }
            }
        }

        // 5. LỆNH THÊM KHÁCH HÀNG (YÊU CẦU XÁC NHẬN LẠI TRƯỚC KHI THÊM)
        if (norm.contains("them khach") || norm.contains("tao khach")) {
            val phone = Regex("(0\\d{8,10})").find(norm)?.value ?: "Đang cập nhật"
            val nameExtracted = trichXuatTenSauTuKhoa(
                prompt,
                listOf("khách hàng", "khach hang", "thêm khách", "them khach", "tạo khách", "tao khach", "tên là", "ten la")
            ).replace(Regex("0\\d{8,10}"), "").replace(Regex("(?i)sđt|sdt|số điện thoại|-|,|:"), "").trim()
                .ifBlank { "Khách mới ${khs.size + 1}" }
            return taoYeuCauXacNhanGehihi(
                loai = LoaiLenhChoXacNhan.THEM,
                tieuDeTomTat = "Thêm khách hàng $nameExtracted ($phone)",
                chiTietXacNhan = "Bạn đang yêu cầu thêm khách hàng mới: Tên \"$nameExtracted\", SĐT định danh \"$phone\"."
            ) {
                val kh = themKhachHang(nameExtracted, phone)
                KetQuaAiBot(
                    cauTraLoi = "gehihi đã thêm khách hàng ${kh?.ten ?: nameExtracted} (SĐT định danh: ${kh?.sdt ?: phone}) vào danh sách Khách hàng.",
                    hanhDongThucThi = "Đã thêm khách: ${kh?.ten ?: nameExtracted} (${kh?.sdt ?: phone})",
                    chuyenTab = 1,
                    chuyenMucNguoi = 0
                )
            }
        }

        // 6. LỆNH TẠO TÀI KHOẢN MỚI / THÊM NHÂN VIÊN KTV (YÊU CẦU XÁC NHẬN LẠI TRƯỚC KHI THÊM)
        val laLenhTaoThemNhanVien = Regex("(?:them|tao|lap)\\b.*\\b(?:nhan vien|ktv|nv|tai khoan|ky thuat vien)\\b").containsMatchIn(norm) ||
            norm.contains("them nhan vien") || norm.contains("them ktv") || norm.contains("them nv") ||
            norm.contains("tao nhan vien") || norm.contains("tao ktv") || norm.contains("tao nv") ||
            norm.contains("tao tai khoan") || norm.contains("them tai khoan")
        if (laLenhTaoThemNhanVien) {
            val userExplicit = Regex("(?i)(?:tên đăng nhập|ten dang nhap|tài khoản|tai khoan|username|tk|user|sđt|sdt|số điện thoại|so dien thoai|dien thoai|phone|tel)\\s*(?:\\b(?:là|la|thành|thanh)\\b|[:=])?\\s*([a-zA-Z0-9_.-]{3,30})").find(prompt)?.groupValues?.get(1)
            val phoneStandalone = Regex("\\b(0\\d{8,10}|\\d{9,11}|113|114|115)\\b").find(norm)?.value
            val phone = userExplicit?.takeIf { it.isNotBlank() } ?: phoneStandalone?.takeIf { it.isNotBlank() } ?: ""

            val passMatch = Regex("(?i)(?:mật khẩu|mat khau|mk|password|pass)\\s*(?:\\b(?:là|la|thành|thanh)\\b|[:=])?\\s*([a-zA-Z0-9_@#\$%^&*!.-]{3,30})").find(prompt)
            val pass = passMatch?.groupValues?.get(1) ?: "123456"
            val gt = if (Regex("(?i)(?:giới tính|gioi tinh)?\\s*[:=]?\\s*(?:nu|nữ)").containsMatchIn(prompt)) "Nữ" else "Nam"
            val laAdmin = norm.contains("admin")
            val emailFound = Regex("(?i)\\b[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}\\b").find(prompt)?.value ?: ""

            // Bóc tách tên KTV thông minh trước các từ khóa thuộc tính
            var rawName = trichXuatTenSauTuKhoa(
                prompt,
                listOf(
                    "tạo cho tôi 1 nhân viên tên là", "tao cho toi 1 nhan vien ten la",
                    "tạo cho tôi 1 nhân viên tên", "tao cho toi 1 nhan vien ten",
                    "tạo cho tôi 1 nhân viên", "tao cho toi 1 nhan vien",
                    "tạo cho tôi nhân viên tên là", "tao cho toi nhan vien ten la",
                    "tạo cho tôi nhân viên tên", "tao cho toi nhan vien ten",
                    "thêm cho tôi 1 nhân viên tên là", "them cho toi 1 nhan vien ten la",
                    "thêm cho tôi 1 nhân viên tên", "them cho toi 1 nhan vien ten",
                    "thêm cho tôi 1 nhân viên", "them cho toi 1 nhan vien",
                    "tạo 1 nhân viên tên là", "tao 1 nhan vien ten la",
                    "tạo 1 nhân viên tên", "tao 1 nhan vien ten",
                    "tạo 1 nhân viên", "tao 1 nhan vien",
                    "thêm 1 nhân viên tên là", "them 1 nhan vien ten la",
                    "thêm 1 nhân viên tên", "them 1 nhan vien ten",
                    "thêm 1 nhân viên", "them 1 nhan vien",
                    "thêm nhân viên tên là", "them nhan vien ten la", "thêm nhân viên tên", "them nhan vien ten",
                    "thêm ktv tên là", "them ktv ten la", "thêm ktv tên", "them ktv ten",
                    "thêm nv tên là", "them nv ten la", "thêm nv tên", "them nv ten",
                    "tạo nhân viên tên là", "tao nhan vien ten la", "tạo nhân viên tên", "tao nhan vien ten",
                    "tạo ktv tên", "tao ktv ten", "tạo nv tên", "tao nv ten",
                    "thêm nhân viên", "them nhan vien", "thêm ktv", "them ktv", "thêm nv", "them nv",
                    "tạo nhân viên", "tao nhan vien", "tạo ktv", "tao ktv", "tạo nv", "tao nv",
                    "tài khoản cho", "tai khoan cho", "tài khoản", "tai khoan",
                    "nhân viên tên là", "nhan vien ten la", "nhân viên tên", "nhan vien ten",
                    "ktv tên là", "ktv ten la", "ktv tên", "ktv ten",
                    "nhân viên", "nhan vien", "ktv", "kỹ thuật viên", "tên là", "ten la"
                )
            )
            val splitKeywords = listOf("giới tính", "gioi tinh", "tên đăng nhập", "ten dang nhap", "tài khoản", "tai khoan", "username", "tk", "sdt", "sđt", "số điện thoại", "so dien thoai", "mật khẩu", "mat khau", "mk", "pass", "mail", "email", "admin")
            val cutIdx = splitKeywords.map { kw -> rawName.lowercase().indexOf(kw) }.filter { it >= 0 }.minOrNull()
            if (cutIdx != null && cutIdx > 0) {
                rawName = rawName.substring(0, cutIdx)
            }
            val nameExtracted = rawName
                .replace(Regex("(?i)0\\d{8,10}"), "")
                .replace(Regex("(?i)tên\\s+là|ten\\s+la|tên|ten|sđt|sdt|số điện thoại|so dien thoai|tài khoản|tai khoan|username|tk|admin|nam|nữ|nu|cho|-|,|:"), "")
                .trim()
                .split(" ")
                .filter { it.isNotBlank() }
                .joinToString(" ") { it.replaceFirstChar { c -> c.uppercase() } }
                .ifBlank { "KTV Mới" }

            if (phone.isBlank()) {
                return KetQuaAiBot(
                    cauTraLoi = "Để thêm nhân viên \"$nameExtracted\", bạn vui lòng cung cấp Số điện thoại hoặc Tên đăng nhập (dùng làm tên đăng nhập tài khoản). Ví dụ:\n👉 \"Thêm nv $nameExtracted sđt 0912345678 giới tính $gt\"",
                    hanhDongThucThi = "Cần SĐT/Tên đăng nhập để tạo tài khoản KTV",
                    chuyenTab = 1,
                    chuyenMucNguoi = 1
                )
            }

            return taoYeuCauXacNhanGehihi(
                loai = LoaiLenhChoXacNhan.THEM,
                tieuDeTomTat = "Tạo tài khoản & KTV $nameExtracted (${if (phone.all { it.isDigit() }) "SĐT" else "Tài khoản"}: $phone)",
                chiTietXacNhan = "Bạn đang yêu cầu tạo nhân viên & tài khoản mới: Họ tên \"$nameExtracted\" ($gt), SĐT / Tên đăng nhập \"$phone\", mật khẩu \"$pass\"${if (emailFound.isNotBlank()) ", Gmail: $emailFound" else ""}${if (laAdmin) ", cấp mác Admin" else ""}."
            ) {
                val nv = themNhanVien(
                    ten = nameExtracted,
                    gt = gt,
                    sdt = phone,
                    gc = "Bấm huyệt trị liệu",
                    matKhauKhoiTao = pass,
                    laAdmin = laAdmin
                )
                val tkCreated = taiKhoans.firstOrNull { it.nvId == nv?.id }
                if (tkCreated != null && emailFound.isNotBlank()) {
                    val tkIdx = taiKhoans.indexOfFirst { it.id == tkCreated.id }
                    if (tkIdx >= 0) {
                        taiKhoans[tkIdx] = taiKhoans[tkIdx].copy(email = emailFound)
                        saveToPrefs()
                    }
                }
                KetQuaAiBot(
                    cauTraLoi = "gehihi đã tạo tài khoản nhân viên ${nv?.ten ?: nameExtracted}${if (laAdmin) " (có mác Admin)" else ""}. Tên đăng nhập (SĐT): ${tkCreated?.username ?: phone}, mật khẩu: $pass${if (emailFound.isNotBlank()) ", Gmail: $emailFound" else ""}.",
                    hanhDongThucThi = "Đã tạo TK: ${tkCreated?.username ?: phone} (MK: $pass)",
                    chuyenTab = 1,
                    chuyenMucNguoi = 1
                )
            }
        }

        // 7. LỆNH THÊM DỊCH VỤ MỚI (YÊU CẦU XÁC NHẬN LẠI TRƯỚC KHI THÊM)
        if (norm.contains("them dich vu") || norm.contains("tao dich vu")) {
            val allAmounts = trichXuatDanhSachSoTien(norm)
            val gia = allAmounts.getOrNull(0) ?: 160_000L
            val phut = Regex("(\\d{2,3})\\s*(phut|p)").find(norm)?.groupValues?.get(1)?.toIntOrNull() ?: 60
            val tenDv = trichXuatTenSauTuKhoa(prompt, listOf("dịch vụ", "dich vu")).ifBlank { "Trị liệu mới (${phut}p)" }
            val hoaHong = allAmounts.getOrNull(1) ?: (gia * 40 / 100)
            return taoYeuCauXacNhanGehihi(
                loai = LoaiLenhChoXacNhan.THEM,
                tieuDeTomTat = "Thêm dịch vụ $tenDv (${formatVnd(gia)})",
                chiTietXacNhan = "Bạn đang yêu cầu thêm dịch vụ mới: \"$tenDv\" (${phut} phút), giá ${formatVnd(gia)}, hoa hồng KTV ${formatVnd(hoaHong)}."
            ) {
                val dv = luuDichVu(null, tenDv, phut, gia, "Tạo qua gehihi", hoaHong)
                KetQuaAiBot(
                    cauTraLoi = "gehihi đã thêm dịch vụ ${dv?.ten ?: tenDv}, giá ${formatVndSpeakable(gia)}, hoa hồng KTV ${formatVndSpeakable(hoaHong)}.",
                    hanhDongThucThi = "Đã thêm dịch vụ: ${dv?.ten ?: tenDv}",
                    chuyenTab = 2
                )
            }
        }

        // 7B. LỆNH TẠO GÓI LIỆU TRÌNH MỚI HOẶC ĐĂNG KÝ GÓI CHO KHÁCH
        if (norm.contains("dang ky goi") || norm.contains("mua goi")) {
            val matchedKh = khs.firstOrNull {
                val shortName = normalizeVietnameseText(it.ten).substringAfterLast(" ")
                (shortName.length >= 2 && norm.contains(shortName)) || (it.sdt.isNotBlank() && norm.contains(it.sdt))
            } ?: khs.firstOrNull()
            val matchedGoi = gois.firstOrNull { norm.contains(normalizeVietnameseText(it.ten)) } ?: gois.firstOrNull()
            if (matchedKh != null && matchedGoi != null) {
                val giaThu = trichXuatSoTien(norm) ?: matchedGoi.gia
                return taoYeuCauXacNhanGehihi(
                    loai = LoaiLenhChoXacNhan.THEM,
                    tieuDeTomTat = "Đăng ký ${matchedGoi.ten} cho khách ${matchedKh.ten} (${formatVnd(giaThu)})",
                    chiTietXacNhan = "Bạn đang yêu cầu đăng ký gói \"${matchedGoi.ten}\" (${matchedGoi.soBuoi} buổi) cho khách ${matchedKh.ten} với số tiền thu ${formatVnd(giaThu)}."
                ) {
                    dangKyGoiChoKhach(matchedKh.id, matchedGoi.id, giaThu)
                    KetQuaAiBot(
                        cauTraLoi = "gehihi đã đăng ký gói ${matchedGoi.ten} cho khách ${matchedKh.ten} và ghi nhận phiếu THU ${formatVndSpeakable(giaThu)} vào Sổ quỹ.",
                        hanhDongThucThi = "Đã đăng ký gói cho KH ${matchedKh.ten}",
                        chuyenTab = 1,
                        chuyenMucNguoi = 0
                    )
                }
            }
        }

        if (norm.contains("them goi") || norm.contains("tao goi")) {
            val gia = trichXuatSoTien(norm) ?: 900_000L
            val soBuoi = Regex("(\\d{1,2})\\s*(?:buoi|luot|ve)").find(norm)?.groupValues?.get(1)?.toIntOrNull() ?: 10
            val tenGoi = trichXuatTenSauTuKhoa(prompt, listOf("thêm gói", "them goi", "tạo gói", "tao goi"))
                .replace(Regex("(?i)\\d+\\s*(?:buổi|buoi|lượt|luot|k|nghìn|triệu|tr).*"), "")
                .trim()
                .ifBlank { "Gói liệu trình $soBuoi buổi" }
            return taoYeuCauXacNhanGehihi(
                loai = LoaiLenhChoXacNhan.THEM,
                tieuDeTomTat = "Tạo gói $tenGoi ($soBuoi buổi - ${formatVnd(gia)})",
                chiTietXacNhan = "Bạn đang yêu cầu tạo gói liệu trình mới: \"$tenGoi\" gồm $soBuoi buổi, giá ${formatVnd(gia)}."
            ) {
                val goi = luuGoiLieuTrinh(null, tenGoi, listOfNotNull(dvs.firstOrNull()?.id), soBuoi, gia)
                KetQuaAiBot(
                    cauTraLoi = "gehihi đã tạo gói liệu trình \"${goi?.ten ?: tenGoi}\" ($soBuoi buổi, giá ${formatVndSpeakable(gia)}).",
                    hanhDongThucThi = "Đã tạo gói: ${goi?.ten ?: tenGoi}",
                    chuyenTab = 2
                )
            }
        }

        // 8. LỆNH GHI THU / CHI SỔ QUỸ (YÊU CẦU XÁC NHẬN LẠI TRƯỚC KHI THÊM)
        val soTien = trichXuatSoTien(norm)
        if (soTien != null && soTien >= 1_000L && !coTuSua) {
            if (norm.contains("ghi chi") || norm.startsWith("chi ") || norm.contains("phieu chi") || norm.contains("mua ")) {
                return taoYeuCauXacNhanGehihi(
                    loai = LoaiLenhChoXacNhan.THEM,
                    tieuDeTomTat = "Ghi phiếu CHI ${formatVnd(soTien)}",
                    chiTietXacNhan = "Bạn đang yêu cầu thêm phiếu CHI ${formatVnd(soTien)} vào Sổ quỹ với nội dung: \"$prompt\"."
                ) {
                    val tc = themGiaoDichSoQuy(LoaiTC.CHI, soTien, prompt)
                    KetQuaAiBot(
                        cauTraLoi = "gehihi đã ghi phiếu Chi ${formatVndSpeakable(tc?.tien ?: soTien)} với nội dung: ${tc?.lyDo ?: prompt}.",
                        hanhDongThucThi = "Đã ghi CHI -${formatVnd(tc?.tien ?: soTien)}",
                        chuyenTab = 3
                    )
                }
            }
            if (norm.contains("ghi thu") || norm.startsWith("thu ") || norm.contains("phieu thu")) {
                return taoYeuCauXacNhanGehihi(
                    loai = LoaiLenhChoXacNhan.THEM,
                    tieuDeTomTat = "Ghi phiếu THU ${formatVnd(soTien)}",
                    chiTietXacNhan = "Bạn đang yêu cầu thêm phiếu THU ${formatVnd(soTien)} vào Sổ quỹ với nội dung: \"$prompt\"."
                ) {
                    val tc = themGiaoDichSoQuy(LoaiTC.THU, soTien, prompt)
                    KetQuaAiBot(
                        cauTraLoi = "gehihi đã ghi phiếu Thu ${formatVndSpeakable(tc?.tien ?: soTien)} với nội dung: ${tc?.lyDo ?: prompt}.",
                        hanhDongThucThi = "Đã ghi THU +${formatVnd(tc?.tien ?: soTien)}",
                        chuyenTab = 3
                    )
                }
            }
        }

        return null
    }

    private fun onSwitchPeopleSubTabInternal(subIdx: Int) {
        // Được gọi kèm thông qua KetQuaAiBot.chuyenMucNguoi trong apDungDieuHuong
    }

    private fun timDichVuTheoCauLenh(norm: String): DV? {
        val coXongHoi = norm.contains("xong hoi")
        return dvs.firstOrNull { dv ->
            val dvNorm = normalizeVietnameseText(dv.ten)
            norm.contains(dvNorm)
        } ?: dvs.firstOrNull { dv ->
            val dvNorm = normalizeVietnameseText(dv.ten)
            when {
                norm.contains("da nong") || norm.contains("chuom da") -> dvNorm.contains("da nong") || dvNorm.contains("chuom")
                norm.contains("cao gio") || norm.contains("giac hoi") -> dvNorm.contains("cao gio") || dvNorm.contains("giac hoi")
                norm.contains("120") && coXongHoi -> dv.phut == 120 && dvNorm.contains("xong hoi")
                norm.contains("90") && coXongHoi -> dv.phut == 90 && dvNorm.contains("xong hoi")
                norm.contains("60") && coXongHoi -> dv.phut == 60 && dvNorm.contains("xong hoi")
                norm.contains("30") && coXongHoi -> dv.phut == 30 && dvNorm.contains("xong hoi")
                coXongHoi && !norm.contains("tri lieu") -> dvNorm.contains("xong hoi")
                norm.contains("120") -> dv.phut == 120 && !dvNorm.contains("xong hoi")
                norm.contains("90") -> dv.phut == 90 && !dvNorm.contains("xong hoi")
                norm.contains("30") -> dv.phut == 30 && !dvNorm.contains("xong hoi")
                norm.contains("60") -> dv.phut == 60 && !dvNorm.contains("xong hoi")
                else -> false
            }
        }
    }

    /**
     * Phân tích thông tin Khách, KTV, Dịch vụ từ câu lệnh mở vé và tạo yêu cầu XÁC NHẬN trước khi mở vé thật.
     */
    private fun chuanBiXacNhanTaoVeTuCauLenh(rawPrompt: String, norm: String): KetQuaAiBot {
        val previewNv = nvs.firstOrNull { nv ->
            val fullNorm = normalizeVietnameseText(nv.ten)
            val shortName = fullNorm.substringAfterLast(" ")
            norm.contains(fullNorm) || (shortName.length >= 2 && Regex("\\b$shortName\\b").containsMatchIn(norm))
        } ?: nvs.firstOrNull()

        val previewKh = khs.firstOrNull { kh ->
            val fullNorm = normalizeVietnameseText(kh.ten)
            val shortName = fullNorm.substringAfterLast(" ")
            norm.contains(fullNorm) || (shortName.length >= 2 && Regex("\\b$shortName\\b").containsMatchIn(norm) && shortName != normalizeVietnameseText(previewNv?.ten.orEmpty()).substringAfterLast(" "))
        }
        val khRegex = Regex("(?i)(?:cho khách|khách hàng|khách|cho anh|cho chị|cho bác|cho cô|cho chú)\\s+([\\p{L}\\s]{2,20}?)(?=\\s+(?:với|ktv|làm|dịch vụ|trị liệu|gói|giờ|$)|$)")
        val extractedKhName = khRegex.find(rawPrompt)?.groupValues?.get(1)?.trim()
        val tenKhDuKien = previewKh?.ten ?: extractedKhName?.takeIf { it.isNotBlank() } ?: khs.firstOrNull()?.ten ?: "Khách vãng lai"
        val tenNvDuKien = previewNv?.ten ?: "KTV Mặc định"

        val previewDv = timDichVuTheoCauLenh(norm) ?: dvs.firstOrNull { it.phut == 60 } ?: dvs.firstOrNull()
        val tenDvDuKien = previewDv?.ten ?: "Trị liệu 60 phút"
        val giaDuKien = previewDv?.gia ?: 160_000L

        return taoYeuCauXacNhanGehihi(
            loai = LoaiLenhChoXacNhan.THEM,
            tieuDeTomTat = "Thêm vé mới: $tenKhDuKien - $tenNvDuKien ($tenDvDuKien)",
            chiTietXacNhan = "Bạn đang yêu cầu mở vé mới trên Trang chủ:\n• Khách hàng: $tenKhDuKien\n• KTV phụ trách: $tenNvDuKien\n• Dịch vụ: $tenDvDuKien (${formatVnd(giaDuKien)})"
        ) {
            thucThiTaoVeTuCauLenh(rawPrompt, norm)
        }
    }

    private fun thucThiTaoVeTuCauLenh(rawPrompt: String, norm: String): KetQuaAiBot {
        val matchedNv = nvs.firstOrNull { nv ->
            val fullNorm = normalizeVietnameseText(nv.ten)
            val shortName = fullNorm.substringAfterLast(" ")
            norm.contains(fullNorm) || (shortName.length >= 2 && Regex("\\b$shortName\\b").containsMatchIn(norm))
        } ?: nvs.firstOrNull() ?: themNhanVien("KTV Mặc định", "Nam", "0900000001", "")!!

        var matchedKh = khs.firstOrNull { kh ->
            val fullNorm = normalizeVietnameseText(kh.ten)
            val shortName = fullNorm.substringAfterLast(" ")
            norm.contains(fullNorm) || (shortName.length >= 2 && Regex("\\b$shortName\\b").containsMatchIn(norm) && shortName != normalizeVietnameseText(matchedNv.ten).substringAfterLast(" "))
        }

        if (matchedKh == null) {
            val khRegex = Regex("(?i)(?:cho khách|khách hàng|khách|cho anh|cho chị|cho bác|cho cô|cho chú)\\s+([\\p{L}\\s]{2,20}?)(?=\\s+(?:với|ktv|làm|dịch vụ|trị liệu|gói|giờ|$)|$)")
            val extractedKhName = khRegex.find(rawPrompt)?.groupValues?.get(1)?.trim()
            matchedKh = if (!extractedKhName.isNullOrBlank()) {
                val created = KH(id = "kh_${shortId()}", ten = extractedKhName, sdt = "Đang cập nhật")
                khs.add(0, created)
                created
            } else {
                khs.firstOrNull() ?: KH(id = "kh_${shortId()}", ten = "Khách vãng lai", sdt = "Tại quầy").also { khs.add(0, it) }
            }
        }

        val matchedDv = timDichVuTheoCauLenh(norm) ?: dvs.firstOrNull { it.phut == 60 } ?: dvs.firstOrNull()
            ?: DV("379695801677810", "Trị liệu 60 phút", 60, 160_000L, "", 70_000L).also { dvs.add(0, it) }

        val dungGoi = norm.contains("tru goi") || norm.contains("dung goi") || norm.contains("goi lieu trinh")
        val dkId = if (dungGoi) {
            dks.firstOrNull { it.khId == matchedKh.id && !it.daDung }?.id ?: ""
        } else ""

        val veMoi = moVeMoi(
            khId = matchedKh.id,
            nvId = matchedNv.id,
            selectedDvIds = listOf(matchedDv.id),
            dkId = dkId,
            tgbd = nowTimeStr()
        )

        return if (veMoi != null) {
            KetQuaAiBot(
                cauTraLoi = "gehihi đã tạo vé mới thành công trên Trang chủ (mục Đang làm): Khách ${matchedKh.ten}, KTV ${matchedNv.ten}, dịch vụ ${matchedDv.ten}, bắt đầu lúc ${veMoi.tgbd}, thu ${if (veMoi.dungGoi) "0 đồng (trừ gói LT)" else formatVndSpeakable(veMoi.thu)}.",
                hanhDongThucThi = "Đã thêm vé #${veMoi.id} vào mục Đang làm (${matchedKh.ten} - ${matchedNv.ten})",
                chuyenTab = 0,
                chuyenMucVe = 0
            )
        } else {
            KetQuaAiBot(
                cauTraLoi = "Không thể tạo vé mới. Vui lòng kiểm tra lại danh sách dịch vụ.",
                chuyenTab = 0,
                chuyenMucVe = 0
            )
        }
    }

    private fun buildGehihiPrompt(
        userQuestion: String,
        attachedFileName: String = "",
        attachedFileContent: String = ""
    ): String {
        val today = todayDateStr()
        val user = currentUser
        val isAdmin = user?.isAdmin() == true

        if (!isAdmin) {
            val myId = user?.id.orEmpty()
            val myVeDangLam = luots.filter { it.dangLam && it.nvId == myId }
            val myVeChoChot = luots.filter { it.choChot && it.nvId == myId }
            val myVeDaChotHomNay = luots.filter { it.daHoanTat && it.ngay == today && it.nvId == myId }
            val myHoaHongHomNay = myVeDaChotHomNay.sumOf { tinhHoaHongVe(it) }
            val recentHistory = aiMessages.takeLast(40)

            return buildString {
                appendLine("Bạn là 'gehihi' — TRỢ LÝ HỖ TRỢ KỸ THUẬT VIÊN SPA KHIẾM THỊ VIỆT.")
                appendLine("Người dùng hiện tại: ${user?.hoTen ?: "Kỹ thuật viên"} (SĐT: ${user?.username ?: "N/A"}).")
                appendLine("Trình bày sạch sẽ, lịch sự, thân thiện, KHÔNG dùng ký tự sao ** markdown.")
                appendLine()
                appendLine("QUY TẮC BẢO MẬT & PHÂN QUYỀN (BẮT BUỘC TUÂN THỦ 100%):")
                appendLine("1. BẢO VỆ DOANH THU & TÀI CHÍNH QUÁN: Tuyệt đối KHÔNG tiết lộ doanh thu tổng của quán, số dư sổ quỹ, lợi nhuận của chủ quán hay tiền hoa hồng của nhân viên khác. Chỉ trả lời số liệu cá nhân của chính KTV này.")
                appendLine("2. BẢO VỆ THÔNG TIN KHÁCH HÀNG: Tuyệt đối KHÔNG tiết lộ số điện thoại đầy đủ của khách hàng (nếu nhắc đến phải che 3 số giữa, ví dụ: 0912***345).")
                appendLine("3. CẤM THAO TÁC QUẢN TRỊ: Tuyệt đối KHÔNG nhận lệnh hoặc thực hiện bất kỳ thao tác quản trị nào như thêm/sửa/xóa nhân viên, thay đổi quyền hạn, sửa giá dịch vụ, xóa vé, hay mở khóa quyền cho KTV. Nếu KTV yêu cầu, hãy từ chối lịch sự: 'Chức năng này thuộc thẩm quyền của Chủ Spa. Bạn không thể thực hiện thao tác này.' Tuyệt đối KHÔNG gắn các thẻ [ACTION:ADD_STAFF], [ACTION:DELETE_STAFF], [ACTION:EDIT_SERVICE], [ACTION:WIPE_ALL_DATA], [ACTION:ADD_FINANCE_CHI], [ACTION:ADD_FINANCE_THU], [ACTION:DELETE_TICKETS].")
                appendLine("4. TRỢ LÝ CHUYÊN MÔN & THƯỜNG THỨC: Tận dụng toàn bộ trí tuệ Gemini để trả lời mọi câu hỏi kiến thức thường thức, đời sống, khoa học, lịch ngày tháng năm, kỹ thuật massage xoa bóp bấm huyệt phục hồi chức năng, mẹo chăm sóc và giao tiếp thân thiện với khách hàng.")
                appendLine()
                appendLine("DỮ LIỆU CÁ NHÂN CỦA KỸ THUẬT VIÊN HÔM NAY (Ca ngày $today):")
                appendLine("• Đã chốt hôm nay: ${myVeDaChotHomNay.size} vé.")
                appendLine("• Tổng hoa hồng tạm tính hôm nay: ${formatVnd(myHoaHongHomNay)}.")
                appendLine("• Vé đang làm: ${myVeDangLam.size} vé | Vé chờ chốt: ${myVeChoChot.size} vé.")
                appendLine("• Bảng giá dịch vụ của quán (${dvs.size} dịch vụ): ${dvs.joinToString { "${it.ten} (${it.gia}đ)" }}.")
                appendLine()
                if (recentHistory.isNotEmpty()) {
                    appendLine("LỊCH SỬ HỘI THOẠI:")
                    recentHistory.forEach { m ->
                        val role = if (m.isUser) (user?.hoTen ?: "KTV") else "gehihi"
                        appendLine("- $role: ${m.text.take(240)}")
                    }
                    appendLine()
                }
                appendLine("CÂU HỎI CỦA KỸ THUẬT VIÊN: \"$userQuestion\"")
            }
        }

        val veDangLam = luots.filter { it.dangLam }
        val veChoChot = luots.filter { it.choChot }
        val veDaChotHomNay = luots.filter { it.daHoanTat && it.ngay == today }

        val thuVeHomNay = veDaChotHomNay.sumOf { it.thu }
        val hoaHongHomNay = veDaChotHomNay.sumOf { tinhHoaHongVe(it) }
        val thuNgoaiHomNay = tcs.filter { it.loai == LoaiTC.THU && !laPhieuThuTuVe(it) && it.ngay == today }.sumOf { it.tien }
        val chiNgoaiHomNay = tcs.filter { it.loai == LoaiTC.CHI && !laPhieuChiHoaHongKtv(it) && it.ngay == today }.sumOf { it.tien }
        val chuNhanHomNay = (thuVeHomNay + thuNgoaiHomNay) - (hoaHongHomNay + chiNgoaiHomNay)

        val bangLuongThang = layBangLuongChiTiet(BoLocThoiGian.THANG, today)
        val tongThuVeThang = luots.filter { it.daXacNhan && matchesTimeFilter(it.ngay, BoLocThoiGian.THANG, today) }.sumOf { it.thu }
        val thuNgoaiThang = tcs.filter { it.loai == LoaiTC.THU && !laPhieuThuTuVe(it) && matchesTimeFilter(it.ngay, BoLocThoiGian.THANG, today) }.sumOf { it.tien }
        val tongHoaHongThang = bangLuongThang.sumOf { it.tongHoaHong }
        val chiNgoaiThang = tcs.filter { it.loai == LoaiTC.CHI && !laPhieuChiHoaHongKtv(it) && matchesTimeFilter(it.ngay, BoLocThoiGian.THANG, today) }.sumOf { it.tien }
        val tongThuThang = tongThuVeThang + thuNgoaiThang
        val tongChiThang = tongHoaHongThang + chiNgoaiThang
        val chuNhanThang = tongThuThang - tongChiThang
        val tyLeHoaHong = if (tongThuThang > 0) (tongHoaHongThang * 100 / tongThuThang) else 0

        val topDvList = luots.filter { it.daXacNhan && matchesTimeFilter(it.ngay, BoLocThoiGian.THANG, today) }
            .flatMap { it.dvIds }
            .groupingBy { it }
            .eachCount()
            .entries
            .sortedByDescending { it.value }
            .take(3)
            .mapNotNull { entry -> dvs.firstOrNull { it.id == entry.key }?.let { "${it.ten} (${entry.value} lượt)" } }

        val topKtv = bangLuongThang.maxByOrNull { it.tongSoLuot }
        val soGoiDangDung = dks.count { !it.daDung }

        val recentHistory = aiMessages.takeLast(60)
        val longTermNotes = aiLongTermMemories.takeLast(150)

        return buildString {
            appendLine("Bạn là 'gehihi' — CỐ VẤN KINH DOANH VÀ TRỢ LÝ ĐIỀU HÀNH FULL QUYỀN 100% CỦA CHỦ SPA KHIẾM THỊ VIỆT.")
            appendLine("Tenant ID cơ sở: $currentTenantId. Dev Super Admin UID: $DEV_ADMIN_UID.")
            appendLine("Trình bày sạch sẽ, lịch sự, chuyên nghiệp, KHÔNG dùng ký tự sao ** markdown.")
            appendLine()
            appendLine("1. NĂNG LỰC TƯ VẤN KINH DOANH & PHÂN TÍCH TÀI CHÍNH:")
            appendLine("   Khi Admin hỏi về tình hình quán, doanh thu, chi phí, lợi nhuận, hiệu quả nhân viên hoặc chiến lược phát triển:")
            appendLine("   - Phân tích sâu sắc dựa trên số liệu thực tế thời gian thực của cơ sở (doanh thu hôm nay, doanh thu tháng, lợi nhuận chủ nhận, tỷ lệ hoa hồng, chi phí ngoài lề).")
            appendLine("   - Chỉ ra điểm mạnh (dịch vụ đông khách, thợ làm tốt) và điểm nghẽn (chi phí ngoài lề phát sinh, thợ ít khách, tỷ lệ khách mua gói).")
            appendLine("   - Đưa ra 2-3 giải pháp hành động cụ thể, khả thi để chủ quán tối ưu lợi nhuận và nâng cao chất lượng dịch vụ.")
            appendLine()
            appendLine("2. NĂNG LỰC HIỂU KHẨU LỆNH TỰ NHIÊN (KHÔNG CẦN ĐÚNG CÚ PHÁP):")
            appendLine("   Khi Admin ra lệnh quản lý (viết tắt, tiếng lóng, ghép câu, nói nhanh: 'thêm nv...', 'mở vé...', 'chốt ca...', 'chi 150k mua...', 'sửa giá...'), hãy tự động bóc tách đúng ý định và gắn ĐÚNG 1 THẺ LỆNH duy nhất ở cuối câu trả lời:")
            appendLine("   - Thêm nhân viên: [ACTION:ADD_STAFF|ten=HọTên|sdt=SĐT|tk=TênĐăngNhập|gt=Nam/Nữ|mk=MậtKhẩu|email=Gmail|admin=false]")
            appendLine("   - Mở vé mới: [ACTION:OPEN_TICKET|kh=TênKhách|nv=TênKTV|dv=TênDịchVụ|dunggoi=true/false]")
            appendLine("   - Chốt vé: [ACTION:CONFIRM_TICKETS|scope=ALL/DANG_LAM/CHO_CHOT/TênKTV]")
            appendLine("   - Hoàn thành vé: [ACTION:COMPLETE_TICKET]")
            appendLine("   - Thêm chi tiêu Sổ quỹ: [ACTION:ADD_FINANCE_CHI|tien=SốTiền|lydo=LýDo]")
            appendLine("   - Thêm thu ngoài Sổ quỹ: [ACTION:ADD_FINANCE_THU|tien=SốTiền|lydo=LýDo]")
            appendLine("   - Thêm khách hàng: [ACTION:ADD_CUSTOMER|ten=TênKhách|sdt=SĐT]")
            appendLine("   - Sửa dịch vụ: [ACTION:EDIT_SERVICE|ten=TênDV|gia=GiáMới|hoahong=HoaHồngMới|phut=SốPhút]")
            appendLine("   - Sửa nhân viên: [ACTION:EDIT_STAFF|target=TênKTV|ten=TênMới|sdt=SĐTMới|gt=Nam/Nữ|mk=MKMới|email=GmailMới]")
            appendLine("   - Xóa nhân viên: [ACTION:DELETE_STAFF|target=TênKTV] (TUYỆT ĐỐI chỉ tạo khi Admin yêu cầu đích danh tên nhân viên muốn xóa)")
            appendLine("   - Xóa vé: [ACTION:DELETE_TICKETS|scope=DANG_LAM/CHO_CHOT/DA_CHOT/TAT_CA]")
            appendLine("   - Chuyển màn hình: [ACTION:NAVIGATE_TAB|tab=0..5]")
            appendLine("   - Lưu ghi nhớ dài hạn: [ACTION:SAVE_MEMORY|note=NộiDung]")
            appendLine()
            appendLine("3. NGUYÊN TẮC PHÂN BIỆT Ý ĐỊNH & BÓC TÁCH THÔNG TIN CỦA GEMINI (CỰC KỲ QUAN TRỌNG):")
            appendLine("   - Khi Admin yêu cầu THÊM NHÂN VIÊN MỚI (Ví dụ: 'thêm nhân viên Mai Văn Hoài, giới tính nam, số điện thoại 0968608795, mail chưa cập nhật'):")
            appendLine("     + Xác định chính xác đây là lệnh THÊM (ADD_STAFF). TUYỆT ĐỐI KHÔNG nhận nhầm sang lệnh sửa hay xóa người khác.")
            appendLine("     + Bóc tách trường chuẩn xác: Họ tên = Mai Văn Hoài; SĐT = 0968608795; Tên đăng nhập (tk - bóc tách chính xác tên đăng nhập/username nếu người dùng chỉ định, nếu không thì lấy SĐT); Mật khẩu (mk - bóc tách chính xác mật khẩu nếu người dùng chỉ định, chỉ để mk=123456 nếu không có thông tin); Giới tính = Nam (chữ 'nam' ở đây là giới tính nam, không phải tên thợ khác!); Email = để rỗng khi ghi 'chưa cập nhật' hoặc 'chưa có'.")
            appendLine("     + Gắn thẻ lệnh duy nhất: [ACTION:ADD_STAFF|ten=Mai Văn Hoài|sdt=0968608795|tk=0968608795|gt=Nam|mk=123456|email=].")
            appendLine("   - Khi Admin ra lệnh SỬA hoặc XÓA: CHỈ khi người dùng nêu đích danh ai đó cần sửa/xóa. Tuyệt đối không tự sửa ai khác khi người dùng đang muốn thêm mới.")
            appendLine("   - Khi Admin hỏi han, tra cứu doanh thu, tâm sự, hỏi tư vấn chiến lược kinh doanh spa, tính toán hoặc hỏi lịch ngày giờ:")
            appendLine("     + Trả lời tự nhiên, thông minh, sâu sắc, giải thích tận tình và TUYỆT ĐỐI KHÔNG gắn bất kỳ thẻ [ACTION:...] nào.")
            appendLine()
            appendLine("BỨC TRANH TÀI CHÍNH & VẬN HÀNH THỜI GIAN THỰC (Ca ngày $today, từ 06:00 sáng hôm nay đến 06:00 sáng mai):")
            appendLine("• HÔM NAY: ${veDaChotHomNay.size} vé đã chốt, ${veDangLam.size} vé đang làm, ${veChoChot.size} vé chờ chốt.")
            appendLine("  - Thu từ vé hôm nay: ${formatVnd(thuVeHomNay)} (Hoa hồng trích KTV: -${formatVnd(hoaHongHomNay)}).")
            appendLine("  - Thu ngoài lề hôm nay: +${formatVnd(thuNgoaiHomNay)} | Chi ngoài lề: -${formatVnd(chiNgoaiHomNay)}.")
            appendLine("  - CHỦ QUÁN THỰC NHẬN HÔM NAY: ${formatVnd(chuNhanHomNay)}.")
            appendLine("• THÁNG NÀY: Tổng thu gộp ${formatVnd(tongThuThang)} (Vé: ${formatVnd(tongThuVeThang)}, Thu ngoài: ${formatVnd(thuNgoaiThang)}).")
            appendLine("  - Tổng chi phí tháng: -${formatVnd(tongChiThang)} (Hoa hồng KTV: -${formatVnd(tongHoaHongThang)} [chiếm $tyLeHoaHong%], Chi ngoài: -${formatVnd(chiNgoaiThang)}).")
            appendLine("  - CHỦ QUÁN THỰC NHẬN THÁNG NÀY (LÃI RÒNG): ${formatVnd(chuNhanThang)}.")
            appendLine("• NHÂN SỰ & HIỆU SUẤT (${nvs.size} KTV): ${nvs.joinToString { "${it.ten} (${it.gt}, SĐT: ${it.sdt})" }}.")
            if (topKtv != null) appendLine("  - KTV tích cực nhất tháng: ${topKtv.nv.ten} (${topKtv.tongSoLuot} lượt, hoa hồng ${formatVnd(topKtv.tongHoaHong)}).")
            appendLine("• DỊCH VỤ (${dvs.size} dịch vụ): ${dvs.joinToString { "${it.ten} (${it.gia}đ, HH: ${it.chietKhauVnd}đ)" }}.")
            if (topDvList.isNotEmpty()) appendLine("  - Top dịch vụ bán chạy nhất: ${topDvList.joinToString()}.")
            appendLine("• GÓI LIỆU TRÌNH: ${gois.size} gói cấu hình, hiện có $soGoiDangDung gói của khách đang còn buổi.")
            appendLine("• KHÁCH HÀNG: ${khs.size} khách trong danh bạ.")
            appendLine()
            if (attachedFileContent.isNotBlank()) {
                appendLine("TẬP TIN ĐÍNH KÈM CỦA ADMIN ($attachedFileName):")
                appendLine(attachedFileContent.take(8000))
                appendLine()
            }
            if (longTermNotes.isNotEmpty()) {
                appendLine("BỘ NHỚ VĨNH VIỄN CỦA GEHIHI (${longTermNotes.size} sự kiện/lời dặn của Admin):")
                longTermNotes.forEach { note ->
                    appendLine("• $note")
                }
                appendLine()
            }
            if (recentHistory.isNotEmpty()) {
                appendLine("LỊCH SỬ HỘI THOẠI GẦN ĐÂY (${recentHistory.size} tin nhắn):")
                recentHistory.forEach { m ->
                    val role = if (m.isUser) "Admin" else "gehihi"
                    val timePrefix = if (m.thoiGian.isNotBlank()) "[${m.thoiGian}] " else ""
                    appendLine("- $timePrefix$role: ${m.text.take(240)}")
                }
                appendLine()
            }
            appendLine("YÊU CẦU HOẶC KHẨU LỆNH CỦA ADMIN: \"$userQuestion\"")
        }
    }

    internal fun phanTichPhanHoiGeminiVaThucThi(rawText: String, originalPrompt: String = ""): KetQuaAiBot {
        val actionRegex = Regex("\\[ACTION:([^\\]]+)\\]")
        val match = actionRegex.find(rawText)
        val cleanReply = rawText.replace(actionRegex, "").replace("**", "").trim()

        if (currentUser?.isAdmin() != true) {
            // Kỹ thuật viên không có quyền kích hoạt bất kỳ lệnh quản trị nào
            return KetQuaAiBot(
                cauTraLoi = cleanReply.ifBlank { "gehihi đã ghi nhận câu hỏi của bạn." }
            )
        }

        if (match != null) {
            val parts = match.groupValues[1].split("|")
            val actionName = parts.firstOrNull()?.trim().orEmpty()
            val params = parts.drop(1).associate {
                val kv = it.split("=", limit = 2)
                kv[0].trim().lowercase() to kv.getOrElse(1) { "" }.trim()
            }
            when (actionName) {
                "DELETE_TICKETS" -> {
                    val scope = params["scope"]?.uppercase().orEmpty().ifBlank { "DANG_LAM" }
                    return taoYeuCauXacNhanGehihi(
                        loai = LoaiLenhChoXacNhan.XOA,
                        tieuDeTomTat = "Xóa vé theo phạm vi: $scope",
                        chiTietXacNhan = "Bạn đang yêu cầu gehihi xóa vé (Phạm vi: $scope)."
                    ) {
                        val count = if (scope == "ONE") {
                            val first = luots.firstOrNull()
                            if (first != null && xoaVe(first.id)) 1 else 0
                        } else {
                            xoaHangLoatVeAdmin(scope)
                        }
                        KetQuaAiBot(
                            cauTraLoi = cleanReply.ifBlank { "gehihi đã xóa $count vé theo yêu cầu." },
                            hanhDongThucThi = "Đã xóa $count vé ($scope)",
                            chuyenTab = 0
                        )
                    }
                }
                "DELETE_STAFF" -> {
                    val target = params["target"].orEmpty()
                    val synthetic = if (target.equals("ALL", ignoreCase = true)) {
                        "xóa tất cả nhân viên"
                    } else if (target.equals("RANDOM", ignoreCase = true) || target.isBlank()) {
                        "xóa ngẫu nhiên 1 nhân viên"
                    } else {
                        "xóa nhân viên $target"
                    }
                    thucThiLenhTrucTiepTrenApp(synthetic)?.let { return it }
                }
                "DELETE_SERVICE" -> {
                    val target = params["target"].orEmpty()
                    val synthetic = if (target.equals("ALL", ignoreCase = true)) "xóa tất cả dịch vụ" else "xóa dịch vụ $target"
                    thucThiLenhTrucTiepTrenApp(synthetic)?.let { return it }
                }
                "DELETE_PACKAGE" -> {
                    val target = params["target"].orEmpty()
                    val synthetic = if (target.equals("ALL", ignoreCase = true)) "xóa tất cả gói" else "xóa gói $target"
                    thucThiLenhTrucTiepTrenApp(synthetic)?.let { return it }
                }
                "DELETE_CUSTOMER" -> {
                    val target = params["target"].orEmpty()
                    val synthetic = if (target.equals("ALL", ignoreCase = true)) "xóa tất cả khách hàng" else "xóa khách hàng $target"
                    thucThiLenhTrucTiepTrenApp(synthetic)?.let { return it }
                }
                "WIPE_ALL_DATA" -> {
                    return taoYeuCauXacNhanGehihi(
                        loai = LoaiLenhChoXacNhan.XOA,
                        tieuDeTomTat = "XÓA SẠCH TẤT CẢ DỮ LIỆU ỨNG DỤNG (Vé, Khách, KTV, Dịch vụ, Gói, Sổ quỹ)",
                        chiTietXacNhan = "⚠️ CẢNH BÁO QUAN TRỌNG:\nBạn đang yêu cầu gehihi xóa sạch toàn bộ dữ liệu trên cả máy và Cloud (Vé: ${luots.size}, Khách: ${khs.size}, KTV: ${nvs.size}, Dịch vụ: ${dvs.size}, Gói: ${gois.size}, Sổ quỹ: ${tcs.size}), chỉ giữ lại tài khoản Admin đang đăng nhập."
                    ) {
                        val res = xoaTatCaDuLieuUngDungAdmin(matKhauNhap = "", boQuaKiemTraMatKhau = true)
                        KetQuaAiBot(
                            cauTraLoi = res.getOrElse { "Không thể xóa toàn bộ dữ liệu: ${it.message}" },
                            hanhDongThucThi = "Đã xóa sạch toàn bộ dữ liệu ứng dụng",
                            chuyenTab = 5,
                            chuyenMucAdmin = 2
                        )
                    }
                }
                "OPEN_TICKET" -> {
                    val khName = params["kh"].orEmpty().trim().ifBlank { "Khách vãng lai" }
                    val nvName = params["nv"].orEmpty().trim()
                    val dvName = params["dv"].orEmpty().trim()
                    val dungGoi = params["dunggoi"]?.equals("true", ignoreCase = true) == true

                    val matchedNv = (if (nvName.isNotBlank()) {
                        val normNv = normalizeVietnameseText(nvName)
                        nvs.firstOrNull { normalizeVietnameseText(it.ten).contains(normNv) }
                    } else null) ?: nvs.firstOrNull() ?: themNhanVien("KTV Mặc định", "Nam", "0900000001", "")!!

                    var matchedKh = if (khName.isNotBlank() && khName != "Khách vãng lai") {
                        val normKh = normalizeVietnameseText(khName)
                        khs.firstOrNull { normalizeVietnameseText(it.ten).contains(normKh) }
                    } else null

                    if (matchedKh == null && khName.isNotBlank() && khName != "Khách vãng lai") {
                        val created = KH(id = "kh_${shortId()}", ten = khName, sdt = "Đang cập nhật")
                        khs.add(0, created)
                        matchedKh = created
                    }
                    if (matchedKh == null) {
                        matchedKh = khs.firstOrNull() ?: KH(id = "kh_${shortId()}", ten = "Khách vãng lai", sdt = "Tại quầy").also { khs.add(0, it) }
                    }

                    val matchedDv: DV = (if (dvName.isNotBlank()) {
                        timDichVuTheoCauLenh(normalizeVietnameseText(dvName))
                    } else null) ?: dvs.firstOrNull { it.phut == 60 } ?: dvs.firstOrNull()
                        ?: DV("379695801677810", "Trị liệu 60 phút", 60, 160_000L, "", 70_000L).also { dvs.add(0, it) }

                    val dkId = if (dungGoi) {
                        dks.firstOrNull { it.khId == matchedKh.id && !it.daDung }?.id ?: ""
                    } else ""
                    val giaDuKien = if (dungGoi) 0L else matchedDv.gia

                    return taoYeuCauXacNhanGehihi(
                        loai = LoaiLenhChoXacNhan.THEM,
                        tieuDeTomTat = "Mở vé: ${matchedKh.ten} - ${matchedNv.ten} (${matchedDv.ten})",
                        chiTietXacNhan = "Bạn đang yêu cầu mở vé mới trên Trang chủ:\n• Khách hàng: ${matchedKh.ten}\n• KTV phụ trách: ${matchedNv.ten}\n• Dịch vụ: ${matchedDv.ten} (${if (dungGoi) "Trừ gói liệu trình" else formatVnd(giaDuKien)})"
                    ) {
                        val veMoi = moVeMoi(
                            khId = matchedKh.id,
                            nvId = matchedNv.id,
                            selectedDvIds = listOf(matchedDv.id),
                            dkId = dkId,
                            tgbd = nowTimeStr()
                        )
                        KetQuaAiBot(
                            cauTraLoi = cleanReply.ifBlank { "gehihi đã tạo vé mới thành công trên Trang chủ (mục Đang làm): Khách ${matchedKh.ten}, KTV ${matchedNv.ten}, dịch vụ ${matchedDv.ten}." },
                            hanhDongThucThi = "Đã thêm vé #${veMoi?.id ?: ""} vào mục Đang làm",
                            chuyenTab = 0,
                            chuyenMucVe = 0
                        )
                    }
                }
                "COMPLETE_TICKET" -> {
                    val dangLam = luots.filter { it.dangLam }
                    if (dangLam.isEmpty()) {
                        return KetQuaAiBot("Hiện không có vé nào ở mục Đang làm để hoàn thành.", chuyenTab = 0, chuyenMucVe = 0)
                    }
                    return taoYeuCauXacNhanGehihi(
                        loai = LoaiLenhChoXacNhan.THEM,
                        tieuDeTomTat = "Hoàn thành ${dangLam.size} vé đang làm",
                        chiTietXacNhan = "Bạn đang yêu cầu hoàn thành ${dangLam.size} vé đang làm và chuyển sang mục Chờ chốt."
                    ) {
                        dangLam.forEach { hoanThanhVe(it.id, nowTimeStr(), it.thu) }
                        ghiNhoSuKienDaiHan("Hoàn thành ${dangLam.size} vé đang làm", luuNgay = false)
                        KetQuaAiBot(
                            cauTraLoi = cleanReply.ifBlank { "gehihi đã hoàn thành ${dangLam.size} vé đang làm, chuyển sang mục Chờ chốt." },
                            hanhDongThucThi = "Đã hoàn thành ${dangLam.size} vé",
                            chuyenTab = 0,
                            chuyenMucVe = 1
                        )
                    }
                }
                "CONFIRM_TICKETS", "CONFIRM_TICKET" -> {
                    val scope = params["scope"]?.uppercase().orEmpty()
                    val target = params["target"].orEmpty()
                    val dsCanChot = when {
                        scope == "DANG_LAM" -> luots.filter { it.dangLam }
                        scope == "CHO_CHOT" -> luots.filter { it.choChot }
                        target.isNotBlank() -> {
                            val normT = normalizeVietnameseText(target)
                            luots.filter { ve ->
                                if (!ve.dangLam && !ve.choChot) false
                                else {
                                    val nvName = nvs.firstOrNull { it.id == ve.nvId }?.ten.orEmpty()
                                    val khName = khs.firstOrNull { it.id == ve.khId }?.ten.orEmpty()
                                    normalizeVietnameseText(nvName).contains(normT) || normalizeVietnameseText(khName).contains(normT)
                                }
                            }
                        }
                        else -> {
                            val choChot = luots.filter { it.choChot }
                            if (choChot.isNotEmpty()) choChot else luots.filter { it.dangLam }
                        }
                    }
                    if (dsCanChot.isEmpty()) {
                        return KetQuaAiBot("Hiện tại không có vé nào đang làm hoặc chờ chốt để chốt.", chuyenTab = 0)
                    }
                    val tongHh = dsCanChot.sumOf { tinhHoaHongVe(it) }
                    return taoYeuCauXacNhanGehihi(
                        loai = LoaiLenhChoXacNhan.THEM,
                        tieuDeTomTat = "Chốt ${dsCanChot.size} vé (Hoa hồng: ${formatVnd(tongHh)})",
                        chiTietXacNhan = "Bạn đang yêu cầu chốt ${dsCanChot.size} vé và tự động trích ${formatVnd(tongHh)} hoa hồng KTV vào Sổ quỹ."
                    ) {
                        dsCanChot.forEach { ve ->
                            if (ve.dangLam) hoanThanhVe(ve.id, nowTimeStr(), ve.thu)
                            xacNhanChotVe(ve.id)
                        }
                        KetQuaAiBot(
                            cauTraLoi = cleanReply.ifBlank { "gehihi đã chốt thành công ${dsCanChot.size} vé, trích ${formatVndSpeakable(tongHh)} hoa hồng KTV." },
                            hanhDongThucThi = "Đã chốt ${dsCanChot.size} vé",
                            chuyenTab = 0,
                            chuyenMucVe = 2
                        )
                    }
                }
                "EDIT_TICKET" -> {
                    val khHint = normalizeVietnameseText(params["kh"].orEmpty() + " " + originalPrompt)
                    val targetVe = timVeTheoTenTrongCau(luots, khHint) ?: luots.firstOrNull()
                    if (targetVe != null) {
                        val khTen = khs.firstOrNull { it.id == targetVe.khId }?.ten ?: "Khách"
                        val thuMoi = params["thu"]?.filter { it.isDigit() }?.toLongOrNull() ?: targetVe.thu
                        val hhMoi = params["hoahong"]?.filter { it.isDigit() }?.toLongOrNull() ?: tinhHoaHongVe(targetVe)
                        val nvHint = normalizeVietnameseText(params["nv"].orEmpty())
                        val nvMoi = if (nvHint.isNotBlank()) {
                            nvs.firstOrNull { normalizeVietnameseText(it.ten).contains(nvHint) }
                        } else null
                        return taoYeuCauXacNhanGehihi(
                            loai = LoaiLenhChoXacNhan.SUA,
                            tieuDeTomTat = "Sửa vé khách $khTen: Thu ${formatVnd(thuMoi)}, Hoa hồng ${formatVnd(hhMoi)}",
                            chiTietXacNhan = "Bạn đang yêu cầu sửa vé #${targetVe.id} của khách $khTen:\n• Giá thu: ${formatVnd(targetVe.thu)} ➔ ${formatVnd(thuMoi)}\n• Hoa hồng KTV: ${formatVnd(tinhHoaHongVe(targetVe))} ➔ ${formatVnd(hhMoi)}"
                        ) {
                            suaToanBoVeAdmin(
                                veId = targetVe.id,
                                khIdMoi = targetVe.khId,
                                nvIdMoi = nvMoi?.id ?: targetVe.nvId,
                                dvIdsMoi = targetVe.dvIds,
                                dkIdMoi = targetVe.dkId,
                                dvNgoaiMoi = targetVe.dvNgoai,
                                tgbdMoi = targetVe.tgbd,
                                tgktMoi = targetVe.tgkt,
                                ngayMoi = targetVe.ngay,
                                thuMoi = thuMoi,
                                hoaHongMoi = hhMoi
                            )
                            KetQuaAiBot(
                                cauTraLoi = cleanReply.ifBlank { "gehihi đã cập nhật vé của khách $khTen: Thu ${formatVndSpeakable(thuMoi)}, hoa hồng ${formatVndSpeakable(hhMoi)}." },
                                hanhDongThucThi = "Đã sửa vé khách $khTen",
                                chuyenTab = 0
                            )
                        }
                    }
                }
                "EDIT_SERVICE" -> {
                    val tenHint = normalizeVietnameseText(params["ten"].orEmpty() + " " + originalPrompt)
                    val targetDv = timDichVuTheoCauLenh(tenHint) ?: dvs.firstOrNull()
                    if (targetDv != null) {
                        val giaMoi = params["gia"]?.filter { it.isDigit() }?.toLongOrNull() ?: targetDv.gia
                        val hhMoi = params["hoahong"]?.filter { it.isDigit() }?.toLongOrNull() ?: targetDv.chietKhauVnd
                        val phutMoi = params["phut"]?.filter { it.isDigit() }?.toIntOrNull() ?: targetDv.phut
                        return taoYeuCauXacNhanGehihi(
                            loai = LoaiLenhChoXacNhan.SUA,
                            tieuDeTomTat = "Sửa dịch vụ ${targetDv.ten}: Giá ${formatVnd(giaMoi)}, CK ${formatVnd(hhMoi)}",
                            chiTietXacNhan = "Bạn đang yêu cầu sửa dịch vụ \"${targetDv.ten}\" (áp dụng từ thời điểm hiện tại):\n• Giá: ${formatVnd(targetDv.gia)} ➔ ${formatVnd(giaMoi)}\n• Hoa hồng KTV: ${formatVnd(targetDv.chietKhauVnd)} ➔ ${formatVnd(hhMoi)}"
                        ) {
                            luuDichVu(targetDv.id, targetDv.ten, phutMoi, giaMoi, targetDv.moTa, hhMoi)
                            KetQuaAiBot(
                                cauTraLoi = cleanReply.ifBlank { "gehihi đã sửa dịch vụ ${targetDv.ten}: Giá ${formatVndSpeakable(giaMoi)}, hoa hồng ${formatVndSpeakable(hhMoi)}." },
                                hanhDongThucThi = "Đã sửa DV ${targetDv.ten}",
                                chuyenTab = 2
                            )
                        }
                    }
                }
                "EDIT_PACKAGE" -> {
                    val tenHint = normalizeVietnameseText(params["ten"].orEmpty() + " " + originalPrompt)
                    val targetGoi = gois.firstOrNull { tenHint.contains(normalizeVietnameseText(it.ten)) } ?: gois.firstOrNull()
                    if (targetGoi != null) {
                        val giaMoi = params["gia"]?.filter { it.isDigit() }?.toLongOrNull() ?: targetGoi.gia
                        val soBuoiMoi = params["sobuoi"]?.filter { it.isDigit() }?.toIntOrNull() ?: targetGoi.soBuoi
                        return taoYeuCauXacNhanGehihi(
                            loai = LoaiLenhChoXacNhan.SUA,
                            tieuDeTomTat = "Sửa gói ${targetGoi.ten}: $soBuoiMoi buổi - ${formatVnd(giaMoi)}",
                            chiTietXacNhan = "Bạn đang yêu cầu sửa gói \"${targetGoi.ten}\":\n• Số buổi: ${targetGoi.soBuoi} ➔ $soBuoiMoi buổi\n• Giá gói: ${formatVnd(targetGoi.gia)} ➔ ${formatVnd(giaMoi)}"
                        ) {
                            luuGoiLieuTrinh(targetGoi.id, targetGoi.ten, targetGoi.dvIds, soBuoiMoi, giaMoi, targetGoi.chiTietLuot, targetGoi.dvTangKem)
                            KetQuaAiBot(
                                cauTraLoi = cleanReply.ifBlank { "gehihi đã cập nhật gói ${targetGoi.ten}." },
                                hanhDongThucThi = "Đã sửa gói ${targetGoi.ten}",
                                chuyenTab = 2
                            )
                        }
                    }
                }
                "EDIT_CUSTOMER" -> {
                    val tenHint = normalizeVietnameseText(params["ten"].orEmpty() + " " + originalPrompt)
                    val targetKh = khs.firstOrNull { tenHint.contains(normalizeVietnameseText(it.ten.substringAfterLast(" "))) } ?: khs.firstOrNull()
                    if (targetKh != null) {
                        val tenMoi = params["tenmoi"]?.takeIf { it.isNotBlank() } ?: targetKh.ten
                        val sdtMoi = params["sdt"]?.takeIf { it.isNotBlank() } ?: targetKh.sdt
                        return taoYeuCauXacNhanGehihi(
                            loai = LoaiLenhChoXacNhan.SUA,
                            tieuDeTomTat = "Sửa khách hàng ${targetKh.ten} ➔ $tenMoi ($sdtMoi)",
                            chiTietXacNhan = "Bạn đang yêu cầu sửa khách hàng ${targetKh.ten} thành \"$tenMoi\" (SĐT: $sdtMoi)."
                        ) {
                            suaKhachHang(targetKh.id, tenMoi, sdtMoi)
                            KetQuaAiBot(
                                cauTraLoi = cleanReply.ifBlank { "gehihi đã cập nhật thông tin khách hàng $tenMoi." },
                                hanhDongThucThi = "Đã sửa KH $tenMoi",
                                chuyenTab = 1,
                                chuyenMucNguoi = 0
                            )
                        }
                    }
                }
                "EDIT_CUSTOMER_PACKAGE" -> {
                    val khHint = normalizeVietnameseText(params["kh"].orEmpty() + " " + originalPrompt)
                    val targetKh = khs.firstOrNull { khHint.contains(normalizeVietnameseText(it.ten.substringAfterLast(" "))) }
                    val dk = if (targetKh != null) dks.firstOrNull { it.khId == targetKh.id } else dks.firstOrNull()
                    val daDungMoi = params["dadung"]?.filter { it.isDigit() }?.toIntOrNull()
                    if (dk != null && daDungMoi != null) {
                        val khTen = targetKh?.ten ?: "Khách"
                        return taoYeuCauXacNhanGehihi(
                            loai = LoaiLenhChoXacNhan.SUA,
                            tieuDeTomTat = "Sửa số buổi gói của $khTen ➔ Đã dùng $daDungMoi buổi",
                            chiTietXacNhan = "Bạn đang yêu cầu cập nhật tiến độ gói của khách $khTen: Đã dùng ${dk.luotDaDung} ➔ $daDungMoi buổi."
                        ) {
                            suaDangKyGoiKhach(dk.id, daDungMoi)
                            KetQuaAiBot(
                                cauTraLoi = cleanReply.ifBlank { "gehihi đã cập nhật số buổi đã dùng của khách $khTen thành $daDungMoi buổi." },
                                hanhDongThucThi = "Đã sửa tiến độ gói KH $khTen",
                                chuyenTab = 1,
                                chuyenMucNguoi = 0
                            )
                        }
                    }
                }
                "EDIT_FINANCE" -> {
                    val targetTc = tcs.firstOrNull()
                    val tienMoi = params["tien"]?.filter { it.isDigit() }?.toLongOrNull() ?: targetTc?.tien ?: 0L
                    if (targetTc != null && tienMoi > 0L) {
                        val loaiMoi = if (params["loai"]?.uppercase() == "THU") LoaiTC.THU else if (params["loai"]?.uppercase() == "CHI") LoaiTC.CHI else targetTc.loai
                        val lyDoMoi = params["lydo"]?.takeIf { it.isNotBlank() } ?: targetTc.lyDo
                        return taoYeuCauXacNhanGehihi(
                            loai = LoaiLenhChoXacNhan.SUA,
                            tieuDeTomTat = "Sửa phiếu sổ quỹ: $lyDoMoi (${formatVnd(tienMoi)})",
                            chiTietXacNhan = "Bạn đang yêu cầu sửa giao dịch Sổ quỹ \"${targetTc.lyDo}\": ${formatVnd(targetTc.tien)} ➔ ${formatVnd(tienMoi)}."
                        ) {
                            suaGiaoDichSoQuy(targetTc.id, loaiMoi, tienMoi, lyDoMoi, targetTc.ngay)
                            KetQuaAiBot(
                                cauTraLoi = cleanReply.ifBlank { "gehihi đã sửa giao dịch Sổ quỹ thành ${formatVndSpeakable(tienMoi)}." },
                                hanhDongThucThi = "Đã sửa Sổ quỹ: ${formatVnd(tienMoi)}",
                                chuyenTab = 3,
                                tuDongDongChat = true
                            )
                        }
                    }
                }
                "EDIT_ACCOUNT" -> {
                    val tkHint = normalizeVietnameseText(params["tk"].orEmpty() + " " + originalPrompt)
                    val targetTk = if (tkHint.contains("admin")) {
                        taiKhoans.firstOrNull { it.id == "tk_admin" } ?: currentUser
                    } else {
                        taiKhoans.firstOrNull { tk ->
                            tk.id != "tk_admin" && tkHint.contains(normalizeVietnameseText(tk.hoTen.substringAfterLast(" ")))
                        } ?: taiKhoans.firstOrNull { it.id == "tk_admin" } ?: currentUser
                    }
                    if (targetTk != null) {
                        val isRootAdmin = targetTk.id == "tk_admin"
                        val subTabTarget = if (isRootAdmin) 1 else 0
                        val linkedNv = nvs.firstOrNull { it.id == targetTk.nvId }
                        val emailMoi = params["email"]?.takeIf { it.contains("@") }?.lowercase() ?: targetTk.email
                        val sdtMoi = params["sdt"]?.takeIf { it.isNotBlank() } ?: targetTk.username
                        val mkMoi = params["mk"]?.takeIf { it.isNotBlank() } ?: targetTk.matKhauHienThi.ifBlank { DEFAULT_ADMIN_PASS }
                        val tenMoi = params["ten"]?.takeIf { it.isNotBlank() } ?: targetTk.hoTen
                        return taoYeuCauXacNhanGehihi(
                            loai = LoaiLenhChoXacNhan.SUA,
                            tieuDeTomTat = "Sửa tài khoản ${targetTk.hoTen}",
                            chiTietXacNhan = "Bạn đang yêu cầu cập nhật tài khoản ${targetTk.hoTen}:\n• Họ tên: $tenMoi\n• SĐT: $sdtMoi\n• Gmail: ${emailMoi.ifBlank { "chưa gắn" }}\n• Mật khẩu: $mkMoi"
                        ) {
                            adminCapNhatTaiKhoanVaNhanVien(
                                tkId = targetTk.id,
                                hoTenMoi = tenMoi,
                                sdtDangNhapMoi = sdtMoi,
                                matKhauMoi = mkMoi,
                                gtMoi = linkedNv?.gt ?: "Nam",
                                ghiChuMoi = linkedNv?.gc ?: "",
                                emailMoi = emailMoi
                            )
                            KetQuaAiBot(
                                cauTraLoi = cleanReply.ifBlank { "gehihi đã cập nhật tài khoản $tenMoi." },
                                hanhDongThucThi = "Đã sửa TK $tenMoi",
                                chuyenTab = 5,
                                chuyenMucAdmin = subTabTarget,
                                tuDongDongChat = true
                            )
                        }
                    }
                }
                "ADD_CUSTOMER" -> {
                    val ten = params["ten"].orEmpty().ifBlank { "Khách mới" }
                    val sdt = params["sdt"].orEmpty().ifBlank { "Đang cập nhật" }
                    return taoYeuCauXacNhanGehihi(
                        loai = LoaiLenhChoXacNhan.THEM,
                        tieuDeTomTat = "Thêm khách hàng $ten ($sdt)",
                        chiTietXacNhan = "Bạn đang yêu cầu thêm khách hàng mới: \"$ten\" (SĐT: $sdt)."
                    ) {
                        val kh = themKhachHang(ten, sdt)
                        KetQuaAiBot(
                            cauTraLoi = cleanReply.ifBlank { "gehihi đã thêm khách hàng ${kh?.ten ?: ten}." },
                            hanhDongThucThi = "Đã thêm khách: ${kh?.ten ?: ten}",
                            chuyenTab = 1,
                            chuyenMucNguoi = 0,
                            tuDongDongChat = true
                        )
                    }
                }
                "ADD_STAFF" -> {
                    val ten = params["ten"].orEmpty().trim().ifBlank { "KTV Mới" }
                    val userOrPhone = params["tk"]?.trim()?.takeIf { it.isNotBlank() }
                        ?: params["sdt"]?.trim()?.takeIf { it.isNotBlank() }
                        ?: ""
                    val sdt = normalizePhoneDigits(userOrPhone).ifBlank { userOrPhone }
                    val gt = params["gt"]?.trim()?.takeIf { it.isNotBlank() } ?: "Nam"
                    val mk = params["mk"].orEmpty().trim().ifBlank { "123456" }
                    val email = params["email"]?.trim()?.takeIf { it.contains("@") }.orEmpty()
                    val laAdmin = params["admin"]?.equals("true", ignoreCase = true) == true

                    if (sdt.isBlank()) {
                        return KetQuaAiBot(
                            cauTraLoi = "Để thêm nhân viên \"$ten\", bạn vui lòng cung cấp Số điện thoại hoặc Tên đăng nhập (dùng để đăng nhập tài khoản). Ví dụ:\n👉 \"Thêm nv $ten sđt 0912345678 giới tính $gt\"",
                            hanhDongThucThi = "Cần SĐT/Tên đăng nhập để tạo tài khoản KTV",
                            chuyenTab = 1,
                            chuyenMucNguoi = 1
                        )
                    }

                    return taoYeuCauXacNhanGehihi(
                        loai = LoaiLenhChoXacNhan.THEM,
                        tieuDeTomTat = "Tạo tài khoản & KTV $ten (${if (sdt.all { it.isDigit() }) "SĐT" else "Tài khoản"}: $sdt)",
                        chiTietXacNhan = "Bạn đang yêu cầu tạo nhân viên & tài khoản mới: Họ tên \"$ten\" ($gt), SĐT / Tên đăng nhập \"$sdt\", mật khẩu \"$mk\"${if (email.isNotBlank()) ", Gmail: $email" else ""}${if (laAdmin) ", cấp mác Admin" else ""}."
                    ) {
                        val nv = themNhanVien(
                            ten = ten,
                            gt = gt,
                            sdt = sdt,
                            gc = "Bấm huyệt trị liệu",
                            matKhauKhoiTao = mk,
                            laAdmin = laAdmin
                        )
                        val tkCreated = taiKhoans.firstOrNull { it.nvId == nv?.id }
                        if (tkCreated != null && email.isNotBlank()) {
                            val tkIdx = taiKhoans.indexOfFirst { it.id == tkCreated.id }
                            if (tkIdx >= 0) {
                                taiKhoans[tkIdx] = taiKhoans[tkIdx].copy(email = email)
                                saveToPrefs()
                            }
                        }
                        KetQuaAiBot(
                            cauTraLoi = cleanReply.ifBlank { "gehihi đã tạo tài khoản nhân viên ${nv?.ten ?: ten}${if (laAdmin) " (có mác Admin)" else ""}. Tên đăng nhập (SĐT): ${tkCreated?.username ?: sdt}, mật khẩu: $mk${if (email.isNotBlank()) ", Gmail: $email" else ""}." },
                            hanhDongThucThi = "Đã tạo TK: ${tkCreated?.username ?: sdt} (MK: $mk)",
                            chuyenTab = 1,
                            chuyenMucNguoi = 1
                        )
                    }
                }
                "EDIT_STAFF" -> {
                    val target = params["target"].orEmpty().ifBlank { params["ten"].orEmpty() }
                    val targetTk = taiKhoans.firstOrNull { tk ->
                        val normT = normalizeVietnameseText(target)
                        tk.username == target || normalizeVietnameseText(tk.hoTen).contains(normT)
                    }
                    if (targetTk != null) {
                        val tenMoi = params["ten"]?.takeIf { it.isNotBlank() } ?: targetTk.hoTen
                        val sdtMoi = params["sdt"]?.filter { it.isDigit() }?.takeIf { it.isNotBlank() } ?: targetTk.username
                        val gtMoi = params["gt"]?.takeIf { it.isNotBlank() } ?: "Nam"
                        val mkMoi = params["mk"]?.takeIf { it.isNotBlank() } ?: targetTk.matKhauHienThi.ifBlank { "123456" }
                        val emailMoi = params["email"]?.takeIf { it.contains("@") } ?: targetTk.email
                        return taoYeuCauXacNhanGehihi(
                            loai = LoaiLenhChoXacNhan.SUA,
                            tieuDeTomTat = "Sửa KTV ${targetTk.hoTen} ➔ $tenMoi",
                            chiTietXacNhan = "Bạn đang yêu cầu sửa thông tin KTV ${targetTk.hoTen}:\n• Tên mới: $tenMoi ($gtMoi)\n• SĐT: $sdtMoi\n• Mật khẩu: $mkMoi"
                        ) {
                            adminCapNhatTaiKhoanVaNhanVien(
                                tkId = targetTk.id,
                                hoTenMoi = tenMoi,
                                sdtDangNhapMoi = sdtMoi,
                                matKhauMoi = mkMoi,
                                gtMoi = gtMoi,
                                ghiChuMoi = "Bấm huyệt trị liệu",
                                emailMoi = emailMoi
                            )
                            KetQuaAiBot(
                                cauTraLoi = cleanReply.ifBlank { "gehihi đã cập nhật thông tin KTV $tenMoi." },
                                hanhDongThucThi = "Đã sửa KTV: $tenMoi ($sdtMoi)",
                                chuyenTab = 1,
                                chuyenMucNguoi = 1
                            )
                        }
                    }
                }
                "ADD_FINANCE_CHI" -> {
                    val tien = params["tien"]?.filter { it.isDigit() }?.toLongOrNull() ?: 0L
                    val lydo = params["lydo"].orEmpty().ifBlank { originalPrompt }
                    if (tien > 0) {
                        return taoYeuCauXacNhanGehihi(
                            loai = LoaiLenhChoXacNhan.THEM,
                            tieuDeTomTat = "Ghi phiếu CHI ${formatVnd(tien)}",
                            chiTietXacNhan = "Bạn đang yêu cầu ghi phiếu CHI ${formatVnd(tien)} với lý do: \"$lydo\"."
                        ) {
                            val tc = themGiaoDichSoQuy(LoaiTC.CHI, tien, lydo)
                            KetQuaAiBot(
                                cauTraLoi = cleanReply.ifBlank { "gehihi đã ghi phiếu Chi ${formatVndSpeakable(tc?.tien ?: tien)}." },
                                hanhDongThucThi = "Đã ghi CHI -${formatVnd(tc?.tien ?: tien)}",
                                chuyenTab = 3,
                                tuDongDongChat = true
                            )
                        }
                    }
                }
                "ADD_FINANCE_THU" -> {
                    val tien = params["tien"]?.filter { it.isDigit() }?.toLongOrNull() ?: 0L
                    val lydo = params["lydo"].orEmpty().ifBlank { originalPrompt }
                    if (tien > 0) {
                        return taoYeuCauXacNhanGehihi(
                            loai = LoaiLenhChoXacNhan.THEM,
                            tieuDeTomTat = "Ghi phiếu THU ${formatVnd(tien)}",
                            chiTietXacNhan = "Bạn đang yêu cầu ghi phiếu THU ${formatVnd(tien)} với lý do: \"$lydo\"."
                        ) {
                            val tc = themGiaoDichSoQuy(LoaiTC.THU, tien, lydo)
                            KetQuaAiBot(
                                cauTraLoi = cleanReply.ifBlank { "gehihi đã ghi phiếu Thu ${formatVndSpeakable(tc?.tien ?: tien)}." },
                                hanhDongThucThi = "Đã ghi THU +${formatVnd(tc?.tien ?: tien)}",
                                chuyenTab = 3,
                                tuDongDongChat = true
                            )
                        }
                    }
                }
                "SAVE_MEMORY" -> {
                    val note = params["note"].orEmpty().ifBlank { originalPrompt }
                    ghiNhoSuKienDaiHan("Ghi chú Admin: $note")
                    return KetQuaAiBot(
                        cauTraLoi = cleanReply.ifBlank { "gehihi đã lưu vào Bộ nhớ vĩnh viễn: \"$note\"." },
                        hanhDongThucThi = "Đã lưu vào Bộ nhớ vĩnh viễn"
                    )
                }
                "NAVIGATE_TAB" -> {
                    val normOrig = normalizeVietnameseText(originalPrompt)
                    val tab = params["tab"]?.toIntOrNull()?.coerceIn(0, 5) ?: 0
                    val mucNguoi = if (tab == 1) {
                        if (normOrig.contains("nhan vien") || normOrig.contains("ktv") || normOrig.contains("nhan su")) 1 else 0
                    } else null
                    val mucVe = if (tab == 0) {
                        when {
                            normOrig.contains("cho chot") -> 1
                            normOrig.contains("da chot") -> 2
                            else -> 0
                        }
                    } else null
                    val mucAdmin = if (tab == 5) {
                        when {
                            normOrig.contains("sao luu") || normOrig.contains("backup") -> 2
                            normOrig.contains("admin") || normOrig.contains("mail") || normOrig.contains("gmail") -> 1
                            else -> 0
                        }
                    } else null
                    return KetQuaAiBot(
                        cauTraLoi = cleanReply.ifBlank { "gehihi đã chuyển màn hình tới mục bạn yêu cầu." },
                        hanhDongThucThi = "Đã chuyển màn hình",
                        chuyenTab = tab,
                        chuyenMucVe = mucVe,
                        chuyenMucNguoi = mucNguoi,
                        chuyenMucAdmin = mucAdmin,
                        tuDongDongChat = true
                    )
                }
            }
        }

        return KetQuaAiBot(cauTraLoi = cleanReply)
    }

    private fun tenThuTiengViet(dayOfWeek: Int): String = when (dayOfWeek) {
        Calendar.MONDAY -> "Thứ Hai"
        Calendar.TUESDAY -> "Thứ Ba"
        Calendar.WEDNESDAY -> "Thứ Tư"
        Calendar.THURSDAY -> "Thứ Năm"
        Calendar.FRIDAY -> "Thứ Sáu"
        Calendar.SATURDAY -> "Thứ Bảy"
        Calendar.SUNDAY -> "Chủ Nhật"
        else -> "Trong tuần"
    }

    /**
     * Bộ giải đáp tức thì mọi câu hỏi về Thứ, Ngày, Tháng, Năm, Giờ hiện tại, Ngày mai, Ngày kia, Hôm qua.
     */
    private fun traLoiCauHoiThoiGianVaLich(prompt: String, norm: String): KetQuaAiBot? {
        val hoiThuNgayGio = norm.contains("thu may") ||
            norm.contains("ngay may") ||
            norm.contains("ngay bao nhieu") ||
            norm.contains("may gio") ||
            norm.contains("hom nay la") ||
            norm.contains("ngay mai la") ||
            norm.contains("mai la") ||
            norm.contains("hom qua la") ||
            norm.contains("ngay kia") ||
            norm.contains("ngay mot") ||
            norm == "mai" ||
            norm == "hom nay" ||
            norm == "bay gio"

        if (!hoiThuNgayGio) return null

        val sdfvn = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
        val nowCal = Calendar.getInstance()
        val thuHomNay = tenThuTiengViet(nowCal.get(Calendar.DAY_OF_WEEK))
        val ngayHomNay = sdfvn.format(nowCal.time)
        val gioHienTai = nowTimeStr()
        val caHienTai = todayDateStr()

        val offsetDays = when {
            norm.contains("ngay kia") || norm.contains("ngay mot") || Regex("\\bmot\\b").containsMatchIn(norm) -> 2
            norm.contains("ngay mai") || Regex("\\bmai\\b").containsMatchIn(norm) -> 1
            norm.contains("hom kia") -> -2
            norm.contains("hom qua") || Regex("\\bqua\\b").containsMatchIn(norm) -> -1
            else -> 0
        }

        val targetCal = (nowCal.clone() as Calendar).apply {
            add(Calendar.DAY_OF_MONTH, offsetDays)
        }
        val thuTarget = tenThuTiengViet(targetCal.get(Calendar.DAY_OF_WEEK))
        val ngayTarget = sdfvn.format(targetCal.time)

        val cauTraLoi = when (offsetDays) {
            1 -> "📅 Ngày mai là **$thuTarget, ngày $ngayTarget**.\n(Hôm nay là $thuHomNay, ngày $ngayHomNay — hiện tại là $gioHienTai, đang thuộc ca ngày $caHienTai)."
            2 -> "📅 Ngày kia (mốt) là **$thuTarget, ngày $ngayTarget**.\n(Hôm nay là $thuHomNay, ngày $ngayHomNay)."
            -1 -> "📅 Hôm qua là **$thuTarget, ngày $ngayTarget**.\n(Hôm nay là $thuHomNay, ngày $ngayHomNay)."
            -2 -> "📅 Hôm kia là **$thuTarget, ngày $ngayTarget**.\n(Hôm nay là $thuHomNay, ngày $ngayHomNay)."
            else -> "📅 Bây giờ là **$gioHienTai — $thuHomNay, ngày $ngayHomNay** (Ca vận hành hiện tại tính từ 6h sáng: $caHienTai)."
        }
        return KetQuaAiBot(cauTraLoi = cauTraLoi)
    }

    private fun tinhBieuThucToanHoc(prompt: String): String? {
        val norm = normalizeVietnameseText(prompt)
            .replace("bang may", "")
            .replace("bang bao nhieu", "")
            .replace("la may", "")
            .replace("la bao nhieu", "")
            .replace("tinh giup", "")
            .replace("tinh", "")
            .replace("?", "")
            .replace("=", "")
            .replace("cong", "+")
            .replace("tru", "-")
            .replace("nhan", "*")
            .replace("x", "*")
            .replace("chia", "/")
            .trim()

        val mathRegex = Regex("^(\\d+(?:\\.\\d+)?)\\s*([+\\-*/])\\s*(\\d+(?:\\.\\d+)?)$")
        val match = mathRegex.find(norm) ?: return null
        val a = match.groupValues[1].toDoubleOrNull() ?: return null
        val op = match.groupValues[2]
        val b = match.groupValues[3].toDoubleOrNull() ?: return null

        val res = when (op) {
            "+" -> a + b
            "-" -> a - b
            "*" -> a * b
            "/" -> if (b != 0.0) a / b else return "Không thể chia cho 0."
            else -> return null
        }

        val formatNum = { n: Double ->
            if (n % 1.0 == 0.0) n.toLong().toString() else String.format("%.2f", n)
        }
        return "gehihi tính giúp bạn: ${formatNum(a)} $op ${formatNum(b)} = ${formatNum(res)}."
    }

    fun traLoiThongMinhNoiBo(prompt: String): KetQuaAiBot {
        // 0. ĐỘNG CƠ TRUY VẤN VÀ SUY LUẬN NGOẠI TUYẾN TOÀN DIỆN (ON-DEVICE SPA INTELLIGENCE - R1)
        // Xử lý 5 phân hệ: Doanh thu/Sổ quỹ/Lãi ròng (kèm Zero-Data Honesty), Khách hàng/Gói/VIP,
        // KTV Bận/Rảnh/Hoa hồng, Dịch vụ bán chạy, Phân tích so sánh đa kỳ.
        OnDeviceSpaQueryEngine.xuLyTruyVanNgoaiTuyen(prompt, this)?.let { return it }

        val norm = normalizeVietnameseText(prompt).trim()
        val today = todayDateStr()
        val user = currentUser

        if (user?.isAdmin() != true) {
            // Xử lý thông minh ngoại tuyến dành riêng cho Kỹ thuật viên:
            if (norm.contains("doanh thu") || norm.contains("hoa hong") || norm.contains("ve") || norm.contains("luot") || norm.contains("tien") || norm.contains("luong")) {
                val myId = user?.id.orEmpty()
                val myVe = luots.filter { it.daHoanTat && it.ngay == today && it.nvId == myId }
                val myDangLam = luots.count { it.dangLam && it.nvId == myId }
                val myHoaHong = myVe.sumOf { tinhHoaHongVe(it) }
                return KetQuaAiBot(
                    cauTraLoi = "Hôm nay (${today}) bạn ${user?.hoTen ?: "KTV"} đã hoàn thành ${myVe.size} vé (đang làm $myDangLam vé).\n" +
                        "Tổng hoa hồng cá nhân hôm nay: ${formatVnd(myHoaHong)}.\n" +
                        "(Lưu ý: Doanh thu tổng của cơ sở được bảo mật bởi Chủ Spa).",
                    hanhDongThucThi = "Báo cáo vé cá nhân",
                    chuyenTab = 0
                )
            }
            if (norm.contains("dich vu") || norm.contains("gia") || norm.contains("menu")) {
                val dsDv = dvs.joinToString("\n• ", prefix = "• ") { "${it.ten}: ${formatVnd(it.gia)} (${it.phut} phút)" }
                return KetQuaAiBot(
                    cauTraLoi = "Bảng giá dịch vụ của cơ sở:\n$dsDv",
                    hanhDongThucThi = "Xem dịch vụ",
                    chuyenTab = 2
                )
            }
            if (norm.contains("tai khoan") || norm.contains("mat khau") || norm.contains("pin") || norm.contains("quyen") || norm.contains("admin")) {
                return KetQuaAiBot(
                    cauTraLoi = "Kỹ thuật viên không có quyền xem thông tin tài khoản của nhân sự khác. Nếu bạn muốn đổi mật khẩu PIN hoặc kiểm tra phân quyền, vui lòng liên hệ Chủ Spa để được hỗ trợ.",
                    hanhDongThucThi = "Từ chối quyền truy cập tài khoản"
                )
            }
            traLoiCauHoiThoiGianVaLich(prompt, norm)?.let { return it }
            tinhBieuThucToanHoc(prompt)?.let { return KetQuaAiBot(cauTraLoi = it) }

            if (norm == "chao" || norm.contains("xin chao") || norm.contains("hello") || norm.contains("hi") || norm == "chao ban") {
                return KetQuaAiBot(
                    cauTraLoi = "Chào bạn ${user?.hoTen ?: "KTV"}! Chúc bạn một ngày làm việc vui vẻ, phục vụ khách chu đáo và đạt nhiều hoa hồng!"
                )
            }
            val apiKey = layGeminiApiKey()
            val ktvExplanation = if (apiKey.isBlank()) {
                "Chào bạn ${user?.hoTen ?: "KTV"}! Hiện tại trợ lý Gehihi cần được cấu hình GEMINI_API_KEY để tra cứu câu hỏi kiến thức mở trực tuyến. Mọi dữ liệu vé, bảng giá dịch vụ và hoa hồng cá nhân của bạn vẫn hoạt động đầy đủ trên máy."
            } else {
                "Chào bạn ${user?.hoTen ?: "KTV"}! Thiết bị hiện đang ở chế độ ngoại tuyến nên Gehihi chỉ có thể đọc dữ liệu vé, dịch vụ và hoa hồng cá nhân của bạn trên máy. Khi có kết nối mạng Internet, Gehihi sẽ hỗ trợ giải đáp mọi câu hỏi kiến thức và chuyên môn cho bạn nhé!"
            }
            return KetQuaAiBot(cauTraLoi = ktvExplanation)
        }

        // 0. BỘ THỰC THI LỆNH TRỰC TIẾP (Xóa, Sửa, Thêm, Điều hướng, Mở vé, Sổ quỹ...):
        // Khi Gemini mất mạng hoặc không phản hồi, thực thi ngay các khẩu lệnh của Admin
        val directAction = thucThiLenhTrucTiepTrenApp(prompt)
        if (directAction != null) return directAction

        // 1. Kiểm tra câu hỏi thời gian / lịch
        traLoiCauHoiThoiGianVaLich(prompt, norm)?.let { return it }

        // 2. Hỏi hoặc thao tác liên quan đến Mail / Gmail / Tài khoản / Mật khẩu
        if (norm.contains("mail") || norm.contains("gmail") || norm.contains("email") ||
            norm.contains("tai khoan") || norm.contains("mat khau") || norm.contains("quyen")
        ) {
            val rootAdmin = taiKhoans.firstOrNull { it.id == "tk_admin" }
            val adminMail = rootAdmin?.email?.ifBlank { cloudUserEmail }.orEmpty().ifBlank { "chưa gắn Gmail" }
            val dsTk = taiKhoans.joinToString("\n• ", prefix = "• ") {
                "${it.hoTen}: SĐT ${it.username}, MK ${it.matKhauHienThi.ifBlank { "123456" }}${if (it.email.isNotBlank()) ", Gmail: ${it.email}" else ""} (${if (it.isAdmin()) "Admin" else "Nhân viên"})"
            }
            val subTab = if (norm.contains("mail") || norm.contains("gmail") || norm.contains("admin")) 1 else 0
            return KetQuaAiBot(
                cauTraLoi = "Thông tin tài khoản trên hệ thống:\n$dsTk\n\n• Gmail Đám mây hiện tại của Admin: $adminMail.\n👉 Bạn có thể nhắn: \"Sửa mail admin thành ten@gmail.com\" hoặc sửa trực tiếp tại mục Sửa TK Admin gốc.",
                hanhDongThucThi = "Mở mục ${if (subTab == 1) "Sửa TK Admin gốc" else "Quản lý Tài khoản"}",
                chuyenTab = 5,
                chuyenMucAdmin = subTab
            )
        }

        // 3. Hỏi về Bảng lương / Hoa hồng KTV
        if (norm.contains("luong") || norm.contains("hoa hong") || norm.contains("chiet khau") || norm.contains("thu nhap")) {
            val bangLuong = layBangLuongChiTiet(BoLocThoiGian.THANG, today)
            val summary = bangLuong.joinToString("\n• ", prefix = "• ") {
                "${it.nv.ten}: ${it.tongSoLuot} lượt (${it.tongPhutLam} phút) — Hoa hồng: ${formatVndSpeakable(it.tongHoaHong)}"
            }
            return KetQuaAiBot(
                cauTraLoi = "Bảng lương hoa hồng KTV tháng này:\n$summary",
                hanhDongThucThi = "Mở tab Báo cáo & Bảng lương",
                chuyenTab = 4
            )
        }

        // 3B. Hỏi về Danh sách Nhân viên KTV / Nhân sự (chỉ chạy khi KHÔNG PHẢI lệnh thêm/tạo/xóa/sửa)
        if ((norm.contains("ktv") || norm.contains("nhan vien") || norm.contains("nhan su")) &&
            !norm.contains("them") && !norm.contains("tao") && !norm.contains("lap") &&
            !norm.contains("xoa") && !norm.contains("sua") && !norm.contains("cap nhat")
        ) {
            val dsNv = if (nvs.isEmpty()) {
                "Hiện danh sách nhân viên KTV đang trống (0 người)."
            } else {
                val bangLuong = layBangLuongChiTiet(BoLocThoiGian.THANG, today)
                nvs.joinToString("\n• ", prefix = "• ") { nv ->
                    val luongNv = bangLuong.firstOrNull { it.nv.id == nv.id }
                    "${nv.ten} (${nv.gt}, SĐT: ${nv.sdt}) — Tháng này: ${luongNv?.tongSoLuot ?: 0} lượt, hoa hồng ${formatVnd(luongNv?.tongHoaHong ?: 0L)}"
                }
            }
            return KetQuaAiBot(
                cauTraLoi = "Danh sách Nhân viên KTV hiện tại (${nvs.size} người):\n$dsNv\n\n👉 Bạn có thể nhắn: \"Thêm nhân viên Hùng sđt 0912345678\", \"Xóa nhân viên [Tên]\" hoặc \"Chuyển hướng tới mục nhân viên\".",
                hanhDongThucThi = "Mở mục Danh sách Nhân viên KTV",
                chuyenTab = 1,
                chuyenMucNguoi = 1
            )
        }

        // 4. Hỏi về Khách hàng / Gói liệu trình còn mấy buổi
        if (norm.contains("khach") || norm.contains("buoi") || norm.contains("goi")) {
            val matchedKh = khs.firstOrNull {
                val shortName = normalizeVietnameseText(it.ten).substringAfterLast(" ")
                shortName.length >= 2 && norm.contains(shortName)
            }
            if (matchedKh != null) {
                val dsGoiKh = dks.filter { it.khId == matchedKh.id }
                val goiText = if (dsGoiKh.isEmpty()) {
                    "chưa đăng ký gói liệu trình nào"
                } else {
                    dsGoiKh.joinToString("; ") { dk ->
                        val g = gois.firstOrNull { it.id == dk.goiId }
                        val tong = g?.soBuoi ?: 10
                        "${g?.ten ?: "Gói LT"}: đã dùng ${dk.luotDaDung}/$tong buổi (còn ${tong - dk.luotDaDung} buổi)"
                    }
                }
                return KetQuaAiBot(
                    cauTraLoi = "Khách hàng ${matchedKh.ten} (SĐT: ${matchedKh.sdt}): $goiText.",
                    hanhDongThucThi = "Xem hồ sơ khách ${matchedKh.ten}",
                    chuyenTab = 1,
                    chuyenMucNguoi = 0
                )
            }
            val summaryKh = khs.take(8).joinToString("; ") { "${it.ten} (${it.sdt})" }
            return KetQuaAiBot(
                cauTraLoi = "Hiện quán có ${khs.size} khách hàng và ${dks.size} gói đang hoạt động: $summaryKh.",
                hanhDongThucThi = "Mở danh sách Khách hàng",
                chuyenTab = 1,
                chuyenMucNguoi = 0
            )
        }

        // 5. Hỏi về Dịch vụ / Giá vé / Menu
        val matchedDvAsk = timDichVuTheoCauLenh(norm)
        if (matchedDvAsk != null || norm.contains("dich vu") || norm.contains("bang gia") || norm.contains("menu")) {
            if (matchedDvAsk != null) {
                return KetQuaAiBot(
                    cauTraLoi = "Dịch vụ \"${matchedDvAsk.ten}\" (${matchedDvAsk.phut} phút): Giá thu khách ${formatVndSpeakable(matchedDvAsk.gia)}, hoa hồng KTV ${formatVndSpeakable(matchedDvAsk.chietKhauVnd)} (Chủ quán thực nhận ${formatVndSpeakable(matchedDvAsk.gia - matchedDvAsk.chietKhauVnd)}).",
                    hanhDongThucThi = "Xem dịch vụ ${matchedDvAsk.ten}",
                    chuyenTab = 2
                )
            }
            val dsDvText = dvs.take(6).joinToString("\n• ", prefix = "• ") {
                "${it.ten} (${it.phut}p): Giá ${formatVnd(it.gia)} — CK KTV ${formatVnd(it.chietKhauVnd)}"
            }
            return KetQuaAiBot(
                cauTraLoi = "Bảng giá dịch vụ hiện tại (${dvs.size} dịch vụ, ${gois.size} gói):\n$dsDvText",
                hanhDongThucThi = "Mở tab Dịch vụ & Gói",
                chuyenTab = 2
            )
        }

        // 6. Hỏi về Doanh thu / Lợi nhuận / Chủ quán thực nhận / Sổ quỹ / Báo cáo / Vé
        if (norm.contains("doanh thu") || norm.contains("loi nhuan") || norm.contains("bao cao") ||
            norm.contains("thuc nhan") || norm.contains("chu quan") || norm.contains("lai rong") ||
            norm.contains("bao nhieu ve") || norm.contains("may ve") || norm.contains("tinh hinh") ||
            norm.contains("so quy") || norm.contains("hom nay")
        ) {
            val queryRes = OnDeviceSpaQueryEngine.xuLyTruyVanNgoaiTuyen(prompt, this)
            if (queryRes != null) return queryRes
        }

        // 7. Hỏi về Bộ nhớ của gehihi
        if (norm.contains("bo nho") || norm.contains("nho duoc") || norm.contains("ky uc")) {
            return KetQuaAiBot(
                cauTraLoi = "🧠 Bộ nhớ Kép của gehihi đang lưu ${aiMessages.size}/$MAX_AI_MESSAGES tin nhắn và ${aiLongTermMemories.size}/$MAX_LONG_TERM_MEMORIES sự kiện trên máy, đồng thời tự động đồng bộ thông minh dưới ngưỡng 750KB lên Đám mây Google Firestore."
            )
        }

        // 8. Chào hỏi thông minh hoặc phản hồi lịch sự khi câu hỏi mở ngoại tuyến / chưa có API key
        if (norm == "chao" || norm.contains("xin chao") || norm.contains("hello") || norm.contains("hi gehihi") || norm == "chao ban" || norm == "hi") {
            val userGreeting = user?.hoTen?.let { " $it" }.orEmpty()
            return KetQuaAiBot(
                cauTraLoi = "Chào bạn$userGreeting! Gehihi là trợ lý AI thông minh của Khiếm Thị Việt, luôn sẵn sàng hỗ trợ bạn quản lý lịch hẹn, tạo vé, tra cứu doanh thu và giải đáp nghiệp vụ tiệm."
            )
        }

        val apiKey = layGeminiApiKey()
        val isMissingKey = apiKey.isBlank()
        val cauTraLoiThongMinh = if (isMissingKey) {
            "Hiện tại Gehihi cần được cài đặt khóa GEMINI_API_KEY để tra cứu trực tuyến các câu hỏi kiến thức mở từ Google Gemini AI. Bạn hoặc Quản trị viên vui lòng thêm GEMINI_API_KEY vào cấu hình nhé!\n\nToàn bộ nghiệp vụ tạo vé, tính hoa hồng, bảng lương và báo cáo doanh thu của quán vẫn hoạt động bình thường 100% trên máy."
        } else if (!lastGeminiError.isNullOrBlank()) {
            "Gehihi chưa nhận được phản hồi từ Google Gemini: $lastGeminiError\n\nToàn bộ nghiệp vụ quản lý tiệm, mở vé, hoa hồng và sổ quỹ vẫn hoạt động đầy đủ trên máy."
        } else {
            "Thiết bị hiện đang ở chế độ ngoại tuyến hoặc kết nối mạng không ổn định, nên Gehihi chưa thể kết nối tới Google Gemini để tra cứu câu hỏi này. Bạn hãy kiểm tra kết nối Wi-Fi hoặc 4G để tra cứu nhé!\n\nToàn bộ nghiệp vụ quản lý tiệm, mở vé, hoa hồng và sổ quỹ vẫn hoạt động đầy đủ trên máy."
        }
        return KetQuaAiBot(cauTraLoi = cauTraLoiThongMinh)
    }

    private fun timVeTheoTenTrongCau(danhSach: List<Luot>, normPrompt: String): Luot? {
        return danhSach.firstOrNull { ve ->
            val khTen = normalizeVietnameseText(khs.firstOrNull { it.id == ve.khId }?.ten.orEmpty())
            val nvTen = normalizeVietnameseText(nvs.firstOrNull { it.id == ve.nvId }?.ten.orEmpty())
            val khShort = khTen.substringAfterLast(" ")
            val nvShort = nvTen.substringAfterLast(" ")
            (khShort.length >= 2 && normPrompt.contains(khShort)) ||
                (nvShort.length >= 2 && normPrompt.contains(nvShort))
        }
    }

    private fun trichXuatDanhSachSoTien(norm: String): List<Long> {
        val results = mutableListOf<Long>()
        val tokenRegex = Regex("(\\d+)\\s*(k|nghin|ngan|tr|trieu)\\s*(\\d*)|\\b(\\d{4,9})\\b")
        for (m in tokenRegex.findAll(norm)) {
            val num1 = m.groupValues[1]
            val unit = m.groupValues[2]
            val sub = m.groupValues[3]
            val rawDigits = m.groupValues[4]
            if (num1.isNotBlank()) {
                val base = num1.toLongOrNull() ?: continue
                if (unit == "k" || unit == "nghin" || unit == "ngan") {
                    results.add(base * 1_000L)
                } else if (unit == "tr" || unit == "trieu") {
                    val le = if (sub.isBlank()) 0L else (sub.toLongOrNull() ?: 0L) * 100_000L
                    results.add(base * 1_000_000L + le)
                }
            } else if (rawDigits.isNotBlank() && !rawDigits.startsWith("0")) {
                rawDigits.toLongOrNull()?.let { results.add(it) }
            }
        }
        return results
    }

    private fun trichXuatSoTien(norm: String): Long? {
        return trichXuatDanhSachSoTien(norm).firstOrNull()
    }

    private fun trichXuatTenSauTuKhoa(raw: String, keywords: List<String>): String {
        val lower = raw.lowercase()
        for (kw in keywords) {
            val idx = lower.indexOf(kw)
            if (idx >= 0) {
                val after = raw.substring(idx + kw.length).trim()
                if (after.isNotBlank()) return after
            }
        }
        return ""
    }

    // =========================================================================
    // 9. LƯU TRỮ JSON THÔ VÀO SHAREDPREFERENCES (tamquat_fresh_v2)
    // =========================================================================
    fun buildBackupJsonObject(forCloudSync: Boolean = false): JSONObject {
        val root = JSONObject()

        root.put("taiKhoans", JSONArray().apply {
            taiKhoans.forEach { tk ->
                put(JSONObject().apply {
                    put("id", tk.id)
                    put("username", tk.username)
                    put("matKhauHash", tk.matKhauHash)
                    put("quyen", tk.quyen.name)
                    put("nvId", tk.nvId)
                    put("hoTen", tk.hoTen)
                    put("cacQuyenDuocCap", JSONArray(tk.cacQuyenDuocCap.map { it.name }))
                    put("matKhauHienThi", tk.matKhauHienThi)
                    put("email", tk.email)
                })
            }
        })

        root.put("deletedIds", JSONArray().apply {
            deletedIds.takeLast(500).forEach { id -> put(id) }
        })

        root.put("nvs", JSONArray().apply {
            nvs.forEach { nv ->
                put(JSONObject().apply {
                    put("id", nv.id)
                    put("ten", nv.ten)
                    put("gt", nv.gt)
                    put("sdt", nv.sdt)
                    put("gc", nv.gc)
                })
            }
        })

        root.put("dvs", JSONArray().apply {
            dvs.forEach { dv ->
                put(JSONObject().apply {
                    put("id", dv.id)
                    put("ten", dv.ten)
                    put("phut", dv.phut)
                    put("gia", dv.gia)
                    put("moTa", dv.moTa)
                    put("chietKhauVnd", dv.chietKhauVnd)
                    put("ck", dv.chietKhauVnd)
                    put("giamGiaVnd", dv.giamGiaVnd)
                    put("khuyenMaiMoTa", dv.khuyenMaiMoTa)
                })
            }
        })

        root.put("gois", JSONArray().apply {
            gois.forEach { g ->
                put(JSONObject().apply {
                    put("id", g.id)
                    put("ten", g.ten)
                    put("dvIds", JSONArray(g.dvIds))
                    put("soBuoi", g.soBuoi)
                    put("gia", g.gia)
                    put("chiTietLuot", g.chiTietLuot)
                    put("dvTangKem", g.dvTangKem)
                })
            }
        })

        root.put("khs", JSONArray().apply {
            khs.forEach { kh ->
                put(JSONObject().apply {
                    put("id", kh.id)
                    put("ten", kh.ten)
                    put("sdt", kh.sdt)
                })
            }
        })

        root.put("dks", JSONArray().apply {
            dks.forEach { dk ->
                put(JSONObject().apply {
                    put("id", dk.id)
                    put("khId", dk.khId)
                    put("goiId", dk.goiId)
                    put("ngay", dk.ngay)
                    put("daDung", dk.daDung)
                    put("luotDaDung", dk.luotDaDung)
                })
            }
        })

        root.put("luots", JSONArray().apply {
            luots.forEach { l ->
                put(JSONObject().apply {
                    put("id", l.id)
                    put("khId", l.khId)
                    put("nvId", l.nvId)
                    put("dvIds", JSONArray(l.dvIds))
                    put("dkId", l.dkId)
                    put("dvNgoai", l.dvNgoai)
                    put("tgbd", l.tgbd)
                    put("tgkt", l.tgkt)
                    put("thu", l.thu)
                    put("daXacNhan", l.daXacNhan)
                    put("ngay", l.ngay)
                    if (l.hoaHongChot != null) {
                        put("hoaHongChot", l.hoaHongChot)
                    }
                    put("phieuChiHoaHongId", l.phieuChiHoaHongId)
                    put("phieuThuVeId", l.phieuThuVeId)
                    put("khTen", l.khTen)
                    put("khSdt", l.khSdt)
                    if (l.dvSoLuong.isNotEmpty()) {
                        put("dvSoLuong", JSONObject().apply {
                            l.dvSoLuong.forEach { (k, v) -> put(k, v) }
                        })
                    }
                    if (l.henGioKetThucMs != null) {
                        put("henGioKetThucMs", l.henGioKetThucMs)
                    }
                    put("daCanhBao5Phut", l.daCanhBao5Phut)
                    put("daCanhBaoHetGio", l.daCanhBaoHetGio)
                    put("henGioDaHuy", l.henGioDaHuy)
                })
            }
        })

        root.put("tcs", JSONArray().apply {
            tcs.forEach { tc ->
                put(JSONObject().apply {
                    put("id", tc.id)
                    put("loai", tc.loai.name)
                    put("tien", tc.tien)
                    put("lyDo", tc.lyDo)
                    put("ngay", tc.ngay)
                })
            }
        })

        // Kiến trúc Bộ nhớ Kép (Hybrid Unlimited Vault):
        // - Trên máy / File Backup: lưu tới 20.000 tin nhắn và 50.000 sự kiện.
        // - Khi đồng bộ qua Cloud Firestore (forCloudSync = true): giữ 100% Ghi chú ghim Admin + Bản nén ký ức + 1.500 sự kiện/600 tin nhắn mới nhất để luôn dưới ngưỡng 1MB của Firestore.
        val msgLimit = if (forCloudSync) CLOUD_SYNC_MAX_AI_MESSAGES else MAX_AI_MESSAGES
        root.put("aiMessages", JSONArray().apply {
            aiMessages.takeLast(msgLimit).forEach { m ->
                put(JSONObject().apply {
                    put("id", m.id)
                    put("isUser", m.isUser)
                    put("text", m.text)
                    put("actionNote", m.actionNote)
                    put("thoiGian", m.thoiGian)
                })
            }
        })

        val memoriesToSave = if (forCloudSync && aiLongTermMemories.size > CLOUD_SYNC_MAX_MEMORIES) {
            val pinned = aiLongTermMemories.filter {
                it.contains("Ghi chú Admin", ignoreCase = true) || it.contains("[NÉN KÝ ỨC]", ignoreCase = true)
            }
            val recent = aiLongTermMemories.takeLast((CLOUD_SYNC_MAX_MEMORIES - pinned.size).coerceAtLeast(300))
            (pinned + recent).distinct()
        } else {
            aiLongTermMemories.takeLast(MAX_LONG_TERM_MEMORIES)
        }
        root.put("aiLongTermMemories", JSONArray().apply {
            memoriesToSave.forEach { note ->
                put(note)
            }
        })

        // CƠ CHẾ TỰ ĐỘNG BẢO VỆ NGƯỠNG 1 MB CỦA FIRESTORE (SAFE CLOUD GUARD <= 750 KB):
        // Nếu sau nhiều năm hoạt động, tổng dung lượng JSON gửi lên Cloud vượt 750 KB (dưới mức giới hạn 900KB của Rules & 1MB của Firestore):
        // - Bước 1: Tự động thu gọn phần tin nhắn/sự kiện phụ trên bản Cloud (trong khi bộ nhớ trên máy vẫn giữ nguyên 100% 50.000 sự kiện).
        // - Bước 2: Nếu sau 5-10 năm số lượng vé lịch sử quá lớn (>10.000 vé), bản Cloud tự động giữ 2.500 vé & 3.000 phiếu quỹ mới nhất để đồng bộ tức thì, không bao giờ bị đầy hay lỗi 1MB!
        if (forCloudSync) {
            var cloudBytes = root.toString().toByteArray(Charsets.UTF_8).size
            if (cloudBytes > MAX_CLOUD_PAYLOAD_BYTES) {
                root.put("aiMessages", JSONArray().apply {
                    aiMessages.takeLast(120).forEach { m ->
                        put(JSONObject().apply {
                            put("id", m.id)
                            put("isUser", m.isUser)
                            put("text", m.text.take(500))
                            put("actionNote", m.actionNote)
                            put("thoiGian", m.thoiGian)
                        })
                    }
                })
                val compactMemories = aiLongTermMemories.filter {
                    it.contains("Ghi chú Admin", ignoreCase = true) || it.contains("[NÉN KÝ ỨC]", ignoreCase = true)
                }.takeLast(300) + aiLongTermMemories.takeLast(200)
                root.put("aiLongTermMemories", JSONArray(compactMemories.distinct()))
                cloudBytes = root.toString().toByteArray(Charsets.UTF_8).size
            }
            if (cloudBytes > MAX_CLOUD_PAYLOAD_BYTES && (luots.size > 2500 || tcs.size > 3000)) {
                val recentLuots = luots.take(2500)
                val recentTcs = tcs.take(3000)
                root.put("luots", JSONArray().apply {
                    recentLuots.forEach { l ->
                        put(JSONObject().apply {
                            put("id", l.id)
                            put("khId", l.khId)
                            put("nvId", l.nvId)
                            put("dvIds", JSONArray(l.dvIds))
                            put("dkId", l.dkId)
                            put("dvNgoai", l.dvNgoai)
                            put("tgbd", l.tgbd)
                            put("tgkt", l.tgkt)
                            put("thu", l.thu)
                            put("daXacNhan", l.daXacNhan)
                            put("ngay", l.ngay)
                            if (l.hoaHongChot != null) put("hoaHongChot", l.hoaHongChot)
                            put("phieuChiHoaHongId", l.phieuChiHoaHongId)
                            put("phieuThuVeId", l.phieuThuVeId)
                            put("khTen", l.khTen)
                            put("khSdt", l.khSdt)
                            if (l.dvSoLuong.isNotEmpty()) {
                                put("dvSoLuong", JSONObject().apply {
                                    l.dvSoLuong.forEach { (k, v) -> put(k, v) }
                                })
                            }
                            if (l.henGioKetThucMs != null) put("henGioKetThucMs", l.henGioKetThucMs)
                            put("daCanhBao5Phut", l.daCanhBao5Phut)
                            put("daCanhBaoHetGio", l.daCanhBaoHetGio)
                            put("henGioDaHuy", l.henGioDaHuy)
                        })
                    }
                })
                root.put("tcs", JSONArray().apply {
                    recentTcs.forEach { tc ->
                        put(JSONObject().apply {
                            put("id", tc.id)
                            put("loai", tc.loai.name)
                            put("tien", tc.tien)
                            put("lyDo", tc.lyDo)
                            put("ngay", tc.ngay)
                        })
                    }
                })
            }
        }

        return root
    }

    fun getAccountChatKey(account: TaiKhoan? = currentUser): String {
        val acc = account ?: return "anonymous"
        val cleanId = acc.id.ifBlank { acc.username }.ifBlank { "admin_default" }.replace(Regex("[^a-zA-Z0-9_]"), "_")
        return "${currentTenantId}_$cleanId"
    }

    private fun getAccountVaultFile(accountKey: String): File {
        return File(appContext.filesDir, "gehihi_vault_${accountKey}.json")
    }

    /**
     * Nạp lịch sử chat cô lập cho tài khoản được chỉ định
     */
    fun loadChatForAccount(account: TaiKhoan?) {
        val caller = currentUser
        if (caller == null || !caller.isAdmin()) {
            aiMessages.clear()
            activeChatAccountKey = null
            return
        }
        if (account == null || !account.isAdmin()) {
            aiMessages.clear()
            activeChatAccountKey = null
            return
        }

        val key = getAccountChatKey(account)
        activeChatAccountKey = key

        // 1. Kiểm tra Cache RAM trước
        val cached = accountChatCache[key]
        if (cached != null) {
            aiMessages.clear()
            aiMessages.addAll(cached)
            return
        }

        // 2. Đọc từ File riêng hoặc SharedPreferences
        val file = getAccountVaultFile(key)
        val rawJson = runCatching {
            if (file.exists()) file.readText(Charsets.UTF_8) else null
        }.getOrNull() ?: prefs.getString("${KEY_GEHIHI_CHAT_ACCOUNT_PREFIX}$key", null)

        aiMessages.clear()
        if (!rawJson.isNullOrBlank()) {
            try {
                val obj = JSONObject(rawJson)
                obj.optJSONArray("aiMessages")?.let { arr ->
                    for (i in 0 until arr.length()) {
                        val o = arr.optJSONObject(i) ?: continue
                        val text = o.optString("text")
                        if (text.isNotBlank()) {
                            aiMessages.add(
                                AiChatMessage(
                                    id = o.optString("id").ifBlank { "msg_${shortId()}" },
                                    isUser = o.optBoolean("isUser", false),
                                    text = text,
                                    actionNote = o.optString("actionNote", ""),
                                    thoiGian = o.optString("thoiGian", ""),
                                    accountId = o.optString("accountId", account.id)
                                )
                            )
                        }
                    }
                }
                nenTinNhanAiCuonChieu()
            } catch (e: Exception) {
                Log.e(TAG, "Failed to parse account chat json for $key", e)
            }
        }

        // 3. Nếu tài khoản chưa có tin nhắn nào, tạo tin nhắn chào mừng cá nhân hóa
        if (aiMessages.isEmpty()) {
            val name = account.hoTen.ifBlank { "Admin" }
            aiMessages.add(
                AiChatMessage(
                    id = "welcome_${account.id.ifBlank { shortId() }}",
                    isUser = false,
                    text = "Xin chào $name! Tôi là gehihi — trợ lý AI FULL QUYỀN 100% của Khiếm Thị Việt.\n• Đoạn chat này là không gian riêng tư được mã hóa dành riêng cho tài khoản ${account.username}.\n• Mọi dữ liệu thao tác thêm/xóa đều được bảo vệ và xác nhận trước khi thực thi.",
                    actionNote = "gehihi Riêng Tư • Toàn Quyền Admin",
                    thoiGian = "${todayDateStr()} ${nowTimeStr()}",
                    accountId = account.id
                )
            )
            saveGehihiMemoryVault()
        }

        accountChatCache[key] = ArrayList(aiMessages)
    }

    fun setCurrentUserAndReloadChat(tk: TaiKhoan?) {
        pendingAiConfirmation = null
        val prevKey = activeChatAccountKey ?: getAccountChatKey(currentUser)
        if (currentUser != null && currentUser?.id != tk?.id && prevKey != "anonymous" && currentUser?.isAdmin() == true) {
            accountChatCache[prevKey] = ArrayList(aiMessages)
            saveGehihiMemoryVault()
        }
        currentUser = tk
        loadChatForAccount(tk)
    }

    fun switchChatAccount(newAccount: TaiKhoan?) {
        pendingAiConfirmation = null
        setCurrentUserAndReloadChat(newAccount)
    }

    internal fun migrateGehihiChatHistoryIfNeeded() {
        val alreadyMigrated = prefs.getBoolean(PREF_KEY_GEHIHI_MIGRATED, false)
        if (alreadyMigrated) return

        runCatching {
            val rawFromFile = if (memoryVaultFile.exists()) memoryVaultFile.readText(Charsets.UTF_8) else null
            val raw = rawFromFile?.takeIf { it.isNotBlank() } ?: prefs.getString(KEY_GEHIHI_MEMORY_JSON, null)
            if (!raw.isNullOrBlank()) {
                val vault = JSONObject(raw)
                val arr = vault.optJSONArray("aiMessages")
                if (arr != null && arr.length() > 0) {
                    val ownerAccount = taiKhoans.firstOrNull { it.id == "tk_admin" }
                        ?: taiKhoans.firstOrNull { it.quyen == VaiTro.OWNER }
                        ?: currentUser?.takeIf { it.isAdmin() }
                    if (ownerAccount != null) {
                        val ownerKey = getAccountChatKey(ownerAccount)
                        val ownerFile = getAccountVaultFile(ownerKey)
                        val migratedList = mutableListOf<AiChatMessage>()
                        for (i in 0 until arr.length()) {
                            val o = arr.optJSONObject(i) ?: continue
                            val text = o.optString("text")
                            if (text.isNotBlank()) {
                                migratedList.add(
                                    AiChatMessage(
                                        id = o.optString("id").ifBlank { "migrated_${shortId()}" },
                                        isUser = o.optBoolean("isUser", false),
                                        text = text,
                                        actionNote = o.optString("actionNote", ""),
                                        thoiGian = o.optString("thoiGian", ""),
                                        accountId = ownerAccount.id
                                    )
                                )
                            }
                        }
                        if (migratedList.isNotEmpty()) {
                            accountChatCache[ownerKey] = migratedList
                            val chatJson = JSONObject().apply {
                                put("accountKey", ownerKey)
                                put("updatedAt", "${todayDateStr()} ${nowTimeStr()}")
                                put("aiMessages", JSONArray().apply {
                                    migratedList.forEach { m ->
                                        put(JSONObject().apply {
                                            put("id", m.id)
                                            put("isUser", m.isUser)
                                            put("text", m.text)
                                            put("actionNote", m.actionNote)
                                            put("thoiGian", m.thoiGian)
                                            put("accountId", m.accountId)
                                        })
                                    }
                                })
                            }.toString()
                            prefs.edit().putString("${KEY_GEHIHI_CHAT_ACCOUNT_PREFIX}$ownerKey", chatJson).apply()
                            runCatching { ownerFile.writeText(chatJson, Charsets.UTF_8) }
                            if (currentUser?.id == ownerAccount.id) {
                                aiMessages.clear()
                                aiMessages.addAll(migratedList)
                            }
                        }
                    }
                }
            }
            prefs.edit().putBoolean(PREF_KEY_GEHIHI_MIGRATED, true).apply()
        }.onFailure { e ->
            Log.w(TAG, "Migration of legacy gehihi chat warning: ${e.message}")
        }
    }

    /**
     * Lưu riêng bộ nhớ vĩnh viễn của gehihi vào cả SharedPreferences VÀ file nội bộ gehihi_memory_vault.json
     * để đảm bảo khi thoát app hoặc nhiều tháng không vào thì bộ nhớ của gehihi không bao giờ bị mất.
     */
    fun saveGehihiMemoryVault() {
        try {
            val currentKey = activeChatAccountKey ?: getAccountChatKey(currentUser)
            if (currentKey != "anonymous" && currentUser?.isAdmin() == true) {
                // Cập nhật Cache RAM
                accountChatCache[currentKey] = ArrayList(aiMessages)

                // Lưu đoạn chat riêng của tài khoản
                val chatJson = JSONObject().apply {
                    put("accountKey", currentKey)
                    put("updatedAt", "${todayDateStr()} ${nowTimeStr()}")
                    put("aiMessages", JSONArray().apply {
                        aiMessages.takeLast(MAX_AI_MESSAGES_PER_ACCOUNT).forEach { m ->
                            put(JSONObject().apply {
                                put("id", m.id)
                                put("isUser", m.isUser)
                                put("text", m.text)
                                put("actionNote", m.actionNote)
                                put("thoiGian", m.thoiGian)
                                put("accountId", m.accountId.ifBlank { currentUser?.id.orEmpty() })
                            })
                        }
                    })
                }.toString()

                prefs.edit().putString("${KEY_GEHIHI_CHAT_ACCOUNT_PREFIX}$currentKey", chatJson).apply()
                runCatching { getAccountVaultFile(currentKey).writeText(chatJson, Charsets.UTF_8) }
            }

            // Lưu bộ nhớ sự kiện dài hạn chung của quán vào vault file
            val vault = JSONObject().apply {
                put("updatedAt", "${todayDateStr()} ${nowTimeStr()}")
                put("aiLongTermMemories", JSONArray().apply {
                    aiLongTermMemories.takeLast(MAX_LONG_TERM_MEMORIES).forEach { note ->
                        put(note)
                    }
                })
                put("aiMessages", JSONArray().apply {
                    aiMessages.takeLast(MAX_AI_MESSAGES_PER_ACCOUNT).forEach { m ->
                        put(JSONObject().apply {
                            put("id", m.id)
                            put("isUser", m.isUser)
                            put("text", m.text)
                            put("actionNote", m.actionNote)
                            put("thoiGian", m.thoiGian)
                            put("accountId", m.accountId.ifBlank { currentUser?.id.orEmpty() })
                        })
                    }
                })
            }
            val jsonStr = vault.toString()
            prefs.edit().putString(KEY_GEHIHI_MEMORY_JSON, jsonStr).apply()
            runCatching {
                memoryVaultFile.writeText(jsonStr, Charsets.UTF_8)
            }
        } catch (e: Exception) {
            Log.e(TAG, "Failed to save gehihi memory vault", e)
        }
    }

    private fun loadGehihiMemoryVault() {
        val rawFromFile = runCatching {
            if (memoryVaultFile.exists()) memoryVaultFile.readText(Charsets.UTF_8) else null
        }.getOrNull()
        val raw = rawFromFile?.takeIf { it.isNotBlank() } ?: prefs.getString(KEY_GEHIHI_MEMORY_JSON, null) ?: return
        try {
            val vault = JSONObject(raw)
            vault.optJSONArray("aiLongTermMemories")?.let { arr ->
                for (i in 0 until arr.length()) {
                    val note = arr.optString(i).trim()
                    if (note.isNotBlank() && !aiLongTermMemories.contains(note)) {
                        aiLongTermMemories.add(note)
                    }
                }
                nenBoNhoDaiHanCuonChieu()
            }
        } catch (e: Exception) {
            Log.e(TAG, "Failed to load gehihi memory vault", e)
        }
    }

    /**
     * Tự động lưu trữ danh sách bộ nhớ sang SQLite Room Database chạy nền (Local Cache)
     */
    fun persistToRoomDbAsync() {
        val tId = currentTenantId
        val curLuots = luots.toList()
        val curTcs = tcs.toList()
        val curKhs = khs.toList()
        val curNvs = nvs.toList()
        val curDvs = dvs.toList()
        val curGois = gois.toList()
        val curDks = dks.toList()
        val curTks = taiKhoans.toList()
        val curTenant = tenantInfo
        val curAllTenants = devAllTenants.toList()

        CoroutineScope(Dispatchers.IO).launch {
            try {
                val db = roomDb
                db.ticketDao().insertAll(curLuots.map { it.toEntity(tId) })
                db.cashbookDao().insertAll(curTcs.map { it.toEntity(tId) })
                db.customerDao().insertAll(curKhs.map { it.toEntity(tId) })
                db.staffDao().insertAll(curNvs.map { it.toEntity(tId) })
                db.serviceDao().insertAll(curDvs.map { it.toEntity(tId) })
                db.packageDao().insertAll(curGois.map { it.toEntity(tId) })
                db.packageSubDao().insertAll(curDks.map { it.toEntity(tId) })
                db.accountDao().insertAll(curTks.map { it.toEntity(tId) })
                curTenant?.let { db.tenantDao().insertOrUpdate(it.toEntity()) }
                if (curAllTenants.isNotEmpty()) {
                    db.tenantDao().insertAll(curAllTenants.map { it.toEntity() })
                }
            } catch (e: Exception) {
                Log.w(TAG, "Room DB persist background warning: ${e.message}")
            }
        }
    }

    // -------------------------------------------------------------------------
    // ROOM SQLITE BIDIRECTIONAL LOCAL CACHE RESTORATION
    // -------------------------------------------------------------------------

    private data class RoomCachedSnapshot(
        val accounts: List<TaiKhoan>,
        val staff: List<NV>,
        val services: List<DV>,
        val packages: List<Goi>,
        val customers: List<KH>,
        val subscriptions: List<DK>,
        val tickets: List<Luot>,
        val cashbook: List<TC>,
        val currentTenant: TenantInfo?,
        val allTenants: List<TenantInfo>
    )

    private suspend fun fetchRoomCacheData(tenantId: String): RoomCachedSnapshot? {
        return try {
            val db = roomDb
            val accounts = db.accountDao().getAllByTenantSync(tenantId).map { it.toDomain() }
            if (accounts.isEmpty()) return null
            val staff = db.staffDao().getAllByTenantSync(tenantId).map { it.toDomain() }
            val services = db.serviceDao().getAllByTenantSync(tenantId).map { it.toDomain() }
            val packages = db.packageDao().getAllByTenantSync(tenantId).map { it.toDomain() }
            val customers = db.customerDao().getAllByTenantSync(tenantId).map { it.toDomain() }
            val subscriptions = db.packageSubDao().getAllByTenantSync(tenantId).map { it.toDomain() }
            val tickets = db.ticketDao().getAllByTenantSync(tenantId).map { it.toDomain() }
            val cashbook = db.cashbookDao().getAllByTenantSync(tenantId).map { it.toDomain() }
            val currentTenant = db.tenantDao().getTenantByIdSync(tenantId)?.toDomain()
            val allTenants = db.tenantDao().getAllTenantsSync().map { it.toDomain() }

            RoomCachedSnapshot(
                accounts = accounts,
                staff = staff,
                services = services,
                packages = packages,
                customers = customers,
                subscriptions = subscriptions,
                tickets = tickets,
                cashbook = cashbook,
                currentTenant = currentTenant,
                allTenants = allTenants
            )
        } catch (e: Exception) {
            Log.e(TAG, "Lỗi đọc bộ nhớ Room SQLite cache: ${e.message}", e)
            null
        }
    }

    private fun applyRoomCachedSnapshot(data: RoomCachedSnapshot) {
        taiKhoans.clear(); taiKhoans.addAll(data.accounts)
        nvs.clear(); nvs.addAll(data.staff)
        dvs.clear(); dvs.addAll(data.services)
        gois.clear(); gois.addAll(data.packages)
        khs.clear(); khs.addAll(data.customers)
        dks.clear(); dks.addAll(data.subscriptions)
        luots.clear(); luots.addAll(data.tickets)
        tcs.clear(); tcs.addAll(data.cashbook)
        data.currentTenant?.let {
            tenantInfo = it
            isTenantLocked = it.isEffectiveLocked
            tenantLockReason = it.lockedReason
            tenantLockQrUrl = it.qrPaymentUrl
        }
        if (data.allTenants.isNotEmpty()) {
            devAllTenants.clear()
            devAllTenants.addAll(data.allTenants)
        }
    }

    /**
     * Nạp dữ liệu từ SQLite Room Database thông qua 9 mappers toDomain() khi bộ nhớ chính bị trống.
     * Biến Room SQLite thành cache 2 chiều thực thụ (Bidirectional Local Cache).
     * @return true nếu khôi phục thành công từ Room DB, false nếu Room DB cũng trống.
     */
    fun loadFromRoomDbIfEmpty(): Boolean {
        if (taiKhoans.isNotEmpty()) return false
        val snapshot = runBlocking(Dispatchers.IO) {
            fetchRoomCacheData(currentTenantId)
        } ?: return false

        applyRoomCachedSnapshot(snapshot)
        Log.i(TAG, "Đã khôi phục thành công từ Room SQLite: ${snapshot.accounts.size} TK, ${snapshot.tickets.size} vé, ${snapshot.services.size} DV")
        return true
    }

    /**
     * Chủ động nạp lại toàn bộ dữ liệu từ Room SQLite cache cho tenant được chỉ định (bất đồng bộ).
     */
    fun restoreFromRoomDbAsync(
        tenantId: String = currentTenantId,
        onComplete: (Boolean, String) -> Unit = { _, _ -> }
    ) {
        CoroutineScope(Dispatchers.IO).launch {
            val snapshot = fetchRoomCacheData(tenantId)
            withContext(Dispatchers.Main) {
                if (snapshot != null && snapshot.accounts.isNotEmpty()) {
                    applyRoomCachedSnapshot(snapshot)
                    saveToPrefs()
                    onComplete(true, "Đã khôi phục ${snapshot.tickets.size} vé và ${snapshot.accounts.size} tài khoản từ Room SQLite.")
                } else {
                    onComplete(false, "Không tìm thấy dữ liệu bộ nhớ Room SQLite cho cơ sở $tenantId.")
                }
            }
        }
    }

    /**
     * Đồng bộ Granular vé trực tiếp lên Firestore subcollection /tenants/{tenantId}/tickets/{id}
     */
    fun syncTicketToGranularCloud(ticket: Luot) {
        val db = firestoreDb ?: return
        val tId = currentTenantId
        val data = hashMapOf<String, Any?>(
            "id" to ticket.id,
            "tenantId" to tId,
            "khId" to ticket.khId,
            "nvId" to ticket.nvId,
            "dvIds" to ticket.dvIds,
            "dkId" to ticket.dkId,
            "tgbd" to ticket.tgbd,
            "tgkt" to ticket.tgkt,
            "thu" to ticket.thu,
            "daXacNhan" to ticket.daXacNhan,
            "ngay" to ticket.ngay,
            "dvNgoai" to ticket.dvNgoai,
            "hoaHongChot" to (ticket.hoaHongChot ?: 0L),
            "khTen" to ticket.khTen,
            "khSdt" to ticket.khSdt,
            "dvSoLuong" to ticket.dvSoLuong,
            "henGioKetThucMs" to ticket.henGioKetThucMs,
            "daCanhBao5Phut" to ticket.daCanhBao5Phut,
            "daCanhBaoHetGio" to ticket.daCanhBaoHetGio,
            "henGioDaHuy" to ticket.henGioDaHuy,
            "updatedAt" to FieldValue.serverTimestamp()
        )
        db.collection("tenants").document(tId).collection("tickets").document(ticket.id)
            .set(data)
            .addOnFailureListener { e ->
                Log.w(TAG, "Granular ticket sync offline warning: ${e.message}")
            }
    }

    /**
     * Đồng bộ Granular phiếu thu chi trực tiếp lên /tenants/{tenantId}/cashbook/{id}
     */
    fun syncCashbookToGranularCloud(tc: TC) {
        val db = firestoreDb ?: return
        val tId = currentTenantId
        val data = mapOf(
            "id" to tc.id,
            "tenantId" to tId,
            "loai" to tc.loai.name,
            "tien" to tc.tien,
            "lyDo" to tc.lyDo,
            "ngay" to tc.ngay,
            "updatedAt" to FieldValue.serverTimestamp()
        )
        db.collection("tenants").document(tId).collection("cashbook").document(tc.id)
            .set(data)
            .addOnFailureListener { e ->
                Log.w(TAG, "Granular cashbook sync offline warning: ${e.message}")
            }
    }

    fun purgeMockDataForCustomTenants() {
        if (currentTenantId != DEFAULT_TENANT_ID) {
            luots.removeAll { it.id in SEED_SAMPLE_IDS }
            khs.removeAll { it.id in SEED_SAMPLE_IDS }
            nvs.removeAll { it.id in SEED_SAMPLE_IDS }
            tcs.removeAll { it.id in SEED_SAMPLE_IDS }
            dks.removeAll { it.id in SEED_SAMPLE_IDS }
            dvs.removeAll { it.id in SEED_SAMPLE_SERVICE_IDS || it.id.startsWith("dv_0") }
            gois.removeAll { it.id in SEED_SAMPLE_PACKAGE_IDS || it.id.startsWith("goi_0") }
            taiKhoans.removeAll { it.id in SEED_SAMPLE_IDS || it.id == "tk_admin" || it.username == DEFAULT_ADMIN_PHONE }
        }
    }

    fun saveToPrefs() {
        purgeMockDataForCustomTenants()
        val root = buildBackupJsonObject()
        val jsonStr = root.toString()
        val editor = prefs.edit()
        if (currentTenantId == DEFAULT_TENANT_ID) {
            editor.putString(KEY_DATA_JSON, jsonStr)
        }
        editor.putString("${KEY_DATA_JSON}_$currentTenantId", jsonStr)
            .putString(KEY_ACTIVE_TENANT_ID, currentTenantId)
            .apply()
        saveGehihiMemoryVault()
        persistToRoomDbAsync()
        if (!isApplyingCloudSnapshot) {
            pushToCloudWorkspace(jsonStr)
            maybeAutoBackupToServer()
        }
    }

    private fun clearAllDataInMemory() {
        luots.clear()
        khs.clear()
        nvs.clear()
        dvs.clear()
        gois.clear()
        tcs.clear()
        dks.clear()
        deletedIds.clear()
        taiKhoans.clear()
    }

    private fun loadFromPrefs() {
        val tId = activeTenantOverride ?: prefs.getString(KEY_ACTIVE_TENANT_ID, null) ?: DEFAULT_TENANT_ID
        val raw = if (tId == DEFAULT_TENANT_ID) {
            prefs.getString("${KEY_DATA_JSON}_$tId", null) ?: prefs.getString(KEY_DATA_JSON, null)
        } else {
            prefs.getString("${KEY_DATA_JSON}_$tId", null)
        }
        if (raw.isNullOrBlank()) {
            if (tId != DEFAULT_TENANT_ID) {
                clearAllDataInMemory()
            }
            return
        }
        parseDataFromJson(raw)
        purgeMockDataForCustomTenants()
    }

    private fun parseDvSoLuongFromJson(obj: JSONObject?): Map<String, Double> {
        if (obj == null) return emptyMap()
        val result = linkedMapOf<String, Double>()
        val keys = obj.keys()
        while (keys.hasNext()) {
            val k = keys.next()
            val v = obj.optDouble(k, 1.0)
            if (k.isNotBlank() && !v.isNaN()) {
                result[k] = (kotlin.math.round(v * 2.0) / 2.0).coerceAtLeast(0.5)
            }
        }
        return result
    }

    fun parseDataFromJson(raw: String) {
        try {
            val root = JSONObject(raw)
            deletedIds.clear()
            root.optJSONArray("deletedIds")?.let { dArr ->
                for (i in 0 until dArr.length()) {
                    val dId = dArr.optString(i).trim()
                    if (dId.isNotBlank() && !deletedIds.contains(dId)) deletedIds.add(dId)
                }
            }

            taiKhoans.clear()
            root.optJSONArray("taiKhoans")?.let { arr ->
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    val perms = mutableSetOf<QuyenHan>()
                    o.optJSONArray("cacQuyenDuocCap")?.let { pArr ->
                        for (j in 0 until pArr.length()) {
                            runCatching { QuyenHan.valueOf(pArr.getString(j)) }.getOrNull()?.let { perms.add(it) }
                        }
                    }
                    val hoTenRaw = o.optString("hoTen")
                    val cleanHoTen = hoTenRaw.ifBlank { "Chủ Spa" }
                    taiKhoans.add(
                        TaiKhoan(
                            id = o.optString("id"),
                            username = o.optString("username"),
                            matKhauHash = o.optString("matKhauHash"),
                            quyen = runCatching { VaiTro.valueOf(o.optString("quyen")) }.getOrDefault(VaiTro.STAFF),
                            nvId = o.optString("nvId"),
                            hoTen = cleanHoTen,
                            cacQuyenDuocCap = perms,
                            matKhauHienThi = o.optString("matKhauHienThi", ""),
                            email = o.optString("email", "")
                        )
                    )
                }
            }

            nvs.clear()
            root.optJSONArray("nvs")?.let { arr ->
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    nvs.add(
                        NV(
                            id = o.optString("id"),
                            ten = o.optString("ten"),
                            gt = o.optString("gt"),
                            sdt = o.optString("sdt"),
                            gc = o.optString("gc")
                        )
                    )
                }
            }

            dvs.clear()
            root.optJSONArray("dvs")?.let { arr ->
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    val ck = if (o.has("chietKhauVnd")) o.optLong("chietKhauVnd", 0L) else o.optLong("ck", 0L)
                    val giaVal = o.optLong("gia", 0L)
                    val giamGiaVal = o.optLong("giamGiaVnd", 0L).coerceIn(0L, giaVal.coerceAtLeast(0L))
                    dvs.add(
                        DV(
                            id = o.opt("id")?.toString().orEmpty(),
                            ten = o.optString("ten"),
                            phut = o.optInt("phut", 60),
                            gia = giaVal,
                            moTa = o.optString("moTa"),
                            chietKhauVnd = ck,
                            giamGiaVnd = giamGiaVal,
                            khuyenMaiMoTa = o.optString("khuyenMaiMoTa", "")
                        )
                    )
                }
            }

            gois.clear()
            root.optJSONArray("gois")?.let { arr ->
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    val ids = mutableListOf<String>()
                    val rawDvIds = o.opt("dvIds")
                    when (rawDvIds) {
                        is JSONArray -> {
                            for (j in 0 until rawDvIds.length()) ids.add(rawDvIds.opt(j)?.toString().orEmpty())
                        }
                        is String -> {
                            rawDvIds.split(",").map { it.trim() }.filter { it.isNotBlank() }.forEach { ids.add(it) }
                        }
                    }
                    gois.add(
                        Goi(
                            id = o.opt("id")?.toString().orEmpty(),
                            ten = o.optString("ten"),
                            dvIds = ids,
                            soBuoi = o.optInt("soBuoi", 1),
                            gia = o.optLong("gia", 0L),
                            chiTietLuot = o.optString("chiTietLuot", ""),
                            dvTangKem = o.optString("dvTangKem", "")
                        )
                    )
                }
            }

            khs.clear()
            root.optJSONArray("khs")?.let { arr ->
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    khs.add(KH(id = o.opt("id")?.toString().orEmpty(), ten = o.optString("ten"), sdt = o.optString("sdt")))
                }
            }

            dks.clear()
            root.optJSONArray("dks")?.let { arr ->
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    dks.add(
                        DK(
                            id = o.opt("id")?.toString().orEmpty(),
                            khId = o.opt("khId")?.toString().orEmpty(),
                            goiId = o.opt("goiId")?.toString().orEmpty(),
                            ngay = o.optString("ngay"),
                            daDung = o.optBoolean("daDung", false),
                            luotDaDung = o.optInt("luotDaDung", 0)
                        )
                    )
                }
            }

            luots.clear()
            root.optJSONArray("luots")?.let { arr ->
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    val ids = mutableListOf<String>()
                    o.optJSONArray("dvIds")?.let { dArr ->
                        for (j in 0 until dArr.length()) ids.add(dArr.opt(j)?.toString().orEmpty())
                    }
                    val hoaHongChotVal = if (o.has("hoaHongChot") && !o.isNull("hoaHongChot")) {
                        o.optLong("hoaHongChot", 0L)
                    } else null
                    val henGioKetThucMsVal = if (o.has("henGioKetThucMs") && !o.isNull("henGioKetThucMs")) {
                        o.optLong("henGioKetThucMs")
                    } else null
                    luots.add(
                        Luot(
                            id = o.opt("id")?.toString().orEmpty(),
                            khId = o.opt("khId")?.toString().orEmpty(),
                            nvId = o.opt("nvId")?.toString().orEmpty(),
                            dvIds = ids,
                            dkId = o.opt("dkId")?.toString().orEmpty(),
                            dvNgoai = o.optString("dvNgoai", ""),
                            tgbd = o.optString("tgbd"),
                            tgkt = o.optString("tgkt"),
                            thu = o.optLong("thu", 0L),
                            daXacNhan = o.optBoolean("daXacNhan", false),
                            ngay = o.optString("ngay", todayDateStr()),
                            hoaHongChot = hoaHongChotVal,
                            phieuChiHoaHongId = o.optString("phieuChiHoaHongId", ""),
                            phieuThuVeId = o.optString("phieuThuVeId", ""),
                            khTen = o.optString("khTen", ""),
                            khSdt = o.optString("khSdt", ""),
                            dvSoLuong = parseDvSoLuongFromJson(o.optJSONObject("dvSoLuong")),
                            henGioKetThucMs = henGioKetThucMsVal,
                            daCanhBao5Phut = o.optBoolean("daCanhBao5Phut", false),
                            daCanhBaoHetGio = o.optBoolean("daCanhBaoHetGio", false),
                            henGioDaHuy = o.optBoolean("henGioDaHuy", false)
                        )
                    )
                }
            }

            tcs.clear()
            root.optJSONArray("tcs")?.let { arr ->
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    tcs.add(
                        TC(
                            id = o.opt("id")?.toString().orEmpty(),
                            loai = runCatching { LoaiTC.valueOf(o.optString("loai")) }.getOrDefault(LoaiTC.THU),
                            tien = o.optLong("tien", 0L),
                            lyDo = o.optString("lyDo"),
                            ngay = o.optString("ngay", todayDateStr())
                        )
                    )
                }
            }

            root.optJSONArray("aiLongTermMemories")?.let { arr ->
                aiLongTermMemories.clear()
                for (i in 0 until arr.length()) {
                    val note = arr.optString(i).trim()
                    if (note.isNotBlank()) aiLongTermMemories.add(note)
                }
            }

            root.optJSONArray("aiMessages")?.let { arr ->
                aiMessages.clear()
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    aiMessages.add(
                        AiChatMessage(
                            id = o.optString("id").ifBlank { "msg_${shortId()}" },
                            isUser = o.optBoolean("isUser", false),
                            text = o.optString("text"),
                            actionNote = o.optString("actionNote", ""),
                            thoiGian = o.optString("thoiGian", "")
                        )
                    )
                }
            }
        } catch (_: Exception) {
        }
    }

    private fun seedDefaultData() {
        val today = todayDateStr()
        // Tài khoản Admin gốc mặc định: SĐT 0397772963, mật khẩu 247208
        taiKhoans.add(
            TaiKhoan(
                id = "tk_admin",
                username = DEFAULT_ADMIN_PHONE,
                matKhauHash = hashPassword(DEFAULT_ADMIN_PASS),
                quyen = VaiTro.OWNER,
                nvId = "",
                hoTen = "Admin Quản trị",
                cacQuyenDuocCap = QuyenHan.entries.toSet(),
                matKhauHienThi = DEFAULT_ADMIN_PASS
            )
        )

        val nv1 = NV("nv_01", "Nguyễn Văn Minh", "Nam", "0912345678", "Bấm huyệt cổ vai gáy")
        val nv2 = NV("nv_02", "Trần Thị Lan", "Nữ", "0987654321", "Trị liệu & xông hơi thảo dược")
        val nv3 = NV("nv_03", "Lê Hoàng Nam", "Nam", "0933445566", "Cạo gió giác hơi & phục hồi")
        nvs.addAll(listOf(nv1, nv2, nv3))

        taiKhoans.addAll(
            listOf(
                TaiKhoan("tk_nv1", nv1.sdt, hashPassword("123456"), VaiTro.STAFF, nv1.id, nv1.ten, emptySet(), "123456"),
                TaiKhoan("tk_nv2", nv2.sdt, hashPassword("123456"), VaiTro.STAFF, nv2.id, nv2.ten, emptySet(), "123456"),
                TaiKhoan("tk_nv3", nv3.sdt, hashPassword("123456"), VaiTro.STAFF, nv3.id, nv3.ten, emptySet(), "123456")
            )
        )

        // Nạp sẵn 10 dịch vụ và 3 gói liệu trình từ file menu_mới_nhất_2.json
        val menuDvs = danhSachDichVuMenuMoiNhat2()
        val menuGois = danhSachGoiMenuMoiNhat2()
        dvs.addAll(menuDvs)
        gois.addAll(menuGois)

        val kh1 = KH("kh_01", "Anh Tuấn", "0904112233")
        val kh2 = KH("kh_02", "Chị Hương", "0978998877")
        val kh3 = KH("kh_03", "Bác Hùng", "0915667788")
        khs.addAll(listOf(kh1, kh2, kh3))

        val dk1 = DK("dk_01", kh1.id, "676003166753527", today, daDung = false, luotDaDung = 3)
        val dk2 = DK("dk_02", kh2.id, "676158327672947", today, daDung = false, luotDaDung = 2)
        dks.addAll(listOf(dk1, dk2))

        luots.addAll(
            listOf(
                Luot("ve_01", kh1.id, nv1.id, listOf("379695801677810"), dkId = dk1.id, tgbd = "10:15", tgkt = "", thu = 0L, daXacNhan = false, ngay = today),
                Luot("ve_02", kh3.id, nv2.id, listOf("380937271360462"), dkId = "", tgbd = "09:00", tgkt = "10:30", thu = 220_000L, daXacNhan = false, ngay = today),
                Luot("ve_03", kh2.id, nv1.id, listOf("381921712080763"), dkId = "", tgbd = "08:00", tgkt = "09:00", thu = 250_000L, daXacNhan = true, ngay = today),
                Luot("ve_04", kh1.id, nv3.id, listOf("379695801677810"), dkId = dk1.id, tgbd = "14:00", tgkt = "15:00", thu = 0L, daXacNhan = true, ngay = today)
            )
        )

        tcs.addAll(
            listOf(
                TC("tc_01", LoaiTC.THU, 1_600_000L, "Mua Liệu trình 10 vé trị liệu 60 phút - KH ${kh1.ten} (${kh1.sdt})", today),
                TC("tc_02", LoaiTC.CHI, 70_000L, "Chiết khấu DV lẻ — NV ${nv1.ten} (Khách ${kh2.ten})", today),
                TC("tc_03", LoaiTC.CHI, 70_000L, "Chiết khấu DV trong gói liệu trình — NV ${nv3.ten} (Khách ${kh1.ten})", today),
                TC("tc_04", LoaiTC.CHI, 120_000L, "Mua thảo dược xông hơi & khăn ấm", today)
            )
        )
    }

    private fun shortId(): String = UUID.randomUUID().toString().replace("-", "").take(6)

    // =========================================================================
    // DEVELOPER CONSOLE & MULTI-TENANT BACKEND MANAGEMENT
    // =========================================================================

    /**
     * Tải tất cả documents từ collection `tenants` trên Firestore, parse thành `TenantInfo` và nạp vào `devAllTenants`.
     * Nếu collection chưa có gì, tự động tạo document mặc định cho DEFAULT_TENANT_ID.
     */
    fun fetchDevAllTenants(onComplete: (Boolean, String) -> Unit = { _, _ -> }) {
        val db = firestoreDb ?: run {
            onComplete(false, "Chưa kết nối Firebase")
            return
        }
        isDevTenantsLoading = true
        devStatusMessage = "Đang tải danh sách cơ sở..."

        db.collection("tenants")
            .get()
            .addOnSuccessListener { querySnapshot ->
                isDevTenantsLoading = false
                if (querySnapshot.isEmpty) {
                    val defaultExpires = System.currentTimeMillis() + 365L * 86_400_000L
                    val defaultTenant = TenantInfo(
                        tenantId = DEFAULT_TENANT_ID,
                        shopName = "Khiếm Thị Việt",
                        status = "ACTIVE",
                        isLocked = false,
                        lockedReason = "",
                        subscriptionExpiresAt = defaultExpires,
                        planId = "PLAN_PRO",
                        ownerPhone = "0968608795",
                        ownerEmail = "admin@khiemthiviet.vn",
                        qrPaymentUrl = "",
                        accountsCount = taiKhoans.size,
                        ticketsCount = luots.size,
                        customersCount = khs.size,
                        createdAt = todayDateStr()
                    )
                    val initData = mapOf(
                        "tenantId" to defaultTenant.tenantId,
                        "shopName" to defaultTenant.shopName,
                        "status" to defaultTenant.status,
                        "isLocked" to defaultTenant.isLocked,
                        "lockedReason" to defaultTenant.lockedReason,
                        "subscriptionExpiresAt" to defaultTenant.subscriptionExpiresAt,
                        "planId" to defaultTenant.planId,
                        "ownerPhone" to defaultTenant.ownerPhone,
                        "ownerEmail" to defaultTenant.ownerEmail,
                        "qrPaymentUrl" to "",
                        "lockDetails.qrPaymentUrl" to "",
                        "accountsCount" to defaultTenant.accountsCount,
                        "ticketsCount" to defaultTenant.ticketsCount,
                        "customersCount" to defaultTenant.customersCount,
                        "createdAt" to defaultTenant.createdAt,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                    db.collection("tenants").document(DEFAULT_TENANT_ID).set(initData)
                        .addOnSuccessListener {
                            devAllTenants.clear()
                            devAllTenants.add(defaultTenant)
                            devStatusMessage = "Đã khởi tạo cơ sở mặc định"
                            onComplete(true, "Đã khởi tạo cơ sở mặc định")
                        }
                        .addOnFailureListener { e ->
                            devStatusMessage = "Lỗi khởi tạo: ${e.localizedMessage}"
                            onComplete(false, e.localizedMessage ?: "Lỗi khởi tạo")
                        }
                } else {
                    devAllTenants.clear()
                    for (doc in querySnapshot.documents) {
                        val t = TenantInfo(
                            tenantId = doc.id,
                            shopName = doc.getString("shopName") ?: doc.id,
                            status = doc.getString("status") ?: "ACTIVE",
                            isLocked = doc.getBoolean("isLocked") ?: false,
                            lockedReason = doc.getString("lockedReason") ?: "",
                            subscriptionExpiresAt = doc.getLong("subscriptionExpiresAt") ?: 0L,
                            planId = doc.getString("planId") ?: "PLAN_FREE",
                            ownerPhone = doc.getString("ownerPhone") ?: "",
                            ownerEmail = doc.getString("ownerEmail") ?: "",
                            qrPaymentUrl = doc.getString("qrPaymentUrl") ?: doc.getString("lockDetails.qrPaymentUrl") ?: "",
                            accountsCount = doc.getLong("accountsCount")?.toInt() ?: 0,
                            ticketsCount = doc.getLong("ticketsCount")?.toInt() ?: 0,
                            customersCount = doc.getLong("customersCount")?.toInt() ?: 0,
                            createdAt = doc.getString("createdAt") ?: ""
                        )
                        devAllTenants.add(t)
                    }
                    devStatusMessage = "Đã tải ${devAllTenants.size} cơ sở"
                    onComplete(true, "Thành công")
                }
            }
            .addOnFailureListener { e ->
                isDevTenantsLoading = false
                devStatusMessage = "Lỗi tải cơ sở: ${e.localizedMessage}"
                onComplete(false, e.localizedMessage ?: "Lỗi kết nối")
            }
    }

    /**
     * Khóa hoặc mở khóa một cơ sở (Tenant Kill-Switch).
     */
    fun devToggleLockTenant(
        tenantId: String,
        lock: Boolean,
        reason: String = "",
        qrUrl: String = "",
        onDone: (Boolean, String) -> Unit = { _, _ -> }
    ) {
        val db = firestoreDb ?: run {
            onDone(false, "Chưa kết nối Firebase")
            return
        }
        val newStatus = if (lock) "LOCKED_EXPIRED" else "ACTIVE"
        val updates = mapOf(
            "isLocked" to lock,
            "status" to newStatus,
            "lockedReason" to reason,
            "lockDetails.qrPaymentUrl" to qrUrl,
            "qrPaymentUrl" to qrUrl,
            "updatedAt" to FieldValue.serverTimestamp()
        )
        db.collection("tenants").document(tenantId)
            .update(updates)
            .addOnSuccessListener {
                val index = devAllTenants.indexOfFirst { it.tenantId == tenantId }
                if (index != -1) {
                    val old = devAllTenants[index]
                    devAllTenants[index] = old.copy(
                        isLocked = lock,
                        status = newStatus,
                        lockedReason = reason,
                        qrPaymentUrl = qrUrl
                    )
                }
                if (currentTenantId == tenantId) {
                    isTenantLocked = lock
                    tenantLockReason = if (lock) reason.ifBlank { "Tài khoản đã bị tạm khóa. Vui lòng liên hệ hỗ trợ." } else ""
                    tenantLockQrUrl = qrUrl
                }
                onDone(true, if (lock) "Đã khóa cơ sở $tenantId" else "Đã mở khóa cơ sở $tenantId")
            }
            .addOnFailureListener { e ->
                onDone(false, e.localizedMessage ?: "Lỗi cập nhật trạng thái khóa")
            }
    }

    /**
     * Gia hạn thuê bao gói cho cơ sở.
     */
    fun devExtendSubscription(
        tenantId: String,
        addDays: Int,
        onDone: (Boolean, String) -> Unit = { _, _ -> }
    ) {
        val db = firestoreDb ?: run {
            onDone(false, "Chưa kết nối Firebase")
            return
        }
        val currentTenant = devAllTenants.firstOrNull { it.tenantId == tenantId }
        val baseTime = maxOf(System.currentTimeMillis(), currentTenant?.subscriptionExpiresAt ?: 0L)
        val newExpiresAt = baseTime + addDays * 86_400_000L

        val updates = mapOf(
            "subscriptionExpiresAt" to newExpiresAt,
            "updatedAt" to FieldValue.serverTimestamp()
        )
        db.collection("tenants").document(tenantId)
            .update(updates)
            .addOnSuccessListener {
                val index = devAllTenants.indexOfFirst { it.tenantId == tenantId }
                if (index != -1) {
                    val old = devAllTenants[index]
                    devAllTenants[index] = old.copy(subscriptionExpiresAt = newExpiresAt)
                }
                onDone(true, "Đã gia hạn thêm $addDays ngày cho cơ sở $tenantId")
            }
            .addOnFailureListener { e ->
                onDone(false, e.localizedMessage ?: "Lỗi gia hạn gói")
            }
    }

    /**
     * Thay đổi gói dịch vụ cước của cơ sở.
     */
    fun devChangeTenantPlan(
        tenantId: String,
        newPlanId: String,
        onDone: (Boolean, String) -> Unit = { _, _ -> }
    ) {
        val db = firestoreDb ?: run {
            onDone(false, "Chưa kết nối Firebase")
            return
        }
        val updates = mapOf(
            "planId" to newPlanId,
            "updatedAt" to FieldValue.serverTimestamp()
        )
        db.collection("tenants").document(tenantId)
            .update(updates)
            .addOnSuccessListener {
                val index = devAllTenants.indexOfFirst { it.tenantId == tenantId }
                if (index != -1) {
                    val old = devAllTenants[index]
                    devAllTenants[index] = old.copy(planId = newPlanId)
                }
                onDone(true, "Đã đổi gói cước thành $newPlanId cho cơ sở $tenantId")
            }
            .addOnFailureListener { e ->
                onDone(false, e.localizedMessage ?: "Lỗi cập nhật gói cước")
            }
    }

    /**
     * Tạo document cơ sở mới trên Firestore.
     */
    fun devCreateNewTenant(
        tenantId: String,
        shopName: String,
        ownerPhone: String,
        planId: String,
        trialDays: Int,
        onDone: (Boolean, String) -> Unit = { _, _ -> }
    ) {
        val cleanId = tenantId.trim().lowercase().replace(" ", "_")
        if (cleanId.isBlank()) {
            onDone(false, "Mã cơ sở (Tenant ID) không được để trống")
            return
        }
        val expiresAt = System.currentTimeMillis() + trialDays * 86_400_000L
        val newTenant = TenantInfo(
            tenantId = cleanId,
            shopName = shopName.take(200).ifBlank { "Cơ sở $cleanId" },
            status = "ACTIVE",
            isLocked = false,
            lockedReason = "",
            subscriptionExpiresAt = expiresAt,
            planId = planId.ifBlank { "PLAN_FREE" },
            ownerPhone = ownerPhone.trim(),
            ownerEmail = "",
            qrPaymentUrl = "",
            accountsCount = 0,
            ticketsCount = 0,
            customersCount = 0,
            createdAt = todayDateStr()
        )

        // Khởi tạo dataset rỗng 100% cho tenant mới trong SharedPreferences
        val emptyPayload = JSONObject().apply {
            put("taiKhoans", JSONArray())
            put("nvs", JSONArray())
            put("dvs", JSONArray())
            put("gois", JSONArray())
            put("khs", JSONArray())
            put("dks", JSONArray())
            put("luots", JSONArray())
            put("tcs", JSONArray())
            put("deletedIds", JSONArray())
        }.toString()
        prefs.edit().putString("${KEY_DATA_JSON}_$cleanId", emptyPayload).apply()

        val existingIndex = devAllTenants.indexOfFirst { it.tenantId == cleanId }
        if (existingIndex >= 0) {
            devAllTenants[existingIndex] = newTenant
        } else {
            devAllTenants.add(newTenant)
        }

        val db = firestoreDb ?: run {
            onDone(true, "Đã tạo thành công cơ sở ${newTenant.shopName} ($cleanId)")
            return
        }

        val data = mapOf(
            "tenantId" to newTenant.tenantId,
            "shopName" to newTenant.shopName,
            "status" to newTenant.status,
            "isLocked" to newTenant.isLocked,
            "lockedReason" to newTenant.lockedReason,
            "subscriptionExpiresAt" to newTenant.subscriptionExpiresAt,
            "planId" to newTenant.planId,
            "ownerPhone" to newTenant.ownerPhone,
            "ownerEmail" to newTenant.ownerEmail,
            "qrPaymentUrl" to "",
            "accountsCount" to 0,
            "ticketsCount" to 0,
            "customersCount" to 0,
            "createdAt" to newTenant.createdAt,
            "updatedAt" to FieldValue.serverTimestamp()
        )
        db.collection("tenants").document(cleanId)
            .set(data)
            .addOnSuccessListener {
                onDone(true, "Đã tạo thành công cơ sở ${newTenant.shopName} ($cleanId)")
            }
            .addOnFailureListener { e ->
                onDone(false, e.localizedMessage ?: "Lỗi tạo cơ sở mới")
            }
    }

    /**
     * Chuyển đổi ngữ cảnh cơ sở (Tenant Context) đang quan sát/điều hành cho Developer.
     */
    fun devSwitchTenantContext(tenantId: String?) {
        saveToPrefs()
        activeTenantOverride = tenantId?.takeIf { it.isNotBlank() }
        loadFromPrefs()
        startTenantStatusListener()
    }

    companion object {
        private const val TAG = "SpaStoreGehihi"
        const val DEFAULT_TENANT_ID = "khiem_thi_viet"
        const val PREFS_NAME = "tamquat_fresh_v2"
        const val KEY_DATA_JSON = "data_json"
        const val KEY_ACTIVE_TENANT_ID = "active_tenant_id"
        const val KEY_DELETED_TENANT_IDS = "deleted_tenant_ids_v1"
        const val KEY_CUSTOM_PORTAL_URL = "custom_portal_base_url"
        const val PRIMARY_PORTAL_BASE_URL = "https://hoangdev08.id.vn"
        const val FALLBACK_PORTAL_BASE_URL = "https://khienthiviet.onrender.com"
        const val KEY_FONT_SCALE_MODE = "accessibility_font_scale_mode"
        const val KEY_CONTRAST_THEME_MODE = "accessibility_contrast_theme_mode"
        const val KEY_AUDIO_HAPTIC_ENABLED = "accessibility_audio_haptic_enabled"
        const val KEY_GEHIHI_MEMORY_JSON = "gehihi_memory_vault_json"
        const val GEHIHI_VAULT_FILE_NAME = "gehihi_memory_vault.json"
        const val KEY_LOGGED_IN_ACCOUNT_ID = "logged_in_account_id"
        const val MAX_AI_MESSAGES_PER_ACCOUNT = 100
        const val KEY_GEHIHI_CHAT_ACCOUNT_PREFIX = "gehihi_chat_"
        const val PREF_KEY_GEHIHI_MIGRATED = "gehihi_migrated_to_per_account_v1"
        // Bộ nhớ Kép (Hybrid Unlimited Vault): 20.000 tin nhắn & 50.000 sự kiện trên máy + đồng bộ thông minh lên Cloud
        const val MAX_AI_MESSAGES = 20000
        const val MAX_LONG_TERM_MEMORIES = 50000
        const val CLOUD_SYNC_MAX_AI_MESSAGES = 600
        const val CLOUD_SYNC_MAX_MEMORIES = 1500
        const val MAX_CLOUD_PAYLOAD_BYTES = 750_000
        val SEED_SAMPLE_IDS = setOf(
            "nv_01", "nv_02", "nv_03",
            "tk_nv1", "tk_nv2", "tk_nv3",
            "kh_01", "kh_02", "kh_03",
            "dk_01", "dk_02",
            "ve_01", "ve_02", "ve_03", "ve_04",
            "tc_01", "tc_02", "tc_03", "tc_04",
            "tc_thu_03", "tc_chi_03", "tc_chi_04"
        )
        val SEED_SAMPLE_SERVICE_IDS = setOf(
            "379590571336652", "379695801677810", "380937271360462", "381066495200777",
            "381815666098668", "381921712080763", "382099540258195", "382206880583363",
            "382283862142448", "382316401953581",
            "dv_01", "dv_02", "dv_03", "dv_04"
        )
        val SEED_SAMPLE_PACKAGE_IDS = setOf(
            "675809461302872", "676003166753527", "676158327672947",
            "goi_01", "goi_02", "goi_03"
        )
    }
}

object FeedbackHelper {
    private fun vibratePattern(context: Context, timings: LongArray) {
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val vm = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
                val vib = vm?.defaultVibrator
                if (vib != null && vib.hasVibrator()) {
                    if (timings.size == 1) {
                        vib.vibrate(VibrationEffect.createOneShot(timings[0], VibrationEffect.DEFAULT_AMPLITUDE))
                    } else {
                        vib.vibrate(VibrationEffect.createWaveform(timings, -1))
                    }
                }
            } else {
                @Suppress("DEPRECATION")
                val vib = context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
                if (vib != null && vib.hasVibrator()) {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                        if (timings.size == 1) {
                            vib.vibrate(VibrationEffect.createOneShot(timings[0], VibrationEffect.DEFAULT_AMPLITUDE))
                        } else {
                            vib.vibrate(VibrationEffect.createWaveform(timings, -1))
                        }
                    } else {
                        @Suppress("DEPRECATION")
                        vib.vibrate(timings.lastOrNull() ?: 60L)
                    }
                }
            }
        } catch (_: Throwable) {
        }
    }

    private fun playTone(toneType: Int, durationMs: Int) {
        var tg: ToneGenerator? = null
        try {
            val generator = ToneGenerator(AudioManager.STREAM_NOTIFICATION, 80)
            tg = generator
            generator.startTone(toneType, durationMs)
            val scheduled = try {
                val mainLooper = android.os.Looper.getMainLooper()
                if (mainLooper != null) {
                    android.os.Handler(mainLooper).postDelayed(
                        {
                            try {
                                generator.release()
                            } catch (_: Throwable) {
                            }
                        },
                        (durationMs + 150).toLong()
                    )
                } else {
                    false
                }
            } catch (_: Throwable) {
                false
            }
            if (!scheduled) {
                try {
                    generator.release()
                } catch (_: Throwable) {
                }
            }
        } catch (_: Throwable) {
            try {
                tg?.release()
            } catch (_: Throwable) {
            }
        }
    }

    fun playSuccessConfirmFeedback(context: Context, enabled: Boolean = true) {
        if (!enabled) return
        vibratePattern(context, longArrayOf(60L))
        playTone(ToneGenerator.TONE_PROP_BEEP, 120)
    }

    fun playWarningDoubleFeedback(context: Context, enabled: Boolean = true) {
        if (!enabled) return
        vibratePattern(context, longArrayOf(0L, 120L, 80L, 120L))
        playTone(ToneGenerator.TONE_PROP_BEEP2, 220)
    }

    fun playExpiredAlertFeedback(context: Context, enabled: Boolean = true) {
        if (!enabled) return
        vibratePattern(context, longArrayOf(0L, 250L, 120L, 250L, 120L, 250L))
        playTone(ToneGenerator.TONE_PROP_ACK, 400)
    }
}

object TimerNotificationHelper {
    const val TIMER_CHANNEL_ID = "service_timer_channel"

    fun ticketNotifId(luotId: String): Int {
        return 50_000 + (luotId.hashCode() and 0x7FFF)
    }

    fun ensureChannel(context: Context) {
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return
                if (nm.getNotificationChannel(TIMER_CHANNEL_ID) == null) {
                    val channel = NotificationChannel(
                        TIMER_CHANNEL_ID,
                        "Đồng hồ phục vụ Spa",
                        NotificationManager.IMPORTANCE_HIGH
                    ).apply {
                        description = "Cảnh báo trước 5 phút và hết giờ phục vụ cho vé đang làm"
                        enableVibration(true)
                        vibrationPattern = longArrayOf(0L, 250L, 120L, 250L)
                    }
                    nm.createNotificationChannel(channel)
                }
            }
        } catch (_: Throwable) {
        }
    }

    fun showTimerNotification(context: Context, luotId: String, title: String, message: String) {
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                val granted = ContextCompat.checkSelfPermission(
                    context,
                    android.Manifest.permission.POST_NOTIFICATIONS
                ) == PackageManager.PERMISSION_GRANTED
                if (!granted) return
            }
            ensureChannel(context)
            val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return
            val intent = Intent(context, MainActivity::class.java).apply {
                addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
                putExtra("EXTRA_TIMER_LUOT_ID", luotId)
            }
            val pendingIntent = PendingIntent.getActivity(
                context,
                ticketNotifId(luotId),
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            val notification = NotificationCompat.Builder(context, TIMER_CHANNEL_ID)
                .setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
                .setContentTitle(title)
                .setContentText(message)
                .setStyle(NotificationCompat.BigTextStyle().bigText(message))
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setAutoCancel(true)
                .setContentIntent(pendingIntent)
                .build()
            nm.notify(ticketNotifId(luotId), notification)
        } catch (_: Throwable) {
        }
    }

    fun cancelTicketNotification(context: Context, luotId: String) {
        try {
            val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return
            nm.cancel(ticketNotifId(luotId))
        } catch (_: Throwable) {
        }
    }
}
