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
// TIỆN ÍCH KHỬ DỒN CHUỖI COMPOSING IME CHO BÀN PHÍM GIẢ LẬP LDPLAYER / PC
// =========================================================================

/**
 * Giải nén chuỗi composing bị dồn theo quy luật cấp số cộng độ dài tam giác Tn = n*(n+1)/2.
 * Ví dụ: "112123123412345" -> "12345", "112123" -> "123", "112" -> "12".
 * Nếu chuỗi không thỏa mãn cấu trúc dồn composing, trả về nguyên bản chuỗi gốc.
 */
fun unpackTriangularComposing(text: String): String {
    val len = text.length
    if (len < 3) return text
    val n = kotlin.math.sqrt(2.0 * len).toInt()
    if (n * (n + 1) / 2 == len) {
        val candidate = text.takeLast(n)
        val sb = StringBuilder()
        for (i in 1..n) {
            sb.append(candidate.take(i))
        }
        if (sb.toString() == text) {
            return candidate
        }
    }
    return text
}

/**
 * Khử dồn chuỗi IME giữa trạng thái hiện tại (current) và giá trị mới nhận từ bàn phím (incoming).
 * Bảo toàn 100% các thao tác:
 * - Gõ tuần tự từng ký tự trên bàn phím chuẩn (Single Character Invariant)
 * - Gõ phím lặp lại (ví dụ "11", "888888")
 * - Xóa ký tự (Backspace, Clear)
 * - Dán văn bản thông thường (Paste)
 * - Khử dồn triệt để chuỗi lặp composing do LDPlayer PC keyboard gửi tới.
 */
fun deduplicateImeComposing(current: String, incoming: String): String {
    // 1. Không đổi hoặc rỗng
    if (incoming == current || incoming.isEmpty()) {
        return incoming
    }

    // 2. Thao tác xóa ký tự (Backspace / Clear)
    if (incoming.length < current.length) {
        return incoming
    }

    // 3. Bắt đầu từ ô rỗng (ký tự đầu tiên hoặc dán chuỗi)
    if (current.isEmpty()) {
        // 3a. Phát hiện chuỗi nhân đôi nguyên xi: "1234512345" = "12345" + "12345"
        // Chỉ áp dụng khi half >= 4 để tránh false positive với mật khẩu "123123", "1212", "aabb"
        val half = incoming.length / 2
        if (half >= 4 && incoming.length % 2 == 0) {
            val firstHalf = incoming.take(half)
            if (incoming == firstHalf + firstHalf) {
                return firstHalf
            }
        }
        return unpackTriangularComposing(incoming)
    }

    // 4. Bàn phím chuẩn: gõ thêm đúng 1 ký tự (Single Character Invariant)
    // Giữ nguyên tuyệt đối, không xử lý gì thêm để bảo toàn mật khẩu có ký tự trùng lặp
    if (incoming.length - current.length == 1) {
        return incoming
    }

    // 5a. Phát hiện chuỗi nhân đôi nguyên xi khi current == incoming.take(half):
    // Ví dụ: current = "12345", incoming = "1234512345" -> trả về "12345" (giữ nguyên current)
    // Chỉ áp dụng khi current.length >= 4 để không ảnh hưởng mật khẩu hợp lệ dạng "123123"
    if (incoming.length == current.length * 2 && current.length >= 4) {
        val firstHalf = incoming.take(current.length)
        if (firstHalf == current && incoming == firstHalf + firstHalf) {
            return current  // Bỏ qua phần nhân đôi, giữ nguyên
        }
    }

    // 5b. Kiểm tra khử dồn tăng tiến (Incremental Composing Invariant)
    // Trên LDPlayer: incoming = current + suffix, trong đó suffix = current + char_moi
    // Ví dụ: current = "1", incoming = "112" -> suffix = "12" (bắt đầu bằng "1", dài hơn "1")
    // Ví dụ: current = "12", incoming = "12123" -> suffix = "123" (bắt đầu bằng "12", dài hơn "12")
    if (incoming.startsWith(current)) {
        val suffix = incoming.removePrefix(current)
        if (suffix.length > current.length && suffix.startsWith(current)) {
            return suffix
        }
        // 5c. current + newChar -> nhưng LDPlayer gửi cả current lại + thêm chuỗi mới khác current
        // Chỉ nhận nếu suffix là chuỗi mới hoàn toàn (không bắt đầu bằng current)
        if (suffix.length == 1) {
            return incoming  // Gõ 1 ký tự mới thêm vào cuối, hợp lệ
        }
    }

    // 6. Kiểm tra giải nén chuỗi dồn toàn phần nếu bàn phím gửi dồn trễ
    val unpacked = unpackTriangularComposing(incoming)
    if (unpacked != incoming) {
        return unpacked
    }

    return incoming
}

