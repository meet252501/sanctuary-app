package com.aistudio.sanctuary.lkmzpq.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.aistudio.sanctuary.lkmzpq.ui.*
import com.aistudio.sanctuary.lkmzpq.ui.viewmodels.*

@Composable
fun ExploreScreen(viewModel: SanctuaryViewModel) {
    val searchVal by viewModel.searchQuery.collectAsStateWithLifecycle()
    val searchResults by viewModel.searchedAffirmations.collectAsStateWithLifecycle()
    val isDeepScanning by viewModel.isDeepScanning.collectAsStateWithLifecycle()
    val webResults by viewModel.webResults.collectAsStateWithLifecycle()
    val customAffirmations by viewModel.customAffirmations.collectAsStateWithLifecycle()
    val isPremiumUser by viewModel.isPremiumUser.collectAsStateWithLifecycle()
    val isDark by viewModel.isDarkTheme.collectAsStateWithLifecycle()

    var showAddDialog by remember { mutableStateOf(false) }

    val contentColor = if (isDark) TextLightOffwhite else Color(0xFF1E293B)
    val cardBgColor = if (isDark) CardBackground else Color.Black.copy(alpha = 0.05f)
    val searchBgColor = if (isDark) FrostedGlassBackground.copy(alpha = 0.4f) else Color.White.copy(alpha = 0.5f)

    val scrollState = rememberScrollState()
    
    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp)
                .then(if (searchVal.isBlank()) Modifier.verticalScroll(scrollState) else Modifier)
        ) {
            Spacer(modifier = Modifier.height(16.dp))

            // Search bar and Add Button Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = searchVal,
                    onValueChange = { viewModel.setSearchQuery(it) },
                    placeholder = { Text("Search for peace...", color = TextMutedGrey.copy(alpha = 0.5f)) },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = AccentSunsetOrange) },
                    trailingIcon = {
                        if (searchVal.isNotEmpty()) {
                            IconButton(onClick = { viewModel.setSearchQuery("") }) {
                                Icon(Icons.Default.Clear, contentDescription = "Clear", tint = contentColor)
                            }
                        }
                    },
                    shape = RoundedCornerShape(24.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = contentColor,
                        unfocusedTextColor = contentColor,
                        focusedContainerColor = searchBgColor,
                        unfocusedContainerColor = searchBgColor,
                        focusedBorderColor = ActiveIndicatorGold,
                        unfocusedBorderColor = FrostedGlassBorder
                    ),
                    modifier = Modifier.weight(1f)
                )

                // Add Affirmation Button
                IconButton(
                    onClick = { showAddDialog = true },
                    modifier = Modifier
                        .size(56.dp)
                        .background(ActiveIndicatorGold, CircleShape)
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Add Affirmation", tint = Color(0xFF2C1600))
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            if (searchVal.isBlank()) {
                // ✨ AI Affirmation Generator Card (Premium locked)
                AiAffirmationGeneratorCard(viewModel = viewModel, contentColor = contentColor, isPremiumUser = isPremiumUser)

                Spacer(modifier = Modifier.height(24.dp))

                // Suggested elements bento
                Text(
                    text = "SUGGESTED FOR YOU",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 2.sp,
                    color = TextMutedGrey.copy(alpha = 0.7f),
                    modifier = Modifier.padding(start = 4.dp)
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Capsule list
                val suggestions = listOf(
                    Triple("Deep Sleep Melodies", Icons.Default.Bedtime, true),
                    Triple("Morning Clarity", Icons.Default.Flare, false),
                    Triple("Forest Bathing", Icons.Default.Eco, true),
                    Triple("Anxiety Release", Icons.Default.Waves, false)
                )

                LazyRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(suggestions) { (title, icon, isPremium) ->
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(20.dp))
                                .background(cardBgColor)
                                .clickable { 
                                    if (isPremium && !isPremiumUser) {
                                        viewModel.navigateTo(SanctuaryScreen.Paywall)
                                    } else {
                                        viewModel.setSearchQuery(title) 
                                    }
                                }
                                .padding(horizontal = 16.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(icon as androidx.compose.ui.graphics.vector.ImageVector, contentDescription = null, tint = AccentSunsetOrange, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(text = title as String, fontSize = 12.sp, color = contentColor)
                            if (isPremium as Boolean) {
                                Spacer(modifier = Modifier.width(4.dp))
                                Icon(Icons.Default.WorkspacePremium, contentDescription = "Premium", tint = ActiveIndicatorGold, modifier = Modifier.size(12.dp))
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(30.dp))

                if (customAffirmations.isNotEmpty()) {
                    Text(
                        text = "YOUR AFFIRMATIONS",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 2.sp,
                        color = TextMutedGrey.copy(alpha = 0.7f),
                        modifier = Modifier.padding(start = 4.dp)
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    LazyRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        items(customAffirmations) { affirmation ->
                            Box(
                                modifier = Modifier
                                    .width(200.dp)
                                    .clip(RoundedCornerShape(20.dp))
                                    .background(cardBgColor)
                                    .padding(16.dp)
                            ) {
                                Column {
                                    Text(
                                        text = affirmation.text,
                                        fontSize = 14.sp,
                                        color = contentColor,
                                        lineHeight = 20.sp,
                                        maxLines = 3,
                                        overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                                    )
                                    Spacer(modifier = Modifier.height(12.dp))
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Row(
                                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Icon(Icons.Default.Favorite, contentDescription = null, tint = AccentSunsetOrange, modifier = Modifier.size(12.dp))
                                            Text(text = affirmation.category.uppercase(), fontSize = 9.sp, fontWeight = FontWeight.Bold, color = AccentSunsetOrange)
                                        }

                                        Icon(
                                            imageVector = Icons.Default.Delete,
                                            contentDescription = "Delete affirmation",
                                            tint = TextMutedGrey,
                                            modifier = Modifier
                                                .size(16.dp)
                                                .clickable { viewModel.deleteAffirmation(affirmation) }
                                        )
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(30.dp))
                }

                // Categories Grid
                Text(
                    text = "EXPLORE CATEGORIES",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 2.sp,
                    color = TextMutedGrey.copy(alpha = 0.7f),
                    modifier = Modifier.padding(start = 4.dp)
                )

                Spacer(modifier = Modifier.height(12.dp))

                val categories = listOf(
                    Triple("SLEEP", Icons.Default.NightsStay, Color(0xFFFCB973)),
                    Triple("MIND", Icons.Default.Psychology, Color(0xFFC3C0FF)),
                    Triple("BODY", Icons.Default.Spa, Color(0xFFC5C4DE)),
                    Triple("SOUL", Icons.Default.AutoAwesome, Color(0xFFFDBA74))
                )

                Column(modifier = Modifier.fillMaxWidth()) {
                    val chunkedCats = categories.chunked(2)
                    chunkedCats.forEach { rowCats ->
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            rowCats.forEach { (title, icon, tint) ->
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .aspectRatio(1f)
                                        .clip(RoundedCornerShape(24.dp))
                                        .background(cardBgColor)
                                        .clickable { viewModel.setSearchQuery(title) }
                                        .padding(16.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Icon(icon, contentDescription = title, tint = tint, modifier = Modifier.size(36.dp))
                                        Spacer(modifier = Modifier.height(12.dp))
                                        Text(
                                            text = title,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold,
                                            letterSpacing = 2.sp,
                                            color = contentColor
                                        )
                                    }
                                }
                            }
                            if (rowCats.size == 1) {
                                Spacer(Modifier.weight(1f))
                            }
                        }
                    }
                }

            } else {
                // Search Results Scroll List
                Text(
                    text = "SEARCH RESULTS",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 2.sp,
                    color = TextMutedGrey.copy(alpha = 0.7f),
                    modifier = Modifier.padding(start = 4.dp)
                )

                Spacer(modifier = Modifier.height(12.dp))

                if (searchResults.isEmpty()) {
                    if (webResults.isNotEmpty()) {
                        // Show Web Results
                        Text(
                            text = "WEB DISCOVERIES",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 2.sp,
                            color = ActiveIndicatorGold,
                            modifier = Modifier.padding(top = 16.dp, bottom = 8.dp)
                        )
                        LazyColumn(
                            modifier = Modifier.fillMaxWidth().weight(1f),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            items(webResults) { quote ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(cardBgColor, RoundedCornerShape(16.dp))
                                        .padding(16.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(quote.category.uppercase(), fontSize = 10.sp, fontWeight = FontWeight.Bold, color = ActiveIndicatorGold)
                                        Text(
                                            text = quote.text,
                                            fontSize = 14.sp,
                                            color = contentColor,
                                            modifier = Modifier.padding(top = 4.dp)
                                        )
                                    }
                                    IconButton(onClick = { viewModel.addCustomAffirmation(quote.text, quote.category) }) {
                                        Icon(
                                            imageVector = Icons.Outlined.SaveAlt,
                                            contentDescription = "Save to Sanctuary",
                                            tint = ActiveIndicatorGold
                                        )
                                    }
                                }
                            }
                        }
                    } else if (isDeepScanning) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                CircularProgressIndicator(color = ActiveIndicatorGold, modifier = Modifier.size(32.dp))
                                Spacer(modifier = Modifier.height(16.dp))
                                Text("Scanning the digital ether for '$searchVal'...", color = TextMutedGrey, fontSize = 14.sp)
                            }
                        }
                    } else {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = TextMutedGrey.copy(alpha = 0.5f), modifier = Modifier.size(48.dp))
                                Spacer(modifier = Modifier.height(16.dp))
                                Text("The Sanctuary is quiet on \"$searchVal\".", color = TextMutedGrey, fontSize = 14.sp)
                                Spacer(modifier = Modifier.height(24.dp))
                                OutlinedButton(
                                    onClick = { viewModel.startDeepScan(searchVal) },
                                    border = BorderStroke(1.dp, ActiveIndicatorGold.copy(alpha = 0.5f)),
                                    colors = ButtonDefaults.outlinedButtonColors(containerColor = FrostedGlassBackground),
                                    shape = RoundedCornerShape(24.dp),
                                    modifier = Modifier.height(48.dp)
                                ) {
                                    Icon(Icons.Default.TravelExplore, contentDescription = null, tint = ActiveIndicatorGold)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("Seek from the Universe", color = contentColor, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                                }
                            }
                        }
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxWidth().weight(1f),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(searchResults) { quote ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(cardBgColor, RoundedCornerShape(16.dp))
                                    .padding(16.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(quote.category.uppercase(), fontSize = 10.sp, fontWeight = FontWeight.Bold, color = ActiveIndicatorGold)
                                    Text(
                                        text = quote.text,
                                        fontSize = 14.sp,
                                        color = contentColor,
                                        modifier = Modifier.padding(top = 4.dp)
                                    )
                                }
                                IconButton(onClick = { viewModel.toggleFavorite(quote) }) {
                                    Icon(
                                        imageVector = if (quote.isFavorite) Icons.Default.Favorite else Icons.Outlined.FavoriteBorder,
                                        contentDescription = null,
                                        tint = if (quote.isFavorite) Color.Red else contentColor
                                    )
                                }
                            }
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(100.dp))
        }

        // Add Custom Affirmation Dialog
        if (showAddDialog) {
            var newAffirmation by remember { mutableStateOf("") }
            var newCategory by remember { mutableStateOf("CUSTOM") }

            AlertDialog(
                onDismissRequest = { showAddDialog = false },
                containerColor = if (isDark) SurfaceDarkBlue else Color(0xFFFBF9F4),
                title = {
                    Text(
                        "Add Affirmation",
                        fontFamily = FontFamily.Serif,
                        color = contentColor,
                        fontSize = 20.sp
                    )
                },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedTextField(
                            value = newAffirmation,
                            onValueChange = { newAffirmation = it },
                            label = { Text("Your Affirmation") },
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = contentColor,
                                unfocusedTextColor = contentColor
                            ),
                            modifier = Modifier.fillMaxWidth()
                        )

                        // Category Selector
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            val tags = listOf("CONFIDENCE", "PEACE", "FOCUS")
                            tags.forEach { tagOption ->
                                val isSelected = newCategory == tagOption
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(if (isSelected) ActiveIndicatorGold.copy(alpha = 0.2f) else searchBgColor)
                                        .border(1.dp, if (isSelected) ActiveIndicatorGold else FrostedGlassBorder, RoundedCornerShape(12.dp))
                                        .clickable { newCategory = tagOption }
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
                            if (newAffirmation.isNotBlank()) {
                                viewModel.addCustomAffirmation(newAffirmation, newCategory)
                                showAddDialog = false
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = ActiveIndicatorGold)
                    ) {
                        Text("Save", color = Color(0xFF2C1600))
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showAddDialog = false }) {
                        Text("Dismiss", color = contentColor)
                    }
                }
            )
        }
    }
}

