package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeleteForever
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Fingerprint
import androidx.compose.material.icons.rounded.HealthAndSafety
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Pin
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.RecoveryMode
import com.example.data.local.RecoveryProfile
import com.example.domain.PersianUtils
import com.example.domain.RecoveryContent
import com.example.ui.PelleNoUiState

@Composable
fun SettingsScreen(
    state: PelleNoUiState,
    onUpdateProfile: (RecoveryProfile, Boolean) -> Unit,
    onRecordRelapse: (trigger: String, note: String) -> Unit,
    onEnableOrUpdatePin: (pin: String, biometricEnabled: Boolean) -> Unit,
    onDisableAppLock: (currentPin: String) -> Boolean,
    onToggleBiometric: (Boolean) -> Unit,
    onWipeAllData: () -> Unit,
    onShowMessage: (String) -> Unit
) {
    val context = LocalContext.current
    val creatorName = stringResource(R.string.creator_name)
    val creatorPhoneDisplay = stringResource(R.string.creator_phone_display)
    val creatorPhoneRaw = stringResource(R.string.creator_phone_raw)
    val biometricSupported = remember(context) { isBiometricAvailable(context) }

    var showEditPlanSheet by remember { mutableStateOf(false) }
    var showRelapseDialog by remember { mutableStateOf(false) }
    var showWipeDialog by remember { mutableStateOf(false) }
    var showPinSetupSheet by remember { mutableStateOf(false) }
    var showDisablePinDialog by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 640.dp)
                .align(Alignment.TopCenter),
            contentPadding = PaddingValues(horizontal = 18.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Text(
                    text = "تنظیمات و درباره سازنده",
                    style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onBackground
                )
            }

            // Current Recovery Plan Summary Card
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "برنامه ترک من",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                            )
                            FilledTonalButton(
                                onClick = { showEditPlanSheet = true },
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.testTag("settings_edit_plan_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Edit,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("ویرایش")
                            }
                        }
                        SettingInfoRow("ماده هدف", state.profile.substanceName)
                        SettingInfoRow("روش ترک", state.profile.mode.labelFa)
                        SettingInfoRow("تاریخ شروع", PersianUtils.jalaliFromMillis(state.profile.startTimeMillis).formatFull())
                        SettingInfoRow("هزینه روزانه", PersianUtils.formatToman(state.profile.dailyCostToman))
                        if (state.profile.bestStreakSeconds > 0L) {
                            SettingInfoRow("بهترین رکورد ثبت‌شده", PersianUtils.formatDurationReadable(state.profile.bestStreakSeconds))
                        }
                        if (state.profile.supportPhone.isNotBlank()) {
                            val label = state.profile.supportName.ifBlank { "حامی شخصی" }
                            SettingInfoRow(label, PersianUtils.toPersianDigits(state.profile.supportPhone))
                        }
                    }
                }
            }

            // Compassionate Relapse Reset Card
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "شروع دوباره بدون سرزنش",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                        )
                        Text(
                            text = "اگر لغزشی اتفاق افتاد، هیچ‌چیز از تلاش‌های قبلی شما پاک نمی‌شود؛ بهترین رکوردتان حفظ شده و با آگاهی بیشتر دوباره شروع می‌کنید.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        if (state.relapseRecords.isNotEmpty()) {
                            Text(
                                text = "تعداد بازشروع‌های ثبت‌شده: ${PersianUtils.toPersianDigits(state.relapseRecords.size)}",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.secondary
                            )
                        }
                        OutlinedButton(
                            onClick = { showRelapseDialog = true },
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("settings_relapse_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.RestartAlt,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("ثبت لغزش و بازنشانی شمارنده")
                        }
                    }
                }
            }

            // Creator Info Card (Ahmad Shamsaei - 09358988693)
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.primary),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Person,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onPrimary,
                                    modifier = Modifier.size(26.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = "سازنده اپلیکیشن حیات پاک",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                                )
                                Text(
                                    text = creatorName,
                                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                                Text(
                                    text = "تماس: $creatorPhoneDisplay",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Button(
                                onClick = {
                                    val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:$creatorPhoneRaw"))
                                    runCatching { context.startActivity(intent) }
                                },
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("creator_call_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Call,
                                    contentDescription = stringResource(R.string.cd_call),
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("تماس")
                            }
                            FilledTonalButton(
                                onClick = {
                                    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                    clipboard.setPrimaryClip(ClipData.newPlainText("creator_phone", creatorPhoneRaw))
                                    onShowMessage("شماره تماس سازنده کپی شد.")
                                },
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("creator_copy_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.ContentCopy,
                                    contentDescription = stringResource(R.string.cd_copy),
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("کپی شماره")
                            }
                        }
                    }
                }
            }

            // App Lock (4-digit PIN & Biometric)
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.Pin,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "قفل برنامه (رمز ۴ رقمی و اثر انگشت)",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                            )
                        }
                        Text(
                            text = "برای حفظ بیشتر حریم خصوصی، هنگام ورود یا بازگشت به برنامه رمز عبور درخواست شود.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "فعال‌سازی قفل با رمز ۴ رقمی",
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium)
                            )
                            Switch(
                                checked = state.profile.appLockEnabled,
                                onCheckedChange = { wantEnable ->
                                    if (wantEnable) {
                                        showPinSetupSheet = true
                                    } else {
                                        showDisablePinDialog = true
                                    }
                                },
                                modifier = Modifier.testTag("settings_lock_switch")
                            )
                        }

                        if (state.profile.appLockEnabled) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Fingerprint,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Column {
                                        Text(
                                            text = "ورود با اثر انگشت",
                                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium)
                                        )
                                        Text(
                                            text = if (biometricSupported) "در این دستگاه در دسترس است"
                                            else "اثر انگشت روی این دستگاه تنظیم نشده است",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                                Switch(
                                    checked = state.profile.biometricEnabled && biometricSupported,
                                    enabled = biometricSupported,
                                    onCheckedChange = { checked -> onToggleBiometric(checked) },
                                    modifier = Modifier.testTag("settings_biometric_switch")
                                )
                            }

                            OutlinedButton(
                                onClick = { showPinSetupSheet = true },
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("settings_change_pin_button")
                            ) {
                                Text("تغییر رمز ۴ رقمی")
                            }
                        }
                    }
                }
            }

            // Local Privacy & Data Wipe
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.Lock,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "حریم خصوصی ۱۰۰٪ محلی",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                            )
                        }
                        Text(
                            text = "تمامی گزارش‌ها، اهداف، یادداشت‌ها و آمارهای شما فقط روی همین گوشی ذخیره می‌شوند و هیچ داده‌ای به اینترنت یا سرور خارجی ارسال نمی‌شود.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        TextButton(
                            onClick = { showWipeDialog = true },
                            colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error),
                            modifier = Modifier.testTag("settings_wipe_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.DeleteForever,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("پاک‌سازی کامل همه اطلاعات")
                        }
                    }
                }
            }

            // Important Medical Disclaimer
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLow
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.HealthAndSafety,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "تذکر مهم پزشکی: این برنامه یک ابزار حمایتی و انگیزشی است و جایگزین تشخیص یا درمان پزشکی نیست. در صورت بروز علائم شدید جسمی هنگام ترک، حتماً با پزشک متخصص یا خط ملی اعتیاد (۰۹۶۲۸) مشورت کنید.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(14.dp)) }
        }
    }

    if (showEditPlanSheet) {
        EditPlanSheet(
            profile = state.profile,
            onDismiss = { showEditPlanSheet = false },
            onSave = { updated, rebuild ->
                onUpdateProfile(updated, rebuild)
                showEditPlanSheet = false
            }
        )
    }

    if (showRelapseDialog) {
        RelapseDialog(
            onDismiss = { showRelapseDialog = false },
            onConfirm = { trigger, note ->
                onRecordRelapse(trigger, note)
                showRelapseDialog = false
            }
        )
    }

    if (showWipeDialog) {
        AlertDialog(
            onDismissRequest = { showWipeDialog = false },
            title = { Text("پاک‌سازی کامل اطلاعات") },
            text = { Text("تمام گزارش‌های روزانه، اهداف، پله‌ها و تنظیمات شما از روی گوشی حذف می‌شوند و این عمل قابل بازگشت نیست.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        showWipeDialog = false
                        onWipeAllData()
                    },
                    colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error)
                ) {
                    Text("بله، همه را پاک کن")
                }
            },
            dismissButton = {
                TextButton(onClick = { showWipeDialog = false }) {
                    Text("انصراف")
                }
            }
        )
    }

    if (showPinSetupSheet) {
        PinSetupSheet(
            isUpdating = state.profile.appLockEnabled,
            biometricSupported = biometricSupported,
            initialBiometric = if (state.profile.appLockEnabled) state.profile.biometricEnabled else biometricSupported,
            onDismiss = { showPinSetupSheet = false },
            onConfirm = { pin, enableBiometric ->
                onEnableOrUpdatePin(pin, enableBiometric)
                showPinSetupSheet = false
            }
        )
    }

    if (showDisablePinDialog) {
        DisablePinDialog(
            onDismiss = { showDisablePinDialog = false },
            onConfirmPin = { enteredPin ->
                val ok = onDisableAppLock(enteredPin)
                if (ok) {
                    showDisablePinDialog = false
                }
                ok
            }
        )
    }
}

