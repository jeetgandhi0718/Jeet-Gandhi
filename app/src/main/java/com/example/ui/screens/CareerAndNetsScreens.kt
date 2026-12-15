package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.CricketCatalog
import com.example.data.Localization
import com.example.firebase.CareerEventChoice
import com.example.match.MatchSetup
import com.example.model.AppLanguage
import com.example.model.BattingHand
import com.example.model.BowlingStyle
import com.example.model.CareerProfile
import com.example.model.DifficultyLevel
import com.example.model.MatchFormat
import com.example.model.PlayerRole
import com.example.ui.CareerAiUiState
import com.example.ui.UiState
import com.example.ui.theme.BroadcastSlateElevated
import com.example.ui.theme.HawkeyeCyan
import com.example.ui.theme.OutfieldEmerald
import com.example.ui.theme.StadiumNightBg
import com.example.ui.theme.WicketRed
import com.example.ui.theme.WillowGold
import kotlinx.coroutines.delay
import kotlin.math.abs

@Composable
fun CareerScreen(
    language: AppLanguage,
    difficulty: DifficultyLevel,
    careersState: UiState<List<CareerProfile>>,
    careerAiState: CareerAiUiState,
    onCreateCareer: (String, String, String, PlayerRole, BattingHand, BowlingStyle) -> Unit,
    onUpgradeSkill: (CareerProfile, String) -> Unit,
    onTriggerAiEvent: (CareerProfile) -> Unit,
    onResolveAiChoice: (CareerProfile, CareerEventChoice) -> Unit,
    onDismissAiEvent: () -> Unit,
    onPlayCareerMatch: (MatchSetup, CareerProfile) -> Unit,
) {
    val strings = Localization.strings(language)
    when (careersState) {
        is UiState.Loading -> Box(Modifier.fillMaxSize().background(StadiumNightBg), contentAlignment = Alignment.Center) {
            CircularProgressIndicator(color = OutfieldEmerald)
        }
        is UiState.Error -> Box(Modifier.fillMaxSize().background(StadiumNightBg).padding(20.dp), contentAlignment = Alignment.Center) {
            Text(careersState.message, color = MaterialTheme.colorScheme.error)
        }
        is UiState.Success -> {
            val profile = careersState.data.firstOrNull()
            if (profile == null) {
                CreateCareerForm(language = language, onCreateCareer = onCreateCareer)
            } else {
                CareerDashboard(
                    profile = profile,
                    language = language,
                    difficulty = difficulty,
                    careerAiState = careerAiState,
                    onUpgradeSkill = onUpgradeSkill,
                    onTriggerAiEvent = onTriggerAiEvent,
                    onResolveAiChoice = onResolveAiChoice,
                    onDismissAiEvent = onDismissAiEvent,
                    onPlayCareerMatch = onPlayCareerMatch,
                )
            }
        }
    }
}

