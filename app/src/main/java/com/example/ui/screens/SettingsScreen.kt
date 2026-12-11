package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccessTimeFilled
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Mosque
import androidx.compose.material.icons.rounded.NotificationsOff
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.PhoneInTalk
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.PrayerTimeMode
import com.example.data.prefs.NamazPreferences
import com.example.ui.components.EmeraldActionButton
import com.example.ui.components.GlassCard
import com.example.ui.components.NamazBackground
import com.example.ui.components.NamazBrandTitle
import com.example.ui.components.NamazSwitch
import com.example.ui.components.NamazTopBar
import com.example.ui.components.StaggeredEntrance
import com.example.ui.theme.AppLanguage
import com.example.ui.theme.AppStrings
import com.example.ui.theme.AppThemeVariation
import com.example.ui.theme.NamazTheme
import com.example.ui.theme.tokensForVariation

@Composable
fun SettingsScreen(
    strings: AppStrings,
    prefs: NamazPreferences,
    showBackButton: Boolean,
    onBack: () -> Unit,
    onSelectLanguage: (AppLanguage) -> Unit,
    onSelectTheme: (AppThemeVariation) -> Unit,
    onToggleSilentMode: (Boolean) -> Unit,
    onOpenPrayerTimeSettings: () -> Unit,
    onOpenCallProtection: () -> Unit,
    onOpenSilentMode: () -> Unit,
    onOpenTrustedContacts: () -> Unit,
    onOpenSupportAbout: () -> Unit
) {
    val colors = NamazTheme.colors
    val isBangla = prefs.language == AppLanguage.BANGLA

    var searchActive by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }
    var showLanguageDialog by remember { mutableStateOf(false) }
    var showThemeDialog by remember { mutableStateOf(false) }
    var showUpdateDialog by remember { mutableStateOf(false) }

    NamazBackground {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 600.dp)
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                NamazTopBar(
                    title = strings.settingsTitle,
                    onBack = if (showBackButton) onBack else null,
                    trailingAction = {
                        IconButton(
                            onClick = {
                                searchActive = !searchActive
                                if (!searchActive) searchQuery = ""
                            },
                            modifier = Modifier.testTag("settings_search_btn")
                        ) {
                            Icon(
                                imageVector = if (searchActive) Icons.Rounded.Close else Icons.Rounded.Search,
                                contentDescription = "Search settings",
                                tint = colors.textPrimary
                            )
                        }
                    }
                )

                AnimatedVisibility(visible = searchActive) {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = {
                            Text(
                                "Search settings...",
                                color = colors.textMuted
                            )
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(16.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = colors.accentPrimary,
                            unfocusedBorderColor = colors.glassBorder,
                            focusedTextColor = colors.textPrimary,
                            unfocusedTextColor = colors.textPrimary,
                            focusedContainerColor = colors.cardSurface,
                            unfocusedContainerColor = colors.cardSurface
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 6.dp)
                    )
                }

                // Brand Identity Banner matching Screen 2
                StaggeredEntrance(delayMillis = 40) {
                    GlassCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 6.dp),
                        cornerRadius = 20.dp
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(58.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .border(1.dp, colors.goldAccent.copy(alpha = 0.4f), RoundedCornerShape(14.dp))
                            ) {
                                Image(
                                    painter = painterResource(id = R.drawable.img_emblem_mosque_gold_1796962821129),
                                    contentDescription = null,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                            }
                            Spacer(Modifier.width(14.dp))
                            Column {
                                NamazBrandTitle(fontSize = 22.sp)
                                Text(
                                    text = "Version 1.0.0",
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        color = colors.textSecondary
                                    )
                                )
                            }
                        }
                    }
                }

                Spacer(Modifier.height(6.dp))

                val query = searchQuery.trim().lowercase()
                fun matches(vararg terms: String): Boolean =
                    query.isEmpty() || terms.any { it.lowercase().contains(query) }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (matches(strings.language, "bangla", "english")) {
                        SettingsRowCard(
                            icon = Icons.Rounded.Language,
                            iconBg = Color(0xFF2E86FF),
                            title = strings.language,
                            subtitle = if (isBangla) "বাংলা / English" else "Bangla / English",
                            testTag = "setting_language",
                            onClick = { showLanguageDialog = true }
                        )
                    }

                    if (matches(strings.prayerTimeMode, "automatic", "manual")) {
                        SettingsRowCard(
                            icon = Icons.Rounded.AccessTimeFilled,
                            iconBg = Color(0xFF38A3FF),
                            title = strings.prayerTimeMode,
                            subtitle = if (prefs.prayerTimeMode == PrayerTimeMode.AUTOMATIC) {
                                strings.automatic
                            } else {
                                strings.manual
                            },
                            testTag = "setting_prayer_mode",
                            onClick = onOpenPrayerTimeSettings
                        )
                    }

                    if (matches(strings.callRejectionDuration, "block", "duration", "call")) {
                        SettingsRowCard(
                            icon = Icons.Rounded.PhoneInTalk,
                            iconBg = Color(0xFF2D9CDB),
                            title = strings.callRejectionDuration,
                            subtitle = prefs.rejectionDuration.summaryLabel(isBangla),
                            testTag = "setting_rejection_duration",
                            onClick = onOpenCallProtection
                        )
                    }

                    if (matches(strings.silentModeDuringPrayer, "silent", "dnd", "vibrate")) {
                        GlassCard(
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("setting_silent_mode"),
                            cornerRadius = 20.dp,
                            onClick = onOpenSilentMode
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(38.dp)
                                        .clip(CircleShape)
                                        .background(colors.accentPrimary.copy(alpha = 0.18f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.NotificationsOff,
                                        contentDescription = null,
                                        tint = colors.accentPrimary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                                Spacer(Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = strings.silentModeDuringPrayer,
                                        style = MaterialTheme.typography.titleMedium.copy(
                                            color = colors.textPrimary,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    )
                                    Text(
                                        text = if (prefs.silentModeEnabled) "On" else "Off",
                                        style = MaterialTheme.typography.bodyMedium.copy(
                                            color = colors.textSecondary
                                        )
                                    )
                                }
                                NamazSwitch(
                                    checked = prefs.silentModeEnabled,
                                    onCheckedChange = onToggleSilentMode,
                                    testTag = "settings_silent_switch"
                                )
                            }
                        }
                    }

                    if (matches(strings.trustedContacts, "whitelist", "contacts")) {
                        SettingsRowCard(
                            icon = Icons.Rounded.Groups,
                            iconBg = Color(0xFF4C8DF6),
                            title = strings.trustedContacts,
                            subtitle = strings.manageYourContacts,
                            testTag = "setting_trusted_contacts",
                            onClick = onOpenTrustedContacts
                        )
                    }

                    if (matches(strings.appearance, "theme", "color", "display")) {
                        SettingsRowCard(
                            icon = Icons.Rounded.Palette,
                            iconBg = Color(0xFF60A5FA),
                            title = strings.appearance,
                            subtitle = "${strings.themesDisplay} • ${prefs.themeVariation.displayName}",
                            testTag = "setting_appearance",
                            onClick = { showThemeDialog = true }
                        )
                    }

                    if (matches(strings.aboutSupport, "donate", "privacy", "share")) {
                        SettingsRowCard(
                            icon = Icons.Rounded.Info,
                            iconBg = Color(0xFF38BDF8),
                            title = strings.aboutSupport,
                            subtitle = null,
                            testTag = "setting_about_support",
                            onClick = onOpenSupportAbout
                        )
                    }
                }

                Spacer(Modifier.height(18.dp))

                EmeraldActionButton(
                    text = strings.checkForUpdates,
                    leadingIcon = Icons.Rounded.Refresh,
                    onClick = { showUpdateDialog = true },
                    testTag = "settings_check_updates_btn",
                    modifier = Modifier.padding(horizontal = 16.dp)
                )

                Spacer(Modifier.height(24.dp))
            }
        }
    }

    if (showLanguageDialog) {
        AlertDialog(
            onDismissRequest = { showLanguageDialog = false },
            containerColor = colors.cardSurfaceElevated,
            titleContentColor = colors.textPrimary,
            textContentColor = colors.textSecondary,
            title = { Text(strings.language, fontWeight = FontWeight.Bold) },
            text = {
                Column {
                    AppLanguage.entries.forEach { lang ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .clickable {
                                    onSelectLanguage(lang)
                                    showLanguageDialog = false
                                }
                                .padding(vertical = 10.dp, horizontal = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = prefs.language == lang,
                                onClick = {
                                    onSelectLanguage(lang)
                                    showLanguageDialog = false
                                },
                                colors = RadioButtonDefaults.colors(selectedColor = colors.accentPrimary)
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(lang.displayName, color = colors.textPrimary)
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showLanguageDialog = false }) {
                    Text("Close", color = colors.accentPrimary)
                }
            }
        )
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

    if (showUpdateDialog) {
        AlertDialog(
            onDismissRequest = { showUpdateDialog = false },
            containerColor = colors.cardSurfaceElevated,
            titleContentColor = colors.textPrimary,
            textContentColor = colors.textSecondary,
            icon = {
                Icon(
                    imageVector = Icons.Rounded.CheckCircle,
                    contentDescription = null,
                    tint = colors.accentPrimary,
                    modifier = Modifier.size(36.dp)
                )
            },
            title = { Text("NamazGuard v1.0.0", fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    "You are running the latest version of NamazGuard with full Call Screening, Silent Mode DND, and Astronomical Prayer Time calculation.",
                    textAlign = TextAlign.Center
                )
            },
            confirmButton = {
                TextButton(onClick = { showUpdateDialog = false }) {
                    Text("OK", color = colors.accentPrimary)
                }
            }
        )
    }
}

@Composable
private fun SettingsRowCard(
    icon: ImageVector,
    iconBg: Color,
    title: String,
    subtitle: String?,
    testTag: String,
    onClick: () -> Unit
) {
    val colors = NamazTheme.colors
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
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(iconBg.copy(alpha = 0.2f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = iconBg,
                    modifier = Modifier.size(20.dp)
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
                if (subtitle != null) {
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodyMedium.copy(
                            color = colors.textSecondary
                        )
                    )
                }
            }
            Icon(
                imageVector = Icons.Rounded.ChevronRight,
                contentDescription = null,
                tint = colors.textSecondary
            )
        }
    }
}

