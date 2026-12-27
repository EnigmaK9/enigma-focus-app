package com.example.enigmafocus.ui.main

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.Drawable
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.enigmafocus.data.AppInfo
import com.example.enigmafocus.data.AppStrings
import com.example.enigmafocus.theme.EnigmaColors

@Composable
fun AppsScreen(
    state: MainUiState,
    viewModel: MainScreenViewModel
) {
    val isEng = state.isEnglish
    val haptic = LocalHapticFeedback.current
    val showPackageName = state.searchQuery.isNotBlank()
    var showBlockedOnly by rememberSaveable { mutableStateOf(false) }

    val totalBlockedCount = remember(state.installedApps) {
        state.installedApps.count { it.isBlocked }
    }
    val displayedApps = remember(state.filteredApps, showBlockedOnly) {
        if (showBlockedOnly) state.filteredApps.filter { it.isBlocked } else state.filteredApps
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
        // Consistent Minimal Top Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = AppStrings.get("apps_title", isEng),
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = EnigmaColors.TextPrimary
                )
                Text(
                    text = AppStrings.get("apps_subtitle", isEng),
                    color = EnigmaColors.TextMuted,
                    fontSize = 12.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Surface(
                color = if (totalBlockedCount > 0) EnigmaColors.DangerTint else EnigmaColors.Surface,
                shape = RoundedCornerShape(999.dp),
                border = BorderStroke(
                    1.dp,
                    if (totalBlockedCount > 0) EnigmaColors.BorderDanger.copy(alpha = 0.65f) else EnigmaColors.BorderSubtle
                )
            ) {
                Text(
                    text = "$totalBlockedCount",
                    color = if (totalBlockedCount > 0) EnigmaColors.DangerRedSoft else EnigmaColors.TextSecondary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                )
            }
        }

        // Pinned Search Bar
        OutlinedTextField(
            value = state.searchQuery,
            onValueChange = { viewModel.onSearchQueryChange(it) },
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 4.dp),
            placeholder = { Text(AppStrings.get("search_placeholder", isEng), color = EnigmaColors.TextMuted) },
            leadingIcon = {
                Icon(Icons.Default.Search, contentDescription = null, tint = EnigmaColors.TextMuted)
            },
            trailingIcon = {
                if (state.searchQuery.isNotEmpty()) {
                    IconButton(onClick = { viewModel.onSearchQueryChange("") }) {
                        Icon(Icons.Default.Clear, contentDescription = "Clear", tint = EnigmaColors.TextMuted)
                    }
                }
            },
            shape = RoundedCornerShape(14.dp),
            singleLine = true,
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = EnigmaColors.FocusGreen,
                unfocusedBorderColor = EnigmaColors.BorderSubtle,
                focusedContainerColor = EnigmaColors.Surface,
                unfocusedContainerColor = EnigmaColors.Surface,
                focusedTextColor = EnigmaColors.TextPrimary,
                unfocusedTextColor = EnigmaColors.TextPrimary
            )
        )

        // Scrollable header cards + Filter pills + App list
        if (state.isLoadingApps) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    CircularProgressIndicator(color = EnigmaColors.FocusGreen)
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = if (isEng) "Loading applications..." else "Cargando aplicaciones...",
                        color = EnigmaColors.TextMuted
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(top = 4.dp, bottom = 16.dp)
            ) {
                if (state.searchQuery.isBlank()) {
                    item(key = "header_presets") {
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 5.dp),
                            colors = CardDefaults.cardColors(containerColor = EnigmaColors.Surface),
                            border = BorderStroke(1.dp, EnigmaColors.BorderSubtle),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            imageVector = Icons.Default.Star,
                                            contentDescription = null,
                                            tint = EnigmaColors.WarningAmberSoft,
                                            modifier = Modifier.size(17.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = AppStrings.get("popular_card_title", isEng),
                                            fontWeight = FontWeight.Bold,
                                            color = EnigmaColors.TextPrimary,
                                            fontSize = 14.sp
                                        )
                                    }
                                    Text(
                                        text = AppStrings.get("popular_card_subtitle", isEng),
                                        color = EnigmaColors.TextMuted,
                                        fontSize = 11.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }

                                Spacer(modifier = Modifier.width(8.dp))

                                Row {
                                    Button(
                                        onClick = {
                                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                            viewModel.blockAllPopular()
                                        },
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = EnigmaColors.FocusGreenDark,
                                            contentColor = Color.White
                                        ),
                                        shape = RoundedCornerShape(8.dp),
                                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
                                        modifier = Modifier.height(34.dp)
                                    ) {
                                        Text(
                                            text = if (isEng) "Block All" else "Bloquear",
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color.White
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(6.dp))
                                    OutlinedButton(
                                        onClick = {
                                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            viewModel.unblockAllPopular()
                                        },
                                        shape = RoundedCornerShape(8.dp),
                                        border = BorderStroke(1.dp, EnigmaColors.BorderMuted),
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 0.dp),
                                        modifier = Modifier.height(34.dp)
                                    ) {
                                        Text(
                                            text = if (isEng) "Unblock" else "Liberar",
                                            fontSize = 12.sp,
                                            color = EnigmaColors.TextSecondary
                                        )
                                    }
                                }
                            }
                        }
                    }

                    item(key = "header_browser_note") {
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            colors = CardDefaults.cardColors(containerColor = EnigmaColors.FocusGreenTintSubtle),
                            border = BorderStroke(1.dp, EnigmaColors.BorderActive.copy(alpha = 0.35f)),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Language,
                                    contentDescription = null,
                                    tint = EnigmaColors.FocusGreenLight,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Column {
                                    Text(
                                        text = AppStrings.get("browser_url_blocking_title", isEng),
                                        color = EnigmaColors.FocusGreenLight,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.sp
                                    )
                                    Text(
                                        text = AppStrings.get("browser_url_blocking_desc", isEng),
                                        color = EnigmaColors.TextSecondary,
                                        fontSize = 11.sp
                                    )
                                }
                            }
                        }
                    }
                }

                // Interactive All / Blocked Segmented Filter Pills
                item(key = "header_filters") {
                    val filteredBlockedCount = state.filteredApps.count { it.isBlocked }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 6.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilterChip(
                            selected = !showBlockedOnly,
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                showBlockedOnly = false
                            },
                            label = {
                                Text(
                                    text = String.format(AppStrings.get("filter_all_apps", isEng), state.filteredApps.size),
                                    fontSize = 12.sp,
                                    fontWeight = if (!showBlockedOnly) FontWeight.Bold else FontWeight.Medium,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(10.dp),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = !showBlockedOnly,
                                borderColor = EnigmaColors.BorderSubtle,
                                selectedBorderColor = EnigmaColors.FocusGreenPale
                            ),
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = EnigmaColors.FocusGreenTint,
                                selectedLabelColor = EnigmaColors.FocusGreenPale,
                                containerColor = EnigmaColors.Surface,
                                labelColor = EnigmaColors.TextSecondary
                            )
                        )

                        FilterChip(
                            selected = showBlockedOnly,
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                showBlockedOnly = true
                            },
                            label = {
                                Text(
                                    text = String.format(AppStrings.get("filter_blocked_apps", isEng), filteredBlockedCount),
                                    fontSize = 12.sp,
                                    fontWeight = if (showBlockedOnly) FontWeight.Bold else FontWeight.Medium,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(10.dp),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = showBlockedOnly,
                                borderColor = EnigmaColors.BorderSubtle,
                                selectedBorderColor = EnigmaColors.BorderDanger
                            ),
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = EnigmaColors.DangerTint,
                                selectedLabelColor = EnigmaColors.DangerRedSoft,
                                containerColor = EnigmaColors.Surface,
                                labelColor = EnigmaColors.TextSecondary
                            )
                        )
                    }
                }

                if (displayedApps.isEmpty()) {
                    item(key = "empty_apps") {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 48.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = if (isEng) "No applications found" else "No se encontraron aplicaciones",
                                color = EnigmaColors.TextMuted,
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                    }
                } else {
                    items(
                        items = displayedApps,
                        key = { it.packageName }
                    ) { app ->
                        AppItemRow(
                            app = app,
                            isEng = isEng,
                            showPackageName = showPackageName,
                            modifier = Modifier.animateItem(),
                            onToggle = {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                viewModel.toggleAppBlock(app.packageName)
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun AppItemRow(
    app: AppInfo,
    isEng: Boolean,
    showPackageName: Boolean,
    modifier: Modifier = Modifier,
    onToggle: () -> Unit
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
            .clickable { onToggle() },
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (app.isBlocked) EnigmaColors.DangerTint else EnigmaColors.Surface
        ),
        border = BorderStroke(
            width = 1.dp,
            color = if (app.isBlocked) EnigmaColors.BorderDanger.copy(alpha = 0.7f) else EnigmaColors.BorderSubtle
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            val iconBitmap = remember(app.packageName) {
                app.icon?.let { drawableToBitmap(it) }
            }

            if (iconBitmap != null) {
                Image(
                    bitmap = iconBitmap.asImageBitmap(),
                    contentDescription = app.name,
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(11.dp))
                )
            } else {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(11.dp))
                        .background(EnigmaColors.SurfaceElevated),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Apps,
                        contentDescription = null,
                        tint = EnigmaColors.TextMuted,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = app.name,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = if (app.isBlocked) EnigmaColors.DangerRedPale else EnigmaColors.TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = if (showPackageName) {
                        app.packageName
                    } else if (app.isBlocked) {
                        AppStrings.get("status_blocked", isEng)
                    } else {
                        AppStrings.get("status_allowed", isEng)
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = if (!showPackageName && app.isBlocked) EnigmaColors.DangerRedSoft else EnigmaColors.TextMuted,
                    fontWeight = if (!showPackageName && app.isBlocked) FontWeight.Medium else FontWeight.Normal,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

            Switch(
                checked = app.isBlocked,
                onCheckedChange = { onToggle() },
                colors = SwitchDefaults.colors(
                    checkedThumbColor = Color.White,
                    checkedTrackColor = EnigmaColors.DangerRedBright,
                    uncheckedThumbColor = EnigmaColors.TextMuted,
                    uncheckedTrackColor = EnigmaColors.SurfaceElevated
                )
            )
        }
    }
}

private fun drawableToBitmap(drawable: Drawable): Bitmap {
    if (drawable is BitmapDrawable && drawable.bitmap != null) {
        return drawable.bitmap
    }
    val bitmap = Bitmap.createBitmap(
        if (drawable.intrinsicWidth > 0) drawable.intrinsicWidth else 96,
        if (drawable.intrinsicHeight > 0) drawable.intrinsicHeight else 96,
        Bitmap.Config.ARGB_8888
    )
    val canvas = Canvas(bitmap)
    drawable.setBounds(0, 0, canvas.width, canvas.height)
    drawable.draw(canvas)
    return bitmap
}
