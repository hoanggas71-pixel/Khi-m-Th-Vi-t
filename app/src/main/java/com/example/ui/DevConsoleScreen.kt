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
// DEVELOPER SUPER ADMIN CONSOLE: QUẢN TRỊ TOÀN DIỆN SAAS MULTI-TENANT
// =========================================================================
@Composable
fun DevConsoleSubTab(store: SpaStore) {
    val context = LocalContext.current
    var showCreateDialog by remember { mutableStateOf(false) }
    var tenantToLock by remember { mutableStateOf<TenantInfo?>(null) }
    var tenantToExtend by remember { mutableStateOf<TenantInfo?>(null) }

    LaunchedEffect(Unit) {
        store.fetchDevAllTenants()
    }

    val totalTenants = store.devAllTenants.size
    val activeTenantsCount = store.devAllTenants.count { !it.isEffectiveLocked }
    val lockedTenantsCount = store.devAllTenants.count { it.isEffectiveLocked }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Banner cảnh báo nếu Dev đang ở góc nhìn của cơ sở khác
        if (store.activeTenantOverride != null) {
            item {
                val accessible = isAccessibleContrastTheme()
                Card(
                    colors = CardDefaults.cardColors(containerColor = spaWarningSurfaceColor()),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, if (accessible) MaterialTheme.colorScheme.secondary else Color(0xFFFF9800)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                "👁️ Chế độ Góc nhìn Spa Đang Bật",
                                fontWeight = FontWeight.Bold,
                                color = spaWarningOnSurfaceColor(),
                                fontSize = 14.sp
                            )
                            Text(
                                "Bạn đang quản lý & quan sát dữ liệu cơ sở: ${store.activeTenantOverride}",
                                fontSize = 12.sp,
                                color = if (accessible) MaterialTheme.colorScheme.onSecondaryContainer else Color(0xFF5D4037)
                            )
                        }
                        Spacer(Modifier.width(8.dp))
                        Button(
                            onClick = {
                                store.devSwitchTenantContext(null)
                                Toast.makeText(context, "Đã quay về cơ sở mặc định", Toast.LENGTH_SHORT).show()
                            },
                            colors = if (accessible) spaSecondaryButtonColors() else ButtonDefaults.buttonColors(containerColor = Color(0xFFE65100), contentColor = Color.White),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                            modifier = Modifier.heightIn(min = 48.dp)
                        ) {
                            Text("Về mặc định", fontSize = 12.sp, textAlign = TextAlign.Center)
                        }
                    }
                }
            }
        }

        // Header & Thẻ thống kê
        item {
            val accessible = isAccessibleContrastTheme()
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = if (accessible) 0.9f else 0.5f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                "👑 Developer Super Admin Console",
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 16.sp,
                                color = spaTitleColor()
                            )
                            Text(
                                "Giám sát & Quản trị Multi-Tenant toàn hệ thống",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        if (store.isDevTenantsLoading) {
                            CircularProgressIndicator(modifier = Modifier.size(22.dp), strokeWidth = 2.dp)
                        }
                    }

                    // 3 Ô Thống kê trực quan
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        // Tổng số
                        Card(
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(10.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                        ) {
                            Column(
                                modifier = Modifier.padding(10.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    "TỔNG CƠ SỞ",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (accessible) MaterialTheme.colorScheme.onSurfaceVariant else Color.Gray,
                                    textAlign = TextAlign.Center
                                )
                                Text("$totalTenants", fontSize = 20.sp, fontWeight = FontWeight.ExtraBold, color = spaTitleColor())
                            }
                        }
                        // Đang hoạt động (Xanh lá)
                        Card(
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(10.dp),
                            colors = CardDefaults.cardColors(containerColor = spaSuccessSurfaceColor())
                        ) {
                            Column(
                                modifier = Modifier.padding(10.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text("HOẠT ĐỘNG", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = spaSuccessOnSurfaceColor(), textAlign = TextAlign.Center)
                                Text("$activeTenantsCount", fontSize = 20.sp, fontWeight = FontWeight.ExtraBold, color = spaSuccessOnSurfaceColor())
                            }
                        }
                        // Bị khóa (Đỏ)
                        Card(
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(10.dp),
                            colors = CardDefaults.cardColors(containerColor = spaDangerSurfaceColor())
                        ) {
                            Column(
                                modifier = Modifier.padding(10.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text("BỊ KHÓA", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = spaDangerOnSurfaceColor(), textAlign = TextAlign.Center)
                                Text("$lockedTenantsCount", fontSize = 20.sp, fontWeight = FontWeight.ExtraBold, color = spaDangerOnSurfaceColor())
                            }
                        }
                    }

                    // Hàng nút hành động chung
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = {
                                store.fetchDevAllTenants { ok, msg ->
                                    Toast.makeText(context, if (ok) "Đã cập nhật danh sách cơ sở" else msg, Toast.LENGTH_SHORT).show()
                                }
                            },
                            modifier = Modifier.weight(1f).heightIn(min = 48.dp),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Icon(Icons.Default.Schedule, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Làm mới", fontSize = 13.sp, textAlign = TextAlign.Center)
                        }

                        Button(
                            onClick = { showCreateDialog = true },
                            colors = spaPrimaryButtonColors(),
                            modifier = Modifier.weight(1.2f).heightIn(min = 48.dp),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Thêm cơ sở mới", fontSize = 13.sp, textAlign = TextAlign.Center)
                        }
                    }
                }
            }
        }

        // Danh sách Tenants
        item {
            Text(
                "Danh sách các cơ sở Spa (${store.devAllTenants.size}):",
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                color = spaTitleColor()
            )
        }

        if (store.devAllTenants.isEmpty()) {
            item {
                Card(
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(modifier = Modifier.padding(24.dp).fillMaxWidth(), contentAlignment = Alignment.Center) {
                        Text("Chưa có cơ sở nào. Bấm 'Thêm cơ sở mới' để bắt đầu.", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 13.sp)
                    }
                }
            }
        } else {
            items(store.devAllTenants, key = { it.tenantId }) { tenant ->
                DevTenantCard(
                    tenant = tenant,
                    isCurrentActive = store.activeTenantOverride == tenant.tenantId || (store.activeTenantOverride == null && tenant.tenantId == store.currentTenantId),
                    onToggleLock = {
                        if (tenant.isEffectiveLocked) {
                            // Mở khóa trực tiếp
                            store.devToggleLockTenant(tenant.tenantId, lock = false) { ok, msg ->
                                Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                            }
                        } else {
                            // Mở dialog khóa
                            tenantToLock = tenant
                        }
                    },
                    onOpenExtendPlan = {
                        tenantToExtend = tenant
                    },
                    onSwitchContext = {
                        if (store.activeTenantOverride == tenant.tenantId) {
                            store.devSwitchTenantContext(null)
                            Toast.makeText(context, "Đã thoát chế độ góc nhìn cơ sở", Toast.LENGTH_SHORT).show()
                        } else {
                            store.devSwitchTenantContext(tenant.tenantId)
                            Toast.makeText(context, "Đã chuyển góc nhìn sang cơ sở: ${tenant.shopName}", Toast.LENGTH_SHORT).show()
                        }
                    }
                )
            }
        }

        item {
            Spacer(Modifier.height(80.dp))
        }
    }

    // Dialogs
    if (showCreateDialog) {
        DevCreateTenantDialog(
            store = store,
            onDismiss = { showCreateDialog = false }
        )
    }

    tenantToLock?.let { tenant ->
        DevLockTenantDialog(
            tenant = tenant,
            store = store,
            onDismiss = { tenantToLock = null }
        )
    }

    tenantToExtend?.let { tenant ->
        DevExtendPlanDialog(
            tenant = tenant,
            store = store,
            onDismiss = { tenantToExtend = null }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DevTenantCard(
    tenant: TenantInfo,
    isCurrentActive: Boolean,
    onToggleLock: () -> Unit,
    onOpenExtendPlan: () -> Unit,
    onSwitchContext: () -> Unit
) {
    val isLocked = tenant.isEffectiveLocked
    val accessible = isAccessibleContrastTheme()
    val isLargeFont = LocalDensity.current.fontScale >= 1.5f
    val planBadgeColor = when (tenant.planId) {
        "PLAN_ENTERPRISE" -> if (accessible) MaterialTheme.colorScheme.secondary else Color(0xFF6A1B9A)
        "PLAN_PRO" -> if (accessible) MaterialTheme.colorScheme.primary else Color(0xFF0277BD)
        "PLAN_BASIC" -> if (accessible) MaterialTheme.colorScheme.tertiary else Color(0xFF00695C)
        else -> if (accessible) MaterialTheme.colorScheme.onSurface else Color(0xFF558B2F)
    }

    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = when {
            isCurrentActive -> BorderStroke(2.dp, if (accessible) MaterialTheme.colorScheme.primary else SpaRosewood)
            isLocked -> BorderStroke(1.dp, if (accessible) MaterialTheme.colorScheme.error else Color(0xFFFFCDD2))
            accessible -> spaCardBorder()
            else -> null
        },
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Hàng 1: Tên cơ sở + Badges (Gói cước & Trạng thái)
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Column(modifier = Modifier.padding(end = 8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = tenant.shopName.ifBlank { tenant.tenantId },
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            color = spaTitleColor()
                        )
                        if (isCurrentActive) {
                            Spacer(Modifier.width(6.dp))
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = if (accessible) MaterialTheme.colorScheme.primaryContainer else SpaRosewood.copy(alpha = 0.15f)
                            ) {
                                Text(
                                    "ĐANG XEM",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = if (accessible) MaterialTheme.colorScheme.onPrimaryContainer else SpaRosewood,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }
                    Text(
                        text = "ID: ${tenant.tenantId}",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    // Badge Gói
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = if (accessible) MaterialTheme.colorScheme.surfaceVariant else planBadgeColor.copy(alpha = 0.15f),
                        border = if (accessible) BorderStroke(1.dp, planBadgeColor) else null
                    ) {
                        Text(
                            tenant.planId.removePrefix("PLAN_"),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = planBadgeColor,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                    // Badge Trạng thái
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = if (isLocked) spaDangerSurfaceColor() else spaSuccessSurfaceColor()
                    ) {
                        Text(
                            if (isLocked) "BỊ KHÓA" else "HOẠT ĐỘNG",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isLocked) spaDangerOnSurfaceColor() else spaSuccessOnSurfaceColor(),
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            // Hàng 2: Chi tiết liên hệ & Hạn sử dụng
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = if (tenant.ownerPhone.isNotBlank()) "📞 ${tenant.ownerPhone}" else "📞 Chưa có SĐT",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                val expiresText = if (tenant.subscriptionExpiresAt > 0L) {
                    val isExpired = tenant.subscriptionExpiresAt < System.currentTimeMillis()
                    val sdf = java.text.SimpleDateFormat("dd/MM/yyyy", java.util.Locale.getDefault())
                    val dStr = sdf.format(java.util.Date(tenant.subscriptionExpiresAt))
                    if (isExpired) "⚠️ Hết hạn: $dStr" else "Hạn: $dStr"
                } else {
                    "Hạn: Vô thời hạn"
                }
                Text(
                    text = expiresText,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = if (tenant.subscriptionExpiresAt in 1..System.currentTimeMillis()) spaDangerTextColor() else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            // Nếu bị khóa, hiển thị lý do
            if (isLocked && tenant.lockedReason.isNotBlank()) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = spaWarningSurfaceColor(),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "🔒 Lý do: ${tenant.lockedReason}",
                        fontSize = 12.sp,
                        color = if (accessible) MaterialTheme.colorScheme.onSecondaryContainer else Color(0xFFD84315),
                        modifier = Modifier.padding(8.dp)
                    )
                }
            }

            HorizontalDivider(color = spaDividerColor())

            // Hàng 3: Các nút hành động
            val lockBtn: @Composable (Modifier) -> Unit = { btnMod ->
                Button(
                    onClick = onToggleLock,
                    colors = if (isLocked) {
                        if (accessible) spaSuccessButtonColors() else ButtonDefaults.buttonColors(containerColor = Color(0xFF2E7D32), contentColor = Color.White)
                    } else {
                        if (accessible) spaDangerButtonColors() else ButtonDefaults.buttonColors(containerColor = Color(0xFFC62828), contentColor = Color.White)
                    },
                    shape = RoundedCornerShape(8.dp),
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
                    modifier = btnMod.heightIn(min = 48.dp)
                ) {
                    Icon(
                        imageVector = if (isLocked) Icons.Default.CheckCircle else Icons.Default.Lock,
                        contentDescription = null,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(if (isLocked) "Mở Khóa" else "Khóa App", fontSize = 12.sp, textAlign = TextAlign.Center)
                }
            }
            val extendBtn: @Composable (Modifier) -> Unit = { btnMod ->
                OutlinedButton(
                    onClick = onOpenExtendPlan,
                    shape = RoundedCornerShape(8.dp),
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
                    modifier = btnMod.heightIn(min = 48.dp)
                ) {
                    Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(14.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Gia hạn / Gói", fontSize = 12.sp, textAlign = TextAlign.Center)
                }
            }
            val switchBtn: @Composable (Modifier) -> Unit = { btnMod ->
                OutlinedButton(
                    onClick = onSwitchContext,
                    shape = RoundedCornerShape(8.dp),
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
                    modifier = btnMod.heightIn(min = 48.dp)
                ) {
                    Icon(Icons.Default.SwitchAccount, contentDescription = null, modifier = Modifier.size(14.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(if (isCurrentActive) "Thoát xem" else "Góc nhìn", fontSize = 12.sp, textAlign = TextAlign.Center)
                }
            }

            if (isLargeFont) {
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    lockBtn(Modifier)
                    extendBtn(Modifier)
                    switchBtn(Modifier)
                }
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    lockBtn(Modifier.weight(1f))
                    extendBtn(Modifier.weight(1.1f))
                    switchBtn(Modifier.weight(1.1f))
                }
            }
        }
    }
}

@Composable
fun DevCreateTenantDialog(
    store: SpaStore,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    var tenantIdInput by remember { mutableStateOf("") }
    var shopNameInput by remember { mutableStateOf("") }
    var ownerPhoneInput by remember { mutableStateOf("") }
    var selectedPlan by remember { mutableStateOf("PLAN_PRO") }
    var selectedTrialDays by remember { mutableIntStateOf(30) }
    var isSubmitting by remember { mutableStateOf(false) }

    val planOptions = listOf("PLAN_FREE", "PLAN_BASIC", "PLAN_PRO", "PLAN_ENTERPRISE")
    val trialOptions = listOf(14, 30, 90, 365)

    AlertDialog(
        onDismissRequest = { if (!isSubmitting) onDismiss() },
        title = {
            Text("➕ Thêm Cơ Sở Spa Mới", fontWeight = FontWeight.Bold, color = spaTitleColor())
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = tenantIdInput,
                    onValueChange = { tenantIdInput = it.lowercase().replace(" ", "_") },
                    label = { Text("Mã cơ sở (Tenant ID)") },
                    placeholder = { Text("vd: spa_quan1, anhduong_hcm") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = shopNameInput,
                    onValueChange = { shopNameInput = it },
                    label = { Text("Tên cơ sở Spa") },
                    placeholder = { Text("vd: Spa Ánh Dương") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = ownerPhoneInput,
                    onValueChange = { ownerPhoneInput = it },
                    label = { Text("SĐT chủ quán / quản lý") },
                    placeholder = { Text("vd: 0987654321") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Text("Gói dịch vụ:", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    planOptions.forEach { p ->
                        FilterChip(
                            selected = selectedPlan == p,
                            onClick = { selectedPlan = p },
                            label = { Text(p.removePrefix("PLAN_")) }
                        )
                    }
                }

                Text("Thời hạn dùng thử:", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    trialOptions.forEach { d ->
                        FilterChip(
                            selected = selectedTrialDays == d,
                            onClick = { selectedTrialDays = d },
                            label = { Text("$d ngày") }
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (tenantIdInput.isBlank()) {
                        Toast.makeText(context, "Vui lòng nhập Tenant ID", Toast.LENGTH_SHORT).show()
                        return@Button
                    }
                    isSubmitting = true
                    store.devCreateNewTenant(
                        tenantId = tenantIdInput,
                        shopName = shopNameInput,
                        ownerPhone = ownerPhoneInput,
                        planId = selectedPlan,
                        trialDays = selectedTrialDays
                    ) { ok, msg ->
                        isSubmitting = false
                        Toast.makeText(context, msg, Toast.LENGTH_LONG).show()
                        if (ok) onDismiss()
                    }
                },
                enabled = !isSubmitting,
                colors = spaPrimaryButtonColors(),
                modifier = Modifier.heightIn(min = 48.dp)
            ) {
                if (isSubmitting) {
                    CircularProgressIndicator(
                        color = if (isAccessibleContrastTheme()) MaterialTheme.colorScheme.onPrimary else Color.White,
                        modifier = Modifier.size(16.dp),
                        strokeWidth = 2.dp
                    )
                } else {
                    Text("Tạo cơ sở")
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, enabled = !isSubmitting, modifier = Modifier.heightIn(min = 48.dp)) {
                Text("Hủy")
            }
        }
    )
}

@Composable
fun DevLockTenantDialog(
    tenant: TenantInfo,
    store: SpaStore,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val commonReasons = listOf(
        "Hết hạn thuê bao dịch vụ SaaS",
        "Chưa thanh toán cước phí định kỳ",
        "Tạm dừng hệ thống để bảo trì cơ sở",
        "Vi phạm điều khoản sử dụng nền tảng"
    )
    var selectedReason by remember { mutableStateOf(commonReasons[0]) }
    var customReason by remember { mutableStateOf("") }
    var qrUrlInput by remember { mutableStateOf(tenant.qrPaymentUrl.ifBlank { "https://img.vietqr.io/image/970422-0987654321-compact2.png?amount=500000&addInfo=GiaHan+${tenant.tenantId}" }) }
    var isSubmitting by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = { if (!isSubmitting) onDismiss() },
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Lock, contentDescription = null, tint = spaDangerTextColor())
                Spacer(Modifier.width(8.dp))
                Text("Khóa App Cơ Sở", fontWeight = FontWeight.Bold, color = spaDangerTextColor())
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    "Bạn sắp kích hoạt Kill-Switch khóa cơ sở: ${tenant.shopName} (${tenant.tenantId}). Toàn bộ nhân viên và chủ spa sẽ thấy màn hình khóa.",
                    fontSize = 13.sp
                )

                Text("Chọn lý do khóa:", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                commonReasons.forEach { r ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { selectedReason = r }
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(
                            checked = selectedReason == r && customReason.isBlank(),
                            onCheckedChange = { if (it) { selectedReason = r; customReason = "" } }
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(r, fontSize = 13.sp)
                    }
                }

                OutlinedTextField(
                    value = customReason,
                    onValueChange = { customReason = it },
                    label = { Text("Hoặc nhập lý do khác") },
                    placeholder = { Text("vd: Yêu cầu của chủ sở hữu...") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = qrUrlInput,
                    onValueChange = { qrUrlInput = it },
                    label = { Text("Link QR Thanh toán VietQR (tùy chọn)") },
                    placeholder = { Text("https://img.vietqr.io/...") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val finalReason = customReason.ifBlank { selectedReason }
                    isSubmitting = true
                    store.devToggleLockTenant(
                        tenantId = tenant.tenantId,
                        lock = true,
                        reason = finalReason,
                        qrUrl = qrUrlInput
                    ) { ok, msg ->
                        isSubmitting = false
                        Toast.makeText(context, msg, Toast.LENGTH_LONG).show()
                        if (ok) onDismiss()
                    }
                },
                enabled = !isSubmitting,
                colors = if (isAccessibleContrastTheme()) spaDangerButtonColors() else ButtonDefaults.buttonColors(containerColor = Color(0xFFC62828), contentColor = Color.White),
                modifier = Modifier.heightIn(min = 48.dp)
            ) {
                if (isSubmitting) {
                    CircularProgressIndicator(
                        color = if (isAccessibleContrastTheme()) MaterialTheme.colorScheme.onError else Color.White,
                        modifier = Modifier.size(16.dp),
                        strokeWidth = 2.dp
                    )
                } else {
                    Text("Xác nhận Khóa")
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, enabled = !isSubmitting, modifier = Modifier.heightIn(min = 48.dp)) {
                Text("Hủy")
            }
        }
    )
}

@Composable
fun DevExtendPlanDialog(
    tenant: TenantInfo,
    store: SpaStore,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val dayOptions = listOf(30, 90, 180, 365)
    var selectedDays by remember { mutableIntStateOf(30) }
    var selectedPlan by remember { mutableStateOf(tenant.planId) }
    val planOptions = listOf("PLAN_FREE", "PLAN_BASIC", "PLAN_PRO", "PLAN_ENTERPRISE")
    var isSubmitting by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = { if (!isSubmitting) onDismiss() },
        title = {
            Text("⏱️ Gia Hạn / Đổi Gói Dịch Vụ", fontWeight = FontWeight.Bold, color = spaTitleColor())
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("Cơ sở: ${tenant.shopName} (${tenant.tenantId})", fontWeight = FontWeight.SemiBold, fontSize = 13.sp)

                Text("Cộng thêm ngày sử dụng:", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    dayOptions.forEach { d ->
                        FilterChip(
                            selected = selectedDays == d,
                            onClick = { selectedDays = d },
                            label = { Text("+$d ngày") }
                        )
                    }
                }

                Text("Gói cước thuê bao:", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    planOptions.forEach { p ->
                        FilterChip(
                            selected = selectedPlan == p,
                            onClick = { selectedPlan = p },
                            label = { Text(p.removePrefix("PLAN_")) }
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    isSubmitting = true
                    store.devExtendSubscription(tenant.tenantId, selectedDays) { ok1, msg1 ->
                        if (selectedPlan != tenant.planId) {
                            store.devChangeTenantPlan(tenant.tenantId, selectedPlan) { ok2, msg2 ->
                                isSubmitting = false
                                Toast.makeText(context, "$msg1 - $msg2", Toast.LENGTH_LONG).show()
                                onDismiss()
                            }
                        } else {
                            isSubmitting = false
                            Toast.makeText(context, msg1, Toast.LENGTH_LONG).show()
                            onDismiss()
                        }
                    }
                },
                enabled = !isSubmitting,
                colors = spaPrimaryButtonColors(),
                modifier = Modifier.heightIn(min = 48.dp)
            ) {
                if (isSubmitting) {
                    CircularProgressIndicator(
                        color = if (isAccessibleContrastTheme()) MaterialTheme.colorScheme.onPrimary else Color.White,
                        modifier = Modifier.size(16.dp),
                        strokeWidth = 2.dp
                    )
                } else {
                    Text("Lưu thay đổi")
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, enabled = !isSubmitting, modifier = Modifier.heightIn(min = 48.dp)) {
                Text("Hủy")
            }
        }
    )
}

