package com.example.enigmafocus.ui.block

import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.HourglassTop
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.SelfImprovement
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.enigmafocus.data.AppPreferences
import com.example.enigmafocus.data.AppStrings
import com.example.enigmafocus.service.FocusAccessibilityService
import com.example.enigmafocus.theme.EnigmaColors
import com.example.enigmafocus.theme.EnigmaFocusTheme
import kotlinx.coroutines.delay

class BlockActivity : ComponentActivity() {

    companion object {
        const val EXTRA_BLOCKED_PACKAGE = "blocked_package"
        @Volatile
        var isBlockScreenShowing = false
        @Volatile
        var currentBlockedPackage = ""
    }

    private val blockedPkgState = mutableStateOf("")
    private val appNameState = mutableStateOf("")
    private val sessionCounter = mutableIntStateOf(0)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        AppPreferences.init(applicationContext)

        updatePackageFromIntent(intent)

        setContent {
            EnigmaFocusTheme(darkTheme = true) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = EnigmaColors.BlockBackground
                ) {
                    key(sessionCounter.intValue) {
                        DirectBreathingBlockScreen(
                            appName = appNameState.value,
                            packageName = blockedPkgState.value,
                            onGoHome = {
                                goToHomeScreen()
                            },
                            onUnlockTemporary = {
                                AppPreferences.setTemporaryWhitelist(blockedPkgState.value, 1)
                                FocusAccessibilityService.clearDebounce()
                                finishAndRemoveTask()
                            }
                        )
                    }
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        updatePackageFromIntent(intent)
        sessionCounter.intValue++
    }

    private fun updatePackageFromIntent(intent: Intent?) {
        val pkg = intent?.getStringExtra(EXTRA_BLOCKED_PACKAGE) ?: ""
        blockedPkgState.value = pkg
        appNameState.value = try {
            val appInfo = packageManager.getApplicationInfo(pkg, 0)
            packageManager.getApplicationLabel(appInfo).toString()
        } catch (e: PackageManager.NameNotFoundException) {
            pkg.ifEmpty { "Esta aplicación" }
        }
    }

