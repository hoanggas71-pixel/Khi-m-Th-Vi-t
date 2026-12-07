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
// TAB 0: VẬN HÀNH VÉ TỐI GIẢN CHO TALKBACK
// Nhân viên chỉ thêm vé, hoàn thành vé đang làm, xóa vé đang làm.
// Vé đã hoàn thành (Chờ chốt / Đã chốt) bị khóa sửa/xóa đối với nhân viên thường!
// =========================================================================

@Composable
fun SpaDashboardCockpitBar(
    store: SpaStore,
    veDangLamCount: Int,
    veChoChotCount: Int,
    veDaChotCount: Int,
    mucVeChon: Int,
    onSelectMucVe: (Int) -> Unit
) {
    val canViewRevenue = store.currentUser.isAdmin() || store.currentUser.hasPermission(QuyenHan.CAN_VIEW_REVENUE)
    val doanhThuHomNay = store.luots.filter { it.daHoanTat && it.ngay == todayDateStr() }.sumOf { it.thu }
    val accessible = isAccessibleContrastTheme()

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // Cockpit Item 1: Đang làm
        Surface(
            onClick = { onSelectMucVe(0) },
            shape = RoundedCornerShape(16.dp),
            color = if (mucVeChon == 0) {
                if (accessible) MaterialTheme.colorScheme.tertiaryContainer else SpaSageLight
            } else {
                MaterialTheme.colorScheme.surface
            },
            border = BorderStroke(
                width = if (mucVeChon == 0) 1.5.dp else 1.dp,
                color = if (mucVeChon == 0) {
                    if (accessible) MaterialTheme.colorScheme.tertiary else SpaSageGreen
                } else {
                    if (accessible) MaterialTheme.colorScheme.outline else Color(0xFFDDE7E3)
                }
            ),
            tonalElevation = if (mucVeChon == 0) 2.dp else 0.dp,
            modifier = Modifier
                .weight(1f)
                .heightIn(min = 48.dp)
                .semantics {
                    contentDescription = "Mục đang phục vụ: $veDangLamCount khách đang làm. Chạm đúp để xem."
                }
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 6.dp, vertical = 10.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .background(spaSuccessTextColor(), CircleShape)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "Đang làm",
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Medium,
                        color = if (mucVeChon == 0) {
                            if (accessible) MaterialTheme.colorScheme.onTertiaryContainer else Color(0xFF065F46)
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        },
                        textAlign = TextAlign.Center
                    )
                }
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "$veDangLamCount",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = if (mucVeChon == 0) {
                        if (accessible) MaterialTheme.colorScheme.onTertiaryContainer else Color(0xFF065F46)
                    } else {
                        MaterialTheme.colorScheme.onSurface
                    }
                )
            }
        }

        // Cockpit Item 2: Chờ chốt
        Surface(
            onClick = { onSelectMucVe(1) },
            shape = RoundedCornerShape(16.dp),
            color = if (mucVeChon == 1) {
                if (accessible) MaterialTheme.colorScheme.errorContainer else SpaDangerLight
            } else {
                MaterialTheme.colorScheme.surface
            },
            border = BorderStroke(
                width = if (mucVeChon == 1) 1.5.dp else 1.dp,
                color = if (mucVeChon == 1) {
                    if (accessible) MaterialTheme.colorScheme.error else SpaDanger
                } else {
                    if (accessible) MaterialTheme.colorScheme.outline else Color(0xFFDDE7E3)
                }
            ),
            tonalElevation = if (mucVeChon == 1) 2.dp else 0.dp,
            modifier = Modifier
                .weight(1f)
                .heightIn(min = 48.dp)
                .semantics {
                    contentDescription = "Mục chờ chốt tiền: $veChoChotCount vé chờ thanh toán. Chạm đúp để xem."
                }
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 6.dp, vertical = 10.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .background(spaDangerTextColor(), CircleShape)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "Chờ chốt",
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Medium,
                        color = if (mucVeChon == 1) {
                            if (accessible) MaterialTheme.colorScheme.onErrorContainer else Color(0xFF991B1B)
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        },
                        textAlign = TextAlign.Center
                    )
                }
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "$veChoChotCount",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = if (mucVeChon == 1) {
                        if (accessible) MaterialTheme.colorScheme.onErrorContainer else SpaDanger
                    } else {
                        MaterialTheme.colorScheme.onSurface
                    }
                )
            }
        }

        // Cockpit Item 3: Doanh thu / Đã chốt hôm nay
        Surface(
            onClick = { onSelectMucVe(2) },
            shape = RoundedCornerShape(16.dp),
            color = if (mucVeChon == 2) {
                if (accessible) MaterialTheme.colorScheme.primaryContainer else SpaChampagneLight
            } else {
                MaterialTheme.colorScheme.surface
            },
            border = BorderStroke(
                width = if (mucVeChon == 2) 1.5.dp else 1.dp,
                color = if (mucVeChon == 2) {
                    if (accessible) MaterialTheme.colorScheme.primary else SpaChampagne
                } else {
                    if (accessible) MaterialTheme.colorScheme.outline else Color(0xFFDDE7E3)
                }
            ),
            tonalElevation = if (mucVeChon == 2) 2.dp else 0.dp,
            modifier = Modifier
                .weight(1.2f)
                .heightIn(min = 48.dp)
                .semantics {
                    contentDescription = if (canViewRevenue) {
                        "Doanh thu hôm nay: ${formatVndSpeakable(doanhThuHomNay)}, đã chốt $veDaChotCount vé. Chạm đúp để xem."
                    } else {
                        "Đã chốt hôm nay: $veDaChotCount vé xong. Chạm đúp để xem."
                    }
                }
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 6.dp, vertical = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = if (canViewRevenue) Icons.Default.AccountBalanceWallet else Icons.Default.CheckCircle,
                        contentDescription = null,
                        tint = spaAccentTextColor(),
                        modifier = Modifier.size(13.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = if (canViewRevenue) "Doanh thu" else "Đã chốt",
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Medium,
                        color = if (mucVeChon == 2) {
                            if (accessible) MaterialTheme.colorScheme.onPrimaryContainer else SpaRosewoodDark
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        },
                        textAlign = TextAlign.Center
                    )
                }
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = if (canViewRevenue) formatVnd(doanhThuHomNay) else "$veDaChotCount vé",
                    fontSize = if (canViewRevenue) 13.5.sp else 18.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = if (mucVeChon == 2 && accessible) MaterialTheme.colorScheme.onPrimaryContainer else spaTitleColor(),
                    maxLines = 2,
                    softWrap = true,
                    textAlign = TextAlign.Center,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
