package com.aistudio.sanctuary.lkmzpq.ui.components

import com.aistudio.sanctuary.lkmzpq.ui.viewmodels.SanctuaryScreen

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.aistudio.sanctuary.lkmzpq.ui.viewmodels.SanctuaryViewModel

import com.aistudio.sanctuary.lkmzpq.ui.SanctuaryTheme
import com.aistudio.sanctuary.lkmzpq.ui.ActiveIndicatorGold
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.roundToInt
import androidx.compose.ui.unit.dp

@Composable
fun SanctuaryAtmosphericBackground(
    isBlurEnabled: Boolean,
    fluidity: Float,
    isSilenceMode: Boolean,
    currentScreen: SanctuaryScreen,
    isDarkTheme: Boolean,
    viewModel: SanctuaryViewModel? = null,
    theme: SanctuaryTheme = SanctuaryTheme.CELESTIAL_DARK
) {
    val infiniteTransition = rememberInfiniteTransition(label = "ambient_mesh_pulse")

    // Organic floating offsets for mesh orbs
    val time by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 2f * Math.PI.toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = (20000 / (fluidity / 50f)).roundToInt(), easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "time"
    )

    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 0.85f,
        targetValue = 1.15f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = (10000 / (fluidity / 50f)).roundToInt(), easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse_scale"
    )

    val breathePhase = viewModel?.breathePhase?.collectAsStateWithLifecycle()?.value ?: "BREATHE IN"
    val breatheScale by animateFloatAsState(
        targetValue = when (breathePhase) {
            "BREATHE IN" -> 1.35f
            "HOLD" -> 1.35f
            else -> 0.75f
        },
        animationSpec = tween(4000, easing = EaseInOutCirc),
        label = "bg_breathe_scale"
    )

    Box(modifier = Modifier.fillMaxSize()) {
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .alpha(if (isBlurEnabled) 0.95f else 0.5f)
        ) {
            val width = size.width
            val height = size.height
            val centerPt = this.center

            val startC = if (isDarkTheme) theme.darkStartColor else theme.lightStartColor
            val endC = if (isDarkTheme) theme.darkEndColor else theme.lightEndColor

            // Animated base gradient
            drawRect(
                brush = Brush.verticalGradient(
                    colors = listOf(startC, endC)
                )
            )

            // Dynamic Mesh Orbs (floating organically based on time)
            val orb1X = width * 0.2f + width * 0.15f * cos(time)
            val orb1Y = height * 0.2f + height * 0.15f * sin(time)
            
            val orb2X = width * 0.8f + width * 0.15f * cos(time + Math.PI.toFloat())
            val orb2Y = height * 0.8f + height * 0.15f * sin(time * 0.8f)

            val orb3X = width * 0.5f + width * 0.2f * sin(time * 1.5f)
            val orb3Y = height * 0.5f + height * 0.2f * cos(time * 1.2f)

            val orbColor = if (isDarkTheme) Color.White.copy(alpha = 0.05f) else Color.Black.copy(alpha = 0.03f)
            val highlightColor = if (isDarkTheme) Color(0xFFFCB973).copy(alpha = 0.1f) else Color(0xFF5A5A40).copy(alpha = 0.1f)

            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(orbColor, Color.Transparent),
                    radius = size.minDimension * 0.9f * pulseScale
                ),
                center = Offset(orb1X, orb1Y)
            )

            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(highlightColor, Color.Transparent),
                    radius = size.minDimension * 0.8f * (2f - pulseScale)
                ),
                center = Offset(orb2X, orb2Y)
            )

            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(orbColor, Color.Transparent),
                    radius = size.minDimension * 0.7f * pulseScale
                ),
                center = Offset(orb3X, orb3Y)
            )

            // Screen-specific Overlays
            when (currentScreen) {
                SanctuaryScreen.Explore -> {
                    val strokeColor = if (isDarkTheme) Color(0xFF81C784) else Color(0xFF344E41)
                    for (i in 1..4) {
                        drawCircle(
                            color = strokeColor.copy(alpha = 0.04f * i),
                            radius = (size.minDimension * 0.22f * i) * pulseScale,
                            center = centerPt,
                            style = Stroke(width = if (isDarkTheme) 2.dp.toPx() else 1.6.dp.toPx())
                        )
                    }
                }
                SanctuaryScreen.BreatheSession -> {
                    val bColor1 = if (isDarkTheme) Color(0xFF14B8A6).copy(alpha = 0.22f) else Color(0xFFA3B18A).copy(alpha = 0.28f)
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(bColor1, Color.Transparent),
                            radius = kotlin.math.max(1f, size.minDimension * 0.9f * breatheScale)
                        ),
                        center = centerPt
                    )
                }
                SanctuaryScreen.Sleep -> {
                    if (isDarkTheme) {
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(Color(0xFFFEF3C7).copy(alpha = 0.22f), Color.Transparent),
                                radius = 70.dp.toPx()
                            ),
                            center = Offset(width * 0.78f, height * 0.22f)
                        )
                        drawCircle(color = Color(0xFFFDE68A), radius = 24.dp.toPx(), center = Offset(width * 0.78f, height * 0.22f))
                        drawCircle(color = Color(0xFF0C1220), radius = 22.dp.toPx(), center = Offset(width * 0.78f - 8.dp.toPx(), height * 0.22f - 4.dp.toPx()))
                    }
                }
                else -> {}
            }
        }
    }
}

