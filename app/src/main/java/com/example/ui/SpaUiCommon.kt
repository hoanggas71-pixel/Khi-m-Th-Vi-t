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
import com.example.ui.theme.SpaBorderLight
import com.example.ui.theme.SpaChampagne
import com.example.ui.theme.SpaChampagneLight
import com.example.ui.theme.SpaDanger
import com.example.ui.theme.SpaDangerLight
import com.example.ui.theme.SpaDividerLight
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

@Composable
internal fun isAccessibleContrastTheme(): Boolean =
    LocalContrastThemeMode.current != ContrastThemeMode.DEFAULT

@Composable
internal fun spaTitleColor(): Color =
    if (isAccessibleContrastTheme()) MaterialTheme.colorScheme.onSurface else SpaRosewoodDark

@Composable
internal fun spaAccentTextColor(): Color =
    if (isAccessibleContrastTheme()) MaterialTheme.colorScheme.primary else SpaRosewood

@Composable
internal fun spaSuccessTextColor(): Color =
    if (isAccessibleContrastTheme()) MaterialTheme.colorScheme.tertiary else SpaSageGreen

@Composable
internal fun spaSuccessDarkTextColor(): Color =
    if (isAccessibleContrastTheme()) MaterialTheme.colorScheme.tertiary else Color(0xFF1B5E20)

@Composable
internal fun spaDangerTextColor(): Color =
    if (isAccessibleContrastTheme()) MaterialTheme.colorScheme.error else SpaDanger

@Composable
internal fun spaWarningTextColor(): Color =
    if (isAccessibleContrastTheme()) MaterialTheme.colorScheme.secondary else Color(0xFFE65100)

@Composable
internal fun spaInfoTextColor(): Color =
    if (isAccessibleContrastTheme()) MaterialTheme.colorScheme.primary else Color(0xFF0277BD)

@Composable
internal fun spaCardBorder(width: androidx.compose.ui.unit.Dp = 1.dp): BorderStroke =
    BorderStroke(
        width,
        if (isAccessibleContrastTheme()) MaterialTheme.colorScheme.outline else SpaBorderLight
    )

@Composable
internal fun spaDividerColor(): Color =
    if (isAccessibleContrastTheme()) MaterialTheme.colorScheme.outline.copy(alpha = 0.5f) else SpaDividerLight

@Composable
internal fun spaPrimaryButtonColors() = ButtonDefaults.buttonColors(
    containerColor = if (isAccessibleContrastTheme()) MaterialTheme.colorScheme.primary else SpaRosewood,
    contentColor = if (isAccessibleContrastTheme()) MaterialTheme.colorScheme.onPrimary else Color.White
)

@Composable
internal fun spaDarkButtonColors() = ButtonDefaults.buttonColors(
    containerColor = if (isAccessibleContrastTheme()) MaterialTheme.colorScheme.primary else SpaRosewoodDark,
    contentColor = if (isAccessibleContrastTheme()) MaterialTheme.colorScheme.onPrimary else Color.White
)

@Composable
internal fun spaSuccessButtonColors() = ButtonDefaults.buttonColors(
    containerColor = if (isAccessibleContrastTheme()) MaterialTheme.colorScheme.tertiary else SpaSageGreen,
    contentColor = if (isAccessibleContrastTheme()) MaterialTheme.colorScheme.onTertiary else Color.White
)

@Composable
internal fun spaSecondaryButtonColors() = ButtonDefaults.buttonColors(
    containerColor = if (isAccessibleContrastTheme()) MaterialTheme.colorScheme.secondary else SpaChampagne,
    contentColor = if (isAccessibleContrastTheme()) MaterialTheme.colorScheme.onSecondary else Color.White
)

@Composable
internal fun spaDangerButtonColors() = ButtonDefaults.buttonColors(
    containerColor = if (isAccessibleContrastTheme()) MaterialTheme.colorScheme.error else SpaDanger,
    contentColor = if (isAccessibleContrastTheme()) MaterialTheme.colorScheme.onError else Color.White
)

