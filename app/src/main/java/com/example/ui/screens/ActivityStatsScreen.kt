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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.PhoneDisabled
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.BlockedCallEntity
import com.example.ui.components.GlassCard
import com.example.ui.components.NamazBackground
import com.example.ui.components.NamazTopBar
import com.example.ui.components.StaggeredEntrance
import com.example.ui.theme.AppStrings
import com.example.ui.theme.NamazTheme
import com.example.ui.theme.OutfitFontFamily
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun ActivityStatsScreen(
    strings: AppStrings,
    totalBlocked: Int,
    todayBlocked: Int,
    blockedCalls: List<BlockedCallEntity>,
    showBackButton: Boolean,
    onBack: () -> Unit,
    onClearHistory: () -> Unit,
    onTrustNumber: (String, (Boolean, String) -> Unit) -> Unit,
    onShowMessage: (String) -> Unit
) {
    val colors = NamazTheme.colors
    var showAll by remember { mutableStateOf(false) }
    var showClearConfirm by remember { mutableStateOf(false) }
    var selectedCall by remember { mutableStateOf<BlockedCallEntity?>(null) }

    val timeFormatter = remember { SimpleDateFormat("h:mm a", Locale.getDefault()) }
    val visibleCalls = if (showAll) blockedCalls else blockedCalls.take(5)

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
                    title = strings.activityStats,
                    onBack = if (showBackButton) onBack else null
                )

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    // 2 Stat Cards matching Screen 7
                    StaggeredEntrance(delayMillis = 40) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            GlassCard(
                                modifier = Modifier.weight(1f),
                                cornerRadius = 20.dp
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 18.dp, horizontal = 12.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(36.dp)
                                            .clip(CircleShape)
                                            .background(colors.accentPrimary.copy(alpha = 0.16f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.PhoneDisabled,
                                            contentDescription = null,
                                            tint = colors.accentPrimary,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                    Spacer(Modifier.height(8.dp))
                                    Text(
                                        text = strings.totalBlocked,
                                        style = MaterialTheme.typography.bodyMedium.copy(
                                            color = colors.textSecondary
                                        )
                                    )
                                    Spacer(Modifier.height(4.dp))
                                    Text(
                                        text = totalBlocked.toString(),
                                        fontFamily = OutfitFontFamily,
                                        fontSize = 30.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = colors.textPrimary
                                    )
                                }
                            }

                            GlassCard(
                                modifier = Modifier.weight(1f),
                                cornerRadius = 20.dp
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 18.dp, horizontal = 12.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(36.dp)
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(colors.accentPrimary.copy(alpha = 0.16f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.CalendarToday,
                                            contentDescription = null,
                                            tint = colors.accentPrimary,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                    Spacer(Modifier.height(8.dp))
                                    Text(
                                        text = strings.today,
                                        style = MaterialTheme.typography.bodyMedium.copy(
                                            color = colors.textSecondary
                                        )
                                    )
                                    Spacer(Modifier.height(4.dp))
                                    Text(
                                        text = todayBlocked.toString(),
                                        fontFamily = OutfitFontFamily,
                                        fontSize = 30.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = colors.textPrimary
                                    )
                                }
                            }
                        }
                    }

                    // Recent Activity Header
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = strings.recentActivity,
                            style = MaterialTheme.typography.titleLarge.copy(
                                color = colors.textPrimary,
                                fontWeight = FontWeight.SemiBold
                            )
                        )
                        if (blockedCalls.size > 5) {
                            Row(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable { showAll = !showAll }
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                                    .testTag("activity_see_all"),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = if (showAll) "Show Less" else strings.seeAll,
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
                    }

                    if (visibleCalls.isEmpty()) {
                        GlassCard(
                            modifier = Modifier.fillMaxWidth(),
                            cornerRadius = 20.dp
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(26.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(54.dp)
                                        .clip(CircleShape)
                                        .background(colors.accentPrimary.copy(alpha = 0.14f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.VerifiedUser,
                                        contentDescription = null,
                                        tint = colors.accentPrimary,
                                        modifier = Modifier.size(28.dp)
                                    )
                                }
                                Spacer(Modifier.height(10.dp))
                                Text(
                                    text = "No blocked calls recorded yet",
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        color = colors.textPrimary,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                )
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = "Calls screened during protected prayer windows will appear here.",
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        color = colors.textSecondary
                                    ),
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    } else {
                        visibleCalls.forEachIndexed { idx, call ->
                            StaggeredEntrance(delayMillis = idx * 35) {
                                GlassCard(
                                    modifier = Modifier.fillMaxWidth(),
                                    cornerRadius = 18.dp,
                                    onClick = { selectedCall = call }
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 14.dp, vertical = 12.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(36.dp)
                                                .clip(CircleShape)
                                                .background(colors.dangerRed.copy(alpha = 0.18f)),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.Block,
                                                contentDescription = null,
                                                tint = colors.dangerRed,
                                                modifier = Modifier.size(20.dp)
                                            )
                                        }
                                        Spacer(Modifier.width(12.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = call.phoneNumber,
                                                style = MaterialTheme.typography.titleMedium.copy(
                                                    color = colors.textPrimary,
                                                    fontWeight = FontWeight.SemiBold
                                                )
                                            )
                                            Text(
                                                text = "${strings.blockedPrefix} • ${timeFormatter.format(Date(call.timestamp))}",
                                                style = MaterialTheme.typography.bodyMedium.copy(
                                                    color = colors.textSecondary
                                                )
                                            )
                                        }
                                        Icon(
                                            imageVector = Icons.Rounded.ChevronRight,
                                            contentDescription = "Details",
                                            tint = colors.textSecondary
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Crimson Clear History Button matching Screen 7
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .clip(RoundedCornerShape(24.dp))
                            .background(colors.dangerBg)
                            .border(1.dp, colors.dangerBorder, RoundedCornerShape(24.dp))
                            .clickable(enabled = blockedCalls.isNotEmpty()) {
                                showClearConfirm = true
                            }
                            .testTag("activity_clear_history_btn"),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.DeleteOutline,
                                contentDescription = null,
                                tint = if (blockedCalls.isNotEmpty()) colors.dangerRed else colors.textMuted,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = strings.clearHistory,
                                style = MaterialTheme.typography.titleMedium.copy(
                                    color = if (blockedCalls.isNotEmpty()) Color.White else colors.textMuted,
                                    fontWeight = FontWeight.SemiBold
                                )
                            )
                        }
                    }

                    Spacer(Modifier.height(24.dp))
                }
            }
        }
    }

    if (showClearConfirm) {
        AlertDialog(
            onDismissRequest = { showClearConfirm = false },
            containerColor = colors.cardSurfaceElevated,
            titleContentColor = colors.textPrimary,
            textContentColor = colors.textSecondary,
            title = { Text(strings.clearHistory, fontWeight = FontWeight.Bold) },
            text = { Text("Remove all blocked call activity records from this device?") },
            confirmButton = {
                TextButton(
                    onClick = {
                        onClearHistory()
                        showClearConfirm = false
                        onShowMessage("Activity history cleared.")
                    }
                ) {
                    Text("Clear", color = colors.dangerRed)
                }
            },
            dismissButton = {
                TextButton(onClick = { showClearConfirm = false }) {
                    Text("Cancel", color = colors.textSecondary)
                }
            }
        )
    }

    selectedCall?.let { call ->
        AlertDialog(
            onDismissRequest = { selectedCall = null },
            containerColor = colors.cardSurfaceElevated,
            titleContentColor = colors.textPrimary,
            textContentColor = colors.textSecondary,
            title = { Text(call.phoneNumber, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Prayer Window: ${call.prayerName}")
                    Text("Reason: ${call.reason}")
                    Text("Time: ${timeFormatter.format(Date(call.timestamp))}")
                }
            },
            confirmButton = {
                if (call.phoneNumber != "Private Number") {
                    TextButton(
                        onClick = {
                            onTrustNumber(call.phoneNumber) { _, msg ->
                                onShowMessage(msg)
                            }
                            selectedCall = null
                        }
                    ) {
                        Text("Trust Number", color = colors.accentPrimary)
                    }
                }
            },
            dismissButton = {
                TextButton(onClick = { selectedCall = null }) {
                    Text("Close", color = colors.textSecondary)
                }
            }
        )
    }
}
