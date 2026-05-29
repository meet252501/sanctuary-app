package com.aistudio.sanctuary.lkmzpq.ui.screens

import com.aistudio.sanctuary.lkmzpq.ui.viewmodels.SanctuaryScreen

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import com.aistudio.sanctuary.lkmzpq.ui.*
import com.aistudio.sanctuary.lkmzpq.ui.components.*
import com.aistudio.sanctuary.lkmzpq.ui.viewmodels.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun PaywallScreen(viewModel: SanctuaryViewModel) {
    var selectedPlan by remember { mutableStateOf("YEARLY") }

    val config = LocalConfiguration.current
    val screenH = config.screenHeightDp
    val screenW = config.screenWidthDp
    val isSmall = screenH < 700
    val isVerySmall = screenH < 600

    // Adaptive sizing
    val iconSize = if (isVerySmall) 56.dp else if (isSmall) 70.dp else 90.dp
    val titleSize = if (isVerySmall) 22.sp else if (isSmall) 26.sp else 30.sp
    val bodySize = if (isSmall) 12.sp else 14.sp
    val featureSize = if (isSmall) 12.sp else 13.sp
    val btnHeight = if (isSmall) 50.dp else 56.dp
    val cardPad = if (isSmall) 12.dp else 16.dp
    val sectionGap = if (isVerySmall) 8.dp else if (isSmall) 12.dp else 16.dp

    // Diamond pulse animation
    val infiniteTransition = rememberInfiniteTransition(label = "pulse")
    val diamondScale by infiniteTransition.animateFloat(
        initialValue = 0.92f,
        targetValue = 1.08f,
        animationSpec = infiniteRepeatable(
            animation = tween(1800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "diamond_scale"
    )
    val glowAlpha by infiniteTransition.animateFloat(
        initialValue = 0.15f,
        targetValue = 0.35f,
        animationSpec = infiniteRepeatable(
            animation = tween(1800, easing = EaseInOutSine),
            repeatMode = RepeatMode.Reverse
        ),
        label = "glow_alpha"
    )

    Box(
        modifier = Modifier.fillMaxSize()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = (screenW * 0.06f).dp)
                .padding(top = 16.dp, bottom = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(sectionGap)
        ) {

            // ── Animated Diamond Hero ─────────────────────────────
            Box(contentAlignment = Alignment.Center) {
                // Outer glow
                Box(
                    modifier = Modifier
                        .size(iconSize * 1.8f)
                        .background(
                            Brush.radialGradient(
                                listOf(
                                    ActiveIndicatorGold.copy(alpha = glowAlpha),
                                    Color.Transparent
                                )
                            ),
                            CircleShape
                        )
                )
                // Inner circle
                Box(
                    modifier = Modifier
                        .size(iconSize)
                        .scale(diamondScale)
                        .background(
                            Brush.radialGradient(
                                listOf(
                                    ActiveIndicatorGold.copy(alpha = 0.25f),
                                    Color.Transparent
                                )
                            ),
                            CircleShape
                        )
                        .border(1.5.dp, ActiveIndicatorGold.copy(alpha = 0.6f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Default.Diamond,
                        contentDescription = null,
                        tint = ActiveIndicatorGold,
                        modifier = Modifier.size(iconSize * 0.55f)
                    )
                }
            }

            // ── Title ─────────────────────────────────────────────
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    "Sanctuary",
                    fontFamily = FontFamily.Serif,
                    fontSize = titleSize,
                    fontWeight = FontWeight.Light,
                    letterSpacing = 4.sp,
                    color = TextLightOffwhite,
                    textAlign = TextAlign.Center
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .background(ActiveIndicatorGold, RoundedCornerShape(4.dp))
                            .padding(horizontal = 10.dp, vertical = 3.dp)
                    ) {
                        Text(
                            "PREMIUM",
                            fontSize = if (isSmall) 9.sp else 10.sp,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 2.sp,
                            color = CoreDeepNavy
                        )
                    }
                }
                if (!isVerySmall) {
                    Spacer(Modifier.height(2.dp))
                    Text(
                        "Your full sanctuary awaits. Unlock everything.",
                        fontSize = bodySize,
                        color = TextMutedGrey,
                        textAlign = TextAlign.Center,
                        lineHeight = (bodySize.value * 1.5f).sp
                    )
                }
            }

            // ── Feature list ──────────────────────────────────────
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(FrostedGlassBackground, RoundedCornerShape(16.dp))
                    .border(1.dp, FrostedGlassBorder, RoundedCornerShape(16.dp))
                    .padding(cardPad),
                verticalArrangement = Arrangement.spacedBy(if (isSmall) 8.dp else 12.dp)
            ) {
                listOf(
                    Pair(Icons.Default.AutoAwesome, "AI Affirmation Generator"),
                    Pair(Icons.Default.Bedtime, "Premium Sleep Soundscapes"),
                    Pair(Icons.Default.Psychology, "CBT Belief Reframing"),
                    Pair(Icons.Default.BarChart, "Advanced Mood Analytics"),
                    Pair(Icons.Default.Block, "100% Ad-Free Experience")
                ).forEach { (icon, text) ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(if (isSmall) 26.dp else 30.dp)
                                .background(ActiveIndicatorGold.copy(alpha = 0.12f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                icon, null,
                                tint = ActiveIndicatorGold,
                                modifier = Modifier.size(if (isSmall) 13.dp else 15.dp)
                            )
                        }
                        Text(text, fontSize = featureSize, color = TextLightOffwhite, modifier = Modifier.weight(1f))
                        Icon(Icons.Default.CheckCircle, null, tint = ActiveIndicatorGold.copy(alpha = 0.7f), modifier = Modifier.size(14.dp))
                    }
                }
            }

            // ── Plan Selection ────────────────────────────────────
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Monthly
                PlanCard(
                    modifier = Modifier.weight(1f),
                    isSelected = selectedPlan == "MONTHLY",
                    onClick = { selectedPlan = "MONTHLY" },
                    label = "Monthly",
                    price = "$2.99",
                    period = "/ mo",
                    badge = null,
                    isSmall = isSmall,
                    cardPad = cardPad
                )
                // Yearly
                PlanCard(
                    modifier = Modifier.weight(1f),
                    isSelected = selectedPlan == "YEARLY",
                    onClick = { selectedPlan = "YEARLY" },
                    label = "Yearly",
                    price = "$19.99",
                    period = "/ yr",
                    badge = "SAVE 44%",
                    isSmall = isSmall,
                    cardPad = cardPad,
                    highlight = true
                )
            }

            // ── CTA Button ────────────────────────────────────────
            Button(
                onClick = {
                    viewModel.activatePremium()
                    viewModel.navigateTo(SanctuaryScreen.Home)
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(btnHeight),
                colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                contentPadding = PaddingValues(),
                shape = RoundedCornerShape(btnHeight / 2)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.linearGradient(
                                listOf(
                                    ActiveIndicatorGold,
                                    AccentSunsetOrange
                                )
                            ),
                            RoundedCornerShape(btnHeight / 2)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            Icons.Default.Diamond, null,
                            tint = CoreDeepNavy,
                            modifier = Modifier.size(if (isSmall) 16.dp else 18.dp)
                        )
                        Text(
                            "Start 3-Day Free Trial",
                            fontSize = if (isSmall) 14.sp else 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = CoreDeepNavy,
                            letterSpacing = 0.5.sp
                        )
                    }
                }
            }

            // ── Restore / Legal ───────────────────────────────────
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    "No payment now · Cancel anytime",
                    fontSize = if (isSmall) 10.sp else 11.sp,
                    color = TextMutedGrey,
                    textAlign = TextAlign.Center
                )
                Text(
                    "By continuing you agree to our Terms & Privacy Policy",
                    fontSize = 9.sp,
                    color = TextMutedGrey.copy(alpha = 0.6f),
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

@Composable
private fun PlanCard(
    modifier: Modifier = Modifier,
    isSelected: Boolean,
    onClick: () -> Unit,
    label: String,
    price: String,
    period: String,
    badge: String?,
    isSmall: Boolean,
    cardPad: androidx.compose.ui.unit.Dp,
    highlight: Boolean = false
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(
                if (isSelected)
                    Brush.linearGradient(listOf(ActiveIndicatorGold.copy(alpha = 0.18f), Color.Transparent))
                else
                    SolidColor(FrostedGlassBackground)
            )
            .border(
                if (isSelected) 2.dp else 1.dp,
                if (isSelected) ActiveIndicatorGold else FrostedGlassBorder,
                RoundedCornerShape(16.dp)
            )
            .clickable { onClick() }
            .padding(vertical = cardPad, horizontal = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(2.dp)) {
            if (highlight) {
                Box(
                    modifier = Modifier
                        .background(ActiveIndicatorGold, RoundedCornerShape(6.dp))
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Text("BEST VALUE", fontSize = 7.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 1.sp, color = CoreDeepNavy)
                }
                Spacer(Modifier.height(2.dp))
            } else if (!isSmall) {
                Spacer(Modifier.height(16.dp))
            }
            Text(
                label,
                fontSize = if (isSmall) 11.sp else 13.sp,
                fontWeight = FontWeight.Medium,
                color = if (isSelected) TextLightOffwhite else TextMutedGrey
            )
            Row(verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    price,
                    fontSize = if (isSmall) 18.sp else 22.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = if (isSelected) ActiveIndicatorGold else TextMutedGrey
                )
                Text(
                    period,
                    fontSize = if (isSmall) 9.sp else 10.sp,
                    color = TextMutedGrey,
                    modifier = Modifier.padding(bottom = 3.dp)
                )
            }
            if (badge != null) {
                Box(
                    modifier = Modifier
                        .background(AccentSunsetOrange.copy(alpha = 0.15f), RoundedCornerShape(6.dp))
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Text(badge, fontSize = 8.sp, fontWeight = FontWeight.Bold, color = AccentSunsetOrange)
                }
            }
        }
    }
}