@Composable
fun AiAffirmationGeneratorCard(viewModel: SanctuaryViewModel, contentColor: Color, isPremiumUser: Boolean) {
    val isGenerating by viewModel.isGenerating.collectAsStateWithLifecycle()
    val generatedAffirmation by viewModel.generatedAffirmation.collectAsStateWithLifecycle()

    var selectedGoal by remember { mutableStateOf("Confidence") }
    var moodRating by remember { mutableIntStateOf(3) }
    
    val availableGoals = listOf("Confidence", "Anxiety", "Sleep", "Focus")

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(
                Brush.linearGradient(
                    listOf(
                        Color(0xFF1A0D2E),
                        Color(0xFF0D1A2E)
                    )
                )
            )
            .border(
                1.dp,
                Brush.linearGradient(listOf(SecondaryDreamLavender.copy(alpha = 0.5f), AccentSunsetOrange.copy(alpha = 0.3f))),
                RoundedCornerShape(24.dp)
            )
            .padding(20.dp)
    ) {
        Column {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .background(SecondaryDreamLavender.copy(alpha = 0.2f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.AutoAwesome, null, tint = SecondaryDreamLavender, modifier = Modifier.size(14.dp))
                }
                Spacer(Modifier.width(8.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        "AI AFFIRMATION GENERATOR",
                        fontSize = 9.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.sp,
                        color = SecondaryDreamLavender
                    )
                    Text("Personalized for your goal & mood", fontSize = 11.sp, color = TextMutedGrey)
                }
                if (!isPremiumUser) {
                    Icon(Icons.Default.WorkspacePremium, contentDescription = "Premium Feature", tint = ActiveIndicatorGold, modifier = Modifier.size(20.dp))
                }
            }

            Spacer(Modifier.height(16.dp))

            // Goal selector chips
            Text("Your goal:", fontSize = 11.sp, color = TextMutedGrey)
            Spacer(Modifier.height(6.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                items(availableGoals) { goal ->
                    val isSelected = goal == selectedGoal
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(16.dp))
                            .background(if (isSelected) SecondaryDreamLavender.copy(alpha = 0.2f) else FrostedGlassBackground.copy(alpha = 0.4f))
                            .border(1.dp, if (isSelected) SecondaryDreamLavender else FrostedGlassBorder.copy(alpha = 0.3f), RoundedCornerShape(16.dp))
                            .clickable { selectedGoal = goal }
                            .padding(horizontal = 10.dp, vertical = 5.dp)
                    ) {
                        Text(
                            goal, fontSize = 11.sp, fontWeight = FontWeight.Bold,
                            color = if (isSelected) SecondaryDreamLavender else contentColor.copy(alpha = 0.7f)
                        )
                    }
                }
            }

            Spacer(Modifier.height(14.dp))

            // Mood rating
            Text("Current mood:", fontSize = 11.sp, color = TextMutedGrey)
            Spacer(Modifier.height(6.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(1 to "😔", 2 to "😕", 3 to "😐", 4 to "🙂", 5 to "😌").forEach { (score, emoji) ->
                    Text(
                        emoji,
                        fontSize = if (moodRating == score) 28.sp else 20.sp,
                        modifier = Modifier
                            .clickable { moodRating = score }
                            .alpha(if (moodRating == score) 1f else 0.7f)
                    )
                }
            }

            Spacer(Modifier.height(16.dp))

            // Generate button
            Button(
                onClick = { 
                    if (isPremiumUser) {
                        viewModel.generateAffirmation(selectedGoal, moodRating) 
                    } else {
                        viewModel.navigateTo(SanctuaryScreen.Paywall)
                    }
                },
                enabled = !isGenerating,
                colors = ButtonDefaults.buttonColors(containerColor = SecondaryDreamLavender.copy(alpha = 0.8f)),
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                if (isGenerating) {
                    CircularProgressIndicator(color = Color.White, modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                    Spacer(Modifier.width(8.dp))
                    Text("Generating...", color = Color.White, fontWeight = FontWeight.Bold)
                } else if (!isPremiumUser) {
                    Icon(Icons.Default.Lock, null, tint = Color.White, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Unlock Generator", color = Color.White, fontWeight = FontWeight.Bold)
                } else {
                    Icon(Icons.Default.AutoAwesome, null, tint = Color.White, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Generate for Me", color = Color.White, fontWeight = FontWeight.Bold)
                }
            }

            // Generated affirmation result
            AnimatedVisibility(
                visible = generatedAffirmation != null,
                enter = fadeIn(tween(500)) + slideInVertically(tween(500)) { 30 }
            ) {
                generatedAffirmation?.let { result ->
                    Column {
                        Spacer(Modifier.height(14.dp))
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .background(SecondaryDreamLavender.copy(alpha = 0.08f))
                                .border(1.dp, SecondaryDreamLavender.copy(alpha = 0.25f), RoundedCornerShape(16.dp))
                                .padding(14.dp)
                        ) {
                            Column {
                                Text(
                                    "\"$result\"",
                                    fontFamily = FontFamily.Serif,
                                    fontSize = 15.sp, lineHeight = 22.sp,
                                    color = contentColor
                                )
                                Spacer(Modifier.height(10.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    TextButton(
                                        onClick = {
                                            viewModel.addCustomAffirmation(result, selectedGoal)
                                            viewModel.clearGeneratedAffirmation()
                                        }
                                    ) {
                                        Icon(Icons.Default.SaveAlt, null, tint = ActiveIndicatorGold, modifier = Modifier.size(14.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text("Save", color = ActiveIndicatorGold, fontSize = 12.sp)
                                    }
                                    TextButton(onClick = { viewModel.clearGeneratedAffirmation() }) {
                                        Icon(Icons.Default.Close, null, tint = TextMutedGrey, modifier = Modifier.size(14.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text("Dismiss", color = TextMutedGrey, fontSize = 12.sp)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