@Composable
internal fun spaDangerSurfaceColor(): Color =
    if (isAccessibleContrastTheme()) MaterialTheme.colorScheme.errorContainer else Color(0xFFFEF2F2)

@Composable
internal fun spaDangerOnSurfaceColor(): Color =
    if (isAccessibleContrastTheme()) MaterialTheme.colorScheme.onErrorContainer else Color(0xFFB91C1C)

@Composable
internal fun spaSuccessSurfaceColor(): Color =
    if (isAccessibleContrastTheme()) MaterialTheme.colorScheme.tertiaryContainer else Color(0xFFECFDF5)

@Composable
internal fun spaSuccessOnSurfaceColor(): Color =
    if (isAccessibleContrastTheme()) MaterialTheme.colorScheme.onTertiaryContainer else Color(0xFF065F46)

@Composable
internal fun spaWarningSurfaceColor(): Color =
    if (isAccessibleContrastTheme()) MaterialTheme.colorScheme.secondaryContainer else Color(0xFFFFFBEB)

@Composable
internal fun spaWarningOnSurfaceColor(): Color =
    if (isAccessibleContrastTheme()) MaterialTheme.colorScheme.onSecondaryContainer else Color(0xFFB45309)


fun sharePlainText(context: Context, title: String, content: String) {
    val sendIntent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_SUBJECT, title)
        putExtra(Intent.EXTRA_TEXT, content)
    }
    val chooser = Intent.createChooser(sendIntent, title).apply {
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
    context.startActivity(chooser)
}

fun shareInstalledApkFile(context: Context) {
    try {
        val sourceApk = File(context.applicationInfo.sourceDir)
        if (!sourceApk.exists()) {
            Toast.makeText(context, "Không tìm thấy gói cài đặt APK gốc trên máy!", Toast.LENGTH_LONG).show()
            return
        }
        val shareDir = File(context.cacheDir, "shared_apk").apply { mkdirs() }
        val targetApk = File(shareDir, "KhiemThiViet-CaiDat.apk")
        sourceApk.copyTo(targetApk, overwrite = true)

        val apkUri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            targetApk
        )
        val sendIntent = Intent(Intent.ACTION_SEND).apply {
            type = "application/vnd.android.package-archive"
            putExtra(Intent.EXTRA_STREAM, apkUri)
            putExtra(
                Intent.EXTRA_TEXT,
                "Bộ cài đặt ứng dụng Khiếm Thị Việt — Quản lý Spa thông minh cho mọi người dùng (KhiemThiViet-CaiDat.apk).\n" +
                    "Hướng dẫn cài đặt nhanh:\n" +
                    "1. Chạm vào file .apk để cài đặt.\n" +
                    "2. Mở ứng dụng, bấm 'Kết nối Đám mây Google' 1 lần (nếu dùng đồng bộ).\n" +
                    "3. Đăng nhập bằng SĐT / Email và Mật khẩu do Quản lý cấp."
            )
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        val chooser = Intent.createChooser(sendIntent, "Gửi bộ cài KhiemThiViet-CaiDat.apk cho máy nhân viên").apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(chooser)
    } catch (e: Exception) {
        Toast.makeText(context, "Không thể chia sẻ trực tiếp file APK: ${e.message}", Toast.LENGTH_LONG).show()
    }
}

private const val TAG = "SpaUiCommon"

