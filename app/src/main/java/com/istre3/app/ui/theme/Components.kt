package com.istre3.app.ui.theme

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Card with subtle arc-reactor blue glow border */
@Composable
fun ArcGlowCard(
    modifier: Modifier = Modifier,
    glowColor: Color = ArcBlue,
    contentPadding: Dp = SpacingL,
    content: @Composable ColumnScope.() -> Unit,
) {
    Card(
        modifier = modifier
            .border(
                width = 1.dp,
                color = glowColor.copy(alpha = 0.25f),
                shape = RoundedCornerShape(RadiusMedium),
            )
            .shadow(
                elevation = ElevationMedium,
                shape = RoundedCornerShape(RadiusMedium),
                ambientColor = glowColor.copy(alpha = 0.15f),
                spotColor = glowColor.copy(alpha = 0.15f),
            ),
        shape = RoundedCornerShape(RadiusMedium),
        colors = CardDefaults.cardColors(containerColor = Gunmetal),
    ) {
        Column(modifier = Modifier.padding(contentPadding), content = content)
    }
}

/** Arc Reactor loading spinner — concentric rotating rings */
@Composable
fun ArcReactorSpinner(modifier: Modifier = Modifier, size: Dp = 48.dp) {
    val infiniteTransition = rememberInfiniteTransition(label = "arc")
    val rotation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(2000, easing = LinearEasing),
        ),
        label = "rotation",
    )

    Canvas(modifier = modifier.size(size)) {
        val strokeWidth = 3.dp.toPx()
        val outerRadius = this.size.minDimension / 2 - strokeWidth
        val innerRadius = outerRadius * 0.6f
        val coreRadius = outerRadius * 0.2f
        val center = Offset(this.size.width / 2, this.size.height / 2)

        drawArc(
            color = Gold,
            startAngle = rotation,
            sweepAngle = 270f,
            useCenter = false,
            topLeft = Offset(center.x - outerRadius, center.y - outerRadius),
            size = Size(outerRadius * 2, outerRadius * 2),
            style = Stroke(width = strokeWidth, cap = StrokeCap.Round),
        )
        drawArc(
            color = ArcBlue,
            startAngle = -rotation,
            sweepAngle = 200f,
            useCenter = false,
            topLeft = Offset(center.x - innerRadius, center.y - innerRadius),
            size = Size(innerRadius * 2, innerRadius * 2),
            style = Stroke(width = strokeWidth * 0.8f, cap = StrokeCap.Round),
        )
        drawCircle(color = ArcBlue, radius = coreRadius, center = center)
        drawCircle(color = ArcBlue.copy(alpha = 0.3f), radius = coreRadius * 1.6f, center = center)
    }
}

/** Gold gradient primary action button with proper touch target */
@Composable
fun GoldButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    Button(
        onClick = onClick,
        modifier = modifier
            .defaultMinSize(minWidth = MinTouchTarget, minHeight = MinTouchTarget)
            .heightIn(min = MinTouchTarget),
        enabled = enabled,
        shape = RoundedCornerShape(RadiusSmall),
        colors = ButtonDefaults.buttonColors(
            containerColor = Gold,
            contentColor = SuitBlack,
            disabledContainerColor = GoldDim,
            disabledContentColor = SuitBlack.copy(alpha = 0.6f),
        ),
    ) {
        Text(
            text = text,
            fontWeight = FontWeight.Bold,
            fontSize = 15.sp,
        )
    }
}

/** Brand (red-orange) gradient button — matches admin panel */
@Composable
fun BrandButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    val gradient = Brush.linearGradient(listOf(BrandOrange, BrandRed))
    Box(
        modifier = modifier
            .defaultMinSize(minWidth = MinTouchTarget, minHeight = MinTouchTarget)
            .heightIn(min = MinTouchTarget)
            .clip(RoundedCornerShape(RadiusSmall))
            .background(if (enabled) gradient else Brush.linearGradient(listOf(DarkPanel, DarkPanel))),
    ) {
        Button(
            onClick = onClick,
            enabled = enabled,
            shape = RoundedCornerShape(RadiusSmall),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color.Transparent,
                contentColor = Color.White,
                disabledContainerColor = Color.Transparent,
                disabledContentColor = TextTertiary,
            ),
            modifier = Modifier.fillMaxSize(),
        ) {
            Text(text, fontWeight = FontWeight.Bold, fontSize = 15.sp)
        }
    }
}

