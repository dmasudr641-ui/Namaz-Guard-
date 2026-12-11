package com.example.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Brightness3
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.Mosque
import androidx.compose.material.icons.rounded.NightsStay
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material.icons.rounded.WbTwilight
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.PrayerScheduleItem
import com.example.data.model.PrayerType
import com.example.domain.NextPrayerCountdown
import com.example.ui.PrayerUiState
import com.example.ui.components.GlassCard
import com.example.ui.components.NamazBackground
import com.example.ui.components.NamazBrandTitle
import com.example.ui.components.NamazSwitch
import com.example.ui.components.StaggeredEntrance
import com.example.ui.theme.AppLanguage
import com.example.ui.theme.AppStrings
import com.example.ui.theme.NamazTheme
import com.example.ui.theme.OutfitFontFamily
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun HomeScreen(
    strings: AppStrings,
    language: AppLanguage,
    protectionActive: Boolean,
    prayerUiState: PrayerUiState,
    onToggleProtection: (Boolean) -> Unit,
    onTogglePrayer: (PrayerType, Boolean) -> Unit,
    onOpenMenu: () -> Unit,
    onOpenSettings: () -> Unit,
    onSeeAllPrayers: () -> Unit
) {
    val colors = NamazTheme.colors
    val isBangla = language == AppLanguage.BANGLA

    NamazBackground {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
            // Atmospheric twilight mosque backdrop at top matching Screen 1
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(340.dp)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_home_mosque_header_1796962819701),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxSize()
                        .alpha(0.65f)
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                0f to colors.bgGradientTop.copy(alpha = 0.25f),
                                0.65f to colors.bgGradientMid.copy(alpha = 0.60f),
                                1f to colors.bgGradientMid
                            )
                        )
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 600.dp)
                    .statusBarsPadding()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 18.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Header Row: Hamburger, Brand Logo + Subtitle, Settings Gear
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = onOpenMenu,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("home_menu_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Menu,
                            contentDescription = "Menu",
                            tint = colors.textPrimary
                        )
                    }

                    Column(
                        modifier = Modifier.weight(1f),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Mosque,
                            contentDescription = null,
                            tint = colors.accentPrimary,
                            modifier = Modifier.size(24.dp)
                        )
                        NamazBrandTitle(fontSize = 21.sp)
                        Text(
                            text = strings.peaceInPrayer,
                            style = MaterialTheme.typography.labelMedium.copy(
                                color = colors.textSecondary
                            )
                        )
                    }

                    IconButton(
                        onClick = onOpenSettings,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("home_settings_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Settings,
                            contentDescription = strings.settingsTitle,
                            tint = colors.textPrimary
                        )
                    }
                }

                Spacer(Modifier.height(14.dp))

                // Glowing Circular Prayer Countdown Ring
                PrayerCountdownRing(
                    strings = strings,
                    isBangla = isBangla,
                    countdown = prayerUiState.countdown
                )

                Spacer(Modifier.height(18.dp))

                // Protection Active Pill Card
                StaggeredEntrance(delayMillis = 60) {
                    val shieldTint by animateColorAsState(
                        targetValue = if (protectionActive) colors.accentPrimary else colors.textMuted,
                        label = "shield_tint"
                    )
                    GlassCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("protection_active_card"),
                        cornerRadius = 20.dp,
                        borderColor = if (protectionActive) {
                            colors.accentPrimary.copy(alpha = 0.45f)
                        } else {
                            colors.glassBorder
                        }
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .background(shieldTint.copy(alpha = 0.16f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.VerifiedUser,
                                    contentDescription = null,
                                    tint = shieldTint,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Spacer(Modifier.width(12.dp))
                            Text(
                                text = if (protectionActive) {
                                    strings.protectionActive
                                } else {
                                    strings.protectionPaused
                                },
                                style = MaterialTheme.typography.titleMedium.copy(
                                    color = colors.textPrimary,
                                    fontWeight = FontWeight.SemiBold
                                ),
                                modifier = Modifier.weight(1f)
                            )
                            NamazSwitch(
                                checked = protectionActive,
                                onCheckedChange = onToggleProtection,
                                testTag = "home_protection_switch"
                            )
                        }
                    }
                }

                Spacer(Modifier.height(18.dp))

                // Today's Prayers Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = strings.todaysPrayers,
                        style = MaterialTheme.typography.titleLarge.copy(
                            color = colors.textPrimary,
                            fontWeight = FontWeight.SemiBold
                        )
                    )
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .clickable(onClick = onSeeAllPrayers)
                            .padding(horizontal = 8.dp, vertical = 6.dp)
                            .testTag("home_see_all_prayers"),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = strings.seeAll,
                            style = MaterialTheme.typography.labelLarge.copy(
                                color = colors.accentPrimary
                            )
                        )
                        Spacer(Modifier.width(4.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                            contentDescription = null,
                            tint = colors.accentPrimary,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }

                Spacer(Modifier.height(8.dp))

                // Today's Prayers Glass List
                StaggeredEntrance(delayMillis = 120) {
                    GlassCard(
                        modifier = Modifier.fillMaxWidth(),
                        cornerRadius = 20.dp
                    ) {
                        Column(modifier = Modifier.fillMaxWidth()) {
                            prayerUiState.schedule.forEachIndexed { idx, item ->
                                PrayerScheduleRow(
                                    item = item,
                                    isBangla = isBangla,
                                    nowBadgeText = strings.now,
                                    onToggle = { enabled -> onTogglePrayer(item.type, enabled) }
                                )
                                if (idx < prayerUiState.schedule.lastIndex) {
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

                Spacer(Modifier.height(24.dp))
            }
        }
    }
}

@Composable
private fun PrayerCountdownRing(
    strings: AppStrings,
    isBangla: Boolean,
    countdown: NextPrayerCountdown
) {
    val colors = NamazTheme.colors
    val animatedProgress by animateFloatAsState(
        targetValue = countdown.progressFraction.coerceIn(0.05f, 1f),
        animationSpec = tween(700, easing = FastOutSlowInEasing),
        label = "ring_progress"
    )

    Box(
        modifier = Modifier.size(224.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val strokePx = 11.dp.toPx()
            val inset = strokePx + 14.dp.toPx()
            val arcSize = Size(size.width - inset * 2, size.height - inset * 2)
            val topLeft = Offset(inset, inset)

            // Outer ambient glow circle
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        colors.accentPrimary.copy(alpha = 0.25f),
                        colors.accentPrimary.copy(alpha = 0.08f),
                        Color.Transparent
                    )
                ),
                radius = size.minDimension / 2f
            )

            // Inner dark glass circle
            drawCircle(
                color = colors.cardSurface.copy(alpha = 0.86f),
                radius = arcSize.width / 2f
            )

            // Track ring
            drawArc(
                color = colors.glassBorder.copy(alpha = 0.45f),
                startAngle = -90f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = strokePx)
            )

            // Active progress arc
            val sweep = 360f * animatedProgress
            drawArc(
                brush = Brush.sweepGradient(
                    0f to colors.accentSecondary,
                    0.5f to colors.accentPrimary,
                    1f to colors.goldSoft
                ),
                startAngle = -90f,
                sweepAngle = sweep,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = strokePx, cap = StrokeCap.Round)
            )

            // Tip glow dot
            val angleRad = ((-90f + sweep) * PI / 180.0)
            val radius = arcSize.width / 2f
            val dotX = center.x + (radius * cos(angleRad)).toFloat()
            val dotY = center.y + (radius * sin(angleRad)).toFloat()
            drawCircle(
                color = Color.White,
                radius = 5.dp.toPx(),
                center = Offset(dotX, dotY)
            )
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = strings.nextPrayer,
                style = MaterialTheme.typography.bodyMedium.copy(
                    color = colors.textSecondary
                )
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = (countdown.activeWindowPrayer ?: countdown.nextPrayer).displayName(isBangla),
                fontFamily = OutfitFontFamily,
                fontSize = 27.sp,
                fontWeight = FontWeight.Bold,
                color = colors.textPrimary
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = countdown.formattedTimer,
                fontFamily = OutfitFontFamily,
                fontSize = 31.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp,
                color = colors.textPrimary,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(2.dp))
            Row(
                horizontalArrangement = Arrangement.spacedBy(22.dp)
            ) {
                Text(strings.hrs, style = MaterialTheme.typography.labelSmall.copy(color = colors.textMuted))
                Text(strings.min, style = MaterialTheme.typography.labelSmall.copy(color = colors.textMuted))
                Text(strings.sec, style = MaterialTheme.typography.labelSmall.copy(color = colors.textMuted))
            }
        }
    }
}

