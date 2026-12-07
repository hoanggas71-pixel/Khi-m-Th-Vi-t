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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.res.painterResource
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
// DIALOG TÀI KHOẢN: TÁCH BIỆT HOÀN TOÀN NHÂN VIÊN VÀ ADMIN
// Nhân viên không thể tự ý chuyển sang Admin nếu không nhập đúng SĐT + Mật khẩu!
// =========================================================================
@Composable
fun AccountSwitchDialog(
    store: SpaStore,
    onGoToAdminPermissionTab: () -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val current = store.currentUser
    val isCurrentAdmin = current.isAdmin()

    var phoneInput by remember { mutableStateOf("") }
    var passwordInput by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Tài khoản đang đăng nhập", fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (current != null) {
                    val accessible = isAccessibleContrastTheme()
                    Card(
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier
                                .padding(14.dp)
                                .semantics(mergeDescendants = true) {
                                    contentDescription = "Đang đăng nhập: ${current.hoTen}, số điện thoại ${current.username}, ${if (isCurrentAdmin) "có mác Admin" else "tài khoản nhân viên"}."
                                }
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(current.hoTen, fontWeight = FontWeight.ExtraBold, fontSize = 16.sp)
                                if (isCurrentAdmin) {
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Surface(
                                        color = if (accessible) MaterialTheme.colorScheme.secondary else SpaChampagne,
                                        shape = RoundedCornerShape(6.dp)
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
                            Text(
                                "SĐT đăng nhập: ${current.username}",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = if (accessible) MaterialTheme.colorScheme.onPrimaryContainer else SpaRosewoodDark
                            )
                            Text(
                                if (isCurrentAdmin) "Quyền hạn: Toàn quyền quản trị (Admin)"
                                else "Quyền hạn: Nhân viên (Cần sửa SĐT/mật khẩu vui lòng nhờ Admin sửa hộ)",
                                fontSize = 12.sp,
                                color = if (accessible) MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.9f) else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                if (isCurrentAdmin) {
                    Button(
                        onClick = onGoToAdminPermissionTab,
                        colors = spaPrimaryButtonColors(),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                    ) {
                        Icon(Icons.Default.AdminPanelSettings, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Mở Tab Quyền hạn & Quản lý Tài khoản", fontWeight = FontWeight.Bold, fontSize = 13.sp, textAlign = TextAlign.Center)
                    }
                }

                HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))

                Text(
                    "Đăng nhập sang tài khoản khác (Nhập Số điện thoại & Mật khẩu):",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold
                )
                OutlinedTextField(
                    value = phoneInput,
                    onValueChange = { phoneInput = it },
                    label = { Text("Số điện thoại đăng nhập") },
                    placeholder = { Text("VD: 0912345678") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = passwordInput,
                    onValueChange = { passwordInput = it },
                    label = { Text("Mật khẩu") },
                    placeholder = { Text("VD: 123456") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedButton(
                    onClick = {
                        store.logout()
                        onDismiss()
                    },
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .semantics {
                            contentDescription = "Đăng xuất khỏi tài khoản hiện tại để quay về màn hình đăng nhập"
                        }
                ) {
                    Text("Đăng xuất khỏi máy này", color = spaDangerTextColor(), fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (phoneInput.isNotBlank() && passwordInput.isNotBlank()) {
                        val ok = store.login(phoneInput, passwordInput)
                        if (ok) {
                            Toast.makeText(
                                context,
                                "Đã chuyển sang tài khoản ${store.currentUser?.hoTen}!",
                                Toast.LENGTH_SHORT
                            ).show()
                            onDismiss()
                        } else {
                            Toast.makeText(context, "Sai số điện thoại hoặc mật khẩu!", Toast.LENGTH_SHORT).show()
                        }
                    } else {
                        onDismiss()
                    }
                },
                colors = spaPrimaryButtonColors(),
                modifier = Modifier.heightIn(min = 48.dp)
            ) {
                Text(if (phoneInput.isNotBlank()) "Đăng nhập" else "Đóng")
            }
        },
        dismissButton = {
            if (phoneInput.isNotBlank()) {
                TextButton(onClick = onDismiss, modifier = Modifier.heightIn(min = 48.dp)) { Text("Đóng") }
            }
        }
    )
}

@Composable
fun GlobalMaintenanceScreen(
    store: SpaStore,
    user: TaiKhoan?
) {
    val context = LocalContext.current
    val isOwnerOrAdmin = user?.isAdmin() == true || user?.isOwner() == true
    val maintenanceMsg = store.globalMaintenanceMessage.ifBlank {
        "Hệ thống đang bảo trì nâng cấp kỹ thuật định kỳ để nâng cao chất lượng dịch vụ."
    }

    val accessible = isAccessibleContrastTheme()
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(if (accessible) MaterialTheme.colorScheme.background else Color(0xFF1A1A2E))
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(24.dp)
            .semantics(mergeDescendants = true) {
                heading()
                contentDescription = if (isOwnerOrAdmin) {
                    "Hệ thống đang bảo trì toàn diện. $maintenanceMsg. Bạn có thể bấm nút Liên hệ Kỹ thuật Dev qua Zalo để được hỗ trợ trực tiếp."
                } else {
                    "Hệ thống đang bảo trì, vui lòng liên hệ Chủ Spa."
                }
            },
        contentAlignment = Alignment.Center
    ) {
        Card(
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = if (accessible) spaCardBorder() else null,
            elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Surface(
                    color = if (accessible) MaterialTheme.colorScheme.secondaryContainer else Color(0xFFFF9800).copy(alpha = 0.15f),
                    shape = CircleShape,
                    modifier = Modifier.size(72.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text("🛠️", fontSize = 36.sp)
                    }
                }

                Text(
                    text = "HỆ THỐNG ĐANG BẢO TRÌ",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.ExtraBold,
                    color = spaTitleColor(),
                    textAlign = TextAlign.Center
                )

                if (isOwnerOrAdmin) {
                    // Màn hình dành cho Chủ Spa / Admin
                    Text(
                        text = maintenanceMsg,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        textAlign = TextAlign.Center,
                        lineHeight = 22.sp
                    )

                    Surface(
                        color = if (accessible) MaterialTheme.colorScheme.primaryContainer else SpaChampagne.copy(alpha = 0.25f),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "💡 Khi kỹ thuật viên Dev hoàn tất bảo trì trên hệ thống, ứng dụng sẽ tự động mở lại bình thường mà không cần đăng nhập lại.",
                            style = MaterialTheme.typography.bodySmall,
                            color = if (accessible) MaterialTheme.colorScheme.onPrimaryContainer else SpaRosewood,
                            modifier = Modifier.padding(12.dp),
                            textAlign = TextAlign.Center
                        )
                    }

                    Button(
                        onClick = {
                            runCatching {
                                val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://zalo.me/0397772963")).apply {
                                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                }
                                context.startActivity(intent)
                            }.onFailure {
                                Toast.makeText(context, "Hotline/Zalo Kỹ thuật Dev: 0397772963", Toast.LENGTH_LONG).show()
                            }
                        },
                        colors = spaPrimaryButtonColors(),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .semantics {
                                contentDescription = "Liên hệ Kỹ thuật Dev qua Zalo"
                            }
                            .testTag("btn_contact_dev_zalo")
                    ) {
                        Text("💬 LIÊN HỆ KỸ THUẬT DEV QUA ZALO", fontWeight = FontWeight.Bold, fontSize = 14.sp, textAlign = TextAlign.Center)
                    }
                } else {
                    // Màn hình dành cho Kỹ thuật viên (KTV)
                    Text(
                        text = "Hệ thống đang bảo trì, vui lòng liên hệ Chủ Spa.",
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface,
                        textAlign = TextAlign.Center,
                        lineHeight = 24.sp
                    )

                    Surface(
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "Ứng dụng sẽ tự động mở lại ngay khi Chủ Spa và hệ thống kết thúc thời gian bảo trì định kỳ.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(12.dp),
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun TenantLockedScreen(
    store: SpaStore,
    onDismissDev: (() -> Unit)? = null
) {
    val context = LocalContext.current
    val isDev = store.currentUser?.isDev() == true

    val accessible = isAccessibleContrastTheme()
    val lockedTextColor = if (accessible) MaterialTheme.colorScheme.onBackground else Color.White
    val lockedWarnColor = if (accessible) MaterialTheme.colorScheme.secondary else Color(0xFFFFD93D)
    val lockedErrColor = if (accessible) MaterialTheme.colorScheme.error else Color(0xFFFF6B6B)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(if (accessible) MaterialTheme.colorScheme.background else Color(0xFF1a1a2e))
            .verticalScroll(rememberScrollState())
            .semantics { contentDescription = "Tài khoản bị khóa. Vui lòng liên hệ hỗ trợ để gia hạn." },
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier.padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Lock,
                contentDescription = null,
                tint = lockedErrColor,
                modifier = Modifier.size(80.dp)
            )
            Text(
                text = "Tài Khoản Tạm Thời Bị Khóa",
                style = MaterialTheme.typography.headlineSmall,
                color = lockedTextColor,
                textAlign = TextAlign.Center,
                fontWeight = FontWeight.Bold
            )
            if (store.tenantLockReason.isNotBlank()) {
                Text(
                    text = store.tenantLockReason,
                    style = MaterialTheme.typography.bodyMedium,
                    color = lockedWarnColor,
                    textAlign = TextAlign.Center
                )
            }
            HorizontalDivider(color = lockedTextColor.copy(alpha = 0.25f))
            Text(
                text = "Vui lòng quét mã VietQR bên dưới để gia hạn gói dịch vụ, hoặc liên hệ hotline hỗ trợ.",
                style = MaterialTheme.typography.bodySmall,
                color = lockedTextColor.copy(alpha = 0.85f),
                textAlign = TextAlign.Center
            )
            if (store.tenantLockQrUrl.isNotBlank()) {
                // Hiển thị URL thanh toán
                Card(
                    colors = CardDefaults.cardColors(containerColor = if (accessible) MaterialTheme.colorScheme.surface else Color.White),
                    border = if (accessible) spaCardBorder() else null,
                    modifier = Modifier.padding(8.dp)
                ) {
                    Text(
                        text = "🔗 ${store.tenantLockQrUrl}",
                        modifier = Modifier.padding(12.dp),
                        style = MaterialTheme.typography.bodySmall,
                        color = if (accessible) MaterialTheme.colorScheme.onSurface else Color.Black
                    )
                }
            }

            // Ghi chú nhắc nhở chụp màn hình thanh toán
            Card(
                colors = CardDefaults.cardColors(containerColor = if (accessible) MaterialTheme.colorScheme.surfaceVariant else Color(0xFF2C2C4E)),
                border = if (accessible) spaCardBorder() else null,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth().semantics(mergeDescendants = true) {
                    contentDescription = "Lưu ý sau khi thanh toán: Quý khách vui lòng chụp lại màn hình giao dịch chuyển khoản thành công và liên hệ nhà phát triển qua Zalo để được kích hoạt sử dụng tức thì."
                }
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("📸 LƯU Ý SAU KHI THANH TOÁN:", color = lockedWarnColor, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    Text(
                        "Quý khách vui lòng chụp lại màn hình giao dịch chuyển khoản thành công và liên hệ nhà phát triển qua Zalo (0397772963) để được xác nhận và kích hoạt ngày dùng tức thì!",
                        color = if (accessible) MaterialTheme.colorScheme.onSurfaceVariant else Color.White.copy(alpha = 0.9f),
                        fontSize = 12.sp,
                        lineHeight = 18.sp
                    )
                }
            }

            // Thoát góc nhìn cơ sở dành cho Super Admin Developer
            if (isDev || onDismissDev != null) {
                Button(
                    onClick = {
                        if (onDismissDev != null) {
                            onDismissDev()
                        } else {
                            store.devSwitchTenantContext(null)
                        }
                    },
                    colors = if (accessible) spaPrimaryButtonColors() else ButtonDefaults.buttonColors(containerColor = Color(0xFF4A90E2), contentColor = Color.White),
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Thoát góc nhìn Spa (Về Bàn điều khiển Dev)", textAlign = TextAlign.Center)
                }
            }

            OutlinedButton(
                onClick = {
                    runCatching {
                        val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://zalo.me/0397772963")).apply {
                            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                        }
                        context.startActivity(intent)
                    }.onFailure {
                        Toast.makeText(context, "Hotline/Zalo hỗ trợ: 0397772963", Toast.LENGTH_LONG).show()
                    }
                },
                colors = ButtonDefaults.outlinedButtonColors(contentColor = lockedTextColor),
                border = BorderStroke(1.dp, lockedTextColor.copy(alpha = 0.6f)),
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .semantics {
                        contentDescription = "Liên hệ hỗ trợ qua Zalo nhà phát triển"
                    }
            ) {
                Icon(Icons.Default.Phone, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(8.dp))
                Text("Liên hệ hỗ trợ (Zalo)", textAlign = TextAlign.Center)
            }

            if (isDev) {
                Button(
                    onClick = {
                        store.devToggleLockTenant(store.currentTenantId, false, "Mở khóa bởi Super Admin")
                    },
                    colors = if (accessible) spaSuccessButtonColors() else ButtonDefaults.buttonColors(containerColor = Color(0xFF4CAF50), contentColor = Color.White),
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Text(
                        "👑 Mở khóa ngay (Quyền Super Admin)",
                        color = if (accessible) MaterialTheme.colorScheme.onTertiary else Color.White,
                        textAlign = TextAlign.Center
                    )
                }
            }

            TextButton(
                onClick = { store.logout() },
                colors = ButtonDefaults.textButtonColors(contentColor = lockedTextColor.copy(alpha = 0.85f)),
                modifier = Modifier.heightIn(min = 48.dp)
            ) {
                Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text("Đăng xuất tài khoản")
            }
        }
    }
}

/**
 * Màn hình chờ khởi động với icon ứng dụng đặt chính giữa màn hình,
 * khớp vị trí và kích thước với native launch_splash để chuyển mượt khi mở app.
 */
@Composable
fun SpaAppLaunchSplashOverlay() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .semantics(mergeDescendants = true) {
                contentDescription = "Đang mở ứng dụng Khiếm Thị Việt, vui lòng chờ giây lát"
            },
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.padding(horizontal = 24.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(104.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .background(
                        Brush.linearGradient(
                            colors = listOf(Color(0xFF0F7A5F), Color(0xFF064E3B))
                        )
                    )
                    .border(
                        width = 1.dp,
                        color = Color(0xFFF5C469).copy(alpha = 0.45f),
                        shape = RoundedCornerShape(24.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(id = R.drawable.ic_launcher_foreground),
                    contentDescription = null,
                    modifier = Modifier.fillMaxSize()
                )
            }
            Spacer(modifier = Modifier.height(20.dp))
            Text(
                text = "KHIẾM THỊ VIỆT",
                fontSize = 18.sp,
                fontWeight = FontWeight.ExtraBold,
                color = spaTitleColor(),
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Đang khởi động...",
                fontSize = 13.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(14.dp))
            CircularProgressIndicator(
                modifier = Modifier.size(24.dp),
                strokeWidth = 2.5.dp,
                color = spaAccentTextColor()
            )
        }
    }
}

