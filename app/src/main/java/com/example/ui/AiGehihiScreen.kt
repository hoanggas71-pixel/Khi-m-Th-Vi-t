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
// THÀNH PHẦN BÁO CÁO GIÀU THÔNG TIN (RICH REPORT CARD) & TIỆN ÍCH GEHIHI (R2)
// =========================================================================
data class ReportKpiData(
    val tongThu: String,
    val chiPhi: String,
    val laiRong: String,
    val soVe: String? = null,
    val ktvSummary: String? = null
)

fun extractReportKpi(rawText: String): ReportKpiData? {
    val clean = rawText.replace("**", "").replace("*", "")
    val hasKpiKeywords = clean.contains("Tổng thu", ignoreCase = true) ||
        clean.contains("Doanh thu", ignoreCase = true) ||
        clean.contains("Thu:", ignoreCase = true) ||
        clean.contains("Chi phí", ignoreCase = true) ||
        clean.contains("Trả KTV", ignoreCase = true) ||
        clean.contains("Hoa hồng", ignoreCase = true) ||
        clean.contains("Lãi ròng", ignoreCase = true) ||
        clean.contains("Thực nhận", ignoreCase = true) ||
        clean.contains("Lợi nhuận", ignoreCase = true) ||
        clean.contains("Tổng chi", ignoreCase = true)

    if (!hasKpiKeywords) return null

    val thuRegex = Regex("""(?:(?:\(?\s*(?:Tổng\s+[Tt]hu|Doanh\s+[Tt]hu|[Tt]hu)\s*\)?))\s*[:•]?\s*([+\-]?[0-9.,]+(?:\s*(?:đồng|dong|VND|vnđ|đ|k|tr))?)""", RegexOption.IGNORE_CASE)
    val chiRegex = Regex("""(?:(?:\(?\s*(?:Chi\s+phí|Trả\s+KTV|[Tt]ổng\s+[Cc]hi|Hoa\s+hồng(?:\s*&\s*Chi)?)\s*\)?))\s*[:•]?\s*([+\-]?[0-9.,]+(?:\s*(?:đồng|dong|VND|vnđ|đ|k|tr))?)""", RegexOption.IGNORE_CASE)
    val laiRegex = Regex("""(?:Chủ\s+quán\s+thực\s+nhận[^(:\n•]*(?:\([^)]*\))?|\(?\s*(?:Lãi\s+ròng|Thực\s+nhận|Lợi\s+nhuận)\s*\)?|\([^)]*(?:Lãi\s+ròng|Thực\s+nhận|Lợi\s+nhuận)[^)]*\))\s*[:•]?\s*([+\-]?[0-9.,]+(?:\s*(?:đồng|dong|VND|vnđ|đ|k|tr))?)""", RegexOption.IGNORE_CASE)
    val veRegex = Regex("""(\d+\s*vé)""", RegexOption.IGNORE_CASE)
    val ktvRegex = Regex("""(?:KTV|nhân viên)[\s:•\-]+([^\n,]+)""", RegexOption.IGNORE_CASE)

    val matchThu = thuRegex.find(clean)?.groupValues?.get(1)?.trim()
    val matchChi = chiRegex.find(clean)?.groupValues?.get(1)?.trim()
    val matchLai = laiRegex.find(clean)?.groupValues?.get(1)?.trim()
    val matchVe = veRegex.find(clean)?.groupValues?.get(1)?.trim()
    val matchKtv = ktvRegex.find(clean)?.groupValues?.get(1)?.trim()

    if (matchThu == null && matchChi == null && matchLai == null) return null

    fun formatKpiUnit(raw: String): String {
        val trimmed = raw.trim()
        val hasUnit = trimmed.endsWith("đ", ignoreCase = true) ||
            trimmed.endsWith("k", ignoreCase = true) ||
            trimmed.endsWith("tr", ignoreCase = true) ||
            trimmed.endsWith("vnd", ignoreCase = true) ||
            trimmed.endsWith("đồng", ignoreCase = true) ||
            trimmed.endsWith("dong", ignoreCase = true)
        return if (hasUnit) trimmed else "${trimmed}đ"
    }

    val fThu = matchThu ?: "0đ"
    val fChi = matchChi ?: "0đ"
    val fLai = matchLai ?: "0đ"

    return ReportKpiData(
        tongThu = formatKpiUnit(fThu),
        chiPhi = formatKpiUnit(fChi),
        laiRong = formatKpiUnit(fLai),
        soVe = matchVe,
        ktvSummary = matchKtv
    )
}

