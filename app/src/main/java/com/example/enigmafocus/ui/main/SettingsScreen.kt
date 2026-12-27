package com.example.enigmafocus.ui.main

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.provider.Settings
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessibilityNew
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.FileDownload
import androidx.compose.material.icons.filled.FileUpload
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Terminal
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.enigmafocus.data.AppStrings
import com.example.enigmafocus.manager.BatteryOptimizationHelper
import com.example.enigmafocus.manager.GrayscaleManager
import com.example.enigmafocus.theme.EnigmaColors

@Composable
fun SettingsScreen(
    state: MainUiState,
    viewModel: MainScreenViewModel
) {
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val scrollState = rememberScrollState()
    val isEng = state.isEnglish
    val adbCommand = GrayscaleManager.getAdbCommand(context)

    var showImportDialog by remember { mutableStateOf(false) }
    var importJsonText by remember { mutableStateOf("") }
    var showAdvancedSection by rememberSaveable { mutableStateOf(false) }
    var refreshSpinCount by remember { mutableIntStateOf(0) }

    val refreshRotation by animateFloatAsState(
        targetValue = refreshSpinCount * 360f,
        animationSpec = tween(durationMillis = 450),
        label = "refreshSpin"
    )
    val advancedChevronRotation by animateFloatAsState(
        targetValue = if (showAdvancedSection) 180f else 0f,
        animationSpec = tween(durationMillis = 200),
        label = "advancedChevron"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(16.dp)
    ) {
        val readyChecks = listOf(
            state.isAccessibilityEnabled && state.isAccessibilityConnected,
            state.isIgnoringBatteryOptimizations,
            state.hasSecureSettingsPermission
        ).count { it }
        val allChecksReady = readyChecks == 3

        // Top Header with Permission Health Pill + Animated Refresh Button
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = AppStrings.get("settings_title", isEng),
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = EnigmaColors.TextPrimary
                )
                Text(
                    text = AppStrings.get("settings_subtitle", isEng),
                    color = EnigmaColors.TextMuted,
                    fontSize = 13.sp
                )
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    color = if (allChecksReady) EnigmaColors.FocusGreenTint else EnigmaColors.WarningTint,
                    shape = RoundedCornerShape(999.dp),
                    border = BorderStroke(
                        1.dp,
                        if (allChecksReady) EnigmaColors.BorderActive.copy(alpha = 0.65f) else EnigmaColors.BorderWarning.copy(alpha = 0.7f)
                    )
                ) {
                    Text(
                        text = if (allChecksReady) {
                            AppStrings.get("health_all_ok", isEng)
                        } else {
                            String.format(AppStrings.get("health_attention", isEng), readyChecks, 3)
                        },
                        color = if (allChecksReady) EnigmaColors.FocusGreenPale else EnigmaColors.WarningAmberSoft,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                    )
                }

                IconButton(
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        refreshSpinCount++
                        viewModel.refreshState()
                        Toast.makeText(
                            context,
                            AppStrings.get("toast_state_refreshed", isEng),
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                ) {
                    Icon(
                        imageVector = Icons.Default.Refresh,
                        contentDescription = "Refresh",
                        tint = EnigmaColors.FocusGreenLight,
                        modifier = Modifier.rotate(refreshRotation)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(18.dp))

        // SECTION 1: PREFERENCES
        SectionHeader(title = AppStrings.get("section_preferences", isEng))

        // 1. Language Toggle Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = EnigmaColors.Surface),
            border = BorderStroke(1.dp, EnigmaColors.BorderSubtle)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(EnigmaColors.FocusGreenTint),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Language,
                            contentDescription = null,
                            tint = EnigmaColors.FocusGreenLight,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = AppStrings.get("language_title", isEng),
                            fontWeight = FontWeight.Bold,
                            color = EnigmaColors.TextPrimary,
                            fontSize = 15.sp
                        )
                        Text(
                            text = AppStrings.get("language_desc", isEng),
                            color = EnigmaColors.TextMuted,
                            fontSize = 12.sp
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    val currentPref = state.selectedLanguagePreference
                    listOf(
                        "system" to AppStrings.get("lang_system", isEng),
                        "en" to AppStrings.get("lang_en", isEng),
                        "es" to AppStrings.get("lang_es", isEng)
                    ).forEach { (code, label) ->
                        val isSelected = currentPref == code
                        FilterChip(
                            selected = isSelected,
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                viewModel.setLanguage(code)
                            },
                            label = {
                                Text(
                                    text = label,
                                    fontSize = 11.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            },
                            modifier = Modifier.weight(1f),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = isSelected,
                                borderColor = EnigmaColors.BorderSubtle,
                                selectedBorderColor = EnigmaColors.FocusGreenPale
                            ),
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = EnigmaColors.FocusGreenDark,
                                selectedLabelColor = Color.White,
                                containerColor = EnigmaColors.SurfaceElevated,
                                labelColor = EnigmaColors.TextSecondary
                            )
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // 2. Anti-Impulse Defense Card (full-row clickable)
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .clickable {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    viewModel.setAntiImpulse(!state.isAntiImpulseEnabled)
                },
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = EnigmaColors.Surface),
            border = BorderStroke(
                width = 1.dp,
                color = if (state.isAntiImpulseEnabled) EnigmaColors.BorderActive.copy(alpha = 0.6f) else EnigmaColors.BorderSubtle
            )
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(if (state.isAntiImpulseEnabled) Color(0xFF1A3A40) else EnigmaColors.SurfaceElevated),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Security,
                        contentDescription = null,
                        tint = if (state.isAntiImpulseEnabled) EnigmaColors.InfoCyan else EnigmaColors.TextMuted,
                        modifier = Modifier.size(22.dp)
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = AppStrings.get("anti_impulse_title", isEng),
                        fontWeight = FontWeight.Bold,
                        color = EnigmaColors.TextPrimary,
                        fontSize = 15.sp
                    )
                    Text(
                        text = AppStrings.get("anti_impulse_desc", isEng),
                        color = EnigmaColors.TextMuted,
                        fontSize = 12.sp
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Switch(
                    checked = state.isAntiImpulseEnabled,
                    onCheckedChange = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        viewModel.setAntiImpulse(it)
                    },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = Color.White,
                        checkedTrackColor = EnigmaColors.FocusGreen,
                        uncheckedThumbColor = EnigmaColors.TextSecondary,
                        uncheckedTrackColor = EnigmaColors.SurfaceElevated
                    )
                )
            }
        }

        Spacer(modifier = Modifier.height(22.dp))

        // SECTION 2: PERMISSIONS & SYSTEM
        SectionHeader(title = AppStrings.get("section_system", isEng))

        // 3. Accessibility Service Card
        val isAccessibilityHealthy = state.isAccessibilityEnabled && state.isAccessibilityConnected
        val isAccessibilityStopped = state.isAccessibilityEnabled && !state.isAccessibilityConnected
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = EnigmaColors.Surface),
            border = BorderStroke(
                width = 1.dp,
                color = when {
                    isAccessibilityHealthy -> EnigmaColors.BorderSubtle
                    isAccessibilityStopped -> EnigmaColors.BorderWarning.copy(alpha = 0.7f)
                    else -> EnigmaColors.BorderDanger.copy(alpha = 0.7f)
                }
            )
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(
                                when {
                                    isAccessibilityHealthy -> EnigmaColors.FocusGreenTint
                                    isAccessibilityStopped -> EnigmaColors.WarningTint
                                    else -> EnigmaColors.DangerTint
                                }
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.AccessibilityNew,
                            contentDescription = null,
                            tint = when {
                                isAccessibilityHealthy -> EnigmaColors.FocusGreenLight
                                isAccessibilityStopped -> EnigmaColors.WarningAmberSoft
                                else -> EnigmaColors.DangerRedSoft
                            },
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = AppStrings.get("permission_accessibility_title", isEng),
                            fontWeight = FontWeight.Bold,
                            color = EnigmaColors.TextPrimary,
                            fontSize = 15.sp
                        )
                        Text(
                            text = when {
                                isAccessibilityHealthy -> AppStrings.get("permission_accessibility_active", isEng)
                                isAccessibilityStopped -> AppStrings.get("permission_accessibility_disconnected", isEng)
                                else -> AppStrings.get("permission_accessibility_inactive", isEng)
                            },
                            color = when {
                                isAccessibilityHealthy -> EnigmaColors.FocusGreenLight
                                isAccessibilityStopped -> EnigmaColors.WarningAmberSoft
                                else -> EnigmaColors.DangerRedSoft
                            },
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = AppStrings.get("permission_accessibility_desc", isEng),
                    color = EnigmaColors.TextSecondary,
                    fontSize = 13.sp
                )

                Spacer(modifier = Modifier.height(12.dp))

                Button(
                    onClick = {
                        val intent = Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS).apply {
                            flags = Intent.FLAG_ACTIVITY_NEW_TASK
                        }
                        context.startActivity(intent)
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isAccessibilityHealthy) EnigmaColors.SurfaceElevated else EnigmaColors.FocusGreen,
                        contentColor = Color.White
                    )
                ) {
                    Text(
                        text = if (state.isAccessibilityEnabled) {
                            AppStrings.get("btn_accessibility_settings", isEng)
                        } else {
                            AppStrings.get("btn_accessibility_enable", isEng)
                        },
                        color = Color.White,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // 4. Background Shield & Battery Optimization Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = EnigmaColors.Surface),
            border = BorderStroke(
                width = 1.dp,
                color = if (state.isIgnoringBatteryOptimizations) EnigmaColors.BorderSubtle else EnigmaColors.BorderWarning.copy(alpha = 0.7f)
            )
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(
                                if (state.isIgnoringBatteryOptimizations) EnigmaColors.FocusGreenTint else EnigmaColors.WarningTint
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Bolt,
                            contentDescription = null,
                            tint = if (state.isIgnoringBatteryOptimizations) EnigmaColors.FocusGreenLight else EnigmaColors.WarningAmberSoft,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = AppStrings.get("battery_shield_title", isEng),
                            fontWeight = FontWeight.Bold,
                            color = EnigmaColors.TextPrimary,
                            fontSize = 15.sp
                        )
                        Text(
                            text = if (state.isIgnoringBatteryOptimizations) AppStrings.get("battery_shield_active", isEng) else AppStrings.get("battery_shield_inactive", isEng),
                            color = if (state.isIgnoringBatteryOptimizations) EnigmaColors.FocusGreenLight else EnigmaColors.WarningAmberSoft,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = AppStrings.get("battery_shield_desc", isEng),
                    color = EnigmaColors.TextSecondary,
                    fontSize = 13.sp
                )

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = {
                            BatteryOptimizationHelper.requestIgnoreBatteryOptimizations(context)
                        },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (state.isIgnoringBatteryOptimizations) EnigmaColors.SurfaceElevated else EnigmaColors.FocusGreen,
                            contentColor = Color.White
                        )
                    ) {
                        Text(
                            text = AppStrings.get("btn_ignore_battery", isEng),
                            color = Color.White,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            textAlign = TextAlign.Center
                        )
                    }

                    OutlinedButton(
                        onClick = {
                            BatteryOptimizationHelper.openOemAutoStartSettings(context)
                        },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, EnigmaColors.BorderMuted)
                    ) {
                        Text(
                            text = AppStrings.get("btn_oem_autostart", isEng),
                            color = EnigmaColors.FocusGreenLight,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // 5. Grayscale ADB / Shizuku Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = EnigmaColors.Surface),
            border = BorderStroke(
                width = 1.dp,
                color = if (state.hasSecureSettingsPermission) EnigmaColors.BorderSubtle else EnigmaColors.BorderWarning.copy(alpha = 0.7f)
            )
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(
                                if (state.hasSecureSettingsPermission) EnigmaColors.FocusGreenTint else EnigmaColors.WarningTint
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (state.hasSecureSettingsPermission) Icons.Default.CheckCircle else Icons.Default.Code,
                            contentDescription = null,
                            tint = if (state.hasSecureSettingsPermission) EnigmaColors.FocusGreenLight else EnigmaColors.WarningAmberSoft,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = AppStrings.get("permission_grayscale_title", isEng),
                            fontWeight = FontWeight.Bold,
                            color = EnigmaColors.TextPrimary,
                            fontSize = 15.sp
                        )
                        Text(
                            text = if (state.hasSecureSettingsPermission) AppStrings.get("permission_grayscale_active", isEng) else AppStrings.get("permission_grayscale_inactive", isEng),
                            color = if (state.hasSecureSettingsPermission) EnigmaColors.FocusGreenLight else EnigmaColors.WarningAmberSoft,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = AppStrings.get("permission_grayscale_desc", isEng),
                    color = EnigmaColors.TextSecondary,
                    fontSize = 13.sp
                )

                if (!state.hasSecureSettingsPermission) {
                    Spacer(modifier = Modifier.height(12.dp))

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(EnigmaColors.CodeBackground)
                            .padding(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = adbCommand,
                                fontFamily = FontFamily.Monospace,
                                fontSize = 11.sp,
                                color = EnigmaColors.InfoBlue,
                                modifier = Modifier.weight(1f)
                            )
                            IconButton(
                                onClick = {
                                    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                    val clip = ClipData.newPlainText("ADB Command", adbCommand)
                                    clipboard.setPrimaryClip(clip)
                                    Toast.makeText(
                                        context,
                                        AppStrings.get("toast_adb_copied", isEng),
                                        Toast.LENGTH_SHORT
                                    ).show()
                                }
                            ) {
                                Icon(
                                    imageVector = Icons.Default.ContentCopy,
                                    contentDescription = "Copy",
                                    tint = EnigmaColors.TextPrimary,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(22.dp))

        // SECTION 3: BACKUP & AUTOMATION (Collapsible so everyday settings stay calm)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .clickable { showAdvancedSection = !showAdvancedSection }
                .padding(vertical = 6.dp, horizontal = 2.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = AppStrings.get("section_advanced", isEng),
                color = EnigmaColors.TextMuted,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.1.sp
            )
            Icon(
                imageVector = Icons.Default.ExpandMore,
                contentDescription = null,
                tint = EnigmaColors.TextMuted,
                modifier = Modifier
                    .size(20.dp)
                    .rotate(advancedChevronRotation)
            )
        }

        AnimatedVisibility(visible = showAdvancedSection) {
            Column(modifier = Modifier.padding(top = 6.dp)) {
                // 6. Plaintext JSON Backup & Export Card
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = EnigmaColors.Surface),
                    border = BorderStroke(1.dp, EnigmaColors.BorderSubtle)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFF0E332D)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.FileDownload,
                                    contentDescription = null,
                                    tint = EnigmaColors.InfoTeal,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = AppStrings.get("json_backup_title", isEng),
                                    fontWeight = FontWeight.Bold,
                                    color = EnigmaColors.TextPrimary,
                                    fontSize = 15.sp
                                )
                                Text(
                                    text = AppStrings.get("json_backup_desc", isEng),
                                    color = EnigmaColors.TextMuted,
                                    fontSize = 12.sp
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = {
                                    val json = viewModel.exportConfigJson()
                                    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                    clipboard.setPrimaryClip(ClipData.newPlainText("Enigma Focus Config", json))
                                    Toast.makeText(
                                        context,
                                        AppStrings.get("toast_json_copied", isEng),
                                        Toast.LENGTH_SHORT
                                    ).show()
                                },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(10.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = EnigmaColors.SurfaceElevated,
                                    contentColor = Color.White
                                )
                            ) {
                                Icon(Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp), tint = Color.White)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(AppStrings.get("btn_export_json", isEng), fontSize = 11.sp, color = Color.White)
                            }

                            Button(
                                onClick = { showImportDialog = true },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(10.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = EnigmaColors.FocusGreenDark,
                                    contentColor = Color.White
                                )
                            ) {
                                Icon(Icons.Default.FileUpload, contentDescription = null, modifier = Modifier.size(16.dp), tint = Color.White)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(AppStrings.get("btn_import_json", isEng), fontSize = 11.sp, color = Color.White)
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // 7. Unix CLI & Tasker Automation Guide Card
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = EnigmaColors.Surface),
                    border = BorderStroke(1.dp, EnigmaColors.BorderSubtle)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(EnigmaColors.SurfaceElevated),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Terminal,
                                    contentDescription = null,
                                    tint = EnigmaColors.TextSecondary,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = AppStrings.get("unix_intents_title", isEng),
                                    fontWeight = FontWeight.Bold,
                                    color = EnigmaColors.TextPrimary,
                                    fontSize = 15.sp
                                )
                                Text(
                                    text = AppStrings.get("unix_intents_desc", isEng),
                                    color = EnigmaColors.TextMuted,
                                    fontSize = 12.sp
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        val cliCommands = "adb shell am broadcast -a com.example.enigmafocus.action.START_SESSION --ei duration_minutes 45\n\nadb shell am broadcast -a com.example.enigmafocus.action.TOGGLE_GRAYSCALE"
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(EnigmaColors.CodeBackground)
                                .padding(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.Top,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = cliCommands,
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 11.sp,
                                    color = EnigmaColors.InfoBlue,
                                    modifier = Modifier.weight(1f)
                                )
                                IconButton(
                                    onClick = {
                                        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                        clipboard.setPrimaryClip(ClipData.newPlainText("Enigma Focus CLI", cliCommands))
                                        Toast.makeText(
                                            context,
                                            AppStrings.get("toast_cli_copied", isEng),
                                            Toast.LENGTH_SHORT
                                        ).show()
                                    }
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.ContentCopy,
                                        contentDescription = "Copy",
                                        tint = EnigmaColors.TextPrimary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(30.dp))
    }

    // Import JSON Dialog (fully localized)
    if (showImportDialog) {
        AlertDialog(
            onDismissRequest = { showImportDialog = false },
            title = {
                Text(
                    text = AppStrings.get("dialog_import_title", isEng),
                    color = EnigmaColors.TextPrimary,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column {
                    Text(
                        text = AppStrings.get("dialog_import_hint", isEng),
                        color = EnigmaColors.TextSecondary,
                        fontSize = 13.sp
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = importJsonText,
                        onValueChange = { importJsonText = it },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(180.dp),
                        textStyle = TextStyle(
                            fontFamily = FontFamily.Monospace,
                            fontSize = 12.sp,
                            color = EnigmaColors.TextPrimary
                        ),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = EnigmaColors.FocusGreen,
                            unfocusedBorderColor = EnigmaColors.BorderMuted
                        )
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val ok = viewModel.importConfigJson(importJsonText)
                        if (ok) {
                            Toast.makeText(
                                context,
                                AppStrings.get("toast_json_imported", isEng),
                                Toast.LENGTH_SHORT
                            ).show()
                            showImportDialog = false
                        } else {
                            Toast.makeText(
                                context,
                                AppStrings.get("toast_json_invalid", isEng),
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = EnigmaColors.FocusGreen,
                        contentColor = Color.White
                    )
                ) {
                    Text(AppStrings.get("btn_import_apply", isEng), color = Color.White, fontWeight = FontWeight.SemiBold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showImportDialog = false }) {
                    Text(AppStrings.get("btn_cancel", isEng), color = EnigmaColors.TextSecondary)
                }
            },
            containerColor = EnigmaColors.Surface
        )
    }
}

@Composable
private fun SectionHeader(title: String) {
    Text(
        text = title,
        color = EnigmaColors.TextMuted,
        fontSize = 11.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = 1.1.sp,
        modifier = Modifier.padding(start = 2.dp, bottom = 8.dp)
    )
}
