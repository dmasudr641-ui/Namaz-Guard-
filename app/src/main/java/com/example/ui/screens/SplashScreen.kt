package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.components.GlowingCircularMosqueLoader
import com.example.ui.components.NamazBrandTitle
import com.example.ui.theme.NamazTheme
import com.example.ui.theme.PlusJakartaFontFamily
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(
    onFinished: () -> Unit
) {
    val colors = NamazTheme.colors
    var logoVisible by remember { mutableStateOf(false) }
    var textVisible by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        logoVisible = true
        delay(500)
        textVisible = true
        delay(2000)
        onFinished()
    }

    val logoAlpha by animateFloatAsState(
        targetValue = if (logoVisible) 1f else 0f,
        animationSpec = tween(800, easing = FastOutSlowInEasing),
        label = "logo_fade"
    )
    val logoScale by animateFloatAsState(
        targetValue = if (logoVisible) 1.05f else 0.88f,
        animationSpec = tween(800, easing = FastOutSlowInEasing),
        label = "logo_scale"
    )

    val infinite = rememberInfiniteTransition(label = "splash_parallax")
    val bgScale by infinite.animateFloat(
        initialValue = 1.0f,
        targetValue = 1.05f,
        animationSpec = infiniteRepeatable(
            animation = tween(6000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "bg_drift"
    )
    val starTwinkle by infinite.animateFloat(
        initialValue = 0.3f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(2200, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "star_twinkle"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.bgDeep)
    ) {
        // Full-bleed atmospheric mosque & arch background with subtle parallax scale
        Image(
            painter = painterResource(id = R.drawable.img_splash_mosque_bg_1796962821201),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxSize()
                .scale(bgScale)
        )

        // Subtle dark vignette for crisp text readability + twinkling star points
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0f to Color.Black.copy(alpha = 0.25f),
                        0.45f to Color(0xFF041412).copy(alpha = 0.55f),
                        0.85f to Color.Black.copy(alpha = 0.30f),
                        1f to Color.Black.copy(alpha = 0.50f)
                    )
                )
        )

        Canvas(modifier = Modifier.fillMaxSize()) {
            val stars = listOf(
                Offset(size.width * 0.22f, size.height * 0.21f),
                Offset(size.width * 0.45f, size.height * 0.16f),
                Offset(size.width * 0.62f, size.height * 0.25f),
                Offset(size.width * 0.80f, size.height * 0.30f),
                Offset(size.width * 0.16f, size.height * 0.34f)
            )
            stars.forEachIndexed { idx, pt ->
                val a = if (idx % 2 == 0) starTwinkle else 1.2f - starTwinkle
                drawCircle(
                    color = colors.goldSoft.copy(alpha = a.coerceIn(0.2f, 0.9f)),
                    radius = if (idx % 2 == 0) 2.5.dp.toPx() else 1.8.dp.toPx(),
                    center = pt
                )
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .systemBarsPadding()
                .padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Spacer(Modifier.weight(0.55f))

            // Golden mosque arch emblem (Fade In + Slight Scale)
            Box(
                modifier = Modifier
                    .size(116.dp)
                    .alpha(logoAlpha)
                    .scale(logoScale)
                    .clip(CircleShape)
                    .border(
                        width = 1.dp,
                        color = colors.goldAccent.copy(alpha = 0.35f),
                        shape = CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_emblem_mosque_gold_1796962821129),
                    contentDescription = "NamazGuard Emblem",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }

            Spacer(Modifier.height(14.dp))

            // NamazGuard brand title + gold divider + tagline (0.5s delay slide-up fade)
            AnimatedVisibility(
                visible = textVisible,
                enter = fadeIn(tween(550)) + slideInVertically(tween(550)) { it / 3 }
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    NamazBrandTitle(fontSize = 38.sp)

                    Spacer(Modifier.height(8.dp))

                    // Gold horizontal divider with small mosque arch mark
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center,
                        modifier = Modifier.fillMaxWidth(0.76f)
                    ) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(1.dp)
                                .background(
                                    Brush.horizontalGradient(
                                        listOf(Color.Transparent, colors.goldAccent)
                                    )
                                )
                        )
                        Canvas(
                            modifier = Modifier
                                .padding(horizontal = 10.dp)
                                .size(22.dp)
                        ) {
                            val p = Path().apply {
                                moveTo(size.width * 0.2f, size.height * 0.9f)
                                lineTo(size.width * 0.2f, size.height * 0.45f)
                                cubicTo(
                                    size.width * 0.2f, size.height * 0.15f,
                                    size.width * 0.5f, size.height * 0.05f,
                                    size.width * 0.5f, size.height * 0.05f
                                )
                                cubicTo(
                                    size.width * 0.5f, size.height * 0.05f,
                                    size.width * 0.8f, size.height * 0.15f,
                                    size.width * 0.8f, size.height * 0.45f
                                )
                                lineTo(size.width * 0.8f, size.height * 0.9f)
                                close()
                            }
                            drawPath(p, color = colors.goldAccent)
                        }
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(1.dp)
                                .background(
                                    Brush.horizontalGradient(
                                        listOf(colors.goldAccent, Color.Transparent)
                                    )
                                )
                        )
                    }

                    Spacer(Modifier.height(8.dp))

                    Text(
                        text = stringResource(id = R.string.app_tagline),
                        fontFamily = PlusJakartaFontFamily,
                        fontSize = 15.sp,
                        letterSpacing = 0.6.sp,
                        color = colors.textPrimary.copy(alpha = 0.92f),
                        textAlign = TextAlign.Center
                    )
                }
            }

            Spacer(Modifier.height(34.dp))

            // Circular Glow Ring Loader (1.5s infinite clockwise)
            GlowingCircularMosqueLoader()

            Spacer(Modifier.height(14.dp))

            Text(
                text = stringResource(id = R.string.splash_loading),
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.SemiBold,
                    color = Color.White
                )
            )

            Spacer(Modifier.height(6.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Text(
                    text = stringResource(id = R.string.splash_dua),
                    style = MaterialTheme.typography.bodyMedium.copy(
                        color = colors.textSecondary
                    )
                )
                Spacer(Modifier.width(6.dp))
                Icon(
                    imageVector = Icons.Outlined.FavoriteBorder,
                    contentDescription = null,
                    tint = colors.accentPrimary,
                    modifier = Modifier.size(17.dp)
                )
            }

            Spacer(Modifier.weight(1f))
        }
    }
}