@Composable
private fun PrayerScheduleRow(
    item: PrayerScheduleItem,
    isBangla: Boolean,
    nowBadgeText: String,
    onToggle: (Boolean) -> Unit
) {
    val colors = NamazTheme.colors
    val icon = when (item.type) {
        PrayerType.FAJR -> Icons.Rounded.WbTwilight
        PrayerType.DHUHR -> Icons.Rounded.WbSunny
        PrayerType.ASR -> Icons.Rounded.WbSunny
        PrayerType.MAGHRIB -> Icons.Rounded.Brightness3
        PrayerType.ISHA -> Icons.Rounded.NightsStay
    }
    val iconTint = if (item.isCurrentOrNext) colors.accentPrimary else colors.textSecondary

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(30.dp)
                .clip(CircleShape)
                .background(
                    if (item.isCurrentOrNext) colors.accentPrimary.copy(alpha = 0.22f)
                    else colors.cardSurfaceElevated
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = iconTint,
                modifier = Modifier.size(17.dp)
            )
        }

        Spacer(Modifier.width(12.dp))

        Text(
            text = item.type.displayName(isBangla),
            style = MaterialTheme.typography.titleMedium.copy(
                color = colors.textPrimary,
                fontWeight = if (item.isCurrentOrNext) FontWeight.Bold else FontWeight.Medium
            ),
            modifier = Modifier.weight(1f)
        )

        Text(
            text = item.formattedTime,
            style = MaterialTheme.typography.bodyLarge.copy(
                color = colors.textSecondary,
                fontWeight = FontWeight.Medium
            )
        )

        if (item.isCurrentOrNext) {
            Spacer(Modifier.width(8.dp))
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .background(colors.accentPrimary.copy(alpha = 0.22f))
                    .border(
                        width = 1.dp,
                        color = colors.accentPrimary.copy(alpha = 0.6f),
                        shape = RoundedCornerShape(10.dp)
                    )
                    .padding(horizontal = 8.dp, vertical = 2.dp)
            ) {
                Text(
                    text = nowBadgeText,
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = colors.accentPrimary,
                        fontWeight = FontWeight.Bold
                    )
                )
            }
        } else {
            Spacer(Modifier.width(8.dp))
        }

        NamazSwitch(
            checked = item.isEnabled,
            onCheckedChange = onToggle,
            testTag = "prayer_switch_${item.type.name.lowercase()}"
        )
    }
}
