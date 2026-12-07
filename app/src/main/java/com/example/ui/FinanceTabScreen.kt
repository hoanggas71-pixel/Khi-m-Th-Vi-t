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
// TAB 3: SỔ QUỸ THU / CHI
// =========================================================================
@Composable
fun TabSoQuy(store: SpaStore) {
    val context = LocalContext.current
    val canManageFinance = store.currentUser.hasPermission(QuyenHan.CAN_MANAGE_FINANCE)
    var showAddTcDialog by remember { mutableStateOf(false) }
    var editingTc by remember { mutableStateOf<TC?>(null) }
    var tcCanXoaConfirm by remember { mutableStateOf<TC?>(null) }
    var cashSearchQuery by rememberSaveable { mutableStateOf("") }

    if (!canManageFinance) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)
            ) {
                Column(
                    modifier = Modifier
                        .padding(24.dp)
                        .semantics(mergeDescendants = true) {
                            contentDescription = "Sổ quỹ đã khóa. Tài khoản nhân viên chỉ được quan sát khách, gói dịch vụ và tạo vé. Cần Admin cấp quyền Quản lý sổ quỹ trong tab Quyền hạn."
                        },
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(Icons.Default.Lock, contentDescription = null, tint = spaDangerTextColor(), modifier = Modifier.size(44.dp))
                    Spacer(modifier = Modifier.height(10.dp))
                    Text("Khóa quyền Sổ quỹ Thu / Chi", fontWeight = FontWeight.Bold, fontSize = 17.sp)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        "Tài khoản của bạn chưa được cấp quyền xem và ghi Sổ quỹ. Vui lòng liên hệ Admin để mở quyền trong Tab Quyền hạn.",
                        fontSize = 14.sp
                    )
                }
            }
        }
        return
    }

    val danhSachThuNgoai = remember(store.tcs.size, store.tcs.map { it.tien }.sum(), cashSearchQuery) {
        val qNorm = normalizeVietnameseText(cashSearchQuery.trim())
        store.tcs.filter {
            it.loai == LoaiTC.THU && !store.laPhieuThuTuVe(it) &&
                (qNorm.isBlank() || normalizeVietnameseText("${it.lyDo} ${it.ngay}").contains(qNorm))
        }
    }
    val danhSachChiNgoai = remember(store.tcs.size, store.tcs.map { it.tien }.sum(), cashSearchQuery) {
        val qNorm = normalizeVietnameseText(cashSearchQuery.trim())
        store.tcs.filter {
            it.loai == LoaiTC.CHI && !store.laPhieuChiHoaHongKtv(it) &&
                (qNorm.isBlank() || normalizeVietnameseText("${it.lyDo} ${it.ngay}").contains(qNorm))
        }
    }

    val tongThuNgoai = danhSachThuNgoai.sumOf { it.tien }
    val tongChiNgoai = danhSachChiNgoai.sumOf { it.tien }

    var initialLoaiAdd by remember { mutableStateOf(LoaiTC.CHI) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // THANH ĐIỀU HÀNH & NÚT NHẬP THU / CHI NGOÀI LỀ
        item(key = "so_quy_header_action") {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = spaCardBorder(),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .semantics(mergeDescendants = true) {
                                contentDescription = "Sổ quỹ thu chi ngoài lề. Hiện có ${danhSachThuNgoai.size} khoản thu ngoài tổng cộng ${formatVndSpeakable(tongThuNgoai)}, và ${danhSachChiNgoai.size} khoản chi ngoài tổng cộng ${formatVndSpeakable(tongChiNgoai)}."
                            }
                    ) {
                        Text(
                            "SỔ QUỸ NGOÀI LỀ",
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 16.sp,
                            color = spaTitleColor()
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            "Quản lý thu chi ngoài lề (bán mỹ phẩm, tiền phòng, nước uống, điện nước, vật tư...). Không cộng dồn vé làm tại quán để tránh trùng lặp.",
                            fontSize = 13.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    // 2 NÚT THÊM THU NGOÀI & THÊM CHI NGOÀI RÕ RÀNG
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = {
                                initialLoaiAdd = LoaiTC.THU
                                showAddTcDialog = true
                            },
                            colors = spaSuccessButtonColors(),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .semantics { contentDescription = "Nhập khoản thu ngoài lề mới" }
                                .testTag("btn_add_income_outside")
                        ) {
                            Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("+ Thu ngoài", fontWeight = FontWeight.Bold, fontSize = 14.sp, textAlign = TextAlign.Center)
                        }

                        Button(
                            onClick = {
                                initialLoaiAdd = LoaiTC.CHI
                                showAddTcDialog = true
                            },
                            colors = spaDangerButtonColors(),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .semantics { contentDescription = "Nhập khoản chi ngoài lề mới" }
                                .testTag("btn_add_expense_outside")
                        ) {
                            Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("- Chi ngoài", fontWeight = FontWeight.Bold, fontSize = 14.sp, textAlign = TextAlign.Center)
                        }
                    }

                    OutlinedTextField(
                        value = cashSearchQuery,
                        onValueChange = { cashSearchQuery = it },
                        label = { Text("Tìm khoản thu / chi theo ghi chú hoặc ngày") },
                        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                        trailingIcon = {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                if (cashSearchQuery.isNotEmpty()) {
                                    IconButton(
                                        onClick = { cashSearchQuery = "" },
                                        modifier = Modifier.sizeIn(minWidth = 48.dp, minHeight = 48.dp)
                                    ) {
                                        Icon(Icons.Default.Clear, contentDescription = "Xóa tìm kiếm sổ quỹ")
                                    }
                                }
                                VoiceInputIconButton(
                                    contentDescription = "Nói nội dung khoản thu chi để tìm",
                                    onResult = { spoken -> cashSearchQuery = spoken }
                                )
                            }
                        },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }

        // BỐ CỤC 2 CỘT THU NGOÀI VÀ CHI NGOÀI GỌN GÀNG, CÂN ĐỐI
        item(key = "two_column_tables") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // CỘT 1: THU NGOÀI LỀ
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val accessible = isAccessibleContrastTheme()
                    Surface(
                        color = if (accessible) MaterialTheme.colorScheme.tertiaryContainer else SpaSageGreen.copy(alpha = 0.12f),
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, if (accessible) MaterialTheme.colorScheme.tertiary else SpaSageGreen.copy(alpha = 0.35f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 10.dp, vertical = 8.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            val thuHdrColor = if (accessible) MaterialTheme.colorScheme.onTertiaryContainer else SpaSageGreen
                            Text(
                                "THU NGOÀI LỀ (${danhSachThuNgoai.size})",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = thuHdrColor,
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "+${formatVnd(tongThuNgoai)}",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = thuHdrColor,
                                textAlign = TextAlign.Center
                            )
                        }
                    }

                    if (danhSachThuNgoai.isEmpty()) {
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 24.dp, horizontal = 8.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    "Chưa có khoản thu ngoài lề nào",
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                                )
                            }
                        }
                    } else {
                        danhSachThuNgoai.forEach { tc ->
                            SoQuyCompactCard(
                                tc = tc,
                                onEdit = { editingTc = tc },
                                onDelete = { tcCanXoaConfirm = tc }
                            )
                        }
                    }
                }

                // CỘT 2: CHI NGOÀI LỀ
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val accessible = isAccessibleContrastTheme()
                    Surface(
                        color = if (accessible) MaterialTheme.colorScheme.errorContainer else SpaDanger.copy(alpha = 0.12f),
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, if (accessible) MaterialTheme.colorScheme.error else SpaDanger.copy(alpha = 0.35f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 10.dp, vertical = 8.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            val chiHdrColor = if (accessible) MaterialTheme.colorScheme.onErrorContainer else SpaDanger
                            Text(
                                "CHI NGOÀI LỀ (${danhSachChiNgoai.size})",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = chiHdrColor,
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "-${formatVnd(tongChiNgoai)}",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = chiHdrColor,
                                textAlign = TextAlign.Center
                            )
                        }
                    }

                    if (danhSachChiNgoai.isEmpty()) {
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 24.dp, horizontal = 8.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    "Chưa có khoản chi ngoài lề nào",
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                                )
                            }
                        }
                    } else {
                        danhSachChiNgoai.forEach { tc ->
                            SoQuyCompactCard(
                                tc = tc,
                                onEdit = { editingTc = tc },
                                onDelete = { tcCanXoaConfirm = tc }
                            )
                        }
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(72.dp)) }
    }

    if (showAddTcDialog) {
        var loai by remember { mutableStateOf(initialLoaiAdd) }
        var tien by remember { mutableStateOf("") }
        var lyDo by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showAddTcDialog = false },
            title = {
                Text(
                    if (loai == LoaiTC.THU) "Ghi nhận Khoản Thu Ngoài" else "Ghi nhận Khoản Chi Ngoài",
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = loai == LoaiTC.THU,
                            onClick = { loai = LoaiTC.THU },
                            label = { Text("+ Khoản Thu Ngoài") }
                        )
                        FilterChip(
                            selected = loai == LoaiTC.CHI,
                            onClick = { loai = LoaiTC.CHI },
                            label = { Text("- Khoản Chi Ngoài") }
                        )
                    }
                    OutlinedTextField(
                        value = tien,
                        onValueChange = { tien = it.filter { c -> c.isDigit() } },
                        label = { Text("Số tiền (VNĐ)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = lyDo,
                        onValueChange = { lyDo = it },
                        label = { Text("Ghi chú / Lý do (tự viết)") },
                        placeholder = { Text("VD: Bán kem massage, tiền điện, mua chè...") },
                        trailingIcon = {
                            VoiceInputIconButton(
                                contentDescription = "Nói ghi chú hoặc lý do thu chi",
                                onResult = { spoken -> lyDo = spoken }
                            )
                        },
                        singleLine = false,
                        maxLines = 3,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val amount = tien.toLongOrNull() ?: 0L
                        if (amount > 0 && lyDo.isNotBlank()) {
                            store.themGiaoDichSoQuy(loai, amount, lyDo)
                            FeedbackHelper.playSuccessConfirmFeedback(context, store.audioHapticFeedbackEnabled)
                            showAddTcDialog = false
                        }
                    },
                    colors = if (loai == LoaiTC.THU) spaSuccessButtonColors() else spaDangerButtonColors(),
                    modifier = Modifier.heightIn(min = 48.dp)
                ) { Text("Lưu khoản ngoài") }
            },
            dismissButton = { TextButton(onClick = { showAddTcDialog = false }, modifier = Modifier.heightIn(min = 48.dp)) { Text("Hủy") } }
        )
    }

    editingTc?.let { tc ->
        var loaiMoi by remember(tc.id) { mutableStateOf(tc.loai) }
        var tienMoi by remember(tc.id) { mutableStateOf(tc.tien.toString()) }
        var lyDoMoi by remember(tc.id) { mutableStateOf(tc.lyDo) }
        var ngayMoi by remember(tc.id) { mutableStateOf(tc.ngay) }
        AlertDialog(
            onDismissRequest = { editingTc = null },
            title = { Text("Sửa khoản ngoài lề", fontWeight = FontWeight.Bold) },
            text = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(selected = loaiMoi == LoaiTC.THU, onClick = { loaiMoi = LoaiTC.THU }, label = { Text("+ Khoản Thu") })
                        FilterChip(selected = loaiMoi == LoaiTC.CHI, onClick = { loaiMoi = LoaiTC.CHI }, label = { Text("- Khoản Chi") })
                    }
                    OutlinedTextField(
                        value = tienMoi,
                        onValueChange = { tienMoi = it.filter { c -> c.isDigit() } },
                        label = { Text("Số tiền (VNĐ)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = lyDoMoi,
                        onValueChange = { lyDoMoi = it },
                        label = { Text("Ghi chú / Lý do") },
                        trailingIcon = {
                            VoiceInputIconButton(
                                contentDescription = "Nói ghi chú hoặc lý do thu chi",
                                onResult = { spoken -> lyDoMoi = spoken }
                            )
                        },
                        singleLine = false,
                        maxLines = 3,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = ngayMoi,
                        onValueChange = { ngayMoi = it },
                        label = { Text("Ngày (yyyy-MM-dd)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val amount = tienMoi.toLongOrNull() ?: tc.tien
                        store.suaGiaoDichSoQuy(tc.id, loaiMoi, amount, lyDoMoi, ngayMoi)
                        FeedbackHelper.playSuccessConfirmFeedback(context, store.audioHapticFeedbackEnabled)
                        editingTc = null
                    },
                    colors = spaPrimaryButtonColors(),
                    modifier = Modifier.heightIn(min = 48.dp)
                ) { Text("Lưu thay đổi") }
            },
            dismissButton = { TextButton(onClick = { editingTc = null }, modifier = Modifier.heightIn(min = 48.dp)) { Text("Hủy") } }
        )
    }

    tcCanXoaConfirm?.let { targetTc ->
        AlertDialog(
            onDismissRequest = { tcCanXoaConfirm = null },
            title = { Text("Xác nhận xóa giao dịch", fontWeight = FontWeight.Bold, color = spaDangerTextColor()) },
            text = { Text("Xóa khoản ${targetTc.loai.label} \"${targetTc.lyDo}\" (${formatVnd(targetTc.tien)})?") },
            confirmButton = {
                Button(
                    onClick = {
                        store.xoaGiaoDichSoQuy(targetTc.id)
                        FeedbackHelper.playSuccessConfirmFeedback(context, store.audioHapticFeedbackEnabled)
                        tcCanXoaConfirm = null
                    },
                    colors = spaDangerButtonColors(),
                    modifier = Modifier.heightIn(min = 48.dp)
                ) { Text("Xác nhận xóa", fontWeight = FontWeight.Bold) }
            },
            dismissButton = {
                TextButton(
                    onClick = { tcCanXoaConfirm = null },
                    modifier = Modifier.heightIn(min = 48.dp)
                ) { Text("Hủy") }
            }
        )
    }
}