    private fun goToHomeScreen() {
        FocusAccessibilityService.clearDebounce()
        val homeIntent = Intent(Intent.ACTION_MAIN).apply {
            addCategory(Intent.CATEGORY_HOME)
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        startActivity(homeIntent)
        finishAndRemoveTask()
    }

    override fun onResume() {
        super.onResume()
        if (AppPreferences.isTemporarilyWhitelisted(blockedPkgState.value)) {
            finishAndRemoveTask()
            return
        }
        currentBlockedPackage = blockedPkgState.value
        isBlockScreenShowing = true
    }

    override fun onPause() {
        super.onPause()
        isBlockScreenShowing = false
    }

    override fun onDestroy() {
        isBlockScreenShowing = false
        currentBlockedPackage = ""
        FocusAccessibilityService.clearDebounce()
        super.onDestroy()
    }

    @Deprecated("Deprecated in Java")
    override fun onBackPressed() {
        goToHomeScreen()
    }
}

@Composable
fun DirectBreathingBlockScreen(
    appName: String,
    packageName: String,
    onGoHome: () -> Unit,
    onUnlockTemporary: () -> Unit
) {
    val isEng = AppPreferences.isEnglish()
    val isStrict = AppPreferences.isStrictModeEnabled()
    val isHourlyLimitOn = AppPreferences.isHourlyLimitEnabled()

    var remainingCooldownMillis by remember(packageName) {
        mutableLongStateOf(AppPreferences.getRemainingHourlyCooldownMillis(packageName))
    }
    var dailyUsedMinutes by remember(packageName) {
        mutableIntStateOf(AppPreferences.getDailyUsedMinutes())
    }
    var remainingDailyResetMillis by remember(packageName) {
        mutableLongStateOf(AppPreferences.getRemainingDailyCapResetMillis())
    }

    LaunchedEffect(key1 = packageName) {
        while (true) {
            val now = System.currentTimeMillis()
            remainingCooldownMillis = AppPreferences.getRemainingHourlyCooldownMillis(packageName, now)
            dailyUsedMinutes = AppPreferences.getDailyUsedMinutes(now)
            remainingDailyResetMillis = AppPreferences.getRemainingDailyCapResetMillis(now)
            delay(1000L)
        }
    }

    val isDailyCapReached = isHourlyLimitOn && dailyUsedMinutes >= AppPreferences.MAX_DAILY_UNLOCK_MINUTES
    val canUnlock = !isStrict && !isDailyCapReached && remainingCooldownMillis == 0L

    var secondsLeft by rememberSaveable(packageName) { mutableIntStateOf(10) }
    var breathingPhase by rememberSaveable(packageName) { mutableStateOf(if (isEng) "Inhale deeply through your nose" else "Inhala profundamente por la nariz") }

    LaunchedEffect(key1 = packageName, key2 = canUnlock) {
        if (!canUnlock) {
            secondsLeft = 10
            return@LaunchedEffect
        }
        val startTime = System.currentTimeMillis()
        while (true) {
            val elapsed = (System.currentTimeMillis() - startTime) / 1000
            val remaining = (10 - elapsed).coerceAtLeast(0).toInt()
            secondsLeft = remaining
            breathingPhase = when (remaining) {
                in 8..10 -> if (isEng) "Inhale deeply through your nose" else "Inhala profundamente por la nariz"
                in 5..7 -> if (isEng) "Hold your breath calmly" else "Sostén el aire con calma"
                in 1..4 -> if (isEng) "Exhale slowly and release tension" else "Exhala suavemente y suelta tensión"
                else -> if (isEng) "Take a conscious choice" else "Toma una decisión consciente"
            }
            if (remaining <= 0) break
            delay(250)
        }
    }

    val infiniteTransition = rememberInfiniteTransition(label = "breathe")
    val breatheScale by infiniteTransition.animateFloat(
        initialValue = 0.88f,
        targetValue = 1.15f,
        animationSpec = infiniteRepeatable(
            animation = tween(4000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "breatheScale"
    )

    val cooldownMinutes = ((remainingCooldownMillis + 59_999L) / 60_000L).coerceAtLeast(1L)
    val headerTitle = when {
        isStrict -> AppStrings.get("block_strict_title", isEng)
        isDailyCapReached -> AppStrings.get("block_daily_used_title", isEng)
        remainingCooldownMillis > 0L -> AppStrings.get("block_hourly_used_title", isEng)
        else -> AppStrings.get("block_breathe_title", isEng)
    }
    val headerSubtitle = when {
        isStrict -> AppStrings.get("block_strict_subtitle", isEng)
        isDailyCapReached -> String.format(
            AppStrings.get("block_daily_used_subtitle", isEng),
            AppPreferences.MAX_DAILY_UNLOCK_MINUTES
        )
        remainingCooldownMillis > 0L -> String.format(
            AppStrings.get("block_hourly_used_subtitle", isEng),
            appName,
            cooldownMinutes
        )
        else -> AppStrings.get("block_breathe_subtitle", isEng)
    }

    val haptic = LocalHapticFeedback.current
    Column(
        modifier = Modifier
            .fillMaxSize()
            .safeDrawingPadding()
            .padding(horizontal = 24.dp, vertical = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        // Top App Header
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(top = 12.dp)
        ) {
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = if (canUnlock) EnigmaColors.FocusGreenTint else EnigmaColors.WarningTint
                ),
                border = BorderStroke(
                    width = 1.dp,
                    color = if (canUnlock) EnigmaColors.BorderActive.copy(alpha = 0.6f) else EnigmaColors.BorderWarning.copy(alpha = 0.6f)
                ),
                shape = RoundedCornerShape(999.dp)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Lock,
                        contentDescription = null,
                        tint = if (canUnlock) EnigmaColors.FocusGreenLight else EnigmaColors.WarningAmberSoft,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "${AppStrings.get("block_access_to", isEng)} $appName",
                        color = if (canUnlock) EnigmaColors.FocusGreenPale else EnigmaColors.WarningAmberPale,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = headerTitle,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                textAlign = TextAlign.Center
            )

            Text(
                text = headerSubtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = Color(0xFF8E8E8E),
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(top = 4.dp)
            )
        }

        // Center Area: Breathing Bubble with 10s countdown ring when unlock is available; otherwise clear locked timer/shield
        val ambientGlowColor = when {
            canUnlock -> EnigmaColors.FocusGreen.copy(alpha = 0.14f)
            isStrict || isDailyCapReached -> EnigmaColors.DangerRedSoft.copy(alpha = 0.12f)
            else -> EnigmaColors.WarningAmberSoft.copy(alpha = 0.12f)
        }
        val ringProgress by animateFloatAsState(
            targetValue = (secondsLeft / 10f).coerceIn(0f, 1f),
            animationSpec = tween(durationMillis = 300),
            label = "breatheRingProgress"
        )

        if (canUnlock) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.padding(vertical = 12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(236.dp)
                        .background(
                            Brush.radialGradient(
                                colors = listOf(ambientGlowColor, Color.Transparent)
                            ),
                            shape = CircleShape
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    // Outer pulsating halo
                    Box(
                        modifier = Modifier
                            .size(200.dp)
                            .scale(breatheScale)
                            .clip(CircleShape)
                            .background(EnigmaColors.FocusGreenDark.copy(alpha = 0.25f))
                    )

                    // Middle ring
                    Box(
                        modifier = Modifier
                            .size(152.dp)
                            .scale(breatheScale * 0.92f)
                            .clip(CircleShape)
                            .background(Color(0xFF388E3C).copy(alpha = 0.40f))
                    )

                    // 10-second countdown progress ring around core
                    Canvas(modifier = Modifier.size(126.dp)) {
                        val strokeWidth = 5.dp.toPx()
                        drawArc(
                            color = EnigmaColors.FocusGreenPale.copy(alpha = 0.22f),
                            startAngle = -90f,
                            sweepAngle = 360f,
                            useCenter = false,
                            style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                        )
                        if (ringProgress > 0f) {
                            drawArc(
                                color = EnigmaColors.FocusGreenPale,
                                startAngle = -90f,
                                sweepAngle = 360f * ringProgress,
                                useCenter = false,
                                style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                            )
                        }
                    }

                    // Core Circle
                    Box(
                        modifier = Modifier
                            .size(110.dp)
                            .clip(CircleShape)
                            .background(if (secondsLeft > 0) EnigmaColors.FocusGreen else EnigmaColors.FocusGreenDark),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            if (secondsLeft > 0) {
                                Text(
                                    text = "${secondsLeft}s",
                                    style = TextStyle(
                                        fontSize = 32.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White,
                                        fontFeatureSettings = "tnum"
                                    )
                                )
                                Text(
                                    text = if (isEng) "Breathe" else "Respira",
                                    fontSize = 11.sp,
                                    color = Color(0xFFC8E6C9)
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.Default.CheckCircle,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(42.dp)
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = breathingPhase,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = if (secondsLeft > 0) EnigmaColors.FocusGreenPale else EnigmaColors.FocusGreenLight,
                    textAlign = TextAlign.Center
                )
            }
        } else {
            // Prominent locked centerpiece showing exact remaining time at a glance
            val lockedTint = if (isStrict || isDailyCapReached) EnigmaColors.DangerRedSoft else EnigmaColors.WarningAmberSoft
            val lockedBg = if (isStrict || isDailyCapReached) EnigmaColors.DangerTint else EnigmaColors.WarningTint
            val lockedBorder = if (isStrict || isDailyCapReached) EnigmaColors.BorderDanger else EnigmaColors.BorderWarning

            val centerWaitLabel = when {
                isStrict -> null
                isDailyCapReached -> {
                    val totalMinutes = ((remainingDailyResetMillis + 59_999L) / 60_000L).coerceAtLeast(1L)
                    if (totalMinutes >= 60L) {
                        val h = totalMinutes / 60L
                        val m = totalMinutes % 60L
                        if (m > 0L) "${h}h ${m}m" else "${h}h"
                    } else {
                        "${totalMinutes}m"
                    }
                }
                else -> "${cooldownMinutes}m"
            }

            Box(
                modifier = Modifier
                    .size(200.dp)
                    .background(
                        Brush.radialGradient(colors = listOf(ambientGlowColor, Color.Transparent)),
                        shape = CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(144.dp)
                        .clip(CircleShape)
                        .background(lockedBg)
                        .border(1.5.dp, lockedBorder.copy(alpha = 0.7f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    if (centerWaitLabel != null) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                imageVector = Icons.Default.HourglassTop,
                                contentDescription = null,
                                tint = lockedTint,
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = centerWaitLabel,
                                style = TextStyle(
                                    fontSize = 26.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = EnigmaColors.TextPrimary,
                                    fontFeatureSettings = "tnum"
                                )
                            )
                            Text(
                                text = AppStrings.get("available_in_short", isEng),
                                fontSize = 11.sp,
                                color = lockedTint
                            )
                        }
                    } else {
                        Icon(
                            imageVector = Icons.Default.Shield,
                            contentDescription = null,
                            tint = lockedTint,
                            modifier = Modifier.size(54.dp)
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Action Buttons
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Main Button: Keep Focus (Go Home)
            Button(
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    onGoHome()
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
                    Icon(imageVector = Icons.Default.Home, contentDescription = null, tint = Color.White)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = AppStrings.get("btn_back_to_focus", isEng),
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            if (!isStrict && isHourlyLimitOn) {
                Text(
                    text = String.format(
                        AppStrings.get("daily_usage_counter", isEng),
                        dailyUsedMinutes,
                        AppPreferences.MAX_DAILY_UNLOCK_MINUTES
                    ),
                    color = if (dailyUsedMinutes >= AppPreferences.MAX_DAILY_UNLOCK_MINUTES) EnigmaColors.DangerRedSoft else EnigmaColors.TextSecondary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(bottom = 8.dp)
                )
            }

            if (canUnlock) {
                // Secondary Button: Temporary Unlock (readable contrast even while disabled / in grayscale)
                OutlinedButton(
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        onUnlockTemporary()
                    },
                    enabled = secondsLeft == 0,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(
                        width = 1.dp,
                        color = if (secondsLeft == 0) EnigmaColors.WarningAmberSoft else EnigmaColors.BorderMuted
                    )
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.HourglassTop,
                            contentDescription = null,
                            tint = if (secondsLeft == 0) EnigmaColors.WarningAmberSoft else EnigmaColors.TextDisabled,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (secondsLeft > 0) (if (isEng) "Pause for 1 min (Wait ${secondsLeft}s)" else "Pausa de 1 min (Espera $secondsLeft s)") else AppStrings.get("btn_use_1_min", isEng),
                            style = TextStyle(
                                color = if (secondsLeft == 0) EnigmaColors.WarningAmberSoft else EnigmaColors.TextDisabled,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold,
                                fontFeatureSettings = "tnum"
                            )
                        )
                    }
                }
            } else if (!isStrict && isDailyCapReached) {
                val totalMinutes = ((remainingDailyResetMillis + 59_999L) / 60_000L).coerceAtLeast(1L)
                val resetLabel = if (totalMinutes >= 60L) {
                    val hours = totalMinutes / 60L
                    val minutes = totalMinutes % 60L
                    if (minutes > 0L) "${hours}h ${minutes}m" else "${hours}h"
                } else {
                    "$totalMinutes min"
                }
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color(0xFF2B1818))
                        .padding(horizontal = 12.dp, vertical = 8.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.HourglassTop,
                            contentDescription = null,
                            tint = Color(0xFFFF8A80),
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = String.format(
                                AppStrings.get("daily_cap_reached", isEng),
                                dailyUsedMinutes,
                                AppPreferences.MAX_DAILY_UNLOCK_MINUTES,
                                resetLabel
                            ),
                            color = Color(0xFFFF8A80),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            } else if (!isStrict && remainingCooldownMillis > 0L) {
                val cooldownMinutes = ((remainingCooldownMillis + 59_999L) / 60_000L).coerceAtLeast(1L)
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color(0xFF261E14))
                        .padding(horizontal = 12.dp, vertical = 8.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.HourglassTop,
                            contentDescription = null,
                            tint = Color(0xFFFFB74D),
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = String.format(AppStrings.get("hourly_limit_reached", isEng), cooldownMinutes),
                            color = Color(0xFFFFB74D),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            } else {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color(0xFF221A1A))
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Shield,
                            contentDescription = null,
                            tint = Color(0xFFFF8A80),
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (isEng) "Strict Mode Active: 1-minute unlocks disabled" else "Modo Estricto Activo: desbloqueos de 1 min deshabilitados",
                            color = Color(0xFFFF8A80),
                            fontSize = 12.sp
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}