/** Colored status badge with glow — uses labelMedium (12sp) */
@Composable
fun StatusBadge(
    text: String,
    color: Color,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .shadow(ElevationSmall, RoundedCornerShape(RadiusXSmall), ambientColor = color.copy(alpha = 0.4f), spotColor = color.copy(alpha = 0.4f))
            .background(color.copy(alpha = 0.15f), RoundedCornerShape(RadiusXSmall))
            .border(1.dp, color.copy(alpha = 0.4f), RoundedCornerShape(RadiusXSmall))
            .padding(horizontal = SpacingS, vertical = SpacingXS),
    ) {
        Text(
            text = text,
            color = color,
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
        )
    }
}

/** Red pulsing indicator for new/urgent items */
@Composable
fun PulseIndicator(modifier: Modifier = Modifier) {
    val infiniteTransition = rememberInfiniteTransition(label = "pulse")
    val scale by infiniteTransition.animateFloat(
        initialValue = 0.8f,
        targetValue = 1.4f,
        animationSpec = infiniteRepeatable(
            animation = tween(800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "pulseScale",
    )
    val alpha by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 0.3f,
        animationSpec = infiniteRepeatable(
            animation = tween(800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "pulseAlpha",
    )

    Box(modifier = modifier.size(IconSizeXS), contentAlignment = Alignment.Center) {
        Box(
            modifier = Modifier
                .size((12 * scale).dp)
                .background(HotRed.copy(alpha = alpha * 0.4f), CircleShape),
        )
        Box(
            modifier = Modifier
                .size(8.dp)
                .background(HotRed, CircleShape),
        )
    }
}

/** Full-screen loading overlay with arc reactor spinner */
@Composable
fun ArcLoadingOverlay(message: String = "Loading...") {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(SuitBlack.copy(alpha = 0.85f)),
        contentAlignment = Alignment.Center,
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            ArcReactorSpinner(size = 64.dp)
            Spacer(modifier = Modifier.height(SpacingL))
            Text(message, color = ArcBlue, fontSize = 14.sp)
        }
    }
}

/** Error card with retry button */
@Composable
fun ErrorCard(
    message: String,
    modifier: Modifier = Modifier,
    onRetry: (() -> Unit)? = null,
) {
    ArcGlowCard(modifier = modifier, glowColor = HotRed) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                Icons.Default.ErrorOutline,
                contentDescription = "Error",
                tint = HotRed,
                modifier = Modifier.size(IconSizeM),
            )
            Spacer(Modifier.width(SpacingM))
            Text(
                text = message,
                color = TextPrimary,
                fontSize = 13.sp,
                modifier = Modifier.weight(1f),
            )
        }
        if (onRetry != null) {
            Spacer(Modifier.height(SpacingM))
            OutlinedButton(
                onClick = onRetry,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = MinTouchTarget),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = HotRed),
                shape = RoundedCornerShape(RadiusSmall),
            ) {
                Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(IconSizeS))
                Spacer(Modifier.width(SpacingS))
                Text("RETRY", fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
            }
        }
    }
}

/** Centered empty state with icon + message */
@Composable
fun EmptyStateView(
    title: String,
    subtitle: String? = null,
    icon: ImageVector? = null,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier.fillMaxSize().padding(SpacingXL),
        contentAlignment = Alignment.Center,
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            if (icon != null) {
                Box(
                    modifier = Modifier
                        .size(72.dp)
                        .clip(CircleShape)
                        .background(DarkPanel),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(icon, contentDescription = null, tint = TextSecondary, modifier = Modifier.size(32.dp))
                }
                Spacer(Modifier.height(SpacingL))
            }
            Text(title, color = TextPrimary, fontSize = 16.sp, fontWeight = FontWeight.Medium)
            if (subtitle != null) {
                Spacer(Modifier.height(SpacingXS))
                Text(subtitle, color = TextSecondary, fontSize = 13.sp)
            }
        }
    }
}

