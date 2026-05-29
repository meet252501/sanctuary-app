package com.aistudio.sanctuary.lkmzpq.ui.screens

import android.content.Intent
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.FavoriteBorder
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
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.aistudio.sanctuary.lkmzpq.database.AffirmationEntity
import com.aistudio.sanctuary.lkmzpq.database.VisionBoardItemEntity

val BOARD_CARD_COLORS = listOf(
    "#1A1033", "#0D2137", "#0D2E1F", "#2B1410", "#1A0D2E",
    "#0D2B1A", "#1A2030", "#2E1A0D", "#0D1A2E", "#1A2E0D"
)

val BOARD_ACCENT_COLORS = listOf(
    Color(0xFFFCD34D), Color(0xFFFB7185), Color(0xFF34D399),
    Color(0xFF60A5FA), Color(0xFFA78BFA), Color(0xFFF472B6),
    Color(0xFF38BDF8), Color(0xFFFBBF24)
)

@Composable
fun VisionBoardScreen(viewModel: SanctuaryViewModel) {
    val visionBoardItems by viewModel.visionBoardItems.collectAsStateWithLifecycle()
    val favoriteAffirmations by viewModel.favoriteAffirmations.collectAsStateWithLifecycle()
    val allAffirmations by viewModel.allAffirmations.collectAsStateWithLifecycle()
    val isDark by viewModel.isDarkTheme.collectAsStateWithLifecycle()
    val contentColor = if (isDark) TextLightOffwhite else Color(0xFF1E293B)
    val context = LocalContext.current

    var showAddSheet by remember { mutableStateOf(false) }
    var selectedColorIndex by remember { mutableStateOf(0) }

    // Map vision board items to their affirmations
    val boardAffirmations = remember(visionBoardItems, allAffirmations) {
        visionBoardItems.mapNotNull { item ->
            val aff = allAffirmations.find { it.id == item.affirmationId }
            if (aff != null) Pair(item, aff) else null
        }
    }

    Column(modifier = Modifier.fillMaxSize().padding(horizontal = 24.dp)) {
        Spacer(Modifier.height(8.dp))

        // Header
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    "VISION BOARD", fontSize = 11.sp, fontWeight = FontWeight.Bold,
                    letterSpacing = 2.sp, color = SecondaryDreamLavender
                )
                Text(
                    "${boardAffirmations.size} intentions pinned",
                    fontSize = 13.sp, color = TextMutedGrey, modifier = Modifier.padding(top = 2.dp)
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                // Share button
                if (boardAffirmations.isNotEmpty()) {
                    IconButton(
                        onClick = {
                            val quotes = boardAffirmations.map { (_, aff) -> aff.text }
                            com.aistudio.sanctuary.lkmzpq.ui.utils.ShareHelper.shareAffirmations(
                                context, quotes, com.aistudio.sanctuary.lkmzpq.ui.utils.ShareTheme.VISION_BOARD, "My Vision Board"
                            )
                        },
                        modifier = Modifier
                            .size(40.dp)
                            .background(FrostedGlassBackground, CircleShape)
                    ) {
                        Icon(Icons.Default.Share, null, tint = TextLightOffwhite, modifier = Modifier.size(18.dp))
                    }
                }
                // Add button
                IconButton(
                    onClick = { showAddSheet = true },
                    modifier = Modifier
                        .size(40.dp)
                        .background(SecondaryDreamLavender.copy(alpha = 0.2f), CircleShape)
                        .border(1.dp, SecondaryDreamLavender.copy(alpha = 0.5f), CircleShape)
                ) {
                    Icon(Icons.Default.Add, "Add to Board", tint = SecondaryDreamLavender, modifier = Modifier.size(20.dp))
                }
            }
        }

        Spacer(Modifier.height(20.dp))

        if (boardAffirmations.isEmpty()) {
            // Empty state
            Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    val infiniteTransition = rememberInfiniteTransition(label = "vision_pulse")
                    val glowAlpha by infiniteTransition.animateFloat(
                        initialValue = 0.3f, targetValue = 0.7f,
                        animationSpec = infiniteRepeatable(tween(2000, easing = EaseInOutSine), RepeatMode.Reverse),
                        label = "glow_alpha"
                    )
                    Box(
                        modifier = Modifier
                            .size(90.dp)
                            .background(
                                Brush.radialGradient(listOf(SecondaryDreamLavender.copy(alpha = glowAlpha * 0.3f), Color.Transparent)),
                                CircleShape
                            )
                            .border(1.dp, SecondaryDreamLavender.copy(alpha = glowAlpha * 0.5f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.Dashboard, null, tint = SecondaryDreamLavender.copy(alpha = glowAlpha), modifier = Modifier.size(36.dp))
                    }
                    Text(
                        "Your vision board is empty",
                        fontSize = 18.sp, fontFamily = FontFamily.Serif,
                        fontWeight = FontWeight.Medium, color = contentColor
                    )
                    Text(
                        "Pin affirmations from your favorites\nto build your personal vision.",
                        fontSize = 14.sp, color = TextMutedGrey,
                        textAlign = TextAlign.Center, lineHeight = 20.sp
                    )
                    Button(
                        onClick = { showAddSheet = true },
                        colors = ButtonDefaults.buttonColors(containerColor = SecondaryDreamLavender.copy(alpha = 0.8f)),
                        shape = RoundedCornerShape(20.dp)
                    ) {
                        Icon(Icons.Default.Add, null, tint = Color.White, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Pin Your First Intention", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }
            }
        } else {
            // Vision Board Bento Grid
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(bottom = 100.dp),
                modifier = Modifier.weight(1f)
            ) {
                items(boardAffirmations) { (boardItem, affirmation) ->
                    VisionBoardCard(
                        boardItem = boardItem,
                        affirmation = affirmation,
                        onRemove = { viewModel.removeFromVisionBoard(boardItem) }
                    )
                }
            }
        }
    }

    // Add to Board Sheet
    if (showAddSheet) {
        val addableAffirmations = remember(favoriteAffirmations, visionBoardItems) {
            val pinnedIds = visionBoardItems.map { it.affirmationId }.toSet()
            favoriteAffirmations.filter { it.id !in pinnedIds }
        }

        AlertDialog(
            onDismissRequest = { showAddSheet = false },
            containerColor = if (isDark) SurfaceDarkBlue else Color(0xFFFBF9F4),
            title = {
                Text(
                    "Pin to Vision Board",
                    fontFamily = FontFamily.Serif, fontSize = 20.sp, color = contentColor
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        "Choose a card color, then select a favorite affirmation to pin.",
                        fontSize = 13.sp, color = TextMutedGrey, lineHeight = 18.sp
                    )
                    Spacer(Modifier.height(4.dp))

                    // Color picker row
                    Text("Card Theme:", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = contentColor)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        BOARD_ACCENT_COLORS.take(6).forEachIndexed { i, color ->
                            val isSelected = selectedColorIndex == i
                            Box(
                                modifier = Modifier
                                    .size(28.dp)
                                    .clip(CircleShape)
                                    .background(color)
                                    .border(if (isSelected) 2.dp else 0.dp, Color.White, CircleShape)
                                    .clickable { selectedColorIndex = i }
                            )
                        }
                    }

                    Spacer(Modifier.height(4.dp))

                    if (addableAffirmations.isEmpty()) {
                        Text(
                            "All your favorites are already on the board!\nFavorite more affirmations to add them here.",
                            fontSize = 13.sp, color = TextMutedGrey, lineHeight = 18.sp,
                            textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth()
                        )
                    } else {
                        LazyColumn(
                            modifier = Modifier.heightIn(max = 280.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(addableAffirmations) { aff ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(FrostedGlassBackground.copy(alpha = 0.5f))
                                        .border(1.dp, FrostedGlassBorder, RoundedCornerShape(14.dp))
                                        .clickable {
                                            viewModel.addToVisionBoard(
                                                affirmationId = aff.id,
                                                colorHex = BOARD_CARD_COLORS[selectedColorIndex % BOARD_CARD_COLORS.size]
                                            )
                                            showAddSheet = false
                                        }
                                        .padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(8.dp)
                                            .background(BOARD_ACCENT_COLORS[selectedColorIndex], CircleShape)
                                    )
                                    Spacer(Modifier.width(10.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            aff.category.uppercase(), fontSize = 9.sp,
                                            fontWeight = FontWeight.Bold, color = BOARD_ACCENT_COLORS[selectedColorIndex % BOARD_ACCENT_COLORS.size]
                                        )
                                        Text(
                                            aff.text, fontSize = 13.sp, color = contentColor,
                                            maxLines = 2, overflow = TextOverflow.Ellipsis, lineHeight = 18.sp
                                        )
                                    }
                                    Icon(Icons.Default.PushPin, null, tint = TextMutedGrey, modifier = Modifier.size(16.dp))
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showAddSheet = false }) {
                    Text("Done", color = SecondaryDreamLavender)
                }
            }
        )
    }
}

