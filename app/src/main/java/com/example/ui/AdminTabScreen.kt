package com.example

import android.Manifest
import android.app.Activity
import android.content.ActivityNotFoundException
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.speech.RecognizerIntent
import androidx.core.content.ContextCompat
import com.example.vietqr.VietQrHelper
import com.example.vietqr.ThongTinNganHang
import com.example.vietqr.NganHangInfo
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.core.content.FileProvider
import java.io.File
import android.speech.tts.TextToSpeech
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.runtime.DisposableEffect
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Fullscreen
import androidx.compose.material.icons.filled.FullscreenExit
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.ContentPaste
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.Contrast
import androidx.compose.material.icons.filled.FormatSize
import java.util.Locale
import java.util.UUID
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.windowInsetsTopHeight
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.ime
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ConfirmationNumber
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.FileDownload
import androidx.compose.material.icons.filled.FileUpload
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Spa
import androidx.compose.material.icons.filled.SwitchAccount
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.foundation.selection.toggleable
import androidx.compose.ui.semantics.Role
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Done
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.material.icons.filled.Phone
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.LocalContrastThemeMode
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.theme.SpaChampagne
import com.example.ui.theme.SpaChampagneLight
import com.example.ui.theme.SpaDanger
import com.example.ui.theme.SpaDangerLight
import com.example.ui.theme.SpaRosewood
import com.example.ui.theme.SpaRosewoodDark
import com.example.ui.theme.SpaSageGreen
import com.example.ui.theme.SpaSageLight
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.GetCredentialException
import androidx.credentials.exceptions.NoCredentialException
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.firebase.FirebaseApp
import com.google.firebase.appcheck.FirebaseAppCheck
import com.google.firebase.appcheck.debug.DebugAppCheckProviderFactory
import com.google.firebase.appcheck.recaptcha.RecaptchaAppCheckProviderFactory
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

import kotlinx.coroutines.CancellationException

