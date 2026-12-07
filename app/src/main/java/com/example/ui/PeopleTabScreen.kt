@file:OptIn(ExperimentalLayoutApi::class)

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

@Composable
fun TabNguoi(
    store: SpaStore,
    subTab: Int,
    onChangeSubTab: (Int) -> Unit,
    onGoToAdminPermissionTab: () -> Unit
) {
    val context = LocalContext.current
    val isAdmin = store.currentUser.isAdmin()
    val canManageCustomers = store.currentUser.hasPermission(QuyenHan.CAN_MANAGE_CUSTOMERS)
    val tabs = listOf("Khách hàng (${store.khs.size})", "Danh sách KTV (${store.nvs.size})")
    val activeSubTab = subTab.coerceIn(0, 1)

    var showThemKhDialog by remember { mutableStateOf(false) }
    var khCanSua by remember { mutableStateOf<KH?>(null) }
    var khXemTienDo by remember { mutableStateOf<KH?>(null) }
    var khDangKyGoi by remember { mutableStateOf<KH?>(null) }
    var khXemLichSu by remember { mutableStateOf<KH?>(null) }
    var khCanXoaConfirm by remember { mutableStateOf<KH?>(null) }
    var dkCanXoaConfirm by remember { mutableStateOf<DK?>(null) }
    var peopleSearchQuery by rememberSaveable { mutableStateOf("") }

    val filteredKhs = if (peopleSearchQuery.isBlank()) {
        store.khs
    } else {
        store.khs.filter { tinhDiemTimKiemKhachHang(peopleSearchQuery, it.ten, it.sdt) >= 55 }
    }
    val filteredNvs = if (peopleSearchQuery.isBlank()) {
        store.nvs
    } else {
        val qNorm = normalizeVietnameseText(peopleSearchQuery.trim())
        store.nvs.filter { normalizeVietnameseText("${it.ten} ${it.sdt} ${it.gc}").contains(qNorm) }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        TabRow(
            selectedTabIndex = activeSubTab,
            containerColor = MaterialTheme.colorScheme.surface,
            contentColor = spaAccentTextColor()
        ) {
            tabs.forEachIndexed { idx, title ->
                Tab(
                    selected = activeSubTab == idx,
                    onClick = { onChangeSubTab(idx) },
                    text = { Text(title, fontSize = 13.sp, fontWeight = FontWeight.Bold) }
                )
            }
        }

        OutlinedTextField(
            value = peopleSearchQuery,
            onValueChange = { peopleSearchQuery = it },
            label = { Text(if (activeSubTab == 0) "Tìm khách hàng (tên hoặc SĐT)" else "Tìm KTV (tên hoặc SĐT)") },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
            trailingIcon = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (peopleSearchQuery.isNotEmpty()) {
                        IconButton(
                            onClick = { peopleSearchQuery = "" },
                            modifier = Modifier.sizeIn(minWidth = 48.dp, minHeight = 48.dp)
                        ) {
                            Icon(Icons.Default.Clear, contentDescription = "Xóa tìm kiếm")
                        }
                    }
                    VoiceInputIconButton(
                        contentDescription = "Nói tên hoặc số điện thoại để tìm",
                        onResult = { spoken -> peopleSearchQuery = spoken }
                    )
                }
            },
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp)
        )

        when (activeSubTab) {
            0 -> {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    if (canManageCustomers) {
                        item {
                            Button(
                                onClick = { showThemKhDialog = true },
                                colors = spaPrimaryButtonColors(),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 52.dp)
                                    .testTag("btn_add_customer")
                            ) {
                                Icon(Icons.Default.Add, contentDescription = null)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Thêm Khách hàng mới", fontWeight = FontWeight.Bold, fontSize = 15.sp, textAlign = TextAlign.Center)
                            }
                        }
                    } else {
                        item {
                            SectionTitle(
                                title = "Danh sách Khách hàng (${store.khs.size})",
                                subtitle = "Nhân viên quan sát khách hàng và kiểm tra tiến độ gói dịch vụ"
                            )
                        }
                    }

                    items(filteredKhs, key = { it.id }) { kh ->
                        val soGoiDangCo = store.dks.count { it.khId == kh.id }
                        val initialChar = kh.ten.trim().firstOrNull()?.uppercaseChar()?.toString() ?: "K"
                        val lichSuKh = store.layLichSuDichVuCuaKhach(kh.id, kh.sdt)

                        val accessible = isAccessibleContrastTheme()
                        Card(
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = spaCardBorder(),
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { khXemLichSu = kh }
                                .testTag("customer_card_${kh.id}")
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .weight(1f)
                                            .padding(end = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Surface(
                                            modifier = Modifier.size(40.dp),
                                            shape = CircleShape,
                                            color = if (accessible) MaterialTheme.colorScheme.primaryContainer else SpaChampagneLight,
                                            border = BorderStroke(1.dp, if (accessible) MaterialTheme.colorScheme.primary else SpaChampagne.copy(alpha = 0.5f))
                                        ) {
                                            Box(contentAlignment = Alignment.Center) {
                                                Text(
                                                    text = initialChar,
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 18.sp,
                                                    color = if (accessible) MaterialTheme.colorScheme.onPrimaryContainer else SpaRosewoodDark
                                                )
                                            }
                                        }

                                        Spacer(modifier = Modifier.width(12.dp))

                                        Column(
                                            modifier = Modifier.semantics(mergeDescendants = true) {
                                                contentDescription = "Khách hàng ${kh.ten}, số điện thoại ${kh.sdt}, đã làm ${lichSuKh.size} lượt dịch vụ, có $soGoiDangCo gói liệu trình. Chạm để xem chi tiết lịch sử."
                                            }
                                        ) {
                                            Text(kh.ten, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Icon(
                                                    Icons.Default.Phone,
                                                    contentDescription = null,
                                                    modifier = Modifier.size(13.dp),
                                                    tint = spaAccentTextColor()
                                                )
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Text(
                                                    text = kh.sdt.ifBlank { "Chưa có SĐT" },
                                                    fontSize = 13.sp,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                        }
                                    }

                                    if (soGoiDangCo > 0) {
                                        Surface(
                                            shape = RoundedCornerShape(20.dp),
                                            color = if (accessible) MaterialTheme.colorScheme.primaryContainer else SpaChampagneLight,
                                            border = BorderStroke(1.dp, if (accessible) MaterialTheme.colorScheme.primary else SpaChampagne)
                                        ) {
                                            Text(
                                                text = "$soGoiDangCo gói",
                                                fontSize = 11.5.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = if (accessible) MaterialTheme.colorScheme.onPrimaryContainer else SpaRosewoodDark,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                            )
                                        }
                                    } else if (lichSuKh.isNotEmpty()) {
                                        Surface(
                                            shape = RoundedCornerShape(20.dp),
                                            color = if (accessible) MaterialTheme.colorScheme.tertiaryContainer else SpaSageLight,
                                            border = BorderStroke(1.dp, if (accessible) MaterialTheme.colorScheme.tertiary else SpaSageGreen)
                                        ) {
                                            Text(
                                                text = "${lichSuKh.size} lượt",
                                                fontSize = 11.5.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = if (accessible) MaterialTheme.colorScheme.onTertiaryContainer else Color(0xFF283629),
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                            )
                                        }
                                    }

                                    if (canManageCustomers) {
                                        Row {
                                            IconButton(
                                                onClick = { khCanSua = kh },
                                                modifier = Modifier
                                                    .size(48.dp)
                                                    .semantics { contentDescription = "Sửa thông tin khách ${kh.ten}" }
                                            ) {
                                                Icon(Icons.Default.Edit, contentDescription = null, tint = spaAccentTextColor())
                                            }
                                            IconButton(
                                                onClick = { khCanXoaConfirm = kh },
                                                modifier = Modifier
                                                    .size(48.dp)
                                                    .semantics { contentDescription = "Xóa khách ${kh.ten}" }
                                            ) {
                                                Icon(Icons.Default.Delete, contentDescription = null, tint = spaDangerTextColor())
                                            }
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(10.dp))
                                HorizontalDivider(color = spaDividerColor(), thickness = 1.dp)
                                Spacer(modifier = Modifier.height(10.dp))

                                val isLargeFont = LocalDensity.current.fontScale >= 1.5f
                                val btnHistory: @Composable (Modifier) -> Unit = { btnMod ->
                                    OutlinedButton(
                                        onClick = { khXemLichSu = kh },
                                        shape = RoundedCornerShape(12.dp),
                                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
                                        modifier = btnMod
                                            .heightIn(min = 48.dp)
                                            .semantics { contentDescription = "Xem lịch sử dịch vụ của khách ${kh.ten}" }
                                            .testTag("btn_history_${kh.id}")
                                    ) {
                                        Icon(Icons.Default.Schedule, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("Lịch sử DV", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, textAlign = TextAlign.Center)
                                    }
                                }
                                val btnBuyPkg: @Composable (Modifier) -> Unit = { btnMod ->
                                    OutlinedButton(
                                        onClick = { khDangKyGoi = kh },
                                        shape = RoundedCornerShape(12.dp),
                                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
                                        modifier = btnMod
                                            .heightIn(min = 48.dp)
                                            .semantics { contentDescription = "Mua gói cho khách ${kh.ten}" }
                                    ) {
                                        Text("+ Mua Gói", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, textAlign = TextAlign.Center)
                                    }
                                }
                                val btnProgress: @Composable (Modifier) -> Unit = { btnMod ->
                                    Button(
                                        onClick = { khXemTienDo = kh },
                                        colors = spaSecondaryButtonColors(),
                                        shape = RoundedCornerShape(12.dp),
                                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
                                        modifier = btnMod
                                            .heightIn(min = 48.dp)
                                            .semantics { contentDescription = "Xem tiến độ gói của khách ${kh.ten}" }
                                            .testTag("btn_progress_${kh.id}")
                                    ) {
                                        Text("Tiến độ gói", fontSize = 12.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
                                    }
                                }
                                if (isLargeFont) {
                                    FlowRow(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        btnHistory(Modifier)
                                        if (canManageCustomers) btnBuyPkg(Modifier)
                                        btnProgress(Modifier)
                                    }
                                } else {
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        btnHistory(Modifier.weight(1f))
                                        if (canManageCustomers) btnBuyPkg(Modifier.weight(1f))
                                        btnProgress(Modifier.weight(1f))
                                    }
                                }
                            }
                        }
                    }
                    item { Spacer(modifier = Modifier.height(96.dp)) }
                }
            }

            1 -> {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    if (isAdmin) {
                        item {
                            Button(
                                onClick = onGoToAdminPermissionTab,
                                colors = spaPrimaryButtonColors(),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 52.dp)
                                    .testTag("btn_goto_admin_account_tab")
                            ) {
                                Icon(Icons.Default.AdminPanelSettings, contentDescription = null)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Mở Tab Quyền hạn (Tạo TK & Sửa KTV)", fontWeight = FontWeight.Bold, fontSize = 14.sp, textAlign = TextAlign.Center)
                            }
                        }
                    } else {
                        item {
                            SectionTitle(
                                title = "Danh sách Kỹ thuật viên (${store.nvs.size})",
                                subtitle = "Chỉ Admin mới có quyền tạo tài khoản nhân viên mới hoặc sửa thông tin"
                            )
                        }
                    }

                    items(filteredNvs, key = { it.id }) { nv ->
                        val linkedTk = store.taiKhoans.firstOrNull { it.nvId == nv.id }
                        val coMacAdmin = linkedTk.isAdmin()
                        val initialChar = nv.ten.trim().firstOrNull()?.uppercaseChar()?.toString() ?: "T"

                        // Trạng thái vận hành thực tế tại sàn (Live Floor Status phong cách Vagaro / Boulevard)
                        val veDangLamCuaNv = store.luots.firstOrNull { it.dangLam && it.nvId == nv.id }
                        val dangBan = veDangLamCuaNv != null

                        val accessible = isAccessibleContrastTheme()
                        Card(
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = spaCardBorder(),
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    modifier = Modifier
                                        .weight(1f)
                                        .padding(end = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Surface(
                                        modifier = Modifier.size(42.dp),
                                        shape = CircleShape,
                                        color = if (dangBan) {
                                            if (accessible) MaterialTheme.colorScheme.tertiaryContainer else SpaSageLight
                                        } else {
                                            if (accessible) MaterialTheme.colorScheme.surfaceVariant else Color(0xFFEBF3F0)
                                        },
                                        border = BorderStroke(
                                            1.dp,
                                            if (dangBan) {
                                                if (accessible) MaterialTheme.colorScheme.tertiary else SpaSageGreen
                                            } else {
                                                if (accessible) MaterialTheme.colorScheme.outline else Color(0xFFCBDAD4)
                                            }
                                        )
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Text(
                                                text = initialChar,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 18.sp,
                                                color = if (dangBan) {
                                                    if (accessible) MaterialTheme.colorScheme.onTertiaryContainer else Color(0xFF065F46)
                                                } else {
                                                    spaTitleColor()
                                                }
                                            )
                                        }
                                    }

                                    Spacer(modifier = Modifier.width(12.dp))

                                    Column(
                                        modifier = Modifier
                                            .semantics(mergeDescendants = true) {
                                                contentDescription = "Nhân viên ${nv.ten}, giới tính ${nv.gt}, số điện thoại đăng nhập ${linkedTk?.username ?: nv.sdt}${if (coMacAdmin) ", được cấp quyền Admin" else ""}. Trạng thái: ${if (dangBan) "đang phục vụ khách ${veDangLamCuaNv?.khTen}" else "đang rảnh"}."
                                            }
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Text("${nv.ten} (${nv.gt})", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                                            if (coMacAdmin) {
                                                Spacer(modifier = Modifier.width(6.dp))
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

                                        Spacer(modifier = Modifier.height(2.dp))

                                        Text(
                                            "SĐT đăng nhập: ${linkedTk?.username ?: nv.sdt}",
                                            fontSize = 13.sp,
                                            color = spaAccentTextColor()
                                        )

                                        if (nv.gc.isNotBlank()) {
                                            Text(
                                                nv.gc,
                                                fontSize = 12.5.sp,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                }

                                Surface(
                                    shape = RoundedCornerShape(20.dp),
                                    color = if (dangBan) {
                                        if (accessible) MaterialTheme.colorScheme.tertiaryContainer else SpaSageLight
                                    } else {
                                        if (accessible) MaterialTheme.colorScheme.surfaceVariant else Color(0xFFF5EBE0)
                                    },
                                    border = BorderStroke(
                                        1.dp,
                                        if (dangBan) {
                                            if (accessible) MaterialTheme.colorScheme.tertiary else SpaSageGreen
                                        } else {
                                            if (accessible) MaterialTheme.colorScheme.outline else Color(0xFFD6C8BC)
                                        }
                                    )
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(7.dp)
                                                .background(
                                                    if (dangBan) spaSuccessTextColor() else (if (accessible) MaterialTheme.colorScheme.onSurfaceVariant else Color(0xFF9E9E9E)),
                                                    CircleShape
                                                )
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = if (dangBan) "Đang làm" else "Đang rảnh",
                                            fontSize = 11.5.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (dangBan) {
                                                if (accessible) MaterialTheme.colorScheme.onTertiaryContainer else Color(0xFF1B5E20)
                                            } else {
                                                if (accessible) MaterialTheme.colorScheme.onSurfaceVariant else Color(0xFF6E5D5D)
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    }
                    item { Spacer(modifier = Modifier.height(96.dp)) }
                }
            }
        }
    }

    if (showThemKhDialog) {
        var ten by remember { mutableStateOf("") }
        var sdt by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showThemKhDialog = false },
            title = { Text("Thêm Khách hàng", fontWeight = FontWeight.Bold) },
            text = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedTextField(
                        value = ten,
                        onValueChange = { ten = it },
                        label = { Text("Tên khách hàng") },
                        trailingIcon = {
                            VoiceInputIconButton(
                                contentDescription = "Nói tên khách hàng",
                                onResult = { spoken -> ten = spoken }
                            )
                        },
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = sdt,
                        onValueChange = { sdt = it },
                        label = { Text("Số điện thoại") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        singleLine = true
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (ten.isNotBlank()) {
                            store.themKhachHang(ten, sdt)
                            FeedbackHelper.playSuccessConfirmFeedback(context, store.audioHapticFeedbackEnabled)
                            showThemKhDialog = false
                        }
                    },
                    colors = spaPrimaryButtonColors(),
                    modifier = Modifier.heightIn(min = 48.dp)
                ) { Text("Lưu khách hàng") }
            },
            dismissButton = { TextButton(onClick = { showThemKhDialog = false }, modifier = Modifier.heightIn(min = 48.dp)) { Text("Hủy") } }
        )
    }

    khCanSua?.let { kh ->
        var tenMoi by remember { mutableStateOf(kh.ten) }
        var sdtMoi by remember { mutableStateOf(kh.sdt) }
        AlertDialog(
            onDismissRequest = { khCanSua = null },
            title = { Text("Sửa thông tin Khách hàng", fontWeight = FontWeight.Bold) },
            text = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedTextField(
                        value = tenMoi,
                        onValueChange = { tenMoi = it },
                        label = { Text("Tên khách hàng") },
                        trailingIcon = {
                            VoiceInputIconButton(
                                contentDescription = "Nói tên khách hàng",
                                onResult = { spoken -> tenMoi = spoken }
                            )
                        },
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = sdtMoi,
                        onValueChange = { sdtMoi = it },
                        label = { Text("Số điện thoại") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        singleLine = true
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        store.suaKhachHang(kh.id, tenMoi, sdtMoi)
                        FeedbackHelper.playSuccessConfirmFeedback(context, store.audioHapticFeedbackEnabled)
                        khCanSua = null
                    },
                    colors = spaPrimaryButtonColors(),
                    modifier = Modifier.heightIn(min = 48.dp)
                ) { Text("Lưu thay đổi") }
            },
            dismissButton = { TextButton(onClick = { khCanSua = null }, modifier = Modifier.heightIn(min = 48.dp)) { Text("Hủy") } }
        )
    }

    khDangKyGoi?.let { kh ->
        var selectedGoiId by remember { mutableStateOf(store.gois.firstOrNull()?.id ?: "") }
        AlertDialog(
            onDismissRequest = { khDangKyGoi = null },
            title = { Text("Mua Gói cho ${kh.ten}", fontWeight = FontWeight.Bold) },
            text = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    store.gois.forEach { goi ->
                        FilterChip(
                            selected = selectedGoiId == goi.id,
                            onClick = { selectedGoiId = goi.id },
                            label = { Text("${goi.ten} (${goi.soBuoi} buổi - ${formatVnd(goi.gia)})") }
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        store.dangKyGoiChoKhach(kh.id, selectedGoiId)
                        khDangKyGoi = null
                    },
                    colors = spaPrimaryButtonColors(),
                    modifier = Modifier.heightIn(min = 48.dp)
                ) { Text("Xác nhận mua gói") }
            },
            dismissButton = { TextButton(onClick = { khDangKyGoi = null }, modifier = Modifier.heightIn(min = 48.dp)) { Text("Đóng") } }
        )
    }

    khXemTienDo?.let { kh ->
        val dsDk = store.dks.filter { it.khId == kh.id }
        AlertDialog(
            onDismissRequest = { khXemTienDo = null },
            title = { Text("Tiến độ Gói: ${kh.ten}", fontWeight = FontWeight.Bold) },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    if (dsDk.isEmpty()) {
                        Text("Khách hàng chưa đăng ký gói liệu trình nào.")
                    } else {
                        dsDk.forEach { dk ->
                            val goi = store.gois.firstOrNull { it.id == dk.goiId }
                            if (goi != null) {
                                val conLai = (goi.soBuoi - dk.luotDaDung).coerceAtLeast(0)
                                val progress = (dk.luotDaDung.toFloat() / goi.soBuoi.coerceAtLeast(1)).coerceIn(0f, 1f)
                                Card(
                                    shape = RoundedCornerShape(12.dp),
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                                ) {
                                    Column(modifier = Modifier.padding(12.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(goi.ten, fontWeight = FontWeight.Bold, fontSize = 15.sp, modifier = Modifier.weight(1f))
                                            if (canManageCustomers) {
                                                IconButton(
                                                    onClick = { dkCanXoaConfirm = dk },
                                                    modifier = Modifier.size(48.dp)
                                                ) {
                                                    Icon(Icons.Default.Delete, contentDescription = "Xóa gói đăng ký", tint = spaDangerTextColor())
                                                }
                                            }
                                        }
                                        Text(
                                            "Đã dùng: ${dk.luotDaDung}/${goi.soBuoi} buổi • Còn lại: $conLai buổi",
                                            fontSize = 13.sp
                                        )
                                        Spacer(modifier = Modifier.height(6.dp))
                                        LinearProgressIndicator(
                                            progress = { progress },
                                            modifier = Modifier.fillMaxWidth(),
                                            color = spaSuccessTextColor()
                                        )
                                        if (canManageCustomers) {
                                            Spacer(modifier = Modifier.height(8.dp))
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text("Sửa nhanh số buổi đã dùng:", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                                                Row(verticalAlignment = Alignment.CenterVertically) {
                                                    OutlinedButton(
                                                        onClick = {
                                                            store.suaDangKyGoiKhach(dk.id, (dk.luotDaDung - 1).coerceAtLeast(0))
                                                        },
                                                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                                                        modifier = Modifier.heightIn(min = 48.dp)
                                                    ) {
                                                        Text("-1 buổi", fontSize = 12.sp)
                                                    }
                                                    Spacer(modifier = Modifier.width(6.dp))
                                                    OutlinedButton(
                                                        onClick = {
                                                            store.suaDangKyGoiKhach(dk.id, (dk.luotDaDung + 1).coerceAtMost(goi.soBuoi))
                                                        },
                                                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                                                        modifier = Modifier.heightIn(min = 48.dp)
                                                    ) {
                                                        Text("+1 buổi", fontSize = 12.sp)
                                                    }
                                                }
                                            }
                                        }
                                        Spacer(modifier = Modifier.height(8.dp))
                                        Button(
                                            onClick = {
                                                val msg = buildString {
                                                    appendLine("KHIẾM THỊ VIỆT - TIẾN ĐỘ GÓI LIỆU TRÌNH")
                                                    appendLine("Khách hàng: ${kh.ten} (${kh.sdt})")
                                                    appendLine("Gói: ${goi.ten}")
                                                    appendLine("Đã dùng: ${dk.luotDaDung}/${goi.soBuoi} buổi (Còn lại $conLai buổi)")
                                                    appendLine("Đặt lịch tại cơ sở & tại nhà: 0867.079.882")
                                                }.trim()
                                                sharePlainText(context, "Tiến độ gói - ${kh.ten}", msg)
                                            },
                                            colors = spaPrimaryButtonColors(),
                                            shape = RoundedCornerShape(10.dp),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .heightIn(min = 48.dp)
                                        ) {
                                            Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text("Gửi Zalo báo tiến độ", fontSize = 13.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { khXemTienDo = null }, modifier = Modifier.heightIn(min = 48.dp)) { Text("Đóng") }
            }
        )
    }

    khXemLichSu?.let { kh ->
        ChiTietLichSuKhachDialog(
            kh = kh,
            store = store,
            onDismiss = { khXemLichSu = null }
        )
    }

    khCanXoaConfirm?.let { targetKh ->
        AlertDialog(
            onDismissRequest = { khCanXoaConfirm = null },
            title = { Text("Xác nhận xóa khách hàng", fontWeight = FontWeight.Bold, color = spaDangerTextColor()) },
            text = { Text("Bạn chắc chắn muốn xóa khách hàng \"${targetKh.ten}\" (${targetKh.sdt.ifBlank { "Chưa có SĐT" }})?") },
            confirmButton = {
                Button(
                    onClick = {
                        store.xoaKhachHang(targetKh.id)
                        FeedbackHelper.playSuccessConfirmFeedback(context, store.audioHapticFeedbackEnabled)
                        khCanXoaConfirm = null
                    },
                    colors = spaDangerButtonColors(),
                    modifier = Modifier.heightIn(min = 48.dp)
                ) { Text("Xác nhận xóa", fontWeight = FontWeight.Bold) }
            },
            dismissButton = {
                TextButton(
                    onClick = { khCanXoaConfirm = null },
                    modifier = Modifier.heightIn(min = 48.dp)
                ) { Text("Hủy") }
            }
        )
    }

    dkCanXoaConfirm?.let { targetDk ->
        val goiName = store.gois.firstOrNull { it.id == targetDk.goiId }?.ten ?: "Gói liệu trình"
        AlertDialog(
            onDismissRequest = { dkCanXoaConfirm = null },
            title = { Text("Xác nhận xóa gói đã đăng ký", fontWeight = FontWeight.Bold, color = spaDangerTextColor()) },
            text = { Text("Xóa thẻ gói \"$goiName\" khỏi khách hàng này?") },
            confirmButton = {
                Button(
                    onClick = {
                        store.xoaDangKyGoiKhach(targetDk.id)
                        FeedbackHelper.playSuccessConfirmFeedback(context, store.audioHapticFeedbackEnabled)
                        dkCanXoaConfirm = null
                    },
                    colors = spaDangerButtonColors(),
                    modifier = Modifier.heightIn(min = 48.dp)
                ) { Text("Xác nhận xóa", fontWeight = FontWeight.Bold) }
            },
            dismissButton = {
                TextButton(
                    onClick = { dkCanXoaConfirm = null },
                    modifier = Modifier.heightIn(min = 48.dp)
                ) { Text("Hủy") }
            }
        )
    }
}

@Composable
fun ChiTietLichSuKhachDialog(
    kh: KH,
    store: SpaStore,
    onDismiss: () -> Unit
) {
    val lichSuVe = store.layLichSuDichVuCuaKhach(kh.id, kh.sdt)
    val dsDk = store.dks.filter { it.khId == kh.id }
    val tongChiTieu = lichSuVe.sumOf { it.thu }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Column {
                Text(
                    text = "Hồ sơ & Lịch sử: ${kh.ten}",
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    color = spaTitleColor()
                )
                Text(
                    text = "SĐT: ${kh.sdt.ifBlank { "Chưa có SĐT" }}",
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Surface(
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceAround
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("Tổng lượt làm", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text("${lichSuVe.size} lượt", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = spaTitleColor())
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("Tổng chi tiêu", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(formatVnd(tongChiTieu), fontWeight = FontWeight.Bold, fontSize = 16.sp, color = spaSuccessTextColor())
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("Gói đã mua", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text("${dsDk.size} gói", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = spaTitleColor())
                        }
                    }
                }

                Text(
                    text = "Lịch sử dịch vụ đã làm (${lichSuVe.size}):",
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = spaTitleColor()
                )

                if (lichSuVe.isEmpty()) {
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "Khách hàng chưa có lịch sử làm dịch vụ nào.",
                            fontSize = 13.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(14.dp)
                        )
                    }
                } else {
                    lichSuVe.forEach { ve ->
                        val tenDv = store.tenDichVuCuaVe(ve)
                        val tenKtv = store.nvs.firstOrNull { it.id == ve.nvId }?.ten ?: "KTV"
                        val timeNote = if (ve.tgkt.isNotBlank()) "${ve.tgbd} - ${ve.tgkt}" else "Bắt đầu lúc ${ve.tgbd} (Đang làm)"
                        val statusText = when {
                            ve.daHoanTat -> "Đã chốt"
                            ve.choChot -> "Chờ chốt"
                            else -> "Đang làm"
                        }
                        val statusColor = when {
                            ve.daHoanTat -> spaSuccessTextColor()
                            ve.choChot -> spaDangerTextColor()
                            else -> spaAccentTextColor()
                        }

                        val talkBackItem = "Dịch vụ $tenDv, ngày ${ve.ngay}, thời gian $timeNote, kỹ thuật viên $tenKtv, thu ${if (ve.dungGoi) "0 đồng trừ gói" else formatVndSpeakable(ve.thu)}, trạng thái $statusText."

                        Card(
                            shape = RoundedCornerShape(10.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .semantics(mergeDescendants = true) {
                                    contentDescription = talkBackItem
                                }
                        ) {
                            Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = tenDv,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Surface(
                                        shape = RoundedCornerShape(6.dp),
                                        color = statusColor.copy(alpha = 0.15f)
                                    ) {
                                        Text(
                                            text = statusText,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = statusColor,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                        )
                                    }
                                }

                                Text(
                                    text = "📅 Ngày: ${ve.ngay} • ⏱️ Giờ: $timeNote",
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )

                                Text(
                                    text = "👤 KTV: $tenKtv • 💰 Thu: ${if (ve.dungGoi) "0đ (Trừ gói LT)" else formatVnd(ve.thu)}",
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )

                                if (ve.dvNgoai.isNotBlank()) {
                                    Text(
                                        text = "📝 Ghi chú: ${ve.dvNgoai}",
                                        fontSize = 12.sp,
                                        fontStyle = androidx.compose.ui.text.font.FontStyle.Italic,
                                        color = spaTitleColor()
                                    )
                                }
                            }
                        }
                    }
                }

                if (dsDk.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Gói liệu trình đã mua (${dsDk.size}):",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = spaSuccessTextColor()
                    )
                    dsDk.forEach { dk ->
                        val goi = store.gois.firstOrNull { it.id == dk.goiId }
                        if (goi != null) {
                            Text(
                                text = "• ${goi.ten}: Đã dùng ${dk.luotDaDung}/${goi.soBuoi} buổi (${if (dk.daDung) "Đã hoàn thành" else "Còn ${goi.soBuoi - dk.luotDaDung} buổi"})",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss, modifier = Modifier.heightIn(min = 48.dp)) {
                Text("Đóng", fontWeight = FontWeight.Bold)
            }
        }
    )
}