@Composable
fun RichReportCardComposable(
    kpi: ReportKpiData,
    onNavigateTab: (Int) -> Unit,
    onSwitchPeopleSubTab: (Int) -> Unit
) {
    val accessible = isAccessibleContrastTheme()
    val cardBg = if (accessible) MaterialTheme.colorScheme.surface else Color(0xFF1E1F20)
    val accentColor = if (accessible) MaterialTheme.colorScheme.primary else SpaChampagne
    val cardBorder = if (accessible) MaterialTheme.colorScheme.outline else SpaChampagne.copy(alpha = 0.6f)
    val pillBg = if (accessible) MaterialTheme.colorScheme.surfaceVariant else Color(0xFF282A2C)
    val pillText = if (accessible) MaterialTheme.colorScheme.onSurface else Color.White
    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = cardBg),
        border = BorderStroke(1.dp, cardBorder),
        modifier = Modifier
            .fillMaxWidth()
            .semantics(mergeDescendants = true) {
                contentDescription = "Báo cáo KPI tiệm: Tổng thu ${kpi.tongThu}, Chi phí ${kpi.chiPhi}, Lãi ròng ${kpi.laiRong}." +
                    (kpi.soVe?.let { " $it." } ?: "") +
                    (kpi.ktvSummary?.let { " KTV: $it." } ?: "")
            }
            .testTag("card_rich_report_kpi")
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    Icons.Default.Analytics,
                    contentDescription = null,
                    tint = accentColor,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = "TỔNG HỢP CHỈ SỐ KPI TIỆM",
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                    color = accentColor
                )
            }

            // 3 Card KPI: Tổng thu (Xanh lá), Chi phí (Đỏ), Lãi ròng (Vàng kim)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // 1. Tổng thu (Green)
                val thuBg = if (accessible) MaterialTheme.colorScheme.tertiaryContainer else Color(0xFF1B3B24)
                val thuBorder = if (accessible) MaterialTheme.colorScheme.tertiary else Color(0xFF81C995).copy(alpha = 0.5f)
                val thuText = if (accessible) MaterialTheme.colorScheme.onTertiaryContainer else Color(0xFF81C995)
                Surface(
                    color = thuBg,
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, thuBorder),
                    modifier = Modifier.weight(1f)
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "Tổng Thu",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium,
                            color = thuText.copy(alpha = 0.9f),
                            textAlign = TextAlign.Center
                        )
                        Spacer(Modifier.height(3.dp))
                        Text(
                            text = kpi.tongThu,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = thuText,
                            maxLines = 2,
                            softWrap = true,
                            textAlign = TextAlign.Center,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                // 2. Chi phí (Red)
                val chiBg = if (accessible) MaterialTheme.colorScheme.errorContainer else Color(0xFF3E1B1B)
                val chiBorder = if (accessible) MaterialTheme.colorScheme.error else Color(0xFFFF8A80).copy(alpha = 0.5f)
                val chiText = if (accessible) MaterialTheme.colorScheme.onErrorContainer else Color(0xFFFF8A80)
                Surface(
                    color = chiBg,
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, chiBorder),
                    modifier = Modifier.weight(1f)
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "Chi Phí",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium,
                            color = chiText.copy(alpha = 0.9f),
                            textAlign = TextAlign.Center
                        )
                        Spacer(Modifier.height(3.dp))
                        Text(
                            text = kpi.chiPhi,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = chiText,
                            maxLines = 2,
                            softWrap = true,
                            textAlign = TextAlign.Center,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                // 3. Lãi ròng (Gold / Amber)
                val laiBg = if (accessible) MaterialTheme.colorScheme.secondaryContainer else Color(0xFF3E3215)
                val laiBorder = if (accessible) MaterialTheme.colorScheme.secondary else Color(0xFFFFD54F).copy(alpha = 0.5f)
                val laiText = if (accessible) MaterialTheme.colorScheme.onSecondaryContainer else Color(0xFFFFD54F)
                Surface(
                    color = laiBg,
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, laiBorder),
                    modifier = Modifier.weight(1f)
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "Lãi Ròng",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium,
                            color = laiText.copy(alpha = 0.9f),
                            textAlign = TextAlign.Center
                        )
                        Spacer(Modifier.height(3.dp))
                        Text(
                            text = kpi.laiRong,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = laiText,
                            maxLines = 2,
                            softWrap = true,
                            textAlign = TextAlign.Center,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            // Dòng tóm tắt vé & KTV nếu có
            if (!kpi.soVe.isNullOrBlank() || !kpi.ktvSummary.isNullOrBlank()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    kpi.soVe?.let {
                        Surface(
                            color = pillBg,
                            shape = RoundedCornerShape(6.dp)
                        ) {
                            Text(
                                text = "🎫 $it",
                                fontSize = 11.sp,
                                color = if (accessible) MaterialTheme.colorScheme.onSurface else Color(0xFFE3E3E3),
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                    kpi.ktvSummary?.let {
                        Surface(
                            color = pillBg,
                            shape = RoundedCornerShape(6.dp)
                        ) {
                            Text(
                                text = "👥 $it",
                                fontSize = 11.sp,
                                color = if (accessible) MaterialTheme.colorScheme.onSurface else Color(0xFFE3E3E3),
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                maxLines = 2,
                                softWrap = true,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }

            // Hàng Quick Action Pills
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    onClick = { onNavigateTab(0) },
                    color = pillBg,
                    shape = RoundedCornerShape(50),
                    border = BorderStroke(1.dp, cardBorder),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .semantics { contentDescription = "Chuyển sang màn hình Mở vé" }
                        .testTag("pill_action_open_tickets")
                ) {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 12.dp)) {
                        Text("🎫 Mở vé", fontSize = 12.sp, color = pillText, fontWeight = FontWeight.SemiBold)
                    }
                }

                Surface(
                    onClick = { onNavigateTab(3) },
                    color = pillBg,
                    shape = RoundedCornerShape(50),
                    border = BorderStroke(1.dp, cardBorder),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .semantics { contentDescription = "Chuyển sang màn hình Xem sổ quỹ" }
                        .testTag("pill_action_view_cashbook")
                ) {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 12.dp)) {
                        Text("📖 Xem sổ quỹ", fontSize = 12.sp, color = pillText, fontWeight = FontWeight.SemiBold)
                    }
                }

                Surface(
                    onClick = {
                        onNavigateTab(1)
                        onSwitchPeopleSubTab(1)
                    },
                    color = pillBg,
                    shape = RoundedCornerShape(50),
                    border = BorderStroke(1.dp, cardBorder),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .semantics { contentDescription = "Chuyển sang màn hình Gọi nhân viên KTV" }
                        .testTag("pill_action_call_ktv")
                ) {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 12.dp)) {
                        Text("👥 Gọi KTV", fontSize = 12.sp, color = pillText, fontWeight = FontWeight.SemiBold)
                    }
                }

                Surface(
                    onClick = { onNavigateTab(4) },
                    color = pillBg,
                    shape = RoundedCornerShape(50),
                    border = BorderStroke(1.dp, cardBorder),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .semantics { contentDescription = "Chuyển sang màn hình Xem báo cáo doanh thu" }
                        .testTag("pill_action_view_reports")
                ) {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 12.dp)) {
                        Text("📊 Xem báo cáo", fontSize = 12.sp, color = pillText, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }
    }
}

