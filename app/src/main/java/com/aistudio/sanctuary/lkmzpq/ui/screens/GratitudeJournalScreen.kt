package com.aistudio.sanctuary.lkmzpq.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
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
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.aistudio.sanctuary.lkmzpq.database.MoodLogEntity
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GratitudeJournalScreen(viewModel: SanctuaryViewModel) {
    val journalEntries by viewModel.journalEntries.collectAsStateWithLifecycle()
    val isDark by viewModel.isDarkTheme.collectAsStateWithLifecycle()
    val contentColor = if (isDark) TextLightOffwhite else Color(0xFF1E293B)
    val cardBg = if (isDark) CardBackground else Color.Black.copy(alpha = 0.05f)

    var showWriteDialog by remember { mutableStateOf(false) }
    val todayPrompt = remember { viewModel.getTodayGratitudePrompt() }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp)
    ) {
        Spacer(Modifier.height(8.dp))

        // Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "GRATITUDE JOURNAL",
                    fontSize = 11.sp, fontWeight = FontWeight.Bold,
                    letterSpacing = 2.sp, color = AccentSunsetOrange
                )
                Text(
                    text = "${journalEntries.size} entries",
                    fontSize = 13.sp, color = TextMutedGrey,
                    modifier = Modifier.padding(top = 2.dp)
                )
            }
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .background(AccentSunsetOrange.copy(alpha = 0.15f), CircleShape)
                    .border(1.dp, AccentSunsetOrange.copy(alpha = 0.4f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Default.MenuBook, null,
                    tint = AccentSunsetOrange, modifier = Modifier.size(20.dp)
                )
            }
        }

        Spacer(Modifier.height(20.dp))

        // Today's Prompt Card
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .background(
                    Brush.linearGradient(
                        listOf(
                            AccentSunsetOrange.copy(alpha = 0.12f),
                            SecondaryDreamLavender.copy(alpha = 0.08f)
                        )
                    )
                )
                .border(
                    1.dp,
                    Brush.linearGradient(listOf(AccentSunsetOrange.copy(alpha = 0.4f), SecondaryDreamLavender.copy(alpha = 0.3f))),
                    RoundedCornerShape(24.dp)
                )
                .padding(20.dp)
        ) {
            Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Default.AutoAwesome, null,
                        tint = AccentSunsetOrange, modifier = Modifier.size(14.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = "TODAY'S PROMPT",
                        fontSize = 10.sp, fontWeight = FontWeight.Bold,
                        letterSpacing = 2.sp, color = AccentSunsetOrange
                    )
                }
                Spacer(Modifier.height(10.dp))
                Text(
                    text = "\"$todayPrompt\"",
                    fontFamily = FontFamily.Serif, fontStyle = FontStyle.Italic,
                    fontSize = 17.sp, lineHeight = 26.sp,
                    color = contentColor
                )
                Spacer(Modifier.height(16.dp))
                Button(
                    onClick = { showWriteDialog = true },
                    colors = ButtonDefaults.buttonColors(containerColor = AccentSunsetOrange),
                    shape = RoundedCornerShape(20.dp),
                    modifier = Modifier.testTag("write_journal_entry_button")
                ) {
                    Icon(Icons.Default.Edit, null, tint = Color.White, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Write Today's Entry", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color.White)
                }
            }
        }

        Spacer(Modifier.height(24.dp))

        // Past Entries
        Text(
            text = "PAST ENTRIES",
            fontSize = 11.sp, fontWeight = FontWeight.Bold,
            letterSpacing = 2.sp, color = TextMutedGrey.copy(alpha = 0.7f)
        )

        Spacer(Modifier.height(12.dp))

        if (journalEntries.isEmpty()) {
            Box(
                modifier = Modifier.weight(1f).fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    val pulse = rememberInfiniteTransition(label = "book_pulse")
                    val bookScale by pulse.animateFloat(
                        initialValue = 0.9f, targetValue = 1.1f,
                        animationSpec = infiniteRepeatable(tween(1500, easing = EaseInOutSine), RepeatMode.Reverse),
                        label = "book_scale"
                    )
                    Icon(
                        Icons.Default.AutoStories, null,
                        tint = TextMutedGrey.copy(alpha = 0.4f),
                        modifier = Modifier.size((52 * bookScale).dp)
                    )
                    Text(
                        "Your journal is empty",
                        fontSize = 18.sp, fontFamily = FontFamily.Serif,
                        fontWeight = FontWeight.Medium, color = contentColor
                    )
                    Text(
                        "Write your first entry above\nto begin your gratitude practice.",
                        fontSize = 14.sp, color = TextMutedGrey,
                        textAlign = TextAlign.Center, lineHeight = 20.sp
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f).fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(bottom = 100.dp)
            ) {
                items(journalEntries) { entry ->
                    JournalEntryCard(entry = entry, isDark = isDark, cardBg = cardBg, contentColor = contentColor)
                }
            }
        }
    }

    // Write Journal Entry Dialog
    if (showWriteDialog) {
        var moodScore by remember { mutableStateOf(3) }
        var moodLabel by remember { mutableStateOf("Calm") }
        var journalText by remember { mutableStateOf("") }
        var shortReflection by remember { mutableStateOf("") }

        AlertDialog(
            onDismissRequest = { showWriteDialog = false },
            containerColor = if (isDark) SurfaceDarkBlue else Color(0xFFFBF9F4),
            modifier = Modifier.testTag("journal_write_dialog"),
            title = {
                Column {
                    Text(
                        "Today's Reflection", fontFamily = FontFamily.Serif,
                        color = contentColor, fontSize = 22.sp
                    )
                    Text(
                        text = "\"$todayPrompt\"",
                        fontFamily = FontFamily.Serif, fontStyle = FontStyle.Italic,
                        fontSize = 13.sp, color = AccentSunsetOrange,
                        lineHeight = 18.sp, modifier = Modifier.padding(top = 6.dp)
                    )
                }
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    // Mood score row
                    Text("How are you feeling?", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = contentColor)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        listOf(1 to "😔", 2 to "😕", 3 to "😐", 4 to "🙂", 5 to "😌").forEach { (score, emoji) ->
                            Text(
                                text = emoji,
                                fontSize = if (moodScore == score) 30.sp else 22.sp,
                                modifier = Modifier
                                    .clickable { moodScore = score }
                                    .alpha(if (moodScore == score) 1f else 0.45f)
                            )
                        }
                    }

                    // Mood label chips
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                        listOf("Anxious", "Calm", "Grateful", "Focused", "Joyful").forEach { label ->
                            val sel = moodLabel == label
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(if (sel) AccentSunsetOrange.copy(alpha = 0.2f) else FrostedGlassBackground.copy(alpha = 0.5f))
                                    .border(1.dp, if (sel) AccentSunsetOrange else FrostedGlassBorder, RoundedCornerShape(12.dp))
                                    .clickable { moodLabel = label }
                                    .padding(horizontal = 8.dp, vertical = 5.dp)
                            ) {
                                Text(label, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = if (sel) AccentSunsetOrange else TextMutedGrey)
                            }
                        }
                    }

                    // Journal text field
                    OutlinedTextField(
                        value = journalText,
                        onValueChange = { journalText = it },
                        label = { Text("Your journal entry...") },
                        minLines = 4,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = contentColor, unfocusedTextColor = contentColor,
                            focusedBorderColor = AccentSunsetOrange, unfocusedBorderColor = FrostedGlassBorder
                        ),
                        modifier = Modifier.fillMaxWidth().testTag("journal_text_input")
                    )

                    OutlinedTextField(
                        value = shortReflection,
                        onValueChange = { shortReflection = it },
                        label = { Text("Short reflection (optional)") },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = contentColor, unfocusedTextColor = contentColor
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (journalText.isNotBlank() || shortReflection.isNotBlank()) {
                            viewModel.addJournalEntry(
                                moodScore = moodScore,
                                moodLabel = moodLabel,
                                reflection = shortReflection,
                                journalEntry = journalText,
                                gratitudePrompt = todayPrompt
                            )
                        }
                        showWriteDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = AccentSunsetOrange),
                    modifier = Modifier.testTag("journal_save_button")
                ) {
                    Text("Save Entry", color = Color.White)
                }
            },
            dismissButton = {
                TextButton(onClick = { showWriteDialog = false }) {
                    Text("Cancel", color = contentColor)
                }
            }
        )
    }
}