fun TabVanHanhVe(
    store: SpaStore,
    mucVeChon: Int,
    onChangeMucVe: (Int) -> Unit,
    timerTickNowMs: Long = System.currentTimeMillis()
) {
    val context = LocalContext.current
    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { _ -> }
    var showMoVeDialog by remember { mutableStateOf(false) }
    var veCanHoanThanh by remember { mutableStateOf<Luot?>(null) }
    var veCanSuaChiTiet by remember { mutableStateOf<Luot?>(null) }
    var veCanChotXacNhan by remember { mutableStateOf<Luot?>(null) }
    var veCanXoaConfirm by remember { mutableStateOf<Luot?>(null) }
    var veCanHuyHenGioConfirm by remember { mutableStateOf<Luot?>(null) }
    var ticketSearchQuery by rememberSaveable { mutableStateOf("") }

    val veDangLam = store.luots.filter { it.dangLam }
    val veChoChot = store.luots.filter { it.choChot }
    val veDaChotHomNay = store.luots.filter { it.daHoanTat && it.ngay == todayDateStr() }

    val danhSachCoBan = when (mucVeChon) {
        0 -> veDangLam
        1 -> veChoChot
        else -> veDaChotHomNay
    }
    val danhSachHienThi = if (ticketSearchQuery.isBlank()) {
        danhSachCoBan
    } else {
        val qNorm = normalizeVietnameseText(ticketSearchQuery.trim())
        danhSachCoBan.filter { ve ->
            val khName = store.khs.firstOrNull { it.id == ve.khId }?.ten ?: ve.khTen
            val nvName = store.nvs.firstOrNull { it.id == ve.nvId }?.ten.orEmpty()
            val dvName = store.tenDichVuCuaVe(ve)
            normalizeVietnameseText("$khName ${ve.khSdt} $nvName $dvName").contains(qNorm)
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        Surface(
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 2.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
                Button(
                    onClick = { showMoVeDialog = true },
                    colors = spaPrimaryButtonColors(),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 52.dp)
                        .semantics {
                            contentDescription = "Mở vé mới. Chạm đúp để chọn khách hàng, kỹ thuật viên và dịch vụ."
                        }
                        .testTag("btn_open_new_ticket")
                ) {
                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(22.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("MỞ VÉ PHỤC VỤ MỚI", fontWeight = FontWeight.Bold, fontSize = 15.5.sp, textAlign = TextAlign.Center)
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Thanh Cockpit thống kê vận hành (phong cách Fresha / Boulevard)
                SpaDashboardCockpitBar(
                    store = store,
                    veDangLamCount = veDangLam.size,
                    veChoChotCount = veChoChot.size,
                    veDaChotCount = veDaChotHomNay.size,
                    mucVeChon = mucVeChon,
                    onSelectMucVe = onChangeMucVe
                )

                Spacer(modifier = Modifier.height(8.dp))

                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    TabRow(
                        selectedTabIndex = mucVeChon,
                        containerColor = MaterialTheme.colorScheme.surfaceVariant,
                        contentColor = spaTitleColor(),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Tab(
                            selected = mucVeChon == 0,
                            onClick = { onChangeMucVe(0) },
                            text = {
                                Text(
                                    "Đang làm (${veDangLam.size})",
                                    fontWeight = if (mucVeChon == 0) FontWeight.ExtraBold else FontWeight.Medium,
                                    fontSize = 13.sp
                                )
                            },
                            modifier = Modifier.semantics {
                                contentDescription = "Mục vé đang làm: có ${veDangLam.size} vé"
                            }
                        )
                        Tab(
                            selected = mucVeChon == 1,
                            onClick = { onChangeMucVe(1) },
                            text = {
                                Text(
                                    "Chờ chốt (${veChoChot.size})",
                                    fontWeight = if (mucVeChon == 1) FontWeight.ExtraBold else FontWeight.Medium,
                                    fontSize = 13.sp
                                )
                            },
                            modifier = Modifier.semantics {
                                contentDescription = "Mục vé chờ chốt: có ${veChoChot.size} vé"
                            }
                        )
                        Tab(
                            selected = mucVeChon == 2,
                            onClick = { onChangeMucVe(2) },
                            text = {
                                Text(
                                    "Đã chốt (${veDaChotHomNay.size})",
                                    fontWeight = if (mucVeChon == 2) FontWeight.ExtraBold else FontWeight.Medium,
                                    fontSize = 13.sp
                                )
                            },
                            modifier = Modifier.semantics {
                                contentDescription = "Mục vé đã chốt hôm nay: có ${veDaChotHomNay.size} vé"
                            }
                        )
                    }
                }
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                OutlinedTextField(
                    value = ticketSearchQuery,
                    onValueChange = { ticketSearchQuery = it },
                    label = { Text("Tìm vé theo tên khách, SĐT, KTV hoặc dịch vụ") },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                    trailingIcon = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            if (ticketSearchQuery.isNotEmpty()) {
                                IconButton(
                                    onClick = { ticketSearchQuery = "" },
                                    modifier = Modifier.sizeIn(minWidth = 48.dp, minHeight = 48.dp)
                                ) {
                                    Icon(Icons.Default.Clear, contentDescription = "Xóa từ khóa tìm vé")
                                }
                            }
                            VoiceInputIconButton(
                                contentDescription = "Nói tên khách hoặc KTV để tìm vé",
                                onResult = { spoken -> ticketSearchQuery = spoken }
                            )
                        }
                    },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
            if (danhSachHienThi.isEmpty()) {
                item {
                    val emptyMsg = when (mucVeChon) {
                        0 -> "Không có vé nào đang làm."
                        1 -> "Không có vé nào chờ chốt."
                        else -> "Chưa có vé nào chốt hôm nay."
                    }
                    EmptyStateCard(emptyMsg)
                }
            } else {
                items(danhSachHienThi, key = { it.id }) { ve ->
                    VeCardItemMinimal(
                        ve = ve,
                        store = store,
                        timerTickNowMs = timerTickNowMs,
                        onHoanThanh = { veCanHoanThanh = ve },
                        onXacNhanChot = { veCanChotXacNhan = ve },
                        onSuaGio = { veCanSuaChiTiet = ve },
                        onHuyHenGio = { veCanHuyHenGioConfirm = ve },
                        onDieuChinhHenGio = { deltaPhut -> store.dieuChinhHenGioVe(ve.id, deltaPhut) },
                        onXoaVe = { veCanXoaConfirm = ve }
                    )
                }
            }
            item { Spacer(modifier = Modifier.height(96.dp)) }
        }
    }

    veCanXoaConfirm?.let { targetVe ->
        val khLabel = store.khs.firstOrNull { it.id == targetVe.khId }?.ten ?: targetVe.khTen.ifBlank { "Khách lẻ" }
        AlertDialog(
            onDismissRequest = { veCanXoaConfirm = null },
            title = { Text("Xác nhận xóa vé", fontWeight = FontWeight.Bold, color = spaDangerTextColor()) },
            text = { Text("Bạn chắc chắn muốn xóa vé của khách \"$khLabel\" (${store.tenDichVuCuaVe(targetVe)})? Hành động này không thể hoàn tác.") },
            confirmButton = {
                Button(
                    onClick = {
                        val deleted = store.xoaVe(targetVe.id)
                        if (deleted) {
                            FeedbackHelper.playSuccessConfirmFeedback(context, store.audioHapticFeedbackEnabled)
                            Toast.makeText(context, "Đã xóa vé!", Toast.LENGTH_SHORT).show()
                        } else {
                            Toast.makeText(context, "Vé đã hoàn thành, chỉ Admin mới có quyền xóa!", Toast.LENGTH_SHORT).show()
                        }
                        veCanXoaConfirm = null
                    },
                    colors = spaDangerButtonColors(),
                    modifier = Modifier.heightIn(min = 48.dp)
                ) { Text("Xác nhận xóa", fontWeight = FontWeight.Bold) }
            },
            dismissButton = {
                TextButton(
                    onClick = { veCanXoaConfirm = null },
                    modifier = Modifier.heightIn(min = 48.dp)
                ) { Text("Hủy") }
            }
        )
    }

    veCanHuyHenGioConfirm?.let { targetVe ->
        val khLabel = store.khs.firstOrNull { it.id == targetVe.khId }?.ten ?: targetVe.khTen.ifBlank { "Khách lẻ" }
        AlertDialog(
            onDismissRequest = { veCanHuyHenGioConfirm = null },
            title = { Text("Hủy đồng hồ phục vụ?", fontWeight = FontWeight.Bold) },
            text = { Text("Tắt đếm ngược cho vé của khách \"$khLabel\"? Vé vẫn được giữ ở trạng thái Đang làm.") },
            confirmButton = {
                Button(
                    onClick = {
                        store.huyHenGioVe(targetVe.id)
                        veCanHuyHenGioConfirm = null
                    },
                    colors = spaDangerButtonColors(),
                    modifier = Modifier.heightIn(min = 48.dp)
                ) { Text("Xác nhận hủy giờ", fontWeight = FontWeight.Bold) }
            },
            dismissButton = {
                TextButton(
                    onClick = { veCanHuyHenGioConfirm = null },
                    modifier = Modifier.heightIn(min = 48.dp)
                ) { Text("Giữ lại") }
            }
        )
    }

    if (showMoVeDialog) {
        MoVeMoiDialog(
            store = store,
            onRequestTimerNotificationPermission = {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    val granted = ContextCompat.checkSelfPermission(
                        context,
                        Manifest.permission.POST_NOTIFICATIONS
                    ) == PackageManager.PERMISSION_GRANTED
                    if (!granted) {
                        runCatching {
                            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                        }
                    }
                }
            },
            onDismiss = {
                onChangeMucVe(0)
                showMoVeDialog = false
            }
        )
    }

    veCanHoanThanh?.let { ve ->
        HoanThanhVeDialog(
            ve = ve,
            store = store,
            onDismiss = { veCanHoanThanh = null }
        )
    }

    veCanChotXacNhan?.let { ve ->
        XacNhanChotVeDialog(
            ve = ve,
            store = store,
            onDismiss = { veCanChotXacNhan = null }
        )
    }

    veCanSuaChiTiet?.let { ve ->
        SuaGioVeDialog(
            ve = ve,
            store = store,
            onDismiss = { veCanSuaChiTiet = null }
        )
    }
}