// =========================================================================
// HỘP THOẠI CẤU HÌNH GEMINI API KEY (R3 UI)
// =========================================================================
@Composable
fun AiKeyConfigDialog(
    store: SpaStore,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    if (!store.currentUser.isAdmin()) {
        LaunchedEffect(Unit) {
            Toast.makeText(context, "Chỉ Chủ Spa (Admin) mới có quyền cấu hình API Key!", Toast.LENGTH_SHORT).show()
            onDismiss()
        }
        return
    }
    val scope = rememberCoroutineScope()
    val clipboardManager = androidx.compose.ui.platform.LocalClipboardManager.current
    var keyInput by rememberSaveable { mutableStateOf(store.layGeminiApiKey()) }
    var showKey by rememberSaveable { mutableStateOf(false) }
    var isTesting by remember { mutableStateOf(false) }
    var testResult by remember { mutableStateOf<Pair<Boolean, String>?>(null) }
    val isConnected = store.isGeminiConnected || store.layGeminiApiKey().isNotBlank()

    val accessible = isAccessibleContrastTheme()
    val dialogBg = if (accessible) MaterialTheme.colorScheme.surface else Color(0xFF1E1F20)
    val dialogBorder = if (accessible) MaterialTheme.colorScheme.outline else SpaChampagne.copy(alpha = 0.6f)
    val dialogAccent = if (accessible) MaterialTheme.colorScheme.primary else SpaChampagne
    val dialogText = if (accessible) MaterialTheme.colorScheme.onSurface else Color.White
    val dialogSubText = if (accessible) MaterialTheme.colorScheme.onSurfaceVariant else Color(0xFFC4C7C5)

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = dialogBg,
            border = BorderStroke(1.dp, dialogBorder),
            modifier = Modifier
                .fillMaxWidth(0.94f)
                .padding(vertical = 16.dp)
                .semantics(mergeDescendants = true) {
                    contentDescription = "Hộp thoại Cài Đặt Gemini API Key"
                }
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // 1. Tiêu đề hộp thoại
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Surface(
                            color = if (accessible) MaterialTheme.colorScheme.primaryContainer else SpaRosewoodDark,
                            shape = CircleShape,
                            border = BorderStroke(1.dp, dialogAccent.copy(alpha = 0.7f)),
                            modifier = Modifier.size(40.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    Icons.Default.Key,
                                    contentDescription = null,
                                    tint = dialogAccent,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                        Column {
                            Text(
                                "Cài Đặt Gemini API Key",
                                fontWeight = FontWeight.Bold,
                                fontSize = 17.sp,
                                color = dialogText
                            )
                            Text(
                                "Kết nối AI Google Gemini (gemini-2.5-flash)",
                                fontSize = 11.sp,
                                color = dialogSubText
                            )
                        }
                    }
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .size(48.dp)
                            .semantics { contentDescription = "Đóng hộp thoại cài đặt API key" }
                            .testTag("btn_close_key_config_dialog")
                    ) {
                        Icon(Icons.Default.Close, contentDescription = null, tint = dialogText)
                    }
                }

                // 2. Huy hiệu trạng thái hiện tại
                Surface(
                    color = if (accessible) {
                        if (isConnected) MaterialTheme.colorScheme.tertiaryContainer else MaterialTheme.colorScheme.surfaceVariant
                    } else {
                        if (isConnected) Color(0xFF1B3B24) else Color(0xFF282A2C)
                    },
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(
                        1.dp,
                        if (accessible) {
                            if (isConnected) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.outline
                        } else {
                            if (isConnected) Color(0xFF81C995).copy(alpha = 0.6f) else Color(0xFF444746)
                        }
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .semantics(mergeDescendants = true) {
                            contentDescription = if (isConnected) "Trạng thái: Trực tuyến. Đã có khóa Gemini AI." else "Trạng thái: Ngoại tuyến. Đang đọc dữ liệu tiệm 100%."
                        }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = if (isConnected) "✨" else "🟢",
                            fontSize = 14.sp
                        )
                        Text(
                            text = if (isConnected) {
                                val current = store.layGeminiApiKey()
                                val masked = if (current.length > 10) "${current.take(6)}...${current.takeLast(4)}" else current
                                "Trực tuyến: Đã kết nối Gemini API ($masked)"
                            } else {
                                "Ngoại tuyến: Sẵn sàng đọc dữ liệu tiệm 100% không cần key"
                            },
                            color = if (accessible) {
                                if (isConnected) MaterialTheme.colorScheme.onTertiaryContainer else MaterialTheme.colorScheme.onSurfaceVariant
                            } else {
                                if (isConnected) Color(0xFF81C995) else Color(0xFFE3E3E3)
                            },
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }

                // 3. Ô nhập liệu API Key
                OutlinedTextField(
                    value = keyInput,
                    onValueChange = {
                        keyInput = it
                        testResult = null
                    },
                    label = { Text("Gemini API Key (AIzaSy... hoặc AQ....)") },
                    singleLine = true,
                    visualTransformation = if (showKey) VisualTransformation.None else PasswordVisualTransformation(),
                    trailingIcon = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            if (keyInput.isNotEmpty()) {
                                IconButton(
                                    onClick = { keyInput = "" },
                                    modifier = Modifier.semantics { contentDescription = "Xóa nội dung ô nhập key" }
                                ) {
                                    Icon(Icons.Default.Clear, contentDescription = null, tint = dialogSubText)
                                }
                            }
                            IconButton(
                                onClick = { showKey = !showKey },
                                modifier = Modifier.semantics { contentDescription = if (showKey) "Ẩn mã khóa" else "Hiện mã khóa" }
                            ) {
                                Icon(
                                    if (showKey) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                    contentDescription = null,
                                    tint = dialogAccent
                                )
                            }
                        }
                    },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = dialogText,
                        unfocusedTextColor = dialogText,
                        focusedBorderColor = dialogAccent,
                        unfocusedBorderColor = if (accessible) MaterialTheme.colorScheme.outline else Color(0xFF555555),
                        focusedLabelColor = dialogAccent,
                        unfocusedLabelColor = dialogSubText
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("tf_gemini_api_key")
                )

                // 4. Hàng nút thao tác nhanh: Dán & Xóa
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            val clip = clipboardManager.getText()?.text.orEmpty().trim()
                            if (clip.isNotBlank()) {
                                keyInput = clip
                                Toast.makeText(context, "Đã dán key từ bộ nhớ tạm!", Toast.LENGTH_SHORT).show()
                            } else {
                                Toast.makeText(context, "Bộ nhớ tạm không có văn bản", Toast.LENGTH_SHORT).show()
                            }
                        },
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, if (accessible) MaterialTheme.colorScheme.outline else Color(0xFF555555)),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("btn_paste_gemini_key")
                    ) {
                        Icon(Icons.Default.ContentPaste, contentDescription = null, modifier = Modifier.size(16.dp), tint = dialogAccent)
                        Spacer(Modifier.width(6.dp))
                        Text("Dán từ bộ nhớ", fontSize = 12.sp, color = dialogText, textAlign = TextAlign.Center)
                    }

                    OutlinedButton(
                        onClick = { keyInput = "" },
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, if (accessible) MaterialTheme.colorScheme.outline else Color(0xFF555555)),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("btn_clear_text_key")
                    ) {
                        Icon(Icons.Default.Clear, contentDescription = null, modifier = Modifier.size(16.dp), tint = if (accessible) MaterialTheme.colorScheme.error else Color(0xFFFF8A80))
                        Spacer(Modifier.width(6.dp))
                        Text("Làm trống ô", fontSize = 12.sp, color = dialogText, textAlign = TextAlign.Center)
                    }
                }

                // 5. Nút Test kết nối AI
                Button(
                    onClick = {
                        val toTest = keyInput.trim()
                        if (toTest.isBlank()) {
                            testResult = Pair(false, "Vui lòng nhập hoặc dán mã API Key trước khi test.")
                            return@Button
                        }
                        isTesting = true
                        testResult = null
                        scope.launch {
                            val res = store.kiemTraGeminiApiKey(toTest)
                            isTesting = false
                            testResult = res
                        }
                    },
                    enabled = !isTesting,
                    colors = if (accessible) spaPrimaryButtonColors() else ButtonDefaults.buttonColors(containerColor = Color(0xFF00668B), contentColor = Color.White),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("btn_test_gemini_key")
                ) {
                    val btnOnColor = if (accessible) MaterialTheme.colorScheme.onPrimary else Color.White
                    if (isTesting) {
                        CircularProgressIndicator(modifier = Modifier.size(18.dp), color = btnOnColor, strokeWidth = 2.dp)
                        Spacer(Modifier.width(8.dp))
                        Text("Đang kiểm tra kết nối với Google AI...", fontSize = 13.sp, color = btnOnColor, textAlign = TextAlign.Center)
                    } else {
                        Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp), tint = if (accessible) btnOnColor else Color(0xFFA8C7FA))
                        Spacer(Modifier.width(8.dp))
                        Text("⚡ Test Kết Nối AI (200 OK)", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = btnOnColor, textAlign = TextAlign.Center)
                    }
                }

                // Kết quả test nếu có
                testResult?.let { (success, msg) ->
                    Surface(
                        color = if (accessible) {
                            if (success) MaterialTheme.colorScheme.tertiaryContainer else MaterialTheme.colorScheme.errorContainer
                        } else {
                            if (success) Color(0xFF1B3B24) else Color(0xFF3E1B1B)
                        },
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(
                            1.dp,
                            if (accessible) {
                                if (success) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.error
                            } else {
                                if (success) Color(0xFF81C995) else Color(0xFFFF8A80)
                            }
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .semantics(mergeDescendants = true) {
                                contentDescription = if (success) "Kiểm tra thành công: $msg" else "Kiểm tra thất bại: $msg"
                            }
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            val resTextColor = if (accessible) {
                                if (success) MaterialTheme.colorScheme.onTertiaryContainer else MaterialTheme.colorScheme.onErrorContainer
                            } else {
                                if (success) Color(0xFF81C995) else Color(0xFFFF8A80)
                            }
                            Icon(
                                if (success) Icons.Default.CheckCircle else Icons.Default.Close,
                                contentDescription = null,
                                tint = resTextColor,
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = msg,
                                color = resTextColor,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }

                // 6. Cặp nút Lưu khóa & Gỡ khóa
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = {
                            val clean = keyInput.trim()
                            if (clean.isBlank()) {
                                Toast.makeText(context, "Vui lòng nhập API Key để lưu!", Toast.LENGTH_SHORT).show()
                                return@Button
                            }
                            store.luuGeminiApiKey(clean)
                            Toast.makeText(context, "Đã lưu Gemini API Key thành công!", Toast.LENGTH_SHORT).show()
                            onDismiss()
                        },
                        colors = spaDarkButtonColors(),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .weight(1.3f)
                            .heightIn(min = 48.dp)
                            .testTag("btn_save_gemini_key")
                    ) {
                        val saveOnColor = if (accessible) MaterialTheme.colorScheme.onPrimary else Color.White
                        Icon(Icons.Default.Check, contentDescription = null, tint = if (accessible) saveOnColor else SpaChampagne, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("💾 Lưu Khóa Vào Máy", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = saveOnColor, textAlign = TextAlign.Center)
                    }

                    val clearColor = if (accessible) MaterialTheme.colorScheme.error else Color(0xFFFF8A80)
                    OutlinedButton(
                        onClick = {
                            store.xoaGeminiApiKey()
                            keyInput = ""
                            testResult = null
                            Toast.makeText(context, "Đã gỡ khóa cá nhân, chuyển sang dùng ngoại tuyến 100%!", Toast.LENGTH_SHORT).show()
                        },
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = clearColor),
                        border = BorderStroke(1.dp, clearColor.copy(alpha = 0.7f)),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("btn_clear_gemini_key")
                    ) {
                        Text("✕ Gỡ Khóa", fontWeight = FontWeight.SemiBold, fontSize = 12.sp, color = clearColor, textAlign = TextAlign.Center)
                    }
                }

                // 7. Khung hướng dẫn 3 bước tiếng Việt + Nút mở Google AI Studio
                Card(
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = if (accessible) MaterialTheme.colorScheme.surfaceVariant else Color(0xFF282A2C)),
                    border = BorderStroke(1.dp, dialogBorder),
                    modifier = Modifier
                        .fillMaxWidth()
                        .semantics(mergeDescendants = true) {
                            contentDescription = "Hướng dẫn 3 bước lấy Gemini API Key miễn phí. Bước 1: Mở Google AI Studio. Bước 2: Bấm Create API Key. Bước 3: Dán mã vào ứng dụng."
                        }
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            "💡 Hướng Dẫn 3 Bước Lấy Key Miễn Phí (1 Phút)",
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = dialogAccent
                        )
                        Text(
                            "• Bước 1: Mở Google AI Studio bằng tài khoản Google bất kỳ.\n" +
                            "• Bước 2: Bấm nút \"Create API key\" (Miễn phí 100%, không yêu cầu thẻ tín dụng).\n" +
                            "• Bước 3: Sao chép chuỗi mã (bắt đầu bằng AIzaSy... hoặc AQ....) và dán vào ô trên, sau đó bấm \"Lưu Khóa Vào Máy\".",
                            fontSize = 12.sp,
                            lineHeight = 18.sp,
                            color = if (accessible) MaterialTheme.colorScheme.onSurfaceVariant else Color(0xFFE3E3E3)
                        )
                        Button(
                            onClick = {
                                runCatching {
                                    val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://aistudio.google.com/app/apikey"))
                                    intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                    context.startActivity(intent)
                                }.onFailure {
                                    Toast.makeText(context, "Không thể mở trình duyệt: ${it.message}", Toast.LENGTH_SHORT).show()
                                }
                            },
                            colors = if (accessible) spaSecondaryButtonColors() else ButtonDefaults.buttonColors(containerColor = SpaChampagne.copy(alpha = 0.25f), contentColor = Color.White),
                            border = BorderStroke(1.dp, dialogAccent),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .testTag("btn_open_google_ai_studio")
                        ) {
                            val studioOnColor = if (accessible) MaterialTheme.colorScheme.onSecondary else Color.White
                            Icon(Icons.Default.Share, contentDescription = null, tint = if (accessible) studioOnColor else SpaChampagne, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(8.dp))
                            Text(
                                "🌐 Mở Google AI Studio để lấy Key Miễn Phí",
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp,
                                color = studioOnColor,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            }
        }
    }
}

