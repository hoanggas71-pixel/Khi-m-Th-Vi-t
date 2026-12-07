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
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeOut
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
import androidx.compose.material3.NavigationBarItemDefaults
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

private const val TAG = "AppCheckInit"
private const val DEBUG_TOKEN_EXTRA = "FIREBASE_APPCHECK_DEBUG_TOKEN"
private const val DEBUG_STORE_PREFIX = "com.google.firebase.appcheck.debug.store."
private const val DEBUG_SECRET_KEY = "com.google.firebase.appcheck.debug.DEBUG_SECRET"
private const val RECAPTCHA_SITE_KEY_RES = "recaptcha_site_key"

fun configureAppCheck(context: Context, intent: Intent?) {
    try {
        if (FirebaseApp.getApps(context).isEmpty()) {
            FirebaseApp.initializeApp(context)
        }
        if (BuildConfig.DEBUG) {
            val debugToken = intent?.getStringExtra(DEBUG_TOKEN_EXTRA)
            if (!debugToken.isNullOrEmpty()) {
                val persistenceKey = FirebaseApp.getInstance().persistenceKey
                val prefs = context.getSharedPreferences(
                    "$DEBUG_STORE_PREFIX$persistenceKey",
                    Context.MODE_PRIVATE
                )
                prefs.edit()
                    .putString(DEBUG_SECRET_KEY, debugToken)
                    .commit()
                Log.d(TAG, "App Check debug secret configured successfully.")
            } else {
                Log.w(TAG, "No debug token found in Intent extra.")
            }
            FirebaseAppCheck.getInstance().installAppCheckProviderFactory(
                DebugAppCheckProviderFactory.getInstance()
            )
            Log.d(TAG, "DebugAppCheckProviderFactory installed.")
        } else {
            val resId = context.resources.getIdentifier(RECAPTCHA_SITE_KEY_RES, "string", context.packageName)
            if (resId != 0) {
                val siteKey = context.getString(resId)
                if (siteKey.isNotBlank()) {
                    FirebaseAppCheck.getInstance().installAppCheckProviderFactory(
                        RecaptchaAppCheckProviderFactory.getInstance(siteKey)
                    )
                }
            }
        }
    } catch (e: Exception) {
        Log.e(TAG, "Failed to initialize Firebase App Check", e)
    }
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        configureAppCheck(this, intent)
        actionBar?.hide()
        enableEdgeToEdge()
        setContent {
            val context = LocalContext.current
            val store = remember { SpaStore(context.applicationContext) }
            var showLaunchSplash by rememberSaveable { mutableStateOf(true) }
            LaunchedEffect(Unit) {
                delay(700L)
                showLaunchSplash = false
            }
            MyApplicationTheme(
                fontScaleMode = store.fontScaleMode,
                contrastThemeMode = store.contrastThemeMode
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    ProvideImeComposingGuard {
                        KhiemThiVietApp(store = store)
                    }
                    AnimatedVisibility(
                        visible = showLaunchSplash,
                        exit = fadeOut(animationSpec = tween(260))
                    ) {
                        SpaAppLaunchSplashOverlay()
                    }
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        configureAppCheck(this, intent)
    }
}


@Composable
fun KhiemThiVietApp(store: SpaStore) {
    val context = LocalContext.current
    val user = store.currentUser

    LaunchedEffect(Unit) {
        if (runCatching { FirebaseAuth.getInstance().currentUser }.getOrNull() != null) {
            store.startRealtimeCloudSync()
        } else {
            attemptGoogleAutoSignIn(context) {
                store.startRealtimeCloudSync()
            }
        }
    }

    // Bảo trì toàn hệ thống (Global Maintenance): Developer được miễn trừ để hỗ trợ điều hành
    if (store.isGlobalMaintenance && user?.isDev() != true) {
        GlobalMaintenanceScreen(store = store, user = user)
        return
    }

    // Thông báo bản cập nhật App mới nhất từ Web Dev
    if (store.appUpdateAvailable) {
        val updateUrl = store.appUpdateDownloadUrl.ifBlank { "${SpaStore.PRIMARY_PORTAL_BASE_URL}/KhiemThiViet-CaiDat.apk" }
        val updateTitle = store.appUpdateTitle.ifBlank { "Đã có bản cập nhật mới!" }
        AlertDialog(
            onDismissRequest = { store.dismissAppUpdateNotice() },
            title = {
                Text(
                    "🚀 $updateTitle",
                    fontWeight = FontWeight.Bold,
                    color = spaAccentTextColor()
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        "Phiên bản mới: ${store.appUpdateVersion}",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = spaSuccessTextColor()
                    )
                    if (store.appUpdateMessage.isNotBlank()) {
                        Text(
                            store.appUpdateMessage,
                            fontSize = 14.sp
                        )
                    }
                    Text(
                        "Vui lòng lên website để tải và cài đặt phiên bản mới nhất.",
                        fontSize = 12.5.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        runCatching {
                            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(updateUrl))
                            context.startActivity(intent)
                        }.onFailure {
                            Toast.makeText(context, "Vui lòng mở web $updateUrl để tải bản mới.", Toast.LENGTH_LONG).show()
                        }
                        store.dismissAppUpdateNotice()
                    },
                    colors = spaPrimaryButtonColors(),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .semantics {
                            contentDescription = "Lên website tải bản cập nhật ứng dụng mới nhất"
                        }
                ) {
                    Text("📥 Lên Web Tải Ngay", fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { store.dismissAppUpdateNotice() },
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Text("Để sau")
                }
            }
        )
    }

    // Khi cài APK lần đầu hoặc khi đã đăng xuất -> Bắt buộc qua màn hình Đăng nhập 1 lần duy nhất
    if (user == null) {
        OneTimeLoginScreen(store = store)
        return
    }

    // Kill-Switch: Nếu tenant bị khóa, hiển thị màn hình khóa thay vì nội dung app (Developer được miễn trừ để điều hành/gỡ khóa)
    if (store.isTenantLocked && !user.isDev()) {
        TenantLockedScreen(store = store)
        return
    }

    var selectedTab by rememberSaveable { mutableIntStateOf(0) }
    var ticketSubTab by rememberSaveable { mutableIntStateOf(0) }
    var peopleSubTab by rememberSaveable { mutableIntStateOf(0) }
    var showAccountDialog by remember { mutableStateOf(false) }
    var showAiBotDialog by remember { mutableStateOf(false) }
    var showAiKeyConfigDialog by remember { mutableStateOf(false) }
    var inspectPayrollNvId by remember { mutableStateOf<String?>(null) }

    val isAdmin = user.isAdmin()
    val canSeeFinanceTab = user.hasPermission(QuyenHan.CAN_MANAGE_FINANCE)
    val canSeeRevenueTab = user.hasPermission(QuyenHan.CAN_VIEW_REVENUE)

    var timerTickNowMs by remember { mutableLongStateOf(System.currentTimeMillis()) }
    var appTimerTts by remember { mutableStateOf<TextToSpeech?>(null) }
    DisposableEffect(context) {
        var ttsInstance: TextToSpeech? = null
        runCatching {
            ttsInstance = TextToSpeech(context.applicationContext) { status ->
                if (status == TextToSpeech.SUCCESS) {
                    ttsInstance?.language = Locale("vi", "VN")
                }
            }
            appTimerTts = ttsInstance
        }
        onDispose {
            runCatching {
                ttsInstance?.stop()
                ttsInstance?.shutdown()
            }
        }
    }

    LaunchedEffect(user.id) {
        TimerNotificationHelper.ensureChannel(context)
        while (isActive) {
            val now = System.currentTimeMillis()
            timerTickNowMs = now
            val alerts = store.kiemTraCanhBaoHenGio(now)
            alerts.forEach { alert ->
                when (alert.type) {
                    TimerAlertType.WARNING_5_MIN -> {
                        val msg = "Vé của khách ${alert.khTen} còn 5 phút nữa hết giờ"
                        FeedbackHelper.playWarningDoubleFeedback(context, store.audioHapticFeedbackEnabled)
                        TimerNotificationHelper.showTimerNotification(
                            context,
                            alert.luotId,
                            "⏱ Sắp hết giờ phục vụ",
                            msg
                        )
                        runCatching { appTimerTts?.speak(msg, TextToSpeech.QUEUE_ADD, null, "timer_warn_${alert.luotId}") }
                        Toast.makeText(context, msg, Toast.LENGTH_LONG).show()
                    }
                    TimerAlertType.EXPIRED -> {
                        val msg = "Vé của khách ${alert.khTen} đã hết giờ phục vụ"
                        FeedbackHelper.playExpiredAlertFeedback(context, store.audioHapticFeedbackEnabled)
                        TimerNotificationHelper.showTimerNotification(
                            context,
                            alert.luotId,
                            "⏰ Đã hết giờ phục vụ",
                            msg
                        )
                        runCatching { appTimerTts?.speak(msg, TextToSpeech.QUEUE_ADD, null, "timer_exp_${alert.luotId}") }
                        Toast.makeText(context, msg, Toast.LENGTH_LONG).show()
                    }
                }
            }
            delay(1000L)
        }
    }

    // Tự động đóng cửa sổ AI gehihi nếu tài khoản hiện tại không có quyền Admin
    LaunchedEffect(user.id, isAdmin) {
        if (!isAdmin && showAiBotDialog) {
            showAiBotDialog = false
        }
    }

    LaunchedEffect(showAiBotDialog, showAiKeyConfigDialog) {
        if (showAiBotDialog || showAiKeyConfigDialog) {
            store.dongBoGeminiApiKeyTuServer()
        }
    }

    BackHandler(enabled = selectedTab != 0) {
        selectedTab = 0
    }

    Scaffold(
        topBar = {
            SpaHeaderBar(
                store = store,
                currentUser = user,
                onOpenSwitchAccount = { showAccountDialog = true },
                onOpenAiBot = {
                    if (user.isAdmin()) {
                        showAiBotDialog = true
                    }
                },
                onOpenAiKeyConfig = if (user.isAdmin()) { { showAiKeyConfigDialog = true } } else null
            )
        },
        bottomBar = {
            Column(modifier = Modifier.fillMaxWidth()) {
                HorizontalDivider(color = spaDividerColor(), thickness = 1.dp)
                val accessibleNav = isAccessibleContrastTheme()
                val navItemColors = if (accessibleNav) {
                    NavigationBarItemDefaults.colors(
                        selectedIconColor = MaterialTheme.colorScheme.primary,
                        selectedTextColor = MaterialTheme.colorScheme.primary,
                        indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                        unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    NavigationBarItemDefaults.colors(
                        selectedIconColor = Color(0xFF065F46),
                        selectedTextColor = Color(0xFF065F46),
                        indicatorColor = Color(0xFFD8F3E8),
                        unselectedIconColor = Color(0xFF64748B),
                        unselectedTextColor = Color(0xFF64748B)
                    )
                }
                NavigationBar(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .heightIn(min = 66.dp)
                        .testTag("bottom_nav_bar"),
                    windowInsets = WindowInsets.navigationBars,
                    containerColor = MaterialTheme.colorScheme.surface,
                    tonalElevation = 0.dp
                ) {
                val soVeDangPhucVu = store.luots.count { it.dangLam }
                val soVeChoChot = store.luots.count { it.choChot }
                val tongVeCanChuY = soVeDangPhucVu + soVeChoChot
                NavigationBarItem(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    colors = navItemColors,
                    icon = {
                        if (tongVeCanChuY > 0) {
                            BadgedBox(
                                badge = {
                                    Badge(
                                        containerColor = if (soVeChoChot > 0) spaDangerTextColor() else spaSuccessTextColor(),
                                        contentColor = if (isAccessibleContrastTheme()) {
                                            if (soVeChoChot > 0) MaterialTheme.colorScheme.onError else MaterialTheme.colorScheme.onTertiary
                                        } else {
                                            Color.White
                                        }
                                    ) {
                                        Text("$tongVeCanChuY", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            ) {
                                Icon(Icons.Default.ConfirmationNumber, contentDescription = null, modifier = Modifier.size(20.dp))
                            }
                        } else {
                            Icon(Icons.Default.ConfirmationNumber, contentDescription = null, modifier = Modifier.size(20.dp))
                        }
                    },
                    label = { Text("Vé", fontSize = 10.5.sp, fontWeight = FontWeight.Bold, maxLines = 2, softWrap = true, textAlign = TextAlign.Center, overflow = TextOverflow.Ellipsis) },
                    alwaysShowLabel = true,
                    modifier = Modifier
                        .semantics {
                            contentDescription = "Tab 1: Quản lý Vé phục vụ${if (tongVeCanChuY > 0) ", đang có $soVeDangPhucVu vé đang làm và $soVeChoChot vé chờ chốt" else ""}"
                        }
                        .testTag("tab_ve")
                )
                NavigationBarItem(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    colors = navItemColors,
                    icon = { Icon(Icons.Default.Group, contentDescription = null, modifier = Modifier.size(20.dp)) },
                    label = { Text("Khách", fontSize = 10.5.sp, fontWeight = FontWeight.Bold, maxLines = 2, softWrap = true, textAlign = TextAlign.Center, overflow = TextOverflow.Ellipsis) },
                    alwaysShowLabel = true,
                    modifier = Modifier
                        .semantics { contentDescription = "Tab 2: Khách hàng và Nhân viên" }
                        .testTag("tab_nguoi")
                )
                NavigationBarItem(
                    selected = selectedTab == 2,
                    onClick = { selectedTab = 2 },
                    colors = navItemColors,
                    icon = { Icon(Icons.Default.Spa, contentDescription = null, modifier = Modifier.size(20.dp)) },
                    label = { Text("Dịch vụ", fontSize = 10.5.sp, fontWeight = FontWeight.Bold, maxLines = 2, softWrap = true, textAlign = TextAlign.Center, overflow = TextOverflow.Ellipsis) },
                    alwaysShowLabel = true,
                    modifier = Modifier
                        .semantics { contentDescription = "Tab 3: Dịch vụ và Gói liệu trình" }
                        .testTag("tab_menu")
                )
                NavigationBarItem(
                    selected = selectedTab == 3,
                    onClick = { selectedTab = 3 },
                    colors = navItemColors,
                    icon = {
                        Icon(
                            if (canSeeFinanceTab) Icons.Default.AccountBalanceWallet else Icons.Default.Lock,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp)
                        )
                    },
                    label = { Text("Sổ quỹ", fontSize = 10.5.sp, fontWeight = FontWeight.Bold, maxLines = 2, softWrap = true, textAlign = TextAlign.Center, overflow = TextOverflow.Ellipsis) },
                    alwaysShowLabel = true,
                    modifier = Modifier
                        .semantics { contentDescription = "Tab 4: Sổ quỹ Thu Chi" }
                        .testTag("tab_so_quy")
                )
                NavigationBarItem(
                    selected = selectedTab == 4,
                    onClick = { selectedTab = 4 },
                    colors = navItemColors,
                    icon = {
                        Icon(
                            if (canSeeRevenueTab) Icons.Default.Analytics else Icons.Default.Lock,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp)
                        )
                    },
                    label = { Text("Báo cáo", fontSize = 10.5.sp, fontWeight = FontWeight.Bold, maxLines = 2, softWrap = true, textAlign = TextAlign.Center, overflow = TextOverflow.Ellipsis) },
                    alwaysShowLabel = true,
                    modifier = Modifier
                        .semantics { contentDescription = "Tab 5: Báo cáo doanh thu và Bảng lương nhân viên" }
                        .testTag("tab_doanh_thu")
                )
                NavigationBarItem(
                    selected = selectedTab == 5,
                    onClick = { selectedTab = 5 },
                    colors = navItemColors,
                    icon = { Icon(Icons.Default.AdminPanelSettings, contentDescription = null, modifier = Modifier.size(20.dp)) },
                    label = { Text("Quyền hạn", fontSize = 10.5.sp, fontWeight = FontWeight.Bold, maxLines = 2, softWrap = true, textAlign = TextAlign.Center, overflow = TextOverflow.Ellipsis) },
                    alwaysShowLabel = true,
                    modifier = Modifier
                        .semantics { contentDescription = "Tab 6: Quyền hạn, Tài khoản và Cài đặt Trợ năng" }
                        .testTag("tab_quyen_han_admin")
                )
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(innerPadding)
        ) {
            when (selectedTab) {
                0 -> TabVanHanhVe(
                    store = store,
                    mucVeChon = ticketSubTab,
                    onChangeMucVe = { ticketSubTab = it },
                    timerTickNowMs = timerTickNowMs
                )
                1 -> TabNguoi(
                    store = store,
                    subTab = peopleSubTab,
                    onChangeSubTab = { peopleSubTab = it },
                    onGoToAdminPermissionTab = { selectedTab = 5 }
                )
                2 -> TabMenuVaGoi(store)
                3 -> TabSoQuy(store)
                4 -> TabDoanhThuBaoCao(
                    store = store,
                    initialInspectNvId = inspectPayrollNvId,
                    onClearInspectNvId = { inspectPayrollNvId = null }
                )
                5 -> TabQuyenHanAdmin(
                    store = store,
                    onOpenGehihi = { showAiBotDialog = true },
                    onOpenAiKeyConfig = { showAiKeyConfigDialog = true }
                )
            }
        }
    }

    if (showAccountDialog) {
        AccountSwitchDialog(
            store = store,
            onGoToAdminPermissionTab = {
                showAccountDialog = false
                selectedTab = 5
            },
            onDismiss = { showAccountDialog = false }
        )
    }

    if (showAiBotDialog && user.isAdmin()) {
        AdminAiAssistantBotDialog(
            store = store,
            onNavigateTab = { targetTab ->
                selectedTab = targetTab.coerceIn(0, if (store.currentUser.isAdmin()) 5 else 4)
            },
            onSwitchTicketSubTab = { sub ->
                ticketSubTab = sub.coerceIn(0, 2)
            },
            onSwitchPeopleSubTab = { sub ->
                peopleSubTab = sub.coerceIn(0, 1)
            },
            onInspectStaffPayroll = { nvId ->
                inspectPayrollNvId = nvId
                selectedTab = 4
            },
            onDismiss = { showAiBotDialog = false },
            onOpenAiKeyConfig = if (user.isAdmin()) { { showAiKeyConfigDialog = true } } else null
        )
    }

    if (showAiKeyConfigDialog && user.isAdmin()) {
        AiKeyConfigDialog(
            store = store,
            onDismiss = { showAiKeyConfigDialog = false }
        )
    }
}