suspend fun attemptGoogleAutoSignIn(
    activityContext: Context,
    onSignedIn: () -> Unit
) {
    val auth = runCatching { FirebaseAuth.getInstance() }.getOrNull() ?: return
    if (auth.currentUser != null) {
        onSignedIn()
        return
    }
    try {
        val webClientId = activityContext.getString(R.string.default_web_client_id)
        if (webClientId.isBlank()) return
        val credentialManager = CredentialManager.create(activityContext)
        val googleIdOption = GetGoogleIdOption.Builder()
            .setFilterByAuthorizedAccounts(true)
            .setServerClientId(webClientId)
            .setAutoSelectEnabled(true)
            .build()
        val request = GetCredentialRequest.Builder()
            .addCredentialOption(googleIdOption)
            .build()
        val result = credentialManager.getCredential(activityContext, request)
        val credential = result.credential
        if (credential is CustomCredential &&
            credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
        ) {
            val idToken = GoogleIdTokenCredential.createFrom(credential.data).idToken
            auth.signInWithCredential(GoogleAuthProvider.getCredential(idToken, null)).await()
            onSignedIn()
        }
    } catch (_: NoCredentialException) {
        // Chưa có phiên đăng nhập trước đó; người dùng có thể bấm nút Kết nối Đám mây Google
    } catch (e: GetCredentialException) {
        Log.w(TAG, "Auto sign-in skipped", e)
    } catch (e: Exception) {
        Log.w(TAG, "Auto sign-in failed", e)
    }
}

suspend fun signInWithGoogleInteractive(
    activityContext: Context,
    onSignedIn: () -> Unit,
    onError: (String) -> Unit,
    forceAccountPicker: Boolean = false
) {
    try {
        val webClientId = activityContext.getString(R.string.default_web_client_id)
        val credentialManager = CredentialManager.create(activityContext)
        if (forceAccountPicker) {
            runCatching {
                credentialManager.clearCredentialState(ClearCredentialStateRequest())
            }
        }
        val signInOption = GetSignInWithGoogleOption.Builder(webClientId).build()
        val request = GetCredentialRequest.Builder()
            .addCredentialOption(signInOption)
            .build()
        val result = credentialManager.getCredential(activityContext, request)
        val credential = result.credential
        if (credential is CustomCredential &&
            credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
        ) {
            val idToken = GoogleIdTokenCredential.createFrom(credential.data).idToken
            FirebaseAuth.getInstance()
                .signInWithCredential(GoogleAuthProvider.getCredential(idToken, null))
                .await()
            onSignedIn()
        } else {
            onError("Không nhận được chứng thực Google hợp lệ.")
        }
    } catch (_: GetCredentialCancellationException) {
        onError("Đã hủy chọn tài khoản Google.")
    } catch (e: GetCredentialException) {
        Log.e(TAG, "Credential Manager error", e)
        onError("Không thể mở đăng nhập Google: ${e.localizedMessage ?: "Kiểm tra tài khoản Google trên máy"}")
    } catch (e: Exception) {
        Log.e(TAG, "Google Sign-In error", e)
        onError("Lỗi kết nối đám mây: ${e.localizedMessage ?: "Vui lòng thử lại"}")
    }
}

