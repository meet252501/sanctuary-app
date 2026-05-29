package com.aistudio.sanctuary.lkmzpq.ui

import com.aistudio.sanctuary.lkmzpq.ui.viewmodels.SanctuaryScreen
import com.aistudio.sanctuary.lkmzpq.ui.viewmodels.SanctuaryViewModel
import com.aistudio.sanctuary.lkmzpq.ui.utils.SoundManager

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
import com.aistudio.sanctuary.lkmzpq.ui.screens.*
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
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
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

fun isEmulatorCheck(): Boolean {
    val fingerprint = Build.FINGERPRINT ?: ""
    val model = Build.MODEL ?: ""
    val hardware = Build.HARDWARE ?: ""
    val device = Build.DEVICE ?: ""
    val product = Build.PRODUCT ?: ""
    val board = Build.BOARD ?: ""
    val brand = Build.BRAND ?: ""
    val manufacturer = Build.MANUFACTURER ?: ""

    return fingerprint.startsWith("generic")
            || fingerprint.startsWith("unknown")
            || model.contains("google_sdk")
            || model.contains("Emulator")
            || model.contains("Android SDK built for x86")
            || hardware.contains("goldfish")
            || hardware.contains("ranchu")
            || hardware.contains("cutf")
            || hardware.contains("gce")
            || hardware.contains("vsoc")
            || device.contains("emulator")
            || device.contains("simulator")
            || device.contains("vsoc")
            || device.contains("cutf")
            || product.contains("sdk_gphone")
            || product.contains("emulator")
            || product.contains("simulator")
            || product.contains("cutf")
            || product.contains("cuttlefish")
            || product.startsWith("sdk")
            || board.contains("cutf")
            || board.contains("gce")
            || manufacturer.contains("Genymotion")
            || manufacturer.contains("Goldfish")
            || brand.startsWith("generic") && device.startsWith("generic")
}

fun Modifier.safeBlur(radius: Dp, enabled: Boolean): Modifier {
    return if (enabled && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        this.blur(radius)
    } else {
        this
    }
}

val LocalDarkTheme = staticCompositionLocalOf { false }
val LocalSanctuaryTheme = staticCompositionLocalOf { SanctuaryTheme.CELESTIAL_DARK }
val LocalSoundManager = staticCompositionLocalOf<SoundManager?> { null }

// Natural Tones design theme colors
val CoreDeepNavy: Color @Composable get() = if (LocalDarkTheme.current) Color(0xFF0F1524) else Color(0xFFFDFCFB) // Dark Navy / Warm Light offwhite
val SurfaceDarkBlue: Color @Composable get() = if (LocalDarkTheme.current) Color(0xFF19233C) else Color(0xFFF3EDF7) // Soft tonal surface
val FrostedGlassBackground: Color @Composable get() = if (LocalDarkTheme.current) Color(0x3B1F2A48) else Color(0xB2FFFFFF) // Semi-translucent glass cards
val FrostedGlassBorder: Color @Composable get() = if (LocalDarkTheme.current) Color(0x2BFFFFFF) else Color(0xFFD9CFC1) // Card border
val AccentSunsetOrange: Color @Composable get() = if (LocalDarkTheme.current) LocalSanctuaryTheme.current.accentColorDark else LocalSanctuaryTheme.current.accentColorLight
val SecondaryDreamLavender: Color @Composable get() = if (LocalDarkTheme.current) LocalSanctuaryTheme.current.accentColorDark else LocalSanctuaryTheme.current.accentColorLight
val ActiveIndicatorGold: Color @Composable get() = if (LocalDarkTheme.current) LocalSanctuaryTheme.current.accentColorDark else LocalSanctuaryTheme.current.accentColorLight
val TextLightOffwhite: Color @Composable get() = if (LocalDarkTheme.current) Color(0xFFDAE2FD) else Color(0xFF1C1B1F) // Text color
val TextMutedGrey: Color @Composable get() = if (LocalDarkTheme.current) Color(0xFF9EABB8) else Color(0xFF79747E) // Muted core text
val CardBackground: Color @Composable get() = if (LocalDarkTheme.current) Color(0xFF1F2937) else Color.Black.copy(alpha = 0.05f)
val CardBackgroundHighlighted: Color @Composable get() = if (LocalDarkTheme.current) Color(0xFF374151) else Color.Black.copy(alpha = 0.08f)
private fun getScreenOrder(screen: SanctuaryScreen): Int {
    return when (screen) {
        SanctuaryScreen.Onboarding -> 0
        SanctuaryScreen.Home -> 1
        SanctuaryScreen.Explore -> 2
        SanctuaryScreen.Favorites -> 3
        SanctuaryScreen.BreatheSession -> 4
        SanctuaryScreen.Sleep -> 5
        SanctuaryScreen.Reminders -> 6
        SanctuaryScreen.Journal -> 7
        SanctuaryScreen.VisionBoard -> 8
        SanctuaryScreen.GrowthDashboard -> 9
        SanctuaryScreen.Settings -> 10
        SanctuaryScreen.Paywall -> 11
        SanctuaryScreen.SOS -> 12
    }
}

