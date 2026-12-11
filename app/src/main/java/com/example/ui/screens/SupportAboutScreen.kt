package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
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
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.RocketLaunch
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.VolunteerActivism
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
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.components.GlassCard
import com.example.ui.components.NamazBackground
import com.example.ui.components.NamazBrandTitle
import com.example.ui.components.NamazTopBar
import com.example.ui.components.StaggeredEntrance
import com.example.ui.theme.AppStrings
import com.example.ui.theme.NamazTheme

private data class DonationMethod(
    val name: String,
    val accountNumber: String,
    val accountType: String,
    val accentColor: Color,
    val icon: ImageVector
)

@Composable
fun SupportAboutScreen(
    strings: AppStrings,
    onBack: () -> Unit,
    onShowMessage: (String) -> Unit
) {
    val context = LocalContext.current
    val colors = NamazTheme.colors

    val donationMethods = remember {
        listOf(
            DonationMethod(
                name = "bKash",
                accountNumber = "+880 1700-000000",
                accountType = "Personal / Send Money",
                accentColor = Color(0xFFE2136E),
                icon = Icons.Rounded.VolunteerActivism
            ),
            DonationMethod(
                name = "Nagad",
                accountNumber = "+880 1800-000000",
                accountType = "Personal / Send Money",
                accentColor = Color(0xFFF7941D),
                icon = Icons.Rounded.LocalFireDepartment
            ),
            DonationMethod(
                name = "Rocket",
                accountNumber = "+880 1900-000000",
                accountType = "DBBL Mobile Banking",
                accentColor = Color(0xFF8C3494),
                icon = Icons.Rounded.RocketLaunch
            )
        )
    }

    var activeDonation by remember { mutableStateOf<DonationMethod?>(null) }
    var showPrivacyDialog by remember { mutableStateOf(false) }

    NamazBackground {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
            // Twilight mosque backdrop at top matching Screen 8
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(260.dp)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_home_mosque_header_1796962819701),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxSize()
                        .alpha(0.55f)
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                0f to colors.bgGradientTop.copy(alpha = 0.2f),
                                1f to colors.bgGradientMid
                            )
                        )
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 600.dp)
                    .navigationBarsPadding()
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                NamazTopBar(
                    title = strings.supportAbout,
                    onBack = onBack
                )

                // Golden Mosque Emblem + Brand Title + Tagline + Version
                Box(
                    modifier = Modifier
                        .size(84.dp)
                        .clip(CircleShape)
                        .border(1.dp, colors.goldAccent.copy(alpha = 0.45f), CircleShape)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_emblem_mosque_gold_1796962821129),
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }

                Spacer(Modifier.height(8.dp))
                NamazBrandTitle(fontSize = 30.sp)
                Text(
                    text = strings.protectPeaceTagline,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        color = colors.textSecondary
                    )
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "Version 1.0.0",
                    style = MaterialTheme.typography.titleMedium.copy(
                        color = colors.textPrimary,
                        fontWeight = FontWeight.Medium
                    )
                )

                Spacer(Modifier.height(14.dp))

                Text(
                    text = strings.supportDescription,
                    style = MaterialTheme.typography.bodyLarge.copy(
                        color = colors.textSecondary
                    ),
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 24.dp)
                )

                Spacer(Modifier.height(20.dp))

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    donationMethods.forEachIndexed { idx, method ->
                        StaggeredEntrance(delayMillis = idx * 50) {
                            GlassCard(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("donate_${method.name.lowercase()}"),
                                cornerRadius = 20.dp,
                                onClick = { activeDonation = method }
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
                                            .background(method.accentColor.copy(alpha = 0.2f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = method.icon,
                                            contentDescription = null,
                                            tint = method.accentColor,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                    Spacer(Modifier.width(12.dp))
                                    Text(
                                        text = method.name,
                                        style = MaterialTheme.typography.titleMedium.copy(
                                            color = colors.textPrimary,
                                            fontWeight = FontWeight.SemiBold
                                        ),
                                        modifier = Modifier.weight(1f)
                                    )
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(
                                            text = strings.donate,
                                            style = MaterialTheme.typography.labelLarge.copy(
                                                color = colors.textSecondary
                                            )
                                        )
                                        Spacer(Modifier.width(6.dp))
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                            contentDescription = null,
                                            tint = colors.textSecondary,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(Modifier.height(26.dp))

                // Privacy Policy | Share App Footer
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = strings.privacyPolicy,
                        style = MaterialTheme.typography.labelLarge.copy(
                            color = colors.textSecondary
                        ),
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { showPrivacyDialog = true }
                            .padding(horizontal = 12.dp, vertical = 8.dp)
                            .testTag("support_privacy_btn")
                    )
                    Text(
                        text = "|",
                        color = colors.textMuted,
                        modifier = Modifier.padding(horizontal = 4.dp)
                    )
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .clickable {
                                val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                    type = "text/plain"
                                    putExtra(Intent.EXTRA_SUBJECT, "NamazGuard")
                                    putExtra(
                                        Intent.EXTRA_TEXT,
                                        "Protect your peace during Salah with NamazGuard — smart prayer-time call blocking & automatic silent mode!"
                                    )
                                }
                                context.startActivity(
                                    Intent.createChooser(shareIntent, "Share NamazGuard")
                                )
                            }
                            .padding(horizontal = 12.dp, vertical = 8.dp)
                            .testTag("support_share_btn"),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = strings.shareApp,
                            style = MaterialTheme.typography.labelLarge.copy(
                                color = colors.textSecondary
                            )
                        )
                        Spacer(Modifier.width(6.dp))
                        Icon(
                            imageVector = Icons.Rounded.Share,
                            contentDescription = null,
                            tint = colors.textSecondary,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }

                Spacer(Modifier.height(24.dp))
            }
        }
    }

    activeDonation?.let { method ->
        AlertDialog(
            onDismissRequest = { activeDonation = null },
            containerColor = colors.cardSurfaceElevated,
            titleContentColor = colors.textPrimary,
            textContentColor = colors.textSecondary,
            title = { Text("Support via ${method.name}", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Account Type: ${method.accountType}")
                    GlassCard(
                        modifier = Modifier.fillMaxWidth(),
                        cornerRadius = 14.dp,
                        onClick = {
                            val clipboard =
                                context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                            clipboard.setPrimaryClip(
                                ClipData.newPlainText("Donation Number", method.accountNumber)
                            )
                            onShowMessage("${method.name} number copied to clipboard")
                        }
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = method.accountNumber,
                                color = colors.textPrimary,
                                fontWeight = FontWeight.Bold
                            )
                            Icon(
                                imageVector = Icons.Rounded.ContentCopy,
                                contentDescription = "Copy number",
                                tint = colors.accentPrimary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                    Text(
                        text = "JazakAllahu Khayran for supporting Sadaqah Jariyah development.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        val clipboard =
                            context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                        clipboard.setPrimaryClip(
                            ClipData.newPlainText("Donation Number", method.accountNumber)
                        )
                        onShowMessage("${method.name} number copied")
                        activeDonation = null
                    }
                ) {
                    Text("Copy Number", color = colors.accentPrimary)
                }
            },
            dismissButton = {
                TextButton(onClick = { activeDonation = null }) {
                    Text("Close", color = colors.textSecondary)
                }
            }
        )
    }

    if (showPrivacyDialog) {
        AlertDialog(
            onDismissRequest = { showPrivacyDialog = false },
            containerColor = colors.cardSurfaceElevated,
            titleContentColor = colors.textPrimary,
            textContentColor = colors.textSecondary,
            title = { Text(strings.privacyPolicy, fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    "NamazGuard operates 100% locally on your device. Your Trusted Contacts, Prayer Times, Location coordinates, and Blocked Call records never leave your phone and are never uploaded to any external server."
                )
            },
            confirmButton = {
                TextButton(onClick = { showPrivacyDialog = false }) {
                    Text("OK", color = colors.accentPrimary)
                }
            }
        )
    }
}