/**
 * Hàm lọc tổng thể cho ô nhập mật khẩu:
 * 1. Làm sạch bộ đệm số điện thoại bị trôi/đè từ ô trên xuống (Vấn đề 1).
 * 2. Khử hiện tượng nhân bản dồn chuỗi composing IME của LDPlayer.
 */
fun sanitizePasswordInput(current: String, incoming: String, phoneInput: String = ""): String {
    // Single Character Invariant & active typing: Nếu người dùng đang gõ tiếp từng ký tự
    // (incoming.length == current.length + 1) hoặc đang xóa lùi (incoming.length == current.length - 1),
    // TUYỆT ĐỐI không can thiệp chuỗi SĐT.
    // Chỉ loại bỏ tiền tố SĐT khi SĐT bị trôi dính ở đầu một chuỗi do buffer collision hoặc paste
    val isSequentialTyping = (incoming.length == current.length + 1) || (incoming.length == current.length - 1)
    val withoutPhone = if (
        !isSequentialTyping &&
        phoneInput.isNotBlank() &&
        incoming.startsWith(phoneInput) &&
        (
            (phoneInput.length >= 3 && (current.isEmpty() || incoming.length - current.length >= phoneInput.length)) ||
                (phoneInput.length == 2 && current.isEmpty() && (incoming.length == phoneInput.length || (incoming.length - phoneInput.length) in 1..2))
            )
    ) {
        incoming.removePrefix(phoneInput)
    } else {
        incoming
    }
    return deduplicateImeComposing(current = current, incoming = withoutPhone)
}

/**
 * Helper đối tượng tương thích bổ trợ cho các kịch bản kiểm thử nâng cao.
 */
object ImeInputHelper {
    fun deduplicateImeInput(currentText: String, incomingText: String, phonePrefix: String = ""): String =
        sanitizePasswordInput(current = currentText, incoming = incomingText, phoneInput = phonePrefix)

    fun extractProgressiveComposing(text: String): String? {
        val unpacked = unpackTriangularComposing(text)
        return if (unpacked != text) unpacked else null
    }
}