@OptIn(ExperimentalAnimationApi::class)
@Composable
fun SanctuaryMainLayout(viewModel: SanctuaryViewModel) {
    val currentScreen by viewModel.currentScreen.collectAsStateWithLifecycle()
    val isBlurEnabled by viewModel.isCinematicBlurEnabled.collectAsStateWithLifecycle()
    val fluidity by viewModel.ambientFluidity.collectAsStateWithLifecycle()
    val isDeepSanctuary by viewModel.isDeepSanctuaryMode.collectAsStateWithLifecycle()
    val isDark by viewModel.isDarkTheme.collectAsStateWithLifecycle()
    val currentTheme by viewModel.currentTheme.collectAsStateWithLifecycle()
    val newlyUnlockedBadge by viewModel.newlyUnlockedBadge.collectAsStateWithLifecycle()
    val isChallengeActive by viewModel.isChallengeActive.collectAsStateWithLifecycle()

    val context = LocalContext.current
    val soundManager = remember { SoundManager(context) }
    DisposableEffect(Unit) {
        onDispose { soundManager.release() }
    }
    
    val haptic = LocalHapticFeedback.current

    CompositionLocalProvider(
        LocalDarkTheme provides isDark,
        LocalSanctuaryTheme provides currentTheme,
        LocalSoundManager provides soundManager
    ) {
        val startColor = if (isDark) currentTheme.darkStartColor else currentTheme.lightStartColor
        val endColor = if (isDark) currentTheme.darkEndColor else currentTheme.lightEndColor
        
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Brush.verticalGradient(listOf(startColor, endColor)))
        ) {
            // Atmospheric Background Layer
            SanctuaryAtmosphericBackground(
                isBlurEnabled = isBlurEnabled,
                fluidity = fluidity,
                isSilenceMode = isDeepSanctuary,
                currentScreen = currentScreen,
                isDarkTheme = isDark,
                viewModel = viewModel,
                theme = currentTheme
            )

            Scaffold(
                containerColor = Color.Transparent,
                topBar = {
                    if (currentScreen != SanctuaryScreen.Onboarding) {
                        SanctuaryTopBar(
                            currentScreen = currentScreen,
                            onBackClick = { viewModel.navigateTo(SanctuaryScreen.Home) },
                            onProfileClick = { viewModel.navigateTo(SanctuaryScreen.Settings) },
                            onSettingsClick = { viewModel.navigateTo(SanctuaryScreen.Settings) },
                            onPaywallClick = { viewModel.navigateTo(SanctuaryScreen.Paywall) },
                            isSilenceMode = isDeepSanctuary,
                            isDarkTheme = isDark,
                            onThemeToggle = { 
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                soundManager.playChime()
                                viewModel.toggleDarkTheme() 
                            }
                        )
                    }
                },
                bottomBar = {
                    val noDock = currentScreen == SanctuaryScreen.Onboarding ||
                        currentScreen == SanctuaryScreen.Settings ||
                        currentScreen == SanctuaryScreen.Paywall ||
                        currentScreen == SanctuaryScreen.BreatheSession
                    if (!noDock) {
                        SanctuaryFloatingDock(
                            currentScreen = currentScreen,
                            isBlurEnabled = isBlurEnabled,
                            isDarkTheme = isDark,
                            onTabSelect = { viewModel.navigateTo(it) }
                        )
                    }
                },
                contentWindowInsets = WindowInsets.safeDrawing
            ) { innerPadding ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    AnimatedContent(
                        targetState = currentScreen,
                        transitionSpec = {
                            val initialOrder = getScreenOrder(initialState)
                            val targetOrder = getScreenOrder(targetState)
                            if (targetOrder > initialOrder) {
                                (slideInHorizontally(
                                    animationSpec = spring(
                                        dampingRatio = Spring.DampingRatioLowBouncy,
                                        stiffness = Spring.StiffnessMediumLow
                                    )
                                ) { it } + fadeIn(animationSpec = tween(350))).togetherWith(
                                    slideOutHorizontally(
                                        animationSpec = spring(
                                            dampingRatio = Spring.DampingRatioLowBouncy,
                                            stiffness = Spring.StiffnessMediumLow
                                        )
                                    ) { -it / 3 } + fadeOut(animationSpec = tween(350))
                                )
                            } else {
                                (slideInHorizontally(
                                    animationSpec = spring(
                                        dampingRatio = Spring.DampingRatioLowBouncy,
                                        stiffness = Spring.StiffnessMediumLow
                                    )
                                ) { -it } + fadeIn(animationSpec = tween(350))).togetherWith(
                                    slideOutHorizontally(
                                        animationSpec = spring(
                                            dampingRatio = Spring.DampingRatioLowBouncy,
                                            stiffness = Spring.StiffnessMediumLow
                                        )
                                    ) { it / 3 } + fadeOut(animationSpec = tween(350))
                                )
                            }
                        },
                        label = "screen_transitions"
                    ) { screen ->
                        when (screen) {
                            SanctuaryScreen.Onboarding -> OnboardingScreen(
                                onBegin = { goals ->
                                    viewModel.completeOnboarding(goals)
                                    viewModel.navigateTo(SanctuaryScreen.Home)
                                }
                            )
                            SanctuaryScreen.Home -> HomeScreen(viewModel = viewModel)
                            SanctuaryScreen.Explore -> ExploreScreen(viewModel = viewModel)
                            SanctuaryScreen.Favorites -> FavoritesScreen(viewModel = viewModel)
                            SanctuaryScreen.Sleep -> SleepScreen(viewModel = viewModel)
                            SanctuaryScreen.BreatheSession -> BreatheSessionScreen(viewModel = viewModel)
                            SanctuaryScreen.Reminders -> RemindersScreen(viewModel = viewModel)
                            SanctuaryScreen.Settings -> SettingsScreen(viewModel = viewModel)
                            SanctuaryScreen.Paywall -> PaywallScreen(viewModel = viewModel)
                            SanctuaryScreen.Journal -> GratitudeJournalScreen(viewModel = viewModel)
                            SanctuaryScreen.GrowthDashboard -> GrowthDashboardScreen(viewModel = viewModel)
                            SanctuaryScreen.VisionBoard -> VisionBoardScreen(viewModel = viewModel)
                            SanctuaryScreen.SOS -> SOSScreen(viewModel = viewModel)
                        }
                    }

                    // Badge Unlock Celebration Overlay
                    AnimatedVisibility(
                        visible = newlyUnlockedBadge != null,
                        enter = fadeIn(tween(400)) + slideInVertically(tween(400)) { -80 },
                        exit = fadeOut(tween(400)) + slideOutVertically(tween(400)) { -80 },
                        modifier = Modifier.align(Alignment.TopCenter).padding(top = 80.dp)
                    ) {
                        newlyUnlockedBadge?.let { badge ->
                            BadgeCelebrationBanner(badge = badge, onDismiss = { viewModel.clearNewlyUnlockedBadge() })
                        }
                    }

                    // Daily Challenge Overlay
                    if (isChallengeActive) {
                        DailyChallengeOverlay(viewModel = viewModel, isDark = isDark)
                    }
                }
            }
        }
    }
}

