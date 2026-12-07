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
// TAB 2: DỊCH VỤ & GÓI LIỆU TRÌNH (NHÂN VIÊN CHỈ QUAN SÁT, ADMIN SỬA/XÓA)
// =========================================================================
@Composable
fun TabMenuVaGoi(store: SpaStore) {
    val context = LocalContext.current
    val canManage = store.currentUser.hasPermission(QuyenHan.CAN_MANAGE_SERVICES)
    var editingDv by remember { mutableStateOf<DV?>(null) }
    var showDvDialog by remember { mutableStateOf(false) }
    var editingGoi by remember { mutableStateOf<Goi?>(null) }
    var showGoiDialog by remember { mutableStateOf(false) }
    var dvCanXoaConfirm by remember { mutableStateOf<DV?>(null) }
    var goiCanXoaConfirm by remember { mutableStateOf<Goi?>(null) }
    var menuSearchQuery by rememberSaveable { mutableStateOf("") }

    val filteredDvs = if (menuSearchQuery.isBlank()) {
        store.dvs
    } else {
        val qNorm = normalizeVietnameseText(menuSearchQuery.trim())
        store.dvs.filter { normalizeVietnameseText("${it.ten} ${it.moTa} ${it.khuyenMaiMoTa}").contains(qNorm) }
    }
    val filteredGois = if (menuSearchQuery.isBlank()) {
        store.gois
    } else {
        val qNorm = normalizeVietnameseText(menuSearchQuery.trim())
        store.gois.filter { normalizeVietnameseText(it.ten).contains(qNorm) }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                border = if (isAccessibleContrastTheme()) spaCardBorder() else null,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    val accessible = isAccessibleContrastTheme()
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                            Text(
                                "Bảng giá Dịch vụ & Gói",
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp,
                                color = if (accessible) MaterialTheme.colorScheme.onPrimaryContainer else SpaRosewoodDark
                            )
                            Text(
                                "Phục vụ tại nhà: 0867.079.882",
                                fontSize = 13.sp,
                                color = if (accessible) MaterialTheme.colorScheme.onPrimaryContainer else SpaRosewood
                            )
                        }
                        Button(
                            onClick = {
                                val menuCard = buildString {
                                    appendLine("BẢNG GIÁ KHIẾM THỊ VIỆT")
                                    appendLine("DỊCH VỤ LẺ:")
                                    store.dvs.forEachIndexed { idx, dv ->
                                        appendLine("${idx + 1}. ${dv.ten} (${dv.phut}p): ${formatVnd(dv.gia)}")
                                    }
                                    appendLine()
                                    appendLine("GÓI LIỆU TRÌNH:")
                                    store.gois.forEachIndexed { idx, g ->
                                        appendLine("${idx + 1}. ${g.ten} (${g.soBuoi} buổi): ${formatVnd(g.gia)}")
                                    }
                                    appendLine("Phục vụ tại nhà: 0867.079.882")
                                }.trim()
                                sharePlainText(context, "Bảng giá Khiếm Thị Việt", menuCard)
                            },
                            colors = spaPrimaryButtonColors(),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .semantics { contentDescription = "Chia sẻ bảng giá qua Zalo hoặc tin nhắn" }
                                .testTag("btn_share_menu")
                        ) {
                            Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Chia sẻ giá", textAlign = TextAlign.Center)
                        }
                    }

                    if (canManage) {
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(
                                onClick = {
                                    editingDv = null
                                    showDvDialog = true
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                            ) {
                                Text("+ Thêm Dịch vụ", fontSize = 13.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
                            }
                            OutlinedButton(
                                onClick = {
                                    editingGoi = null
                                    showGoiDialog = true
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                            ) {
                                Text("+ Tạo Gói", fontSize = 13.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
                            }
                        }
                    }
                }
            }
        }

        item {
            OutlinedTextField(
                value = menuSearchQuery,
                onValueChange = { menuSearchQuery = it },
                label = { Text("Tìm dịch vụ hoặc gói liệu trình") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                trailingIcon = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (menuSearchQuery.isNotEmpty()) {
                            IconButton(
                                onClick = { menuSearchQuery = "" },
                                modifier = Modifier.sizeIn(minWidth = 48.dp, minHeight = 48.dp)
                            ) {
                                Icon(Icons.Default.Clear, contentDescription = "Xóa từ khóa tìm dịch vụ")
                            }
                        }
                        VoiceInputIconButton(
                            contentDescription = "Nói tên dịch vụ cần tìm",
                            onResult = { spoken -> menuSearchQuery = spoken }
                        )
                    }
                },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
        }

        item {
            SectionTitle(
                title = "Dịch vụ lẻ (${filteredDvs.size})",
                subtitle = if (canManage) "Bấm biểu tượng bút để sửa giá/khuyến mãi/hoa hồng hoặc thùng rác để xóa" else "Chế độ quan sát bảng giá dịch vụ"
            )
        }

        items(filteredDvs, key = { it.id }) { dv ->
            val giaThuc = dv.giaSauKhuyenMai()
            val coKhuyenMai = dv.giamGiaVnd > 0L && giaThuc < dv.gia
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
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
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .semantics(mergeDescendants = true) {
                                contentDescription = "Dịch vụ ${dv.ten}, thời lượng ${dv.phut} phút, giá ${formatVndSpeakable(giaThuc)}${if (coKhuyenMai) " (giá gốc ${formatVndSpeakable(dv.gia)}, đang khuyến mãi)" else ""}, hoa hồng KTV ${formatVndSpeakable(dv.chietKhauVnd)}."
                            }
                    ) {
                        Text(dv.ten, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        if (coKhuyenMai) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = formatVnd(dv.gia),
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    style = TextStyle(textDecoration = androidx.compose.ui.text.style.TextDecoration.LineThrough)
                                )
                                Text(
                                    text = "${formatVnd(giaThuc)} (${dv.phut}p)",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = spaWarningTextColor()
                                )
                            }
                            if (dv.khuyenMaiMoTa.isNotBlank()) {
                                Text(
                                    text = "🎁 ${dv.khuyenMaiMoTa} (-${formatVnd(dv.giamGiaVnd)})",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = spaWarningTextColor()
                                )
                            }
                            Text(
                                text = "Hoa hồng KTV: ${formatVnd(dv.chietKhauVnd)}",
                                fontSize = 13.sp,
                                color = spaAccentTextColor()
                            )
                        } else {
                            Text(
                                "Giá: ${formatVnd(dv.gia)} (${dv.phut}p) • Hoa hồng KTV: ${formatVnd(dv.chietKhauVnd)}",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = spaAccentTextColor()
                            )
                        }
                    }
                    if (canManage) {
                        Row {
                            IconButton(
                                onClick = {
                                    editingDv = dv
                                    showDvDialog = true
                                },
                                modifier = Modifier
                                    .size(48.dp)
                                    .semantics { contentDescription = "Sửa dịch vụ ${dv.ten}" }
                            ) {
                                Icon(Icons.Default.Edit, contentDescription = null, tint = spaAccentTextColor())
                            }
                            IconButton(
                                onClick = { dvCanXoaConfirm = dv },
                                modifier = Modifier
                                    .size(48.dp)
                                    .semantics { contentDescription = "Xóa dịch vụ ${dv.ten}" }
                            ) {
                                Icon(Icons.Default.Delete, contentDescription = null, tint = spaDangerTextColor())
                            }
                        }
                    }
                }
            }
        }

        item {
            SectionTitle(
                title = "Gói liệu trình (${filteredGois.size})",
                subtitle = if (canManage) "Mua trọn gói nhiều buổi • Bấm bút để sửa giá/số buổi/tặng kèm" else "Mua trọn gói nhiều buổi"
            )
        }

        items(filteredGois, key = { it.id }) { goi ->
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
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
                    val dvTangKemName = store.dvs.firstOrNull { it.id == goi.dvTangKem }?.ten ?: ""
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .semantics(mergeDescendants = true) {
                                contentDescription = "${goi.ten}, gồm ${goi.soBuoi} buổi${if (goi.chiTietLuot.isNotBlank()) " (${goi.chiTietLuot})" else ""}, giá trọn gói ${formatVndSpeakable(goi.gia)}${if (dvTangKemName.isNotBlank()) ", tặng kèm $dvTangKemName" else ""}."
                            }
                    ) {
                        Text(goi.ten, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        Text(
                            "${goi.soBuoi} buổi${if (goi.chiTietLuot.isNotBlank()) " (${goi.chiTietLuot})" else ""} • Trọn gói: ${formatVnd(goi.gia)}",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = spaSuccessTextColor()
                        )
                        if (dvTangKemName.isNotBlank()) {
                            Text(
                                "🎁 Tặng kèm mỗi buổi (Vẫn tính hoa hồng KTV): $dvTangKemName",
                                fontSize = 12.sp,
                                color = spaAccentTextColor()
                            )
                        }
                    }
                    if (canManage) {
                        Row {
                            IconButton(
                                onClick = {
                                    editingGoi = goi
                                    showGoiDialog = true
                                },
                                modifier = Modifier
                                    .size(48.dp)
                                    .semantics { contentDescription = "Sửa ${goi.ten}" }
                            ) {
                                Icon(Icons.Default.Edit, contentDescription = null, tint = spaAccentTextColor())
                            }
                            IconButton(
                                onClick = { goiCanXoaConfirm = goi },
                                modifier = Modifier
                                    .size(48.dp)
                                    .semantics { contentDescription = "Xóa ${goi.ten}" }
                            ) {
                                Icon(Icons.Default.Delete, contentDescription = null, tint = spaDangerTextColor())
                            }
                        }
                    }
                }
            }
        }
        item { Spacer(modifier = Modifier.height(72.dp)) }
    }

    if (showDvDialog) {
        var ten by remember { mutableStateOf(editingDv?.ten ?: "") }
        var phut by remember { mutableStateOf((editingDv?.phut ?: 60).toString()) }
        var gia by remember { mutableStateOf((editingDv?.gia ?: 180000L).toString()) }
        var chietKhau by remember { mutableStateOf((editingDv?.chietKhauVnd ?: 90000L).toString()) }
        var giamGiaVndInput by remember { mutableStateOf((editingDv?.giamGiaVnd ?: 0L).let { if (it == 0L) "" else it.toString() }) }
        var khuyenMaiMoTaInput by remember { mutableStateOf(editingDv?.khuyenMaiMoTa ?: "") }
        var moTa by remember { mutableStateOf(editingDv?.moTa ?: "") }

        AlertDialog(
            onDismissRequest = { showDvDialog = false },
            title = { Text(if (editingDv == null) "Thêm Dịch vụ" else "Sửa Dịch vụ", fontWeight = FontWeight.Bold) },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        "Lưu ý: Khi thay đổi Giá vé, Khuyến mãi hoặc Hoa hồng KTV (VNĐ), hệ thống sẽ áp dụng mức mới từ thời điểm lưu trở đi.",
                        fontSize = 12.sp,
                        color = spaSuccessTextColor()
                    )
                    OutlinedTextField(
                        value = ten,
                        onValueChange = { ten = it },
                        label = { Text("Tên dịch vụ") },
                        trailingIcon = {
                            VoiceInputIconButton(
                                contentDescription = "Nói tên dịch vụ",
                                onResult = { spoken -> ten = spoken }
                            )
                        },
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = phut,
                        onValueChange = { phut = it.filter { c -> c.isDigit() } },
                        label = { Text("Số phút") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = gia,
                        onValueChange = { gia = it.filter { c -> c.isDigit() } },
                        label = { Text("Giá vé gốc (VNĐ)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = chietKhau,
                        onValueChange = { chietKhau = it.filter { c -> c.isDigit() } },
                        label = { Text("Hoa hồng KTV (VNĐ)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = giamGiaVndInput,
                        onValueChange = { giamGiaVndInput = it.filter { c -> c.isDigit() } },
                        label = { Text("Giảm giá / Khuyến mãi (VNĐ)") },
                        placeholder = { Text("0 nếu không khuyến mãi") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = khuyenMaiMoTaInput,
                        onValueChange = { khuyenMaiMoTaInput = it },
                        label = { Text("Mô tả khuyến mãi (tùy chọn)") },
                        placeholder = { Text("VD: Giảm 20k giờ vàng") },
                        trailingIcon = {
                            VoiceInputIconButton(
                                contentDescription = "Nói mô tả khuyến mãi",
                                onResult = { spoken -> khuyenMaiMoTaInput = spoken }
                            )
                        },
                        singleLine = true
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (ten.isNotBlank()) {
                            store.luuDichVu(
                                id = editingDv?.id,
                                ten = ten,
                                phut = phut.toIntOrNull() ?: 60,
                                gia = gia.toLongOrNull() ?: 0L,
                                moTa = moTa,
                                chietKhauVnd = chietKhau.toLongOrNull() ?: 0L,
                                giamGiaVnd = giamGiaVndInput.toLongOrNull() ?: 0L,
                                khuyenMaiMoTa = khuyenMaiMoTaInput
                            )
                            FeedbackHelper.playSuccessConfirmFeedback(context, store.audioHapticFeedbackEnabled)
                            showDvDialog = false
                        }
                    },
                    colors = spaPrimaryButtonColors(),
                    modifier = Modifier.heightIn(min = 48.dp)
                ) { Text("Lưu") }
            },
            dismissButton = {
                TextButton(
                    onClick = { showDvDialog = false },
                    modifier = Modifier.heightIn(min = 48.dp)
                ) { Text("Hủy") }
            }
        )
    }

    if (showGoiDialog) {
        var ten by remember(editingGoi?.id) { mutableStateOf(editingGoi?.ten ?: "") }
        var soBuoi by remember(editingGoi?.id) { mutableStateOf((editingGoi?.soBuoi ?: 10).toString()) }
        var gia by remember(editingGoi?.id) { mutableStateOf((editingGoi?.gia ?: 1500000L).toString()) }
        var dvTangKemId by remember(editingGoi?.id) { mutableStateOf(editingGoi?.dvTangKem ?: "") }
        val chosenDvs = remember(editingGoi?.id) {
            mutableStateListOf<String>().apply {
                if (editingGoi != null && editingGoi!!.dvIds.isNotEmpty()) {
                    addAll(editingGoi!!.dvIds)
                } else {
                    store.dvs.firstOrNull()?.id?.let { add(it) }
                }
            }
        }
        AlertDialog(
            onDismissRequest = { showGoiDialog = false },
            title = { Text(if (editingGoi == null) "Tạo Gói liệu trình" else "Sửa Gói liệu trình", fontWeight = FontWeight.Bold) },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(value = ten, onValueChange = { ten = it }, label = { Text("Tên gói") }, singleLine = true)
                    OutlinedTextField(
                        value = soBuoi,
                        onValueChange = { soBuoi = it.filter { c -> c.isDigit() } },
                        label = { Text("Số buổi") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = gia,
                        onValueChange = { gia = it.filter { c -> c.isDigit() } },
                        label = { Text("Giá trọn gói (VNĐ)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true
                    )
                    Text("Dịch vụ chính trong gói:", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    store.dvs.forEach { dv ->
                        val checked = chosenDvs.contains(dv.id)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    if (checked) chosenDvs.remove(dv.id) else chosenDvs.add(dv.id)
                                }
                                .padding(vertical = 2.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Checkbox(checked = checked, onCheckedChange = null)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("${dv.ten} (CK: ${formatVnd(dv.chietKhauVnd)})", fontSize = 13.sp)
                        }
                    }
                    Text("🎁 Dịch vụ tặng kèm mỗi buổi (Vẫn tính hoa hồng KTV):", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        FilterChip(
                            selected = dvTangKemId.isBlank(),
                            onClick = { dvTangKemId = "" },
                            label = { Text("Không tặng kèm", fontSize = 12.sp) }
                        )
                        store.dvs.forEach { dv ->
                            FilterChip(
                                selected = dvTangKemId == dv.id,
                                onClick = { dvTangKemId = dv.id },
                                label = { Text("🎁 ${dv.ten}", fontSize = 12.sp) }
                            )
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (ten.isNotBlank()) {
                            store.luuGoiLieuTrinh(
                                id = editingGoi?.id,
                                ten = ten,
                                dvIds = chosenDvs.toList(),
                                soBuoi = soBuoi.toIntOrNull() ?: 5,
                                gia = gia.toLongOrNull() ?: 0L,
                                chiTietLuot = editingGoi?.chiTietLuot ?: "",
                                dvTangKem = dvTangKemId
                            )
                            FeedbackHelper.playSuccessConfirmFeedback(context, store.audioHapticFeedbackEnabled)
                            showGoiDialog = false
                        }
                    },
                    colors = spaPrimaryButtonColors(),
                    modifier = Modifier.heightIn(min = 48.dp)
                ) { Text(if (editingGoi == null) "Tạo gói" else "Lưu thay đổi", textAlign = TextAlign.Center) }
            },
            dismissButton = {
                TextButton(
                    onClick = { showGoiDialog = false },
                    modifier = Modifier.heightIn(min = 48.dp)
                ) { Text("Hủy") }
            }
        )
    }

    dvCanXoaConfirm?.let { targetDv ->
        AlertDialog(
            onDismissRequest = { dvCanXoaConfirm = null },
            title = { Text("Xác nhận xóa dịch vụ", fontWeight = FontWeight.Bold, color = spaDangerTextColor()) },
            text = { Text("Bạn chắc chắn muốn xóa dịch vụ \"${targetDv.ten}\"?") },
            confirmButton = {
                Button(
                    onClick = {
                        store.xoaDichVu(targetDv.id)
                        FeedbackHelper.playSuccessConfirmFeedback(context, store.audioHapticFeedbackEnabled)
                        dvCanXoaConfirm = null
                    },
                    colors = spaDangerButtonColors(),
                    modifier = Modifier.heightIn(min = 48.dp)
                ) { Text("Xác nhận xóa", fontWeight = FontWeight.Bold) }
            },
            dismissButton = {
                TextButton(
                    onClick = { dvCanXoaConfirm = null },
                    modifier = Modifier.heightIn(min = 48.dp)
                ) { Text("Hủy") }
            }
        )
    }

    goiCanXoaConfirm?.let { targetGoi ->
        AlertDialog(
            onDismissRequest = { goiCanXoaConfirm = null },
            title = { Text("Xác nhận xóa gói liệu trình", fontWeight = FontWeight.Bold, color = spaDangerTextColor()) },
            text = { Text("Bạn chắc chắn muốn xóa gói \"${targetGoi.ten}\"?") },
            confirmButton = {
                Button(
                    onClick = {
                        store.xoaGoiLieuTrinh(targetGoi.id)
                        FeedbackHelper.playSuccessConfirmFeedback(context, store.audioHapticFeedbackEnabled)
                        goiCanXoaConfirm = null
                    },
                    colors = spaDangerButtonColors(),
                    modifier = Modifier.heightIn(min = 48.dp)
                ) { Text("Xác nhận xóa", fontWeight = FontWeight.Bold) }
            },
            dismissButton = {
                TextButton(
                    onClick = { goiCanXoaConfirm = null },
                    modifier = Modifier.heightIn(min = 48.dp)
                ) { Text("Hủy") }
            }
        )
    }
}

