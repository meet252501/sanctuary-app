package com.aistudio.sanctuary.lkmzpq.ui.screens

import androidx.compose.animation.*
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import com.aistudio.sanctuary.lkmzpq.ui.*
import com.aistudio.sanctuary.lkmzpq.ui.components.*
import com.aistudio.sanctuary.lkmzpq.ui.viewmodels.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.blur
import android.os.Build
import androidx.compose.ui.unit.Dp

import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.aistudio.sanctuary.lkmzpq.database.AffirmationEntity
import com.aistudio.sanctuary.lkmzpq.database.GoalPreferenceEntity
import com.aistudio.sanctuary.lkmzpq.database.ReminderEntity
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.*
import kotlin.math.roundToInt
import androidx.compose.ui.geometry.Offset
import android.content.Intent

@Composable
fun HomeScreen(viewModel: SanctuaryViewModel) {
    val quotes by viewModel.allAffirmations.collectAsStateWithLifecycle()
    val preferences by viewModel.goalPreferences.collectAsStateWithLifecycle()
    val isDark by viewModel.isDarkTheme.collectAsStateWithLifecycle()
    
    val currentTextColor = if (isDark) Color(0xFFFBF9F4) else Color(0xFF1E293B)
    val filteredQuotes by viewModel.filteredAffirmations.collectAsStateWithLifecycle()
    val currentIndex by viewModel.currentAffirmationIndex.collectAsStateWithLifecycle()
    val homeCategory by viewModel.selectedHomeCategory.collectAsStateWithLifecycle()
    val goalsPref by viewModel.goalPreferences.collectAsStateWithLifecycle()
    val breathePhase by viewModel.breathePhase.collectAsStateWithLifecycle()
    val isBlurEnabled by viewModel.isCinematicBlurEnabled.collectAsStateWithLifecycle()
    val isSpeaking by viewModel.isSpeaking.collectAsStateWithLifecycle()
    val isDailyChallengeCompleted by viewModel.isDailyChallengeCompleted.collectAsStateWithLifecycle()
    val reframedAffirmation by viewModel.reframedAffirmation.collectAsStateWithLifecycle()
    val isReframing by viewModel.isReframing.collectAsStateWithLifecycle()
    val isPremiumUser by viewModel.isPremiumUser.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val activeGold = ActiveIndicatorGold

    val activeGoals = goalsPref.filter { it.isSelected }.map { it.category }

    val scrollState = rememberScrollState()
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp)
            .verticalScroll(scrollState),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(12.dp))

        // Horizontal Category Quick Filter Bar
        val categoryOptions = listOf("All") + activeGoals
        LazyRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding = PaddingValues(vertical = 4.dp)
        ) {
            items(categoryOptions) { cat ->
                val isSelected = homeCategory == cat
                val chipColor = if (isSelected) ActiveIndicatorGold else TextMutedGrey
                val bgFactor = if (isSelected) Color(0xFFE9E1D1) else Color.Transparent

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(20.dp))
                        .background(bgFactor)
                        .border(
                            1.dp,
                            if (isSelected) Color(0xFFD9CFC1) else FrostedGlassBorder,
                            RoundedCornerShape(20.dp)
                        )
                        .clickable { viewModel.setHomeCategoryFilter(cat) }
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                        .testTag("category_chip_$cat")
                ) {
                    Text(
                        text = cat.uppercase(),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp,
                        color = chipColor
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Swipeable layout card
        if (filteredQuotes.isNotEmpty()) {
            val safeIndex = if (currentIndex < filteredQuotes.size) currentIndex else 0
            val currentQuote = filteredQuotes[safeIndex]

            // Swipe/Gestures simulation logic
            var offsetX by remember { mutableStateOf(0f) }

            Box(
                modifier = Modifier
                    .heightIn(min = 400.dp)
                    .fillMaxWidth()
                    .offset { IntOffset(offsetX.roundToInt(), 0) }
                    .pointerInput(Unit) {
                        detectDragGestures(
                            onDragEnd = {
                                if (offsetX > 150f) {
                                    viewModel.previousAffirmation()
                                } else if (offsetX < -150f) {
                                    viewModel.nextAffirmation()
                                }
                                offsetX = 0f
                            },
                            onDrag = { change, dragAmount ->
                                change.consume()
                                offsetX += dragAmount.x
                            }
                        )
                    }
                    .testTag("full_screen_affirmation_card"),
                contentAlignment = Alignment.Center
            ) {
                // Main visual design: full-bleed minimalist container
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        // Category pill on top of card
                        Box(
                            modifier = Modifier
                                .padding(horizontal = 14.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = currentQuote.category.uppercase(),
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 3.sp,
                                color = TextMutedGrey
                            )
                        }

                        // Affirmation text quotes display (Serif luxury)
                        Text(
                            text = "\"${currentQuote.text}\"",
                            fontFamily = FontFamily.Serif,
                            fontSize = 34.sp,
                            fontWeight = FontWeight.Normal,
                            fontStyle = androidx.compose.ui.text.font.FontStyle.Italic,
                            lineHeight = 46.sp,
                            color = currentTextColor,
                            textAlign = TextAlign.Center,
                            modifier = Modifier
                                .padding(horizontal = 4.dp)
                                .testTag("quote_text_label")
                        )

                        // Interactive action buttons within card layout: prev, TTS, favorite, share
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceEvenly,
                            modifier = Modifier.fillMaxWidth(0.85f)
                        ) {


                            // Favorite toggle button
                            IconButton(
                                onClick = { viewModel.toggleFavorite(currentQuote) },
                                modifier = Modifier
                                    .size(44.dp)
                                    .testTag("quote_favorite_button")
                            ) {
                                Icon(
                                    imageVector = if (currentQuote.isFavorite) Icons.Default.Favorite else Icons.Outlined.FavoriteBorder,
                                    contentDescription = "Save to favorites",
                                    tint = if (currentQuote.isFavorite) Color.Red else currentTextColor.copy(alpha = 0.7f),
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                            
                            // CBT Reframe button (Premium)
                            IconButton(
                                onClick = { 
                                    if (isPremiumUser) {
                                        viewModel.reframeAffirmation(currentQuote.text) 
                                    } else {
                                        viewModel.navigateTo(SanctuaryScreen.Paywall)
                                    }
                                },
                                modifier = Modifier
                                    .size(44.dp)
                                    .testTag("quote_reframe_button")
                            ) {
                                if (isReframing) {
                                    CircularProgressIndicator(
                                        color = activeGold,
                                        modifier = Modifier.size(20.dp),
                                        strokeWidth = 2.dp
                                    )
                                } else {
                                    Box(contentAlignment = Alignment.TopEnd) {
                                        Icon(
                                            Icons.Outlined.Lightbulb,
                                            contentDescription = "Reframe belief",
                                            tint = currentTextColor.copy(alpha = 0.7f),
                                            modifier = Modifier.size(24.dp)
                                        )
                                        if (!isPremiumUser) {
                                            Icon(
                                                Icons.Default.WorkspacePremium,
                                                contentDescription = "Premium",
                                                tint = activeGold,
                                                modifier = Modifier.size(10.dp).offset(x = 4.dp, y = (-4).dp)
                                            )
                                        }
                                    }
                                }
                            }

                            // Share button
                            IconButton(
                                onClick = {
                                    com.aistudio.sanctuary.lkmzpq.ui.utils.ShareHelper.shareAffirmations(context, listOf(currentQuote.text), com.aistudio.sanctuary.lkmzpq.ui.utils.ShareTheme.HOME)
                                },
                                modifier = Modifier
                                    .size(44.dp)
                                    .testTag("quote_share_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Share,
                                    contentDescription = "Share affirmation",
                                    tint = currentTextColor.copy(alpha = 0.7f),
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                        }
                    }
                }
            }
        } else {
            // Empty state helper for filters
            Box(
                modifier = Modifier
                    .heightIn(min = 400.dp)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Please enable categories in settings to see your personalized affirmations.",
                    color = TextMutedGrey,
                    fontSize = 14.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(24.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Daily Challenge Card
        val challengeCardBg = if (isDark) Color(0xFF1A1500) else Color(0xFFFFF8E7)
        val challengeCardBorder = if (isDark) ActiveIndicatorGold.copy(alpha = 0.35f) else ActiveIndicatorGold.copy(alpha = 0.4f)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .background(challengeCardBg)
                .border(1.dp, challengeCardBorder, RoundedCornerShape(20.dp))
                .clickable { if (!isDailyChallengeCompleted) viewModel.startDailyChallenge() }
                .padding(16.dp)
                .testTag("daily_challenge_card")
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .background(ActiveIndicatorGold.copy(alpha = 0.15f), CircleShape)
                        .border(1.dp, ActiveIndicatorGold.copy(alpha = 0.4f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (isDailyChallengeCompleted) Icons.Default.CheckCircle else Icons.Default.Adjust,
                        contentDescription = null,
                        tint = ActiveIndicatorGold,
                        modifier = Modifier.size(24.dp)
                    )
                }
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        "DAILY CHALLENGE",
                        fontSize = 9.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.sp,
                        color = ActiveIndicatorGold
                    )
                    Text(
                        if (isDailyChallengeCompleted) "Challenge complete! See you tomorrow 🌟"
                        else "3 affirmations · Tap to begin",
                        fontSize = 13.sp, color = currentTextColor
                    )
                }
                if (!isDailyChallengeCompleted) {
                    Icon(
                        Icons.Default.ArrowForward, null,
                        tint = ActiveIndicatorGold, modifier = Modifier.size(18.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Focus & Breathe Session Card
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .background(Brush.horizontalGradient(listOf(Color(0xFF8B5A2B), ActiveIndicatorGold)))
                .clickable { viewModel.navigateTo(SanctuaryScreen.BreatheSession) }
                .padding(16.dp)
                .testTag("breathe_session_card")
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Spa, null, tint = Color.White, modifier = Modifier.size(32.dp))
                Spacer(Modifier.width(16.dp))
                Column {
                    Text("BREATHE SESSION", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color.White.copy(alpha = 0.8f), letterSpacing = 2.sp)
                    Text("Start a guided focus timer", fontSize = 14.sp, color = Color.White, fontWeight = FontWeight.Medium)
                }
                Spacer(Modifier.weight(1f))
                Icon(Icons.Default.ArrowForward, null, tint = Color.White, modifier = Modifier.size(20.dp))
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Mood Logs Display
        val moodLogs by viewModel.allMoodLogs.collectAsStateWithLifecycle()
        
        if (moodLogs.isNotEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(CardBackground, RoundedCornerShape(24.dp))
                    .padding(24.dp)
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "Mood Journal",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Medium,
                        color = TextLightOffwhite
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    moodLogs.take(3).forEach { log ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            val icon = when (log.moodScore) {
                                1 -> Icons.Outlined.SentimentVeryDissatisfied
                                2 -> Icons.Outlined.SentimentDissatisfied
                                3 -> Icons.Outlined.SentimentNeutral
                                4 -> Icons.Outlined.SentimentSatisfied
                                else -> Icons.Outlined.SentimentVerySatisfied
                            }
                            val iconTint = when (log.moodScore) {
                                1 -> Color(0xFFE57373)
                                2 -> Color(0xFFFFB74D)
                                3 -> Color(0xFFFFD54F)
                                4 -> Color(0xFF81C784)
                                else -> Color(0xFF4DB6AC)
                            }
                            Icon(icon, contentDescription = null, tint = iconTint, modifier = Modifier.size(28.dp))
                            Spacer(Modifier.width(12.dp))
                            
                            Column {
                                Text(log.moodLabel, color = TextLightOffwhite, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                if (log.reflection.isNotBlank()) {
                                    Text(log.reflection, color = TextMutedGrey, fontSize = 12.sp, maxLines = 1, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis)
                                }
                            }
                            
                            Spacer(modifier = Modifier.weight(1f))
                            
                            Text(log.dateStr, color = TextMutedGrey, fontSize = 10.sp)
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(100.dp))
    }

    // CBT Reframe Dialog
    if (reframedAffirmation != null) {
        androidx.compose.material3.AlertDialog(
            onDismissRequest = { viewModel.clearReframedAffirmation() },
            containerColor = if (isDark) Color(0xFF1E293B) else Color(0xFFFBF9F4),
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Outlined.Lightbulb, null, tint = ActiveIndicatorGold, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Bridging Thought", color = TextLightOffwhite, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                }
            },
            text = {
                Column {
                    Text(
                        "If you're having trouble believing the original affirmation, try practicing this bridging thought instead:",
                        color = TextMutedGrey,
                        fontSize = 14.sp
                    )
                    Spacer(Modifier.height(16.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (isDark) Color(0xFF2D3748) else Color(0xFFF1EAD7))
                            .padding(16.dp)
                    ) {
                        Text(
                            "\"${reframedAffirmation}\"",
                            fontFamily = FontFamily.Serif,
                            fontSize = 16.sp,
                            lineHeight = 24.sp,
                            fontStyle = androidx.compose.ui.text.font.FontStyle.Italic,
                            color = currentTextColor
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { viewModel.clearReframedAffirmation() }) {
                    Text("Got it", color = ActiveIndicatorGold)
                }
            }
        )
    }
}