@Composable
private fun CreateCareerForm(
    language: AppLanguage,
    onCreateCareer: (String, String, String, PlayerRole, BattingHand, BowlingStyle) -> Unit,
) {
    val strings = Localization.strings(language)
    var name by remember { mutableStateOf("") }
    var selectedNation by remember { mutableStateOf(CricketCatalog.internationalTeams.first()) }
    var role by remember { mutableStateOf(PlayerRole.ALL_ROUNDER) }
    var hand by remember { mutableStateOf(BattingHand.RIGHT) }
    var bowlStyle by remember { mutableStateOf(BowlingStyle.MEDIUM_PACE) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(StadiumNightBg),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            Box(modifier = Modifier.fillMaxWidth().height(160.dp)) {
                Image(
                    painter = painterResource(id = R.drawable.img_career_nets_1797322734935),
                    contentDescription = strings.createCricketer,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
                Box(
                    modifier = Modifier.fillMaxSize().background(
                        Brush.verticalGradient(listOf(Color.Transparent, StadiumNightBg))
                    )
                )
                Text(
                    text = strings.createCricketer,
                    style = MaterialTheme.typography.displayMedium,
                    color = WillowGold,
                    modifier = Modifier.align(Alignment.BottomStart).padding(12.dp),
                )
            }
        }

        item {
            OutlinedTextField(
                value = name,
                onValueChange = { if (it.length <= 40) name = it },
                label = { Text(strings.playerNameLabel) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().testTag("career_name_input"),
            )
        }

        item {
            Text(strings.nationalityLabel, style = MaterialTheme.typography.titleMedium, color = WillowGold)
            Spacer(Modifier.height(6.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(CricketCatalog.internationalTeams, key = { it.id }) { team ->
                    FilterChip(
                        selected = selectedNation.id == team.id,
                        onClick = { selectedNation = team },
                        label = { Text(team.name) },
                    )
                }
            }
        }

        item {
            Text(strings.roleLabel, style = MaterialTheme.typography.titleMedium, color = WillowGold)
            Spacer(Modifier.height(6.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(PlayerRole.entries, key = { it.name }) { r ->
                    FilterChip(
                        selected = role == r,
                        onClick = { role = r },
                        label = { Text(if (language == AppLanguage.HI) r.labelHi else r.labelEn) },
                    )
                }
            }
        }

        item {
            Text(strings.battingHandLabel, style = MaterialTheme.typography.titleMedium, color = WillowGold)
            Spacer(Modifier.height(6.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                BattingHand.entries.forEach { h ->
                    FilterChip(
                        selected = hand == h,
                        onClick = { hand = h },
                        label = { Text(if (language == AppLanguage.HI) h.labelHi else h.labelEn) },
                    )
                }
            }
        }

        item {
            Text(strings.bowlingStyleLabel, style = MaterialTheme.typography.titleMedium, color = WillowGold)
            Spacer(Modifier.height(6.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(BowlingStyle.entries, key = { it.name }) { bs ->
                    FilterChip(
                        selected = bowlStyle == bs,
                        onClick = { bowlStyle = bs },
                        label = { Text(if (language == AppLanguage.HI) bs.labelHi else bs.labelEn) },
                    )
                }
            }
        }

        item {
            Button(
                onClick = {
                    if (name.trim().length >= 2) {
                        onCreateCareer(name.trim(), selectedNation.country, selectedNation.id, role, hand, bowlStyle)
                    }
                },
                enabled = name.trim().length >= 2,
                colors = ButtonDefaults.buttonColors(containerColor = OutfieldEmerald, contentColor = Color.Black),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .minimumInteractiveComponentSize()
                    .testTag("begin_career_button"),
            ) {
                Text(strings.beginCareer, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun CareerDashboard(
    profile: CareerProfile,
    language: AppLanguage,
    difficulty: DifficultyLevel,
    careerAiState: CareerAiUiState,
    onUpgradeSkill: (CareerProfile, String) -> Unit,
    onTriggerAiEvent: (CareerProfile) -> Unit,
    onResolveAiChoice: (CareerProfile, CareerEventChoice) -> Unit,
    onDismissAiEvent: () -> Unit,
    onPlayCareerMatch: (MatchSetup, CareerProfile) -> Unit,
) {
    val strings = Localization.strings(language)
    val userTeam = CricketCatalog.teamById(profile.nationalTeamId)
    val opponentTeam = CricketCatalog.internationalTeams.firstOrNull { it.id != userTeam.id } ?: CricketCatalog.teamById("aus")
    val stadium = CricketCatalog.stadiumById(userTeam.homeStadiumId)

    LazyColumn(
        modifier = Modifier.fillMaxSize().background(StadiumNightBg),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            Card(colors = CardDefaults.cardColors(containerColor = BroadcastSlateElevated), shape = MaterialTheme.shapes.large) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Column {
                            Text(profile.playerName, style = MaterialTheme.typography.displayMedium, color = WillowGold)
                            Text("${profile.nationality} • ${profile.currentClub}", style = MaterialTheme.typography.bodyLarge, color = Color.White)
                            Text(profile.contractLeague, style = MaterialTheme.typography.bodyMedium, color = OutfieldEmerald)
                        }
                        Surface(color = OutfieldEmerald.copy(alpha = 0.2f), shape = MaterialTheme.shapes.medium) {
                            Text(
                                text = "${strings.season} ${profile.seasonYear} • ${profile.xpPoints} XP",
                                style = MaterialTheme.typography.labelLarge,
                                color = OutfieldEmerald,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            )
                        }
                    }
                    Spacer(Modifier.height(14.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        StatBadge(strings.matches, profile.matchesPlayed.toString())
                        StatBadge(strings.runs, profile.runsScored.toString())
                        StatBadge(strings.wickets, profile.wicketsTaken.toString())
                        StatBadge(strings.morale, "${profile.morale}%")
                        StatBadge(strings.reputation, "${profile.reputation}")
                    }
                }
            }
        }

        // Play Career Match & AI Story Event Buttons
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                Button(
                    onClick = {
                        onPlayCareerMatch(
                            MatchSetup(
                                format = MatchFormat.T20,
                                userTeam = userTeam,
                                opponentTeam = opponentTeam,
                                stadium = stadium,
                                difficulty = difficulty,
                                careerProfileId = profile.id,
                            ),
                            profile,
                        )
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = OutfieldEmerald, contentColor = Color.Black),
                    modifier = Modifier.weight(1f).height(52.dp).minimumInteractiveComponentSize().testTag("play_career_match_btn"),
                ) {
                    Icon(Icons.Filled.PlayArrow, contentDescription = null)
                    Spacer(Modifier.width(6.dp))
                    Text(strings.playNextMatch, fontWeight = FontWeight.Bold)
                }
                OutlinedButton(
                    onClick = { onTriggerAiEvent(profile) },
                    modifier = Modifier.weight(1f).height(52.dp).minimumInteractiveComponentSize().testTag("ai_career_event_btn"),
                ) {
                    Icon(Icons.Filled.AutoAwesome, contentDescription = null, tint = WillowGold)
                    Spacer(Modifier.width(6.dp))
                    Text(strings.aiCareerEvent, color = WillowGold)
                }
            }
        }

        // AI Career Event Card
        item {
            when (careerAiState) {
                is CareerAiUiState.Idle -> Unit
                is CareerAiUiState.Loading -> {
                    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                            CircularProgressIndicator(modifier = Modifier.size(22.dp), color = WillowGold)
                            Spacer(Modifier.width(12.dp))
                            Text(if (language == AppLanguage.HI) "AI करियर इवेंट तैयार हो रहा है..." else "Generating AI Career Event...", color = Color.White)
                        }
                    }
                }
                is CareerAiUiState.Error -> {
                    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text(careerAiState.message, color = MaterialTheme.colorScheme.onErrorContainer)
                            Spacer(Modifier.height(6.dp))
                            OutlinedButton(onClick = onDismissAiEvent) { Text(strings.backToHub) }
                        }
                    }
                }
                is CareerAiUiState.Outcome -> {
                    Card(colors = CardDefaults.cardColors(containerColor = OutfieldEmerald.copy(alpha = 0.18f))) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(careerAiState.note, style = MaterialTheme.typography.bodyLarge, color = Color.White)
                            Spacer(Modifier.height(8.dp))
                            OutlinedButton(onClick = onDismissAiEvent) { Text("OK") }
                        }
                    }
                }
                is CareerAiUiState.Ready -> {
                    val ev = careerAiState.event
                    Card(colors = CardDefaults.cardColors(containerColor = BroadcastSlateElevated), shape = MaterialTheme.shapes.large) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(ev.title, style = MaterialTheme.typography.titleLarge, color = WillowGold)
                            Spacer(Modifier.height(6.dp))
                            Text(ev.scenario, style = MaterialTheme.typography.bodyLarge, color = Color.White)
                            Spacer(Modifier.height(12.dp))
                            ev.choices.forEach { choice ->
                                OutlinedButton(
                                    onClick = { onResolveAiChoice(profile, choice) },
                                    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp).minimumInteractiveComponentSize(),
                                ) {
                                    Text(choice.label, color = OutfieldEmerald)
                                }
                            }
                        }
                    }
                }
            }
        }

        // Skill Upgrade Matrix
        item {
            Text("${strings.trainSkills} (100 XP / +2)", style = MaterialTheme.typography.titleMedium, color = WillowGold)
            Spacer(Modifier.height(8.dp))
            SkillUpgradeRow(
                label = if (language == AppLanguage.HI) "बैटिंग कौशल" else "Batting Skill",
                value = profile.battingSkill,
                canAfford = profile.xpPoints >= 100L,
                onUpgrade = { onUpgradeSkill(profile, "battingSkill") },
            )
            SkillUpgradeRow(
                label = if (language == AppLanguage.HI) "बॉलिंग कौशल" else "Bowling Skill",
                value = profile.bowlingSkill,
                canAfford = profile.xpPoints >= 100L,
                onUpgrade = { onUpgradeSkill(profile, "bowlingSkill") },
            )
            SkillUpgradeRow(
                label = if (language == AppLanguage.HI) "फील्डिंग" else "Fielding",
                value = profile.fieldingSkill,
                canAfford = profile.xpPoints >= 100L,
                onUpgrade = { onUpgradeSkill(profile, "fieldingSkill") },
            )
            SkillUpgradeRow(
                label = if (language == AppLanguage.HI) "स्टैमिना" else "Stamina",
                value = profile.stamina,
                canAfford = profile.xpPoints >= 100L,
                onUpgrade = { onUpgradeSkill(profile, "stamina") },
            )
        }
    }
}

