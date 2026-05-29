package com.aistudio.sanctuary.lkmzpq.ui.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.aistudio.sanctuary.lkmzpq.ui.*
import com.aistudio.sanctuary.lkmzpq.ui.viewmodels.SanctuaryViewModel
import com.aistudio.sanctuary.lkmzpq.ui.viewmodels.SanctuaryScreen
import kotlin.math.roundToInt

@Composable
fun SettingsScreen(viewModel: SanctuaryViewModel) {
    val goalsPref by viewModel.goalPreferences.collectAsStateWithLifecycle()
    val isBlurEnabled by viewModel.isCinematicBlurEnabled.collectAsStateWithLifecycle()
    val fluidity by viewModel.ambientFluidity.collectAsStateWithLifecycle()
    val streakDates by viewModel.allStreakDates.collectAsStateWithLifecycle()
    val isDark by viewModel.isDarkTheme.collectAsStateWithLifecycle()
    val affirmationIntensity by viewModel.affirmationIntensity.collectAsStateWithLifecycle()
    val currentTheme by viewModel.currentTheme.collectAsStateWithLifecycle()
    val isPremiumUser by viewModel.isPremiumUser.collectAsStateWithLifecycle()

    val config = LocalConfiguration.current
    val screenWidth = config.screenWidthDp.dp
    val isSmallScreen = config.screenHeightDp < 700

    val currentStreak = viewModel.calculateStreak(streakDates)
    val cardPadding = if (isSmallScreen) 14.dp else 20.dp
    val sectionSpacing = if (isSmallScreen) 14.dp else 20.dp

    val contentColor = if (isDark) TextLightOffwhite else Color(0xFF1E293B)
    val cardBg = if (isDark) FrostedGlassBackground else Color.White.copy(alpha = 0.6f)
    val cardBorder = if (isDark) FrostedGlassBorder else Color(0xFF1E293B).copy(alpha = 0.08f)

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = if (isSmallScreen) 16.dp else 24.dp),
        verticalArrangement = Arrangement.spacedBy(sectionSpacing),
        contentPadding = PaddingValues(bottom = 120.dp, top = if (isSmallScreen) 60.dp else 80.dp)
    ) {

        // ── Profile Card ──────────────────────────────────────────
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.linearGradient(
                            listOf(
                                ActiveIndicatorGold.copy(alpha = 0.12f),
                                SecondaryDreamLavender.copy(alpha = 0.08f)
                            )
                        ),
                        RoundedCornerShape(24.dp)
                    )
                    .border(1.dp, ActiveIndicatorGold.copy(alpha = 0.3f), RoundedCornerShape(24.dp))
                    .padding(cardPadding),
                contentAlignment = Alignment.Center
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // Avatar
                    Box(
                        modifier = Modifier
                            .size(if (isSmallScreen) 56.dp else 70.dp)
                            .background(ActiveIndicatorGold.copy(alpha = 0.15f), CircleShape)
                            .border(2.dp, ActiveIndicatorGold.copy(alpha = 0.6f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Default.Spa, null,
                            tint = ActiveIndicatorGold,
                            modifier = Modifier.size(if (isSmallScreen) 28.dp else 36.dp)
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            "Celestial Voyager",
                            fontFamily = FontFamily.Serif,
                            fontSize = if (isSmallScreen) 16.sp else 20.sp,
                            fontWeight = FontWeight.Medium,
                            color = contentColor
                        )
                        Text(
                            "Member since October 2023",
                            fontSize = if (isSmallScreen) 11.sp else 12.sp,
                            color = TextMutedGrey
                        )
                        Spacer(Modifier.height(6.dp))
                        // Streak badge
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            modifier = Modifier
                                .background(ActiveIndicatorGold.copy(alpha = 0.15f), RoundedCornerShape(10.dp))
                                .padding(horizontal = 8.dp, vertical = 3.dp)
                        ) {
                            Icon(Icons.Default.Whatshot, null, tint = AccentSunsetOrange, modifier = Modifier.size(12.dp))
                            Text("$currentStreak day streak", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = AccentSunsetOrange)
                        }
                    }
                    if (isPremiumUser) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(Icons.Default.WorkspacePremium, null, tint = ActiveIndicatorGold, modifier = Modifier.size(22.dp))
                            Text("PRO", fontSize = 9.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 1.sp, color = ActiveIndicatorGold)
                        }
                    }
                }
            }
        }

        // ── Streak Stats Row ──────────────────────────────────────
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                listOf(
                    Triple(Icons.Default.Whatshot, "$currentStreak", "Current Streak"),
                    Triple(Icons.Default.DateRange, "${streakDates.size}", "Total Days"),
                    Triple(Icons.Default.AutoAwesome, "${(streakDates.size * 3)}", "Affirmations")
                ).forEach { (icon, value, label) ->
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .background(cardBg, RoundedCornerShape(16.dp))
                            .border(1.dp, cardBorder, RoundedCornerShape(16.dp))
                            .padding(vertical = if (isSmallScreen) 10.dp else 14.dp, horizontal = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(icon, null, tint = AccentSunsetOrange, modifier = Modifier.size(if (isSmallScreen) 18.dp else 22.dp))
                            Spacer(Modifier.height(4.dp))
                            Text(value, fontSize = if (isSmallScreen) 16.sp else 20.sp, fontWeight = FontWeight.Bold, color = contentColor)
                            Text(label, fontSize = 9.sp, color = TextMutedGrey, textAlign = TextAlign.Center)
                        }
                    }
                }
            }
        }

        // ── Premium Upgrade (only if not premium) ─────────────────
        if (!isPremiumUser) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.linearGradient(listOf(Color(0xFF1A0D2E), Color(0xFF0D1520))),
                            RoundedCornerShape(20.dp)
                        )
                        .border(1.dp, ActiveIndicatorGold.copy(alpha = 0.4f), RoundedCornerShape(20.dp))
                        .clickable { viewModel.navigateTo(SanctuaryScreen.Paywall) }
                        .padding(cardPadding)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Diamond, null, tint = ActiveIndicatorGold, modifier = Modifier.size(28.dp))
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Upgrade to Premium", fontSize = if (isSmallScreen) 14.sp else 16.sp, fontWeight = FontWeight.Bold, color = ActiveIndicatorGold)
                            Text("Unlock all features — 3-day free trial", fontSize = 11.sp, color = TextMutedGrey)
                        }
                        Icon(Icons.Default.ChevronRight, null, tint = ActiveIndicatorGold)
                    }
                }
            }
        }

        // ── Appearance Settings ───────────────────────────────────
        item {
            SectionCard(title = "Appearance", cardBg = cardBg, cardBorder = cardBorder) {
                // Dark Theme Toggle
                SettingsRow(
                    icon = if (isDark) Icons.Default.NightsStay else Icons.Default.WbSunny,
                    iconTint = SecondaryDreamLavender,
                    title = "Dark Theme",
                    subtitle = if (isDark) "Celestial dark mode active" else "Organic light mode active",
                    contentColor = contentColor,
                    isSmall = isSmallScreen
                ) {
                    Switch(
                        checked = isDark,
                        onCheckedChange = { viewModel.toggleDarkTheme() },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = ActiveIndicatorGold,
                            checkedTrackColor = ActiveIndicatorGold.copy(alpha = 0.4f),
                            uncheckedThumbColor = TextMutedGrey,
                            uncheckedTrackColor = TextMutedGrey.copy(alpha = 0.3f)
                        )
                    )
                }

                HorizontalDivider(color = cardBorder, modifier = Modifier.padding(vertical = 4.dp))

                // Cinematic Blur Toggle
                SettingsRow(
                    icon = Icons.Default.Flare,
                    iconTint = Color(0xFF60A5FA),
                    title = "Cinematic Blur",
                    subtitle = "Dynamic depth-of-field layers",
                    contentColor = contentColor,
                    isSmall = isSmallScreen
                ) {
                    Switch(
                        checked = isBlurEnabled,
                        onCheckedChange = { viewModel.toggleCinematicBlur() },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = ActiveIndicatorGold,
                            checkedTrackColor = ActiveIndicatorGold.copy(alpha = 0.4f),
                            uncheckedThumbColor = TextMutedGrey,
                            uncheckedTrackColor = TextMutedGrey.copy(alpha = 0.3f)
                        )
                    )
                }

                HorizontalDivider(color = cardBorder, modifier = Modifier.padding(vertical = 4.dp))

                // Theme Picker
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Default.ColorLens, null, tint = AccentSunsetOrange, modifier = Modifier.size(18.dp))
                        Text("Colour Theme", fontSize = if (isSmallScreen) 13.sp else 15.sp, fontWeight = FontWeight.Medium, color = contentColor)
                    }
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        items(SanctuaryTheme.values().toList()) { theme ->
                            val isSelected = currentTheme == theme
                            val startC = if (isDark) theme.darkStartColor else theme.lightStartColor
                            val endC = if (isDark) theme.darkEndColor else theme.lightEndColor
                            val themeSize = if (isSmallScreen) 52.dp else 64.dp
                            Box(
                                modifier = Modifier
                                    .size(themeSize)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(Brush.verticalGradient(listOf(startC, endC)))
                                    .border(
                                        if (isSelected) 2.5.dp else 1.dp,
                                        if (isSelected) ActiveIndicatorGold else Color.White.copy(alpha = 0.1f),
                                        RoundedCornerShape(12.dp)
                                    )
                                    .clickable { viewModel.setTheme(theme) },
                                contentAlignment = Alignment.Center
                            ) {
                                if (isSelected) {
                                    Icon(Icons.Default.CheckCircle, null, tint = ActiveIndicatorGold, modifier = Modifier.size(20.dp))
                                }
                            }
                        }
                    }
                }

                HorizontalDivider(color = cardBorder, modifier = Modifier.padding(vertical = 4.dp))

                // Ambient Fluidity Slider
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Default.Waves, null, tint = Color(0xFF34D399), modifier = Modifier.size(18.dp))
                            Text("Ambient Fluidity", fontSize = if (isSmallScreen) 13.sp else 15.sp, fontWeight = FontWeight.Medium, color = contentColor)
                        }
                        Text(
                            "${fluidity.roundToInt()}%",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = ActiveIndicatorGold
                        )
                    }
                    Slider(
                        value = fluidity,
                        onValueChange = { viewModel.updateAmbientFluidity(it) },
                        valueRange = 10f..100f,
                        colors = SliderDefaults.colors(
                            thumbColor = ActiveIndicatorGold,
                            activeTrackColor = ActiveIndicatorGold,
                            inactiveTrackColor = ActiveIndicatorGold.copy(alpha = 0.2f)
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }

        // ── Affirmation Settings ──────────────────────────────────
        item {
            SectionCard(title = "Affirmations", cardBg = cardBg, cardBorder = cardBorder) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Default.Equalizer, null, tint = SecondaryDreamLavender, modifier = Modifier.size(18.dp))
                    Text("Intensity Level", fontSize = if (isSmallScreen) 13.sp else 15.sp, fontWeight = FontWeight.Medium, color = contentColor)
                }
                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf("gentle", "moderate", "bold").forEach { intensity ->
                        val isSelected = affirmationIntensity == intensity
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(12.dp))
                                .background(
                                    if (isSelected) ActiveIndicatorGold.copy(alpha = 0.2f)
                                    else cardBg
                                )
                                .border(
                                    if (isSelected) 1.5.dp else 1.dp,
                                    if (isSelected) ActiveIndicatorGold else cardBorder,
                                    RoundedCornerShape(12.dp)
                                )
                                .clickable { viewModel.setAffirmationIntensity(intensity) }
                                .padding(vertical = if (isSmallScreen) 8.dp else 10.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    when (intensity) {
                                        "gentle" -> "🌸"
                                        "moderate" -> "⚡"
                                        else -> "🔥"
                                    },
                                    fontSize = if (isSmallScreen) 16.sp else 20.sp
                                )
                                Spacer(Modifier.height(2.dp))
                                Text(
                                    intensity.replaceFirstChar { it.uppercase() },
                                    fontSize = if (isSmallScreen) 10.sp else 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isSelected) ActiveIndicatorGold else TextMutedGrey
                                )
                            }
                        }
                    }
                }
            }
        }

        // ── Goal Preferences ──────────────────────────────────────
        item {
            SectionCard(title = "My Goals", cardBg = cardBg, cardBorder = cardBorder) {
                if (goalsPref.isEmpty()) {
                    Text("No goals set yet.", fontSize = 13.sp, color = TextMutedGrey)
                } else {
                    val chunked = goalsPref.chunked(2)
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        chunked.forEach { row ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                row.forEach { pref ->
                                    val isActive = pref.isSelected
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(
                                                if (isActive) ActiveIndicatorGold.copy(alpha = 0.15f) else cardBg
                                            )
                                            .border(
                                                1.dp,
                                                if (isActive) ActiveIndicatorGold.copy(alpha = 0.5f) else cardBorder,
                                                RoundedCornerShape(12.dp)
                                            )
                                            .clickable { viewModel.toggleGoalPreference(pref) }
                                            .padding(horizontal = 10.dp, vertical = if (isSmallScreen) 8.dp else 10.dp),
                                        contentAlignment = Alignment.CenterStart
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Text(
                                                pref.category,
                                                fontSize = if (isSmallScreen) 11.sp else 12.sp,
                                                fontWeight = FontWeight.Medium,
                                                color = if (isActive) ActiveIndicatorGold else contentColor
                                            )
                                            if (isActive) {
                                                Icon(
                                                    Icons.Default.CheckCircle, null,
                                                    tint = ActiveIndicatorGold,
                                                    modifier = Modifier.size(14.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                                if (row.size == 1) Spacer(Modifier.weight(1f))
                            }
                        }
                    }
                }
            }
        }

        // ── Notifications & Reminders ─────────────────────────────
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(cardBg, RoundedCornerShape(16.dp))
                    .border(1.dp, cardBorder, RoundedCornerShape(16.dp))
                    .clickable { viewModel.navigateTo(SanctuaryScreen.Reminders) }
                    .padding(cardPadding)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .background(AccentSunsetOrange.copy(alpha = 0.15f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.Notifications, null, tint = AccentSunsetOrange, modifier = Modifier.size(18.dp))
                        }
                        Spacer(Modifier.width(12.dp))
                        Column {
                            Text("Manage Reminders", fontSize = if (isSmallScreen) 13.sp else 15.sp, fontWeight = FontWeight.Bold, color = contentColor)
                            Text("Schedule daily affirmation alerts", fontSize = 11.sp, color = TextMutedGrey)
                        }
                    }
                    Icon(Icons.Default.ChevronRight, null, tint = TextMutedGrey, modifier = Modifier.size(20.dp))
                }
            }
        }

        // ── Data Export ───────────────────────────────────────────
        item {
            val context = androidx.compose.ui.platform.LocalContext.current
            val favorites by viewModel.favoriteAffirmations.collectAsStateWithLifecycle()
            val journals by viewModel.journalEntries.collectAsStateWithLifecycle()
            
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(cardBg, RoundedCornerShape(16.dp))
                    .border(1.dp, cardBorder, RoundedCornerShape(16.dp))
                    .clickable { 
                        com.aistudio.sanctuary.lkmzpq.ui.utils.ExportHelper.exportData(context, favorites, journals)
                    }
                    .padding(cardPadding)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .background(Color(0xFF34D399).copy(alpha = 0.15f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.Download, null, tint = Color(0xFF34D399), modifier = Modifier.size(18.dp))
                        }
                        Spacer(Modifier.width(12.dp))
                        Column {
                            Text("Export My Data", fontSize = if (isSmallScreen) 13.sp else 15.sp, fontWeight = FontWeight.Bold, color = contentColor)
                            Text("Save your journal and favorites", fontSize = 11.sp, color = TextMutedGrey)
                        }
                    }
                    Icon(Icons.Default.ChevronRight, null, tint = TextMutedGrey, modifier = Modifier.size(20.dp))
                }
            }
        }

        // ── App Info ──────────────────────────────────────────────
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(cardBg, RoundedCornerShape(16.dp))
                    .border(1.dp, cardBorder, RoundedCornerShape(16.dp))
                    .padding(cardPadding)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    listOf(
                        Triple(Icons.Default.Info, "App Version", "1.0.0"),
                        Triple(Icons.Default.Shield, "Privacy Policy", "View →"),
                        Triple(Icons.Default.Description, "Terms of Service", "View →")
                    ).forEachIndexed { index, (icon, title, value) ->
                        if (index > 0) HorizontalDivider(color = cardBorder)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                Icon(icon, null, tint = TextMutedGrey, modifier = Modifier.size(16.dp))
                                Text(title, fontSize = if (isSmallScreen) 12.sp else 14.sp, color = contentColor)
                            }
                            Text(value, fontSize = 12.sp, color = TextMutedGrey)
                        }
                    }
                }
            }
        }
    }
}

