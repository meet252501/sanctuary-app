package com.aistudio.sanctuary.lkmzpq.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import com.aistudio.sanctuary.lkmzpq.ui.*
import com.aistudio.sanctuary.lkmzpq.ui.components.*
import com.aistudio.sanctuary.lkmzpq.ui.viewmodels.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

data class GoalOption(
    val category: String,
    val emoji: String,
    val icon: ImageVector,
    val description: String
)

val GOAL_OPTIONS = listOf(
    GoalOption("Confidence", "💪", Icons.Default.EmojiEvents, "Build unshakeable self-belief"),
    GoalOption("Gratitude", "🙏", Icons.Default.Favorite, "Find joy in every day"),
    GoalOption("Success", "🎯", Icons.Default.TrendingUp, "Achieve your biggest dreams"),
    GoalOption("Love", "❤️", Icons.Default.Spa, "Deepen love and connection"),
    GoalOption("Health", "🌿", Icons.Default.FitnessCenter, "Nurture body and mind"),
    GoalOption("Abundance", "✨", Icons.Default.AutoAwesome, "Attract wealth and flow"),
    GoalOption("Self-Love", "🌸", Icons.Default.SelfImprovement, "Embrace your whole self"),
    GoalOption("Peace", "🕊️", Icons.Default.Waves, "Cultivate inner stillness")
)

@Composable
fun OnboardingScreen(onBegin: (List<String>) -> Unit) {
    var step by remember { mutableStateOf(0) } // 0=Welcome, 1=Goals, 2=Ready
    var selectedGoals by remember { mutableStateOf(setOf<String>()) }
    var animateIn by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        delay(150)
        animateIn = true
    }

    // Re-animate on step changes
    var stepAnimated by remember { mutableStateOf(true) }
    LaunchedEffect(step) {
        stepAnimated = false
        delay(100)
        stepAnimated = true
    }

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        // Step progress dots
        if (step > 0) {
            Row(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 56.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                repeat(3) { i ->
                    val isActive = i == step
                    val isDone = i < step
                    Box(
                        modifier = Modifier
                            .width(if (isActive) 24.dp else 8.dp)
                            .height(8.dp)
                            .clip(CircleShape)
                            .background(
                                if (isActive || isDone) ActiveIndicatorGold
                                else FrostedGlassBorder
                            )
                            .animateContentSize()
                    )
                }
            }
        }

        AnimatedContent(
            targetState = step,
            transitionSpec = {
                (slideInHorizontally(tween(400)) { it / 2 } + fadeIn(tween(400))).togetherWith(
                    slideOutHorizontally(tween(300)) { -it / 2 } + fadeOut(tween(300))
                )
            },
            label = "onboarding_step",
            modifier = Modifier.fillMaxSize()
        ) { currentStep ->
            when (currentStep) {
                0 -> OnboardingWelcomeStep(
                    animateIn = animateIn,
                    onNext = { step = 1 }
                )
                1 -> OnboardingGoalsStep(
                    selectedGoals = selectedGoals,
                    onToggleGoal = { goal ->
                        selectedGoals = if (goal in selectedGoals) {
                            selectedGoals - goal
                        } else {
                            selectedGoals + goal
                        }
                    },
                    onNext = { step = 2 }
                )
                2 -> OnboardingReadyStep(
                    selectedGoals = selectedGoals,
                    onBegin = {
                        onBegin(selectedGoals.toList())
                    }
                )
            }
        }
    }
}