@Composable
private fun StatBadge(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, style = MaterialTheme.typography.headlineLarge, color = Color.White)
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun SkillUpgradeRow(
    label: String,
    value: Long,
    canAfford: Boolean,
    onUpgrade: () -> Unit,
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text("$label: $value / 99", style = MaterialTheme.typography.titleMedium, color = Color.White)
                Spacer(Modifier.height(4.dp))
                LinearProgressIndicator(
                    progress = { (value / 99f).coerceIn(0f, 1f) },
                    modifier = Modifier.fillMaxWidth().height(6.dp),
                    color = OutfieldEmerald,
                )
            }
            Spacer(Modifier.width(12.dp))
            Button(
                onClick = onUpgrade,
                enabled = canAfford && value < 99L,
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                modifier = Modifier.minimumInteractiveComponentSize(),
            ) {
                Icon(Icons.Filled.TrendingUp, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text("+2")
            }
        }
    }
}

@Composable
fun TrainingNetsScreen(
    language: AppLanguage,
    activeCareer: CareerProfile?,
    onEarnXp: (CareerProfile, Long) -> Unit,
) {
    val strings = Localization.strings(language)
    var isBowlingDrill by remember { mutableStateOf(false) }
    var cursor by remember { mutableFloatStateOf(0.1f) }
    var active by remember { mutableStateOf(true) }
    var feedback by remember { mutableStateOf(if (language == AppLanguage.HI) "ग्रीन ज़ोन में टैप करें!" else "Tap when the cursor enters the Green Zone!") }
    var streak by remember { mutableIntStateOf(0) }
    var totalSessionXp by remember { mutableIntStateOf(0) }

    LaunchedEffect(active, isBowlingDrill) {
        var dir = 1f
        while (active) {
            delay(18)
            val speed = if (isBowlingDrill) 0.024f else 0.028f
            cursor += dir * speed
            if (cursor >= 1f) {
                cursor = 1f
                dir = -1f
            } else if (cursor <= 0f) {
                cursor = 0f
                dir = 1f
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(StadiumNightBg)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Text(strings.trainingNets, style = MaterialTheme.typography.displayMedium, color = WillowGold)

        Box(modifier = Modifier.fillMaxWidth().height(150.dp)) {
            Image(
                painter = painterResource(id = R.drawable.img_career_nets_1797322734935),
                contentDescription = strings.trainingNets,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
            Box(
                modifier = Modifier.fillMaxSize().background(
                    Brush.verticalGradient(listOf(Color.Transparent, StadiumNightBg))
                )
            )
            Text(
                text = "Streak: $streak • Session XP: +$totalSessionXp",
                style = MaterialTheme.typography.titleMedium,
                color = OutfieldEmerald,
                modifier = Modifier.align(Alignment.BottomStart).padding(12.dp),
            )
        }

        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            FilterChip(
                selected = !isBowlingDrill,
                onClick = { isBowlingDrill = false },
                label = { Text(strings.netsBattingDrill) },
            )
            FilterChip(
                selected = isBowlingDrill,
                onClick = { isBowlingDrill = true },
                label = { Text(strings.netsBowlingDrill) },
            )
        }

        Card(colors = CardDefaults.cardColors(containerColor = BroadcastSlateElevated), shape = MaterialTheme.shapes.large) {
            Column(modifier = Modifier.padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Text(feedback, style = MaterialTheme.typography.titleLarge, color = Color.White)
                Spacer(Modifier.height(18.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(34.dp)
                        .background(StadiumNightBg, MaterialTheme.shapes.small),
                ) {
                    // Green center target zone
                    Box(
                        modifier = Modifier
                            .align(Alignment.Center)
                            .fillMaxWidth(0.18f)
                            .height(34.dp)
                            .background(OutfieldEmerald.copy(alpha = 0.75f), MaterialTheme.shapes.small),
                    )
                    // Moving needle
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(cursor.coerceIn(0.02f, 1f))
                            .height(34.dp),
                        contentAlignment = Alignment.CenterEnd,
                    ) {
                        Box(
                            modifier = Modifier
                                .width(8.dp)
                                .height(34.dp)
                                .background(WillowGold, MaterialTheme.shapes.small),
                        )
                    }
                }
                Spacer(Modifier.height(20.dp))
                Button(
                    onClick = {
                        val diff = abs(cursor - 0.5f)
                        when {
                            diff <= 0.09f -> {
                                streak += 1
                                val xp = 35L
                                totalSessionXp += xp.toInt()
                                feedback = if (language == AppLanguage.HI) "परफेक्ट! +$xp XP (स्ट्रीम $streak)" else "PERFECT SWEET SPOT! +$xp XP"
                                if (activeCareer != null) onEarnXp(activeCareer, xp)
                            }
                            diff <= 0.18f -> {
                                val xp = 15L
                                totalSessionXp += xp.toInt()
                                feedback = if (language == AppLanguage.HI) "अच्छा शॉट! +$xp XP" else "GOOD CONTACT! +$xp XP"
                                if (activeCareer != null) onEarnXp(activeCareer, xp)
                            }
                            else -> {
                                streak = 0
                                feedback = if (language == AppLanguage.HI) "टाइमिंग चूक गई — फिर कोशिश करें" else "MISTIMED — Resetting streak"
                            }
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = OutfieldEmerald, contentColor = Color.Black),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                        .minimumInteractiveComponentSize()
                        .testTag("nets_action_button"),
                ) {
                    Text(if (isBowlingDrill) strings.releaseBall else strings.tapToHit, fontWeight = FontWeight.Bold)
                }
            }
        }
        if (activeCareer == null) {
            Text(
                text = if (language == AppLanguage.HI) "नोट: कमाया हुआ XP सेव करने के लिए करियर मोड में क्रिकेटर बनाएं।" else "Tip: Create a Career cricketer to bank earned XP directly into skill upgrades.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}