// =========================================================================
// DIALOG TRỢ LÝ AI "GEHIHI" — ĐIỀU KHIỂN APP TOÀN QUYỀN (CHỈ DÀNH CHO ADMIN)
// Có cơ chế Xác nhận lại trước khi Thêm/Xóa & Bộ nhớ Vĩnh viễn không bao giờ quên
// =========================================================================
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AdminAiAssistantBotDialog(
    store: SpaStore,
    onNavigateTab: (Int) -> Unit,
    onSwitchTicketSubTab: (Int) -> Unit,
    onSwitchPeopleSubTab: (Int) -> Unit,
    onInspectStaffPayroll: (String) -> Unit,
    onDismiss: () -> Unit,
    onOpenAiKeyConfig: (() -> Unit)? = null
) {
    val context = LocalContext.current
    if (!store.currentUser.isAdmin()) {
        LaunchedEffect(Unit) {
            onDismiss()
        }
        return
    }
    val view = LocalView.current
    val clipboardManager = LocalClipboardManager.current
    val scope = rememberCoroutineScope()
    var inputPrompt by remember { mutableStateOf("") }
    var showQuickSuggestions by rememberSaveable { mutableStateOf(true) }
    var showAttachmentMenu by remember { mutableStateOf(false) }
    var attachedBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var attachedFileName by remember { mutableStateOf("") }
    var attachedFileContent by remember { mutableStateOf("") }
    var isFullscreen by rememberSaveable { mutableStateOf(false) }
    var showKeyConfigInBot by remember { mutableStateOf(false) }
    var showClearConfirmDialog by remember { mutableStateOf(false) }
    val chatScrollState = rememberScrollState()
    val pendingConfirm = store.pendingAiConfirmation

    var tts by remember { mutableStateOf<TextToSpeech?>(null) }
    DisposableEffect(context) {
        var ttsInstance: TextToSpeech? = null
        ttsInstance = TextToSpeech(context) { status ->
            if (status == TextToSpeech.SUCCESS) {
                ttsInstance?.language = Locale("vi", "VN")
            }
        }
        tts = ttsInstance
        onDispose {
            ttsInstance?.stop()
            ttsInstance?.shutdown()
        }
    }

    val pickPhotoLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            runCatching {
                context.contentResolver.openInputStream(uri)?.use { stream ->
                    BitmapFactory.decodeStream(stream)
                }
            }.onSuccess { bmp ->
                if (bmp != null) {
                    attachedBitmap = bmp
                    showAttachmentMenu = false
                    Toast.makeText(context, "Đã đính kèm ảnh cho gehihi", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    val pickFileLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            runCatching {
                val text = context.contentResolver.openInputStream(uri)?.bufferedReader(Charsets.UTF_8)?.use { it.readText() }.orEmpty()
                val name = uri.lastPathSegment?.substringAfterLast("/") ?: "backup_data.json"
                name to text
            }.onSuccess { (name, text) ->
                if (text.isNotBlank()) {
                    attachedFileName = name
                    attachedFileContent = text
                    showAttachmentMenu = false
                    Toast.makeText(context, "Đã đính kèm file: $name", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    val density = LocalDensity.current
    val imeBottomPx = WindowInsets.ime.getBottom(density)
    val isKeyboardOpen = imeBottomPx > 0

    BackHandler(onBack = onDismiss)

    LaunchedEffect(store.aiMessages.size, pendingConfirm?.id, chatScrollState.maxValue, imeBottomPx) {
        chatScrollState.animateScrollTo(chatScrollState.maxValue)
    }

    val currentUser = store.currentUser
    val isAdmin = currentUser.isAdmin()

    val quickCommands = listOf(
        "Chuyển hướng tới mục nhân viên",
        "Mai là thứ mấy?",
        "Báo cáo doanh thu hôm nay",
        "Sửa mail admin",
        "Sửa dịch vụ Chườm đá nóng giá 80k hoa hồng 30k",
        "Hoàn thành tất cả vé đang làm",
        "Chốt tất cả vé đang chờ",
        "Bảng lương hoa hồng KTV tháng này"
    )

    val handleActionAutoClose: (String) -> Unit = { summary ->
        Toast.makeText(
            context,
            "✅ $summary (Đã chuyển tới màn hình vừa cập nhật)",
            Toast.LENGTH_LONG
        ).show()
        onDismiss()
    }

    val accessible = isAccessibleContrastTheme()
    val isLargeFont = LocalDensity.current.fontScale >= 1.35f
    val geminiBg = if (accessible) MaterialTheme.colorScheme.background else Color(0xFF131314)
    val geminiComposerBg = if (accessible) MaterialTheme.colorScheme.surface else Color(0xFF1E1F20)
    val geminiChipBg = if (accessible) MaterialTheme.colorScheme.surfaceVariant else Color(0xFF282A2C)
    val geminiBorder = if (accessible) MaterialTheme.colorScheme.outline else Color(0xFF333537)
    val geminiChipBorder = if (accessible) MaterialTheme.colorScheme.outline else Color(0xFF444746)
    val geminiTextPrimary = if (accessible) MaterialTheme.colorScheme.onSurface else Color(0xFFE3E3E3)
    val geminiTextSecondary = if (accessible) MaterialTheme.colorScheme.onSurfaceVariant else Color(0xFFC4C7C5)
    val geminiAccentBlue = if (accessible) MaterialTheme.colorScheme.primary else Color(0xFFA8C7FA)
    val geminiAccentPurple = if (accessible) MaterialTheme.colorScheme.secondary else Color(0xFFD0BCFF)

    if (showKeyConfigInBot && store.currentUser.isAdmin()) {
        AiKeyConfigDialog(
            store = store,
            onDismiss = { showKeyConfigInBot = false }
        )
    }

    if (showClearConfirmDialog) {
        AlertDialog(
            onDismissRequest = { showClearConfirmDialog = false },
            title = { Text("Bắt đầu đoạn chat mới?", fontWeight = FontWeight.Bold) },
            text = { Text("Đoạn chat hiện tại của bạn sẽ được làm mới. Bộ nhớ sự kiện và dữ liệu của cơ sở vẫn được bảo toàn an toàn tuyệt đối.") },
            confirmButton = {
                Button(
                    onClick = {
                        store.xoaLichSuTroChuyenGehihi()
                        showClearConfirmDialog = false
                        Toast.makeText(context, "Đã bắt đầu đoạn chat mới cho tài khoản của bạn!", Toast.LENGTH_SHORT).show()
                    },
                    colors = spaDangerButtonColors(),
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Text("Bắt đầu chat mới")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showClearConfirmDialog = false },
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Text("Hủy")
                }
            }
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = if (isFullscreen) 1f else 0.55f))
            .imePadding(),
        contentAlignment = Alignment.BottomCenter
    ) {
        Surface(
            color = geminiBg,
            shape = if (isFullscreen) RoundedCornerShape(0.dp) else RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp),
            modifier = if (isFullscreen) {
                Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .navigationBarsPadding()
            } else {
                Modifier
                    .fillMaxWidth()
                    .fillMaxHeight(0.92f)
                    .statusBarsPadding()
                    .navigationBarsPadding()
            }
        ) {
            Column(
                modifier = Modifier.fillMaxSize()
            ) {
                // 1. HEADER BAR CHUẨN ROSEWOOD/CHAMPAGNE (R2)
                Surface(
                    color = if (accessible) MaterialTheme.colorScheme.surface else SpaRosewoodDark,
                    modifier = Modifier.fillMaxWidth(),
                    border = BorderStroke(1.dp, if (accessible) MaterialTheme.colorScheme.outline else SpaChampagne.copy(alpha = 0.4f))
                ) {
                    val botHeaderTitleColor = if (accessible) MaterialTheme.colorScheme.onSurface else Color.White
                    val botHeaderAccent = if (accessible) MaterialTheme.colorScheme.primary else SpaChampagne
                    val botHeaderTitle: @Composable (Modifier) -> Unit = { titleMod ->
                        FlowRow(
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = titleMod.semantics { heading() }
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    Icons.Default.AutoAwesome,
                                    contentDescription = null,
                                    tint = botHeaderAccent,
                                    modifier = Modifier.size(20.dp)
                                )
                                Text(
                                    text = "gehihi",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 18.sp,
                                    color = botHeaderTitleColor
                                )
                            }
                            Surface(
                                color = if (accessible) MaterialTheme.colorScheme.surfaceVariant else Color.White.copy(alpha = 0.15f),
                                shape = RoundedCornerShape(50),
                                border = BorderStroke(1.dp, if (accessible) MaterialTheme.colorScheme.outline else SpaChampagne.copy(alpha = 0.6f))
                            ) {
                                Text(
                                    text = "Chủ Spa • ${store.aiLongTermMemories.size} nhớ",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = if (accessible) MaterialTheme.colorScheme.onSurface else SpaChampagne,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }
                    val botHeaderActions: @Composable () -> Unit = {
                        if (store.currentUser.isAdmin()) {
                            IconButton(
                                onClick = {
                                    if (onOpenAiKeyConfig != null) {
                                        onOpenAiKeyConfig()
                                    } else {
                                        showKeyConfigInBot = true
                                    }
                                },
                                modifier = Modifier
                                    .size(48.dp)
                                    .semantics { contentDescription = "Cài đặt khóa Gemini API Key" }
                                    .testTag("btn_gehihi_key_settings")
                            ) {
                                Icon(
                                    Icons.Default.Key,
                                    contentDescription = null,
                                    tint = botHeaderAccent,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }

                        IconButton(
                            onClick = { isFullscreen = !isFullscreen },
                            modifier = Modifier
                                .size(48.dp)
                                .semantics { contentDescription = if (isFullscreen) "Thu gọn cửa sổ trợ lý" else "Mở rộng toàn màn hình trợ lý" }
                                .testTag("btn_toggle_fullscreen")
                        ) {
                            Icon(
                                if (isFullscreen) Icons.Default.FullscreenExit else Icons.Default.Fullscreen,
                                contentDescription = null,
                                tint = botHeaderTitleColor,
                                modifier = Modifier.size(20.dp)
                            )
                        }

                        IconButton(
                            onClick = { showClearConfirmDialog = true },
                            modifier = Modifier
                                .size(48.dp)
                                .semantics { contentDescription = "Bắt đầu đoạn chat mới, làm sạch lịch sử hội thoại hiện tại" }
                                .testTag("btn_clear_chat_history")
                        ) {
                            Icon(
                                Icons.Default.DeleteSweep,
                                contentDescription = null,
                                tint = if (accessible) MaterialTheme.colorScheme.error else Color(0xFFFF8A80),
                                modifier = Modifier.size(20.dp)
                            )
                        }

                        TextButton(
                            onClick = { showQuickSuggestions = !showQuickSuggestions },
                            contentPadding = PaddingValues(horizontal = 6.dp, vertical = 2.dp),
                            modifier = Modifier.heightIn(min = 48.dp)
                        ) {
                            Text(
                                text = if (showQuickSuggestions) "Ẩn gợi ý" else "Gợi ý",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = geminiTextSecondary
                            )
                        }

                        IconButton(
                            onClick = onDismiss,
                            modifier = Modifier
                                .size(48.dp)
                                .semantics { contentDescription = "Đóng cửa sổ trợ lý AI gehihi" }
                                .testTag("btn_close_gehihi_dialog")
                        ) {
                            Icon(
                                Icons.Default.Close,
                                contentDescription = null,
                                tint = botHeaderTitleColor,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 8.dp)
                    ) {
                        if (isLargeFont) {
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                botHeaderTitle(Modifier.fillMaxWidth())
                                FlowRow(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(2.dp),
                                    verticalArrangement = Arrangement.Center
                                ) {
                                    botHeaderActions()
                                }
                            }
                        } else {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                botHeaderTitle(Modifier.weight(1f))
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    botHeaderActions()
                                }
                            }
                        }

                        // Dynamic Connection Status Badge
                        Spacer(Modifier.height(4.dp))
                        val isGeminiReady = store.isGeminiConnected || store.layGeminiApiKey().isNotBlank()
                        Surface(
                            color = if (accessible) {
                                if (isGeminiReady) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.tertiaryContainer
                            } else {
                                if (isGeminiReady) Color(0xFF3E3215) else Color(0xFF1B3B24)
                            },
                            shape = RoundedCornerShape(6.dp),
                            border = BorderStroke(
                                1.dp,
                                if (accessible) {
                                    if (isGeminiReady) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.tertiary
                                } else {
                                    if (isGeminiReady) SpaChampagne.copy(alpha = 0.7f) else Color(0xFF81C995).copy(alpha = 0.6f)
                                }
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .semantics(mergeDescendants = true) {
                                    contentDescription = if (isGeminiReady) "Trạng thái: Trực tuyến. Gemini AI kết nối." else "Trạng thái: Ngoại tuyến. Sẵn sàng đọc dữ liệu tiệm 100%."
                                }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = if (isGeminiReady) "✨ Trực tuyến: Gemini AI kết nối" else "🟢 Ngoại tuyến: Sẵn sàng đọc dữ liệu tiệm 100%",
                                    color = if (accessible) {
                                        if (isGeminiReady) MaterialTheme.colorScheme.onSecondaryContainer else MaterialTheme.colorScheme.onTertiaryContainer
                                    } else {
                                        if (isGeminiReady) SpaChampagne else Color(0xFF81C995)
                                    },
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 2,
                                    softWrap = true,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }

            // 2. GỢI Ý NHANH (TỰ ẨN KHI BẬT BÀN PHÍM HOẶC ĐANG GÕ CHỮ ĐỂ NHƯỜNG CHỖ CHO NỘI DUNG CHAT)
            if (showQuickSuggestions && !isKeyboardOpen && inputPrompt.isEmpty()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = 14.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    quickCommands.forEach { cmd ->
                        Surface(
                            onClick = {
                                scope.launch {
                                    store.guiYeuCauAiBot(
                                        userPrompt = cmd,
                                        onNavigateTab = onNavigateTab,
                                        onSwitchTicketSubTab = onSwitchTicketSubTab,
                                        onSwitchPeopleSubTab = onSwitchPeopleSubTab,
                                        onInspectStaffPayroll = onInspectStaffPayroll,
                                        onCloseDialogOnAction = handleActionAutoClose
                                    )
                                }
                            },
                            color = geminiComposerBg,
                            shape = RoundedCornerShape(18.dp),
                            border = BorderStroke(1.dp, geminiBorder),
                            modifier = Modifier.semantics {
                                contentDescription = "Chạy nhanh với gehihi: $cmd"
                            }
                        ) {
                            Text(
                                text = cmd,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium,
                                color = geminiTextPrimary,
                                maxLines = 2,
                                softWrap = true,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                            )
                        }
                    }
                }
            }

            // 3. LUỒNG TRÒ CHUYỆN TRẢI RỘNG TRÊN NỀN TỐI (GIỐNG HỆT ẢNH MẪU)
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(chatScrollState)
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                store.aiMessages.takeLast(100).forEach { msg ->
                    val isUser = msg.isUser
                    val displayMsgText = msg.text.replace("**", "")
                    if (isUser) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End
                        ) {
                            Surface(
                                color = geminiChipBg,
                                shape = RoundedCornerShape(
                                    topStart = 20.dp,
                                    topEnd = 20.dp,
                                    bottomStart = 20.dp,
                                    bottomEnd = 6.dp
                                ),
                                border = BorderStroke(1.dp, geminiBorder),
                                modifier = Modifier
                                    .fillMaxWidth(0.85f)
                                    .semantics(mergeDescendants = true) {
                                        liveRegion = LiveRegionMode.Polite
                                        contentDescription = "Chủ Spa: $displayMsgText"
                                    }
                            ) {
                                Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
                                    Text(
                                        text = displayMsgText,
                                        fontSize = 15.sp,
                                        lineHeight = 22.sp,
                                        color = geminiTextPrimary
                                    )
                                    if (msg.thoiGian.isNotBlank()) {
                                        Spacer(modifier = Modifier.height(3.dp))
                                        Text(
                                            text = msg.thoiGian,
                                            fontSize = 10.sp,
                                            color = geminiTextSecondary.copy(alpha = 0.7f),
                                            modifier = Modifier.align(Alignment.End)
                                        )
                                    }
                                }
                            }
                        }
                    } else {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .semantics(mergeDescendants = true) {
                                    liveRegion = LiveRegionMode.Polite
                                    contentDescription = "gehihi: $displayMsgText" +
                                        (if (msg.actionNote.isNotBlank()) ". Trạng thái: ${msg.actionNote}" else "")
                                },
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        Icons.Default.AutoAwesome,
                                        contentDescription = null,
                                        tint = geminiAccentBlue,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Surface(
                                        color = geminiChipBg,
                                        shape = RoundedCornerShape(6.dp)
                                    ) {
                                        Text(
                                            text = "gehihi",
                                            fontWeight = FontWeight.SemiBold,
                                            fontSize = 12.sp,
                                            color = geminiTextPrimary,
                                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                                if (msg.thoiGian.isNotBlank()) {
                                    Text(
                                        text = msg.thoiGian,
                                        fontSize = 10.sp,
                                        color = geminiTextSecondary.copy(alpha = 0.65f)
                                    )
                                }
                            }

                            val kpiData = extractReportKpi(displayMsgText)

                            Text(
                                text = displayMsgText,
                                fontSize = 15.sp,
                                lineHeight = 23.sp,
                                color = geminiTextPrimary
                            )

                            // THẺ BÁO CÁO KẾT QUẢ GIÀU THÔNG TIN (RICH REPORT CARD)
                            if (kpiData != null) {
                                RichReportCardComposable(
                                    kpi = kpiData,
                                    onNavigateTab = onNavigateTab,
                                    onSwitchPeopleSubTab = onSwitchPeopleSubTab
                                )
                            }

                            if (msg.actionNote.isNotBlank()) {
                                Surface(
                                    color = geminiComposerBg,
                                    shape = RoundedCornerShape(12.dp),
                                    border = BorderStroke(1.dp, geminiBorder),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 12.dp, vertical = 7.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "✓ ${msg.actionNote}",
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Medium,
                                            color = geminiAccentBlue,
                                            modifier = Modifier.weight(1f)
                                        )
                                        TextButton(
                                            onClick = onDismiss,
                                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp),
                                            modifier = Modifier.heightIn(min = 48.dp)
                                        ) {
                                            Text(
                                                "Xem màn hình >",
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = geminiAccentPurple
                                            )
                                        }
                                    }
                                }
                            }

                            // TIỆN ÍCH ĐIỀU KHIỂN: [📋 Sao chép] & [🔊 Đọc to] & [🔑 Mở Cài Đặt Key]
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(top = 2.dp)
                            ) {
                                Surface(
                                    onClick = {
                                        clipboardManager.setText(AnnotatedString(displayMsgText))
                                        Toast.makeText(context, "Đã sao chép câu trả lời của gehihi!", Toast.LENGTH_SHORT).show()
                                    },
                                    color = geminiComposerBg,
                                    shape = RoundedCornerShape(8.dp),
                                    border = BorderStroke(1.dp, geminiBorder),
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .semantics { contentDescription = "Sao chép câu trả lời vào bộ nhớ tạm" }
                                        .testTag("btn_copy_response")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(Icons.Default.ContentCopy, contentDescription = null, tint = geminiTextSecondary, modifier = Modifier.size(14.dp))
                                        Text("Sao chép", fontSize = 11.sp, color = geminiTextSecondary)
                                    }
                                }

                                Surface(
                                    onClick = {
                                        tts?.speak(displayMsgText, TextToSpeech.QUEUE_FLUSH, null, "gehihi_tts_${msg.id}")
                                        view.announceForAccessibility(displayMsgText)
                                    },
                                    color = geminiComposerBg,
                                    shape = RoundedCornerShape(8.dp),
                                    border = BorderStroke(1.dp, geminiBorder),
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .semantics { contentDescription = "Đọc câu trả lời bằng giọng nói" }
                                        .testTag("btn_speak_response")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(Icons.Default.VolumeUp, contentDescription = null, tint = geminiTextSecondary, modifier = Modifier.size(14.dp))
                                        Text("Đọc to", fontSize = 11.sp, color = geminiTextSecondary)
                                    }
                                }

                                if (store.currentUser.isAdmin() && (displayMsgText.contains("Cài Đặt Gemini API Key", ignoreCase = true) ||
                                    msg.actionNote.contains("Gemini API Key", ignoreCase = true))) {
                                    Surface(
                                        onClick = {
                                            if (onOpenAiKeyConfig != null) {
                                                onOpenAiKeyConfig()
                                            } else {
                                                showKeyConfigInBot = true
                                            }
                                        },
                                        color = if (accessible) MaterialTheme.colorScheme.primaryContainer else SpaRosewoodDark,
                                        shape = RoundedCornerShape(8.dp),
                                        border = BorderStroke(1.dp, if (accessible) MaterialTheme.colorScheme.primary else SpaChampagne.copy(alpha = 0.7f)),
                                        modifier = Modifier
                                            .heightIn(min = 48.dp)
                                            .semantics { contentDescription = "Mở hộp thoại Cài đặt Gemini API Key" }
                                            .testTag("btn_open_key_from_chat")
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Icon(Icons.Default.Key, contentDescription = null, tint = if (accessible) MaterialTheme.colorScheme.onPrimaryContainer else SpaChampagne, modifier = Modifier.size(14.dp))
                                            Text("Mở Cài Đặt Key", fontSize = 11.sp, color = if (accessible) MaterialTheme.colorScheme.onPrimaryContainer else Color.White, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                if (store.aiIsLoading) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .padding(8.dp)
                            .semantics {
                                liveRegion = LiveRegionMode.Polite
                                contentDescription = "gehihi đang trả lời"
                            }
                    ) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            strokeWidth = 2.dp,
                            color = geminiAccentBlue
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            "gehihi đang xử lý...",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium,
                            color = geminiTextSecondary
                        )
                    }
                }
            }

            // 4. HỘP XÁC NHẬN AN TOÀN KHI ADMIN RA LỆNH THÊM, SỬA HOẶC XÓA (GHIM NGAY TRÊN Ô NHẬP)
            if (pendingConfirm != null) {
                val accentColor = when (pendingConfirm.loai) {
                    LoaiLenhChoXacNhan.XOA -> if (accessible) MaterialTheme.colorScheme.error else Color(0xFFFF8A80)
                    LoaiLenhChoXacNhan.SUA -> geminiAccentBlue
                    LoaiLenhChoXacNhan.THEM -> if (accessible) MaterialTheme.colorScheme.tertiary else Color(0xFF81C995)
                }
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = geminiComposerBg
                    ),
                    border = BorderStroke(1.5.dp, accentColor),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 4.dp)
                        .semantics(mergeDescendants = true) {
                            liveRegion = LiveRegionMode.Polite
                            contentDescription = "Yêu cầu xác nhận lệnh ${pendingConfirm.loai.tenHienThi}: ${pendingConfirm.tieuDeTomTat}. ${pendingConfirm.chiTietXacNhan}. Vui lòng chạm Xác nhận thực hiện hoặc Hủy lệnh."
                        }
                        .testTag("card_gehihi_pending_confirm")
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Surface(
                                color = accentColor.copy(alpha = 0.2f),
                                shape = RoundedCornerShape(6.dp)
                            ) {
                                Text(
                                    text = "XÁC NHẬN ${pendingConfirm.loai.tenHienThi}",
                                    color = accentColor,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 11.sp,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                            Text(
                                text = pendingConfirm.tieuDeTomTat,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                color = geminiTextPrimary,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Text(
                            text = pendingConfirm.chiTietXacNhan,
                            fontSize = 13.sp,
                            color = geminiTextSecondary
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = {
                                    store.xacNhanThucThiLenhGehihi(
                                        onNavigateTab = onNavigateTab,
                                        onSwitchTicketSubTab = onSwitchTicketSubTab,
                                        onSwitchPeopleSubTab = onSwitchPeopleSubTab,
                                        onInspectStaffPayroll = onInspectStaffPayroll,
                                        onCloseDialogOnAction = handleActionAutoClose
                                    )
                                },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = accentColor,
                                    contentColor = if (accessible) MaterialTheme.colorScheme.background else Color(0xFF131314)
                                ),
                                shape = RoundedCornerShape(50),
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .semantics {
                                        contentDescription = "Xác nhận thực hiện lệnh ${pendingConfirm.tieuDeTomTat} và chuyển tới màn hình vừa sửa"
                                    }
                                    .testTag("btn_confirm_gehihi_action")
                            ) {
                                Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Xác nhận & Xem ngay", fontWeight = FontWeight.ExtraBold, fontSize = 13.sp, textAlign = TextAlign.Center)
                            }
                            val cancelColor = if (accessible) MaterialTheme.colorScheme.error else Color(0xFFFF8A80)
                            OutlinedButton(
                                onClick = {
                                    store.huyBoLenhChoXacNhanGehihi()
                                },
                                shape = RoundedCornerShape(50),
                                border = BorderStroke(1.dp, cancelColor),
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .semantics {
                                        contentDescription = "Hủy bỏ lệnh ${pendingConfirm.tieuDeTomTat}"
                                    }
                                    .testTag("btn_cancel_gehihi_action")
                            ) {
                                Icon(Icons.Default.Close, contentDescription = null, modifier = Modifier.size(18.dp), tint = cancelColor)
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Hủy", color = cancelColor, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            }
                        }
                    }
                }
            }

            // 5. KHUNG NHẬP ĐA TẦNG BO GÓC NẰM NGAY TRÊN BÀN PHÍM (CHUẨN 100% THEO ẢNH MẪU)
            Surface(
                color = geminiComposerBg,
                shape = RoundedCornerShape(22.dp),
                border = BorderStroke(1.dp, geminiBorder),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 6.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // TẦNG 1 (TÙY CHỌN): THẺ ĐÍNH KÈM ẢNH / FILE JSON GIỐNG HỆT [screenshot_1.png / Image  X] TRONG ẢNH MẪU
                    if (attachedBitmap != null || attachedFileName.isNotBlank()) {
                        Surface(
                            color = geminiChipBg,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, geminiChipBorder),
                            modifier = Modifier.fillMaxWidth(0.75f)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 10.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    if (attachedBitmap != null) {
                                        Image(
                                            bitmap = attachedBitmap!!.asImageBitmap(),
                                            contentDescription = "Ảnh đính kèm",
                                            modifier = Modifier.size(36.dp)
                                        )
                                        Column {
                                            Text(
                                                text = "screenshot_attached.png",
                                                fontSize = 13.sp,
                                                fontWeight = FontWeight.Medium,
                                                color = geminiTextPrimary,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                text = "Image",
                                                fontSize = 11.sp,
                                                color = geminiTextSecondary
                                            )
                                        }
                                    } else {
                                        Column {
                                            Text(
                                                text = attachedFileName,
                                                fontSize = 13.sp,
                                                fontWeight = FontWeight.Medium,
                                                color = geminiTextPrimary,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                text = "JSON • ${attachedFileContent.length} ký tự",
                                                fontSize = 11.sp,
                                                color = geminiTextSecondary
                                            )
                                        }
                                    }
                                }
                                IconButton(
                                    onClick = {
                                        attachedBitmap = null
                                        attachedFileName = ""
                                        attachedFileContent = ""
                                    },
                                    modifier = Modifier.sizeIn(minWidth = 48.dp, minHeight = 48.dp)
                                ) {
                                    Icon(
                                        Icons.Default.Close,
                                        contentDescription = "Bỏ đính kèm",
                                        tint = geminiTextSecondary,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }
                    }

                    // Menu chọn Ảnh hoặc File JSON khi bấm nút (+)
                    if (showAttachmentMenu) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                onClick = {
                                    pickPhotoLauncher.launch(
                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                    )
                                },
                                color = geminiChipBg,
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, geminiChipBorder),
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .testTag("btn_attach_image_gehihi")
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        "🖼️ Đính kèm Ảnh",
                                        fontWeight = FontWeight.Medium,
                                        fontSize = 12.sp,
                                        color = geminiTextPrimary
                                    )
                                }
                            }
                            Surface(
                                onClick = {
                                    pickFileLauncher.launch(arrayOf("application/json", "text/*", "*/*"))
                                },
                                color = geminiChipBg,
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, geminiChipBorder),
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .testTag("btn_attach_file_gehihi")
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        "📄 Đính kèm File JSON",
                                        fontWeight = FontWeight.Medium,
                                        fontSize = 12.sp,
                                        color = geminiTextPrimary
                                    )
                                }
                            }
                        }
                    }

                    // TẦNG 2: VÙNG NHẬP CHỮ TRẢI RỘNG (KHÔNG BỊ VIỀN HAY NÚT CHE KHUẤT)
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 28.dp, max = 110.dp)
                            .padding(vertical = 2.dp),
                        contentAlignment = Alignment.CenterStart
                    ) {
                        if (inputPrompt.isEmpty()) {
                            Text(
                                text = if (pendingConfirm != null) "Gõ 'xác nhận' hoặc 'hủy'..."
                                else "Nhắn cho gehihi hoặc ra lệnh Thêm/Sửa/Xóa...",
                                fontSize = 15.sp,
                                color = Color(0xFF8E918F),
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        BasicTextField(
                            value = inputPrompt,
                            onValueChange = { inputPrompt = it },
                            textStyle = TextStyle(
                                color = geminiTextPrimary,
                                fontSize = 15.sp,
                                lineHeight = 22.sp
                            ),
                            cursorBrush = SolidColor(geminiAccentBlue),
                            maxLines = 5,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("input_ai_prompt")
                        )
                    }

                    // TẦNG 3: THANH CÔNG CỤ DƯỚI ĐÁY KHUNG NHẬP: [ (+) ] bên trái  ---  [ Full Quyền ▾ ] [ ↑ ] bên phải
                    val canSend = (inputPrompt.isNotBlank() || attachedBitmap != null || attachedFileContent.isNotBlank()) && !store.aiIsLoading
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        // Nút (+) tròn có viền bên trái giống hệt ảnh mẫu
                        Surface(
                            onClick = { showAttachmentMenu = !showAttachmentMenu },
                            color = if (showAttachmentMenu) geminiAccentBlue else geminiChipBg,
                            shape = RoundedCornerShape(50),
                            border = BorderStroke(1.dp, geminiChipBorder),
                            modifier = Modifier
                                .size(48.dp)
                                .semantics {
                                    contentDescription = "Đính kèm ảnh hoặc file JSON cho gehihi"
                                }
                                .testTag("btn_toggle_attachment_gehihi")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    Icons.Default.Add,
                                    contentDescription = null,
                                    tint = if (showAttachmentMenu) Color(0xFF131314) else geminiTextPrimary,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }

                        // Cụm nút bên phải: [ Mic ] + [ Full Quyền ▾ ] + Nút mũi tên lên [ ↑ ]
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            VoiceInputIconButton(
                                contentDescription = "Nói yêu cầu bằng giọng nói cho trợ lý AI gehihi",
                                onResult = { spoken ->
                                    inputPrompt = if (inputPrompt.isBlank()) spoken else "$inputPrompt $spoken"
                                }
                            )
                            Surface(
                                onClick = { showQuickSuggestions = !showQuickSuggestions },
                                color = geminiChipBg,
                                shape = RoundedCornerShape(50),
                                border = BorderStroke(1.dp, geminiChipBorder),
                                modifier = Modifier.heightIn(min = 48.dp)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(
                                        text = "Full Quyền ▾",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = geminiTextPrimary
                                    )
                                }
                            }

                            Surface(
                                onClick = {
                                    if (canSend) {
                                        val textToSend = inputPrompt.trim()
                                        val bmpToSend = attachedBitmap
                                        val fileNameToSend = attachedFileName
                                        val fileContentToSend = attachedFileContent
                                        if (textToSend.isNotBlank() || bmpToSend != null || fileContentToSend.isNotBlank()) {
                                            inputPrompt = ""
                                            attachedBitmap = null
                                            attachedFileName = ""
                                            attachedFileContent = ""
                                            showAttachmentMenu = false

                                            val norm = textToSend.lowercase().trim()
                                            val isKeyConfigIntent = norm.contains("cai dat api key") || norm.contains("cài đặt api key") ||
                                                norm.contains("sua api key") || norm.contains("sửa api key") ||
                                                norm.contains("doi api key") || norm.contains("đổi api key") ||
                                                norm.contains("cau hinh gemini") || norm.contains("cấu hình gemini") ||
                                                norm.contains("cai api key") || norm.contains("cài api key") ||
                                                norm.contains("nhap api key") || norm.contains("nhập api key")

                                            if (isKeyConfigIntent && bmpToSend == null && fileContentToSend.isBlank()) {
                                                if (onOpenAiKeyConfig != null) {
                                                    onOpenAiKeyConfig()
                                                } else {
                                                    showKeyConfigInBot = true
                                                }
                                                store.aiMessages.add(
                                                    AiChatMessage(
                                                        id = UUID.randomUUID().toString(),
                                                        isUser = true,
                                                        text = textToSend,
                                                        thoiGian = "${todayDateStr()} ${nowTimeStr()}",
                                                        accountId = store.currentUser?.id.orEmpty()
                                                    )
                                                )
                                                store.aiMessages.add(
                                                    AiChatMessage(
                                                        id = UUID.randomUUID().toString(),
                                                        isUser = false,
                                                        text = "Dạ, em đã mở hộp thoại Cài Đặt Gemini API Key để bạn cấu hình khóa trực quan rồi nhé! Bạn có thể dán mã khóa, kiểm tra kết nối 200 OK và lưu vào máy.",
                                                        actionNote = "Cài đặt Gemini API Key",
                                                        thoiGian = "${todayDateStr()} ${nowTimeStr()}",
                                                        accountId = store.currentUser?.id.orEmpty()
                                                    )
                                                )
                                                store.saveGehihiMemoryVault()
                                            } else {
                                                scope.launch {
                                                    store.guiYeuCauAiBot(
                                                        userPrompt = textToSend,
                                                        attachedBitmap = bmpToSend,
                                                        attachedFileName = fileNameToSend,
                                                        attachedFileContent = fileContentToSend,
                                                        onNavigateTab = onNavigateTab,
                                                        onSwitchTicketSubTab = onSwitchTicketSubTab,
                                                        onSwitchPeopleSubTab = onSwitchPeopleSubTab,
                                                        onInspectStaffPayroll = onInspectStaffPayroll,
                                                        onCloseDialogOnAction = handleActionAutoClose
                                                    )
                                                }
                                            }
                                        }
                                    }
                                },
                                color = if (canSend) Color(0xFF28354A) else geminiChipBg,
                                shape = RoundedCornerShape(50),
                                border = BorderStroke(
                                    1.dp,
                                    if (canSend) geminiAccentBlue.copy(alpha = 0.55f) else geminiChipBorder
                                ),
                                modifier = Modifier
                                    .size(48.dp)
                                    .semantics {
                                        contentDescription = "Gửi yêu cầu cho gehihi"
                                    }
                                    .testTag("btn_send_ai_prompt")
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        Icons.Default.KeyboardArrowUp,
                                        contentDescription = null,
                                        tint = if (canSend) geminiAccentBlue else geminiTextSecondary.copy(alpha = 0.45f),
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
}

