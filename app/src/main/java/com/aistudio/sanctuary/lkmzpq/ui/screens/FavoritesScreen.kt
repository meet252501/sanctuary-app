package com.aistudio.sanctuary.lkmzpq.ui.screens

import android.content.Intent
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.aistudio.sanctuary.lkmzpq.database.AffirmationEntity

@Composable
fun FavoritesScreen(viewModel: SanctuaryViewModel) {
    val favorites by viewModel.favoriteAffirmations.collectAsStateWithLifecycle()
    val isSpeaking by viewModel.isSpeaking.collectAsStateWithLifecycle()
    val isDark by viewModel.isDarkTheme.collectAsStateWithLifecycle()

    val contentColor = if (isDark) TextLightOffwhite else Color(0xFF1E293B)
    val cardBg = if (isDark) CardBackground else Color.Black.copy(alpha = 0.05f)
    val context = LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp)
    ) {
        Spacer(modifier = Modifier.height(8.dp))

        // Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "YOUR FAVOURITES",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 2.sp,
                    color = AccentSunsetOrange
                )
                Text(
                    text = "${favorites.size} saved affirmations",
                    fontSize = 13.sp,
                    color = TextMutedGrey,
                    modifier = Modifier.padding(top = 2.dp)
                )
            }
            // Heart icon badge
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .background(AccentSunsetOrange.copy(alpha = 0.15f), CircleShape)
                    .border(1.dp, AccentSunsetOrange.copy(alpha = 0.4f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Favorite,
                    contentDescription = null,
                    tint = AccentSunsetOrange,
                    modifier = Modifier.size(20.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        if (favorites.isEmpty()) {
            // Empty state
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    val infiniteTransition = rememberInfiniteTransition(label = "heart_pulse")
                    val heartScale by infiniteTransition.animateFloat(
                        initialValue = 0.9f,
                        targetValue = 1.1f,
                        animationSpec = infiniteRepeatable(
                            animation = tween(1200, easing = EaseInOutSine),
                            repeatMode = RepeatMode.Reverse
                        ),
                        label = "heart_scale"
                    )
                    Icon(
                        imageVector = Icons.Outlined.FavoriteBorder,
                        contentDescription = null,
                        tint = AccentSunsetOrange.copy(alpha = 0.5f),
                        modifier = Modifier.size((52 * heartScale).dp)
                    )
                    Text(
                        text = "No favourites yet",
                        fontSize = 18.sp,
                        fontFamily = FontFamily.Serif,
                        fontWeight = FontWeight.Medium,
                        color = contentColor
                    )
                    Text(
                        text = "Tap the ♡ on any affirmation\nto save it here for keeps.",
                        fontSize = 14.sp,
                        color = TextMutedGrey,
                        textAlign = TextAlign.Center,
                        lineHeight = 20.sp
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .testTag("favorites_list"),
                verticalArrangement = Arrangement.spacedBy(14.dp),
                contentPadding = PaddingValues(bottom = 100.dp)
            ) {
                itemsIndexed(favorites) { index, affirmation ->
                    FavoriteCard(
                        affirmation = affirmation,
                        isSpeaking = isSpeaking,
                        isDark = isDark,
                        cardBg = cardBg,
                        contentColor = contentColor,
                        onUnfavorite = { viewModel.toggleFavorite(affirmation) },
                        onSpeak = { viewModel.speakAffirmation(affirmation.text) },
                        onShare = {
                            com.aistudio.sanctuary.lkmzpq.ui.utils.ShareHelper.shareAffirmations(context, listOf(affirmation.text), com.aistudio.sanctuary.lkmzpq.ui.utils.ShareTheme.FAVORITE)
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun FavoriteCard(
    affirmation: AffirmationEntity,
    isSpeaking: Boolean,
    isDark: Boolean,
    cardBg: Color,
    contentColor: Color,
    onUnfavorite: () -> Unit,
    onSpeak: () -> Unit,
    onShare: () -> Unit
) {
    val enterAnim = remember { MutableTransitionState(false).apply { targetState = true } }

    AnimatedVisibility(
        visibleState = enterAnim,
        enter = fadeIn(tween(400)) + slideInVertically(tween(400)) { it / 3 }
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .background(cardBg)
                .border(
                    1.dp,
                    FrostedGlassBorder.copy(alpha = 0.4f),
                    RoundedCornerShape(20.dp)
                )
                .padding(20.dp)
        ) {
            Column {
                // Category pill
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(AccentSunsetOrange.copy(alpha = 0.12f))
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = affirmation.category.uppercase(),
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.5.sp,
                        color = AccentSunsetOrange
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Affirmation text
                Text(
                    text = "\"${affirmation.text}\"",
                    fontFamily = FontFamily.Serif,
                    fontStyle = FontStyle.Italic,
                    fontSize = 16.sp,
                    lineHeight = 24.sp,
                    color = contentColor,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Action row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // TTS speak button
                    IconButton(
                        onClick = onSpeak,
                        modifier = Modifier
                            .size(36.dp)
                            .testTag("fav_speak_${affirmation.id}")
                    ) {
                        Icon(
                            imageVector = if (isSpeaking) Icons.Default.VolumeOff else Icons.Default.VolumeUp,
                            contentDescription = if (isSpeaking) "Stop speaking" else "Read aloud",
                            tint = if (isSpeaking) AccentSunsetOrange else TextMutedGrey,
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(4.dp))

                    // Share button
                    IconButton(
                        onClick = onShare,
                        modifier = Modifier
                            .size(36.dp)
                            .testTag("fav_share_${affirmation.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Share,
                            contentDescription = "Share",
                            tint = TextMutedGrey,
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(4.dp))

                    // Un-favorite button
                    IconButton(
                        onClick = onUnfavorite,
                        modifier = Modifier
                            .size(36.dp)
                            .testTag("fav_unfavorite_${affirmation.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Favorite,
                            contentDescription = "Remove from favourites",
                            tint = Color(0xFFE57373),
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }
    }
}