@Composable
fun VeCardItemMinimal(
    ve: Luot,
    store: SpaStore,
    timerTickNowMs: Long = System.currentTimeMillis(),
    onHoanThanh: () -> Unit,
    onXacNhanChot: () -> Unit,
    onSuaGio: () -> Unit,
    onHuyHenGio: () -> Unit = {},
    onDieuChinhHenGio: (Int) -> Unit = {},
    onXoaVe: () -> Unit
) {
    val kh = store.khs.firstOrNull { it.id == ve.khId }
    val nv = store.nvs.firstOrNull { it.id == ve.nvId }
    val tenKhHienThi = kh?.ten ?: ve.khTen.ifBlank { "Khách lẻ" }
    val tenDichVu = store.tenDichVuCuaVe(ve)
    val hoaHong = store.tinhHoaHongVe(ve)

    val user = store.currentUser
    val isAdmin = user.isAdmin()
    val canDeleteThisTicket = user.canDeleteTicket(ve)
    val canModifyCompleted = user.canModifyCompletedTicket(ve)
    val canEditTicket = if (isAdmin) {
        true
    } else if (ve.dangLam) {
        user.hasPermission(QuyenHan.CAN_EDIT_TIME)
    } else {
        canModifyCompleted && user.hasPermission(QuyenHan.CAN_EDIT_TIME)
    }

    val trangThaiText = when {
        ve.dangLam -> "Đang làm từ ${ve.tgbd}"
        ve.choChot -> "Đã hoàn thành • Chờ chốt (${ve.tgbd} - ${ve.tgkt})"
        else -> "Đã chốt (${ve.tgbd} - ${ve.tgkt})"
    }

    val loaiThanhToanText = if (ve.dungGoi) "Trừ gói 0 đồng (LT)" else "Thu ${formatVndSpeakable(ve.thu)}"

    val talkBackSummary = buildString {
        append("$trangThaiText. ")
        append("Khách: $tenKhHienThi. ")
        append("KTV: ${nv?.ten ?: "Chưa rõ"}. ")
        append("Dịch vụ: $tenDichVu. ")
        append("$loaiThanhToanText. ")
        append("Hoa hồng KTV: ${formatVndSpeakable(hoaHong)}.")
    }

    val initialChar = tenKhHienThi.trim().firstOrNull()?.uppercaseChar()?.toString() ?: "K"
    val accessible = isAccessibleContrastTheme()

    val badgeBg: Color
    val badgeBorder: Color
    val badgeText: Color
    val badgeIcon: androidx.compose.ui.graphics.vector.ImageVector
    val badgeLabel: String

    when {
        ve.dangLam -> {
            badgeBg = if (accessible) MaterialTheme.colorScheme.tertiaryContainer else SpaSageLight
            badgeBorder = if (accessible) MaterialTheme.colorScheme.tertiary else SpaSageGreen
            badgeText = if (accessible) MaterialTheme.colorScheme.onTertiaryContainer else Color(0xFF283629)
            badgeIcon = Icons.Default.PlayArrow
            badgeLabel = "Đang làm • ${ve.tgbd}"
        }
        ve.choChot -> {
            badgeBg = if (accessible) MaterialTheme.colorScheme.errorContainer else SpaDangerLight
            badgeBorder = if (accessible) MaterialTheme.colorScheme.error else SpaDanger
            badgeText = if (accessible) MaterialTheme.colorScheme.onErrorContainer else Color(0xFF5C1F1F)
            badgeIcon = Icons.Default.Schedule
            badgeLabel = "Chờ chốt • ${ve.tgkt}"
        }
        else -> {
            badgeBg = if (accessible) MaterialTheme.colorScheme.primaryContainer else SpaChampagneLight
            badgeBorder = if (accessible) MaterialTheme.colorScheme.primary else SpaChampagne
            badgeText = if (accessible) MaterialTheme.colorScheme.onPrimaryContainer else SpaRosewoodDark
            badgeIcon = Icons.Default.CheckCircle
            badgeLabel = "Đã chốt"
        }
    }

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = spaCardBorder(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("ticket_card_${ve.id}")
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .semantics(mergeDescendants = true) {
                        contentDescription = talkBackSummary
                    }
            ) {
                // Hàng 1: Avatar chữ cái + Tên Khách & KTV + Huy hiệu trạng thái cao cấp
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .weight(1f)
                            .padding(end = 8.dp)
                    ) {
                        Surface(
                            modifier = Modifier.size(38.dp),
                            shape = CircleShape,
                            color = if (accessible) MaterialTheme.colorScheme.primaryContainer else SpaRosewood.copy(alpha = 0.12f),
                            border = BorderStroke(1.dp, if (accessible) MaterialTheme.colorScheme.primary else SpaRosewood.copy(alpha = 0.25f))
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = initialChar,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 17.sp,
                                    color = if (accessible) MaterialTheme.colorScheme.onPrimaryContainer else SpaRosewoodDark
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = tenKhHienThi,
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.Person,
                                    contentDescription = null,
                                    modifier = Modifier.size(13.dp),
                                    tint = spaAccentTextColor()
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "KTV: ${nv?.ten ?: "Chưa chỉ định"}",
                                    fontSize = 13.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }
                    }

                    // Huy hiệu trạng thái chuẩn phong cách Fresha / Boulevard
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = badgeBg,
                        border = BorderStroke(1.dp, badgeBorder),
                        modifier = Modifier.padding(start = 4.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = badgeIcon,
                                contentDescription = null,
                                tint = badgeBorder,
                                modifier = Modifier.size(13.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = badgeLabel,
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = badgeText
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))
                HorizontalDivider(color = spaDividerColor(), thickness = 1.dp)
                Spacer(modifier = Modifier.height(10.dp))

                // Hàng 2: Chi tiết dịch vụ + Hoa hồng + Giá tiền nổi bật
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .weight(1f)
                            .padding(end = 8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Spa,
                            contentDescription = null,
                            tint = if (accessible) MaterialTheme.colorScheme.secondary else SpaChampagne,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Column {
                            Text(
                                text = tenDichVu,
                                fontSize = 14.5.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "Hoa hồng KTV: ${formatVnd(hoaHong)}",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = if (ve.dungGoi) {
                            if (accessible) MaterialTheme.colorScheme.tertiaryContainer else SpaSageLight
                        } else {
                            if (accessible) MaterialTheme.colorScheme.primaryContainer else SpaRosewood.copy(alpha = 0.08f)
                        },
                        border = if (accessible) BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)) else null
                    ) {
                        Text(
                            text = if (ve.dungGoi) "0đ (LT)" else formatVnd(ve.thu),
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 15.sp,
                            color = if (ve.dungGoi) {
                                if (accessible) MaterialTheme.colorScheme.onTertiaryContainer else Color(0xFF283629)
                            } else {
                                if (accessible) MaterialTheme.colorScheme.onPrimaryContainer else SpaRosewoodDark
                            },
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            if (ve.dangLam && !ve.henGioDaHuy && ve.henGioKetThucMs != null) {
                val remainingMs = ve.henGioKetThucMs - timerTickNowMs
                val totalSeconds = (remainingMs / 1000L).coerceAtLeast(0L)
                val mins = totalSeconds / 60L
                val secs = totalSeconds % 60L
                val formattedCountdown = String.format(Locale.US, "%02d:%02d", mins, secs)
                val isExpired = remainingMs <= 0L
                val isWarning = remainingMs in 1L..300_000L
                val timerBg = when {
                    isExpired -> if (accessible) MaterialTheme.colorScheme.errorContainer else SpaDangerLight
                    isWarning -> if (accessible) MaterialTheme.colorScheme.secondaryContainer else Color(0xFFFFF3E0)
                    else -> if (accessible) MaterialTheme.colorScheme.tertiaryContainer else SpaSageLight
                }
                val timerBorder = when {
                    isExpired -> if (accessible) MaterialTheme.colorScheme.error else SpaDanger
                    isWarning -> if (accessible) MaterialTheme.colorScheme.secondary else Color(0xFFE65100)
                    else -> if (accessible) MaterialTheme.colorScheme.tertiary else SpaSageGreen
                }
                val timerTextColor = when {
                    isExpired -> if (accessible) MaterialTheme.colorScheme.onErrorContainer else Color(0xFF8B0000)
                    isWarning -> if (accessible) MaterialTheme.colorScheme.onSecondaryContainer else Color(0xFFBF360C)
                    else -> if (accessible) MaterialTheme.colorScheme.onTertiaryContainer else Color(0xFF1B5E20)
                }

                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = timerBg,
                    border = BorderStroke(1.dp, timerBorder),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 10.dp)
                        .testTag("ticket_timer_${ve.id}")
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Timer,
                                    contentDescription = null,
                                    tint = timerTextColor,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (isExpired) "⏰ Đã hết giờ phục vụ" else if (isWarning) "⏱ Sắp hết giờ: $formattedCountdown" else "⏱ Đồng hồ phục vụ: $formattedCountdown",
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 13.sp,
                                    color = timerTextColor
                                )
                            }
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            OutlinedButton(
                                onClick = { onDieuChinhHenGio(-5) },
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .semantics { contentDescription = "Giảm 5 phút đồng hồ cho khách $tenKhHienThi" }
                            ) {
                                Text("-5p", fontWeight = FontWeight.Bold, fontSize = 12.sp, textAlign = TextAlign.Center)
                            }
                            OutlinedButton(
                                onClick = { onDieuChinhHenGio(5) },
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .semantics { contentDescription = "Tăng thêm 5 phút đồng hồ cho khách $tenKhHienThi" }
                            ) {
                                Text("+5p", fontWeight = FontWeight.Bold, fontSize = 12.sp, textAlign = TextAlign.Center)
                            }
                            OutlinedButton(
                                onClick = onHuyHenGio,
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                                modifier = Modifier
                                    .weight(1.4f)
                                    .heightIn(min = 48.dp)
                                    .semantics { contentDescription = "Hủy đồng hồ phục vụ cho khách $tenKhHienThi" }
                            ) {
                                Text("Hủy giờ", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = spaDangerTextColor(), textAlign = TextAlign.Center)
                            }
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (ve.dangLam) {
                    Button(
                        onClick = onHoanThanh,
                        colors = spaSecondaryButtonColors(),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .semantics {
                                contentDescription = "Hoàn thành vé của khách $tenKhHienThi. Chạm đúp để kết thúc giờ làm."
                            }
                            .testTag("btn_complete_ticket_${ve.id}")
                    ) {
                        Icon(Icons.Default.Done, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Hoàn thành vé", fontWeight = FontWeight.Bold, fontSize = 14.sp, textAlign = TextAlign.Center)
                    }
                } else if (ve.choChot && canModifyCompleted) {
                    Button(
                        onClick = onXacNhanChot,
                        colors = spaSuccessButtonColors(),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .semantics {
                                contentDescription = "Chốt vé của khách $tenKhHienThi, thu ${formatVndSpeakable(ve.thu)} và trích hoa hồng ${formatVndSpeakable(hoaHong)} cho KTV ${nv?.ten ?: ""}."
                            }
                            .testTag("btn_confirm_ticket_${ve.id}")
                    ) {
                        Icon(Icons.Default.CheckCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Chốt vé ngay", fontWeight = FontWeight.Bold, fontSize = 14.sp, textAlign = TextAlign.Center)
                    }
                } else if (!ve.dangLam && !canModifyCompleted) {
                    Text(
                        text = "Vé đã hoàn thành (Khóa sửa/xóa với nhân viên)",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.weight(1f)
                    )
                }

                if (canEditTicket) {
                    OutlinedButton(
                        onClick = onSuaGio,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .semantics {
                                contentDescription = "Sửa vé của khách ${kh?.ten ?: ""}"
                            }
                            .testTag("btn_edit_ticket_${ve.id}")
                    ) {
                        Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Sửa vé", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, textAlign = TextAlign.Center)
                    }
                }

                if (canDeleteThisTicket) {
                    IconButton(
                        onClick = onXoaVe,
                        modifier = Modifier
                            .size(48.dp)
                            .semantics {
                                contentDescription = "Xóa vé của khách ${kh?.ten ?: ""}"
                            }
                    ) {
                        Icon(Icons.Default.Delete, contentDescription = null, tint = spaDangerTextColor())
                    }
                }
            }
        }
    }
}

