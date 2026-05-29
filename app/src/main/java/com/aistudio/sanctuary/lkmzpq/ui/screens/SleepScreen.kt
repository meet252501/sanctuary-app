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
fun SleepScreen(viewModel: SanctuaryViewModel) {
    val soundscapes by viewModel.soundscapes.collectAsStateWithLifecycle()
    val activeSoundscape by viewModel.activeSoundscape.collectAsStateWithLifecycle()
    val isPremium by viewModel.isPremiumUser.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp)
    ) {
        Spacer(modifier = Modifier.height(12.dp))

        // Main Sleep Card design with progress visualizer from mockups
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(FrostedGlassBackground.copy(alpha = 0.4f), RoundedCornerShape(24.dp))
                .border(1.dp, FrostedGlassBorder, RoundedCornerShape(24.dp))
                .padding(20.dp)
                .testTag("sleep_hero_card")
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "CURRENT SESSION",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 2.sp,
                    color = ActiveIndicatorGold
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = activeSoundscape?.title ?: "Deep Slumber",
                    fontFamily = FontFamily.Serif,
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Light,
                    color = TextLightOffwhite,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = activeSoundscape?.description ?: "Drift into a restorative cycle of non-REM sleep guided by lunar oscillations.",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Light,
                    color = TextMutedGrey,
                    lineHeight = 22.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )

                Spacer(modifier = Modifier.height(20.dp))

                // Progress Line Visualizer
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Box(
                        modifier = Modifier
                            .width(120.dp)
                            .height(2.dp)
                            .background(CardBackgroundHighlighted, CircleShape)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxHeight()
                                .fillMaxWidth(0.35f)
                                .background(ActiveIndicatorGold, CircleShape)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = "08:00 PM - 04:00 AM",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                        color = ActiveIndicatorGold
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Soundscapes Grid list title
        Text(
            text = "SOUNDSCAPES",
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 2.sp,
            color = TextMutedGrey.copy(alpha = 0.7f),
            modifier = Modifier.padding(start = 4.dp)
        )
        Text(
            text = "Spatial audio designed for frequency-level relaxation.",
            fontSize = 12.sp,
            fontWeight = FontWeight.Light,
            color = TextMutedGrey,
            modifier = Modifier.padding(start = 4.dp, bottom = 12.dp)
        )

        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(soundscapes) { sound ->
                val isPlay = sound.isPlaying
                val tint = if (isPlay) ActiveIndicatorGold else TextLightOffwhite

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(FrostedGlassBackground, RoundedCornerShape(16.dp))
                        .border(
                            1.dp,
                            if (isPlay) ActiveIndicatorGold.copy(alpha = 0.4f) else FrostedGlassBorder,
                            RoundedCornerShape(16.dp)
                        )
                        .clickable { 
                            if (sound.isPremium && !isPremium) viewModel.navigateTo(SanctuaryScreen.Paywall)
                            else viewModel.toggleSoundscape(sound)
                        }
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Soundscape icon representation
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .background(FrostedGlassBackground, RoundedCornerShape(12.dp))
                                .border(1.dp, FrostedGlassBorder, RoundedCornerShape(12.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = when (sound.iconName) {
                                    "rainy" -> Icons.Default.WaterDrop
                                    "waves" -> Icons.Default.Waves
                                    else -> Icons.Default.Spa
                                },
                                contentDescription = null,
                                tint = ActiveIndicatorGold
                            )
                        }

                        Spacer(modifier = Modifier.width(16.dp))

                        Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                            Text(text = sound.title, fontSize = 16.sp, fontWeight = FontWeight.Medium, color = TextLightOffwhite, maxLines = 1, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis)
                            Text(text = sound.description, fontSize = 12.sp, color = TextMutedGrey, maxLines = 2, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis)
                        }
                    }

                    Icon(
                        imageVector = if (sound.isPremium && !isPremium) Icons.Default.Lock else if (isPlay) Icons.Default.StopCircle else Icons.Default.PlayCircle,
                        contentDescription = "Control sound",
                        tint = if (sound.isPremium && !isPremium) ActiveIndicatorGold else tint,
                        modifier = Modifier.size(28.dp)
                    )
                }

                if (isPlay) {
                    Slider(
                        value = sound.volume,
                        onValueChange = { viewModel.updateSoundscapeVolume(sound.id, it) },
                        valueRange = 0f..1f,
                        colors = SliderDefaults.colors(
                            thumbColor = ActiveIndicatorGold,
                            activeTrackColor = ActiveIndicatorGold,
                            inactiveTrackColor = FrostedGlassBorder
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 4.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Call to action button to deep breathe/med session
        Box(
            modifier = Modifier.fillMaxWidth().height(100.dp),
            contentAlignment = Alignment.TopCenter
        ) {
            Button(
                onClick = { viewModel.navigateTo(SanctuaryScreen.BreatheSession) },
                colors = ButtonDefaults.buttonColors(containerColor = ActiveIndicatorGold),
                shape = RoundedCornerShape(26.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("start_breathe_session_nav_button")
            ) {
                Text(
                    text = "START SLEEP BREATHING",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp,
                    color = Color(0xFF2C1600)
                )
            }
        }
    }
}
