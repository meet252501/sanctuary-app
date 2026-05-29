package com.aistudio.sanctuary.lkmzpq.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aistudio.sanctuary.lkmzpq.ui.viewmodels.SanctuaryViewModel

private data class SenseStep(
    val number: Int,
    val sense: String,
    val icon: String,
    val prompt: String,
    val color: Color
)

private val SOS_STEPS = listOf(
    SenseStep(5, "SEE", "👁", "Look around you. Name 5 things you can see right now — a color, a shape, a texture, a light, an object.", Color(0xFF8B5CF6)),
    SenseStep(4, "TOUCH", "✋", "Feel 4 things around you. The chair beneath you, the warmth of your skin, the temperature of the air, any fabric nearby.", Color(0xFF3B82F6)),
    SenseStep(3, "HEAR", "👂", "Listen closely. Identify 3 sounds — distant traffic, your own breath, the hum of a device, a bird, the quiet.", Color(0xFF10B981)),
    SenseStep(2, "SMELL", "👃", "Notice 2 scents around you — the air, your clothing, anything edible nearby, or simply the neutral scent of this moment.", Color(0xFFF59E0B)),
    SenseStep(1, "TASTE", "👅", "Notice 1 thing you can taste — the subtle flavor in your mouth, or take a small sip of water and feel it land.", Color(0xFFEC4899))
)

@Composable
fun SOSScreen(viewModel: SanctuaryViewModel) {
    val sosStep by viewModel.sosStep.collectAsState()
    val isSosActive by viewModel.isSosActive.collectAsState()

    val pulseAnim = rememberInfiniteTransition(label = "sos_pulse")
    val pulseScale by pulseAnim.animateFloat(
        initialValue = 1f,
        targetValue = 1.08f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = EaseInOutSine),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse_scale"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.radialGradient(
                    listOf(Color(0xFF0D0D1A), Color(0xFF1A0A2E), Color(0xFF0D0D1A)),
                    radius = 1500f
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        if (!isSosActive || sosStep == 0) {
            // Landing screen
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(24.dp),
                modifier = Modifier.padding(32.dp)
            ) {
                Text("🆘", fontSize = 64.sp)

                Text(
                    "5-4-3-2-1\nGrounding",
                    fontSize = 32.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    textAlign = TextAlign.Center
                )

                Text(
                    "Use your five senses to anchor yourself\nto this present moment.",
                    fontSize = 16.sp,
                    color = Color.White.copy(alpha = 0.7f),
                    textAlign = TextAlign.Center,
                    lineHeight = 24.sp
                )

                Button(
                    onClick = { viewModel.startSOS() },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF8B5CF6)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Text("Begin Grounding", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                }

                TextButton(onClick = { viewModel.navigateTo(com.aistudio.sanctuary.lkmzpq.ui.viewmodels.SanctuaryScreen.Home) }) {
                    Text("Return Home", color = Color.White.copy(alpha = 0.5f))
                }
            }
        } else {
            // Active SOS step
            val currentStep = SOS_STEPS.getOrNull(sosStep - 1)

            if (currentStep != null) {
                AnimatedContent(
                    targetState = sosStep,
                    transitionSpec = {
                        slideInHorizontally(
                            initialOffsetX = { it },
                            animationSpec = tween(400, easing = EaseOutCubic)
                        ) togetherWith slideOutHorizontally(
                            targetOffsetX = { -it },
                            animationSpec = tween(400, easing = EaseInCubic)
                        )
                    },
                    label = "sos_step_content"
                ) { step ->
                    val stepData = SOS_STEPS.getOrNull(step - 1) ?: currentStep

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(28.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(32.dp)
                    ) {
                        // Step indicator
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.alpha(0.6f)
                        ) {
                            SOS_STEPS.forEachIndexed { idx, s ->
                                Box(
                                    modifier = Modifier
                                        .size(if (idx == step - 1) 10.dp else 6.dp)
                                        .clip(CircleShape)
                                        .background(
                                            if (idx < step) stepData.color else Color.White.copy(0.3f)
                                        )
                                )
                            }
                        }

                        // Big emoji with pulse
                        Box(
                            modifier = Modifier
                                .size(160.dp)
                                .scale(pulseScale)
                                .clip(CircleShape)
                                .background(stepData.color.copy(alpha = 0.15f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(stepData.icon, fontSize = 72.sp)
                        }

                        // Number badge
                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(stepData.color)
                                .padding(horizontal = 20.dp, vertical = 8.dp)
                        ) {
                            Text(
                                "${stepData.number} × ${stepData.sense}",
                                color = Color.White,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 20.sp,
                                letterSpacing = 3.sp
                            )
                        }

                        Text(
                            stepData.prompt,
                            fontSize = 17.sp,
                            color = Color.White.copy(alpha = 0.88f),
                            textAlign = TextAlign.Center,
                            lineHeight = 26.sp,
                            modifier = Modifier.padding(horizontal = 8.dp)
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        Button(
                            onClick = { viewModel.nextSOSStep() },
                            colors = ButtonDefaults.buttonColors(containerColor = stepData.color),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(56.dp),
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Text(
                                if (step == 5) "Complete Grounding ✓" else "Next →",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        TextButton(onClick = { viewModel.dismissSOS() }) {
                            Text("Exit", color = Color.White.copy(alpha = 0.4f))
                        }
                    }
                }
            }
        }
    }
}