@Composable
private fun OnboardingWelcomeStep(animateIn: Boolean, onNext: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 32.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        AnimatedVisibility(
            visible = animateIn,
            enter = fadeIn(tween(1000)) + slideInVertically(tween(1000)) { -40 }
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                // Lotus Symbol with pulse animation
                val infiniteTransition = rememberInfiniteTransition(label = "lotus_pulse")
                val scale by infiniteTransition.animateFloat(
                    initialValue = 0.95f, targetValue = 1.05f,
                    animationSpec = infiniteRepeatable(tween(2500, easing = EaseInOutSine), RepeatMode.Reverse),
                    label = "lotus_scale"
                )

                Box(
                    modifier = Modifier
                        .size(110.dp)
                        .scale(scale)
                        .background(
                            Brush.radialGradient(
                                listOf(AccentSunsetOrange.copy(alpha = 0.2f), Color.Transparent)
                            ),
                            CircleShape
                        )
                        .border(1.5.dp, AccentSunsetOrange.copy(alpha = 0.4f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Spa,
                        contentDescription = "Sanctuary",
                        tint = AccentSunsetOrange,
                        modifier = Modifier.size(56.dp)
                    )
                }

                Spacer(Modifier.height(32.dp))

                Text(
                    text = "SANCTUARY",
                    fontFamily = FontFamily.Serif,
                    fontSize = 34.sp,
                    fontWeight = FontWeight.Light,
                    letterSpacing = 8.sp,
                    color = TextLightOffwhite,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = "DAILY AFFIRMATIONS",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 4.sp,
                    color = AccentSunsetOrange,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(top = 8.dp)
                )
            }
        }

        Spacer(Modifier.height(48.dp))

        AnimatedVisibility(
            visible = animateIn,
            enter = fadeIn(tween(1200, 300)) + slideInVertically(tween(1200, 300)) { 40 }
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "Your personal mindset sanctuary awaits.",
                    fontFamily = FontFamily.Serif,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Medium,
                    color = TextLightOffwhite,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(16.dp))
                Text(
                    text = "Science-backed affirmations, breathing exercises, gratitude journaling, and mood tracking — all in one beautiful space.",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Light,
                    lineHeight = 24.sp,
                    color = TextMutedGrey,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 8.dp)
                )
            }
        }

        Spacer(Modifier.height(64.dp))

        AnimatedVisibility(
            visible = animateIn,
            enter = fadeIn(tween(1500, 600))
        ) {
            Button(
                onClick = onNext,
                colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                contentPadding = PaddingValues(),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(58.dp)
                    .border(
                        1.dp,
                        Brush.linearGradient(listOf(AccentSunsetOrange, SecondaryDreamLavender)),
                        RoundedCornerShape(29.dp)
                    )
                    .testTag("begin_journey_button")
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.linearGradient(
                                listOf(AccentSunsetOrange.copy(alpha = 0.15f), SecondaryDreamLavender.copy(alpha = 0.15f))
                            ),
                            RoundedCornerShape(29.dp)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "Begin Journey",
                            fontSize = 16.sp, fontWeight = FontWeight.Medium,
                            letterSpacing = 2.sp, color = TextLightOffwhite
                        )
                        Spacer(Modifier.width(8.dp))
                        Icon(
                            Icons.Default.ArrowForward, "Forward",
                            tint = AccentSunsetOrange, modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun OnboardingGoalsStep(
    selectedGoals: Set<String>,
    onToggleGoal: (String) -> Unit,
    onNext: () -> Unit
) {
    Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(Modifier.height(80.dp))
            Text(
                text = "What do you want to work on?",
                fontFamily = FontFamily.Serif,
                fontSize = 26.sp,
                fontWeight = FontWeight.Medium,
                color = TextLightOffwhite,
                textAlign = TextAlign.Center
            )
        Spacer(Modifier.height(8.dp))
        Text(
            text = "Select all that resonate with you.",
            fontSize = 14.sp, color = TextMutedGrey,
            textAlign = TextAlign.Center
        )

        Spacer(Modifier.height(28.dp))

        Column(modifier = Modifier.fillMaxWidth()) {
            val chunkedGoals = GOAL_OPTIONS.chunked(2)
            chunkedGoals.forEach { rowGoals ->
                Row(
                    modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    rowGoals.forEach { goal ->
                        val isSelected = goal.category in selectedGoals
                        val bgColor = if (isSelected) ActiveIndicatorGold.copy(alpha = 0.15f) else FrostedGlassBackground.copy(alpha = 0.5f)
                        val borderColor = if (isSelected) ActiveIndicatorGold else FrostedGlassBorder

                        val scale by animateFloatAsState(
                            targetValue = if (isSelected) 1.03f else 1f,
                            animationSpec = spring(Spring.DampingRatioMediumBouncy),
                            label = "goal_scale_${goal.category}"
                        )

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .scale(scale)
                                .clip(RoundedCornerShape(20.dp))
                                .background(bgColor)
                                .border(1.5.dp, borderColor, RoundedCornerShape(20.dp))
                                .clickable { onToggleGoal(goal.category) }
                                .padding(16.dp)
                                .testTag("goal_chip_${goal.category}")
                        ) {
                            Column(horizontalAlignment = Alignment.Start) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(text = goal.emoji, fontSize = 24.sp)
                                    if (isSelected) {
                                        Icon(
                                            Icons.Default.CheckCircle,
                                            contentDescription = null,
                                            tint = ActiveIndicatorGold,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                                Spacer(Modifier.height(10.dp))
                                Text(
                                    text = goal.category,
                                    fontSize = 14.sp, fontWeight = FontWeight.Bold,
                                    color = if (isSelected) ActiveIndicatorGold else TextLightOffwhite
                                )
                                Text(
                                    text = goal.description,
                                    fontSize = 11.sp, color = TextMutedGrey,
                                    lineHeight = 16.sp,
                                    modifier = Modifier.padding(top = 2.dp)
                                )
                            }
                        }
                    }
                    if (rowGoals.size == 1) {
                        Spacer(Modifier.weight(1f))
                    }
                }
            }
        }

        Spacer(Modifier.height(20.dp))

        Button(
            onClick = onNext,
            enabled = selectedGoals.isNotEmpty(),
            colors = ButtonDefaults.buttonColors(
                containerColor = ActiveIndicatorGold,
                disabledContainerColor = FrostedGlassBorder.copy(alpha = 0.5f)
            ),
            shape = RoundedCornerShape(28.dp),
            modifier = Modifier.fillMaxWidth().height(54.dp).testTag("goals_continue_button")
        ) {
            Text(
                text = if (selectedGoals.isEmpty()) "Select at least one goal"
                       else "Continue with ${selectedGoals.size} goal${if (selectedGoals.size > 1) "s" else ""}",
                fontSize = 15.sp, fontWeight = FontWeight.Bold,
                color = if (selectedGoals.isEmpty()) TextMutedGrey else Color(0xFF2C1600)
            )
        }

        Spacer(Modifier.height(24.dp))
    }
}

@Composable
private fun OnboardingReadyStep(selectedGoals: Set<String>, onBegin: () -> Unit) {
    val infiniteTransition = rememberInfiniteTransition(label = "ready_pulse")
    val glowScale by infiniteTransition.animateFloat(
        initialValue = 0.9f, targetValue = 1.1f,
        animationSpec = infiniteRepeatable(tween(2000, easing = EaseInOutSine), RepeatMode.Reverse),
        label = "glow_scale"
    )

    Column(
        modifier = Modifier.fillMaxSize().padding(32.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(120.dp)
                .scale(glowScale)
                .background(
                    Brush.radialGradient(listOf(ActiveIndicatorGold.copy(alpha = 0.3f), Color.Transparent)),
                    CircleShape
                ),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .size(80.dp)
                    .background(ActiveIndicatorGold.copy(alpha = 0.2f), CircleShape)
                    .border(2.dp, ActiveIndicatorGold, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Default.AutoAwesome, null,
                    tint = ActiveIndicatorGold, modifier = Modifier.size(36.dp)
                )
            }
        }

        Spacer(Modifier.height(32.dp))

        Text(
            text = "Your sanctuary is ready.",
            fontFamily = FontFamily.Serif, fontSize = 28.sp,
            fontWeight = FontWeight.Medium, color = TextLightOffwhite,
            textAlign = TextAlign.Center
        )

        Spacer(Modifier.height(16.dp))

        Text(
            text = "Personalized for ${selectedGoals.size} intention${if (selectedGoals.size > 1) "s" else ""}:",
            fontSize = 14.sp, color = TextMutedGrey, textAlign = TextAlign.Center
        )

        Spacer(Modifier.height(12.dp))

        // Show selected goals as chips
        val chunked = selectedGoals.toList().chunked(3)
        chunked.forEach { row ->
            Row(
                horizontalArrangement = Arrangement.Center,
                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
            ) {
                row.forEach { goal ->
                    val option = GOAL_OPTIONS.find { it.category == goal }
                    Box(
                        modifier = Modifier
                            .padding(horizontal = 4.dp)
                            .clip(RoundedCornerShape(20.dp))
                            .background(ActiveIndicatorGold.copy(alpha = 0.15f))
                            .border(1.dp, ActiveIndicatorGold.copy(alpha = 0.5f), RoundedCornerShape(20.dp))
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = "${option?.emoji ?: "✨"} $goal",
                            fontSize = 12.sp, fontWeight = FontWeight.Bold,
                            color = ActiveIndicatorGold
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(48.dp))

        Button(
            onClick = onBegin,
            colors = ButtonDefaults.buttonColors(containerColor = ActiveIndicatorGold),
            shape = RoundedCornerShape(28.dp),
            modifier = Modifier.fillMaxWidth().height(56.dp).testTag("enter_sanctuary_button")
        ) {
            Text(
                "Enter Sanctuary", fontSize = 16.sp,
                fontWeight = FontWeight.Bold, color = Color(0xFF2C1600)
            )
            Spacer(Modifier.width(8.dp))
            Icon(Icons.Default.Spa, null, tint = Color(0xFF2C1600), modifier = Modifier.size(20.dp))
        }

        Spacer(Modifier.height(16.dp))

        Text(
            text = "You can always change these settings later.",
            fontSize = 12.sp, color = TextMutedGrey, textAlign = TextAlign.Center
        )
    }
}