@Composable
private fun JournalEntryCard(
    entry: MoodLogEntity,
    isDark: Boolean,
    cardBg: Color,
    contentColor: Color
) {
    val enterAnim = remember { MutableTransitionState(false).apply { targetState = true } }
    val displayFormat = SimpleDateFormat("EEEE, MMM d", Locale.getDefault())
    val entryDate = try {
        SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).parse(entry.dateStr)?.let {
            displayFormat.format(it)
        } ?: entry.dateStr
    } catch (e: Exception) { entry.dateStr }

    val moodEmoji = when {
        entry.moodScore >= 5 -> "😌"
        entry.moodScore >= 4 -> "🙂"
        entry.moodScore >= 3 -> "😐"
        entry.moodScore >= 2 -> "😕"
        else -> "😔"
    }

    AnimatedVisibility(
        visibleState = enterAnim,
        enter = fadeIn(tween(400)) + slideInVertically(tween(400)) { it / 3 }
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .background(cardBg)
                .border(1.dp, FrostedGlassBorder.copy(alpha = 0.3f), RoundedCornerShape(20.dp))
                .padding(18.dp)
        ) {
            Column {
                // Header row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            entryDate, fontSize = 12.sp, fontWeight = FontWeight.Bold,
                            letterSpacing = 0.5.sp, color = AccentSunsetOrange
                        )
                        Text(
                            entry.moodLabel, fontSize = 11.sp, color = TextMutedGrey
                        )
                    }
                    Text(text = moodEmoji, fontSize = 28.sp)
                }

                // Prompt used
                if (entry.gratitudePrompt.isNotBlank()) {
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = "\"${entry.gratitudePrompt}\"",
                        fontSize = 11.sp, fontStyle = FontStyle.Italic,
                        color = TextMutedGrey.copy(alpha = 0.7f),
                        lineHeight = 16.sp
                    )
                }

                // Journal text
                if (entry.journalEntry.isNotBlank()) {
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = entry.journalEntry,
                        fontSize = 14.sp, lineHeight = 22.sp,
                        color = contentColor
                    )
                }

                // Short reflection
                if (entry.reflection.isNotBlank()) {
                    Spacer(Modifier.height(8.dp))
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(AccentSunsetOrange.copy(alpha = 0.07f))
                            .padding(horizontal = 10.dp, vertical = 5.dp)
                    ) {
                        Text(entry.reflection, fontSize = 12.sp, color = TextMutedGrey, fontStyle = FontStyle.Italic)
                    }
                }
            }
        }
    }
}
