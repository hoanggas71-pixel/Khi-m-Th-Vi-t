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
// TAB 4: BÁO CÁO Ô LỊCH DOANH THU RÒNG, THU NHẬP KTV CHI TIẾT & BẢNG KHÁCH HÀNG + TÌM KIẾM GEHIHI
// =========================================================================
@Composable
fun TabDoanhThuBaoCao(
    store: SpaStore,
    initialInspectNvId: String?,
    onClearInspectNvId: () -> Unit
) {
    val canViewRevenue = store.currentUser.hasPermission(QuyenHan.CAN_VIEW_REVENUE)
    var filter by rememberSaveable { mutableStateOf(BoLocThoiGian.THANG) }
    var refDate by rememberSaveable { mutableStateOf(todayDateStr()) }
    var selectedCellKey by rememberSaveable { mutableStateOf<String?>(null) }
    var selectedNvIdForDetail by rememberSaveable { mutableStateOf<String?>(null) }
    var customerSearchQuery by rememberSaveable { mutableStateOf("") }

    if (initialInspectNvId != null) {
        selectedNvIdForDetail = initialInspectNvId
        onClearInspectNvId()
    }

    if (!canViewRevenue) {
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
                            contentDescription = "Báo cáo đã khóa. Cần tài khoản có mác Admin hoặc được cấp quyền Xem báo cáo."
                        },
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(Icons.Default.Lock, contentDescription = null, tint = spaDangerTextColor(), modifier = Modifier.size(44.dp))
                    Spacer(modifier = Modifier.height(10.dp))
                    Text("Khóa quyền Xem Báo cáo & Bảng lương", fontWeight = FontWeight.Bold, fontSize = 17.sp)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        "Tài khoản của bạn chưa được cấp quyền xem Báo cáo. Vui lòng liên hệ Admin để bật quyền trong Tab Quyền hạn.",
                        fontSize = 14.sp
                    )
                }
            }
        }
        return
    }

    val context = LocalContext.current
    val exportCsvLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("text/csv")
    ) { uri ->
        if (uri != null) {
            try {
                val csvContent = store.taoNoiDungBaoCaoCsv(filter, refDate, selectedCellKey)
                context.contentResolver.openOutputStream(uri)?.use { out ->
                    out.write(csvContent.toByteArray(Charsets.UTF_8))
                }
                FeedbackHelper.playSuccessConfirmFeedback(context, store.audioHapticFeedbackEnabled)
                Toast.makeText(context, "Đã lưu file báo cáo Excel/CSV thành công!", Toast.LENGTH_LONG).show()
            } catch (e: Exception) {
                Toast.makeText(context, "Lỗi khi lưu file CSV: ${e.message}", Toast.LENGTH_LONG).show()
            }
        }
    }
    val oLichList = store.layDanhSachOLichBaoCao(filter, refDate, selectedCellKey)
    val selectedCell = oLichList.firstOrNull { it.keyDate == selectedCellKey }
    val activePeriodLabel = selectedCell?.moTaDayDu ?: formatPeriodLabel(refDate, filter)

    fun dateMatchesActiveScope(dateStr: String): Boolean {
        return store.khopThoiGianBaoCao(dateStr, filter, refDate, selectedCellKey)
    }

    val veDaChot = store.luots.filter { it.daXacNhan && dateMatchesActiveScope(it.ngay) }
    val thuTuVeLe = veDaChot.sumOf { it.thu }
    // Chỉ cộng các phiếu THU ngoài vé (bán gói liệu trình, thu khác) để không tính trùng với thuTuVeLe
    val thuSoQuy = store.tcs.filter {
        it.loai == LoaiTC.THU && !store.laPhieuThuTuVe(it) && dateMatchesActiveScope(it.ngay)
    }.sumOf { it.tien }
    val tongDoanhThu = thuTuVeLe + thuSoQuy

    val bangLuongList = store.layBangLuongChiTiet(filter, refDate, selectedCellKey)
    val tongHoaHongTatCaKtv = bangLuongList.sumOf { it.tongHoaHong }
    val chiKhacNgoaiKtv = store.tcs.filter {
        it.loai == LoaiTC.CHI && !store.laPhieuChiHoaHongKtv(it) && dateMatchesActiveScope(it.ngay)
    }.sumOf { it.tien }
    val tongChiPhi = tongHoaHongTatCaKtv + chiKhacNgoaiKtv
    // Chủ quán thực nhận (Lãi ròng) = Tổng Thu - (Hoa hồng trả KTV + Chi phí khác)
    val doanhThuSauTruHetPhi = tongDoanhThu - tongChiPhi

    val allKhachStats = store.layThongKeKhachHang(filter, refDate, selectedCellKey, "")
    val filteredKhachStats = store.layThongKeKhachHang(filter, refDate, selectedCellKey, customerSearchQuery)
    val gehihiSuggestionText = remember(customerSearchQuery, store.khs.size) {
        store.goiYTimKiemKhachHangGehihi(customerSearchQuery)
    }
    val gehihiSuggestedKhs = remember(customerSearchQuery, filteredKhachStats) {
        if (customerSearchQuery.isBlank()) emptyList() else filteredKhachStats.take(4).map { it.kh }
    }

    val gridColumns = when (filter) {
        BoLocThoiGian.NGAY -> 1
        BoLocThoiGian.THANG -> 4
        BoLocThoiGian.NAM -> 3
        BoLocThoiGian.TAT_CA -> 2
    }

    var cellDialogItem by remember { mutableStateOf<OLichBaoCaoItem?>(null) }
    var showDoanhThuDialog by remember { mutableStateOf(false) }
    var showChiPhiDialog by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // 1. BỘ LỌC KỲ THỜI GIAN (1 NGÀY / 1 THÁNG / 1 NĂM / TỪ TRƯỚC ĐẾN GIỜ)
        item {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = spaCardBorder(),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        "Khoảng thời gian Báo cáo Ô lịch, Thu nhập KTV & Khách hàng:",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        BoLocThoiGian.entries.forEach { item ->
                            FilterChip(
                                selected = filter == item,
                                onClick = {
                                    filter = item
                                    selectedCellKey = null
                                },
                                label = { Text(item.label, fontWeight = FontWeight.Bold, fontSize = 13.sp) },
                                modifier = Modifier
                                    .semantics {
                                        contentDescription = "Chế độ xem ${item.label}"
                                    }
                                    .testTag("chip_report_period_${item.name}")
                            )
                        }
                    }

                    if (filter != BoLocThoiGian.TAT_CA) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            OutlinedButton(
                                onClick = {
                                    refDate = shiftReferenceDate(refDate, filter, -1)
                                    selectedCellKey = null
                                },
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .semantics { contentDescription = "Lùi về kỳ trước" }
                            ) {
                                Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = null)
                                Text("Trước", fontSize = 13.sp)
                            }

                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier
                                    .weight(1f)
                                    .padding(horizontal = 4.dp)
                                    .clickable {
                                        refDate = todayDateStr()
                                        selectedCellKey = null
                                    }
                                    .semantics(mergeDescendants = true) {
                                        contentDescription = "Đang xem ${formatPeriodLabel(refDate, filter)}. Chạm đúp để quay về hôm nay."
                                    }
                            ) {
                                Text(
                                    text = formatPeriodLabel(refDate, filter),
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 16.sp,
                                    color = spaTitleColor(),
                                    textAlign = TextAlign.Center
                                )
                                Text(
                                    text = "Chạm để về hiện tại",
                                    fontSize = 11.sp,
                                    color = spaAccentTextColor(),
                                    textAlign = TextAlign.Center
                                )
                            }

                            OutlinedButton(
                                onClick = {
                                    refDate = shiftReferenceDate(refDate, filter, 1)
                                    selectedCellKey = null
                                },
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .semantics { contentDescription = "Tiến sang kỳ tiếp theo" }
                            ) {
                                Text("Sau", fontSize = 13.sp)
                                Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null)
                            }
                        }
                    }
                }
            }
        }

        // 2. BẢNG TỔNG KẾT 2 Ô CÂN ĐỐI 1:1: Ô DOANH THU & Ô CHI
        item {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = spaCardBorder(),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .semantics(mergeDescendants = true) {
                        contentDescription = "Tổng kết $activePeriodLabel: Doanh thu thực nhận sau khi trừ hết phí là ${formatVndSpeakable(doanhThuSauTruHetPhi)}. Tổng chi phí là ${formatVndSpeakable(tongChiPhi)}, gồm hoa hồng KTV ${formatVndSpeakable(tongHoaHongTatCaKtv)} và chi phí khác ${formatVndSpeakable(chiKhacNgoaiKtv)}."
                    }
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    val accessible = isAccessibleContrastTheme()
                    Text(
                        "TỔNG KẾT DOANH THU ($activePeriodLabel)",
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 14.sp,
                        color = spaTitleColor()
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        // Ô 1: DOANH THU THỰC NHẬN (Lãi sau khi trừ hết phí)
                        val o1Container = if (accessible) {
                            if (doanhThuSauTruHetPhi >= 0) MaterialTheme.colorScheme.tertiaryContainer else MaterialTheme.colorScheme.errorContainer
                        } else {
                            if (doanhThuSauTruHetPhi >= 0) SpaSageGreen.copy(alpha = 0.14f) else SpaDanger.copy(alpha = 0.14f)
                        }
                        val o1Border = if (accessible) {
                            if (doanhThuSauTruHetPhi >= 0) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.error
                        } else {
                            if (doanhThuSauTruHetPhi >= 0) SpaSageGreen else SpaDanger
                        }
                        val o1TitleColor = if (accessible) {
                            if (doanhThuSauTruHetPhi >= 0) MaterialTheme.colorScheme.onTertiaryContainer else MaterialTheme.colorScheme.onErrorContainer
                        } else {
                            SpaRosewoodDark
                        }
                        val o1ValueColor = if (accessible) {
                            if (doanhThuSauTruHetPhi >= 0) MaterialTheme.colorScheme.onTertiaryContainer else MaterialTheme.colorScheme.onErrorContainer
                        } else {
                            if (doanhThuSauTruHetPhi >= 0) SpaSageGreen else SpaDanger
                        }
                        Surface(
                            color = o1Container,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.5.dp, o1Border),
                            modifier = Modifier
                                .weight(1f)
                                .clickable { showDoanhThuDialog = true }
                                .semantics {
                                    contentDescription = "Doanh thu chủ quán thực nhận: ${formatVndSpeakable(doanhThuSauTruHetPhi)}. Nhấn để mở bảng chi tiết."
                                }
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 12.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    "DOANH THU (CHỦ NHẬN)",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = o1TitleColor,
                                    textAlign = TextAlign.Center,
                                    softWrap = true,
                                    maxLines = 3
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = if (doanhThuSauTruHetPhi >= 0) "+${formatVnd(doanhThuSauTruHetPhi)}" else "-${formatVnd(-doanhThuSauTruHetPhi)}",
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 18.sp,
                                    color = o1ValueColor,
                                    textAlign = TextAlign.Center,
                                    softWrap = true,
                                    maxLines = 3
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = "Đã trừ hết phí • Chạm xem",
                                    fontSize = 10.sp,
                                    color = if (accessible) o1TitleColor.copy(alpha = 0.9f) else MaterialTheme.colorScheme.onSurfaceVariant,
                                    textAlign = TextAlign.Center,
                                    softWrap = true,
                                    maxLines = 3
                                )
                            }
                        }

                        // Ô 2: TỔNG CHI PHÍ (Gồm cả trích hoa hồng cho KTV và các chi phí vặt)
                        val o2Container = if (accessible) MaterialTheme.colorScheme.errorContainer else SpaDanger.copy(alpha = 0.12f)
                        val o2Border = if (accessible) MaterialTheme.colorScheme.error else SpaDanger.copy(alpha = 0.5f)
                        val o2TextColor = if (accessible) MaterialTheme.colorScheme.onErrorContainer else SpaDanger
                        Surface(
                            color = o2Container,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.5.dp, o2Border),
                            modifier = Modifier
                                .weight(1f)
                                .clickable { showChiPhiDialog = true }
                                .semantics {
                                    contentDescription = "Tổng chi phí: ${formatVndSpeakable(tongChiPhi)}. Nhấn để mở bảng chi tiết."
                                }
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 12.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    "TỔNG CHI PHÍ",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = o2TextColor,
                                    textAlign = TextAlign.Center,
                                    softWrap = true,
                                    maxLines = 3
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "-${formatVnd(tongChiPhi)}",
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 18.sp,
                                    color = o2TextColor,
                                    textAlign = TextAlign.Center,
                                    softWrap = true,
                                    maxLines = 3
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = "Gồm hoa hồng & chi vặt • Chạm xem",
                                    fontSize = 10.sp,
                                    color = if (accessible) o2TextColor.copy(alpha = 0.9f) else MaterialTheme.colorScheme.onSurfaceVariant,
                                    textAlign = TextAlign.Center,
                                    softWrap = true,
                                    maxLines = 3
                                )
                            }
                        }
                    }
                }
            }
        }

        // 2b. XUẤT BÁO CÁO EXCEL / CSV & CHIA SẺ ZALO / DRIVE + TÌM KHÁCH HÀNG
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("card_export_csv_report")
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "📊 XUẤT BÁO CÁO EXCEL / CSV ($activePeriodLabel)",
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 14.sp,
                        color = spaTitleColor()
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = {
                                try {
                                    val csvContent = store.taoNoiDungBaoCaoCsv(filter, refDate, selectedCellKey)
                                    val reportDir = File(context.cacheDir, "shared_reports").apply { mkdirs() }
                                    val fileName = "BaoCaoSpa_${todayDateStr()}.csv"
                                    val file = File(reportDir, fileName)
                                    file.writeText(csvContent, Charsets.UTF_8)
                                    val fileUri = FileProvider.getUriForFile(
                                        context,
                                        "${BuildConfig.APPLICATION_ID}.fileprovider",
                                        file
                                    )
                                    val sendIntent = Intent(Intent.ACTION_SEND).apply {
                                        type = "text/csv"
                                        putExtra(Intent.EXTRA_STREAM, fileUri)
                                        putExtra(Intent.EXTRA_SUBJECT, "Báo cáo Spa $activePeriodLabel")
                                        putExtra(Intent.EXTRA_TEXT, "Báo cáo doanh thu & bảng lương KTV ($activePeriodLabel)")
                                        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                                    }
                                    val chooser = Intent.createChooser(sendIntent, "Chia sẻ báo cáo qua Zalo / Drive / Email").apply {
                                        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                    }
                                    context.startActivity(chooser)
                                    FeedbackHelper.playSuccessConfirmFeedback(context, store.audioHapticFeedbackEnabled)
                                } catch (e: Exception) {
                                    Toast.makeText(context, "Không thể chia sẻ báo cáo: ${e.message}", Toast.LENGTH_LONG).show()
                                }
                            },
                            colors = spaSuccessButtonColors(),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .semantics { contentDescription = "Chia sẻ file báo cáo Excel CSV qua Zalo, Drive hoặc Email" }
                                .testTag("btn_share_csv_report")
                        ) {
                            Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Chia sẻ CSV", fontWeight = FontWeight.Bold, fontSize = 13.sp, textAlign = TextAlign.Center)
                        }

                        OutlinedButton(
                            onClick = {
                                exportCsvLauncher.launch("BaoCaoSpa_${todayDateStr()}.csv")
                            },
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .semantics { contentDescription = "Lưu file báo cáo Excel CSV về bộ nhớ máy" }
                                .testTag("btn_save_csv_report")
                        ) {
                            Icon(Icons.Default.FileDownload, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Lưu về máy", fontWeight = FontWeight.Bold, fontSize = 13.sp, textAlign = TextAlign.Center)
                        }
                    }

                    OutlinedTextField(
                        value = customerSearchQuery,
                        onValueChange = { customerSearchQuery = it },
                        label = { Text("Tra cứu chi tiêu khách hàng theo tên hoặc SĐT") },
                        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                        trailingIcon = {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                if (customerSearchQuery.isNotEmpty()) {
                                    IconButton(
                                        onClick = { customerSearchQuery = "" },
                                        modifier = Modifier.sizeIn(minWidth = 48.dp, minHeight = 48.dp)
                                    ) {
                                        Icon(Icons.Default.Clear, contentDescription = "Xóa từ khóa tìm khách")
                                    }
                                }
                                VoiceInputIconButton(
                                    contentDescription = "Nói tên hoặc SĐT khách hàng để tra cứu chi tiêu",
                                    onResult = { spoken -> customerSearchQuery = spoken }
                                )
                            }
                        },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    if (customerSearchQuery.isNotBlank()) {
                        if (filteredKhachStats.isEmpty()) {
                            Text(
                                text = gehihiSuggestionText,
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        } else {
                            filteredKhachStats.take(4).forEach { stat ->
                                Text(
                                    text = "• ${stat.kh.ten} (${stat.sdtDinhDanh}): ${stat.soLuotDichVuLe} lượt lẻ, ${stat.soLuotDungGoi} lượt gói • Tổng chi ${formatVnd(stat.tongTienDaChi)}",
                                    fontSize = 12.5.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = spaTitleColor()
                                )
                            }
                        }
                    }
                }
            }
        }

        // 3. Ô LỊCH LÃI RÒNG CHỦ QUÁN (CHẠM VÀO Ô ĐỂ LỌC NHANH)
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("calendar_grid_report_card")
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Ô LỊCH CHỦ QUÁN THỰC NHẬN",
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 14.sp,
                                color = spaTitleColor()
                            )
                            Text(
                                text = if (selectedCell != null) {
                                    "Đang lọc: ${selectedCell.moTaDayDu} (Chạm lại ô để bỏ lọc)"
                                } else {
                                    "Chạm vào ô ngày/tháng bất kỳ để lọc chi tiết bên dưới"
                                },
                                fontSize = 12.sp,
                                color = if (selectedCell != null) spaAccentTextColor() else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        if (selectedCell != null) {
                            TextButton(
                                onClick = { selectedCellKey = null },
                                modifier = Modifier.heightIn(min = 48.dp)
                            ) {
                                Text("Xem toàn kỳ", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            }
                        }
                    }

                    val accessible = isAccessibleContrastTheme()
                    val chunkedCells = oLichList.chunked(gridColumns)
                    chunkedCells.forEach { rowCells ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            rowCells.forEach { cell ->
                                val isSelected = selectedCellKey == cell.keyDate
                                val hasActivity = cell.soVeDaChot > 0 || cell.tongThu > 0L || cell.tongPhiChi > 0L
                                val netColor = when {
                                    cell.doanhThuSauTruPhi > 0L -> spaSuccessTextColor()
                                    cell.doanhThuSauTruPhi < 0L -> spaDangerTextColor()
                                    else -> MaterialTheme.colorScheme.onSurfaceVariant
                                }
                                val bgColor = when {
                                    isSelected -> if (accessible) MaterialTheme.colorScheme.primaryContainer else SpaRosewood.copy(alpha = 0.16f)
                                    hasActivity -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = if (accessible) 0.85f else 0.65f)
                                    else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = if (accessible) 0.75f else 0.45f)
                                }
                                val borderColor = when {
                                    isSelected -> if (accessible) MaterialTheme.colorScheme.primary else SpaRosewoodDark
                                    hasActivity -> if (accessible) MaterialTheme.colorScheme.outline else SpaChampagne
                                    else -> if (accessible) MaterialTheme.colorScheme.outline.copy(alpha = 0.45f) else Color.Transparent
                                }

                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 64.dp)
                                        .background(bgColor, RoundedCornerShape(10.dp))
                                        .border(
                                            width = if (isSelected) 2.dp else 1.dp,
                                            color = borderColor,
                                            shape = RoundedCornerShape(10.dp)
                                        )
                                        .clickable {
                                            selectedCellKey = cell.keyDate
                                            cellDialogItem = cell
                                        }
                                        .padding(horizontal = 6.dp, vertical = 8.dp)
                                        .semantics(mergeDescendants = true) {
                                            contentDescription = "${cell.moTaDayDu}: ${cell.soVeDaChot} vé, thu ${formatVndSpeakable(cell.tongThu)}, chi ${formatVndSpeakable(cell.tongPhiChi)}, chủ nhận ${formatVndSpeakable(cell.doanhThuSauTruPhi)}. Chạm đúp để mở cửa sổ chi tiết."
                                        }
                                        .testTag("calendar_cell_${cell.keyDate}"),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.Center
                                    ) {
                                        Text(
                                            text = cell.tieuDeO,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 12.sp,
                                            color = if (isSelected) {
                                                if (accessible) MaterialTheme.colorScheme.onPrimaryContainer else SpaRosewoodDark
                                            } else {
                                                MaterialTheme.colorScheme.onSurface
                                            },
                                            textAlign = TextAlign.Center
                                        )
                                        Spacer(modifier = Modifier.height(2.dp))
                                        Text(
                                            text = if (hasActivity) formatVndCompact(cell.doanhThuSauTruPhi) else "0đ",
                                            fontWeight = FontWeight.ExtraBold,
                                            fontSize = if (gridColumns >= 4) 12.sp else 14.sp,
                                            color = netColor,
                                            maxLines = 2,
                                            softWrap = true,
                                            textAlign = TextAlign.Center,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        if (cell.soVeDaChot > 0) {
                                            Text(
                                                text = "${cell.soVeDaChot} vé",
                                                fontSize = 10.sp,
                                                color = if (accessible) MaterialTheme.colorScheme.onPrimaryContainer else SpaRosewood,
                                                textAlign = TextAlign.Center
                                            )
                                        }
                                    }
                                }
                            }
                            val emptySlots = gridColumns - rowCells.size
                            repeat(emptySlots) {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }
            }
        }

        // 4. DỮ LIỆU THU NHẬP CỦA NHÂN VIÊN KÈM CHI TIẾT LÀM DỊCH VỤ NÀO & HOA HỒNG NHƯ NÀO
        item {
            SectionTitle(
                title = "Thu nhập Nhân viên & Chi tiết Dịch vụ / Hoa hồng ($activePeriodLabel)",
                subtitle = "Hiển thị trực tiếp từng KTV làm dịch vụ nào, hoa hồng bao nhiêu trong 1 ngày, 1 tháng, 1 năm hoặc từ trước đến giờ"
            )
        }

        items(bangLuongList, key = { it.nv.id }) { item ->
            val dichVuGroupMap = item.danhSachLuot.groupBy { it.tenDichVu }
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("payroll_card_${item.nv.id}")
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .semantics(mergeDescendants = true) {
                                val chiTietText = if (dichVuGroupMap.isEmpty()) {
                                    "Chưa có lượt làm nào đã chốt."
                                } else {
                                    dichVuGroupMap.entries.joinToString("; ") { (tenDv, ds) ->
                                        "$tenDv: ${ds.size} lượt, hoa hồng ${formatVndSpeakable(ds.sumOf { l -> l.hoaHongKtv })}"
                                    }
                                }
                                contentDescription = "Nhân viên ${item.nv.ten} (${item.nv.sdt}), trong $activePeriodLabel đã làm ${item.tongSoLuot} lượt (${item.tongPhutLam} phút), tổng thu nhập hoa hồng ${formatVndSpeakable(item.tongHoaHong)}. Chi tiết dịch vụ: $chiTietText."
                            }
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "${item.nv.ten} (${item.nv.sdt})",
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 16.sp,
                                    color = spaTitleColor()
                                )
                                Text(
                                    text = "Số lượt đã chốt: ${item.tongSoLuot} lượt • Tổng giờ làm: ${item.tongPhutLam} phút",
                                    fontSize = 13.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Text(
                                text = formatVnd(item.tongHoaHong),
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 17.sp,
                                color = spaSuccessTextColor()
                            )
                        }

                        if (dichVuGroupMap.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Surface(
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(10.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(
                                        text = "Chi tiết làm dịch vụ nào & hoa hồng nhận được:",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.sp,
                                        color = spaTitleColor()
                                    )
                                    dichVuGroupMap.entries.forEach { (tenDv, dsLuot) ->
                                        val tongHhDv = dsLuot.sumOf { it.hoaHongKtv }
                                        val donGiaHh = dsLuot.firstOrNull()?.hoaHongKtv ?: 0L
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Text(
                                                text = "• $tenDv (${dsLuot.size} lượt × ${formatVnd(donGiaHh)})",
                                                fontSize = 13.sp,
                                                modifier = Modifier.weight(1f)
                                            )
                                            Text(
                                                text = "+${formatVnd(tongHhDv)}",
                                                fontSize = 13.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = spaSuccessTextColor()
                                            )
                                        }
                                    }
                                }
                            }
                        } else {
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "Chưa phát sinh lượt làm đã chốt trong khoảng thời gian này.",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Button(
                        onClick = { selectedNvIdForDetail = item.nv.id },
                        colors = spaPrimaryButtonColors(),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .semantics {
                                contentDescription = "Xem nhật ký từng khung giờ và gửi phiếu lương Zalo của ${item.nv.ten} trong $activePeriodLabel"
                            }
                            .testTag("btn_detail_payroll_${item.nv.id}")
                    ) {
                        Text(
                            "Xem từng ca làm & Gửi phiếu lương (${item.tongSoLuot} lượt)",
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(72.dp)) }
    }

    // HỘP THOẠI CHI TIẾT DOANH THU THỰC NHẬN (KHI CHẠM VÀO Ô DOANH THU)
    if (showDoanhThuDialog) {
        val accessible = isAccessibleContrastTheme()
        val thuBoxBg = if (accessible) MaterialTheme.colorScheme.tertiaryContainer else SpaSageGreen.copy(alpha = 0.12f)
        val thuBoxText = if (accessible) MaterialTheme.colorScheme.onTertiaryContainer else SpaSageGreen
        val chiBoxBg = if (accessible) MaterialTheme.colorScheme.errorContainer else SpaDanger.copy(alpha = 0.12f)
        val chiBoxText = if (accessible) MaterialTheme.colorScheme.onErrorContainer else SpaDanger
        val netBg = if (accessible) {
            if (doanhThuSauTruHetPhi >= 0) MaterialTheme.colorScheme.tertiaryContainer else MaterialTheme.colorScheme.errorContainer
        } else {
            (if (doanhThuSauTruHetPhi >= 0) SpaSageGreen else SpaDanger).copy(alpha = 0.18f)
        }
        val netText = if (accessible) {
            if (doanhThuSauTruHetPhi >= 0) MaterialTheme.colorScheme.onTertiaryContainer else MaterialTheme.colorScheme.onErrorContainer
        } else {
            if (doanhThuSauTruHetPhi >= 0) SpaSageGreen else SpaDanger
        }
        AlertDialog(
            onDismissRequest = { showDoanhThuDialog = false },
            title = {
                Column(modifier = Modifier.semantics { heading() }) {
                    Text(
                        "Chi tiết Doanh thu ($activePeriodLabel)",
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        color = spaTitleColor()
                    )
                    Text(
                        "Khoản tiền chủ quán thực nhận sau khi trừ hết chi phí",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            },
            text = {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Surface(
                        color = thuBoxBg,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("1. Thu vé hoàn thành (${veDaChot.size} vé):", fontWeight = FontWeight.SemiBold, fontSize = 13.sp, color = if (accessible) thuBoxText else MaterialTheme.colorScheme.onSurface)
                                Text("+${formatVnd(thuTuVeLe)}", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = thuBoxText)
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("2. Thu ngoài lề / Bán gói:", fontWeight = FontWeight.SemiBold, fontSize = 13.sp, color = if (accessible) thuBoxText else MaterialTheme.colorScheme.onSurface)
                                Text("+${formatVnd(thuSoQuy)}", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = thuBoxText)
                            }
                            HorizontalDivider(modifier = Modifier.padding(vertical = 2.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("Tổng thu gộp:", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = if (accessible) thuBoxText else MaterialTheme.colorScheme.onSurface)
                                Text("+${formatVnd(tongDoanhThu)}", fontWeight = FontWeight.ExtraBold, fontSize = 15.sp, color = thuBoxText)
                            }
                        }
                    }

                    Surface(
                        color = chiBoxBg,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Tổng chi phí khấu trừ:", fontWeight = FontWeight.SemiBold, fontSize = 13.sp, color = if (accessible) chiBoxText else MaterialTheme.colorScheme.onSurface)
                            Text("-${formatVnd(tongChiPhi)}", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = chiBoxText)
                        }
                    }

                    Surface(
                        color = netBg,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("THỰC NHẬN:", fontWeight = FontWeight.ExtraBold, fontSize = 14.sp, color = if (accessible) netText else SpaRosewoodDark)
                            Text(
                                if (doanhThuSauTruHetPhi >= 0) "+${formatVnd(doanhThuSauTruHetPhi)}" else "-${formatVnd(-doanhThuSauTruHetPhi)}",
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 17.sp,
                                color = netText
                            )
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = { showDoanhThuDialog = false },
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Text("Đóng", fontWeight = FontWeight.Bold)
                }
            }
        )
    }

    // HỘP THOẠI CHI TIẾT TỔNG CHI PHÍ (KHI CHẠM VÀO Ô CHI PHÍ)
    if (showChiPhiDialog) {
        val accessible = isAccessibleContrastTheme()
        val chiBoxBg = if (accessible) MaterialTheme.colorScheme.errorContainer else SpaDanger.copy(alpha = 0.12f)
        val chiBoxText = if (accessible) MaterialTheme.colorScheme.onErrorContainer else SpaDanger
        AlertDialog(
            onDismissRequest = { showChiPhiDialog = false },
            title = {
                Column(modifier = Modifier.semantics { heading() }) {
                    Text(
                        "Chi tiết Tổng chi phí ($activePeriodLabel)",
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        color = spaDangerTextColor()
                    )
                    Text(
                        "Bao gồm hoa hồng KTV và mọi khoản chi ngoài lề",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            },
            text = {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Surface(
                        color = chiBoxBg,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("1. Hoa hồng trả KTV:", fontWeight = FontWeight.SemiBold, fontSize = 13.sp, color = if (accessible) chiBoxText else MaterialTheme.colorScheme.onSurface)
                                Text("-${formatVnd(tongHoaHongTatCaKtv)}", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = chiBoxText)
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("2. Chi khác / Chi ngoài lề:", fontWeight = FontWeight.SemiBold, fontSize = 13.sp, color = if (accessible) chiBoxText else MaterialTheme.colorScheme.onSurface)
                                Text("-${formatVnd(chiKhacNgoaiKtv)}", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = chiBoxText)
                            }
                            HorizontalDivider(modifier = Modifier.padding(vertical = 2.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("TỔNG CHI:", fontWeight = FontWeight.ExtraBold, fontSize = 14.sp, color = chiBoxText)
                                Text("-${formatVnd(tongChiPhi)}", fontWeight = FontWeight.ExtraBold, fontSize = 17.sp, color = chiBoxText)
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = { showChiPhiDialog = false },
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Text("Đóng", fontWeight = FontWeight.Bold)
                }
            }
        )
    }

    // CỬA SỔ HỘP THOẠI CHI TIẾT 3 MỤC: SỐ VÉ, SỐ TIỀN THU, SỐ TIỀN CHI KHI BẤM VÀO Ô LỊCH
    cellDialogItem?.let { cell ->
        val cellNet = cell.doanhThuSauTruPhi
        val accessible = isAccessibleContrastTheme()
        val cellThuBg = if (accessible) MaterialTheme.colorScheme.tertiaryContainer else SpaSageGreen.copy(alpha = 0.12f)
        val cellThuText = if (accessible) MaterialTheme.colorScheme.onTertiaryContainer else SpaSageGreen
        val cellChiBg = if (accessible) MaterialTheme.colorScheme.errorContainer else SpaDanger.copy(alpha = 0.12f)
        val cellChiText = if (accessible) MaterialTheme.colorScheme.onErrorContainer else SpaDanger
        AlertDialog(
            onDismissRequest = { cellDialogItem = null },
            title = {
                Column(modifier = Modifier.semantics { heading() }) {
                    Text(
                        "Chi tiết ngày ${cell.tieuDeO}",
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp
                    )
                    Text(
                        cell.moTaDayDu,
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            },
            text = {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // MỤC 1: SỐ VÉ
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("1. Số vé hoàn thành:", fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                            Text("${cell.soVeDaChot} vé", fontWeight = FontWeight.ExtraBold, fontSize = 16.sp, color = spaTitleColor())
                        }
                    }

                    // MỤC 2: SỐ TIỀN THU
                    Surface(
                        color = cellThuBg,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("2. Số tiền thu:", fontWeight = FontWeight.SemiBold, fontSize = 14.sp, color = if (accessible) cellThuText else MaterialTheme.colorScheme.onSurface)
                            Text("+${formatVnd(cell.tongThu)}", fontWeight = FontWeight.ExtraBold, fontSize = 16.sp, color = cellThuText)
                        }
                    }

                    // MỤC 3: SỐ TIỀN CHI
                    Surface(
                        color = cellChiBg,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("3. Số tiền chi:", fontWeight = FontWeight.SemiBold, fontSize = 14.sp, color = if (accessible) cellChiText else MaterialTheme.colorScheme.onSurface)
                            Text("-${formatVnd(cell.tongPhiChi)}", fontWeight = FontWeight.ExtraBold, fontSize = 16.sp, color = cellChiText)
                        }
                    }

                    HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Chủ nhận thực tế:", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        Text(
                            text = formatVnd(cellNet),
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 17.sp,
                            color = if (cellNet >= 0) spaSuccessTextColor() else spaDangerTextColor()
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = { cellDialogItem = null },
                    colors = spaPrimaryButtonColors(),
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Text("Đóng")
                }
            }
        )
    }

    val selectedSummary = bangLuongList.firstOrNull { it.nv.id == selectedNvIdForDetail }
    if (selectedSummary != null) {
        val detail = selectedSummary
        AlertDialog(
            onDismissRequest = { selectedNvIdForDetail = null },
            title = {
                Column(modifier = Modifier.semantics { heading() }) {
                    Text(
                        "Chi tiết Lương: ${detail.nv.ten}",
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp
                    )
                    Text(
                        "$activePeriodLabel • ${detail.tongSoLuot} lượt • Hoa hồng: ${formatVnd(detail.tongHoaHong)}",
                        fontSize = 13.sp,
                        color = spaSuccessTextColor(),
                        fontWeight = FontWeight.Bold
                    )
                }
            },
            text = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 380.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (detail.danhSachLuot.isEmpty()) {
                        Text(
                            "Trong $activePeriodLabel, nhân viên ${detail.nv.ten} chưa có lượt làm nào đã chốt.",
                            fontSize = 14.sp
                        )
                    } else {
                        detail.danhSachLuot.forEachIndexed { index, luotItem ->
                            Card(
                                shape = RoundedCornerShape(12.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .semantics(mergeDescendants = true) {
                                        contentDescription = "Lượt ${index + 1}: Ngày ${luotItem.ngay}, khung giờ ${luotItem.khungGio} (${luotItem.soPhut} phút). Khách hàng ${luotItem.tenKhach}. Dịch vụ ${luotItem.tenDichVu} (${luotItem.loaiVe}). Hoa hồng nhận được: ${formatVndSpeakable(luotItem.hoaHongKtv)}."
                                    }
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(
                                            "Lượt #${index + 1} • ${luotItem.ngay}",
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 13.sp,
                                            color = spaTitleColor()
                                        )
                                        Text(
                                            "+${formatVnd(luotItem.hoaHongKtv)}",
                                            fontWeight = FontWeight.ExtraBold,
                                            fontSize = 15.sp,
                                            color = spaSuccessTextColor()
                                        )
                                    }
                                    Text(
                                        "Giờ làm: ${luotItem.khungGio} (${luotItem.soPhut} phút)",
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    Text(
                                        "Khách: ${luotItem.tenKhach} • ${luotItem.loaiVe}",
                                        fontSize = 13.sp
                                    )
                                    Text(
                                        "Dịch vụ: ${luotItem.tenDichVu}",
                                        fontSize = 13.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val phieuLuong = buildString {
                            appendLine("PHIẾU LƯƠNG & HOA HỒNG KTV - KHIẾM THỊ VIỆT")
                            appendLine("KTV: ${detail.nv.ten} (${detail.nv.sdt})")
                            appendLine("Kỳ lương: $activePeriodLabel")
                            appendLine("Tổng số lượt: ${detail.tongSoLuot} lượt (${detail.tongPhutLam} phút)")
                            appendLine("Tổng hoa hồng nhận: ${formatVnd(detail.tongHoaHong)}")
                            appendLine("────────────────────")
                            detail.danhSachLuot.forEachIndexed { i, l ->
                                appendLine("${i + 1}. ${l.ngay} (${l.khungGio}): KH ${l.tenKhach} - ${l.tenDichVu} -> Hoa hồng: +${formatVnd(l.hoaHongKtv)}")
                            }
                        }.trim()
                        sharePlainText(context, "Phiếu lương ${detail.nv.ten}", phieuLuong)
                    },
                    colors = spaPrimaryButtonColors(),
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Gửi phiếu lương Zalo", textAlign = TextAlign.Center)
                }
            },
            dismissButton = {
                TextButton(onClick = { selectedNvIdForDetail = null }, modifier = Modifier.heightIn(min = 48.dp)) { Text("Đóng") }
            }
        )
    }
}