@Composable
fun BadgeCelebrationBanner(badge: BadgeDefinition, onDismiss: () -> Unit) {
    LaunchedEffect(badge) {
        kotlinx.coroutines.delay(4000)
        onDismiss()
    }
    Box(
        modifier = Modifier
            .fillMaxWidth(0.85f)
            .clip(RoundedCornerShape(20.dp))
            .background(
                Brush.linearGradient(
                    listOf(Color(0xFF1A1500), Color(0xFF2D2000))
                )
            )
            .border(1.5.dp, ActiveIndicatorGold.copy(alpha = 0.7f), RoundedCornerShape(20.dp))
            .clickable { onDismiss() }
            .padding(horizontal = 20.dp, vertical = 14.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            val iconVector = when (badge.iconName) {
                "eco" -> Icons.Default.Eco
                "military_tech" -> Icons.Default.MilitaryTech
                "emoji_events" -> Icons.Default.EmojiEvents
                "workspace_premium" -> Icons.Default.WorkspacePremium
                else -> Icons.Default.Star
            }
            Icon(
                imageVector = iconVector,
                contentDescription = null,
                tint = ActiveIndicatorGold,
                modifier = Modifier.size(36.dp)
            )
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    "Badge Unlocked!", fontSize = 10.sp, fontWeight = FontWeight.Bold,
                    letterSpacing = 2.sp, color = ActiveIndicatorGold
                )
                Text(
                    badge.title, fontSize = 16.sp, fontWeight = FontWeight.Bold,
                    color = TextLightOffwhite
                )
                Text(
                    badge.description, fontSize = 12.sp, color = TextMutedGrey
                )
            }
            Icon(Icons.Default.Close, null, tint = TextMutedGrey, modifier = Modifier.size(18.dp))
        }
    }
}

