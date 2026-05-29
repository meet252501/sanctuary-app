package com.aistudio.sanctuary.lkmzpq.ui.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.aistudio.sanctuary.lkmzpq.database.MoodLogEntity
import com.aistudio.sanctuary.lkmzpq.ui.*
import com.aistudio.sanctuary.lkmzpq.ui.viewmodels.*

@Composable
fun GrowthDashboardScreen(viewModel: SanctuaryViewModel) {
    val allMoodLogs by viewModel.allMoodLogs.collectAsStateWithLifecycle()
    val allAffirmations by viewModel.allAffirmations.collectAsStateWithLifecycle()
    val favoriteAffirmations by viewModel.favoriteAffirmations.collectAsStateWithLifecycle()
    val earnedBadges by viewModel.earnedBadges.collectAsStateWithLifecycle()
    val allStreakDates by viewModel.allStreakDates.collectAsStateWithLifecycle()

    val currentStreak = allStreakDates.size
    val totalAffirmations = allAffirmations.size
    val totalFavorites = favoriteAffirmations.size
    val last7Moods = allMoodLogs.take(7)

    val cardBg = FrostedGlassBackground
    val contentColor = TextLightOffwhite

    // Category distribution from affirmations
    val categoryMap = allAffirmations
        .groupingBy { it.category }
        .eachCount()
        .entries
        .sortedByDescending { it.value }
        .take(5)

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp),
        contentPadding = PaddingValues(bottom = 100.dp)
    ) {
        item {
            Spacer(Modifier.height(8.dp))
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        "GROWTH DASHBOARD", fontSize = 11.sp, fontWeight = FontWeight.Bold,
                        letterSpacing = 2.sp, color = AccentSunsetOrange
                    )
                    Text(
                        "Your mindset journey", fontFamily = FontFamily.Serif,
                        fontSize = 24.sp, color = contentColor, modifier = Modifier.padding(top = 2.dp)
                    )
                }
                Icon(Icons.Default.Insights, null, tint = AccentSunsetOrange, modifier = Modifier.size(28.dp))
            }
        }

        // Stats row
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                listOf(
                    Triple(Icons.Default.LocalFireDepartment, "$currentStreak", "Day Streak"),
                    Triple(Icons.Default.Star, "$totalAffirmations", "Sessions"),
                    Triple(Icons.Default.Favorite, "$totalFavorites", "Favorites"),
                    Triple(Icons.Default.MenuBook, "${allMoodLogs.size}", "Logs")
                ).forEach { (icon, value, label) ->
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(16.dp))
                            .background(cardBg)
                            .border(1.dp, FrostedGlassBorder.copy(alpha = 0.3f), RoundedCornerShape(16.dp))
                            .padding(12.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(icon, contentDescription = null, tint = ActiveIndicatorGold, modifier = Modifier.size(24.dp))
                            Text(value, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = ActiveIndicatorGold)
                            Text(label, fontSize = 9.sp, color = TextMutedGrey, textAlign = TextAlign.Center)
                        }
                    }
                }
            }
        }

        // Mood trend chart
        if (last7Moods.isNotEmpty()) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(24.dp))
                        .background(cardBg)
                        .border(1.dp, FrostedGlassBorder.copy(alpha = 0.3f), RoundedCornerShape(24.dp))
                        .padding(20.dp)
                ) {
                    Column {
                        Text(
                            "MOOD TREND (LAST 7 LOGS)", fontSize = 10.sp, fontWeight = FontWeight.Bold,
                            letterSpacing = 2.sp, color = TextMutedGrey.copy(alpha = 0.7f)
                        )
                        Spacer(Modifier.height(16.dp))
                        MoodTrendChart(moodLogs = last7Moods)
                        Spacer(Modifier.height(12.dp))
                        val avg = last7Moods.map { it.moodScore }.average()
                        val avgLabel = when {
                            avg >= 4.5 -> "Feeling Great!"
                            avg >= 3.5 -> "Feeling Good"
                            avg >= 2.5 -> "Feeling Neutral"
                            else -> "Taking it easy"
                        }
                        val avgIcon = when {
                            avg >= 4.5 -> Icons.Default.SentimentVerySatisfied
                            avg >= 3.5 -> Icons.Default.SentimentSatisfied
                            avg >= 2.5 -> Icons.Default.SentimentNeutral
                            else -> Icons.Default.SentimentDissatisfied
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(avgIcon, contentDescription = null, tint = AccentSunsetOrange, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(avgLabel, fontSize = 13.sp, color = contentColor, fontWeight = FontWeight.Medium)
                        }
                    }
                }
            }
        }

        // Category bar chart
        if (categoryMap.isNotEmpty()) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(24.dp))
                        .background(cardBg)
                        .border(1.dp, FrostedGlassBorder.copy(alpha = 0.3f), RoundedCornerShape(24.dp))
                        .padding(20.dp)
                ) {
                    Column {
                        Text(
                            "AFFIRMATIONS BY CATEGORY", fontSize = 10.sp, fontWeight = FontWeight.Bold,
                            letterSpacing = 2.sp, color = TextMutedGrey.copy(alpha = 0.7f)
                        )
                        Spacer(Modifier.height(16.dp))

                        val maxVal = categoryMap.maxOf { it.value }.toFloat().coerceAtLeast(1f)
                        val barColors = listOf(
                            ActiveIndicatorGold, AccentSunsetOrange, SecondaryDreamLavender,
                            Color(0xFF6EE7B7), Color(0xFF93C5FD)
                        )

                        categoryMap.forEachIndexed { index, entry ->
                            val fillFraction = entry.value / maxVal
                            val animatedFill by animateFloatAsState(
                                targetValue = fillFraction,
                                animationSpec = tween(600, easing = FastOutSlowInEasing),
                                label = "bar"
                            )
                            val barColor = barColors[index % barColors.size]

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    entry.key.take(10),
                                    fontSize = 11.sp, color = contentColor,
                                    modifier = Modifier.width(80.dp)
                                )
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(10.dp)
                                        .clip(RoundedCornerShape(5.dp))
                                        .background(FrostedGlassBorder.copy(alpha = 0.2f))
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth(animatedFill)
                                            .fillMaxHeight()
                                            .clip(RoundedCornerShape(5.dp))
                                            .background(
                                                Brush.horizontalGradient(
                                                    listOf(barColor, barColor.copy(alpha = 0.6f))
                                                )
                                            )
                                    )
                                }
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    "${entry.value}",
                                    fontSize = 11.sp, fontWeight = FontWeight.Bold,
                                    color = barColor
                                )
                            }
                        }
                    }
                }
            }
        }

        // Achievement Badges
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .background(cardBg)
                    .border(1.dp, FrostedGlassBorder.copy(alpha = 0.3f), RoundedCornerShape(24.dp))
                    .padding(20.dp)
            ) {
                Column {
                    Text(
                        "ACHIEVEMENT BADGES", fontSize = 10.sp, fontWeight = FontWeight.Bold,
                        letterSpacing = 2.sp, color = TextMutedGrey.copy(alpha = 0.7f)
                    )
                    Spacer(Modifier.height(16.dp))

                    val earnedIds = earnedBadges.map { it.badgeId }.toSet()

                    LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        items(ALL_BADGES) { badge ->
                            val isEarned = badge.id in earnedIds
                            BadgeCard(badge = badge, isEarned = isEarned, contentColor = contentColor)
                        }
                    }
                }
            }
        }

        // Personal Insights
        item {
            val avgMood = if (allMoodLogs.isNotEmpty()) allMoodLogs.take(7).map { it.moodScore }.average() else 0.0
            val topCategory = categoryMap.firstOrNull()?.key ?: "Mindfulness"
            val insights = buildList {
                if (currentStreak >= 3) add("You've been consistent for $currentStreak days! Keep it up.")
                if (avgMood >= 4.0) add("Your average mood has been ${String.format("%.1f", avgMood)}/5 — you're thriving!")
                if (totalFavorites >= 5) add("You've saved $totalFavorites affirmations. Your library is growing beautifully.")
                add("You engage most with $topCategory affirmations.")
                if (allMoodLogs.isEmpty()) add("Start logging your mood after sessions for personalized insights.")
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .background(cardBg)
                    .border(1.dp, FrostedGlassBorder.copy(alpha = 0.3f), RoundedCornerShape(24.dp))
                    .padding(20.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        "PERSONAL INSIGHTS", fontSize = 10.sp, fontWeight = FontWeight.Bold,
                        letterSpacing = 2.sp, color = TextMutedGrey.copy(alpha = 0.7f)
                    )
                    insights.forEach { insight ->
                        Row(verticalAlignment = Alignment.Top, modifier = Modifier.fillMaxWidth()) {
                            Icon(
                                Icons.Default.AutoAwesome,
                                contentDescription = null,
                                tint = ActiveIndicatorGold,
                                modifier = Modifier.size(16.dp).padding(top = 2.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(insight, fontSize = 14.sp, color = contentColor, lineHeight = 22.sp)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MoodTrendChart(moodLogs: List<MoodLogEntity>) {
    if (moodLogs.isEmpty()) return

    val lineColor = AccentSunsetOrange
    val fillColor = AccentSunsetOrange.copy(alpha = 0.12f)
    val gridLineColor = FrostedGlassBorder.copy(alpha = 0.2f)
    val moodValues = moodLogs.reversed().map { it.moodScore.toFloat() }

    Canvas(
        modifier = Modifier
            .fillMaxWidth()
            .height(120.dp)
    ) {
        val w = size.width
        val h = size.height
        val pad = 16.dp.toPx()
        val chartW = w - pad * 2
        val chartH = h - pad * 2
        val count = moodValues.size

        fun xFor(i: Int) = pad + (i.toFloat() / (count - 1).coerceAtLeast(1)) * chartW
        fun yFor(v: Float) = pad + chartH - ((v - 1f) / 4f) * chartH

        // Grid lines
        for (v in 1..5) {
            val y = yFor(v.toFloat())
            drawLine(
                color = gridLineColor,
                start = Offset(pad, y),
                end = Offset(w - pad, y),
                strokeWidth = 0.8.dp.toPx()
            )
        }

        if (count >= 2) {
            // Fill path
            val fillPath = Path().apply {
                moveTo(xFor(0), yFor(moodValues[0]))
                for (i in 1 until count) lineTo(xFor(i), yFor(moodValues[i]))
                lineTo(xFor(count - 1), h - pad)
                lineTo(xFor(0), h - pad)
                close()
            }
            drawPath(fillPath, brush = Brush.verticalGradient(listOf(fillColor, Color.Transparent)))

            // Line path
            val linePath = Path().apply {
                moveTo(xFor(0), yFor(moodValues[0]))
                for (i in 1 until count) lineTo(xFor(i), yFor(moodValues[i]))
            }
            drawPath(linePath, color = lineColor, style = Stroke(width = 2.dp.toPx()))
        }

        // Dots
        for (i in moodValues.indices) {
            drawCircle(color = lineColor, radius = 4.dp.toPx(), center = Offset(xFor(i), yFor(moodValues[i])))
            drawCircle(color = Color.Black.copy(alpha = 0.4f), radius = 2.5.dp.toPx(), center = Offset(xFor(i), yFor(moodValues[i])))
        }
    }
}

@Composable
private fun BadgeCard(badge: BadgeDefinition, isEarned: Boolean, contentColor: Color) {
    val scale by animateFloatAsState(
        targetValue = if (isEarned) 1f else 0.88f,
        animationSpec = spring(Spring.DampingRatioMediumBouncy),
        label = "badge_scale"
    )
    val badgeBgColor = if (isEarned) ActiveIndicatorGold.copy(alpha = 0.15f) else FrostedGlassBorder.copy(alpha = 0.2f)
    val earnedBorderColor = if (isEarned) ActiveIndicatorGold else FrostedGlassBorder.copy(alpha = 0.3f)

    Column(
        modifier = Modifier
            .width(72.dp)
            .scale(scale),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(52.dp)
                .background(badgeBgColor, CircleShape)
                .border(2.dp, earnedBorderColor, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            val iconVector = when (badge.iconName) {
                "eco" -> Icons.Default.Eco
                "military_tech" -> Icons.Default.MilitaryTech
                "emoji_events" -> Icons.Default.EmojiEvents
                "workspace_premium" -> Icons.Default.WorkspacePremium
                else -> Icons.Default.Star
            }
            Icon(
                imageVector = if (isEarned) iconVector else Icons.Default.Lock,
                contentDescription = null,
                tint = if (isEarned) ActiveIndicatorGold else TextMutedGrey.copy(alpha = 0.5f),
                modifier = Modifier.size(28.dp)
            )
        }
        Spacer(Modifier.height(8.dp))
        Text(
            badge.title,
            fontSize = 10.sp, fontWeight = FontWeight.Bold,
            color = if (isEarned) ActiveIndicatorGold else TextMutedGrey.copy(alpha = 0.5f),
            textAlign = TextAlign.Center, lineHeight = 14.sp
        )
        Text(
            "${badge.requiredStreakDays}d",
            fontSize = 9.sp, color = TextMutedGrey.copy(alpha = 0.6f)
        )
    }
}
