package com.example.ui.screens

import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccessTimeFilled
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.NotificationsOff
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.PhoneDisabled
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.prefs.NamazPreferences
import com.example.ui.components.GlassCard
import com.example.ui.components.NamazBackground
import com.example.ui.components.NamazTopBar
import com.example.ui.components.StaggeredEntrance
import com.example.ui.theme.AppStrings
import com.example.ui.theme.AppThemeVariation
import com.example.ui.theme.NamazTheme

@Composable
fun MoreScreen(
    strings: AppStrings,
    prefs: NamazPreferences,
    onOpenCallProtection: () -> Unit,
    onOpenSilentMode: () -> Unit,
    onOpenTrustedContacts: () -> Unit,
    onOpenPrayerTimeSettings: () -> Unit,
    onOpenSetupWizard: () -> Unit,
    onOpenSupportAbout: () -> Unit,
    onSelectTheme: (AppThemeVariation) -> Unit
) {
    val colors = NamazTheme.colors
    var showThemeDialog by remember { mutableStateOf(false) }

    NamazBackground {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 600.dp)
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                NamazTopBar(title = strings.moreToolsTitle)

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    MoreMenuItem(
                        icon = Icons.Rounded.PhoneDisabled,
                        tint = colors.accentPrimary,
                        title = strings.callProtection,
                        subtitle = "Configure rejection duration & screening rules",
                        testTag = "more_call_protection",
                        delay = 30,
                        onClick = onOpenCallProtection
                    )
                    MoreMenuItem(
                        icon = Icons.Rounded.NotificationsOff,
                        tint = colors.accentPrimary,
                        title = strings.silentMode,
                        subtitle = "Automatic DND & vibration during prayer",
                        testTag = "more_silent_mode",
                        delay = 60,
                        onClick = onOpenSilentMode
                    )
                    MoreMenuItem(
                        icon = Icons.Rounded.Groups,
                        tint = colors.infoBlue,
                        title = strings.trustedContacts,
                        subtitle = "Manage always-reachable family & friends",
                        testTag = "more_trusted_contacts",
                        delay = 90,
                        onClick = onOpenTrustedContacts
                    )
                    MoreMenuItem(
                        icon = Icons.Rounded.AccessTimeFilled,
                        tint = colors.goldAccent,
                        title = strings.prayerTimeSettings,
                        subtitle = "${prefs.cityName}, ${prefs.countryName}",
                        testTag = "more_prayer_times",
                        delay = 120,
                        onClick = onOpenPrayerTimeSettings
                    )
                    MoreMenuItem(
                        icon = Icons.Rounded.Palette,
                        tint = Color(0xFFB46BFF),
                        title = strings.appearance,
                        subtitle = prefs.themeVariation.displayName,
                        testTag = "more_themes",
                        delay = 150,
                        onClick = { showThemeDialog = true }
                    )
                    MoreMenuItem(
                        icon = Icons.Rounded.VerifiedUser,
                        tint = colors.accentPrimary,
                        title = "App Setup & Permissions",
                        subtitle = "Phone, Call Log, Call-Screening Role & Battery",
                        testTag = "more_setup_wizard",
                        delay = 180,
                        onClick = onOpenSetupWizard
                    )
                    MoreMenuItem(
                        icon = Icons.Rounded.Info,
                        tint = Color(0xFF38BDF8),
                        title = strings.supportAbout,
                        subtitle = "Donate via bKash, Nagad, Rocket & Privacy",
                        testTag = "more_support_about",
                        delay = 210,
                        onClick = onOpenSupportAbout
                    )
                }

                Spacer(Modifier.height(24.dp))
            }
        }
    }

    if (showThemeDialog) {
        ThemeVariationsDialog(
            selected = prefs.themeVariation,
            onSelect = {
                onSelectTheme(it)
                showThemeDialog = false
            },
            onDismiss = { showThemeDialog = false }
        )
    }
}

@Composable
private fun MoreMenuItem(
    icon: ImageVector,
    tint: Color,
    title: String,
    subtitle: String,
    testTag: String,
    delay: Int,
    onClick: () -> Unit
) {
    val colors = NamazTheme.colors
    StaggeredEntrance(delayMillis = delay) {
        GlassCard(
            modifier = Modifier
                .fillMaxWidth()
                .testTag(testTag),
            cornerRadius = 20.dp,
            onClick = onClick
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(tint.copy(alpha = 0.18f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = tint,
                        modifier = Modifier.size(21.dp)
                    )
                }
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium.copy(
                            color = colors.textPrimary,
                            fontWeight = FontWeight.SemiBold
                        )
                    )
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodyMedium.copy(
                            color = colors.textSecondary
                        )
                    )
                }
                Icon(
                    imageVector = Icons.Rounded.ChevronRight,
                    contentDescription = null,
                    tint = colors.textSecondary
                )
            }
        }
    }
}
