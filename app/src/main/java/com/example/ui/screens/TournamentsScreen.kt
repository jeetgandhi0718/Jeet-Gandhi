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
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.FastForward
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Badge
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.unit.dp
import com.example.data.CricketCatalog
import com.example.data.Localization
import com.example.match.MatchSetup
import com.example.model.AppLanguage
import com.example.model.Competition
import com.example.model.CompetitionCategory
import com.example.model.DifficultyLevel
import com.example.model.Team
import com.example.model.TournamentSave
import com.example.ui.UiState
import com.example.ui.theme.BroadcastSlateElevated
import com.example.ui.theme.HawkeyeCyan
import com.example.ui.theme.OutfieldEmerald
import com.example.ui.theme.StadiumNightBg
import com.example.ui.theme.WillowGold
import kotlin.random.Random

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TournamentsScreen(
    language: AppLanguage,
    difficulty: DifficultyLevel,
    initialCategory: CompetitionCategory?,
    tournamentsState: UiState<List<TournamentSave>>,
    onStartCampaign: (Competition, String) -> Unit,
    onPlayTournamentMatch: (MatchSetup, TournamentSave) -> Unit,
    onSimTournamentRound: (TournamentSave, Boolean) -> Unit,
) {
    val strings = Localization.strings(language)
    var selectedCategory by remember(initialCategory) {
        mutableStateOf(initialCategory ?: CompetitionCategory.ICC_TROPHY)
    }
    var pickingComp by remember { mutableStateOf<Competition?>(null) }
    var inspectingTeam by remember { mutableStateOf<Team?>(null) }

    val competitions = remember(selectedCategory) {
        CricketCatalog.competitionsByCategory(selectedCategory)
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(StadiumNightBg),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            Text(strings.navLeagues, style = MaterialTheme.typography.displayMedium, color = WillowGold)
            Spacer(Modifier.height(8.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(CompetitionCategory.entries, key = { it.name }) { cat ->
                    FilterChip(
                        selected = selectedCategory == cat,
                        onClick = { selectedCategory = cat },
                        label = { Text(if (language == AppLanguage.HI) cat.labelHi else cat.labelEn) },
                        modifier = Modifier.testTag("comp_tab_${cat.name.lowercase()}"),
                    )
                }
            }
        }

        // Active Campaigns section
        when (tournamentsState) {
            is UiState.Loading -> {
                item {
                    Box(modifier = Modifier.fillMaxWidth().padding(16.dp), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = OutfieldEmerald)
                    }
                }
            }
            is UiState.Error -> {
                item {
                    Surface(color = MaterialTheme.colorScheme.errorContainer, shape = MaterialTheme.shapes.medium) {
                        Text(tournamentsState.message, color = MaterialTheme.colorScheme.onErrorContainer, modifier = Modifier.padding(12.dp))
                    }
                }
            }
            is UiState.Success -> {
                val active = tournamentsState.data.filter { it.status == "ACTIVE" }
                if (active.isNotEmpty()) {
                    item {
                        Text(strings.activeCampaigns, style = MaterialTheme.typography.titleMedium, color = OutfieldEmerald)
                    }
                    items(active, key = { "act_${it.id}" }) { save ->
                        val comp = CricketCatalog.competitionById(save.competitionId)
                        val userTeam = CricketCatalog.teamById(save.selectedTeamId)
                        val rivalId = comp?.teamIds?.filter { it != userTeam.id }?.randomOrNull() ?: "aus"
                        val opponent = CricketCatalog.teamById(rivalId)
                        val stadium = CricketCatalog.stadiumById(comp?.defaultStadiumId ?: userTeam.homeStadiumId)
                        Card(
                            colors = CardDefaults.cardColors(containerColor = BroadcastSlateElevated),
                            shape = MaterialTheme.shapes.large,
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                ) {
                                    Text(
                                        text = if (language == AppLanguage.HI && comp != null) comp.titleHi else save.title,
                                        style = MaterialTheme.typography.titleLarge,
                                        color = Color.White,
                                        modifier = Modifier.weight(1f),
                                    )
                                    Badge(containerColor = OutfieldEmerald, contentColor = Color.Black) {
                                        Text("${save.format} • R${save.currentRound}/${save.totalRounds}", modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp))
                                    }
                                }
                                Spacer(Modifier.height(6.dp))
                                Text(
                                    text = "${userTeam.name} • W ${save.userWins} / L ${save.userLosses} (${save.userPoints} pts)",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = HawkeyeCyan,
                                )
                                Spacer(Modifier.height(8.dp))
                                LinearProgressIndicator(
                                    progress = { (save.currentRound.toFloat() / save.totalRounds.coerceAtLeast(1L)).coerceIn(0f, 1f) },
                                    modifier = Modifier.fillMaxWidth().height(6.dp),
                                    color = WillowGold,
                                )
                                Spacer(Modifier.height(12.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    Button(
                                        onClick = {
                                            onPlayTournamentMatch(
                                                MatchSetup(
                                                    format = comp?.format ?: com.example.model.MatchFormat.T20,
                                                    userTeam = userTeam,
                                                    opponentTeam = opponent,
                                                    stadium = stadium,
                                                    difficulty = difficulty,
                                                    competitionId = save.competitionId,
                                                    competitionCategory = comp?.category,
                                                    competitionTitle = save.title,
                                                    tournamentSaveId = save.id,
                                                ),
                                                save,
                                            )
                                        },
                                        colors = ButtonDefaults.buttonColors(containerColor = OutfieldEmerald, contentColor = Color.Black),
                                        modifier = Modifier.weight(1f).minimumInteractiveComponentSize(),
                                    ) {
                                        Icon(Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text(strings.playFixture, style = MaterialTheme.typography.labelLarge)
                                    }
                                    OutlinedButton(
                                        onClick = {
                                            val ratingEdge = (userTeam.battingOverall - opponent.battingOverall) * 0.015f
                                            val won = Random.nextFloat() < (0.55f + ratingEdge).coerceIn(0.25f, 0.85f)
                                            onSimTournamentRound(save, won)
                                        },
                                        modifier = Modifier.minimumInteractiveComponentSize(),
                                    ) {
                                        Icon(Icons.Filled.FastForward, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text(strings.simFixture, style = MaterialTheme.typography.labelLarge)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // All Competitions in Category
        items(competitions, key = { it.id }) { comp ->
            val compTeams = CricketCatalog.teamsForCompetition(comp)
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = MaterialTheme.shapes.large,
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            Icon(Icons.Filled.EmojiEvents, contentDescription = null, tint = WillowGold, modifier = Modifier.size(22.dp))
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = if (language == AppLanguage.HI) comp.titleHi else comp.titleEn,
                                style = MaterialTheme.typography.titleLarge,
                                color = Color.White,
                            )
                        }
                        Badge(containerColor = WillowGold.copy(alpha = 0.2f), contentColor = WillowGold) {
                            Text(comp.format.name, modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp))
                        }
                    }
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = if (language == AppLanguage.HI) comp.subtitleHi else comp.subtitleEn,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(Modifier.height(10.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(compTeams, key = { "${comp.id}_${it.id}" }) { tm ->
                            Surface(
                                color = Color(tm.primaryColorHex).copy(alpha = 0.25f),
                                shape = MaterialTheme.shapes.small,
                                modifier = Modifier.clickable { inspectingTeam = tm },
                            ) {
                                Text(
                                    text = tm.shortCode,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = Color.White,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                )
                            }
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                    Button(
                        onClick = { pickingComp = comp },
                        colors = ButtonDefaults.buttonColors(containerColor = OutfieldEmerald, contentColor = Color.Black),
                        modifier = Modifier
                            .fillMaxWidth()
                            .minimumInteractiveComponentSize()
                            .testTag("start_comp_${comp.id}"),
                    ) {
                        Text(strings.startTournament, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }

    if (pickingComp != null) {
        val comp = pickingComp!!
        val compTeams = CricketCatalog.teamsForCompetition(comp)
        ModalBottomSheet(
            onDismissRequest = { pickingComp = null },
            containerColor = BroadcastSlateElevated,
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = if (language == AppLanguage.HI) comp.titleHi else comp.titleEn,
                    style = MaterialTheme.typography.headlineMedium,
                    color = WillowGold,
                )
                Spacer(Modifier.height(10.dp))
                LazyColumn(
                    modifier = Modifier.height(340.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    items(compTeams, key = { "pick_${it.id}" }) { tm ->
                        Surface(
                            color = StadiumNightBg,
                            shape = MaterialTheme.shapes.medium,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    onStartCampaign(comp, tm.id)
                                    pickingComp = null
                                },
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Column {
                                    Text(tm.name, style = MaterialTheme.typography.titleMedium, color = Color.White)
                                    Text("${tm.country} • BAT ${tm.battingOverall} | BWL ${tm.bowlingOverall}", style = MaterialTheme.typography.bodyMedium, color = HawkeyeCyan)
                                }
                                Text(tm.shortCode, style = MaterialTheme.typography.titleMedium, color = WillowGold)
                            }
                        }
                    }
                }
                Spacer(Modifier.height(16.dp))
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