@Composable
private fun SettingInfoRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun EditPlanSheet(
    profile: RecoveryProfile,
    onDismiss: () -> Unit,
    onSave: (RecoveryProfile, Boolean) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var substanceName by remember { mutableStateOf(profile.substanceName) }
    var mode by remember { mutableStateOf(profile.mode) }
    var dailyCostText by remember { mutableStateOf(profile.dailyCostToman.toString()) }
    var baselineText by remember { mutableStateOf(PersianUtils.toLatinDigits(PersianUtils.formatAmount(profile.baselineDailyAmount))) }
    var unitLabel by remember { mutableStateOf(profile.unitLabel) }
    var taperWeeks by remember { mutableIntStateOf(profile.taperWeeks) }
    var mainWhy by remember { mutableStateOf(profile.mainWhy) }
    var supportName by remember { mutableStateOf(profile.supportName) }
    var supportPhone by remember { mutableStateOf(profile.supportPhone) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(bottom = 24.dp)
        ) {
            item {
                Text(
                    text = "ویرایش برنامه ترک",
                    style = MaterialTheme.typography.titleLarge
                )
            }
            item {
                OutlinedTextField(
                    value = substanceName,
                    onValueChange = { substanceName = it },
                    label = { Text("نام ماده هدف") },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                )
            }
            item {
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    RecoveryMode.entries.forEach { m ->
                        FilterChip(
                            selected = mode == m,
                            onClick = { mode = m },
                            label = { Text(m.labelFa) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primaryContainer
                            )
                        )
                    }
                }
            }
            item {
                OutlinedTextField(
                    value = dailyCostText,
                    onValueChange = { dailyCostText = it },
                    label = { Text("هزینه روزانه (تومان)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                )
            }
            if (mode == RecoveryMode.TAPERING) {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedTextField(
                            value = baselineText,
                            onValueChange = { baselineText = it },
                            label = { Text("مصرف پایه روزانه") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true,
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = unitLabel,
                            onValueChange = { unitLabel = it },
                            label = { Text("واحد") },
                            singleLine = true,
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
                item {
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(4, 6, 8, 12).forEach { w ->
                            FilterChip(
                                selected = taperWeeks == w,
                                onClick = { taperWeeks = w },
                                label = { Text("${PersianUtils.toPersianDigits(w)} هفته") },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.primaryContainer
                                )
                            )
                        }
                    }
                }
            }
            item {
                OutlinedTextField(
                    value = mainWhy,
                    onValueChange = { mainWhy = it },
                    label = { Text("چرای اصلی من") },
                    minLines = 2,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                )
            }
            item {
                OutlinedTextField(
                    value = supportName,
                    onValueChange = { supportName = it },
                    label = { Text("نام حامی") },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                )
            }
            item {
                OutlinedTextField(
                    value = supportPhone,
                    onValueChange = { supportPhone = it },
                    label = { Text("شماره تماس حامی") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                )
            }
            item {
                Button(
                    onClick = {
                        val cost = PersianUtils.toLatinDigits(dailyCostText).filter { it.isDigit() }.toLongOrNull() ?: 0L
                        val base = PersianUtils.toLatinDigits(baselineText).replace(',', '.').toDoubleOrNull()?.takeIf { it > 0 } ?: profile.baselineDailyAmount
                        val updated = profile.copy(
                            substanceName = substanceName.trim().ifEmpty { profile.substanceName },
                            mode = mode,
                            dailyCostToman = cost,
                            baselineDailyAmount = base,
                            unitLabel = unitLabel.trim().ifEmpty { "نوبت" },
                            taperWeeks = taperWeeks,
                            mainWhy = mainWhy.trim(),
                            supportName = supportName.trim(),
                            supportPhone = PersianUtils.toLatinDigits(supportPhone).trim()
                        )
                        val modeSwitchedToTaper = profile.mode != RecoveryMode.TAPERING && mode == RecoveryMode.TAPERING
                        onSave(updated, modeSwitchedToTaper)
                    },
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("save_plan_button")
                ) {
                    Text("ذخیره تغییرات")
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun RelapseDialog(
    onDismiss: () -> Unit,
    onConfirm: (trigger: String, note: String) -> Unit
) {
    var selectedTrigger by remember { mutableStateOf(RecoveryContent.triggerOptions.first()) }
    var note by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("شروع دوباره با آگاهی") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "مهم‌ترین چیز این است که دوباره برگشتید. اگر دوست دارید محرک اصلی را انتخاب کنید تا در آینده هوشیارتر باشید:",
                    style = MaterialTheme.typography.bodySmall
                )
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    RecoveryContent.triggerOptions.take(6).forEach { t ->
                        FilterChip(
                            selected = selectedTrigger == t,
                            onClick = { selectedTrigger = t },
                            label = { Text(t, style = MaterialTheme.typography.labelSmall) }
                        )
                    }
                }
                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = { Text("یادداشت کوتاه (اختیاری)") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            TextButton(onClick = { onConfirm(selectedTrigger, note) }) {
                Text("ثبت و شروع دوباره")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("انصراف")
            }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PinSetupSheet(
    isUpdating: Boolean,
    biometricSupported: Boolean,
    initialBiometric: Boolean,
    onDismiss: () -> Unit,
    onConfirm: (pin: String, enableBiometric: Boolean) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var pin1 by remember { mutableStateOf("") }
    var pin2 by remember { mutableStateOf("") }
    var enableBiometric by remember { mutableStateOf(initialBiometric && biometricSupported) }
    var errorText by remember { mutableStateOf<String?>(null) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = if (isUpdating) "تغییر رمز ۴ رقمی" else "تنظیم قفل ۴ رقمی",
                style = MaterialTheme.typography.titleLarge
            )
            Text(
                text = "این رمز فقط به‌صورت رمزنگاری‌شده روی گوشی شما ذخیره می‌شود.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            OutlinedTextField(
                value = pin1,
                onValueChange = { raw ->
                    val filtered = PersianUtils.toLatinDigits(raw).filter { it.isDigit() }.take(4)
                    pin1 = filtered
                    errorText = null
                },
                label = { Text("رمز ۴ رقمی جدید") },
                visualTransformation = PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("pin_setup_first_input")
            )
            OutlinedTextField(
                value = pin2,
                onValueChange = { raw ->
                    val filtered = PersianUtils.toLatinDigits(raw).filter { it.isDigit() }.take(4)
                    pin2 = filtered
                    errorText = null
                },
                label = { Text("تکرار رمز ۴ رقمی") },
                visualTransformation = PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("pin_setup_confirm_input")
            )
            if (biometricSupported) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "فعال‌سازی ورود با اثر انگشت",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Switch(
                        checked = enableBiometric,
                        onCheckedChange = { enableBiometric = it }
                    )
                }
            }
            if (errorText != null) {
                Text(
                    text = errorText.orEmpty(),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.error
                )
            }
            Button(
                onClick = {
                    when {
                        pin1.length != 4 -> errorText = "رمز باید دقیقاً ۴ رقم باشد."
                        pin1 != pin2 -> errorText = "رمزها با هم یکسان نیستند."
                        else -> onConfirm(pin1, enableBiometric)
                    }
                },
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("pin_setup_save_button")
            ) {
                Text("تأیید و فعال‌سازی")
            }
            Spacer(modifier = Modifier.height(14.dp))
        }
    }
}

@Composable
private fun DisablePinDialog(
    onDismiss: () -> Unit,
    onConfirmPin: (String) -> Boolean
) {
    var currentPin by remember { mutableStateOf("") }
    var wrongPin by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("غیرفعال‌سازی قفل برنامه") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "برای خاموش کردن قفل، رمز ۴ رقمی فعلی را وارد کنید:",
                    style = MaterialTheme.typography.bodySmall
                )
                OutlinedTextField(
                    value = currentPin,
                    onValueChange = { raw ->
                        currentPin = PersianUtils.toLatinDigits(raw).filter { it.isDigit() }.take(4)
                        wrongPin = false
                    },
                    label = { Text("رمز فعلی") },
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                    singleLine = true,
                    isError = wrongPin,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                if (wrongPin) {
                    Text(
                        text = "رمز واردشده اشتباه است.",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    val ok = onConfirmPin(currentPin)
                    if (!ok) wrongPin = true
                }
            ) {
                Text("غیرفعال کن")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("انصراف")
            }
        }
    )
}