@Composable
fun DailyChallengeOverlay(viewModel: SanctuaryViewModel, isDark: Boolean) {
    val challengeStep by viewModel.challengeStep.collectAsStateWithLifecycle()
    val affirmations by viewModel.filteredAffirmations.collectAsStateWithLifecycle()
    val contentColor = if (isDark) TextLightOffwhite else Color(0xFF1E293B)

    val challengeAffirmations = remember(affirmations) { affirmations.shuffled().take(3) }
    val current = challengeAffirmations.getOrNull(challengeStep)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.75f))
            .clickable(enabled = false) {},
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth(0.88f)
                .clip(RoundedCornerShape(28.dp))
                .background(
                    Brush.linearGradient(
                        listOf(
                            if (isDark) Color(0xFF1A1A2E) else Color(0xFFFBF9F4),
                            if (isDark) Color(0xFF16213E) else Color(0xFFF5F0EA)
                        )
                    )
                )
                .border(1.5.dp, ActiveIndicatorGold.copy(alpha = 0.4f), RoundedCornerShape(28.dp))
                .padding(28.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Progress dots
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                repeat(3) { i ->
                    Box(
                        modifier = Modifier
                            .width(if (i == challengeStep) 24.dp else 8.dp)
                            .height(8.dp)
                            .clip(CircleShape)
                            .background(if (i <= challengeStep) ActiveIndicatorGold else FrostedGlassBorder)
                            .animateContentSize()
                    )
                }
            }
            Spacer(Modifier.height(8.dp))
            Text(
                "DAILY CHALLENGE", fontSize = 10.sp, fontWeight = FontWeight.Bold,
                letterSpacing = 2.sp, color = AccentSunsetOrange
            )
            Text(
                "${challengeStep + 1} of 3", fontSize = 12.sp, color = TextMutedGrey
            )
            Spacer(Modifier.height(24.dp))

            if (current != null) {
                AnimatedContent(
                    targetState = challengeStep,
                    transitionSpec = {
                        (fadeIn(tween(400)) + slideInVertically(tween(400)) { 40 }).togetherWith(
                            fadeOut(tween(300)) + slideOutVertically(tween(300)) { -40 }
                        )
                    },
                    label = "challenge_aff"
                ) { step ->
                    val aff = challengeAffirmations.getOrNull(step)
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            aff?.category?.uppercase() ?: "",
                            fontSize = 10.sp, fontWeight = FontWeight.Bold,
                            letterSpacing = 2.sp, color = ActiveIndicatorGold
                        )
                        Spacer(Modifier.height(12.dp))
                        Text(
                            text = "\"${aff?.text ?: ""}\"",
                            fontFamily = FontFamily.Serif,
                            fontSize = 20.sp, lineHeight = 30.sp,
                            color = contentColor,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }

            Spacer(Modifier.height(28.dp))

            if (challengeStep < 2) {
                Button(
                    onClick = { viewModel.nextChallengeStep() },
                    colors = ButtonDefaults.buttonColors(containerColor = ActiveIndicatorGold),
                    shape = RoundedCornerShape(20.dp),
                    modifier = Modifier.fillMaxWidth().height(48.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            "I Affirm This",
                            fontWeight = FontWeight.Bold, color = Color(0xFF2C1600)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Icon(Icons.Default.Check, contentDescription = null, tint = Color(0xFF2C1600), modifier = Modifier.size(18.dp))
                    }
                }
            } else {
                Button(
                    onClick = { viewModel.completeDailyChallenge() },
                    colors = ButtonDefaults.buttonColors(containerColor = AccentSunsetOrange),
                    shape = RoundedCornerShape(20.dp),
                    modifier = Modifier.fillMaxWidth().height(48.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            "Complete Challenge",
                            fontWeight = FontWeight.Bold, color = Color.White
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Icon(Icons.Default.Star, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                    }
                }
            }
            Spacer(Modifier.height(8.dp))
            TextButton(onClick = { viewModel.dismissChallenge() }) {
                Text("Skip for now", color = TextMutedGrey, fontSize = 13.sp)
            }
        }
    }
}
