package com.example.enigmafocus.ui.main

import android.app.TimePickerDialog
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Alarm
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.ColorLens
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.Work
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.enigmafocus.data.AppPreferences
import com.example.enigmafocus.data.AppStrings
import com.example.enigmafocus.data.FocusInterval
import com.example.enigmafocus.theme.EnigmaColors
import java.util.Calendar
import java.util.Locale
import java.util.concurrent.TimeUnit

@Composable
fun FocusScreen(
    state: MainUiState,
    viewModel: MainScreenViewModel,
    onNavigateToSettings: () -> Unit
) {
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val scrollState = rememberScrollState()
    val isEng = state.isEnglish

    var intervalToEdit by remember { mutableStateOf<FocusInterval?>(null) }
    var isCreatingNewInterval by remember { mutableStateOf(false) }

    // Build active shield modes list for clear status communication
    val activeShieldModes = remember(
        state.isAlwaysBlockEnabled,
        state.isHourlyLimitEnabled,
        state.activeScheduledInterval,
        isEng
    ) {
        buildList {
            if (state.isAlwaysBlockEnabled) add(AppStrings.get("shield_always", isEng))
            if (state.isHourlyLimitEnabled) add(AppStrings.get("shield_hourly", isEng))
            if (state.activeScheduledInterval != null) add(AppStrings.get("shield_schedule", isEng))
        }
    }

    val isProtected = state.isFocusActive || activeShieldModes.isNotEmpty()
    val pulseTransition = rememberInfiniteTransition(label = "liveDotPulse")
    val pulseAlpha by pulseTransition.animateFloat(
        initialValue = 0.35f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulseAlpha"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Minimal Top Screen Header with Live Status Pill
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "Enigma Focus",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = EnigmaColors.TextPrimary
            )

            val pillLabel = when {
                state.isFocusActive -> AppStrings.get("status_pill_focusing", isEng)
                activeShieldModes.isNotEmpty() -> AppStrings.get("status_pill_shield", isEng)
                else -> AppStrings.get("status_pill_idle", isEng)
            }
            val pillContainer = when {
                state.isFocusActive -> EnigmaColors.FocusGreenTint
                activeShieldModes.isNotEmpty() -> EnigmaColors.FocusGreenTintSubtle
                else -> EnigmaColors.Surface
            }
            val pillBorder = when {
                state.isFocusActive -> EnigmaColors.BorderActive
                activeShieldModes.isNotEmpty() -> EnigmaColors.BorderActive.copy(alpha = 0.5f)
                else -> EnigmaColors.BorderSubtle
            }
            val dotColor = if (isProtected) EnigmaColors.FocusGreenLight else EnigmaColors.TextMuted

            Surface(
                color = pillContainer,
                shape = RoundedCornerShape(999.dp),
                border = BorderStroke(1.dp, pillBorder)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 11.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(7.dp)
                            .alpha(if (isProtected) pulseAlpha else 1f)
                            .clip(CircleShape)
                            .background(dotColor)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = pillLabel,
                        color = if (isProtected) EnigmaColors.FocusGreenPale else EnigmaColors.TextSecondary,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }

        // Warning banner if permissions are missing or accessibility service was stopped by OS
        val isAccessibilityHealthy = state.isAccessibilityEnabled && state.isAccessibilityConnected
        if (!isAccessibilityHealthy || !state.hasSecureSettingsPermission) {
            val warningTitle = when {
                !state.isAccessibilityEnabled -> if (isEng) "Accessibility Service disabled" else "Accesibilidad desactivada"
                !state.isAccessibilityConnected -> if (isEng) "Accessibility Service stopped by system" else "Servicio de Accesibilidad detenido por el sistema"
                else -> if (isEng) "ADB Permission required for Grayscale" else "Permiso ADB pendiente para Escala de Grises"
            }
            val warningSubtitle = when {
                state.isAccessibilityEnabled && !state.isAccessibilityConnected ->
                    if (isEng) "Tap to re-enable Accessibility so blocking resumes." else "Toca para reactivar Accesibilidad y reanudar el bloqueo."
                else ->
                    if (isEng) "Tap to open system settings & diagnostics." else "Toca para revisar la configuración de permisos."
            }
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 14.dp)
                    .clickable { onNavigateToSettings() },
                colors = CardDefaults.cardColors(containerColor = EnigmaColors.DangerTint),
                border = BorderStroke(1.dp, EnigmaColors.BorderDanger.copy(alpha = 0.7f)),
                shape = RoundedCornerShape(14.dp)
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Warning,
                        contentDescription = null,
                        tint = EnigmaColors.DangerRedSoft,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = warningTitle,
                            color = EnigmaColors.DangerRedSoft,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                        Text(
                            text = warningSubtitle,
                            color = EnigmaColors.TextSecondary,
                            fontSize = 12.sp
                        )
                    }
                }
            }
        }

        // Active Scheduled Interval Live Alert
        if (state.activeScheduledInterval != null) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 14.dp),
                colors = CardDefaults.cardColors(containerColor = EnigmaColors.FocusGreenTint),
                border = BorderStroke(1.dp, EnigmaColors.BorderActive.copy(alpha = 0.7f)),
                shape = RoundedCornerShape(14.dp)
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Schedule,
                        contentDescription = null,
                        tint = EnigmaColors.FocusGreenLight,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = AppStrings.get("active_interval_alert", isEng),
                            color = EnigmaColors.FocusGreenLight,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                        Text(
                            text = "${getLocalizedIntervalLabel(state.activeScheduledInterval.label, isEng)} (${state.activeScheduledInterval.formattedTimeRange()})",
                            color = EnigmaColors.TextPrimary,
                            fontSize = 13.sp
                        )
                    }
                }
            }
        }

        // Hero Focus Card
        val activeBgColor by animateColorAsState(
            targetValue = if (state.isFocusActive) EnigmaColors.FocusGreenTint else EnigmaColors.Surface,
            label = "activeBgColor"
        )
        val activeBorderColor by animateColorAsState(
            targetValue = when {
                state.isFocusActive -> EnigmaColors.BorderActive
                activeShieldModes.isNotEmpty() -> EnigmaColors.BorderMuted
                else -> EnigmaColors.BorderSubtle
            },
            label = "activeBorderColor"
        )

        val totalMillis = (state.selectedDurationMinutes * 60_000L).coerceAtLeast(1L)
        val targetProgress = when {
            !state.isFocusActive -> 0f
            state.remainingMillis > 0L -> (state.remainingMillis.toFloat() / totalMillis.toFloat()).coerceIn(0f, 1f)
            else -> 1f
        }
        val animatedProgress by animateFloatAsState(
            targetValue = targetProgress,
            animationSpec = tween(durationMillis = 350),
            label = "timerRingProgress"
        )

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = activeBgColor),
            border = BorderStroke(1.dp, activeBorderColor)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        if (state.isFocusActive) {
                            Brush.radialGradient(
                                colors = listOf(
                                    EnigmaColors.FocusGreen.copy(alpha = 0.16f),
                                    Color.Transparent
                                ),
                                radius = 520f
                            )
                        } else {
                            Brush.verticalGradient(
                                colors = listOf(Color.Transparent, Color.Transparent)
                            )
                        }
                    )
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Idle Shield Status Pill so user knows protection is active even without a timed session
                    if (!state.isFocusActive && activeShieldModes.isNotEmpty()) {
                        Surface(
                            color = EnigmaColors.FocusGreenTintSubtle,
                            shape = RoundedCornerShape(999.dp),
                            border = BorderStroke(1.dp, EnigmaColors.BorderActive.copy(alpha = 0.55f)),
                            modifier = Modifier.padding(bottom = 16.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Shield,
                                    contentDescription = null,
                                    tint = EnigmaColors.FocusGreenLight,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "${AppStrings.get("shield_status_active", isEng)} · ${activeShieldModes.joinToString(" · ")}",
                                    color = EnigmaColors.FocusGreenPale,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }

                    // Hero Timer Circle with Grayscale-Friendly Progress Ring
                    Box(
                        modifier = Modifier.size(160.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        val trackColor = if (state.isFocusActive) {
                            EnigmaColors.FocusGreenDark.copy(alpha = 0.45f)
                        } else {
                            EnigmaColors.BorderSubtle
                        }
                        val arcColor = EnigmaColors.FocusGreenLight

                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val strokeWidth = 7.dp.toPx()
                            drawArc(
                                color = trackColor,
                                startAngle = -90f,
                                sweepAngle = 360f,
                                useCenter = false,
                                style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                            )
                            if (animatedProgress > 0f) {
                                drawArc(
                                    color = arcColor,
                                    startAngle = -90f,
                                    sweepAngle = 360f * animatedProgress,
                                    useCenter = false,
                                    style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                                )
                            }
                        }

                        Box(
                            modifier = Modifier
                                .size(136.dp)
                                .clip(CircleShape)
                                .background(if (state.isFocusActive) EnigmaColors.FocusGreenDark else EnigmaColors.SurfaceElevated),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                if (state.isFocusActive) {
                                    val formattedTime = if (state.remainingMillis > 0) {
                                        val hours = TimeUnit.MILLISECONDS.toHours(state.remainingMillis)
                                        val minutes = TimeUnit.MILLISECONDS.toMinutes(state.remainingMillis) % 60
                                        val seconds = TimeUnit.MILLISECONDS.toSeconds(state.remainingMillis) % 60
                                        if (hours > 0) {
                                            String.format(Locale.getDefault(), "%02d:%02d:%02d", hours, minutes, seconds)
                                        } else {
                                            String.format(Locale.getDefault(), "%02d:%02d", minutes, seconds)
                                        }
                                    } else {
                                        "ACTIVE"
                                    }
                                    Text(
                                        text = formattedTime,
                                        style = TextStyle(
                                            fontSize = if (state.remainingMillis >= 3600000L) 22.sp else 28.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color.White,
                                            fontFeatureSettings = "tnum"
                                        )
                                    )
                                    Text(
                                        text = AppStrings.get("in_concentration", isEng),
                                        fontSize = 12.sp,
                                        color = EnigmaColors.FocusGreenPale
                                    )
                                } else {
                                    val durationLabel = if (state.selectedDurationMinutes >= 60) {
                                        val h = state.selectedDurationMinutes / 60
                                        val m = state.selectedDurationMinutes % 60
                                        if (m == 0) "$h h" else "$h h $m m"
                                    } else {
                                        "${state.selectedDurationMinutes} min"
                                    }
                                    Icon(
                                        imageVector = if (state.selectedDurationMinutes >= 480) Icons.Default.Work else Icons.Default.Timer,
                                        contentDescription = null,
                                        tint = if (state.selectedDurationMinutes >= 480) EnigmaColors.FocusGreenLight else EnigmaColors.TextSecondary,
                                        modifier = Modifier.size(34.dp)
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = durationLabel,
                                        style = TextStyle(
                                            fontSize = 22.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = EnigmaColors.TextPrimary,
                                            fontFeatureSettings = "tnum"
                                        )
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(18.dp))

                    Text(
                        text = if (state.isFocusActive) AppStrings.get("focus_active_title", isEng) else AppStrings.get("focus_inactive_title", isEng),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = EnigmaColors.TextPrimary
                    )

                    Text(
                        text = if (state.isFocusActive)
                            AppStrings.get("focus_active_subtitle", isEng)
                        else
                            AppStrings.get("focus_inactive_subtitle", isEng),
                        style = MaterialTheme.typography.bodyMedium,
                        color = EnigmaColors.TextSecondary,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(top = 6.dp)
                    )

                    Spacer(modifier = Modifier.height(20.dp))

                    // Start / Stop Main Button (explicit high-contrast white foreground)
                    if (state.isFocusActive) {
                        Button(
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                viewModel.stopFocusSession()
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = EnigmaColors.DangerRed,
                                contentColor = Color.White
                            )
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Stop, contentDescription = null, tint = Color.White)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = AppStrings.get("btn_stop_session", isEng),
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                            }
                        }
                    } else {
                        val buttonText = if (state.selectedDurationMinutes >= 60) {
                            val h = state.selectedDurationMinutes / 60
                            val m = state.selectedDurationMinutes % 60
                            val hrWord = if (isEng) (if (h == 1) "Hour" else "Hours") else (if (h == 1) "Hora" else "Horas")
                            if (m == 0) "${AppStrings.get("btn_start_session", isEng)} ($h $hrWord)" else "${AppStrings.get("btn_start_session", isEng)} ($h h $m m)"
                        } else {
                            "${AppStrings.get("btn_start_session", isEng)} (${state.selectedDurationMinutes} min)"
                        }

                        Button(
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                viewModel.startFocusSession()
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = EnigmaColors.FocusGreen,
                                contentColor = Color.White
                            )
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.PlayArrow, contentDescription = null, tint = Color.White)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = buttonText,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                            }
                        }
                    }
                }
            }
        }

        // Compact Duration Presets (grayscale-safe borders, single-line centered labels)
        AnimatedVisibility(visible = !state.isFocusActive) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf(
                    25 to AppStrings.get("min_25", isEng),
                    60 to AppStrings.get("hr_1", isEng),
                    240 to AppStrings.get("hr_4", isEng),
                    540 to AppStrings.get("hr_9_workday", isEng)
                ).forEach { (mins, label) ->
                    val isSelected = state.selectedDurationMinutes == mins
                    FilterChip(
                        selected = isSelected,
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            viewModel.setDuration(mins)
                        },
                        label = {
                            Text(
                                text = label,
                                fontSize = 13.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                maxLines = 1,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.fillMaxWidth()
                            )
                        },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = isSelected,
                            borderColor = EnigmaColors.BorderSubtle,
                            selectedBorderColor = EnigmaColors.FocusGreenPale,
                            borderWidth = 1.dp,
                            selectedBorderWidth = 1.5.dp
                        ),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = EnigmaColors.FocusGreenDark,
                            selectedLabelColor = Color.White,
                            containerColor = EnigmaColors.Surface,
                            labelColor = EnigmaColors.TextSecondary
                        )
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(18.dp))

        // Scheduled Focus Intervals Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = EnigmaColors.Surface),
            border = BorderStroke(1.dp, EnigmaColors.BorderSubtle)
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = AppStrings.get("intervals_card_title", isEng),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = EnigmaColors.TextPrimary
                        )
                        Text(
                            text = AppStrings.get("intervals_card_subtitle", isEng),
                            color = EnigmaColors.TextMuted,
                            fontSize = 12.sp
                        )
                    }

                    IconButton(onClick = { isCreatingNewInterval = true }) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = AppStrings.get("btn_add_interval", isEng),
                            tint = EnigmaColors.FocusGreenLight
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                state.scheduledIntervals.forEach { interval ->
                    val isCurrentActive = interval.isCurrentlyActive()
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                            .clickable { intervalToEdit = interval },
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (isCurrentActive) EnigmaColors.FocusGreenTint else EnigmaColors.SurfaceElevated
                        ),
                        border = BorderStroke(
                            width = 1.dp,
                            color = if (isCurrentActive) EnigmaColors.BorderActive else EnigmaColors.BorderSubtle
                        )
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = getLocalizedIntervalLabel(interval.label, isEng),
                                        fontWeight = FontWeight.Bold,
                                        color = if (interval.isEnabled) EnigmaColors.TextPrimary else EnigmaColors.TextSecondary,
                                        fontSize = 15.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f, fill = false)
                                    )
                                    if (isCurrentActive) {
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(4.dp))
                                                .background(EnigmaColors.FocusGreenDark)
                                                .padding(horizontal = 6.dp, vertical = 2.dp)
                                        ) {
                                            Text(
                                                text = AppStrings.get("badge_in_progress", isEng),
                                                color = Color.White,
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(4.dp))

                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Default.Alarm,
                                        contentDescription = null,
                                        tint = if (isCurrentActive) EnigmaColors.FocusGreenLight else EnigmaColors.TextSecondary,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = interval.formattedTimeRange(),
                                        style = TextStyle(
                                            color = if (isCurrentActive) EnigmaColors.FocusGreenLight else EnigmaColors.TextSecondary,
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            fontFeatureSettings = "tnum"
                                        )
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "• ${interval.formattedDays(isEng)}",
                                        color = EnigmaColors.TextMuted,
                                        fontSize = 12.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.width(10.dp))

                            Switch(
                                checked = interval.isEnabled,
                                onCheckedChange = {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    viewModel.toggleInterval(interval.id)
                                },
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = Color.White,
                                    checkedTrackColor = EnigmaColors.FocusGreen,
                                    uncheckedThumbColor = EnigmaColors.TextSecondary,
                                    uncheckedTrackColor = EnigmaColors.Surface
                                )
                            )
                        }
                    }
                }

                // Clean empty state + CTA when there are no schedules yet
                if (state.scheduledIntervals.isEmpty()) {
                    Text(
                        text = AppStrings.get("intervals_empty_hint", isEng),
                        color = EnigmaColors.TextMuted,
                        fontSize = 13.sp,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp)
                    )
                    OutlinedButton(
                        onClick = { isCreatingNewInterval = true },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, EnigmaColors.BorderActive.copy(alpha = 0.6f))
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null, tint = EnigmaColors.FocusGreenLight)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(AppStrings.get("btn_add_interval", isEng), color = EnigmaColors.FocusGreenLight)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(18.dp))

        // Direct Controls Card (full-row clickable toggles, consistent icon states, hairline dividers)
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = EnigmaColors.Surface),
            border = BorderStroke(1.dp, EnigmaColors.BorderSubtle)
        ) {
            Column(modifier = Modifier.padding(horizontal = 18.dp, vertical = 16.dp)) {
                Text(
                    text = AppStrings.get("phone_controls_title", isEng),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = EnigmaColors.TextPrimary,
                    modifier = Modifier.padding(bottom = 8.dp)
                )

                // 1. DIRECT Manual Grayscale Toggle
                ControlToggleRow(
                    icon = Icons.Default.ColorLens,
                    title = AppStrings.get("grayscale_mode_title", isEng),
                    subtitle = if (state.isGrayscaleActive) AppStrings.get("grayscale_mode_active", isEng) else AppStrings.get("grayscale_mode_inactive", isEng),
                    subtitleColor = if (state.isGrayscaleActive) EnigmaColors.FocusGreenLight else EnigmaColors.TextMuted,
                    checked = state.isGrayscaleActive,
                    activeIconContainer = EnigmaColors.FocusGreenDark,
                    activeIconTint = Color.White,
                    activeTrackColor = EnigmaColors.FocusGreen,
                    onCheckedChange = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        if (state.hasSecureSettingsPermission) {
                            viewModel.toggleGrayscale()
                        } else {
                            onNavigateToSettings()
                        }
                    }
                )

                HorizontalDivider(color = EnigmaColors.BorderSubtle.copy(alpha = 0.7f))

                // 2. Auto Grayscale Option on Focus Start
                ControlToggleRow(
                    icon = Icons.Default.Timer,
                    title = AppStrings.get("auto_grayscale_title", isEng),
                    subtitle = AppStrings.get("auto_grayscale_desc", isEng),
                    checked = state.isAutoGrayscaleEnabled,
                    activeIconContainer = EnigmaColors.FocusGreenTint,
                    activeIconTint = EnigmaColors.FocusGreenLight,
                    activeTrackColor = EnigmaColors.FocusGreen,
                    onCheckedChange = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        viewModel.setAutoGrayscale(it)
                    }
                )

                HorizontalDivider(color = EnigmaColors.BorderSubtle.copy(alpha = 0.7f))

                // 3. Strict Mode (No breaks)
                ControlToggleRow(
                    icon = Icons.Default.Security,
                    title = AppStrings.get("strict_mode_title", isEng),
                    subtitle = AppStrings.get("strict_mode_desc", isEng),
                    checked = state.isStrictModeEnabled,
                    activeIconContainer = EnigmaColors.WarningTint,
                    activeIconTint = EnigmaColors.WarningAmberSoft,
                    activeTrackColor = EnigmaColors.WarningAmber,
                    onCheckedChange = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        viewModel.setStrictMode(it)
                    }
                )

                HorizontalDivider(color = EnigmaColors.BorderSubtle.copy(alpha = 0.7f))

                // 4. Always Block Switch
                ControlToggleRow(
                    icon = Icons.Default.Block,
                    title = AppStrings.get("always_block_title", isEng),
                    subtitle = AppStrings.get("always_block_desc", isEng),
                    checked = state.isAlwaysBlockEnabled,
                    activeIconContainer = EnigmaColors.DangerTint,
                    activeIconTint = EnigmaColors.DangerRedSoft,
                    activeTrackColor = EnigmaColors.FocusGreen,
                    onCheckedChange = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        viewModel.setAlwaysBlock(it)
                    }
                )

                HorizontalDivider(color = EnigmaColors.BorderSubtle.copy(alpha = 0.7f))

                // 5. 1 Min / Hour Limit per App Switch + Visual Daily Quota Bar
                val quotaFraction = (state.dailyUsedMinutes.toFloat() / AppPreferences.MAX_DAILY_UNLOCK_MINUTES.toFloat()).coerceIn(0f, 1f)
                val quotaExhausted = state.dailyUsedMinutes >= AppPreferences.MAX_DAILY_UNLOCK_MINUTES
                ControlToggleRow(
                    icon = Icons.Default.Timer,
                    title = AppStrings.get("hourly_limit_title", isEng),
                    subtitle = AppStrings.get("hourly_limit_desc", isEng),
                    extraLine = if (state.isHourlyLimitEnabled) {
                        String.format(
                            AppStrings.get("daily_usage_counter", isEng),
                            state.dailyUsedMinutes,
                            AppPreferences.MAX_DAILY_UNLOCK_MINUTES
                        )
                    } else null,
                    extraLineColor = if (quotaExhausted) EnigmaColors.DangerRedSoft else EnigmaColors.FocusGreenLight,
                    progressFraction = if (state.isHourlyLimitEnabled) quotaFraction else null,
                    progressColor = if (quotaExhausted) EnigmaColors.DangerRedSoft else EnigmaColors.FocusGreenLight,
                    checked = state.isHourlyLimitEnabled,
                    activeIconContainer = EnigmaColors.FocusGreenTint,
                    activeIconTint = EnigmaColors.FocusGreenLight,
                    activeTrackColor = EnigmaColors.FocusGreen,
                    onCheckedChange = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        viewModel.setHourlyLimit(it)
                    }
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))
    }

    // Interval Edit / Create Dialog (with crisp single-row 7-day selector + quick presets)
    if (isCreatingNewInterval || intervalToEdit != null) {
        val initial = intervalToEdit ?: FocusInterval(
            label = if (isEng) "Work Schedule" else "Nuevo Horario",
            startHour = 7,
            startMinute = 30,
            endHour = 16,
            endMinute = 30,
            isEnabled = true
        )

        var label by remember { mutableStateOf(initial.label) }
        var startHour by remember { mutableStateOf(initial.startHour) }
        var startMinute by remember { mutableStateOf(initial.startMinute) }
        var endHour by remember { mutableStateOf(initial.endHour) }
        var endMinute by remember { mutableStateOf(initial.endMinute) }
        var selectedDays by remember { mutableStateOf(initial.daysOfWeek) }

        val daysList = listOf(
            Calendar.MONDAY to (if (isEng) "M" else "L"),
            Calendar.TUESDAY to (if (isEng) "T" else "M"),
            Calendar.WEDNESDAY to (if (isEng) "W" else "X"),
            Calendar.THURSDAY to (if (isEng) "T" else "J"),
            Calendar.FRIDAY to (if (isEng) "F" else "V"),
            Calendar.SATURDAY to (if (isEng) "S" else "S"),
            Calendar.SUNDAY to (if (isEng) "S" else "D")
        )
        val weekdays = setOf(
            Calendar.MONDAY, Calendar.TUESDAY, Calendar.WEDNESDAY, Calendar.THURSDAY, Calendar.FRIDAY
        )
        val allDays = weekdays + setOf(Calendar.SATURDAY, Calendar.SUNDAY)
        val weekends = setOf(Calendar.SATURDAY, Calendar.SUNDAY)

        AlertDialog(
            onDismissRequest = {
                isCreatingNewInterval = false
                intervalToEdit = null
            },
            title = {
                Text(
                    text = if (intervalToEdit != null) (if (isEng) "Edit Interval" else "Editar Intervalo") else (if (isEng) "New Interval" else "Nuevo Intervalo"),
                    fontWeight = FontWeight.Bold,
                    color = EnigmaColors.TextPrimary
                )
            },
            text = {
                Column(modifier = Modifier.fillMaxWidth()) {
                    OutlinedTextField(
                        value = label,
                        onValueChange = { label = it },
                        label = { Text(if (isEng) "Label (e.g. Workday)" else "Nombre (ej. Jornada)") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = EnigmaColors.FocusGreen,
                            unfocusedBorderColor = EnigmaColors.BorderMuted,
                            focusedTextColor = EnigmaColors.TextPrimary,
                            unfocusedTextColor = EnigmaColors.TextPrimary
                        )
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = if (isEng) "Time Range:" else "Horario de bloqueo:",
                        color = EnigmaColors.TextPrimary,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 14.sp
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        OutlinedButton(
                            onClick = {
                                TimePickerDialog(
                                    context,
                                    { _, h, m ->
                                        startHour = h
                                        startMinute = m
                                    },
                                    startHour,
                                    startMinute,
                                    true
                                ).show()
                            },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, EnigmaColors.BorderMuted)
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(if (isEng) "Start" else "Inicio", fontSize = 11.sp, color = EnigmaColors.TextSecondary)
                                Text(
                                    String.format(Locale.getDefault(), "%02d:%02d", startHour, startMinute),
                                    style = TextStyle(
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = EnigmaColors.FocusGreenLight,
                                        fontFeatureSettings = "tnum"
                                    )
                                )
                            }
                        }

                        Spacer(modifier = Modifier.width(12.dp))

                        OutlinedButton(
                            onClick = {
                                TimePickerDialog(
                                    context,
                                    { _, h, m ->
                                        endHour = h
                                        endMinute = m
                                    },
                                    endHour,
                                    endMinute,
                                    true
                                ).show()
                            },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, EnigmaColors.BorderMuted)
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(if (isEng) "End" else "Fin", fontSize = 11.sp, color = EnigmaColors.TextSecondary)
                                Text(
                                    String.format(Locale.getDefault(), "%02d:%02d", endHour, endMinute),
                                    style = TextStyle(
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = EnigmaColors.FocusGreenLight,
                                        fontFeatureSettings = "tnum"
                                    )
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = if (isEng) "Active Days:" else "Días activos:",
                        color = EnigmaColors.TextPrimary,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 14.sp
                    )
                    Spacer(modifier = Modifier.height(10.dp))

                    // Single-row 7 circular day pills
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        daysList.forEach { (dayCode, dayInitial) ->
                            val isSelected = selectedDays.contains(dayCode)
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .background(if (isSelected) EnigmaColors.FocusGreenDark else EnigmaColors.SurfaceElevated)
                                    .border(
                                        width = if (isSelected) 1.5.dp else 1.dp,
                                        color = if (isSelected) EnigmaColors.FocusGreenPale else EnigmaColors.BorderSubtle,
                                        shape = CircleShape
                                    )
                                    .clickable {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        selectedDays = if (isSelected) selectedDays - dayCode else selectedDays + dayCode
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = dayInitial,
                                    color = if (isSelected) Color.White else EnigmaColors.TextSecondary,
                                    fontSize = 12.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Quick day presets
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        listOf(
                            AppStrings.get("mon_to_fri", isEng) to weekdays,
                            AppStrings.get("all_days", isEng) to allDays,
                            AppStrings.get("weekends", isEng) to weekends
                        ).forEach { (presetLabel, presetSet) ->
                            val matches = selectedDays == presetSet
                            Surface(
                                color = if (matches) EnigmaColors.FocusGreenTint else EnigmaColors.SurfaceElevated,
                                shape = RoundedCornerShape(8.dp),
                                border = BorderStroke(
                                    1.dp,
                                    if (matches) EnigmaColors.BorderActive else EnigmaColors.BorderSubtle
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        selectedDays = presetSet
                                    }
                            ) {
                                Text(
                                    text = presetLabel,
                                    color = if (matches) EnigmaColors.FocusGreenPale else EnigmaColors.TextSecondary,
                                    fontSize = 10.sp,
                                    fontWeight = if (matches) FontWeight.Bold else FontWeight.Medium,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val finalInterval = initial.copy(
                            label = label.ifBlank { if (isEng) "Workday Shift" else "Jornada Laboral" },
                            startHour = startHour,
                            startMinute = startMinute,
                            endHour = endHour,
                            endMinute = endMinute,
                            daysOfWeek = if (selectedDays.isEmpty()) weekdays else selectedDays,
                            isEnabled = true
                        )
                        viewModel.addOrUpdateInterval(finalInterval)
                        isCreatingNewInterval = false
                        intervalToEdit = null
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = EnigmaColors.FocusGreen,
                        contentColor = Color.White
                    )
                ) {
                    Text(if (isEng) "Save" else "Guardar", color = Color.White, fontWeight = FontWeight.SemiBold)
                }
            },
            dismissButton = {
                Row {
                    if (intervalToEdit != null) {
                        TextButton(
                            onClick = {
                                intervalToEdit?.let { viewModel.removeInterval(it.id) }
                                isCreatingNewInterval = false
                                intervalToEdit = null
                            }
                        ) {
                            Text(if (isEng) "Delete" else "Eliminar", color = EnigmaColors.DangerRedSoft)
                        }
                    }
                    TextButton(
                        onClick = {
                            isCreatingNewInterval = false
                            intervalToEdit = null
                        }
                    ) {
                        Text(AppStrings.get("btn_cancel", isEng), color = EnigmaColors.TextSecondary)
                    }
                }
            },
            containerColor = EnigmaColors.Surface
        )
    }
}

@Composable
private fun ControlToggleRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    checked: Boolean,
    activeIconContainer: Color,
    activeIconTint: Color,
    activeTrackColor: Color,
    subtitleColor: Color = EnigmaColors.TextMuted,
    extraLine: String? = null,
    extraLineColor: Color = EnigmaColors.FocusGreenLight,
    progressFraction: Float? = null,
    progressColor: Color = EnigmaColors.FocusGreenLight,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .clickable { onCheckedChange(!checked) }
            .padding(vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(if (checked) activeIconContainer else EnigmaColors.SurfaceElevated),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (checked) activeIconTint else EnigmaColors.TextMuted,
                modifier = Modifier.size(21.dp)
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                fontWeight = FontWeight.SemiBold,
                color = EnigmaColors.TextPrimary,
                fontSize = 15.sp
            )
            Text(
                text = subtitle,
                color = subtitleColor,
                fontSize = 12.sp,
                fontWeight = if (subtitleColor != EnigmaColors.TextMuted) FontWeight.SemiBold else FontWeight.Normal
            )
            if (extraLine != null) {
                Text(
                    text = extraLine,
                    style = TextStyle(
                        color = extraLineColor,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        fontFeatureSettings = "tnum"
                    ),
                    modifier = Modifier.padding(top = 3.dp)
                )
            }
            if (progressFraction != null) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 5.dp, end = 8.dp)
                        .height(4.dp)
                        .clip(RoundedCornerShape(999.dp))
                        .background(EnigmaColors.SurfaceElevated)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(progressFraction.coerceIn(0f, 1f))
                            .fillMaxHeight()
                            .clip(RoundedCornerShape(999.dp))
                            .background(progressColor)
                    )
                }
            }
        }
        Spacer(modifier = Modifier.width(8.dp))
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = activeTrackColor,
                uncheckedThumbColor = EnigmaColors.TextSecondary,
                uncheckedTrackColor = EnigmaColors.SurfaceElevated
            )
        )
    }
}

fun getLocalizedIntervalLabel(label: String, isEnglish: Boolean): String {
    val l = label.lowercase()
    return when {
        l.contains("workday") || l.contains("jornada") || l.contains("laboral") || l.contains("trabajo") -> {
            AppStrings.get("interval_workday_label", isEnglish)
        }
        l.contains("sleep") || l.contains("dormir") || l.contains("descanso") || l.contains("sueño") || l.contains("noche") || l.contains("rest") -> {
            AppStrings.get("interval_sleep_label", isEnglish)
        }
        l.contains("vespertino") || l.contains("evening") -> {
            if (isEnglish) "Evening Study" else "Estudio Vespertino"
        }
        else -> label
    }
}
