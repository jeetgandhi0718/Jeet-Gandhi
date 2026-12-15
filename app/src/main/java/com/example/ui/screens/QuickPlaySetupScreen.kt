package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Stadium
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.CricketCatalog
import com.example.data.Localization
import com.example.match.MatchSetup
import com.example.model.AppLanguage
import com.example.model.DifficultyLevel
import com.example.model.MatchFormat
import com.example.model.Team
import com.example.ui.theme.BroadcastSlateElevated
import com.example.ui.theme.HawkeyeCyan
import com.example.ui.theme.OutfieldEmerald
import com.example.ui.theme.StadiumNightBg
import com.example.ui.theme.WillowGold

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuickPlaySetupScreen(
    language: AppLanguage,
    difficulty: DifficultyLevel,
    onBack: () -> Unit,
    onStartMatch: (MatchSetup) -> Unit,
) {
    val strings = Localization.strings(language)
    var format by remember { mutableStateOf(MatchFormat.T20) }
    var poolFilter by remember { mutableStateOf("INTL") }
    val filteredTeams = remember(poolFilter) {
        when (poolFilter) {
            "INTL" -> CricketCatalog.internationalTeams
            "IPL" -> CricketCatalog.premierLeagueTeams.filter { it.leagueId == "league_ipl" }
            "SDPL" -> CricketCatalog.premierLeagueTeams.filter { it.leagueId == "league_sdpl" }
            else -> CricketCatalog.premierLeagueTeams
        }
    }
    var userTeam by remember { mutableStateOf(CricketCatalog.teamById("ind")) }
    var opponentTeam by remember { mutableStateOf(CricketCatalog.teamById("aus")) }
    var selectedStadium by remember { mutableStateOf(CricketCatalog.stadiumById(userTeam.homeStadiumId)) }
    var inspectingTeam by remember { mutableStateOf<Team?>(null) }

    Scaffold(
        containerColor = StadiumNightBg,
        topBar = {
            TopAppBar(
                title = { Text(strings.quickPlay) },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.minimumInteractiveComponentSize()) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = strings.backToHub)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = StadiumNightBg),
            )
        },
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            // Format selector
            item {
                Text(strings.selectFormat, style = MaterialTheme.typography.titleMedium, color = WillowGold)
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    MatchFormat.entries.forEach { fmt ->
                        FilterChip(
                            selected = format == fmt,
                            onClick = { format = fmt },
                            label = { Text(if (language == AppLanguage.HI) fmt.labelHi else fmt.labelEn) },
                            modifier = Modifier.testTag("format_chip_${fmt.name.lowercase()}"),
                        )
                    }
                }
            }

            // League / Pool filter
            item {
                Text(strings.selectTeams, style = MaterialTheme.typography.titleMedium, color = WillowGold)
                Spacer(Modifier.height(8.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    val pools = listOf(
                        "INTL" to if (language == AppLanguage.HI) "राष्ट्रीय टीमें" else "National Teams",
                        "IPL" to "IPL (India)",
                        "SDPL" to "Saudi Dunes (SDPL)",
                        "ALL_T20" to if (language == AppLanguage.HI) "सभी प्रीमियर लीग" else "All Global T20",
                    )
                    items(pools, key = { it.first }) { (key, label) ->
                        FilterChip(
                            selected = poolFilter == key,
                            onClick = {
                                poolFilter = key
                                val pool = when (key) {
                                    "INTL" -> CricketCatalog.internationalTeams
                                    "IPL" -> CricketCatalog.premierLeagueTeams.filter { it.leagueId == "league_ipl" }
                                    "SDPL" -> CricketCatalog.premierLeagueTeams.filter { it.leagueId == "league_sdpl" }
                                    else -> CricketCatalog.premierLeagueTeams
                                }
                                if (pool.size >= 2) {
                                    userTeam = pool[0]
                                    opponentTeam = pool[1]
                                    selectedStadium = CricketCatalog.stadiumById(userTeam.homeStadiumId)
                                }
                            },
                            label = { Text(label) },
                        )
                    }
                }
            }

            // Your Team Picker
            item {
                Text(strings.yourTeam, style = MaterialTheme.typography.labelLarge, color = OutfieldEmerald)
                Spacer(Modifier.height(6.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(filteredTeams, key = { "u_${it.id}" }) { team ->
                        TeamSelectCard(
                            team = team,
                            selected = userTeam.id == team.id,
                            onSelect = {
                                userTeam = team
                                if (opponentTeam.id == team.id) {
                                    opponentTeam = filteredTeams.firstOrNull { it.id != team.id } ?: opponentTeam
                                }
                                selectedStadium = CricketCatalog.stadiumById(team.homeStadiumId)
                            },
                            onInspect = { inspectingTeam = team },
                            inspectLabel = strings.inspectSquad,
                        )
                    }
                }
            }

            // Opponent Picker
            item {
                Text(strings.opponentTeam, style = MaterialTheme.typography.labelLarge, color = HawkeyeCyan)
                Spacer(Modifier.height(6.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(filteredTeams.filter { it.id != userTeam.id }, key = { "o_${it.id}" }) { team ->
                        TeamSelectCard(
                            team = team,
                            selected = opponentTeam.id == team.id,
                            onSelect = { opponentTeam = team },
                            onInspect = { inspectingTeam = team },
                            inspectLabel = strings.inspectSquad,
                        )
                    }
                }
            }

            // World Stadium Picker
            item {
                Text("${strings.selectStadium} (${CricketCatalog.stadiums.size})", style = MaterialTheme.typography.titleMedium, color = WillowGold)
                Spacer(Modifier.height(8.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(CricketCatalog.stadiums, key = { it.id }) { stadium ->
                        val isSelected = stadium.id == selectedStadium.id
                        Card(
                            colors = CardDefaults.cardColors(
                                containerColor = if (isSelected) OutfieldEmerald.copy(alpha = 0.22f) else BroadcastSlateElevated
                            ),
                            shape = MaterialTheme.shapes.medium,
                            modifier = Modifier
                                .width(200.dp)
                                .clickable { selectedStadium = stadium },
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Filled.Stadium, contentDescription = null, tint = if (isSelected) OutfieldEmerald else Color.Gray, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text(stadium.country, style = MaterialTheme.typography.labelSmall, color = OutfieldEmerald)
                                }
                                Spacer(Modifier.height(4.dp))
                                Text(stadium.name, style = MaterialTheme.typography.titleMedium, color = Color.White, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text("${stadium.city} • ${stadium.capacity / 1000}k", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text(
                                    text = if (language == AppLanguage.HI) stadium.pitchType.labelHi else stadium.pitchType.labelEn,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = WillowGold,
                                )
                            }
                        }
                    }
                }
            }

            // Start Match Button
            item {
                Spacer(Modifier.height(8.dp))
                Button(
                    onClick = {
                        onStartMatch(
                            MatchSetup(
                                format = format,
                                userTeam = userTeam,
                                opponentTeam = opponentTeam,
                                stadium = selectedStadium,
                                difficulty = difficulty,
                            )
                        )
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = OutfieldEmerald, contentColor = Color.Black),
                    shape = MaterialTheme.shapes.large,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                        .minimumInteractiveComponentSize()
                        .testTag("start_quick_play_button"),
                ) {
                    Icon(Icons.Filled.PlayArrow, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "${strings.startMatch}: ${userTeam.shortCode} vs ${opponentTeam.shortCode}",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }
        }
    }

    if (inspectingTeam != null) {
        ModalBottomSheet(
            onDismissRequest = { inspectingTeam = null },
            containerColor = BroadcastSlateElevated,
        ) {
            SquadStatsSheet(team = inspectingTeam!!, language = language)
        }
    }
}

@Composable
fun TeamSelectCard(
    team: Team,
    selected: Boolean,
    onSelect: () -> Unit,
    onInspect: () -> Unit,
    inspectLabel: String,
) {
    Card(
        colors = CardDefaults.cardColors(
            containerColor = if (selected) Color(team.primaryColorHex).copy(alpha = 0.28f) else BroadcastSlateElevated
        ),
        shape = MaterialTheme.shapes.medium,
        modifier = Modifier
            .width(175.dp)
            .clickable(onClick = onSelect),
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Surface(
                    color = Color(team.primaryColorHex),
                    shape = MaterialTheme.shapes.small,
                ) {
                    Text(
                        text = team.shortCode,
                        style = MaterialTheme.typography.labelLarge,
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                    )
                }
                Text(
                    text = "BAT ${team.battingOverall} | BWL ${team.bowlingOverall}",
                    style = MaterialTheme.typography.labelSmall,
                    color = WillowGold,
                )
            }
            Spacer(Modifier.height(8.dp))
            Text(team.name, style = MaterialTheme.typography.titleMedium, color = Color.White, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(team.country, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.height(8.dp))
            OutlinedButton(
                onClick = onInspect,
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Icon(Icons.Filled.Groups, contentDescription = null, modifier = Modifier.size(15.dp))
                Spacer(Modifier.width(6.dp))
                Text(inspectLabel, style = MaterialTheme.typography.labelSmall)
            }
        }
    }
}

@Composable
fun SquadStatsSheet(team: Team, language: AppLanguage) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
    ) {
        Text(
            text = "${team.name} (${team.shortCode})",
            style = MaterialTheme.typography.headlineMedium,
            color = WillowGold,
        )
        Text(
            text = "${team.country} • BAT ${team.battingOverall} / BWL ${team.bowlingOverall}",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(12.dp))
        LazyColumn(
            modifier = Modifier.height(420.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            items(team.squad, key = { it.id }) { p ->
                Surface(
                    color = StadiumNightBg.copy(alpha = 0.7f),
                    shape = MaterialTheme.shapes.medium,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(p.name, style = MaterialTheme.typography.titleMedium, color = Color.White)
                            val roleLabel = if (language == AppLanguage.HI) p.role.labelHi else p.role.labelEn
                            Text(
                                text = "$roleLabel • ${p.nationality}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Text(
                                text = "M ${p.matches} • R ${p.runs} (SR ${p.strikeRate.toInt()}) • W ${p.wickets}",
                                style = MaterialTheme.typography.labelSmall,
                                color = HawkeyeCyan,
                            )
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text("BAT ${p.battingRating}", style = MaterialTheme.typography.labelLarge, color = OutfieldEmerald)
                            Text("BWL ${p.bowlingRating}", style = MaterialTheme.typography.labelLarge, color = WillowGold)
                        }
                    }
                }
            }
        }
        Spacer(Modifier.height(16.dp))
    }
}
