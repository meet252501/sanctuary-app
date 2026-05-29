package com.aistudio.sanctuary.lkmzpq.ui.screens

import com.aistudio.sanctuary.lkmzpq.ui.viewmodels.SanctuaryScreen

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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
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

@Composable
fun BreatheSessionScreen(viewModel: SanctuaryViewModel) {
    val phase by viewModel.breathePhase.collectAsStateWithLifecycle()
    val seconds by viewModel.secondsRemaining.collectAsStateWithLifecycle()
    val isActive by viewModel.isBreatheActive.collectAsStateWithLifecycle()
    val activeSoundscape by viewModel.activeSoundscape.collectAsStateWithLifecycle()
    val isBlurEnabled by viewModel.isCinematicBlurEnabled.collectAsStateWithLifecycle()
    var showMoodDialog by remember { mutableStateOf(false) }

    val currentTheme = LocalSanctuaryTheme.current
    val soundManager = LocalSoundManager.current
    val haptic = LocalHapticFeedback.current

    val minutesStr = (seconds / 60).toString().padStart(2, '0')
    val secondsStr = (seconds % 60).toString().padStart(2, '0')

    // Contraction animation mapping breathe states (BREATHE IN -> expand, HOLD -> stay, BREATHE OUT -> shrink)
    val scaleFactor by animateFloatAsState(
        targetValue = when (phase) {
            "BREATHE IN" -> 1.25f
            "HOLD" -> 1.25f
            else -> 0.85f
        },
        animationSpec = tween(4000, easing = EaseInOutCirc),
        label = "breathe_orb_scale"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp)
    ) {
        // Visual header
        Column(
            modifier = Modifier.align(Alignment.TopCenter).padding(top = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "SESSION ACTIVE",
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 2.sp,
                color = AccentSunsetOrange
            )
            Text(
                text = activeSoundscape?.title ?: "Twilight Reflection",
                fontFamily = FontFamily.Serif,
                fontSize = 24.sp,
                color = TextLightOffwhite,
                modifier = Modifier.padding(top = 4.dp)
            )
        }

        // Center visual breathing orb
        Box(
            modifier = Modifier
                .align(Alignment.Center)
                .size(200.dp)
                .scale(scaleFactor),
            contentAlignment = Alignment.Center
        ) {
            // Pulsing background ambient halos
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .safeBlur(40.dp, isBlurEnabled)
                    .alpha(0.35f)
                    .background(
                        Brush.radialGradient(
                            listOf(ActiveIndicatorGold, Color.Transparent)
                        ),
                        CircleShape
                    )
            )

            // Dynamic core container
            Box(
                modifier = Modifier
                    .size(160.dp)
                    .background(FrostedGlassBackground.copy(alpha = 0.5f), CircleShape)
                    .border(2.dp, ActiveIndicatorGold.copy(alpha = 0.5f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "$minutesStr:$secondsStr",
                        fontFamily = FontFamily.Serif,
                        fontSize = 32.sp,
                        fontWeight = FontWeight.Light,
                        color = TextLightOffwhite
                    )
                    Text(
                        text = phase,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp,
                        color = ActiveIndicatorGold,
                        modifier = Modifier
                            .padding(top = 6.dp)
                            .testTag("breathe_phase_label")
                    )
                }
            }
        }

        // Control Panel Stack
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Back wave heights simulation (dancing bars)
            Row(
                modifier = Modifier
                    .height(24.dp)
                    .fillMaxWidth(0.5f),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.Bottom
            ) {
                val infiniteTransition = rememberInfiniteTransition(label = "equalizer")
                val waveHeights = remember { List(10) { (8..24).random() } }
                val waveDurations = remember { listOf(450, 600, 350, 500, 700, 400, 550, 300, 650, 480) }

                waveHeights.forEachIndexed { index, h ->
                    val duration = waveDurations[index % waveDurations.size]
                    val animateFraction by infiniteTransition.animateFloat(
                        initialValue = 0.3f,
                        targetValue = 1.0f,
                        animationSpec = infiniteRepeatable(
                            animation = tween(duration, easing = EaseInOutSine),
                            repeatMode = RepeatMode.Reverse
                        ),
                        label = "wave_fraction_$index"
                    )

                    val targetHeight = if (isActive) (h * animateFraction).dp else 4.dp
                    val animatedHeight by animateDpAsState(
                        targetValue = targetHeight,
                        animationSpec = tween(150),
                        label = "waves"
                    )
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(animatedHeight)
                            .background(
                                color = if (animatedHeight > 16.dp) ActiveIndicatorGold else TextLightOffwhite.copy(alpha = 0.3f),
                                CircleShape
                            )
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Player control action strip
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
                modifier = Modifier
                    .background(FrostedGlassBackground, RoundedCornerShape(32.dp))
                    .border(1.dp, FrostedGlassBorder, RoundedCornerShape(32.dp))
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            ) {
                IconButton(onClick = { viewModel.navigateTo(SanctuaryScreen.Home) }) {
                    Icon(Icons.Default.SkipPrevious, "Previous screen", tint = TextLightOffwhite)
                }

                Spacer(modifier = Modifier.width(16.dp))

                IconButton(
                    onClick = { 
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        if (!isActive) soundManager?.playBell()
                        viewModel.togglePlayPauseBreathe() 
                    },
                    modifier = Modifier
                        .size(56.dp)
                        .background(ActiveIndicatorGold, CircleShape)
                        .testTag("breathe_play_pause_button")
                ) {
                    Icon(
                        imageVector = if (isActive) Icons.Default.Pause else Icons.Default.PlayArrow,
                        contentDescription = "Toggle breathing timer",
                        tint = CoreDeepNavy,
                        modifier = Modifier.size(32.dp)
                    )
                }

                Spacer(modifier = Modifier.width(16.dp))

                IconButton(onClick = { 
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    soundManager?.playChime()
                    showMoodDialog = true 
                }) {
                    Icon(Icons.Default.SkipNext, "Finish session", tint = TextLightOffwhite)
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Quick ambient options shortcuts
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(bottom = 86.dp)
            ) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(20.dp))
                        .background(FrostedGlassBackground)
                        .border(1.dp, FrostedGlassBorder, RoundedCornerShape(20.dp))
                        .clickable { viewModel.navigateTo(SanctuaryScreen.Sleep) }
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Cloud, null, tint = ActiveIndicatorGold, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("STORM AMBIENCE", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = TextLightOffwhite)
                    }
                }

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(20.dp))
                        .background(FrostedGlassBackground)
                        .border(1.dp, FrostedGlassBorder, RoundedCornerShape(20.dp))
                        .clickable { viewModel.navigateTo(SanctuaryScreen.Sleep) }
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Timer, null, tint = TextLightOffwhite, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("AUTO-OFF", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = TextLightOffwhite)
                    }
                }
            }
        }
    }

    if (showMoodDialog) {
        var selectedScore by remember { mutableStateOf(3) }
        var reflectionText by remember { mutableStateOf("") }
        var selectedLabel by remember { mutableStateOf("Calm") }

        AlertDialog(
            onDismissRequest = { 
                showMoodDialog = false
                viewModel.navigateTo(SanctuaryScreen.Home)
            },
            containerColor = SurfaceDarkBlue,
            title = {
                Text(
                    "How are you feeling?",
                    fontFamily = FontFamily.Serif,
                    color = TextLightOffwhite,
                    fontSize = 20.sp
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    Text("Take a moment to reflect on your session.", color = TextMutedGrey, fontSize = 14.sp)
                    
                    // Mood Score emojis
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        val moods = listOf(
                            1 to "😔", 
                            2 to "😕", 
                            3 to "😐", 
                            4 to "🙂", 
                            5 to "😌"
                        )
                        moods.forEach { (score, emoji) ->
                            Text(
                                text = emoji,
                                fontSize = if (selectedScore == score) 32.sp else 24.sp,
                                modifier = Modifier
                                    .clickable { selectedScore = score }
                                    .alpha(if (selectedScore == score) 1f else 0.5f)
                            )
                        }
                    }

                    // Mood Labels
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        val tags = listOf("Anxious", "Calm", "Focused")
                        tags.forEach { tagOption ->
                            val isSelected = selectedLabel == tagOption
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(if (isSelected) ActiveIndicatorGold.copy(alpha = 0.2f) else FrostedGlassBackground)
                                    .border(1.dp, if (isSelected) ActiveIndicatorGold else FrostedGlassBorder, RoundedCornerShape(12.dp))
                                    .clickable { selectedLabel = tagOption }
                                    .padding(vertical = 8.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(tagOption, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = if (isSelected) ActiveIndicatorGold else TextMutedGrey)
                            }
                        }
                    }

                    OutlinedTextField(
                        value = reflectionText,
                        onValueChange = { reflectionText = it },
                        label = { Text("Short Reflection (Optional)") },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = TextLightOffwhite,
                            unfocusedTextColor = TextLightOffwhite
                        ),
                        modifier = Modifier.fillMaxWidth().height(100.dp)
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.addMoodLog(selectedScore, selectedLabel, reflectionText)
                        showMoodDialog = false
                        viewModel.navigateTo(SanctuaryScreen.Home)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ActiveIndicatorGold)
                ) {
                    Text("Save & Finish", color = Color(0xFF2C1600))
                }
            },
            dismissButton = {
                TextButton(onClick = { 
                    showMoodDialog = false
                    viewModel.navigateTo(SanctuaryScreen.Home) 
                }) {
                    Text("Skip", color = TextLightOffwhite)
                }
            }
        )
    }
}
