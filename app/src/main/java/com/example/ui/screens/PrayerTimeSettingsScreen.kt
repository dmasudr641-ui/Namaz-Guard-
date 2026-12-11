package com.example.ui.screens

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.animateColorAsState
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Apartment
import androidx.compose.material.icons.rounded.Brightness3
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.NightsStay
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material.icons.rounded.WbTwilight
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.TimePickerDefaults
import androidx.compose.material3.rememberTimePickerState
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
import androidx.compose.ui.unit.dp
import com.example.data.model.CityLocation
import com.example.data.model.PrayerScheduleItem
import com.example.data.model.PrayerTimeMode
import com.example.data.model.PrayerType
import com.example.data.model.PresetCities
import com.example.data.prefs.NamazPreferences
import com.example.ui.components.EmeraldActionButton
import com.example.ui.components.GlassCard
import com.example.ui.components.NamazBackground
import com.example.ui.components.NamazTopBar
import com.example.ui.components.StaggeredEntrance
import com.example.ui.theme.AppLanguage
import com.example.ui.theme.AppStrings
import com.example.ui.theme.NamazTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PrayerTimeSettingsScreen(
    strings: AppStrings,
    prefs: NamazPreferences,
    schedule: List<PrayerScheduleItem>,
    isUpdatingLocation: Boolean,
    onBack: () -> Unit,
    onSelectMode: (PrayerTimeMode) -> Unit,
    onSelectCity: (CityLocation) -> Unit,
    onFetchGpsLocation: () -> Unit,
    onSetManualPrayerTime: (PrayerType, Int) -> Unit,
    onShowMessage: (String) -> Unit
) {
    val colors = NamazTheme.colors
    val isBangla = prefs.language == AppLanguage.BANGLA

    var showCityDialog by remember { mutableStateOf(false) }
    var editingPrayer by remember { mutableStateOf<PrayerScheduleItem?>(null) }

    val locationLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            onFetchGpsLocation()
        } else {
            onShowMessage("Location permission denied. You can choose a city manually.")
        }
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
                    title = strings.prayerTimeSettings,
                    onBack = onBack
                )

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    // Segmented Automatic / Manual Pill Selector matching Screen 3
                    GlassCard(
                        modifier = Modifier.fillMaxWidth(),
                        cornerRadius = 18.dp
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(4.dp)
                        ) {
                            ModeSegmentChip(
                                title = strings.automatic,
                                icon = Icons.Rounded.LocationOn,
                                selected = prefs.prayerTimeMode == PrayerTimeMode.AUTOMATIC,
                                testTag = "mode_automatic_chip",
                                onClick = { onSelectMode(PrayerTimeMode.AUTOMATIC) },
                                modifier = Modifier.weight(1f)
                            )
                            ModeSegmentChip(
                                title = strings.manual,
                                icon = Icons.Rounded.Edit,
                                selected = prefs.prayerTimeMode == PrayerTimeMode.MANUAL,
                                testTag = "mode_manual_chip",
                                onClick = { onSelectMode(PrayerTimeMode.MANUAL) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    Text(
                        text = strings.yourLocation,
                        style = MaterialTheme.typography.titleMedium.copy(
                            color = colors.textPrimary,
                            fontWeight = FontWeight.SemiBold
                        )
                    )

                    GlassCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("prayer_location_card"),
                        cornerRadius = 20.dp,
                        onClick = { showCityDialog = true }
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
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(colors.cardSurfaceElevated),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Apartment,
                                    contentDescription = null,
                                    tint = colors.textSecondary,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = prefs.cityName,
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        color = colors.textPrimary,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                )
                                Text(
                                    text = prefs.countryName,
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        color = colors.textSecondary
                                    )
                                )
                            }
                            Icon(
                                imageVector = Icons.Rounded.ChevronRight,
                                contentDescription = "Select location",
                                tint = colors.textSecondary
                            )
                        }
                    }

                    Text(
                        text = if (prefs.prayerTimeMode == PrayerTimeMode.MANUAL) {
                            "Tap any prayer time below to customize it manually."
                        } else {
                            strings.locationHelper
                        },
                        style = MaterialTheme.typography.bodyMedium.copy(
                            color = colors.textSecondary
                        )
                    )

                    Text(
                        text = strings.prayerTimesToday,
                        style = MaterialTheme.typography.titleMedium.copy(
                            color = colors.textPrimary,
                            fontWeight = FontWeight.SemiBold
                        )
                    )

                    StaggeredEntrance(delayMillis = 60) {
                        GlassCard(
                            modifier = Modifier.fillMaxWidth(),
                            cornerRadius = 20.dp
                        ) {
                            Column(modifier = Modifier.fillMaxWidth()) {
                                schedule.forEachIndexed { idx, item ->
                                    val icon = when (item.type) {
                                        PrayerType.FAJR -> Icons.Rounded.WbTwilight
                                        PrayerType.DHUHR -> Icons.Rounded.WbSunny
                                        PrayerType.ASR -> Icons.Rounded.WbSunny
                                        PrayerType.MAGHRIB -> Icons.Rounded.Brightness3
                                        PrayerType.ISHA -> Icons.Rounded.NightsStay
                                    }
                                    val iconTint = if (item.type == PrayerType.ISHA) {
                                        Color(0xFF60A5FA)
                                    } else {
                                        colors.goldAccent
                                    }
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable(
                                                enabled = prefs.prayerTimeMode == PrayerTimeMode.MANUAL
                                            ) { editingPrayer = item }
                                            .padding(horizontal = 16.dp, vertical = 13.dp)
                                            .testTag("prayer_time_row_${item.type.name.lowercase()}"),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(28.dp)
                                                .clip(CircleShape)
                                                .background(iconTint.copy(alpha = 0.16f)),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = icon,
                                                contentDescription = null,
                                                tint = iconTint,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                        Spacer(Modifier.width(12.dp))
                                        Text(
                                            text = item.type.displayName(isBangla),
                                            style = MaterialTheme.typography.titleMedium.copy(
                                                color = colors.textPrimary,
                                                fontWeight = FontWeight.Medium
                                            ),
                                            modifier = Modifier.weight(1f)
                                        )
                                        Text(
                                            text = item.formattedTime,
                                            style = MaterialTheme.typography.titleMedium.copy(
                                                color = colors.textPrimary,
                                                fontWeight = FontWeight.SemiBold
                                            )
                                        )
                                        if (prefs.prayerTimeMode == PrayerTimeMode.MANUAL) {
                                            Spacer(Modifier.width(8.dp))
                                            Icon(
                                                imageVector = Icons.Rounded.Edit,
                                                contentDescription = "Edit time",
                                                tint = colors.accentPrimary,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                    }
                                    if (idx < schedule.lastIndex) {
                                        HorizontalDivider(
                                            color = colors.glassBorder.copy(alpha = 0.45f),
                                            thickness = 0.8.dp,
                                            modifier = Modifier.padding(horizontal = 14.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    Spacer(Modifier.height(6.dp))

                    EmeraldActionButton(
                        text = if (isUpdatingLocation) "Updating..." else strings.updateTimes,
                        leadingIcon = Icons.Rounded.Refresh,
                        enabled = !isUpdatingLocation,
                        onClick = {
                            if (prefs.prayerTimeMode == PrayerTimeMode.AUTOMATIC) {
                                locationLauncher.launch(Manifest.permission.ACCESS_COARSE_LOCATION)
                            } else {
                                onShowMessage("Manual prayer times updated and alarms scheduled.")
                            }
                        },
                        testTag = "prayer_update_times_btn"
                    )

                    Spacer(Modifier.height(24.dp))
                }
            }
        }
    }

    if (showCityDialog) {
        AlertDialog(
            onDismissRequest = { showCityDialog = false },
            containerColor = colors.cardSurfaceElevated,
            titleContentColor = colors.textPrimary,
            title = { Text("Select Location", fontWeight = FontWeight.Bold) },
            text = {
                Column(modifier = Modifier.height(340.dp)) {
                    GlassCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 10.dp),
                        cornerRadius = 14.dp,
                        borderColor = colors.accentPrimary.copy(alpha = 0.5f),
                        onClick = {
                            showCityDialog = false
                            locationLauncher.launch(Manifest.permission.ACCESS_COARSE_LOCATION)
                        }
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.MyLocation,
                                contentDescription = null,
                                tint = colors.accentPrimary
                            )
                            Spacer(Modifier.width(10.dp))
                            Text(
                                text = "Use Current GPS Location",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    color = colors.accentPrimary,
                                    fontWeight = FontWeight.SemiBold
                                )
                            )
                        }
                    }

                    LazyColumn(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(PresetCities.all) { city ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable {
                                        onSelectCity(city)
                                        showCityDialog = false
                                    }
                                    .padding(horizontal = 10.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.LocationOn,
                                    contentDescription = null,
                                    tint = colors.textSecondary,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(Modifier.width(10.dp))
                                Column {
                                    Text(
                                        text = city.city,
                                        color = colors.textPrimary,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    Text(
                                        text = city.country,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = colors.textSecondary
                                    )
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showCityDialog = false }) {
                    Text("Close", color = colors.accentPrimary)
                }
            }
        )
    }

    editingPrayer?.let { target ->
        val initialHour = target.minutesFromMidnight / 60
        val initialMinute = target.minutesFromMidnight % 60
        val pickerState = rememberTimePickerState(
            initialHour = initialHour,
            initialMinute = initialMinute,
            is24Hour = false
        )
        AlertDialog(
            onDismissRequest = { editingPrayer = null },
            containerColor = colors.cardSurfaceElevated,
            titleContentColor = colors.textPrimary,
            title = { Text("Set ${target.type.displayName(isBangla)} Time", fontWeight = FontWeight.Bold) },
            text = {
                TimePicker(
                    state = pickerState,
                    colors = TimePickerDefaults.colors(
                        clockDialColor = colors.cardSurface,
                        selectorColor = colors.accentPrimary,
                        timeSelectorSelectedContainerColor = colors.accentPrimary.copy(alpha = 0.25f),
                        timeSelectorUnselectedContainerColor = colors.cardSurface,
                        timeSelectorSelectedContentColor = colors.textPrimary,
                        timeSelectorUnselectedContentColor = colors.textSecondary
                    )
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onSetManualPrayerTime(
                            target.type,
                            pickerState.hour * 60 + pickerState.minute
                        )
                        editingPrayer = null
                    }
                ) {
                    Text("Save", color = colors.accentPrimary)
                }
            },
            dismissButton = {
                TextButton(onClick = { editingPrayer = null }) {
                    Text("Cancel", color = colors.textSecondary)
                }
            }
        )
    }
}

@Composable
private fun ModeSegmentChip(
    title: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    selected: Boolean,
    testTag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = NamazTheme.colors
    val textColor by animateColorAsState(
        targetValue = if (selected) Color.White else colors.textSecondary,
        label = "seg_text"
    )
    Box(
        modifier = modifier
            .height(44.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(
                if (selected) {
                    Brush.horizontalGradient(listOf(colors.accentPrimary, colors.accentSecondary))
                } else {
                    Brush.horizontalGradient(listOf(Color.Transparent, Color.Transparent))
                }
            )
            .clickable(onClick = onClick)
            .testTag(testTag),
        contentAlignment = Alignment.Center
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = textColor,
                modifier = Modifier.size(18.dp)
            )
            Spacer(Modifier.width(6.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium.copy(
                    color = textColor,
                    fontWeight = FontWeight.SemiBold
                )
            )
        }
    }
}