@Composable
private fun SoQuyCompactCard(
    tc: TC,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val isThu = tc.loai == LoaiTC.THU
    val accessible = isAccessibleContrastTheme()
    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        border = BorderStroke(
            1.dp,
            if (isThu) {
                if (accessible) MaterialTheme.colorScheme.tertiary else SpaSageGreen.copy(alpha = 0.35f)
            } else {
                if (accessible) MaterialTheme.colorScheme.error else SpaDanger.copy(alpha = 0.35f)
            }
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp)
                .semantics(mergeDescendants = true) {
                    contentDescription = "Khoản ${tc.loai.label} ngày ${tc.ngay}, số tiền ${formatVndSpeakable(tc.tien)}, ghi chú: ${tc.lyDo}."
                },
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = (if (isThu) "+" else "-") + formatVnd(tc.tien),
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 13.sp,
                    color = if (isThu) spaSuccessTextColor() else spaDangerTextColor(),
                    maxLines = 2,
                    softWrap = true,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = tc.ngay,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    softWrap = true,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Text(
                text = tc.lyDo,
                fontWeight = FontWeight.Medium,
                fontSize = 13.sp,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                IconButton(
                    onClick = onEdit,
                    modifier = Modifier
                        .size(48.dp)
                        .semantics { contentDescription = "Sửa khoản ngoài ${tc.lyDo}" }
                ) {
                    Icon(Icons.Default.Edit, contentDescription = null, tint = spaAccentTextColor(), modifier = Modifier.size(18.dp))
                }
                IconButton(
                    onClick = onDelete,
                    modifier = Modifier
                        .size(48.dp)
                        .semantics { contentDescription = "Xóa khoản ngoài ${tc.lyDo}" }
                ) {
                    Icon(Icons.Default.Delete, contentDescription = null, tint = spaDangerTextColor(), modifier = Modifier.size(18.dp))
                }
            }
        }
    }
}