@Composable
fun ThemeVariationsDialog(
    selected: AppThemeVariation,
    onSelect: (AppThemeVariation) -> Unit,
    onDismiss: () -> Unit
) {
    val colors = NamazTheme.colors
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = colors.cardSurfaceElevated,
        titleContentColor = colors.textPrimary,
        title = {
            Text(
                text = "Theme Variations",
                style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold)
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                val pairs = AppThemeVariation.entries.chunked(2)
                pairs.forEach { rowItems ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        rowItems.forEach { themeItem ->
                            val tColors = tokensForVariation(themeItem)
                            val isSelected = selected == themeItem
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(16.dp))
                                    .clickable { onSelect(themeItem) }
                                    .testTag("theme_option_${themeItem.id}"),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(104.dp)
                                        .clip(RoundedCornerShape(16.dp))
                                        .background(
                                            Brush.verticalGradient(
                                                listOf(tColors.bgGradientTop, tColors.bgDeep)
                                            )
                                        )
                                        .border(
                                            width = if (isSelected) 2.dp else 1.dp,
                                            color = if (isSelected) tColors.accentPrimary else tColors.glassBorder,
                                            shape = RoundedCornerShape(16.dp)
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Icon(
                                            imageVector = Icons.Rounded.Mosque,
                                            contentDescription = null,
                                            tint = tColors.accentPrimary,
                                            modifier = Modifier.size(38.dp)
                                        )
                                        Spacer(Modifier.height(6.dp))
                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(8.dp))
                                                .background(tColors.accentPrimary)
                                                .padding(horizontal = 8.dp, vertical = 2.dp)
                                        ) {
                                            Text(
                                                text = themeItem.displayName.substringBefore(" ("),
                                                style = MaterialTheme.typography.labelSmall.copy(
                                                    color = Color(0xFF061614),
                                                    fontWeight = FontWeight.Bold
                                                )
                                            )
                                        }
                                    }
                                }
                                Spacer(Modifier.height(6.dp))
                                Text(
                                    text = themeItem.displayName,
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        color = if (isSelected) colors.accentPrimary else colors.textPrimary,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                                    ),
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Done", color = colors.accentPrimary)
            }
        }
    )
}
