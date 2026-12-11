package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.NotificationsOff
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.prefs.NamazPreferences
import com.example.service.PermissionHelper
import com.example.service.PermissionStatusSnapshot
import com.example.ui.components.EmeraldActionButton
import com.example.ui.components.GlassCard
import com.example.ui.components.NamazBackground
import com.example.ui.components.NamazSwitch
import com.example.ui.components.NamazTopBar
import com.example.ui.components.StaggeredEntrance
import com.example.ui.theme.AppStrings
import com.example.ui.theme.NamazTheme

@Composable
fun SilentModeScreen(
    strings: AppStrings,
    prefs: NamazPreferences,
    permissions: PermissionStatusSnapshot,
    onBack: () -> Unit,
    onToggleSilentMode: (Boolean) -> Unit,
    onToggleVibration: (Boolean) -> Unit,
    onSetPrePrayerMinutes: (Int) -> Unit,
    onRefreshPermissions: () -> Unit
) {
    val colors = NamazTheme.colors
    var showCustomizeDialog by remember { mutableStateOf(false) }

    val dndLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) {
        onRefreshPermissions()
    }

    NamazBackground {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 600.dp)
                    .navigationBarsPadding()
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                NamazTopBar(
                    title = strings.silentMode,
                    onBack = onBack
                )

                Spacer(Modifier.height(10.dp))

                // Glowing circular Bell-Slash hero badge matching Screen 5
                Box(
                    modifier = Modifier
                        .size(134.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.radialGradient(
                                listOf(
                                    colors.accentPrimary.copy(alpha = 0.25f),
                                    colors.cardSurface
                                )
                            )
                        )
                        .border(
                            width = 2.dp,
                            color = colors.accentPrimary.copy(alpha = 0.7f),
                            shape = CircleShape
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.NotificationsOff,
                        contentDescription = null,
                        tint = colors.accentPrimary,
                        modifier = Modifier.size(62.dp)
                    )
                }

                Spacer(Modifier.height(18.dp))

                Text(
                    text = strings.prayerTimeSilentMode,
                    style = MaterialTheme.typography.headlineMedium.copy(
                        color = colors.textPrimary,
                        fontWeight = FontWeight.Bold
                    ),
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = if (prefs.silentModeEnabled) {
                        if (prefs.vibrateDuringSilent) strings.silentModeSubOn
                        else "Silent mode active (no vibration, no ringtone)."
                    } else {
                        strings.silentModeSubOff
                    },
                    style = MaterialTheme.typography.bodyLarge.copy(
                        color = colors.textSecondary
                    ),
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 24.dp)
                )

                Spacer(Modifier.height(22.dp))

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Main Silent Mode Toggle Card
                    StaggeredEntrance(delayMillis = 40) {
                        GlassCard(
                            modifier = Modifier.fillMaxWidth(),
                            cornerRadius = 20.dp
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 18.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = if (prefs.silentModeEnabled) "Silent Mode Enabled" else "Silent Mode Disabled",
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        color = colors.textPrimary,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                )
                                NamazSwitch(
                                    checked = prefs.silentModeEnabled,
                                    onCheckedChange = onToggleSilentMode,
                                    testTag = "silent_mode_main_switch"
                                )
                            }
                        }
                    }

                    // Do Not Disturb Permission Card
                    StaggeredEntrance(delayMillis = 80) {
                        GlassCard(
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("silent_dnd_permission_card"),
                            cornerRadius = 20.dp,
                            onClick = { dndLauncher.launch(PermissionHelper.createDndAccessIntent()) }
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(38.dp)
                                        .clip(CircleShape)
                                        .background(colors.accentPrimary.copy(alpha = 0.16f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.VerifiedUser,
                                        contentDescription = null,
                                        tint = colors.accentPrimary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                                Spacer(Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = strings.dndPermission,
                                        style = MaterialTheme.typography.titleMedium.copy(
                                            color = colors.textPrimary,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    )
                                    Spacer(Modifier.height(2.dp))
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            imageVector = Icons.Rounded.CheckCircle,
                                            contentDescription = null,
                                            tint = if (permissions.dndGranted) colors.accentPrimary else colors.goldAccent,
                                            modifier = Modifier.size(15.dp)
                                        )
                                        Spacer(Modifier.width(5.dp))
                                        Text(
                                            text = if (permissions.dndGranted) strings.granted else strings.tapToGrant,
                                            style = MaterialTheme.typography.bodyMedium.copy(
                                                color = if (permissions.dndGranted) colors.accentPrimary else colors.goldAccent,
                                                fontWeight = FontWeight.SemiBold
                                            )
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Schedule Preview Card
                    StaggeredEntrance(delayMillis = 120) {
                        GlassCard(
                            modifier = Modifier.fillMaxWidth(),
                            cornerRadius = 20.dp
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(38.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(colors.infoBlue.copy(alpha = 0.2f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.CalendarMonth,
                                        contentDescription = null,
                                        tint = colors.infoBlue,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                                Spacer(Modifier.width(12.dp))
                                Column {
                                    Text(
                                        text = strings.schedulePreview,
                                        style = MaterialTheme.typography.titleMedium.copy(
                                            color = colors.textPrimary,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    )
                                    Text(
                                        text = if (prefs.silentPrePrayerMinutes > 0) {
                                            "${strings.everyPrayerAuto} • ${prefs.silentPrePrayerMinutes}m early"
                                        } else {
                                            strings.everyPrayerAuto
                                        },
                                        style = MaterialTheme.typography.bodyMedium.copy(
                                            color = colors.textSecondary
                                        )
                                    )
                                }
                            }
                        }
                    }

                    Spacer(Modifier.height(6.dp))

                    EmeraldActionButton(
                        text = strings.customizeSchedule,
                        leadingIcon = Icons.Rounded.Settings,
                        onClick = { showCustomizeDialog = true },
                        testTag = "silent_customize_schedule_btn"
                    )

                    Spacer(Modifier.height(24.dp))
                }
            }
        }
    }

    if (showCustomizeDialog) {
        AlertDialog(
            onDismissRequest = { showCustomizeDialog = false },
            containerColor = colors.cardSurfaceElevated,
            titleContentColor = colors.textPrimary,
            textContentColor = colors.textSecondary,
            title = { Text(strings.customizeSchedule, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Vibrate During Salah",
                                color = colors.textPrimary,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = "Keep vibration on instead of full silent",
                                style = MaterialTheme.typography.bodyMedium,
                                color = colors.textSecondary
                            )
                        }
                        NamazSwitch(
                            checked = prefs.vibrateDuringSilent,
                            onCheckedChange = onToggleVibration
                        )
                    }

                    Column {
                        Text(
                            text = "Activate Before Prayer: ${prefs.silentPrePrayerMinutes} min",
                            color = colors.textPrimary,
                            fontWeight = FontWeight.SemiBold
                        )
                        Slider(
                            value = prefs.silentPrePrayerMinutes.toFloat(),
                            onValueChange = { onSetPrePrayerMinutes(it.toInt()) },
                            valueRange = 0f..15f,
                            steps = 14,
                            colors = SliderDefaults.colors(
                                thumbColor = colors.accentPrimary,
                                activeTrackColor = colors.accentPrimary,
                                inactiveTrackColor = colors.switchTrackOff
                            )
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showCustomizeDialog = false }) {
                    Text("Save", color = colors.accentPrimary)
                }
            }
        )
    }
}