@Composable
private fun SoQuyTransactionRow(
    tc: TC,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val isThu = tc.loai == LoaiTC.THU
    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .semantics(mergeDescendants = true) {
                        contentDescription = "Khoản ${tc.loai.label} ngày ${tc.ngay}, số tiền ${formatVndSpeakable(tc.tien)}, lý do: ${tc.lyDo}."
                    }
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "${tc.loai.label.uppercase()} • ${tc.ngay}",
                        color = if (isThu) spaSuccessTextColor() else spaDangerTextColor(),
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp
                    )
                    Text(
                        text = (if (isThu) "+" else "-") + formatVnd(tc.tien),
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 14.sp,
                        color = if (isThu) spaSuccessTextColor() else spaDangerTextColor()
                    )
                }
                Text(tc.lyDo, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
            }
            Row {
                IconButton(
                    onClick = onEdit,
                    modifier = Modifier
                        .size(48.dp)
                        .semantics { contentDescription = "Sửa giao dịch ${tc.lyDo}" }
                ) {
                    Icon(Icons.Default.Edit, contentDescription = null, tint = spaAccentTextColor())
                }
                IconButton(
                    onClick = onDelete,
                    modifier = Modifier
                        .size(48.dp)
                        .semantics { contentDescription = "Xóa giao dịch ${tc.lyDo}" }
                ) {
                    Icon(Icons.Default.Delete, contentDescription = null, tint = spaDangerTextColor())
                }
            }
        }
    }
}