// =========================================================================
// TAB 5: TAB RIÊNG VỀ QUYỀN HẠN, TÀI KHOẢN & BACKUP DỮ LIỆU (CHỈ ADMIN)
// =========================================================================
@Composable
fun TabQuyenHanAdmin(
    store: SpaStore,
    onOpenGehihi: () -> Unit,
    onOpenAiKeyConfig: (() -> Unit)? = null
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val adminSubTab = store.requestedAdminSubTab
    var showCreateAccountDialog by remember { mutableStateOf(false) }
    var showApkInstallGuideDialog by remember { mutableStateOf(false) }
    var showTalkBackBackupDialog by remember { mutableStateOf(false) }
    var tkBeingEdited by remember { mutableStateOf<TaiKhoan?>(null) }
    var tkConfirmDelete by remember { mutableStateOf<TaiKhoan?>(null) }

    var backupStatusMsg by remember { mutableStateOf("") }
    var pasteJsonInput by remember { mutableStateOf("") }
    var ghiDeToanBoKhiNhap by rememberSaveable { mutableStateOf(true) }
    var wipeStep by remember { mutableIntStateOf(0) }
    var adminPasswordForWipe by remember { mutableStateOf("") }
    var wipeErrorMsg by remember { mutableStateOf<String?>(null) }

    val exportBackupLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri != null) {
            try {
                val jsonBytes = store.xuatDuLieuBackupJson().toByteArray(Charsets.UTF_8)
                context.contentResolver.openOutputStream(uri)?.use { out ->
                    out.write(jsonBytes)
                }
                backupStatusMsg = "Đã xuất toàn bộ dữ liệu ra file Backup JSON thành công!"
                Toast.makeText(context, backupStatusMsg, Toast.LENGTH_LONG).show()
            } catch (e: Exception) {
                backupStatusMsg = "Lỗi khi ghi file Backup: ${e.message}"
                Toast.makeText(context, backupStatusMsg, Toast.LENGTH_LONG).show()
            }
        }
    }

    val importBackupLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            try {
                val rawJson = context.contentResolver.openInputStream(uri)?.bufferedReader(Charsets.UTF_8)?.use {
                    it.readText()
                } ?: ""
                val result = store.nhapDuLieuTuJsonBackup(rawJson, ghiDeToanBoKhiNhap)
                val resultMsg = result.fold(
                    onSuccess = { it },
                    onFailure = { "Lỗi định dạng file JSON Backup: ${it.message}" }
                )
                backupStatusMsg = resultMsg
                Toast.makeText(context, resultMsg, Toast.LENGTH_LONG).show()
            } catch (e: Exception) {
                backupStatusMsg = "Lỗi khi đọc file Backup: ${e.message}"
                Toast.makeText(context, backupStatusMsg, Toast.LENGTH_LONG).show()
            }
        }
    }

    val isAdminUser = store.currentUser.isAdmin()
    if (!isAdminUser) {
        val current = store.currentUser
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = "Tài khoản: ${current?.hoTen ?: "Nhân viên"}",
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 16.sp
                        )
                        Text(
                            text = "SĐT đăng nhập: ${current?.username.orEmpty()} • Vai trò: Nhân viên",
                            fontSize = 13.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
            item {
                AccessibilitySettingsCard(store = store)
            }
            item { Spacer(modifier = Modifier.height(72.dp)) }
        }
        return
    }

    val isDevUser = store.currentUser.isDev()
    val subTabTitles = if (isDevUser) {
        listOf("Tài khoản NV", "Chủ cơ sở (Admin)", "Sao lưu dữ liệu", "👑 Dev Console")
    } else {
        listOf("Tài khoản NV", "Chủ cơ sở (Admin)", "Sao lưu dữ liệu")
    }

    Column(modifier = Modifier.fillMaxSize()) {
        ScrollableTabRow(
            selectedTabIndex = adminSubTab.coerceIn(0, subTabTitles.lastIndex),
            containerColor = MaterialTheme.colorScheme.surface,
            contentColor = spaTitleColor(),
            edgePadding = 12.dp
        ) {
            subTabTitles.forEachIndexed { idx, title ->
                Tab(
                    selected = adminSubTab == idx,
                    onClick = { store.selectAdminSubTab(idx) },
                    text = {
                        Text(
                            text = title,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            maxLines = 2,
                            softWrap = true,
                            textAlign = TextAlign.Center
                        )
                    },
                    modifier = Modifier.testTag("admin_subtab_$idx")
                )
            }
        }

        when (adminSubTab) {
            0 -> {
                val rootAdminTk = store.taiKhoans.firstOrNull {
                    it.id == "tk_admin" || it.id.startsWith("tk_owner_") || (it.quyen == VaiTro.OWNER && it.nvId.isBlank())
                } ?: store.taiKhoans.firstOrNull { it.id == "tk_admin" } ?: store.currentUser
                val staffAccounts = store.taiKhoans.filter {
                    it.id != rootAdminTk?.id && it.id != "tk_admin" && !it.id.startsWith("tk_owner_")
                }
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        AccessibilitySettingsCard(store = store)
                    }

                    item {
                        val accessible = isAccessibleContrastTheme()
                        Card(
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                            border = if (accessible) spaCardBorder() else null,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Text(
                                    "Trung tâm Quyền hạn & Tài khoản Nhân viên",
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 16.sp,
                                    color = if (accessible) MaterialTheme.colorScheme.onPrimaryContainer else SpaRosewoodDark
                                )
                                Text(
                                    "Chỉ Admin mới tạo được tài khoản nhân viên mới, sửa hộ số điện thoại/mật khẩu, cấp quyền xem/sửa từng mục hoặc cấp quyền ngang bằng Admin và thu hồi bất cứ lúc nào.",
                                    fontSize = 13.sp,
                                    color = if (accessible) MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.9f) else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Button(
                                    onClick = { showCreateAccountDialog = true },
                                    colors = spaPrimaryButtonColors(),
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 50.dp)
                                        .semantics {
                                            contentDescription = "Tạo tài khoản nhân viên mới bằng số điện thoại và mật khẩu"
                                        }
                                        .testTag("btn_admin_create_account")
                                ) {
                                    Icon(Icons.Default.PersonAdd, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("+ Tạo Tài khoản Nhân viên Mới", fontWeight = FontWeight.Bold, fontSize = 14.sp, textAlign = TextAlign.Center)
                                }
                            }
                        }
                    }

                    item {
                        val accessible = isAccessibleContrastTheme()
                        Card(
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, if (accessible) MaterialTheme.colorScheme.outline else SpaSageGreen.copy(alpha = 0.5f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    "📲 Bộ cài đặt APK & Chia sẻ nhanh cho máy Nhân viên",
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 15.sp,
                                    color = spaSuccessTextColor()
                                )
                                Text(
                                    "• Khi tải file ZIP từ AI Studio về điện thoại: Giải nén ra là có sẵn file KhiemThiViet-CaiDat.apk ngay ở thư mục gốc và trong thư mục CAI_DAT_APK (chạm vào là cài ngay, KHÔNG cần dùng Code Assist).\n" +
                                        "• Khi máy chính đã cài xong: Bấm nút bên dưới để gửi thẳng file APK sang máy nhân viên qua Zalo, Quick Share hoặc Drive.",
                                    fontSize = 13.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Button(
                                        onClick = { shareInstalledApkFile(context) },
                                        colors = spaSuccessButtonColors(),
                                        shape = RoundedCornerShape(10.dp),
                                        modifier = Modifier
                                            .weight(1f)
                                            .heightIn(min = 48.dp)
                                            .semantics {
                                                contentDescription = "Gửi trực tiếp file cài đặt APK Khiếm Thị Việt đang cài trên máy này sang máy nhân viên qua Zalo hoặc Quick Share"
                                            }
                                            .testTag("btn_share_installed_apk")
                                    ) {
                                        Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("Gửi file APK cài đặt", fontWeight = FontWeight.Bold, fontSize = 13.sp, textAlign = TextAlign.Center)
                                    }

                                    OutlinedButton(
                                        onClick = { showApkInstallGuideDialog = true },
                                        shape = RoundedCornerShape(10.dp),
                                        modifier = Modifier
                                            .weight(1f)
                                            .heightIn(min = 48.dp)
                                            .semantics {
                                                contentDescription = "Xem hướng dẫn chi tiết cách cài APK từ file ZIP không cần Code Assist và 3 bước đăng nhập trên máy nhân viên"
                                            }
                                            .testTag("btn_open_apk_guide")
                                    ) {
                                        Text("Hướng dẫn cài ZIP", fontWeight = FontWeight.Bold, fontSize = 13.sp, textAlign = TextAlign.Center)
                                    }
                                }
                            }
                        }
                    }

                    if (staffAccounts.isEmpty()) {
                        item {
                            EmptyStateCard("Chưa có tài khoản nhân viên nào. Bấm '+ Tạo Tài khoản NV' để thêm mới.")
                        }
                    } else {
                        items(staffAccounts, key = { it.id }) { tk ->
                            val isTkAdmin = tk.isAdmin()
                            val linkedNv = store.nvs.firstOrNull { it.id == tk.nvId }
                            val passText = tk.matKhauHienThi.ifBlank { "123456" }

                            Card(
                                shape = RoundedCornerShape(15.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("admin_account_card_${tk.id}")
                            ) {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    // Thông tin tài khoản đọc 1 chạm trên TalkBack
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .semantics(mergeDescendants = true) {
                                                contentDescription = "Nhân viên ${tk.hoTen}. Số điện thoại đăng nhập: ${tk.username}. Mật khẩu hiện tại: $passText. Trạng thái: ${if (isTkAdmin) "Được cấp quyền Admin" else "Nhân viên thường, đã mở ${tk.cacQuyenDuocCap.size} quyền phụ"}."
                                            }
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                val accessible = isAccessibleContrastTheme()
                                                Text(
                                                    text = tk.hoTen,
                                                    fontWeight = FontWeight.ExtraBold,
                                                    fontSize = 17.sp,
                                                    color = spaTitleColor()
                                                )
                                                if (isTkAdmin) {
                                                    Spacer(modifier = Modifier.width(8.dp))
                                                    Surface(
                                                        color = if (accessible) MaterialTheme.colorScheme.secondary else SpaChampagne,
                                                        shape = RoundedCornerShape(6.dp),
                                                        modifier = Modifier.semantics {
                                                            contentDescription = "Được cấp quyền Admin"
                                                        }
                                                    ) {
                                                        Text(
                                                            text = "Admin",
                                                            color = if (accessible) MaterialTheme.colorScheme.onSecondary else Color.White,
                                                            fontSize = 11.sp,
                                                            fontWeight = FontWeight.Bold,
                                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                                        )
                                                    }
                                                }
                                            }
                                        }

                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = "SĐT đăng nhập: ${tk.username} • Mật khẩu: $passText",
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 14.sp,
                                            color = spaAccentTextColor()
                                        )
                                        if (tk.email.isNotBlank()) {
                                            Text(
                                                text = "Gmail đồng bộ gắn kèm: ${tk.email}",
                                                fontWeight = FontWeight.SemiBold,
                                                fontSize = 13.sp,
                                                color = spaSuccessTextColor()
                                            )
                                        }
                                        if (linkedNv != null) {
                                            Text(
                                                text = "Giới tính: ${linkedNv.gt} • Chuyên môn: ${linkedNv.gc.ifBlank { "KTV" }}",
                                                fontSize = 13.sp,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(10.dp))

                                    // Hàng nút Sửa hộ thông tin / mật khẩu, Gửi TK/MK & Xóa tài khoản
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        OutlinedButton(
                                            onClick = { tkBeingEdited = tk },
                                            shape = RoundedCornerShape(10.dp),
                                            contentPadding = PaddingValues(horizontal = 6.dp, vertical = 6.dp),
                                            modifier = Modifier
                                                .weight(1f)
                                                .heightIn(min = 48.dp)
                                                .semantics {
                                                    contentDescription = "Sửa hộ tên, số điện thoại đăng nhập và mật khẩu cho ${tk.hoTen}"
                                                }
                                        ) {
                                            Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text("Sửa SĐT / MK", fontWeight = FontWeight.Bold, fontSize = 12.sp, textAlign = TextAlign.Center)
                                        }

                                        OutlinedButton(
                                            onClick = {
                                                val info = "Tài khoản KHIẾM THỊ VIỆT của ${tk.hoTen}:\n• SĐT đăng nhập: ${tk.username}\n• Mật khẩu: $passText${if (tk.email.isNotBlank()) "\n• Gmail đồng bộ: ${tk.email}" else ""}\n(Mở app bấm 'Kết nối Đám mây Google' 1 lần rồi đăng nhập SĐT + Mật khẩu này)"
                                                val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                                                clipboard?.setPrimaryClip(ClipData.newPlainText("TK Nhân viên", info))
                                                Toast.makeText(context, "Đã sao chép TK & MK của ${tk.hoTen}!", Toast.LENGTH_SHORT).show()
                                                sharePlainText(context, "Tài khoản ${tk.hoTen}", info)
                                            },
                                            shape = RoundedCornerShape(10.dp),
                                            contentPadding = PaddingValues(horizontal = 6.dp, vertical = 6.dp),
                                            modifier = Modifier
                                                .weight(1f)
                                                .heightIn(min = 48.dp)
                                                .semantics {
                                                    contentDescription = "Sao chép và gửi số điện thoại đăng nhập kèm mật khẩu cho nhân viên ${tk.hoTen}"
                                                }
                                        ) {
                                            Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text("Gửi TK / MK", fontWeight = FontWeight.Bold, fontSize = 12.sp, textAlign = TextAlign.Center)
                                        }

                                        IconButton(
                                            onClick = { tkConfirmDelete = tk },
                                            modifier = Modifier
                                                .size(48.dp)
                                                .semantics {
                                                    contentDescription = "Xóa tài khoản và nhân viên ${tk.hoTen}"
                                                }
                                        ) {
                                            Icon(Icons.Default.Delete, contentDescription = null, tint = spaDangerTextColor())
                                        }
                                    }

                                    HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

                                    // Công tắc Cấp quyền ngang bằng Admin / Thu hồi quyền Admin bất cứ lúc nào
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 4.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = if (isTkAdmin) "Đang có quyền ngang bằng Admin" else "Cấp quyền ngang bằng Admin",
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 14.sp,
                                                color = spaAccentTextColor()
                                            )
                                            Text(
                                                text = "Gạt bật để gắn mác Admin (toàn quyền), gạt tắt để thu hồi về Nhân viên thường bất cứ lúc nào",
                                                fontSize = 12.sp,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                        Switch(
                                            checked = isTkAdmin,
                                            onCheckedChange = { enabled ->
                                                val ok = store.toggleMacAdminChoTaiKhoan(tk.id, enabled)
                                                if (!ok) {
                                                    Toast.makeText(
                                                        context,
                                                        "Phải giữ lại ít nhất 1 tài khoản Admin!",
                                                        Toast.LENGTH_SHORT
                                                    ).show()
                                                }
                                            },
                                            modifier = Modifier.semantics {
                                                contentDescription = "Cấp hoặc thu hồi quyền ngang bằng Admin cho ${tk.hoTen}"
                                                stateDescription = if (isTkAdmin) "Đang có quyền ngang bằng Admin" else "Nhân viên thường"
                                            }
                                        )
                                    }

                                    // Nếu là nhân viên thường thì hiển thị 6 công tắc quyền chi tiết
                                    if (!isTkAdmin) {
                                        HorizontalDivider(modifier = Modifier.padding(vertical = 6.dp))
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                "Phân quyền chi tiết (Mặc định: chỉ xem khách, gói & tạo vé):",
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 13.sp,
                                                modifier = Modifier.weight(1f)
                                            )
                                            TextButton(
                                                onClick = {
                                                    val hasAll = tk.cacQuyenDuocCap.size == QuyenHan.entries.size
                                                    store.datTatCaQuyenNhanVien(tk.id, !hasAll)
                                                }
                                            ) {
                                                Text(
                                                    if (tk.cacQuyenDuocCap.size == QuyenHan.entries.size) "Thu hồi hết" else "Mở hết 6 quyền",
                                                    fontSize = 12.sp,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            }
                                        }

                                         QuyenHan.entries.forEach { q ->
                                            val checked = tk.cacQuyenDuocCap.contains(q)
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(vertical = 4.dp),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Column(
                                                    modifier = Modifier
                                                        .weight(1f)
                                                        .semantics(mergeDescendants = true) {
                                                            contentDescription = "${q.title}: ${q.desc}. ${if (checked) "Đang bật" else "Đang tắt"}."
                                                        }
                                                ) {
                                                    Text(q.title, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                                                    Text(
                                                        q.desc,
                                                        fontSize = 12.sp,
                                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                                    )
                                                }
                                                Switch(
                                                    checked = checked,
                                                    onCheckedChange = { enabled ->
                                                        store.toggleQuyenNhanVien(tk.id, q, enabled)
                                                    },
                                                    modifier = Modifier.semantics {
                                                        contentDescription = "${q.title}: ${if (checked) "Bật" else "Tắt"}"
                                                    }
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    item { Spacer(modifier = Modifier.height(96.dp)) }
                }
            }

            1 -> {
                val rootAdminTk = store.taiKhoans.firstOrNull {
                    it.id == "tk_admin" || it.id.startsWith("tk_owner_") || (it.quyen == VaiTro.OWNER && it.nvId.isBlank())
                } ?: store.taiKhoans.firstOrNull { it.id == "tk_admin" } ?: store.currentUser
                if (rootAdminTk != null) {
                    var hoTenAdmin by remember(rootAdminTk.id) { mutableStateOf(rootAdminTk.hoTen) }
                    var sdtAdmin by remember(rootAdminTk.id) { mutableStateOf(rootAdminTk.username) }
                    var emailAdmin by remember(rootAdminTk.id, rootAdminTk.email) { mutableStateOf(rootAdminTk.email) }
                    var matKhauAdmin by remember(rootAdminTk.id) {
                        mutableStateOf(rootAdminTk.matKhauHienThi.ifBlank { DEFAULT_ADMIN_PASS })
                    }
                    var switchingGoogle by remember { mutableStateOf(false) }

                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Card(
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(18.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Text(
                                    "Chỉnh sửa Tài khoản Admin Gốc",
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 18.sp,
                                    color = spaTitleColor()
                                )
                                Text(
                                    "Admin có toàn quyền đổi số điện thoại đăng nhập, mật khẩu và tài khoản Google (Gmail) liên kết của chính mình tại đây. Khi đổi sang Gmail mới, 100% dữ liệu tiệm trên Đám mây vẫn được giữ nguyên.",
                                    fontSize = 13.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )

                                OutlinedTextField(
                                    value = hoTenAdmin,
                                    onValueChange = { hoTenAdmin = it },
                                    label = { Text("Tên hiển thị của Admin") },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth()
                                )

                                OutlinedTextField(
                                    value = sdtAdmin,
                                    onValueChange = { sdtAdmin = it },
                                    label = { Text("Tên đăng nhập Admin (Số điện thoại)") },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                                    singleLine = true,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("input_admin_phone")
                                )

                                OutlinedTextField(
                                    value = emailAdmin,
                                    onValueChange = { emailAdmin = it },
                                    label = { Text("Gmail của Admin (đăng nhập & khôi phục Đám mây)") },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                                    singleLine = true,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("input_admin_email")
                                )

                                OutlinedTextField(
                                    value = matKhauAdmin,
                                    onValueChange = { matKhauAdmin = it },
                                    label = { Text("Mật khẩu Admin") },
                                    singleLine = true,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("input_admin_password")
                                )

                                Button(
                                    onClick = {
                                        val ok = store.adminCapNhatTaiKhoanVaNhanVien(
                                            tkId = rootAdminTk.id,
                                            hoTenMoi = hoTenAdmin,
                                            sdtDangNhapMoi = sdtAdmin,
                                            matKhauMoi = matKhauAdmin,
                                            emailMoi = emailAdmin
                                        )
                                        if (ok) {
                                            Toast.makeText(
                                                context,
                                                "Đã lưu tài khoản Admin mới: SĐT $sdtAdmin, Gmail ${emailAdmin.ifBlank { "chưa gắn" }}",
                                                Toast.LENGTH_LONG
                                            ).show()
                                        } else {
                                            Toast.makeText(
                                                context,
                                                "Không thể lưu: SĐT hoặc Gmail bị trùng với tài khoản khác!",
                                                Toast.LENGTH_SHORT
                                            ).show()
                                        }
                                    },
                                    colors = spaPrimaryButtonColors(),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 52.dp)
                                        .semantics {
                                            contentDescription = "Lưu thay đổi tên đăng nhập, Gmail và mật khẩu của tài khoản Admin"
                                        }
                                        .testTag("btn_save_admin_credentials")
                                ) {
                                    Text("LƯU THÔNG TIN TÀI KHOẢN ADMIN", fontWeight = FontWeight.Bold, fontSize = 15.sp, textAlign = TextAlign.Center)
                                }
                            }
                        }

                        val accessible = isAccessibleContrastTheme()
                        Card(
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = if (accessible) MaterialTheme.colorScheme.tertiaryContainer else SpaSageGreen.copy(alpha = 0.09f)
                            ),
                            border = BorderStroke(
                                1.dp,
                                if (accessible) MaterialTheme.colorScheme.tertiary else SpaSageGreen.copy(alpha = 0.35f)
                            ),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Text(
                                    "☁️ Đổi Tài Khoản Google (Gmail) Đám Mây Của Admin",
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 15.sp,
                                    color = if (accessible) MaterialTheme.colorScheme.onTertiaryContainer else SpaSageGreen
                                )
                                Text(
                                    if (store.isCloudConnected) {
                                        "Đang kết nối Đám mây bằng Gmail: ${store.cloudUserEmail.ifBlank { "Đã xác thực" }}.\n" +
                                            "• Bạn có thể đổi sang bất kỳ tài khoản Google (Gmail) mới nào.\n" +
                                            "• Toàn bộ dữ liệu tiệm (Vé, Sổ quỹ, Bảng lương, Bộ nhớ gehihi) nằm trên kho chung của tiệm nên được GIỮ NGUYÊN 100% khi đổi Gmail."
                                    } else {
                                        "Hiện chưa kết nối Gmail Đám mây trên máy này. Bấm nút bên dưới để chọn tài khoản Google (Gmail) của Admin."
                                    },
                                    fontSize = 12.sp,
                                    color = if (accessible) MaterialTheme.colorScheme.onTertiaryContainer else MaterialTheme.colorScheme.onSurfaceVariant
                                )

                                Button(
                                    onClick = {
                                        if (!switchingGoogle) {
                                            switchingGoogle = true
                                            scope.launch {
                                                store.disconnectGoogleCloudForSwitch()
                                                signInWithGoogleInteractive(
                                                    activityContext = context,
                                                    forceAccountPicker = true,
                                                    onSignedIn = {
                                                        store.startRealtimeCloudSync()
                                                        val newEmail = store.cloudUserEmail.trim().lowercase()
                                                        if (newEmail.isNotBlank()) {
                                                            emailAdmin = newEmail
                                                            store.adminCapNhatTaiKhoanVaNhanVien(
                                                                tkId = rootAdminTk.id,
                                                                hoTenMoi = hoTenAdmin,
                                                                sdtDangNhapMoi = sdtAdmin,
                                                                matKhauMoi = matKhauAdmin,
                                                                emailMoi = newEmail
                                                            )
                                                        }
                                                        switchingGoogle = false
                                                        Toast.makeText(
                                                            context,
                                                            "Đã đổi sang Gmail Admin mới (${store.cloudUserEmail}) và đồng bộ 100% dữ liệu tiệm!",
                                                            Toast.LENGTH_LONG
                                                        ).show()
                                                    },
                                                    onError = { err ->
                                                        switchingGoogle = false
                                                        Toast.makeText(context, err, Toast.LENGTH_LONG).show()
                                                    }
                                                )
                                            }
                                        }
                                    },
                                    colors = spaSuccessButtonColors(),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 50.dp)
                                        .semantics {
                                            contentDescription = "Chọn và đổi sang tài khoản Google Gmail khác cho Admin"
                                        }
                                        .testTag("btn_switch_admin_google_account")
                                ) {
                                    Text(
                                        if (switchingGoogle) "ĐANG MỞ BẢNG CHỌN GMAIL..." else "🔁 CHỌN / ĐỔI TÀI KHOẢN GOOGLE (GMAIL) KHÁC",
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 13.sp,
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }
                        }

                        Card(
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                            border = BorderStroke(1.dp, if (accessible) MaterialTheme.colorScheme.outline else Color(0xFF0277BD).copy(alpha = 0.35f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.AccountBalanceWallet, contentDescription = null, tint = spaInfoTextColor())
                                    Spacer(Modifier.width(8.dp))
                                    Text(
                                        "💳 Cấu Hình Ngân Hàng Nhận Tiền VietQR",
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 15.sp,
                                        color = spaInfoTextColor()
                                    )
                                }
                                Text(
                                    "Giúp mọi lễ tân và kỹ thuật viên tạo mã chuyển khoản VietQR Napas 247 chính xác nhanh chóng khi thu tiền vé hoặc gia hạn gói cước.",
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )

                                var bankCodeInput by remember(store.thongTinNganHang) { mutableStateOf(store.thongTinNganHang.bankCode) }
                                var stkInput by remember(store.thongTinNganHang) { mutableStateOf(store.thongTinNganHang.soTaiKhoan) }
                                var chuTkInput by remember(store.thongTinNganHang) { mutableStateOf(store.thongTinNganHang.tenChuTaiKhoan) }

                                OutlinedTextField(
                                    value = bankCodeInput,
                                    onValueChange = { bankCodeInput = it.uppercase() },
                                    label = { Text("Mã Ngân hàng (MB, VCB, TCB, VPB, ACB, BIDV, ...)") },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth()
                                )

                                OutlinedTextField(
                                    value = stkInput,
                                    onValueChange = { stkInput = it.filter { c -> c.isDigit() || c.isLetter() } },
                                    label = { Text("Số tài khoản thụ hưởng") },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth()
                                )

                                OutlinedTextField(
                                    value = chuTkInput,
                                    onValueChange = { chuTkInput = it.uppercase() },
                                    label = { Text("Tên chủ tài khoản (VIẾT HOA KHÔNG DẤU)") },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth()
                                )

                                Button(
                                    onClick = {
                                        store.capNhatThongTinNganHang(bankCodeInput, stkInput, chuTkInput)
                                        Toast.makeText(context, "Đã lưu cấu hình tài khoản ngân hàng thành công!", Toast.LENGTH_SHORT).show()
                                    },
                                    colors = if (accessible) spaPrimaryButtonColors() else ButtonDefaults.buttonColors(containerColor = Color(0xFF0277BD), contentColor = Color.White),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 50.dp)
                                ) {
                                    Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("LƯU CẤU HÌNH NGÂN HÀNG VIETQR", fontWeight = FontWeight.Bold, fontSize = 13.sp, textAlign = TextAlign.Center)
                                }
                            }
                        }

                        // CARD CẤU HÌNH GEMINI API KEY (ENTRY POINT 2)
                        var showKeyConfigInSubtab by remember { mutableStateOf(false) }
                        if (showKeyConfigInSubtab) {
                            AiKeyConfigDialog(
                                store = store,
                                onDismiss = { showKeyConfigInSubtab = false }
                            )
                        }

                        val hasGeminiKey = store.isGeminiConnected || store.layGeminiApiKey().isNotBlank()
                        Card(
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, if (accessible) MaterialTheme.colorScheme.outline else SpaChampagne.copy(alpha = 0.8f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .semantics(mergeDescendants = true) {
                                    contentDescription = "Cấu hình Khóa Trí tuệ Nhân tạo Gemini API Key. Trạng thái: " +
                                        (if (hasGeminiKey) "Đã cài đặt key trực tuyến" else "Đang dùng ngoại tuyến 100%")
                                }
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        Icons.Default.Key,
                                        contentDescription = null,
                                        tint = if (accessible) MaterialTheme.colorScheme.primary else SpaChampagne,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Text(
                                        "CẤU HÌNH KHÓA TRÍ TUỆ NHÂN TẠO (GEMINI API KEY)",
                                        fontWeight = FontWeight.ExtraBold,
                                        color = if (accessible) MaterialTheme.colorScheme.primary else SpaChampagne,
                                        fontSize = 14.sp
                                    )
                                }
                                Text(
                                    "Cấu hình Gemini API Key cá nhân để trợ lý Gehihi kết nối mô hình Google Gemini (gemini-2.5-flash) trực tuyến, hỗ trợ hỏi đáp kiến thức spa chuyên sâu, dịch thuật đa ngôn ngữ và phân tích dữ liệu tổng thể.",
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Surface(
                                    color = if (accessible) {
                                        if (hasGeminiKey) MaterialTheme.colorScheme.tertiaryContainer else MaterialTheme.colorScheme.surfaceVariant
                                    } else {
                                        if (hasGeminiKey) Color(0xFF1B3B24) else Color(0xFF282A2C)
                                    },
                                    shape = RoundedCornerShape(8.dp),
                                    border = BorderStroke(
                                        1.dp,
                                        if (accessible) {
                                            if (hasGeminiKey) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.outline
                                        } else {
                                            if (hasGeminiKey) Color(0xFF81C995) else Color(0xFF444746)
                                        }
                                    )
                                ) {
                                    Text(
                                        text = if (hasGeminiKey) "✨ Trạng thái: Gemini AI Trực Tuyến (${store.layGeminiApiKey().take(6)}...)" else "🟢 Trạng thái: Ngoại tuyến (Đọc dữ liệu tiệm 100%)",
                                        color = if (accessible) {
                                            if (hasGeminiKey) MaterialTheme.colorScheme.onTertiaryContainer else MaterialTheme.colorScheme.onSurfaceVariant
                                        } else {
                                            if (hasGeminiKey) Color(0xFF81C995) else Color(0xFFC4C7C5)
                                        },
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                    )
                                }
                                Button(
                                    onClick = {
                                        if (onOpenAiKeyConfig != null) {
                                            onOpenAiKeyConfig()
                                        } else {
                                            showKeyConfigInSubtab = true
                                        }
                                    },
                                    colors = spaDarkButtonColors(),
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 48.dp)
                                        .testTag("btn_open_key_config_subtab1")
                                ) {
                                    Icon(
                                        Icons.Default.Settings,
                                        contentDescription = null,
                                        tint = if (accessible) MaterialTheme.colorScheme.onPrimary else SpaChampagne,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        "CÀI ĐẶT / ĐỔI GEMINI API KEY",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp,
                                        color = if (accessible) MaterialTheme.colorScheme.onPrimary else Color.White,
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }
                        }

                        if (store.currentUser.isAdmin()) {
                            Card(
                                shape = RoundedCornerShape(14.dp),
                                colors = CardDefaults.cardColors(containerColor = spaDangerSurfaceColor()),
                                border = BorderStroke(1.5.dp, if (accessible) MaterialTheme.colorScheme.error else SpaDanger.copy(alpha = 0.7f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        "🗑️ VÙNG NGUY HIỂM: XÓA TẤT CẢ DỮ LIỆU APP (CHỈ ADMIN)",
                                        fontWeight = FontWeight.ExtraBold,
                                        color = spaDangerOnSurfaceColor(),
                                        fontSize = 15.sp
                                    )
                                    Text(
                                        "Xóa sạch toàn bộ dữ liệu trên cả máy và Cloud (Vé, Gói liệu trình, Khách hàng, KTV, Dịch vụ, Sổ quỹ, Lịch sử AI), chỉ giữ lại duy nhất tài khoản Admin đang đăng nhập. Yêu cầu mật khẩu Admin và xác nhận lại 3 lần.",
                                        fontSize = 12.sp,
                                        color = if (accessible) MaterialTheme.colorScheme.onErrorContainer else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Button(
                                        onClick = {
                                            adminPasswordForWipe = ""
                                            wipeErrorMsg = null
                                            wipeStep = 1
                                        },
                                        colors = spaDangerButtonColors(),
                                        shape = RoundedCornerShape(10.dp),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .heightIn(min = 48.dp)
                                            .testTag("btn_wipe_all_app_data_subtab1")
                                    ) {
                                        Icon(Icons.Default.Delete, contentDescription = null)
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            "XÓA TẤT CẢ DỮ LIỆU ỨNG DỤNG (XÁC NHẬN 3 LẦN)",
                                            fontWeight = FontWeight.ExtraBold,
                                            fontSize = 13.sp,
                                            textAlign = TextAlign.Center
                                        )
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(96.dp))
                    }
                }
            }

            2 -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    val accessible = isAccessibleContrastTheme()
                    // R2. Nút & Hộp thoại trợ giúp TalkBack về Cơ chế sao lưu 1 tuần & Zalo
                    Button(
                        onClick = { showTalkBackBackupDialog = true },
                        colors = spaDarkButtonColors(),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 50.dp)
                            .semantics {
                                contentDescription = "Hướng dẫn trợ năng TalkBack về cơ chế tự động sao lưu dữ liệu một tuần ra thư mục Documents và chia sẻ Zalo"
                            }
                            .testTag("btn_talkback_backup_help")
                    ) {
                        Icon(
                            Icons.Default.VolumeUp,
                            contentDescription = null,
                            tint = if (accessible) MaterialTheme.colorScheme.onPrimary else Color.White
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            "📢 HƯỚNG DẪN TALKBACK: SAO LƯU HÀNG TUẦN & ZALO",
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = if (accessible) MaterialTheme.colorScheme.onPrimary else Color.White,
                            textAlign = TextAlign.Center
                        )
                    }

                    if (showTalkBackBackupDialog) {
                        AlertDialog(
                            onDismissRequest = { showTalkBackBackupDialog = false },
                            title = {
                                Text(
                                    "📢 Hướng Dẫn TalkBack: Cơ Chế Sao Lưu Định Kỳ & Zalo",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 16.sp,
                                    color = spaTitleColor()
                                )
                            },
                            text = {
                                Column(
                                    modifier = Modifier
                                        .verticalScroll(rememberScrollState())
                                        .semantics(mergeDescendants = true) {
                                            contentDescription = "Tính năng Sao lưu dữ liệu hàng tuần. " +
                                                "Hệ thống Khiếm Thị Việt tự động tạo một bản sao lưu toàn bộ dữ liệu của cơ sở vào thư mục Documents trên điện thoại của bạn, định kỳ mỗi tuần một lần. " +
                                                "Dữ liệu sao lưu bao gồm: danh sách khách hàng, nhân viên, bảng giá dịch vụ, các vé phục vụ, sổ quỹ thu chi và ký ức trợ lý Gehihi. " +
                                                "Sau khi tạo file sao lưu, ứng dụng sẽ tự động mở hộp thoại chia sẻ để bạn gửi file trực tiếp sang Zalo. Bạn nên chọn gửi vào mục 'Cloud của tôi' trên Zalo để lưu trữ an toàn vĩnh viễn trên mạng. " +
                                                "Bất cứ lúc nào, bạn cũng có thể bấm nút 'Xuất file Backup' hoặc 'Chia sẻ Zalo' trong màn hình này để sao lưu ngay lập tức. " +
                                                "Khi bạn đổi sang điện thoại mới hoặc lỡ xóa ứng dụng, bạn chỉ cần chọn lại file sao lưu từ Zalo để khôi phục lại toàn bộ dữ liệu một trăm phần trăm, không lo mất mát thông tin của tiệm."
                                        },
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Text(
                                        "1. Tự động sao lưu định kỳ 1 tuần:",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp,
                                        color = spaAccentTextColor()
                                    )
                                    Text(
                                        "Hệ thống Khiếm Thị Việt tự động tạo bản sao lưu toàn bộ cơ sở vào thư mục Documents của điện thoại mỗi tuần 1 lần. File sao lưu định dạng .json chứa đầy đủ: Khách hàng, Nhân viên, Dịch vụ, Vé làm, Sổ quỹ và Ký ức Gehihi.",
                                        fontSize = 13.sp,
                                        lineHeight = 18.sp
                                    )
                                    Text(
                                        "2. Chia sẻ file sao lưu qua Zalo:",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp,
                                        color = spaAccentTextColor()
                                    )
                                    Text(
                                        "Ứng dụng mở sẵn Intent chia sẻ hệ thống để Chủ Spa gửi file sao lưu vào mục 'Cloud của tôi' trên Zalo để lưu trữ vĩnh viễn trên đám mây an toàn.",
                                        fontSize = 13.sp,
                                        lineHeight = 18.sp
                                    )
                                    Text(
                                        "3. Khôi phục nhanh chóng khi đổi máy:",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp,
                                        color = spaAccentTextColor()
                                    )
                                    Text(
                                        "Khi đổi điện thoại mới hoặc cài lại ứng dụng, chỉ cần tải file từ Zalo về máy và nhấn 'Nhập dữ liệu từ File Backup' để khôi phục 100% dữ liệu chỉ sau vài giây.",
                                        fontSize = 13.sp,
                                        lineHeight = 18.sp
                                    )
                                }
                            },
                            confirmButton = {
                                Button(
                                    onClick = { showTalkBackBackupDialog = false },
                                    colors = spaPrimaryButtonColors(),
                                    modifier = Modifier.heightIn(min = 48.dp)
                                ) {
                                    Text("Đã hiểu")
                                }
                            }
                        )
                    }

                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                        border = if (accessible) spaCardBorder() else null,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                "☁️ Bảo Vệ Đám Mây Tự Động & Backup Thủ Công",
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 17.sp,
                                color = if (accessible) MaterialTheme.colorScheme.onPrimaryContainer else SpaRosewoodDark
                            )
                            Text(
                                "• An toàn khi lỡ xóa App: Toàn bộ dữ liệu của quán luôn được tự động lưu trên Đám mây Google. Nếu lỡ xóa app hoặc đổi máy mà quên xuất file Backup thủ công, chỉ cần cài lại APK và đăng nhập Google là dữ liệu tự động khôi phục 100%!\n" +
                                    "• Tự động chống tràn 1MB Firestore: Máy chính lưu tới 50.000 sự kiện & 20.000 tin nhắn của gehihi; khi đồng bộ lên Đám mây, hệ thống có bộ lọc thông minh tự giữ gói dữ liệu dưới 750KB (không bao giờ chạm trần 1MB của Firestore), ưu tiên giữ 100% Vé, Sổ quỹ, Bảng lương, Khách hàng, Gói dịch vụ & các ký ức quan trọng nhất.\n" +
                                    "• Ngoài ra vẫn hỗ trợ xuất/nhập file .json thủ công (kể cả file menu_mới_nhất_2.json từ app cũ).",
                                fontSize = 13.sp,
                                color = if (accessible) MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.9f) else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                "Dữ liệu hiện có: ${store.dvs.size} dịch vụ • ${store.gois.size} gói • ${store.khs.size} khách • ${store.nvs.size} KTV • ${store.luots.size} vé • ${store.tcs.size} sổ quỹ",
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                color = if (accessible) MaterialTheme.colorScheme.primary else SpaRosewood
                            )
                            Text(
                                text = "Trạng thái đám mây: ${store.cloudSyncStatus}",
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 12.sp,
                                color = if (store.isCloudConnected) spaSuccessTextColor() else spaDangerTextColor()
                            )
                            if (store.isCloudConnected) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Button(
                                        onClick = {
                                            store.dongBoKhoiPhucTuDamMayNgay { _, msg ->
                                                backupStatusMsg = msg
                                                Toast.makeText(context, msg, Toast.LENGTH_LONG).show()
                                            }
                                        },
                                        colors = spaSuccessButtonColors(),
                                        shape = RoundedCornerShape(10.dp),
                                        modifier = Modifier
                                            .weight(1f)
                                            .heightIn(min = 48.dp)
                                            .testTag("btn_admin_cloud_restore_now")
                                    ) {
                                        Text("Khôi phục từ Đám mây", fontWeight = FontWeight.Bold, fontSize = 12.sp, textAlign = TextAlign.Center)
                                    }
                                    OutlinedButton(
                                        onClick = {
                                            store.forcePushCurrentStateToCloud()
                                            Toast.makeText(
                                                context,
                                                "Đã đẩy toàn bộ dữ liệu từ máy Admin lên đám mây cho mọi máy nhân viên!",
                                                Toast.LENGTH_SHORT
                                            ).show()
                                        },
                                        shape = RoundedCornerShape(10.dp),
                                        modifier = Modifier
                                            .weight(1f)
                                            .heightIn(min = 48.dp)
                                            .testTag("btn_admin_force_cloud_push")
                                    ) {
                                        Text("Đẩy lên Đám mây", fontWeight = FontWeight.Bold, fontSize = 12.sp, textAlign = TextAlign.Center)
                                    }
                                }
                            }
                            Text(
                                text = "Sao lưu tự động qua Server Portal: ${if (store.lastServerBackupAt.isBlank()) "Chưa đồng bộ (hoạt động không cần Google)" else store.lastServerBackupAt}",
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 12.sp,
                                color = if (store.lastServerBackupAt.isNotBlank()) spaSuccessTextColor() else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Button(
                                    onClick = {
                                        backupStatusMsg = "Đang nén và đẩy dữ liệu cơ sở lên Server..."
                                        store.saoLuuLenServerPortal(silent = false) { _, msg ->
                                            backupStatusMsg = msg
                                            Toast.makeText(context, msg, Toast.LENGTH_LONG).show()
                                        }
                                    },
                                    colors = spaPrimaryButtonColors(),
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 48.dp)
                                        .testTag("btn_admin_server_backup_now")
                                ) {
                                    Text("☁️ Sao lưu lên Server", fontWeight = FontWeight.Bold, fontSize = 12.sp, textAlign = TextAlign.Center)
                                }
                                OutlinedButton(
                                    onClick = {
                                        backupStatusMsg = "Đang tải bản sao lưu gần nhất từ Server..."
                                        store.khoiPhucTuServerPortal { _, msg ->
                                            backupStatusMsg = msg
                                            Toast.makeText(context, msg, Toast.LENGTH_LONG).show()
                                        }
                                    },
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 48.dp)
                                        .testTag("btn_admin_server_restore_now")
                                ) {
                                    Text("⬇️ Khôi phục Server", fontWeight = FontWeight.Bold, fontSize = 12.sp, textAlign = TextAlign.Center)
                                }
                            }
                            OutlinedButton(
                                onClick = {
                                    scope.launch {
                                        store.disconnectGoogleCloudForSwitch()
                                        signInWithGoogleInteractive(
                                            activityContext = context,
                                            forceAccountPicker = true,
                                            onSignedIn = {
                                                store.startRealtimeCloudSync()
                                                val newEmail = store.cloudUserEmail.trim().lowercase()
                                                val rootAdmin = store.taiKhoans.firstOrNull { it.id == "tk_admin" }
                                                if (newEmail.isNotBlank() && rootAdmin != null) {
                                                    store.adminCapNhatTaiKhoanVaNhanVien(
                                                        tkId = rootAdmin.id,
                                                        hoTenMoi = rootAdmin.hoTen,
                                                        sdtDangNhapMoi = rootAdmin.username,
                                                        matKhauMoi = rootAdmin.matKhauHienThi.ifBlank { DEFAULT_ADMIN_PASS },
                                                        emailMoi = newEmail
                                                    )
                                                }
                                                backupStatusMsg = "Đã đổi sang Gmail ${store.cloudUserEmail} và giữ nguyên 100% dữ liệu tiệm!"
                                                Toast.makeText(context, backupStatusMsg, Toast.LENGTH_LONG).show()
                                            },
                                            onError = { err ->
                                                Toast.makeText(context, err, Toast.LENGTH_LONG).show()
                                            }
                                        )
                                    }
                                },
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp)
                                    .testTag("btn_backup_switch_google_account")
                            ) {
                                Text(
                                    "🔁 ĐỔI TÀI KHOẢN GOOGLE (GMAIL) CỦA ADMIN",
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 12.sp,
                                    color = if (accessible) MaterialTheme.colorScheme.primary else SpaRosewoodDark,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }

                    if (backupStatusMsg.isNotBlank()) {
                        Card(
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                            modifier = Modifier
                                .fillMaxWidth()
                                .semantics { liveRegion = LiveRegionMode.Polite }
                        ) {
                            Text(
                                text = backupStatusMsg,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                color = spaSuccessTextColor(),
                                modifier = Modifier.padding(14.dp)
                            )
                        }
                    }

                    // KHỐI 1: XUẤT TẤT CẢ DỮ LIỆU RA FILE BACKUP JSON
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                "1. Xuất toàn bộ dữ liệu ra File Backup (.json)",
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp,
                                color = spaTitleColor()
                            )
                            Text(
                                "Xuất tất cả Khách hàng, Dịch vụ, Gói liệu trình, Nhân viên, Vé phục vụ, Sổ quỹ và Tài khoản ra file JSON để lưu trữ hoặc chuyển máy.",
                                fontSize = 13.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )

                            Button(
                                onClick = {
                                    val defaultFileName = "backup_khiem_thi_viet_${todayDateStr()}.json"
                                    exportBackupLauncher.launch(defaultFileName)
                                },
                                colors = spaPrimaryButtonColors(),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 52.dp)
                                    .semantics {
                                        contentDescription = "Xuất tất cả dữ liệu ra file JSON lưu vào bộ nhớ điện thoại"
                                    }
                                    .testTag("btn_export_backup_file")
                            ) {
                                Icon(Icons.Default.FileDownload, contentDescription = null)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("XUẤT FILE BACKUP (.JSON)", fontWeight = FontWeight.Bold, fontSize = 15.sp, textAlign = TextAlign.Center)
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OutlinedButton(
                                    onClick = {
                                        val json = store.xuatDuLieuBackupJson()
                                        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                                        clipboard?.setPrimaryClip(ClipData.newPlainText("Backup JSON Khiếm Thị Việt", json))
                                        backupStatusMsg = "Đã sao chép toàn bộ mã JSON Backup vào bộ nhớ tạm!"
                                        Toast.makeText(context, backupStatusMsg, Toast.LENGTH_SHORT).show()
                                    },
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 48.dp)
                                ) {
                                    Icon(Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Sao chép JSON", fontWeight = FontWeight.Bold, fontSize = 13.sp, textAlign = TextAlign.Center)
                                }

                                OutlinedButton(
                                    onClick = {
                                        val json = store.xuatDuLieuBackupJson()
                                        sharePlainText(
                                            context,
                                            "Backup Khiếm Thị Việt (${todayDateStr()})",
                                            json
                                        )
                                    },
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 48.dp)
                                ) {
                                    Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Chia sẻ Zalo / Lưu", fontWeight = FontWeight.Bold, fontSize = 13.sp, textAlign = TextAlign.Center)
                                }
                            }
                        }
                    }

                    // KHỐI 2: NHẬP TẤT CẢ DỮ LIỆU TỪ FILE BACKUP (.JSON) HOẶC DÁN MÃ JSON
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                "2. Nhập dữ liệu từ File Backup (.json) cũ hoặc mới",
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp,
                                color = spaTitleColor()
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = if (ghiDeToanBoKhiNhap) "Chế độ: Ghi đè theo các mục có trong file" else "Chế độ: Gộp thêm vào dữ liệu hiện có",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp,
                                        color = spaAccentTextColor()
                                    )
                                    Text(
                                        text = "Nếu file chỉ có Dịch vụ & Gói (như menu_mới_nhất_2.json) thì danh sách Khách hàng & Nhân viên hiện tại vẫn được giữ nguyên an toàn.",
                                        fontSize = 12.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Switch(
                                    checked = ghiDeToanBoKhiNhap,
                                    onCheckedChange = { ghiDeToanBoKhiNhap = it }
                                )
                            }

                            Button(
                                onClick = {
                                    importBackupLauncher.launch(arrayOf("application/json", "text/plain", "*/*"))
                                },
                                colors = spaSuccessButtonColors(),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 52.dp)
                                    .semantics {
                                        contentDescription = "Chọn file Backup chấm json từ điện thoại để nhập toàn bộ dữ liệu vào ứng dụng"
                                    }
                                    .testTag("btn_import_backup_file")
                            ) {
                                Icon(Icons.Default.FileUpload, contentDescription = null)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("CHỌN FILE BACKUP (.JSON) ĐỂ NHẬP", fontWeight = FontWeight.Bold, fontSize = 15.sp, textAlign = TextAlign.Center)
                            }

                            OutlinedButton(
                                onClick = {
                                    val msg = store.napMenuChuanTuFileBackupCu()
                                    backupStatusMsg = msg
                                    Toast.makeText(context, msg, Toast.LENGTH_LONG).show()
                                },
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp)
                                    .testTag("btn_restore_menu_moi_nhat_2")
                            ) {
                                Text(
                                    "Khôi phục ngay 10 Dịch vụ & 3 Gói từ menu_mới_nhất_2.json",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp,
                                    textAlign = TextAlign.Center
                                )
                            }

                            HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))

                            Text(
                                "Hoặc dán trực tiếp nội dung JSON Backup vào ô dưới đây:",
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 13.sp
                            )
                            OutlinedTextField(
                                value = pasteJsonInput,
                                onValueChange = { pasteJsonInput = it },
                                label = { Text("Dán nội dung file JSON Backup (cũ hoặc mới)") },
                                placeholder = { Text("{\"dvs\": [...], \"gois\": [...], \"khs\": [...]}") },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 100.dp, max = 180.dp)
                                    .testTag("input_paste_backup_json")
                            )
                            Button(
                                onClick = {
                                    val res = store.nhapDuLieuTuJsonBackup(pasteJsonInput, ghiDeToanBoKhiNhap)
                                    val msg = res.fold(
                                        onSuccess = {
                                            pasteJsonInput = ""
                                            it
                                        },
                                        onFailure = { "Lỗi định dạng JSON: ${it.message}" }
                                    )
                                    backupStatusMsg = msg
                                    Toast.makeText(context, msg, Toast.LENGTH_LONG).show()
                                },
                                enabled = pasteJsonInput.isNotBlank(),
                                colors = spaPrimaryButtonColors(),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp)
                                    .testTag("btn_submit_paste_backup")
                            ) {
                                Text("NHẬP DỮ LIỆU TỪ ĐOẠN JSON ĐÃ DÁN", fontWeight = FontWeight.Bold, fontSize = 14.sp, textAlign = TextAlign.Center)
                            }
                        }
                    }

                    if (store.currentUser.isAdmin()) {
                        Card(
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(containerColor = spaDangerSurfaceColor()),
                            border = BorderStroke(1.5.dp, if (accessible) MaterialTheme.colorScheme.error else SpaDanger.copy(alpha = 0.7f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    "🗑️ VÙNG NGUY HIỂM: XÓA TẤT CẢ DỮ LIỆU APP (CHỈ ADMIN)",
                                    fontWeight = FontWeight.ExtraBold,
                                    color = spaDangerOnSurfaceColor(),
                                    fontSize = 15.sp
                                )
                                Text(
                                    "Xóa sạch toàn bộ dữ liệu trên cả máy và Cloud (Vé, Gói liệu trình, Khách hàng, KTV, Dịch vụ, Sổ quỹ, Lịch sử AI), chỉ giữ lại duy nhất tài khoản Admin đang đăng nhập. Yêu cầu mật khẩu Admin và xác nhận lại 3 lần.",
                                    fontSize = 12.sp,
                                    color = if (accessible) MaterialTheme.colorScheme.onErrorContainer else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Button(
                                    onClick = {
                                        adminPasswordForWipe = ""
                                        wipeErrorMsg = null
                                        wipeStep = 1
                                    },
                                    colors = spaDangerButtonColors(),
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 48.dp)
                                        .testTag("btn_wipe_all_app_data")
                                ) {
                                    Icon(Icons.Default.Delete, contentDescription = null)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        "XÓA TẤT CẢ DỮ LIỆU ỨNG DỤNG",
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 14.sp,
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(72.dp))
                }
            }
            3 -> {
                DevConsoleSubTab(store = store)
            }
        }
    }

    if (store.currentUser.isAdmin() && wipeStep in 1..3) {
        AlertDialog(
            onDismissRequest = { wipeStep = 0 },
            title = {
                Text(
                    when (wipeStep) {
                        1 -> "⚠️ Xác nhận Lần 1/3: Nhập mật khẩu Admin"
                        2 -> "⚠️ Xác nhận Lần 2/3: Kiểm tra phạm vi xóa"
                        else -> "🚨 Xác nhận Lần Cuối (3/3): Xóa vĩnh viễn"
                    },
                    fontWeight = FontWeight.ExtraBold,
                    color = spaDangerTextColor(),
                    fontSize = 17.sp
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    when (wipeStep) {
                        1 -> {
                            Text(
                                "Chỉ duy nhất Admin mới được thực hiện chức năng này. Vui lòng nhập mật khẩu Admin hiện tại để mở khóa bước xác nhận tiếp theo:",
                                fontSize = 13.sp
                            )
                            OutlinedTextField(
                                value = adminPasswordForWipe,
                                onValueChange = {
                                    adminPasswordForWipe = it
                                    wipeErrorMsg = null
                                },
                                label = { Text("Mật khẩu Admin hiện tại") },
                                singleLine = true,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("input_wipe_admin_password")
                            )
                        }
                        2 -> {
                            Text(
                                "Bạn đang chuẩn bị xóa sạch toàn bộ dữ liệu hiện có:\n" +
                                    "• Vé & Lịch sử vé: ${store.luots.size} vé\n" +
                                    "• Khách hàng & Gói: ${store.khs.size} khách, ${store.dks.size} thẻ gói\n" +
                                    "• Nhân viên KTV: ${store.nvs.size} KTV\n" +
                                    "• Menu Dịch vụ & Gói mẫu: ${store.dvs.size} dịch vụ, ${store.gois.size} gói\n" +
                                    "• Sổ quỹ Thu/Chi: ${store.tcs.size} giao dịch\n\n" +
                                    "Bạn có chắc chắn muốn tiếp tục sang bước xác nhận cuối cùng (3/3) không?",
                                fontSize = 13.sp
                            )
                        }
                        3 -> {
                            Text(
                                "ĐÂY LÀ XÁC NHẬN LẦN THỨ 3 (LẦN CUỐI CÙNG)!\n\n" +
                                    "Sau khi bấm nút 'XÓA SẠCH VĨNH VIỄN (3/3)', toàn bộ dữ liệu trên máy và trên Cloud sẽ bị xóa trắng ngay lập tức (chỉ giữ lại tài khoản Admin của bạn).",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = spaDangerTextColor()
                            )
                        }
                    }
                    if (wipeErrorMsg != null) {
                        Text(
                            text = wipeErrorMsg!!,
                            color = spaDangerTextColor(),
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        when (wipeStep) {
                            1 -> {
                                if (store.xacThucMatKhauAdminHienTai(adminPasswordForWipe)) {
                                    wipeErrorMsg = null
                                    wipeStep = 2
                                } else {
                                    wipeErrorMsg = "Mật khẩu Admin không đúng! Vui lòng kiểm tra lại."
                                }
                            }
                            2 -> {
                                wipeErrorMsg = null
                                wipeStep = 3
                            }
                            3 -> {
                                val res = store.xoaTatCaDuLieuUngDungAdmin(adminPasswordForWipe)
                                res.fold(
                                    onSuccess = { msg ->
                                        wipeStep = 0
                                        backupStatusMsg = msg
                                        Toast.makeText(context, msg, Toast.LENGTH_LONG).show()
                                    },
                                    onFailure = { err ->
                                        wipeErrorMsg = err.message ?: "Không thể xóa dữ liệu."
                                    }
                                )
                            }
                        }
                    },
                    colors = spaDangerButtonColors(),
                    modifier = Modifier.heightIn(min = 48.dp).testTag("btn_confirm_wipe_step")
                ) {
                    Text(
                        when (wipeStep) {
                            1 -> "Xác nhận Lần 1/3 ➔"
                            2 -> "Xác nhận Lần 2/3 ➔"
                            else -> "XÓA SẠCH VĨNH VIỄN (3/3)"
                        },
                        fontWeight = FontWeight.ExtraBold,
                        textAlign = TextAlign.Center
                    )
                }
            },
            dismissButton = {
                OutlinedButton(
                    onClick = { wipeStep = 0 },
                    modifier = Modifier.heightIn(min = 48.dp).testTag("btn_cancel_wipe_step")
                ) {
                    Text("Hủy bỏ")
                }
            }
        )
    }

    if (showApkInstallGuideDialog) {
        AlertDialog(
            onDismissRequest = { showApkInstallGuideDialog = false },
            title = {
                Text(
                    "Hướng dẫn cài APK từ file ZIP & Cài cho máy Nhân viên",
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 17.sp,
                    color = spaTitleColor()
                )
            },
            text = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 400.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        "1. Vì sao không cần dùng Code Assist (module.toml)?",
                        fontWeight = FontWeight.Bold,
                        color = spaAccentTextColor()
                    )
                    Text(
                        "Code Assist trên điện thoại chỉ nhận cấu trúc module.toml cũ và không biên dịch được dự án chuẩn Jetpack Compose + Firebase Cloud mới. Do đó hệ thống đã biên dịch sẵn file .apk hoàn chỉnh ngay trong file ZIP cho bạn.",
                        fontSize = 13.sp
                    )

                    Text(
                        "2. Cách cài đặt từ file ZIP trên máy chính:",
                        fontWeight = FontWeight.Bold,
                        color = spaAccentTextColor()
                    )
                    Text(
                        "• Bước 1: Mở ứng dụng Quản lý File (hoặc ZArchiver) trên điện thoại và giải nén file .zip vừa tải về.\n" +
                            "• Bước 2: Ngay ở ngoài cùng thư mục giải nén (hoặc trong thư mục CAI_DAT_APK), chạm vào file KhiemThiViet-CaiDat.apk để cài đặt ngay.",
                        fontSize = 13.sp
                    )

                    Text(
                        "3. Cách cài và đồng bộ cho máy Nhân viên:",
                        fontWeight = FontWeight.Bold,
                        color = spaSuccessTextColor()
                    )
                    Text(
                        "• Bước 1: Trên máy Admin, bấm nút 'Gửi file APK cài đặt' để gửi file KhiemThiViet-CaiDat.apk qua Zalo/Quick Share cho máy nhân viên cài đặt.\n" +
                            "• Bước 2: Máy nhân viên mở app, bấm 'Kết nối Đám mây Google' 1 lần bằng Gmail của nhân viên để tải danh sách tài khoản thời gian thực từ máy chủ.\n" +
                            "• Bước 3: Nhập SĐT (hoặc Gmail) và Mật khẩu do Admin đã tạo để đăng nhập.",
                        fontSize = 13.sp
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        showApkInstallGuideDialog = false
                        shareInstalledApkFile(context)
                    },
                    colors = spaSuccessButtonColors(),
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Gửi APK ngay")
                }
            },
            dismissButton = {
                TextButton(onClick = { showApkInstallGuideDialog = false }, modifier = Modifier.heightIn(min = 48.dp)) {
                    Text("Đóng")
                }
            }
        )
    }

    // Hộp thoại Tạo Tài khoản Nhân viên mới (Chỉ Admin)
    if (showCreateAccountDialog) {
        var ten by remember { mutableStateOf("") }
        var gt by remember { mutableStateOf("Nam") }
        var sdt by remember { mutableStateOf("") }
        var matKhau by remember { mutableStateOf("123456") }
        var emailNv by remember { mutableStateOf("") }
        var gc by remember { mutableStateOf("") }
        var capMacAdmin by remember { mutableStateOf(false) }

        AlertDialog(
            onDismissRequest = { showCreateAccountDialog = false },
            title = { Text("Tạo Tài khoản Nhân viên Mới", fontWeight = FontWeight.Bold) },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        "Số điện thoại của nhân viên sẽ là Tên đăng nhập. Bạn có thể nhập thêm Gmail trên máy nhân viên (không bắt buộc) để khi máy nhân viên kết nối Gmail đó sẽ tự động nhận diện tài khoản ngay!",
                        fontSize = 12.sp,
                        color = spaSuccessTextColor(),
                        fontWeight = FontWeight.SemiBold
                    )
                    OutlinedTextField(
                        value = ten,
                        onValueChange = { ten = it },
                        label = { Text("Họ tên nhân viên KTV") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = sdt,
                        onValueChange = { sdt = it },
                        label = { Text("Số điện thoại hoặc Tên đăng nhập") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = matKhau,
                        onValueChange = { matKhau = it },
                        label = { Text("Mật khẩu cấp cho nhân viên") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = emailNv,
                        onValueChange = { emailNv = it },
                        label = { Text("Gmail trên máy nhân viên (Tùy chọn)") },
                        placeholder = { Text("vd: nhanvien@gmail.com") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("Nam", "Nữ").forEach { g ->
                            FilterChip(selected = gt == g, onClick = { gt = g }, label = { Text(g) })
                        }
                    }
                    OutlinedTextField(
                        value = gc,
                        onValueChange = { gc = it },
                        label = { Text("Chuyên môn / Ghi chú") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Cấp quyền ngang bằng Admin (Mác Admin)", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                        Switch(checked = capMacAdmin, onCheckedChange = { capMacAdmin = it })
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (ten.isNotBlank() && sdt.isNotBlank()) {
                            val passFinal = matKhau.ifBlank { "123456" }
                            val nv = store.themNhanVien(
                                ten = ten,
                                gt = gt,
                                sdt = sdt,
                                gc = gc,
                                matKhauKhoiTao = passFinal,
                                laAdmin = capMacAdmin,
                                email = emailNv
                            )
                            if (nv != null) {
                                store.forcePushCurrentStateToCloud()
                                Toast.makeText(
                                    context,
                                    "Đã tạo & đồng bộ đám mây TK ${nv.ten} (${if (nv.sdt.all { it.isDigit() }) "SĐT" else "Tài khoản"}: ${nv.sdt}, MK: $passFinal)",
                                    Toast.LENGTH_LONG
                                ).show()
                                showCreateAccountDialog = false
                            }
                        } else {
                            Toast.makeText(context, "Vui lòng nhập Họ tên và Số điện thoại / Tên đăng nhập!", Toast.LENGTH_SHORT).show()
                        }
                    },
                    colors = spaPrimaryButtonColors(),
                    modifier = Modifier.heightIn(min = 48.dp)
                ) { Text("Tạo & Đồng bộ") }
            },
            dismissButton = { TextButton(onClick = { showCreateAccountDialog = false }, modifier = Modifier.heightIn(min = 48.dp)) { Text("Hủy") } }
        )
    }

    // Hộp thoại Admin sửa hộ thông tin, số điện thoại đăng nhập & mật khẩu cho nhân viên
    tkBeingEdited?.let { tk ->
        val linkedNv = store.nvs.firstOrNull { it.id == tk.nvId }
        var tenMoi by remember(tk.id) { mutableStateOf(tk.hoTen) }
        var sdtMoi by remember(tk.id) { mutableStateOf(tk.username) }
        var matKhauMoi by remember(tk.id) { mutableStateOf(tk.matKhauHienThi.ifBlank { "123456" }) }
        var emailMoi by remember(tk.id) { mutableStateOf(tk.email) }
        var gtMoi by remember(tk.id) { mutableStateOf(linkedNv?.gt ?: "Nam") }
        var gcMoi by remember(tk.id) { mutableStateOf(linkedNv?.gc ?: "") }

        AlertDialog(
            onDismissRequest = { tkBeingEdited = null },
            title = { Text("Sửa Tài khoản: ${tk.hoTen}", fontWeight = FontWeight.Bold) },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedTextField(
                        value = tenMoi,
                        onValueChange = { tenMoi = it },
                        label = { Text("Họ tên") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = sdtMoi,
                        onValueChange = { sdtMoi = it },
                        label = { Text("Số điện thoại hoặc Tên đăng nhập") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = matKhauMoi,
                        onValueChange = { matKhauMoi = it },
                        label = { Text("Mật khẩu mới") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = emailMoi,
                        onValueChange = { emailMoi = it },
                        label = { Text("Gmail trên máy nhân viên (Tùy chọn)") },
                        placeholder = { Text("vd: nhanvien@gmail.com") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    if (linkedNv != null) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf("Nam", "Nữ").forEach { g ->
                                FilterChip(selected = gtMoi == g, onClick = { gtMoi = g }, label = { Text(g) })
                            }
                        }
                        OutlinedTextField(
                            value = gcMoi,
                            onValueChange = { gcMoi = it },
                            label = { Text("Chuyên môn / Ghi chú") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val ok = store.adminCapNhatTaiKhoanVaNhanVien(
                            tkId = tk.id,
                            hoTenMoi = tenMoi,
                            sdtDangNhapMoi = sdtMoi,
                            matKhauMoi = matKhauMoi,
                            gtMoi = gtMoi,
                            ghiChuMoi = gcMoi,
                            emailMoi = emailMoi
                        )
                        if (ok) {
                            store.forcePushCurrentStateToCloud()
                            Toast.makeText(context, "Đã cập nhật & đồng bộ tài khoản $tenMoi!", Toast.LENGTH_SHORT).show()
                            tkBeingEdited = null
                        } else {
                            Toast.makeText(context, "Số điện thoại bị trống hoặc trùng lặp!", Toast.LENGTH_SHORT).show()
                        }
                    },
                    colors = spaPrimaryButtonColors(),
                    modifier = Modifier.heightIn(min = 48.dp)
                ) { Text("Lưu & Đồng bộ") }
            },
            dismissButton = { TextButton(onClick = { tkBeingEdited = null }, modifier = Modifier.heightIn(min = 48.dp)) { Text("Hủy") } }
        )
    }

    // Hộp thoại xác nhận xóa tài khoản nhân viên
    tkConfirmDelete?.let { tk ->
        AlertDialog(
            onDismissRequest = { tkConfirmDelete = null },
            title = { Text("Xóa Tài khoản & Nhân viên?", fontWeight = FontWeight.Bold) },
            text = {
                Text("Bạn có chắc chắn muốn xóa tài khoản và nhân viên ${tk.hoTen} (SĐT: ${tk.username}) khỏi hệ thống?")
            },
            confirmButton = {
                Button(
                    onClick = {
                        store.xoaTaiKhoanTheoId(tk.id)
                        Toast.makeText(context, "Đã xóa tài khoản ${tk.hoTen}", Toast.LENGTH_SHORT).show()
                        tkConfirmDelete = null
                    },
                    colors = spaDangerButtonColors(),
                    modifier = Modifier.heightIn(min = 48.dp)
                ) { Text("Xác nhận xóa") }
            },
            dismissButton = { TextButton(onClick = { tkConfirmDelete = null }, modifier = Modifier.heightIn(min = 48.dp)) { Text("Hủy") } }
        )
    }
}

