package com.example.ui.screens

import android.Manifest
import android.app.Activity
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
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
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.service.PermissionHelper
import com.example.service.PermissionStatusSnapshot
import com.example.ui.components.EmeraldActionButton
import com.example.ui.components.GlassCard
import com.example.ui.components.NamazBackground
import com.example.ui.components.NamazTopBar
import com.example.ui.components.StaggeredEntrance
import com.example.ui.theme.AppStrings
import com.example.ui.theme.NamazTheme

@Composable
fun OnboardingScreen(
    strings: AppStrings,
    permissions: PermissionStatusSnapshot,
    showBackButton: Boolean,
    onRefreshPermissions: () -> Unit,
    onBack: () -> Unit,
    onGetStarted: () -> Unit
) {
    val context = LocalContext.current
    val colors = NamazTheme.colors

    val phonePermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) {
        onRefreshPermissions()
    }

    val callLogLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) {
        onRefreshPermissions()
    }

    val roleLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { _: androidx.activity.result.ActivityResult ->
        onRefreshPermissions()
    }

    val batteryLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) {
        onRefreshPermissions()
    }

    val animatedProgress by animateFloatAsState(
        targetValue = (permissions.setupProgressPercent.coerceAtLeast(20)) / 100f,
        animationSpec = tween(450),
        label = "setup_progress"
    )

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
                    title = "",
                    onBack = if (showBackButton) onBack else null
                )

                Text(
                    text = strings.welcomeTitle,
                    style = MaterialTheme.typography.headlineLarge.copy(
                        fontWeight = FontWeight.Bold,
                        color = colors.textPrimary
                    )
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = strings.welcomeSubtitle,
                    style = MaterialTheme.typography.bodyLarge.copy(
                        color = colors.textSecondary
                    )
                )

                Spacer(Modifier.height(22.dp))

                // Split layout matching Screen 9: Arched Mosque on Left + Glass Checklist on Right
                StaggeredEntrance(delayMillis = 80) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .weight(0.42f)
                                .height(310.dp)
                                .clip(RoundedCornerShape(22.dp))
                        ) {
                            Image(
                                painter = painterResource(
                                    id = R.drawable.img_onboarding_mosque_arch_1796962821966
                                ),
                                contentDescription = "Mosque Arch Illustration",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        }

                        Spacer(Modifier.width(10.dp))

                        GlassCard(
                            modifier = Modifier
                                .weight(0.58f)
                                .height(310.dp),
                            cornerRadius = 20.dp
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(14.dp),
                                verticalArrangement = Arrangement.SpaceEvenly
                            ) {
                                SetupChecklistRow(
                                    title = strings.phonePermission,
                                    subtitle = strings.requiredLabel,
                                    granted = permissions.phoneGranted,
                                    testTag = "perm_phone_row",
                                    onClick = {
                                        val list = buildList {
                                            add(Manifest.permission.READ_PHONE_STATE)
                                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                                                add(Manifest.permission.ANSWER_PHONE_CALLS)
                                            }
                                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                                add(Manifest.permission.POST_NOTIFICATIONS)
                                            }
                                        }.toTypedArray()
                                        phonePermissionLauncher.launch(list)
                                    }
                                )

                                SetupChecklistRow(
                                    title = strings.callLogPermission,
                                    subtitle = strings.requiredLabel,
                                    granted = permissions.callLogGranted,
                                    testTag = "perm_call_log_row",
                                    onClick = {
                                        callLogLauncher.launch(Manifest.permission.READ_CALL_LOG)
                                    }
                                )

                                SetupChecklistRow(
                                    title = strings.callScreeningRole,
                                    subtitle = strings.recommendedLabel,
                                    granted = permissions.callScreeningHeld,
                                    testTag = "perm_screening_role_row",
                                    onClick = {
                                        PermissionHelper.createCallScreeningRoleIntent(context)
                                            ?.let { roleLauncher.launch(it) }
                                    }
                                )

                                SetupChecklistRow(
                                    title = strings.batteryOptimization,
                                    subtitle = strings.recommendedLabel,
                                    granted = permissions.batteryOptimizationIgnored,
                                    testTag = "perm_battery_row",
                                    onClick = {
                                        runCatching {
                                            batteryLauncher.launch(
                                                PermissionHelper.createBatteryOptimizationIntent(context)
                                            )
                                        }
                                    }
                                )
                            }
                        }
                    }
                }

                Spacer(Modifier.height(28.dp))

                // Glowing emerald setup progress bar + percentage
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(10.dp)
                            .clip(RoundedCornerShape(5.dp))
                            .background(colors.switchTrackOff)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxHeight()
                                .fillMaxWidth(animatedProgress)
                                .clip(RoundedCornerShape(5.dp))
                                .background(
                                    Brush.horizontalGradient(
                                        listOf(colors.accentPrimary, colors.accentSecondary)
                                    )
                                )
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    Text(
                        text = "${permissions.setupProgressPercent}%",
                        style = MaterialTheme.typography.titleMedium.copy(
                            color = colors.textPrimary,
                            fontWeight = FontWeight.Bold
                        )
                    )
                }

                Spacer(Modifier.height(22.dp))

                EmeraldActionButton(
                    text = strings.getStarted,
                    trailingIcon = Icons.AutoMirrored.Rounded.ArrowForward,
                    onClick = onGetStarted,
                    testTag = "onboarding_get_started_btn",
                    modifier = Modifier.padding(horizontal = 20.dp)
                )

                Spacer(Modifier.height(24.dp))
            }
        }
    }
}

@Composable
private fun SetupChecklistRow(
    title: String,
    subtitle: String,
    granted: Boolean,
    testTag: String,
    onClick: () -> Unit
) {
    val colors = NamazTheme.colors
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 6.dp, horizontal = 4.dp)
            .testTag(testTag),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(26.dp)
                .clip(CircleShape)
                .background(
                    if (granted) colors.accentPrimary else colors.cardSurfaceElevated
                )
                .border(
                    width = 1.dp,
                    color = if (granted) colors.accentPrimary else colors.glassBorder,
                    shape = CircleShape
                ),
            contentAlignment = Alignment.Center
        ) {
            if (granted) {
                Icon(
                    imageVector = Icons.Rounded.Check,
                    contentDescription = "Granted",
                    tint = Color(0xFF042417),
                    modifier = Modifier.size(16.dp)
                )
            }
        }
        Spacer(Modifier.width(10.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 13.sp,
                    color = colors.textPrimary
                )
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall.copy(
                    color = if (granted) colors.accentPrimary else colors.textMuted
                )
            )
        }
    }
}
