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
fun RemindersScreen(viewModel: SanctuaryViewModel) {
    val reminders by viewModel.allReminders.collectAsStateWithLifecycle()
    val isStillnessMode by viewModel.isDeepSanctuaryMode.collectAsStateWithLifecycle()

    var showAddDialog by remember { mutableStateOf(false) }

    val context = LocalContext.current
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { _ -> }

    LaunchedEffect(Unit) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val hasPermission = androidx.core.content.ContextCompat.checkSelfPermission(
                context,
                "android.permission.POST_NOTIFICATIONS"
            ) == android.content.pm.PackageManager.PERMISSION_GRANTED
            if (!hasPermission) {
                permissionLauncher.launch("android.permission.POST_NOTIFICATIONS")
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp)
    ) {
        Spacer(modifier = Modifier.height(12.dp))

        // Alarms headline matching screenshot 3
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "PERSONAL PRESENCE",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 2.sp,
                    color = AccentSunsetOrange
                )
                Text(
                    text = "Gentle Reminders",
                    fontFamily = FontFamily.Serif,
                    fontSize = 28.sp,
                    color = TextLightOffwhite,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }

            // Custom Alarm Trigger button
            IconButton(
                onClick = { showAddDialog = true },
                modifier = Modifier
                    .size(44.dp)
                    .background(CardBackground, CircleShape)
                    .border(1.dp, Color.Transparent, CircleShape)
                    .testTag("add_reminder_button_trigger")
            ) {
                Icon(Icons.Default.Add, "Add reminder", tint = ActiveIndicatorGold)
            }
        }

        Spacer(modifier = Modifier.height(18.dp))

        // Smart Suggestion Banner
        val suggestedTime = remember { viewModel.suggestOptimalReminderTime() }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(AccentSunsetOrange.copy(alpha = 0.15f))
                .border(1.dp, AccentSunsetOrange.copy(alpha = 0.3f), RoundedCornerShape(16.dp))
                .clickable {
                    viewModel.insertReminder(
                        com.aistudio.sanctuary.lkmzpq.database.ReminderEntity(
                            title = "Mindful Pause",
                            timeStr = suggestedTime,
                            tag = "MINDFULNESS",
                            subtitle = "A smart suggested moment to reconnect with yourself."
                        )
                    )
                }
                .padding(16.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.AutoAwesome, "Smart Suggestion", tint = AccentSunsetOrange)
                Spacer(Modifier.width(12.dp))
                Column {
                    Text("SMART SUGGESTION", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = AccentSunsetOrange)
                    Text("Add a mindful moment at $suggestedTime", fontSize = 13.sp, color = TextLightOffwhite)
                }
            }
        }

        Spacer(modifier = Modifier.height(18.dp))
        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            items(reminders.size) { index ->
                val alarm = reminders[index]
                val alarmActive = alarm.isEnabled

                var isVisible by remember { mutableStateOf(false) }
                LaunchedEffect(Unit) {
                    delay(80L * index)
                    isVisible = true
                }

                AnimatedVisibility(
                    visible = isVisible,
                    enter = slideInVertically(initialOffsetY = { 50 }) + fadeIn(animationSpec = tween(600))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(CardBackground, RoundedCornerShape(20.dp))
                            .border(
                                1.dp,
                                if (alarmActive) ActiveIndicatorGold.copy(alpha = 0.3f) else Color.Transparent,
                                RoundedCornerShape(20.dp)
                            )
                            .padding(20.dp)
                            .testTag("reminder_row_${alarm.id}"),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Top
                    ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .background(ActiveIndicatorGold.copy(alpha = 0.1f), CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = when (alarm.tag) {
                                            "MINDFULNESS" -> Icons.Default.Spa
                                            "SLEEP" -> Icons.Default.Bedtime
                                            "WALK" -> Icons.Default.DirectionsWalk
                                            else -> Icons.Default.WaterDrop
                                        },
                                        contentDescription = null,
                                        tint = ActiveIndicatorGold,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = alarm.title,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = TextLightOffwhite
                                )
                            }

                            Text(
                                text = alarm.timeStr,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = ActiveIndicatorGold
                            )
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            text = alarm.subtitle,
                            fontSize = 13.sp,
                            color = TextMutedGrey,
                            lineHeight = 20.sp
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .background(CardBackgroundHighlighted, CircleShape)
                                    .padding(horizontal = 10.dp, vertical = 4.dp)
                            ) {
                                Text(text = alarm.tag, fontSize = 9.sp, fontWeight = FontWeight.Bold, color = TextMutedGrey)
                            }

                            // Quick test notification trigger
                            Box(
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(ActiveIndicatorGold.copy(alpha = 0.2f))
                                    .clickable { viewModel.testReminderAlarm(alarm) }
                                    .padding(horizontal = 12.dp, vertical = 4.dp)
                            ) {
                                Text(text = "TEST NOTICE", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = ActiveIndicatorGold)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Switch(
                        checked = alarmActive,
                        onCheckedChange = { viewModel.toggleReminder(alarm) },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = ActiveIndicatorGold,
                            checkedTrackColor = ActiveIndicatorGold.copy(alpha = 0.4f)
                        ),
                        modifier = Modifier.testTag("reminder_active_switch_${alarm.id}")
                    )
                }
                }
            }

            item {
                Spacer(modifier = Modifier.height(8.dp))

        // Focus mode bento from mockup
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(CardBackground, RoundedCornerShape(24.dp))
                .border(1.dp, if (isStillnessMode) AccentSunsetOrange.copy(alpha = 0.3f) else Color.Transparent, RoundedCornerShape(24.dp))
                .padding(20.dp)
                .testTag("stillness_focus_card"),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(
                    imageVector = Icons.Default.DoNotDisturbOn,
                    contentDescription = null,
                    tint = if (isStillnessMode) AccentSunsetOrange else TextMutedGrey,
                    modifier = Modifier.size(36.dp)
                )
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = "Deep Sanctuary Mode",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Medium,
                    color = TextLightOffwhite
                )
                Text(
                    text = "Silence all non-essential signals, sounds and alarms for absolute stillness.",
                    fontSize = 13.sp,
                    color = TextMutedGrey,
                    textAlign = TextAlign.Center,
                    lineHeight = 18.sp,
                    modifier = Modifier.padding(top = 4.dp, bottom = 14.dp)
                )

                Button(
                    onClick = { viewModel.toggleDeepSanctuaryMode() },
                    colors = ButtonDefaults.buttonColors(containerColor = if (isStillnessMode) AccentSunsetOrange else SecondaryDreamLavender.copy(alpha = 0.2f)),
                    shape = RoundedCornerShape(20.dp),
                    modifier = Modifier
                        .height(44.dp)
                        .testTag("toggle_stillness_button")
                ) {
                    Text(
                        text = if (isStillnessMode) "EXIT STILLNESS" else "ENTER STILLNESS",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp,
                        color = if (isStillnessMode) Color.Black else TextLightOffwhite
                    )
                }
            }
        }

            }
        }
    }

    // Custom Alarm Creation Modal Dialog
    if (showAddDialog) {
        var newTitle by remember { mutableStateOf("") }
        var newHour by remember { mutableStateOf("08") }
        var newMin by remember { mutableStateOf("30") }
        var newTag by remember { mutableStateOf("MINDFULNESS") }
        var newSubtitle by remember { mutableStateOf("") }

        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            containerColor = SurfaceDarkBlue,
            title = {
                Text(
                    "Schedule Gentle Alert",
                    fontFamily = FontFamily.Serif,
                    color = TextLightOffwhite,
                    fontSize = 20.sp
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = newTitle,
                        onValueChange = { newTitle = it },
                        label = { Text("Title (e.g., Morning Smile)") },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = TextLightOffwhite,
                            unfocusedTextColor = TextLightOffwhite
                        ),
                        modifier = Modifier.testTag("add_alarm_title_input")
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = newHour,
                            onValueChange = { newHour = it },
                            label = { Text("Hour") },
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = newMin,
                            onValueChange = { newMin = it },
                            label = { Text("Minute") },
                            modifier = Modifier.weight(1f)
                        )
                    }

                    OutlinedTextField(
                        value = newSubtitle,
                        onValueChange = { newSubtitle = it },
                        label = { Text("Message (e.g., Take deep smile breath)") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    // Tag Selector
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        val tags = listOf("MINDFULNESS", "SLEEP", "HEALTH", "WALK")
                        tags.forEach { tagOption ->
                            val isSelected = newTag == tagOption
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(if (isSelected) ActiveIndicatorGold.copy(alpha = 0.2f) else FrostedGlassBackground)
                                    .border(1.dp, if (isSelected) ActiveIndicatorGold else FrostedGlassBorder, RoundedCornerShape(12.dp))
                                    .clickable { newTag = tagOption }
                                    .padding(vertical = 8.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(tagOption, fontSize = 8.sp, fontWeight = FontWeight.Bold, color = if (isSelected) ActiveIndicatorGold else TextMutedGrey)
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val h = newHour.toIntOrNull()
                        val m = newMin.toIntOrNull()
                        if (newTitle.isNotBlank() && h != null && h in 0..23 && m != null && m in 0..59) {
                            viewModel.insertReminder(
                                ReminderEntity(
                                    title = newTitle,
                                    timeStr = String.format("%02d:%02d", h, m),
                                    tag = newTag,
                                    subtitle = if (newSubtitle.isBlank()) "Enjoy this peaceful signal moment of relaxation." else newSubtitle
                                )
                            )
                            showAddDialog = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ActiveIndicatorGold),
                    modifier = Modifier.testTag("add_alarm_confirm_submit")
                ) {
                    Text("Schedule", color = Color(0xFF2C1600))
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddDialog = false }) {
                    Text("Dismiss", color = TextLightOffwhite)
                }
            }
        )
    }
}