@Composable
fun VoiceInputIconButton(
    enabled: Boolean = true,
    contentDescription: String = "Nhập liệu bằng giọng nói tiếng Việt",
    onResult: (String) -> Unit
) {
    val context = LocalContext.current
    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val matches = result.data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
            val spoken = matches?.firstOrNull()?.trim().orEmpty()
            if (spoken.isNotBlank()) {
                onResult(spoken)
            }
        }
    }
    IconButton(
        onClick = {
            if (!enabled) return@IconButton
            try {
                val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                    putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                    putExtra(RecognizerIntent.EXTRA_LANGUAGE, "vi-VN")
                    putExtra(RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE, "vi-VN")
                    putExtra(RecognizerIntent.EXTRA_PROMPT, "Hãy nói nội dung cần nhập...")
                }
                launcher.launch(intent)
            } catch (_: ActivityNotFoundException) {
                Toast.makeText(
                    context,
                    "Thiết bị chưa cài đặt công cụ nhận diện giọng nói Google.",
                    Toast.LENGTH_LONG
                ).show()
            } catch (e: Exception) {
                Toast.makeText(
                    context,
                    "Không thể mở micro giọng nói: ${e.localizedMessage ?: "Thử lại"}",
                    Toast.LENGTH_SHORT
                ).show()
            }
        },
        enabled = enabled,
        modifier = Modifier
            .sizeIn(minWidth = 48.dp, minHeight = 48.dp)
            .semantics { this.contentDescription = contentDescription }
    ) {
        Icon(
            imageVector = Icons.Default.Mic,
            contentDescription = null,
            tint = if (enabled) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
fun AccessibilitySettingsCard(store: SpaStore) {
    val context = LocalContext.current
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.4f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("card_accessibility_settings")
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.FormatSize, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Trợ năng & Giao diện (Dành cho mọi người)",
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 16.sp,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
            Text(
                text = "Tùy chỉnh cỡ chữ, độ tương phản và phản hồi rung/âm báo để mọi chủ cơ sở, lễ tân và KTV đều sử dụng thoải mái.",
                fontSize = 13.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Text("1. Cỡ chữ trong ứng dụng:", fontWeight = FontWeight.Bold, fontSize = 14.sp)
            FontScaleMode.entries.chunked(2).forEach { rowModes ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    rowModes.forEach { mode ->
                        val selected = store.fontScaleMode == mode
                        OutlinedButton(
                            onClick = { store.setFontScaleMode(mode) },
                            colors = ButtonDefaults.outlinedButtonColors(
                                containerColor = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
                                contentColor = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                            ),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .semantics {
                                    contentDescription = "Cỡ chữ ${mode.label}${if (selected) ", đang chọn" else ""}"
                                }
                                .testTag("btn_font_scale_${mode.name}")
                        ) {
                            Text(
                                text = mode.label,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            }

            Surface(
                color = MaterialTheme.colorScheme.surfaceVariant,
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "Xem trước: Doanh thu hôm nay 2.160.000đ",
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(12.dp)
                )
            }

            Text("2. Bảng màu tương phản:", fontWeight = FontWeight.Bold, fontSize = 14.sp)
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                ContrastThemeMode.entries.forEach { mode ->
                    val selected = store.contrastThemeMode == mode
                    OutlinedButton(
                        onClick = { store.setContrastThemeMode(mode) },
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
                            contentColor = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                        ),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .semantics {
                                contentDescription = "Giao diện ${mode.label}${if (selected) ", đang chọn" else ""}"
                            }
                            .testTag("btn_contrast_${mode.name}")
                    ) {
                        Icon(Icons.Default.Contrast, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = mode.label,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.5.sp,
                            modifier = Modifier.weight(1f)
                        )
                        if (selected) {
                            Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(18.dp))
                        }
                    }
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                    Text(
                        text = "Rung & Âm báo khi lưu / chốt vé",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                    Text(
                        text = "Phát tiếng bíp ngắn + rung nhẹ xác nhận thao tác thành công",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Switch(
                    checked = store.audioHapticFeedbackEnabled,
                    onCheckedChange = { enabled ->
                        store.setAudioHapticFeedbackEnabled(enabled)
                        if (enabled) {
                            FeedbackHelper.playSuccessConfirmFeedback(context, true)
                        }
                    },
                    modifier = Modifier
                        .semantics {
                            contentDescription = "Bật hoặc tắt rung và âm báo khi lưu hoặc chốt vé"
                        }
                        .testTag("switch_audio_haptic_feedback")
                )
            }
        }
    }
}


@Composable
fun SectionTitle(title: String, subtitle: String) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .semantics(mergeDescendants = true) {
                heading()
                contentDescription = "$title. $subtitle"
            }
    ) {
        Text(
            text = title,
            fontWeight = FontWeight.Bold,
            fontSize = 16.sp,
            color = spaTitleColor()
        )
        Text(
            text = subtitle,
            fontSize = 13.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
fun EmptyStateCard(message: String) {
    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)),
        modifier = Modifier
            .fillMaxWidth()
            .semantics(mergeDescendants = true) {
                contentDescription = message
            }
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(message, fontSize = 14.sp, fontWeight = FontWeight.Medium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