/** Shimmer skeleton card for loading list items */
@Composable
fun SkeletonCard(modifier: Modifier = Modifier, height: Dp = 100.dp) {
    val transition = rememberInfiniteTransition(label = "shimmer")
    val progress by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1400, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "shimmerProgress",
    )

    val brush = Brush.linearGradient(
        colors = listOf(DarkPanel, BorderSubtle, DarkPanel),
        start = Offset(progress * 600f - 300f, 0f),
        end = Offset(progress * 600f, 0f),
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .clip(RoundedCornerShape(RadiusMedium))
            .background(Gunmetal)
            .border(1.dp, BorderSubtle, RoundedCornerShape(RadiusMedium)),
    ) {
        Column(Modifier.padding(SpacingL)) {
            Box(
                Modifier
                    .fillMaxWidth(0.4f)
                    .height(12.dp)
                    .clip(RoundedCornerShape(RadiusXSmall))
                    .background(brush),
            )
            Spacer(Modifier.height(SpacingM))
            Box(
                Modifier
                    .fillMaxWidth(0.7f)
                    .height(16.dp)
                    .clip(RoundedCornerShape(RadiusXSmall))
                    .background(brush),
            )
            Spacer(Modifier.height(SpacingS))
            Box(
                Modifier
                    .fillMaxWidth(0.5f)
                    .height(12.dp)
                    .clip(RoundedCornerShape(RadiusXSmall))
                    .background(brush),
            )
        }
    }
}

/** Skeleton list — multiple skeleton cards */
@Composable
fun SkeletonList(
    modifier: Modifier = Modifier,
    count: Int = 4,
    itemHeight: Dp = 100.dp,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(SpacingL),
        verticalArrangement = Arrangement.spacedBy(SpacingM),
    ) {
        repeat(count) { SkeletonCard(height = itemHeight) }
    }
}

/** Section title with consistent styling */
@Composable
fun SectionTitle(
    text: String,
    modifier: Modifier = Modifier,
    color: Color = Gold,
) {
    Text(
        text = text,
        color = color,
        fontSize = 16.sp,
        fontWeight = FontWeight.SemiBold,
        modifier = modifier,
    )
}

/** Standardized text input with app styling */
@Composable
fun IstrTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    singleLine: Boolean = true,
    keyboardType: KeyboardType = KeyboardType.Text,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    isError: Boolean = false,
    errorMessage: String? = null,
    helperText: String? = null,
    enabled: Boolean = true,
) {
    Column(modifier = modifier) {
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            label = { Text(label) },
            singleLine = singleLine,
            enabled = enabled,
            isError = isError,
            visualTransformation = visualTransformation,
            keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(RadiusSmall),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = ArcBlue,
                unfocusedBorderColor = BorderDefault,
                focusedLabelColor = ArcBlue,
                unfocusedLabelColor = TextSecondary,
                cursorColor = ArcBlue,
                errorBorderColor = HotRed,
                errorLabelColor = HotRed,
                focusedTextColor = TextPrimary,
                unfocusedTextColor = TextPrimary,
            ),
        )
        if (isError && errorMessage != null) {
            Spacer(Modifier.height(SpacingXS))
            Text(errorMessage, color = HotRed, fontSize = 12.sp)
        } else if (helperText != null) {
            Spacer(Modifier.height(SpacingXS))
            Text(helperText, color = TextTertiary, fontSize = 12.sp)
        }
    }
}

/** Stat card for dashboard metrics */
@Composable
fun StatCard(
    label: String,
    value: String,
    color: Color,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
) {
    ArcGlowCard(modifier = modifier, glowColor = color) {
        if (icon != null) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(RoundedCornerShape(RadiusSmall))
                    .background(color.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(IconSizeM))
            }
            Spacer(Modifier.height(SpacingS))
        }
        Text(label, color = TextSecondary, fontSize = 11.sp)
        Spacer(Modifier.height(SpacingXS))
        Text(value, color = color, fontSize = 24.sp, fontWeight = FontWeight.Bold)
    }
}