// ── Reusable composables ──────────────────────────────────────────

@Composable
private fun SectionCard(
    title: String,
    cardBg: Color,
    cardBorder: Color,
    content: @Composable ColumnScope.() -> Unit
) {
    val config = LocalConfiguration.current
    val isSmall = config.screenHeightDp < 700
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(cardBg, RoundedCornerShape(20.dp))
            .border(1.dp, cardBorder, RoundedCornerShape(20.dp))
            .padding(if (isSmall) 14.dp else 20.dp),
        verticalArrangement = Arrangement.spacedBy(if (isSmall) 10.dp else 14.dp)
    ) {
        Text(
            title.uppercase(),
            fontSize = 10.sp,
            fontWeight = FontWeight.ExtraBold,
            letterSpacing = 2.sp,
            color = TextMutedGrey.copy(alpha = 0.7f)
        )
        content()
    }
}

@Composable
private fun SettingsRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    iconTint: Color,
    title: String,
    subtitle: String,
    contentColor: Color,
    isSmall: Boolean,
    control: @Composable () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.weight(1f)
        ) {
            Box(
                modifier = Modifier
                    .size(if (isSmall) 32.dp else 36.dp)
                    .background(iconTint.copy(alpha = 0.12f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, null, tint = iconTint, modifier = Modifier.size(if (isSmall) 16.dp else 18.dp))
            }
            Spacer(Modifier.width(12.dp))
            Column {
                Text(title, fontSize = if (isSmall) 13.sp else 15.sp, fontWeight = FontWeight.Medium, color = contentColor)
                Text(subtitle, fontSize = if (isSmall) 10.sp else 11.sp, color = TextMutedGrey)
            }
        }
        control()
    }
}
