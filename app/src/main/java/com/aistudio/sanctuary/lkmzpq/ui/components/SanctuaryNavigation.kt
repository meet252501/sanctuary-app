package com.aistudio.sanctuary.lkmzpq.ui.components

import com.aistudio.sanctuary.lkmzpq.ui.viewmodels.SanctuaryScreen

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Diamond
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

import com.aistudio.sanctuary.lkmzpq.ui.*

@Composable
fun SanctuaryTopBar(
    currentScreen: SanctuaryScreen = SanctuaryScreen.Home,
    onBackClick: () -> Unit = {},
    onProfileClick: () -> Unit,
    onSettingsClick: () -> Unit,
    onPaywallClick: () -> Unit = {},
    isSilenceMode: Boolean,
    isDarkTheme: Boolean,
    onThemeToggle: () -> Unit
) {
    val topBarContentColor = if (isDarkTheme) TextLightOffwhite else Color(0xFF1E293B)
    val buttonBgColor = if (isDarkTheme) FrostedGlassBackground else Color.White.copy(alpha = 0.5f)
    
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(horizontal = 24.dp, vertical = 12.dp)
    ) {
        // Left Profile / Back Button
        Box(modifier = Modifier.align(Alignment.CenterStart)) {
            if (currentScreen in listOf(SanctuaryScreen.Settings, SanctuaryScreen.Paywall, SanctuaryScreen.BreatheSession)) {
                IconButton(
                    onClick = onBackClick,
                    modifier = Modifier
                        .size(40.dp)
                        .background(buttonBgColor, CircleShape)
                        .border(1.dp, FrostedGlassBorder, CircleShape)
                        .testTag("top_bar_back_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.ArrowBack,
                        contentDescription = "Back",
                        tint = topBarContentColor,
                        modifier = Modifier.size(20.dp)
                    )
                }
            } else {
                IconButton(
                    onClick = onProfileClick,
                    modifier = Modifier
                        .size(40.dp)
                        .background(buttonBgColor, CircleShape)
                        .border(1.dp, FrostedGlassBorder, CircleShape)
                        .testTag("top_bar_profile_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Person,
                        contentDescription = "Profile",
                        tint = topBarContentColor,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }

        // App Brand Header title
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.align(Alignment.Center)
        ) {
            Text(
                text = "SANCTUARY",
                fontFamily = FontFamily.Serif,
                fontSize = 18.sp,
                fontWeight = FontWeight.Medium,
                letterSpacing = 4.sp,
                color = topBarContentColor,
                modifier = Modifier.testTag("app_brand_title")
            )
            if (isSilenceMode) {
                Text(
                    text = "STILLNESS ACTIVE",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 2.sp,
                    color = AccentSunsetOrange,
                    modifier = Modifier.padding(top = 2.dp)
                )
            }
        }

        // Right Action Toolbar (Only Premium Diamond)
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier.align(Alignment.CenterEnd)
        ) {
            IconButton(
                onClick = onPaywallClick,
                modifier = Modifier
                    .size(40.dp)
                    .background(ActiveIndicatorGold.copy(alpha = 0.2f), CircleShape)
                    .border(1.dp, ActiveIndicatorGold, CircleShape)
            ) {
                Icon(
                    imageVector = Icons.Default.Diamond,
                    contentDescription = "Premium",
                    tint = ActiveIndicatorGold,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

@Composable
fun SanctuaryFloatingDock(
    currentScreen: SanctuaryScreen,
    isBlurEnabled: Boolean,
    isDarkTheme: Boolean,
    onTabSelect: (SanctuaryScreen) -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(bottom = 24.dp),
        contentAlignment = Alignment.Center
    ) {
        // The Island Container
        Box(
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .height(72.dp)
                .clip(RoundedCornerShape(36.dp))
                .border(1.dp, FrostedGlassBorder.copy(alpha = 0.3f), RoundedCornerShape(36.dp)),
            contentAlignment = Alignment.Center
        ) {
            // Blur layer
            val dockBg = if (isDarkTheme) Color(0xFF0F1524).copy(alpha = 0.45f) else Color.White.copy(alpha = 0.65f)
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .safeBlur(24.dp, isBlurEnabled)
                    .background(dockBg)
            )

            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                val tabs = listOf(
                    Triple(SanctuaryScreen.Home, Icons.Outlined.Spa, "Home"),
                    Triple(SanctuaryScreen.Explore, Icons.Outlined.Explore, "Explore"),
                    Triple(SanctuaryScreen.Favorites, Icons.Outlined.FavoriteBorder, "Saved"),
                    Triple(SanctuaryScreen.Journal, Icons.Outlined.MenuBook, "Journal"),
                    Triple(SanctuaryScreen.Sleep, Icons.Outlined.Bedtime, "Sleep"),
                    Triple(SanctuaryScreen.GrowthDashboard, Icons.Outlined.Insights, "Growth"),
                    Triple(SanctuaryScreen.VisionBoard, Icons.Outlined.Dashboard, "Board")
                )

                tabs.forEach { (screen, icon, label) ->
                    val isActive = currentScreen == screen
                    val iconColor by animateColorAsState(if (isActive) ActiveIndicatorGold else TextMutedGrey, label = "icon_color_$label")
                    val iconSize by animateDpAsState(if (isActive) 24.dp else 20.dp, label = "icon_size_$label")
                    val textAlpha by animateFloatAsState(if (isActive) 1f else 0f, label = "text_alpha_$label")

                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clip(CircleShape)
                            .clickable { onTabSelect(screen) }
                            .padding(vertical = 6.dp)
                            .testTag("nav_item_${label.lowercase()}"),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = label,
                            tint = iconColor,
                            modifier = Modifier.size(iconSize)
                        )
                        
                        if (isActive) {
                            Spacer(modifier = Modifier.height(3.dp))
                            Text(
                                text = label.uppercase(),
                                fontSize = 7.sp,
                                fontWeight = FontWeight.Bold,
                                color = iconColor,
                                letterSpacing = 0.5.sp,
                                modifier = Modifier.alpha(textAlpha)
                            )
                        }
                    }
                }
            }
        }
    }
}

