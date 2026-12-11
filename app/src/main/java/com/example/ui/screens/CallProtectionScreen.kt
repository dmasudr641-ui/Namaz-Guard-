package com.example.ui.screens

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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.PhoneDisabled
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.RejectionDuration
import com.example.data.prefs.NamazPreferences
import com.example.ui.components.GlassCard
import com.example.ui.components.NamazBackground
import com.example.ui.components.NamazSwitch
import com.example.ui.components.NamazTopBar
import com.example.ui.components.StaggeredEntrance
import com.example.ui.theme.AppStrings
import com.example.ui.theme.NamazTheme

@Composable
fun CallProtectionScreen(
    strings: AppStrings,
    prefs: NamazPreferences,
    onBack: () -> Unit,
    onSelectDuration: (RejectionDuration) -> Unit,
    onToggleBlockUnknown: (Boolean) -> Unit,
    onToggleBlockPrivate: (Boolean) -> Unit,
    onToggleAllowRepeated: (Boolean) -> Unit,
    onOpenTrustedContacts: () -> Unit
) {
    val colors = NamazTheme.colors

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
                    title = strings.callProtection,
                    onBack = onBack
                )

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Rejection Duration Selector Card matching Screen 4
                    StaggeredEntrance(delayMillis = 40) {
                        GlassCard(
                            modifier = Modifier.fillMaxWidth(),
                            cornerRadius = 20.dp
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp)
                            ) {
                                Text(
                                    text = strings.rejectionDuration,
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        color = colors.textPrimary,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                )
                                Spacer(Modifier.height(12.dp))

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    RejectionDuration.entries.forEach { duration ->
                                        val selected = prefs.rejectionDuration == duration
                                        val weight = if (duration == RejectionDuration.UNTIL_PRAYER_END) {
                                            1.55f
                                        } else {
                                            1f
                                        }
                                        Box(
                                            modifier = Modifier
                                                .weight(weight)
                                                .height(44.dp)
                                                .clip(RoundedCornerShape(10.dp))
                                                .background(
                                                    if (selected) {
                                                        Brush.verticalGradient(
                                                            listOf(colors.accentPrimary, colors.accentSecondary)
                                                        )
                                                    } else {
                                                        Brush.verticalGradient(
                                                            listOf(colors.cardSurfaceElevated, colors.cardSurfaceElevated)
                                                        )
                                                    }
                                                )
                                                .border(
                                                    width = 1.dp,
                                                    color = if (selected) colors.accentPrimary else colors.glassBorder,
                                                    shape = RoundedCornerShape(10.dp)
                                                )
                                                .clickable { onSelectDuration(duration) }
                                                .testTag("duration_chip_${duration.id}"),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = duration.chipLabel,
                                                style = MaterialTheme.typography.labelMedium.copy(
                                                    fontSize = if (duration == RejectionDuration.UNTIL_PRAYER_END) 10.sp else 13.sp,
                                                    color = if (selected) Color.White else colors.textPrimary,
                                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                                    lineHeight = 12.sp
                                                ),
                                                textAlign = TextAlign.Center,
                                                modifier = Modifier.padding(horizontal = 4.dp)
                                            )
                                        }
                                    }
                                }

                                Spacer(Modifier.height(12.dp))

                                Text(
                                    text = strings.rejectionDurationHelper,
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        color = colors.textSecondary
                                    ),
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }
                    }

                    // 3 Call Protection Toggle Cards
                    StaggeredEntrance(delayMillis = 90) {
                        ProtectionToggleCard(
                            icon = Icons.Rounded.PhoneDisabled,
                            iconTint = colors.accentPrimary,
                            title = strings.blockUnknownCalls,
                            subtitle = strings.blockUnknownDesc,
                            checked = prefs.blockUnknownCalls,
                            testTag = "switch_block_unknown",
                            onCheckedChange = onToggleBlockUnknown
                        )
                    }

                    StaggeredEntrance(delayMillis = 120) {
                        ProtectionToggleCard(
                            icon = Icons.Rounded.VerifiedUser,
                            iconTint = colors.accentPrimary,
                            title = strings.blockPrivateNumbers,
                            subtitle = strings.blockPrivateDesc,
                            checked = prefs.blockPrivateNumbers,
                            testTag = "switch_block_private",
                            onCheckedChange = onToggleBlockPrivate
                        )
                    }

                    StaggeredEntrance(delayMillis = 150) {
                        ProtectionToggleCard(
                            icon = Icons.Rounded.Info,
                            iconTint = colors.textSecondary,
                            title = strings.allowRepeatedCalls,
                            subtitle = strings.allowRepeatedDesc,
                            checked = prefs.allowRepeatedCalls,
                            testTag = "switch_allow_repeated",
                            onCheckedChange = onToggleAllowRepeated
                        )
                    }

                    // Info Banner linking to Trusted Contacts
                    StaggeredEntrance(delayMillis = 180) {
                        GlassCard(
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("call_protection_trusted_banner"),
                            cornerRadius = 18.dp,
                            containerColor = colors.infoBg,
                            borderColor = colors.infoBlue.copy(alpha = 0.45f),
                            onClick = onOpenTrustedContacts
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(32.dp)
                                        .clip(CircleShape)
                                        .background(colors.infoBlue),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Info,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                                Spacer(Modifier.width(12.dp))
                                Text(
                                    text = strings.trustedContactsBanner,
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        color = colors.textPrimary,
                                        lineHeight = 19.sp
                                    )
                                )
                            }
                        }
                    }

                    Spacer(Modifier.height(24.dp))
                }
            }
        }
    }
}

@Composable
private fun ProtectionToggleCard(
    icon: ImageVector,
    iconTint: Color,
    title: String,
    subtitle: String,
    checked: Boolean,
    testTag: String,
    onCheckedChange: (Boolean) -> Unit
) {
    val colors = NamazTheme.colors
    GlassCard(
        modifier = Modifier.fillMaxWidth(),
        cornerRadius = 20.dp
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
                    .background(iconTint.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = iconTint,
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
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        color = colors.textSecondary
                    )
                )
            }
            Spacer(Modifier.width(8.dp))
            NamazSwitch(
                checked = checked,
                onCheckedChange = onCheckedChange,
                testTag = testTag
            )
        }
    }
}
