package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.NamazTheme
import com.example.ui.theme.OutfitFontFamily
import kotlinx.coroutines.delay

@Composable
fun NamazBackground(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    val colors = NamazTheme.colors
    val infinite = rememberInfiniteTransition(label = "bg_ambient")
    val shimmerAlpha by infinite.animateFloat(
        initialValue = 0.25f,
        targetValue = 0.55f,
        animationSpec = infiniteRepeatable(
            animation = tween(4200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "glow_pulse"
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        colors.bgGradientTop,
                        colors.bgGradientMid,
                        colors.bgGradientBottom
                    )
                )
            )
            .drawBehind {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            colors.accentPrimary.copy(alpha = 0.14f * shimmerAlpha),
                            Color.Transparent
                        ),
                        center = Offset(size.width * 0.5f, size.height * 0.18f),
                        radius = size.width * 0.78f
                    ),
                    radius = size.width * 0.78f,
                    center = Offset(size.width * 0.5f, size.height * 0.18f)
                )
            },
        content = content
    )
}

@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 20.dp,
    borderColor: Color = NamazTheme.colors.glassBorder,
    containerColor: Color = NamazTheme.colors.cardSurface,
    onClick: (() -> Unit)? = null,
    content: @Composable BoxScope.() -> Unit
) {
    val shape = RoundedCornerShape(cornerRadius)
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed && onClick != null) 0.985f else 1f,
        animationSpec = spring(stiffness = 500f),
        label = "card_press"
    )

    val clickModifier = if (onClick != null) {
        Modifier.clickable(
            interactionSource = interactionSource,
            indication = ripple(color = NamazTheme.colors.accentPrimary.copy(alpha = 0.2f)),
            onClick = onClick
        )
    } else Modifier

    Box(
        modifier = modifier
            .scale(scale)
            .clip(shape)
            .background(containerColor, shape)
            .border(1.dp, borderColor, shape)
            .then(clickModifier),
        content = content
    )
}