@Composable
private fun VisionBoardCard(
    boardItem: VisionBoardItemEntity,
    affirmation: AffirmationEntity,
    onRemove: () -> Unit
) {
    val enterAnim = remember { MutableTransitionState(false).apply { targetState = true } }

    // Parse color or use default
    val colorIndex = boardItem.position % BOARD_ACCENT_COLORS.size
    val accentColor = BOARD_ACCENT_COLORS[colorIndex]
    val bgBrush = Brush.linearGradient(
        listOf(
            accentColor.copy(alpha = 0.15f),
            FrostedGlassBackground
        )
    )

    AnimatedVisibility(
        visibleState = enterAnim,
        enter = fadeIn(tween(400)) + scaleIn(tween(400), initialScale = 0.85f)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(0.85f)
                .clip(RoundedCornerShape(24.dp))
                .background(bgBrush)
                .border(1.5.dp, accentColor.copy(alpha = 0.35f), RoundedCornerShape(24.dp))
                .padding(16.dp)
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                // Category chip
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(accentColor.copy(alpha = 0.2f))
                        .padding(horizontal = 8.dp, vertical = 3.dp)
                ) {
                    Text(
                        affirmation.category.uppercase(), fontSize = 8.sp,
                        fontWeight = FontWeight.Bold, letterSpacing = 1.sp, color = accentColor
                    )
                }

                Spacer(Modifier.weight(1f))

                Text(
                    text = "\"${affirmation.text}\"",
                    fontFamily = FontFamily.Serif,
                    fontStyle = FontStyle.Italic,
                    fontSize = 13.sp,
                    lineHeight = 19.sp,
                    color = TextLightOffwhite,
                    maxLines = 6,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(Modifier.height(10.dp))

                // Remove button
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .background(TextMutedGrey.copy(alpha = 0.15f), CircleShape)
                            .clickable { onRemove() },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Default.Close, null,
                            tint = TextMutedGrey.copy(alpha = 0.6f),
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }
            }
        }
    }
}