@Composable
fun MoVeMoiDialog(
    store: SpaStore,
    onRequestTimerNotificationPermission: () -> Unit = {},
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    var isKhachLe by remember { mutableStateOf(store.khs.isEmpty()) }
    var selectedKhId by remember { mutableStateOf(store.khs.firstOrNull()?.id ?: "") }
    var tenKhachLeInput by remember { mutableStateOf("") }
    var sdtKhachLeInput by remember { mutableStateOf("") }
    val currentNvId = store.currentUser?.nvId?.takeIf { id -> store.nvs.any { it.id == id } }
    var selectedNvId by remember {
        mutableStateOf(currentNvId ?: store.nvs.firstOrNull()?.id ?: "")
    }
    // 0: Vé lẻ, 1: Trừ gói có sẵn (0đ), 2: + Đăng ký Gói Mới
    var loaiVeMode by remember { mutableStateOf(0) }
    var showThemKhachNhanh by remember { mutableStateOf(false) }
    var tenKhMoiInput by remember { mutableStateOf("") }
    var sdtKhMoiInput by remember { mutableStateOf("") }

    val selectedDvIds = remember {
        mutableStateListOf<String>().apply {
            store.dvs.firstOrNull()?.id?.let { add(it) }
        }
    }
    val selectedDvQuantities = remember {
        mutableStateMapOf<String, Double>().apply {
            store.dvs.firstOrNull()?.id?.let { put(it, 1.0) }
        }
    }
    var batHenGio by remember { mutableStateOf(true) }
    var dvNgoaiInput by remember { mutableStateOf("") }
    var tgbdInput by remember { mutableStateOf(nowTimeStr()) }
    val canEditTime = store.currentUser.hasPermission(QuyenHan.CAN_EDIT_TIME)

    val goiCuaKhach = store.dks.filter { it.khId == selectedKhId && !it.daDung }
    var selectedDkId by remember(selectedKhId) {
        mutableStateOf(goiCuaKhach.firstOrNull()?.id ?: "")
    }
    val selectedDk = goiCuaKhach.firstOrNull { it.id == selectedDkId }
    val selectedGoi = store.gois.firstOrNull { it.id == selectedDk?.goiId }

    val dvIdsInSelectedGoi = remember(selectedGoi?.id) {
        buildList {
            selectedGoi?.dvIds?.forEach { if (it.isNotBlank()) add(it) }
            val tangKem = selectedGoi?.dvTangKem.orEmpty()
            if (tangKem.isNotBlank() && !contains(tangKem)) add(tangKem)
        }
    }
    val selectedGoiDvIds = remember { mutableStateListOf<String>() }
    LaunchedEffect(selectedGoi?.id) {
        selectedGoiDvIds.clear()
        selectedGoiDvIds.addAll(dvIdsInSelectedGoi)
    }

    // Đăng ký Gói mới
    var selectedNewGoiId by remember { mutableStateOf(store.gois.firstOrNull()?.id ?: "") }
    val targetNewGoi = store.gois.firstOrNull { it.id == selectedNewGoiId }
    val dvIdsInNewGoi = remember(targetNewGoi?.id) {
        buildList {
            targetNewGoi?.dvIds?.forEach { if (it.isNotBlank()) add(it) }
            val tangKem = targetNewGoi?.dvTangKem.orEmpty()
            if (tangKem.isNotBlank() && !contains(tangKem)) add(tangKem)
        }
    }
    val selectedNewGoiDvIds = remember { mutableStateListOf<String>() }
    LaunchedEffect(targetNewGoi?.id) {
        selectedNewGoiDvIds.clear()
        selectedNewGoiDvIds.addAll(dvIdsInNewGoi)
    }

    val previewThu = when (loaiVeMode) {
        1 -> 0L
        2 -> targetNewGoi?.gia ?: 0L
        else -> store.tinhGiaTienDichVuVe(selectedDvIds.toList(), selectedDvQuantities.toMap())
    }
    val previewHoaHong = when (loaiVeMode) {
        1 -> selectedGoiDvIds.sumOf { id -> store.dvs.firstOrNull { it.id == id }?.chietKhauVnd ?: 0L }
        2 -> selectedNewGoiDvIds.sumOf { id -> store.dvs.firstOrNull { it.id == id }?.chietKhauVnd ?: 0L }
        else -> store.effectiveServiceQuantities(selectedDvIds.toList(), selectedDvQuantities.toMap()).entries.sumOf { (id, qty) ->
            val ck = store.dvs.firstOrNull { it.id == id }?.chietKhauVnd ?: 0L
            kotlin.math.round(ck * qty).toLong()
        }
    }
    val previewPhut = when (loaiVeMode) {
        1 -> store.tinhThoiLuongPhut(selectedGoiDvIds.toList())
        2 -> store.tinhThoiLuongPhut(selectedNewGoiDvIds.toList())
        else -> store.tinhThoiLuongPhut(selectedDvIds.toList(), selectedDvQuantities.toMap())
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Mở vé mới", fontWeight = FontWeight.Bold, fontSize = 18.sp) },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("1. Chọn Khách hàng:", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    TextButton(
                        onClick = {
                            tenKhMoiInput = ""
                            sdtKhMoiInput = ""
                            showThemKhachNhanh = true
                        },
                        contentPadding = PaddingValues(horizontal = 6.dp, vertical = 2.dp),
                        modifier = Modifier.heightIn(min = 48.dp)
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp), tint = spaAccentTextColor())
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("+ Khách mới", fontSize = 12.sp, color = spaAccentTextColor(), fontWeight = FontWeight.Bold)
                    }
                }
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = isKhachLe,
                        onClick = {
                            isKhachLe = true
                            selectedKhId = ""
                        },
                        label = { Text("Khách vãng lai / Khách lẻ", fontSize = 14.sp) },
                        modifier = Modifier.semantics {
                            contentDescription = "Chọn khách vãng lai hoặc khách lẻ"
                        }
                    )
                    store.khs.forEach { kh ->
                        FilterChip(
                            selected = !isKhachLe && selectedKhId == kh.id,
                            onClick = {
                                isKhachLe = false
                                selectedKhId = kh.id
                            },
                            label = { Text(kh.ten, fontSize = 14.sp) },
                            modifier = Modifier.semantics {
                                contentDescription = "Khách hàng ${kh.ten}"
                            }
                        )
                    }
                }
                if (isKhachLe) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = tenKhachLeInput,
                            onValueChange = { tenKhachLeInput = it },
                            label = { Text("Tên khách lẻ") },
                            placeholder = { Text("Khách lẻ...") },
                            trailingIcon = {
                                VoiceInputIconButton(
                                    contentDescription = "Nói tên khách lẻ",
                                    onResult = { spoken -> tenKhachLeInput = spoken }
                                )
                            },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = sdtKhachLeInput,
                            onValueChange = { sdtKhachLeInput = it },
                            label = { Text("SĐT (tùy chọn)") },
                            placeholder = { Text("09...") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }

                Text("2. Chọn KTV làm:", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    store.nvs.forEach { nv ->
                        FilterChip(
                            selected = selectedNvId == nv.id,
                            onClick = { selectedNvId = nv.id },
                            label = { Text(nv.ten, fontSize = 14.sp) },
                            modifier = Modifier.semantics {
                                contentDescription = "Kỹ thuật viên ${nv.ten}"
                            }
                        )
                    }
                }

                Text("3. Chọn Hình thức vé:", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = loaiVeMode == 0,
                        onClick = { loaiVeMode = 0 },
                        label = { Text("🎟️ Vé lẻ", fontSize = 14.sp) },
                        modifier = Modifier.semantics { contentDescription = "Vé lẻ tính tiền" }
                    )
                    FilterChip(
                        selected = loaiVeMode == 1,
                        onClick = { loaiVeMode = 1 },
                        label = { Text("📦 Trừ Gói (${goiCuaKhach.size})", fontSize = 14.sp) },
                        modifier = Modifier.semantics { contentDescription = "Trừ buổi gói có sẵn của khách, có ${goiCuaKhach.size} gói" }
                    )
                    FilterChip(
                        selected = loaiVeMode == 2,
                        onClick = { loaiVeMode = 2 },
                        label = { Text("✨ + Đăng ký Gói Mới", fontSize = 14.sp, fontWeight = FontWeight.Bold) },
                        modifier = Modifier.semantics { contentDescription = "Đăng ký mua gói mới cho khách và làm buổi 1" }
                    )
                }

                if (loaiVeMode == 0) {
                    Text(
                        "Chọn Dịch vụ (Hỗ trợ bước 0.5 lượt bằng -0.5 / +0.5):",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                    store.dvs.forEach { dv ->
                        val qty = selectedDvQuantities[dv.id] ?: (if (selectedDvIds.contains(dv.id)) 1.0 else 0.0)
                        val effectivePrice = dv.giaSauKhuyenMai()
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .clickable {
                                        if (qty > 0.0) {
                                            selectedDvIds.removeAll { it == dv.id }
                                            selectedDvQuantities.remove(dv.id)
                                        } else {
                                            if (!selectedDvIds.contains(dv.id)) selectedDvIds.add(dv.id)
                                            selectedDvQuantities[dv.id] = 1.0
                                        }
                                    }
                            ) {
                                Text(
                                    text = if (qty > 0.0) "${formatSoLuongDichVu(qty)}x ${dv.ten}" else dv.ten,
                                    fontSize = 14.sp,
                                    fontWeight = if (qty > 0.0) FontWeight.ExtraBold else FontWeight.SemiBold,
                                    color = if (qty > 0.0) spaTitleColor() else MaterialTheme.colorScheme.onSurface
                                )
                                val priceText = if (dv.giamGiaVnd > 0L) {
                                    "KM: ${formatVnd(effectivePrice)} (Gốc ${formatVnd(dv.gia)})"
                                } else {
                                    "Giá: ${formatVnd(dv.gia)}"
                                }
                                Text(
                                    "$priceText • ${dv.phut}p • HH: ${formatVnd(dv.chietKhauVnd)}",
                                    fontSize = 12.sp,
                                    color = if (dv.giamGiaVnd > 0L) spaWarningTextColor() else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                if (qty > 0.0) {
                                    TextButton(
                                        onClick = {
                                            val next = ((qty - 0.5) * 2.0).let { kotlin.math.round(it) / 2.0 }
                                            if (next < 0.5) {
                                                selectedDvIds.removeAll { it == dv.id }
                                                selectedDvQuantities.remove(dv.id)
                                            } else {
                                                selectedDvQuantities[dv.id] = next
                                            }
                                        },
                                        contentPadding = PaddingValues(0.dp),
                                        modifier = Modifier
                                            .sizeIn(minWidth = 48.dp, minHeight = 48.dp)
                                            .semantics { contentDescription = "Giảm nửa lượt ${dv.ten}" }
                                    ) {
                                        Text("-0.5", color = spaDangerTextColor(), fontWeight = FontWeight.ExtraBold, fontSize = 13.sp)
                                    }
                                    Text(
                                        text = formatSoLuongDichVu(qty),
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp,
                                        modifier = Modifier.padding(horizontal = 4.dp)
                                    )
                                }
                                IconButton(
                                    onClick = {
                                        if (!selectedDvIds.contains(dv.id)) selectedDvIds.add(dv.id)
                                        val next = if (qty <= 0.0) 1.0 else kotlin.math.round((qty + 0.5) * 2.0) / 2.0
                                        selectedDvQuantities[dv.id] = next
                                    },
                                    modifier = Modifier
                                        .sizeIn(minWidth = 48.dp, minHeight = 48.dp)
                                        .semantics { contentDescription = "Tăng nửa lượt ${dv.ten}" }
                                ) {
                                    Icon(Icons.Default.Add, contentDescription = null, tint = spaSuccessTextColor())
                                }
                            }
                        }
                    }

                    OutlinedTextField(
                        value = dvNgoaiInput,
                        onValueChange = { dvNgoaiInput = it },
                        label = { Text("Dịch vụ ngoài / Ghi chú (Không tính hoa hồng)") },
                        placeholder = { Text("Bỏ trống nếu dùng dịch vụ trong menu") },
                        trailingIcon = {
                            VoiceInputIconButton(
                                contentDescription = "Nói ghi chú hoặc dịch vụ ngoài",
                                onResult = { spoken -> dvNgoaiInput = spoken }
                            )
                        },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                } else if (loaiVeMode == 1) {
                    if (goiCuaKhach.isEmpty()) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(
                                    if (isAccessibleContrastTheme()) MaterialTheme.colorScheme.errorContainer else SpaDanger.copy(alpha = 0.08f),
                                    RoundedCornerShape(8.dp)
                                )
                                .padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                "Khách này chưa có gói liệu trình còn buổi.",
                                color = if (isAccessibleContrastTheme()) MaterialTheme.colorScheme.onErrorContainer else SpaDanger,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 14.sp
                            )
                            Button(
                                onClick = { loaiVeMode = 2 },
                                colors = spaSuccessButtonColors(),
                                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                            ) {
                                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Đăng ký Mua Gói Mới cho khách ngay", fontWeight = FontWeight.Bold, fontSize = 13.sp, textAlign = TextAlign.Center)
                            }
                        }
                    } else {
                        goiCuaKhach.forEach { dk ->
                            val goi = store.gois.firstOrNull { it.id == dk.goiId }
                            if (goi != null) {
                                FilterChip(
                                    selected = selectedDkId == dk.id,
                                    onClick = { selectedDkId = dk.id },
                                    label = {
                                        Text("${goi.ten} (Đã dùng ${dk.luotDaDung}/${goi.soBuoi})")
                                    }
                                )
                            }
                        }
                        if (selectedGoi != null) {
                            Text(
                                "Dịch vụ làm trong buổi gói này (Kể cả 🎁 Tặng kèm vẫn tính hoa hồng cho KTV):",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = spaTitleColor()
                            )
                            store.dvs.filter { it.id in dvIdsInSelectedGoi || it.id == selectedGoi.dvTangKem }.forEach { dv ->
                                val isBonus = dv.id == selectedGoi.dvTangKem
                                val checked = selectedGoiDvIds.contains(dv.id)
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable {
                                            if (checked) selectedGoiDvIds.remove(dv.id) else selectedGoiDvIds.add(dv.id)
                                        }
                                        .padding(vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Checkbox(checked = checked, onCheckedChange = null)
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "${if (isBonus) "🎁 Tặng kèm: " else ""}${dv.ten} (CK KTV: ${formatVnd(dv.chietKhauVnd)})",
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }
                        }
                    }
                } else {
                    // loaiVeMode == 2: Đăng ký Gói Mới
                    Text(
                        "Chọn Gói Liệu Trình khách muốn mua:",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = spaTitleColor()
                    )
                    if (store.gois.isEmpty()) {
                        Text(
                            "Chưa có gói liệu trình nào trong hệ thống.",
                            color = spaDangerTextColor(),
                            fontSize = 13.sp
                        )
                    } else {
                        Row(
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            store.gois.forEach { goi ->
                                FilterChip(
                                    selected = selectedNewGoiId == goi.id,
                                    onClick = { selectedNewGoiId = goi.id },
                                    label = {
                                        Text("${goi.ten} (${goi.soBuoi}b • ${formatVnd(goi.gia)})", fontSize = 13.sp)
                                    },
                                    modifier = Modifier.semantics {
                                        contentDescription = "Gói ${goi.ten}, ${goi.soBuoi} buổi, giá ${formatVnd(goi.gia)}"
                                    }
                                )
                            }
                        }

                        if (targetNewGoi != null) {
                            Surface(
                                color = if (isAccessibleContrastTheme()) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.primary.copy(alpha = 0.08f),
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Text(
                                        "Gói: ${targetNewGoi.ten} • ${targetNewGoi.soBuoi} buổi • Giá: ${formatVnd(targetNewGoi.gia)}",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp,
                                        color = spaTitleColor()
                                    )
                                    Text(
                                        "Dịch vụ làm ngay Buổi 1 (Hoa hồng KTV vẫn tính đầy đủ):",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.sp,
                                        color = spaSuccessTextColor()
                                    )
                                    store.dvs.filter { it.id in dvIdsInNewGoi || it.id == targetNewGoi.dvTangKem }.forEach { dv ->
                                        val isBonus = dv.id == targetNewGoi.dvTangKem
                                        val checked = selectedNewGoiDvIds.contains(dv.id)
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clickable {
                                                if (checked) selectedNewGoiDvIds.remove(dv.id) else selectedNewGoiDvIds.add(dv.id)
                                            }
                                            .padding(vertical = 3.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Checkbox(checked = checked, onCheckedChange = null)
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(
                                                text = "${if (isBonus) "🎁 Tặng kèm: " else ""}${dv.ten} (CK KTV: ${formatVnd(dv.chietKhauVnd)})",
                                                fontSize = 13.sp,
                                                fontWeight = FontWeight.SemiBold
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                Surface(
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(10.dp)) {
                        val thuDesc = when (loaiVeMode) {
                            1 -> "0đ (Trừ buổi gói có sẵn)"
                            2 -> "${formatVnd(previewThu)} (Tiền mua Gói ${targetNewGoi?.ten ?: ""})"
                            else -> formatVnd(previewThu)
                        }
                        Text(
                            text = "Dự kiến Thu khách: $thuDesc",
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = spaTitleColor()
                        )
                        Text(
                            text = "Hoa hồng KTV buổi này: ${formatVnd(previewHoaHong)}",
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 13.sp,
                            color = spaSuccessTextColor()
                        )
                        if (previewPhut > 0) {
                            Spacer(modifier = Modifier.height(4.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "⏱ Bật đồng hồ phục vụ ($previewPhut phút)",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    modifier = Modifier.weight(1f)
                                )
                                Switch(
                                    checked = batHenGio,
                                    onCheckedChange = { batHenGio = it },
                                    modifier = Modifier.semantics {
                                        contentDescription = "Bật hoặc tắt đồng hồ đếm ngược $previewPhut phút khi tạo vé"
                                    }
                                )
                            }
                        }
                    }
                }

                if (canEditTime) {
                    OutlinedTextField(
                        value = tgbdInput,
                        onValueChange = { tgbdInput = it },
                        label = { Text("Giờ bắt đầu (HH:mm)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val finalKhId = if (isKhachLe) "" else selectedKhId
                    val khTenVal = if (isKhachLe) tenKhachLeInput.trim().ifBlank { "Khách lẻ" } else (store.khs.firstOrNull { it.id == selectedKhId }?.ten ?: "")
                    val khSdtVal = if (isKhachLe) sdtKhachLeInput.trim() else (store.khs.firstOrNull { it.id == selectedKhId }?.sdt ?: "")

                    val created = when (loaiVeMode) {
                        1 -> {
                            store.moVeMoi(
                                khId = finalKhId,
                                nvId = selectedNvId,
                                selectedDvIds = selectedGoiDvIds.toList(),
                                dkId = selectedDkId,
                                tgbd = tgbdInput,
                                dvNgoai = dvNgoaiInput,
                                khTen = khTenVal,
                                khSdt = khSdtVal,
                                batHenGio = batHenGio
                            )
                        }
                        2 -> {
                            val newDk = if (finalKhId.isNotBlank()) store.dangKyGoiChoKhach(finalKhId, selectedNewGoiId) else null
                            if (newDk != null) {
                                store.moVeMoi(
                                    khId = finalKhId,
                                    nvId = selectedNvId,
                                    selectedDvIds = selectedNewGoiDvIds.toList(),
                                    dkId = newDk.id,
                                    tgbd = tgbdInput,
                                    dvNgoai = dvNgoaiInput,
                                    khTen = khTenVal,
                                    khSdt = khSdtVal,
                                    batHenGio = batHenGio
                                )
                            } else null
                        }
                        else -> {
                            store.moVeMoi(
                                khId = finalKhId,
                                nvId = selectedNvId,
                                selectedDvIds = selectedDvIds.toList(),
                                dkId = "",
                                tgbd = tgbdInput,
                                dvNgoai = dvNgoaiInput,
                                khTen = khTenVal,
                                khSdt = khSdtVal,
                                dvSoLuong = selectedDvQuantities.toMap(),
                                batHenGio = batHenGio
                            )
                        }
                    }
                    if (created != null) {
                        if (created.henGioKetThucMs != null && !created.henGioDaHuy) {
                            onRequestTimerNotificationPermission()
                        }
                        FeedbackHelper.playSuccessConfirmFeedback(context, store.audioHapticFeedbackEnabled)
                        onDismiss()
                    }
                },
                colors = spaPrimaryButtonColors(),
                modifier = Modifier.heightIn(min = 48.dp)
            ) {
                Text(if (loaiVeMode == 2) "Mua gói & Mở vé buổi 1" else "Tạo vé ngay", fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, modifier = Modifier.heightIn(min = 48.dp)) { Text("Hủy") }
        }
    )

    if (showThemKhachNhanh) {
        AlertDialog(
            onDismissRequest = { showThemKhachNhanh = false },
            title = { Text("Thêm Khách hàng mới", fontWeight = FontWeight.Bold, fontSize = 16.sp) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = tenKhMoiInput,
                        onValueChange = { tenKhMoiInput = it },
                        label = { Text("Họ tên khách") },
                        trailingIcon = {
                            VoiceInputIconButton(
                                contentDescription = "Nói họ tên khách mới",
                                onResult = { spoken -> tenKhMoiInput = spoken }
                            )
                        },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = sdtKhMoiInput,
                        onValueChange = { sdtKhMoiInput = it },
                        label = { Text("Số điện thoại") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val tenTrim = tenKhMoiInput.trim()
                        if (tenTrim.isNotBlank()) {
                            val newKh = store.themKhachHang(tenTrim, sdtKhMoiInput.trim())
                            if (newKh != null) {
                                isKhachLe = false
                                selectedKhId = newKh.id
                            }
                            showThemKhachNhanh = false
                        }
                    },
                    colors = spaPrimaryButtonColors(),
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Text("Lưu & Chọn", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showThemKhachNhanh = false }, modifier = Modifier.heightIn(min = 48.dp)) { Text("Hủy") }
            }
        )
    }
}

@Composable
fun HoanThanhVeDialog(ve: Luot, store: SpaStore, onDismiss: () -> Unit) {
    val context = LocalContext.current
    val canEditTime = store.currentUser.hasPermission(QuyenHan.CAN_EDIT_TIME)
    var tgktInput by remember { mutableStateOf(nowTimeStr()) }
    var thucThuInput by remember { mutableStateOf(ve.thu.toString()) }
    var phuongThucThanhToan by remember { mutableStateOf("TIEN_MAT") } // "TIEN_MAT" hoặc "CHUYEN_KHOAN"
    var tienKhachDuaInput by remember { mutableStateOf("") }
    val hoaHongDuKien = store.tinhHoaHongVe(ve)
    var showVietQrDialog by remember { mutableStateOf(false) }

    val existingKh = store.khs.firstOrNull { it.id == ve.khId }
    var luuKhachHang by remember { mutableStateOf(existingKh != null) }
    var tenKhInput by remember { mutableStateOf(existingKh?.ten ?: ve.khTen.ifBlank { "Khách mới" }) }
    var sdtKhInput by remember { mutableStateOf(existingKh?.sdt ?: ve.khSdt) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Hoàn thành vé & Thanh toán", fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("Dịch vụ: ${store.tenDichVuCuaVe(ve)}", fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                Text("Giờ bắt đầu: ${ve.tgbd}", fontSize = 14.sp)
                if (canEditTime) {
                    OutlinedTextField(
                        value = tgktInput,
                        onValueChange = { tgktInput = it },
                        label = { Text("Giờ kết thúc (HH:mm)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                if (!ve.dungGoi) {
                    val accessible = isAccessibleContrastTheme()
                    Text("Hình thức thanh toán:", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = spaTitleColor())
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        val cashSelected = phuongThucThanhToan == "TIEN_MAT"
                        val transferSelected = phuongThucThanhToan == "CHUYEN_KHOAN"
                        Button(
                            onClick = { phuongThucThanhToan = "TIEN_MAT" },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (cashSelected) {
                                    if (accessible) MaterialTheme.colorScheme.tertiary else Color(0xFF2E7D32)
                                } else {
                                    if (accessible) MaterialTheme.colorScheme.surfaceVariant else Color(0xFFE0E0E0)
                                },
                                contentColor = if (cashSelected) {
                                    if (accessible) MaterialTheme.colorScheme.onTertiary else Color.White
                                } else {
                                    if (accessible) MaterialTheme.colorScheme.onSurface else Color.DarkGray
                                }
                            ),
                            border = if (accessible && !cashSelected) BorderStroke(1.dp, MaterialTheme.colorScheme.outline) else null,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                        ) {
                            Text(
                                "💵 Tiền mặt",
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center
                            )
                        }
                        Button(
                            onClick = {
                                phuongThucThanhToan = "CHUYEN_KHOAN"
                                showVietQrDialog = true
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (transferSelected) {
                                    if (accessible) MaterialTheme.colorScheme.primary else Color(0xFF1565C0)
                                } else {
                                    if (accessible) MaterialTheme.colorScheme.surfaceVariant else Color(0xFFE0E0E0)
                                },
                                contentColor = if (transferSelected) {
                                    if (accessible) MaterialTheme.colorScheme.onPrimary else Color.White
                                } else {
                                    if (accessible) MaterialTheme.colorScheme.onSurface else Color.DarkGray
                                }
                            ),
                            border = if (accessible && !transferSelected) BorderStroke(1.dp, MaterialTheme.colorScheme.outline) else null,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                        ) {
                            Text(
                                "💳 VietQR CK",
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center
                            )
                        }
                    }

                    OutlinedTextField(
                        value = thucThuInput,
                        onValueChange = { thucThuInput = it.filter { c -> c.isDigit() } },
                        label = { Text("Tiền thực thu khách (VNĐ)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    if (phuongThucThanhToan == "TIEN_MAT") {
                        OutlinedTextField(
                            value = tienKhachDuaInput,
                            onValueChange = { tienKhachDuaInput = it.filter { c -> c.isDigit() } },
                            label = { Text("Tiền khách đưa (tùy chọn)") },
                            placeholder = { Text("Ví dụ: 300000, 500000...") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        val tienKhachDua = tienKhachDuaInput.toLongOrNull() ?: 0L
                        val thucThu = thucThuInput.toLongOrNull() ?: ve.thu
                        if (tienKhachDua > thucThu && thucThu > 0) {
                            Text(
                                "👉 Tiền thối lại khách: ${formatVnd(tienKhachDua - thucThu)}",
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                color = spaSuccessDarkTextColor()
                            )
                        }
                    } else {
                        OutlinedButton(
                            onClick = { showVietQrDialog = true },
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                        ) {
                            Icon(Icons.Default.AccountBalanceWallet, contentDescription = null, modifier = Modifier.size(18.dp), tint = spaTitleColor())
                            Spacer(Modifier.width(8.dp))
                            Text(
                                "📲 Mở lại mã VietQR Napas 247 (${formatVnd(thucThuInput.toLongOrNull() ?: ve.thu)})",
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                color = spaTitleColor(),
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                } else {
                    Text("Vé đi làm Gói (LT): Thu 0 đồng (Đã trả trước lúc đăng ký gói).", fontWeight = FontWeight.SemiBold, color = spaTitleColor())
                }

                Surface(
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                "Lưu thông tin khách vào mục Khách",
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                color = spaTitleColor(),
                                modifier = Modifier.weight(1f)
                            )
                            Switch(
                                checked = luuKhachHang,
                                onCheckedChange = { luuKhachHang = it },
                                modifier = Modifier.semantics {
                                    contentDescription = "Lưu thông tin khách vào mục Khách"
                                }
                            )
                        }
                        if (luuKhachHang) {
                            OutlinedTextField(
                                value = tenKhInput,
                                onValueChange = { tenKhInput = it },
                                label = { Text("Họ tên khách hàng") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                            OutlinedTextField(
                                value = sdtKhInput,
                                onValueChange = { sdtKhInput = it },
                                label = { Text("Số điện thoại khách") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                        } else {
                            Text(
                                "Vé sẽ được hoàn tất mà không tạo hoặc cập nhật thông tin trong mục Khách.",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                Text(
                    "Hoa hồng KTV (Sẽ sinh phiếu CHI khi bấm Xác nhận chốt): ${formatVnd(hoaHongDuKien)}",
                    fontSize = 13.sp,
                    color = spaSuccessTextColor(),
                    fontWeight = FontWeight.SemiBold
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    store.hoanThanhVe(
                        luotId = ve.id,
                        tgktInput = tgktInput,
                        thucThu = if (ve.dungGoi) 0L else (thucThuInput.toLongOrNull() ?: ve.thu),
                        luuKhach = luuKhachHang,
                        tenKhachMoi = if (luuKhachHang) tenKhInput else null,
                        sdtKhachMoi = if (luuKhachHang) sdtKhInput else null
                    )
                    FeedbackHelper.playSuccessConfirmFeedback(context, store.audioHapticFeedbackEnabled)
                    onDismiss()
                },
                colors = spaPrimaryButtonColors(),
                modifier = Modifier.heightIn(min = 48.dp)
            ) {
                Text("Xác nhận hoàn thành", textAlign = TextAlign.Center)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, modifier = Modifier.heightIn(min = 48.dp)) { Text("Đóng") }
        }
    )

    if (showVietQrDialog) {
        VietQrPaymentDialog(
            store = store,
            ve = ve,
            amount = thucThuInput.toLongOrNull() ?: ve.thu,
            onPaymentDone = {
                store.hoanThanhVe(
                    luotId = ve.id,
                    tgktInput = tgktInput,
                    thucThu = thucThuInput.toLongOrNull() ?: ve.thu,
                    luuKhach = luuKhachHang,
                    tenKhachMoi = if (luuKhachHang) tenKhInput else null,
                    sdtKhachMoi = if (luuKhachHang) sdtKhInput else null
                )
                FeedbackHelper.playSuccessConfirmFeedback(context, store.audioHapticFeedbackEnabled)
                showVietQrDialog = false
                onDismiss()
            },
            onDismiss = { showVietQrDialog = false }
        )
    }
}

@Composable
fun XacNhanChotVeDialog(
    ve: Luot,
    store: SpaStore,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val existingKh = store.khs.firstOrNull { it.id == ve.khId }
    var tenKhInput by remember { mutableStateOf(existingKh?.ten ?: ve.khTen.ifBlank { "Khách mới" }) }
    var sdtKhInput by remember { mutableStateOf(existingKh?.sdt ?: ve.khSdt) }
    val hoaHong = store.tinhHoaHongVe(ve)
    val nv = store.nvs.firstOrNull { it.id == ve.nvId }
    val tenDv = store.tenDichVuCuaVe(ve)

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text("Xác nhận chốt vé", fontWeight = FontWeight.Bold, fontSize = 18.sp)
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("Dịch vụ: $tenDv", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                Text("KTV: ${nv?.ten ?: "Chưa rõ"} • Thời gian: ${ve.tgbd} - ${ve.tgkt.ifBlank { nowTimeStr() }}", fontSize = 13.sp)
                Text(
                    "Thực thu: ${if (ve.dungGoi) "0đ (Trừ gói)" else formatVnd(ve.thu)} • Hoa hồng KTV: ${formatVnd(hoaHong)}",
                    fontWeight = FontWeight.SemiBold,
                    color = spaSuccessTextColor(),
                    fontSize = 13.sp
                )

                HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))

                Text("Thông tin khách hàng:", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = spaTitleColor())

                OutlinedTextField(
                    value = tenKhInput,
                    onValueChange = { tenKhInput = it },
                    label = { Text("Tên khách hàng") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = sdtKhInput,
                    onValueChange = { sdtKhInput = it },
                    label = { Text("Số điện thoại") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Text(
                    "Chọn 'Lưu khách & Chốt vé' để lưu khách vào mục Khách và theo dõi lịch sử làm dịch vụ. Chọn 'Không lưu (Chỉ chốt vé)' nếu chỉ muốn chốt vé mà không lưu vào mục Khách.",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    store.xacNhanChotVe(
                        luotId = ve.id,
                        luuKhach = true,
                        tenKhachMoi = tenKhInput,
                        sdtKhachMoi = sdtKhInput
                    )
                    FeedbackHelper.playSuccessConfirmFeedback(context, store.audioHapticFeedbackEnabled)
                    Toast.makeText(context, "Đã lưu khách & chốt vé thành công!", Toast.LENGTH_SHORT).show()
                    onDismiss()
                },
                colors = spaSuccessButtonColors(),
                modifier = Modifier.heightIn(min = 48.dp)
            ) {
                Text("Lưu khách & Chốt vé", fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
            }
        },
        dismissButton = {
            OutlinedButton(
                onClick = {
                    store.xacNhanChotVe(
                        luotId = ve.id,
                        luuKhach = false,
                        tenKhachMoi = tenKhInput,
                        sdtKhachMoi = sdtKhInput
                    )
                    FeedbackHelper.playSuccessConfirmFeedback(context, store.audioHapticFeedbackEnabled)
                    Toast.makeText(context, "Đã chốt vé (không lưu khách)!", Toast.LENGTH_SHORT).show()
                    onDismiss()
                },
                modifier = Modifier.heightIn(min = 48.dp)
            ) {
                Text("Không lưu (Chỉ chốt vé)", textAlign = TextAlign.Center)
            }
        }
    )
}

@Composable
fun VietQrPaymentDialog(
    store: SpaStore,
    ve: Luot,
    amount: Long,
    onPaymentDone: () -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val bank = store.thongTinNganHang
    val memo = VietQrHelper.taoNoiDungChuyenKhoanVe(ve.id)
    val qrUrl = store.taoVietQrChoVe(ve, amount)
    val speakableAmount = formatVndSpeakable(amount)

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.AccountBalanceWallet, contentDescription = null, tint = spaTitleColor())
                Spacer(Modifier.width(8.dp))
                Text("Quét Mã VietQR Chuyển Khoản", fontWeight = FontWeight.Bold)
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .semantics(mergeDescendants = true) {
                        contentDescription = "Thanh toán VietQR Napas 247. Số tiền: $speakableAmount. Ngân hàng ${bank.bankCode}, số tài khoản ${bank.soTaiKhoan}, chủ tài khoản ${bank.tenChuTaiKhoan}, nội dung $memo."
                    },
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Card số tiền nổi bật
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        val amountColor = if (isAccessibleContrastTheme()) MaterialTheme.colorScheme.onPrimaryContainer else SpaRosewoodDark
                        Text("SỐ TIỀN THANH TOÁN", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = amountColor)
                        Text(formatVnd(amount), fontSize = 24.sp, fontWeight = FontWeight.ExtraBold, color = amountColor)
                        Text(
                            speakableAmount,
                            fontSize = 12.sp,
                            color = if (isAccessibleContrastTheme()) MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f) else Color.Gray
                        )
                    }
                }

                if (bank.soTaiKhoan.isBlank()) {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = spaWarningSurfaceColor()),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            "⚠️ Chưa cấu hình số tài khoản ngân hàng của cơ sở. Chủ Spa vui lòng vào mục Quyền hạn Admin -> Cấu hình Ngân hàng để nhập STK nhận tiền.",
                            modifier = Modifier.padding(12.dp),
                            fontSize = 12.sp,
                            color = spaWarningOnSurfaceColor()
                        )
                    }
                } else {
                    // Chi tiết tài khoản nhận tiền
                    Card(
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        val labelColor = if (isAccessibleContrastTheme()) MaterialTheme.colorScheme.onSurfaceVariant else Color.Gray
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("Ngân hàng:", fontSize = 12.sp, color = labelColor)
                                Text(VietQrHelper.timNganHangTheoCode(bank.bankCode).ten, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            }
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Text("Số tài khoản:", fontSize = 12.sp, color = labelColor)
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(bank.soTaiKhoan, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = spaTitleColor())
                                    Spacer(Modifier.width(4.dp))
                                    IconButton(
                                        onClick = {
                                            val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                            clipboard.setPrimaryClip(ClipData.newPlainText("STK", bank.soTaiKhoan))
                                            Toast.makeText(context, "Đã sao chép STK", Toast.LENGTH_SHORT).show()
                                        },
                                        modifier = Modifier.sizeIn(minWidth = 48.dp, minHeight = 48.dp)
                                    ) {
                                        Icon(Icons.Default.ContentCopy, contentDescription = "Sao chép số tài khoản", modifier = Modifier.size(18.dp))
                                    }
                                }
                            }
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("Chủ tài khoản:", fontSize = 12.sp, color = labelColor)
                                Text(bank.tenChuTaiKhoan.ifBlank { "Chủ cơ sở" }, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                            }
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Text("Nội dung CK:", fontSize = 12.sp, color = labelColor)
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(memo, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = spaInfoTextColor())
                                    Spacer(Modifier.width(4.dp))
                                    IconButton(
                                        onClick = {
                                            val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                            clipboard.setPrimaryClip(ClipData.newPlainText("NoiDung", memo))
                                            Toast.makeText(context, "Đã sao chép nội dung", Toast.LENGTH_SHORT).show()
                                        },
                                        modifier = Modifier.sizeIn(minWidth = 48.dp, minHeight = 48.dp)
                                    ) {
                                        Icon(Icons.Default.ContentCopy, contentDescription = "Sao chép nội dung", modifier = Modifier.size(18.dp))
                                    }
                                }
                            }
                        }
                    }

                    // Nút mở ảnh QR trực quan
                    OutlinedButton(
                        onClick = {
                            try {
                                val intent = Intent(Intent.ACTION_VIEW, Uri.parse(qrUrl))
                                context.startActivity(intent)
                            } catch (e: Exception) {
                                Toast.makeText(context, "Không thể mở link mã QR: ${e.message}", Toast.LENGTH_SHORT).show()
                            }
                        },
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                    ) {
                        Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Mở ảnh mã QR / Đưa khách quét", fontSize = 13.sp, textAlign = TextAlign.Center)
                    }

                    // Ghi chú nhắc nhở chụp màn hình giao dịch
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.fillMaxWidth().semantics(mergeDescendants = true) {
                            contentDescription = "Lưu ý thanh toán: Quý khách vui lòng chụp lại màn hình giao dịch chuyển khoản thành công và liên hệ qua Zalo khi cần hỗ trợ đối soát."
                        }
                    ) {
                        Text(
                            "📸 Lưu ý: Quý khách vui lòng chụp lại màn hình giao dịch chuyển khoản thành công và liên hệ qua Zalo (0397772963) để được hỗ trợ/đối soát khi cần.",
                            modifier = Modifier.padding(10.dp),
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onPaymentDone,
                colors = spaPrimaryButtonColors(),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.heightIn(min = 48.dp)
            ) {
                Icon(Icons.Default.CheckCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text("Khách đã chuyển xong → Hoàn thành", textAlign = TextAlign.Center)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, modifier = Modifier.heightIn(min = 48.dp)) {
                Text("Đóng")
            }
        }
    )
}

@Composable
fun SuaGioVeDialog(ve: Luot, store: SpaStore, onDismiss: () -> Unit) {
    val context = LocalContext.current
    val isAdmin = store.currentUser.isAdmin()
    var selectedKhId by remember { mutableStateOf(ve.khId) }
    var selectedNvId by remember { mutableStateOf(ve.nvId) }
    val selectedDvIds = remember {
        mutableStateListOf<String>().apply {
            addAll(ve.dvIds.distinct())
        }
    }
    val selectedDvQuantities = remember {
        mutableStateMapOf<String, Double>().apply {
            putAll(store.effectiveServiceQuantities(ve.dvIds, ve.dvSoLuong))
        }
    }
    var dvNgoaiInput by remember { mutableStateOf(ve.dvNgoai) }
    var tgbd by remember { mutableStateOf(ve.tgbd) }
    var tgkt by remember { mutableStateOf(ve.tgkt) }
    var ngayInput by remember { mutableStateOf(ve.ngay) }
    var thuInput by remember { mutableStateOf(ve.thu.toString()) }
    var hoaHongInput by remember { mutableStateOf(store.tinhHoaHongVe(ve).toString()) }

    val recalcThuAndCommission = {
        if (!ve.dungGoi) {
            val newThu = store.tinhGiaTienDichVuVe(selectedDvIds.toList(), selectedDvQuantities.toMap())
            thuInput = newThu.toString()
        }
        val newHh = store.effectiveServiceQuantities(selectedDvIds.toList(), selectedDvQuantities.toMap()).entries.sumOf { (id, qty) ->
            val ck = store.dvs.firstOrNull { it.id == id }?.chietKhauVnd ?: 0L
            kotlin.math.round(ck * qty).toLong()
        }
        hoaHongInput = newHh.toString()
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                if (isAdmin) "Sửa toàn bộ thông tin Vé (Admin)" else "Sửa giờ & thông tin vé",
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
                if (isAdmin) {
                    Text(
                        "Admin có thể sửa trực tiếp Khách, KTV, Dịch vụ, Giá vé và Hoa hồng riêng của vé này. Nếu vé đã chốt, Sổ quỹ và Bảng lương tự động cập nhật theo.",
                        fontSize = 12.sp,
                        color = spaSuccessTextColor(),
                        fontWeight = FontWeight.SemiBold
                    )

                    Text("Khách hàng:", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        store.khs.forEach { kh ->
                            FilterChip(
                                selected = selectedKhId == kh.id,
                                onClick = { selectedKhId = kh.id },
                                label = { Text(kh.ten, fontSize = 13.sp) }
                            )
                        }
                    }

                    Text("KTV thực hiện:", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        store.nvs.forEach { nv ->
                            FilterChip(
                                selected = selectedNvId == nv.id,
                                onClick = { selectedNvId = nv.id },
                                label = { Text(nv.ten, fontSize = 13.sp) }
                            )
                        }
                    }

                    Text("Dịch vụ trong vé (Bấm -0.5 / +0.5 để đổi số lượng):", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    store.dvs.forEach { dv ->
                        val qty = selectedDvQuantities[dv.id] ?: (if (selectedDvIds.contains(dv.id)) 1.0 else 0.0)
                        val effectivePrice = dv.giaSauKhuyenMai()
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .clickable {
                                        if (qty > 0.0) {
                                            selectedDvIds.removeAll { it == dv.id }
                                            selectedDvQuantities.remove(dv.id)
                                        } else {
                                            if (!selectedDvIds.contains(dv.id)) selectedDvIds.add(dv.id)
                                            selectedDvQuantities[dv.id] = 1.0
                                        }
                                        recalcThuAndCommission()
                                    }
                            ) {
                                Text(
                                    text = "${if (qty > 0.0) "${formatSoLuongDichVu(qty)}x " else ""}${dv.ten}",
                                    fontSize = 13.sp,
                                    fontWeight = if (qty > 0.0) FontWeight.Bold else FontWeight.Normal
                                )
                                Text(
                                    text = "${if (dv.giamGiaVnd > 0L) "KM ${formatVnd(effectivePrice)} (Gốc ${formatVnd(dv.gia)})" else formatVnd(dv.gia)} / CK ${formatVnd(dv.chietKhauVnd)}",
                                    fontSize = 11.5.sp,
                                    color = if (dv.giamGiaVnd > 0L) spaWarningTextColor() else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                if (qty > 0.0) {
                                    TextButton(
                                        onClick = {
                                            val next = kotlin.math.round((qty - 0.5) * 2.0) / 2.0
                                            if (next < 0.5) {
                                                selectedDvIds.removeAll { it == dv.id }
                                                selectedDvQuantities.remove(dv.id)
                                            } else {
                                                selectedDvQuantities[dv.id] = next
                                            }
                                            recalcThuAndCommission()
                                        },
                                        contentPadding = PaddingValues(0.dp),
                                        modifier = Modifier
                                            .sizeIn(minWidth = 48.dp, minHeight = 48.dp)
                                            .semantics { contentDescription = "Giảm nửa lượt ${dv.ten}" }
                                    ) {
                                        Text("-0.5", color = spaDangerTextColor(), fontWeight = FontWeight.ExtraBold, fontSize = 13.sp)
                                    }
                                    Text(formatSoLuongDichVu(qty), fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                }
                                IconButton(
                                    onClick = {
                                        if (!selectedDvIds.contains(dv.id)) selectedDvIds.add(dv.id)
                                        val next = if (qty <= 0.0) 1.0 else kotlin.math.round((qty + 0.5) * 2.0) / 2.0
                                        selectedDvQuantities[dv.id] = next
                                        recalcThuAndCommission()
                                    },
                                    modifier = Modifier
                                        .sizeIn(minWidth = 48.dp, minHeight = 48.dp)
                                        .semantics { contentDescription = "Tăng nửa lượt ${dv.ten}" }
                                ) {
                                    Icon(Icons.Default.Add, contentDescription = null, tint = spaSuccessTextColor())
                                }
                            }
                        }
                    }

                    OutlinedTextField(
                        value = dvNgoaiInput,
                        onValueChange = { dvNgoaiInput = it },
                        label = { Text("Dịch vụ ngoài (Tự do - không tính CK)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = tgbd,
                        onValueChange = { tgbd = it },
                        label = { Text("Giờ vào (HH:mm)") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = tgkt,
                        onValueChange = { tgkt = it },
                        label = { Text("Giờ ra (HH:mm)") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }

                if (isAdmin) {
                    OutlinedTextField(
                        value = ngayInput,
                        onValueChange = { ngayInput = it },
                        label = { Text("Ngày ca làm việc (yyyy-MM-dd)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                if (isAdmin || (!ve.dungGoi && store.currentUser.canModifyCompletedTicket(ve))) {
                    OutlinedTextField(
                        value = thuInput,
                        onValueChange = { thuInput = it.filter { c -> c.isDigit() } },
                        label = { Text("Giá vé thực thu khách (VNĐ)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                if (isAdmin) {
                    OutlinedTextField(
                        value = hoaHongInput,
                        onValueChange = { hoaHongInput = it.filter { c -> c.isDigit() } },
                        label = { Text("Hoa hồng KTV của vé này (VNĐ)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (isAdmin) {
                        store.suaToanBoVeAdmin(
                            veId = ve.id,
                            khIdMoi = selectedKhId,
                            nvIdMoi = selectedNvId,
                            dvIdsMoi = selectedDvIds.toList(),
                            dkIdMoi = ve.dkId,
                            dvNgoaiMoi = dvNgoaiInput,
                            tgbdMoi = tgbd,
                            tgktMoi = tgkt,
                            ngayMoi = ngayInput,
                            thuMoi = thuInput.toLongOrNull() ?: ve.thu,
                            hoaHongMoi = hoaHongInput.toLongOrNull() ?: store.tinhHoaHongVe(ve),
                            dvSoLuongMoi = selectedDvQuantities.toMap()
                        )
                    } else {
                        store.capNhatGioVaTienVe(
                            luotId = ve.id,
                            tgbdMoi = tgbd,
                            tgktMoi = tgkt,
                            thuMoi = thuInput.toLongOrNull() ?: ve.thu
                        )
                    }
                    FeedbackHelper.playSuccessConfirmFeedback(context, store.audioHapticFeedbackEnabled)
                    onDismiss()
                },
                colors = spaPrimaryButtonColors(),
                modifier = Modifier.heightIn(min = 48.dp)
            ) {
                Text("Lưu thay đổi")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, modifier = Modifier.heightIn(min = 48.dp)) { Text("Hủy") }
        }
    )
}