@Composable
fun EmeraldActionButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    testTag: String = "action_button",
    leadingIcon: ImageVector? = null,
    trailingIcon: ImageVector? = null,
    enabled: Boolean = true
) {
    val colors = NamazTheme.colors
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed && enabled) 0.97f else 1f,
        animationSpec = spring(stiffness = 600f),
        label = "btn_scale"
    )
    val shape = RoundedCornerShape(26.dp)
    val bgBrush = if (enabled) {
        Brush.horizontalGradient(listOf(colors.accentPrimary, colors.accentSecondary))
    } else {
        Brush.horizontalGradient(listOf(colors.switchTrackOff, colors.switchTrackOff))
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(54.dp)
            .scale(scale)
            .testTag(testTag)
            .drawBehind {
                if (enabled) {
                    drawRoundRect(
                        color = colors.accentGlow,
                        topLeft = Offset(4f, 8f),
                        size = size,
                        cornerRadius = androidx.compose.ui.geometry.CornerRadius(26.dp.toPx(), 26.dp.toPx())
                    )
                }
            }
            .clip(shape)
            .background(bgBrush, shape)
            .border(
                width = 1.dp,
                color = if (enabled) Color.White.copy(alpha = 0.25f) else colors.glassBorder,
                shape = shape
            )
            .clickable(
                enabled = enabled,
                interactionSource = interactionSource,
                indication = ripple(color = Color.White),
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
            modifier = Modifier.padding(horizontal = 20.dp)
        ) {
            if (leadingIcon != null) {
                Icon(
                    imageVector = leadingIcon,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(Modifier.width(10.dp))
            }
            Text(
                text = text,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.SemiBold,
                    color = Color.White
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (trailingIcon != null) {
                Spacer(Modifier.width(10.dp))
                Icon(
                    imageVector = trailingIcon,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

@Composable
fun NamazSwitch(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    testTag: String = "namaz_switch"
) {
    val colors = NamazTheme.colors
    val trackColor by animateColorAsState(
        targetValue = if (checked) colors.accentPrimary else colors.switchTrackOff,
        animationSpec = tween(220),
        label = "switch_track"
    )
    val thumbOffset by animateDpAsState(
        targetValue = if (checked) 22.dp else 2.dp,
        animationSpec = spring(dampingRatio = 0.75f, stiffness = 500f),
        label = "switch_thumb"
    )

    Box(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .testTag(testTag)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            ) { onCheckedChange(!checked) },
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .width(48.dp)
                .height(28.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(trackColor)
                .border(
                    width = 1.dp,
                    color = if (checked) Color.White.copy(alpha = 0.25f) else colors.glassBorder,
                    shape = RoundedCornerShape(14.dp)
                )
        ) {
            Box(
                modifier = Modifier
                    .offset(x = thumbOffset, y = 2.dp)
                    .size(24.dp)
                    .clip(CircleShape)
                    .background(Color.White)
            )
        }
    }
}

@Composable
fun NamazTopBar(
    title: String,
    onBack: (() -> Unit)? = null,
    trailingAction: (@Composable () -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val colors = NamazTheme.colors
    Row(
        modifier = modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (onBack != null) {
            IconButton(
                onClick = onBack,
                modifier = Modifier
                    .size(48.dp)
                    .testTag("top_bar_back")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = "Back",
                    tint = colors.textPrimary
                )
            }
        } else {
            Spacer(Modifier.width(48.dp))
        }

        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge.copy(
                fontWeight = FontWeight.SemiBold,
                color = colors.textPrimary
            ),
            modifier = Modifier.weight(1f),
            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )

        if (trailingAction != null) {
            Box(modifier = Modifier.size(48.dp), contentAlignment = Alignment.Center) {
                trailingAction()
            }
        } else {
            Spacer(Modifier.width(48.dp))
        }
    }
}

@Composable
fun NamazBrandTitle(
    fontSize: androidx.compose.ui.unit.TextUnit = 26.sp,
    modifier: Modifier = Modifier
) {
    val colors = NamazTheme.colors
    Text(
        text = buildAnnotatedString {
            withStyle(SpanStyle(color = Color.White, fontWeight = FontWeight.Bold)) {
                append("Namaz")
            }
            withStyle(SpanStyle(color = colors.accentPrimary, fontWeight = FontWeight.Bold)) {
                append("Guard")
            }
        },
        fontFamily = OutfitFontFamily,
        fontSize = fontSize,
        letterSpacing = (-0.3).sp,
        modifier = modifier
    )
}

@Composable
fun StaggeredEntrance(
    delayMillis: Int = 0,
    content: @Composable () -> Unit
) {
    var visible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        if (delayMillis > 0) delay(delayMillis.toLong())
        visible = true
    }
    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(tween(340, easing = FastOutSlowInEasing)) +
            slideInVertically(tween(340, easing = FastOutSlowInEasing)) { it / 6 }
    ) {
        content()
    }
}

@Composable
fun GlowingCircularMosqueLoader(
    modifier: Modifier = Modifier
) {
    val colors = NamazTheme.colors
    val infinite = rememberInfiniteTransition(label = "splash_loader")
    val sweepRotation by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(1500, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "clockwise_ring"
    )

    Box(
        modifier = modifier.size(92.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val strokeWidth = 5.dp.toPx()
            drawCircle(
                color = colors.accentPrimary.copy(alpha = 0.16f),
                style = Stroke(width = strokeWidth)
            )
            drawArc(
                brush = Brush.sweepGradient(
                    0f to Color.Transparent,
                    0.5f to colors.accentPrimary.copy(alpha = 0.35f),
                    1f to colors.accentPrimary
                ),
                startAngle = sweepRotation,
                sweepAngle = 220f,
                useCenter = false,
                style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
            )

            // Crisp miniature mosque silhouette inside ring matching reference
            val cx = size.width / 2f
            val baseY = size.height * 0.70f
            val w = size.width * 0.44f
            val domePath = Path().apply {
                moveTo(cx - w * 0.48f, baseY)
                lineTo(cx - w * 0.48f, baseY - w * 0.25f)
                lineTo(cx - w * 0.32f, baseY - w * 0.25f)
                // Central dome
                cubicTo(
                    cx - w * 0.32f, baseY - w * 0.62f,
                    cx - w * 0.08f, baseY - w * 0.72f,
                    cx, baseY - w * 0.80f
                )
                cubicTo(
                    cx + w * 0.08f, baseY - w * 0.72f,
                    cx + w * 0.32f, baseY - w * 0.62f,
                    cx + w * 0.32f, baseY - w * 0.25f
                )
                lineTo(cx + w * 0.48f, baseY - w * 0.25f)
                lineTo(cx + w * 0.48f, baseY)
                close()
            }
            drawPath(domePath, color = colors.accentPrimary.copy(alpha = 0.55f))
            // Left & right slim minarets
            drawLine(
                color = colors.accentPrimary.copy(alpha = 0.55f),
                start = Offset(cx - w * 0.42f, baseY),
                end = Offset(cx - w * 0.42f, baseY - w * 0.68f),
                strokeWidth = 2.5.dp.toPx(),
                cap = StrokeCap.Round
            )
            drawLine(
                color = colors.accentPrimary.copy(alpha = 0.55f),
                start = Offset(cx + w * 0.42f, baseY),
                end = Offset(cx + w * 0.42f, baseY - w * 0.68f),
                strokeWidth = 2.5.dp.toPx(),
                cap = StrokeCap.Round
            )
        }
    }
}