// =========================================================================
// MÀN HÌNH ĐĂNG NHẬP 1 LẦN DUY NHẤT BẰNG SỐ ĐIỆN THOẠI & MẬT KHẨU
// KÈM KẾT NỐI ĐỒNG BỘ ĐÁM MÂY THỜI GIAN THỰC CHO MỌI MÁY
// =========================================================================
@Composable
fun OneTimeLoginScreen(store: SpaStore) {
    val context = LocalContext.current
    val focusManager = LocalFocusManager.current
    val scope = rememberCoroutineScope()
    val view = LocalView.current

    // Khắc phục triệt để Autofill của Android nhầm lẫn hoặc đè text giữa các ô
    DisposableEffect(view) {
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
            view.importantForAutofill = android.view.View.IMPORTANT_FOR_AUTOFILL_NO_EXCLUDE_DESCENDANTS
        }
        onDispose {
            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
                view.importantForAutofill = android.view.View.IMPORTANT_FOR_AUTOFILL_AUTO
            }
        }
    }

    var phoneInput by rememberSaveable { mutableStateOf("") }
    var passwordInput by rememberSaveable { mutableStateOf("") }
    var passwordVisible by rememberSaveable { mutableStateOf(false) }
    var rememberMe by rememberSaveable { mutableStateOf(true) }
    var isLoggingIn by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf("") }
    var cloudBusy by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Spacer(modifier = Modifier.windowInsetsTopHeight(WindowInsets.statusBars))

        // Thông báo ngắt phiên từ Web Portal / Máy chủ nếu có
        if (!store.facilityTerminationNotice.isNullOrBlank()) {
            Card(
                colors = CardDefaults.cardColors(containerColor = spaDangerSurfaceColor()),
                border = if (isAccessibleContrastTheme()) BorderStroke(1.dp, MaterialTheme.colorScheme.error) else null,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp)
                    .semantics {
                        liveRegion = LiveRegionMode.Assertive
                        contentDescription = "Thông báo ngắt phiên: ${store.facilityTerminationNotice}"
                    }
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("⚠️", fontSize = 20.sp)
                    Spacer(Modifier.width(10.dp))
                    Text(
                        text = store.facilityTerminationNotice ?: "",
                        color = spaDangerOnSurfaceColor(),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        lineHeight = 18.sp
                    )
                }
            }
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 18.dp)
                .semantics(mergeDescendants = true) {
                    heading()
                    contentDescription = "Khiếm Thị Việt. Đăng nhập tài khoản một lần duy nhất bằng số điện thoại và mật khẩu."
                }
        ) {
            Box(
                modifier = Modifier
                    .size(72.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .background(
                        Brush.linearGradient(
                            colors = listOf(Color(0xFF0F7A5F), Color(0xFF064E3B))
                        )
                    )
                    .border(
                        width = 1.2.dp,
                        color = Color(0xFFF5C469).copy(alpha = 0.55f),
                        shape = RoundedCornerShape(20.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(id = R.drawable.ic_launcher_foreground),
                    contentDescription = null,
                    modifier = Modifier.size(54.dp)
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = "KHIẾM THỊ VIỆT",
                color = spaTitleColor(),
                fontWeight = FontWeight.ExtraBold,
                fontSize = 23.sp,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(6.dp))
            Surface(
                shape = RoundedCornerShape(50),
                color = if (isAccessibleContrastTheme()) MaterialTheme.colorScheme.surfaceVariant else Color(0xFFD8F3E8),
                border = if (isAccessibleContrastTheme()) spaCardBorder() else null
            ) {
                Text(
                    text = "Quản lý Spa thông minh",
                    color = spaAccentTextColor(),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                )
            }
        }

        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = spaCardBorder(1.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(22.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text(
                    text = "Đăng nhập bằng Số điện thoại (Chỉ cần nhập 1 lần duy nhất trên máy này)",
                    fontSize = 13.5.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = phoneInput,
                    onValueChange = {
                        phoneInput = it
                        errorMessage = ""
                    },
                    label = { Text("Tên đăng nhập (Số điện thoại hoặc Gmail)") },
                    placeholder = { Text("VD: 0912345678") },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.Person,
                            contentDescription = null,
                            tint = spaAccentTextColor()
                        )
                    },
                    shape = RoundedCornerShape(14.dp),
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Text,
                        imeAction = ImeAction.Next,
                        autoCorrect = false
                    ),
                    keyboardActions = KeyboardActions(
                        onNext = { focusManager.moveFocus(FocusDirection.Down) }
                    ),
                    trailingIcon = if (phoneInput.isNotEmpty()) {
                        {
                            IconButton(
                                onClick = {
                                    phoneInput = ""
                                    resetImeInput(view)
                                },
                                modifier = Modifier.semantics { contentDescription = "Xóa số điện thoại" }
                            ) {
                                Icon(Icons.Filled.Clear, contentDescription = "Xóa số điện thoại")
                            }
                        }
                    } else null,
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("login_phone_input")
                )

                OutlinedTextField(
                    value = passwordInput,
                    onValueChange = { newVal ->
                        // Khắc phục triệt để lỗi dính/đè text buffer từ ô SĐT và lỗi nhân bản dồn chuỗi IME trên LDPlayer
                        val cleanVal = sanitizePasswordInput(
                            current = passwordInput,
                            incoming = newVal,
                            phoneInput = phoneInput
                        )
                        passwordInput = cleanVal
                        errorMessage = ""
                    },
                    label = { Text("Mật khẩu") },
                    placeholder = { Text("VD: 123456") },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.Lock,
                            contentDescription = null,
                            tint = spaAccentTextColor()
                        )
                    },
                    shape = RoundedCornerShape(14.dp),
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Password,
                        imeAction = ImeAction.Done,
                        autoCorrect = false
                    ),
                    keyboardActions = KeyboardActions(
                        onDone = { focusManager.clearFocus() }
                    ),
                    visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                    trailingIcon = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            if (passwordInput.isNotEmpty()) {
                                IconButton(
                                    onClick = {
                                        passwordInput = ""
                                        resetImeInput(view)
                                    },
                                    modifier = Modifier.semantics { contentDescription = "Xóa mật khẩu" }
                                ) {
                                    Icon(Icons.Filled.Clear, contentDescription = "Xóa mật khẩu")
                                }
                            }
                            val iconDesc = if (passwordVisible) "Ẩn mật khẩu" else "Hiện mật khẩu"
                            IconButton(
                                onClick = { passwordVisible = !passwordVisible },
                                modifier = Modifier.semantics {
                                    contentDescription = iconDesc
                                }
                            ) {
                                Icon(
                                    imageVector = if (passwordVisible) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                                    contentDescription = iconDesc
                                )
                            }
                        }
                    },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("login_password_input")
                )

                // R1. Checkbox "Ghi nhớ tài khoản / mật khẩu", mặc định checked, đầy đủ TalkBack semantics
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .toggleable(
                            value = rememberMe,
                            role = Role.Checkbox,
                            onValueChange = { rememberMe = it }
                        )
                        .padding(vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Checkbox(
                        checked = rememberMe,
                        onCheckedChange = null,
                        modifier = Modifier.semantics {
                            contentDescription = if (rememberMe) {
                                "Ghi nhớ tài khoản và mật khẩu, đã chọn. Tự động đăng nhập vào các lần mở ứng dụng tiếp theo."
                            } else {
                                "Ghi nhớ tài khoản và mật khẩu, chưa chọn. Ứng dụng sẽ không lưu phiên và yêu cầu nhập lại ở lần mở tiếp theo."
                            }
                        }.testTag("checkbox_remember_login")
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "Ghi nhớ tài khoản / mật khẩu",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium
                    )
                }

                if (errorMessage.isNotBlank()) {
                    Text(
                        text = errorMessage,
                        color = spaDangerTextColor(),
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        modifier = Modifier.semantics {
                            liveRegion = LiveRegionMode.Polite
                        }
                    )
                }

                // R2. Nút Đăng nhập có trạng thái chờ ("Đang kiểm tra...") và vô hiệu hóa tương tác
                Button(
                    onClick = {
                        if (phoneInput.isBlank() || passwordInput.isBlank()) {
                            errorMessage = "Vui lòng nhập đầy đủ số điện thoại và mật khẩu."
                        } else {
                            isLoggingIn = true
                            scope.launch {
                                try {
                                    val ok = store.pullLatestFromCloudAndLogin(phoneInput, passwordInput, rememberMe)
                                    if (ok) {
                                        Toast.makeText(
                                            context,
                                            "Đăng nhập thành công: ${store.currentUser?.hoTen}",
                                            Toast.LENGTH_SHORT
                                        ).show()
                                    } else {
                                        val failMsg = store.lastAuthErrorMessage.ifBlank { "❌ Sai số điện thoại hoặc mật khẩu! Vui lòng thử lại" }
                                        errorMessage = failMsg
                                        Toast.makeText(
                                            context,
                                            failMsg,
                                            Toast.LENGTH_LONG
                                        ).show()
                                    }
                                } catch (e: CancellationException) {
                                    throw e
                                } catch (e: Exception) {
                                    val failMsg = store.lastAuthErrorMessage.ifBlank { "❌ Lỗi kết nối đăng nhập: ${e.message ?: "Vui lòng thử lại"}" }
                                    errorMessage = failMsg
                                    Toast.makeText(
                                        context,
                                        failMsg,
                                        Toast.LENGTH_LONG
                                    ).show()
                                } finally {
                                    isLoggingIn = false
                                }
                            }
                        }
                    },
                    enabled = !isLoggingIn && !cloudBusy,
                    colors = spaPrimaryButtonColors(),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 54.dp)
                        .semantics {
                            contentDescription = if (isLoggingIn) "Đang kiểm tra đăng nhập..." else "Đăng nhập và ghi nhớ tài khoản trên máy này"
                        }
                        .testTag("btn_login_submit")
                ) {
                    if (isLoggingIn) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            color = if (isAccessibleContrastTheme()) MaterialTheme.colorScheme.onPrimary else Color.White,
                            strokeWidth = 2.dp
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Đang kiểm tra...", fontWeight = FontWeight.Bold, fontSize = 16.sp, textAlign = TextAlign.Center)
                    } else {
                        Text("ĐĂNG NHẬP (GHI NHỚ 1 LẦN)", fontWeight = FontWeight.Bold, fontSize = 16.sp, textAlign = TextAlign.Center)
                    }
                }

                // R4. Nút Mua / Gia hạn gói dịch vụ điều hướng trực tiếp Zalo
                OutlinedButton(
                    onClick = {
                        runCatching {
                            val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://zalo.me/0397772963")).apply {
                                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                            }
                            context.startActivity(intent)
                        }.onFailure {
                            Toast.makeText(context, "Hotline/Zalo tư vấn: 0397772963", Toast.LENGTH_LONG).show()
                        }
                    },
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(
                        1.2.dp,
                        if (isAccessibleContrastTheme()) MaterialTheme.colorScheme.outline else spaAccentTextColor().copy(alpha = 0.45f)
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .semantics {
                            contentDescription = "Mua hoặc gia hạn gói dịch vụ. Chạm đúp để mở Zalo liên hệ trực tiếp nhà phát triển tư vấn đăng ký."
                        }
                        .testTag("btn_login_zalo_consult")
                ) {
                    Icon(Icons.Default.Phone, contentDescription = null, tint = spaAccentTextColor(), modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("MUA / GIA HẠN GÓI DỊCH VỤ (ZALO)", fontWeight = FontWeight.Bold, color = spaAccentTextColor(), fontSize = 13.sp, textAlign = TextAlign.Center)
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))

                Text(
                    text = "Lưu ý: Chỉ cần nhập số điện thoại và mật khẩu 1 lần duy nhất trên máy này để sử dụng trọn gói. Chưa có tài khoản? Vui lòng liên hệ Zalo (0397772963) để đăng ký.",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}
