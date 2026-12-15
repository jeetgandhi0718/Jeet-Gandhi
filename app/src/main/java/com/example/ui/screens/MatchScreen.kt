package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.FastForward
import androidx.compose.material.icons.filled.SportsCricket
import androidx.compose.material3.Badge
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.Localization
import com.example.match.CricketGroundCanvas
import com.example.match.DeliveryAnimPhase
import com.example.match.DeliveryType
import com.example.match.MatchPhase
import com.example.match.MatchState
import com.example.match.MatchViewModel
import com.example.match.ShotAggression
import com.example.model.AppLanguage
import com.example.ui.theme.BroadcastSlate
import com.example.ui.theme.BroadcastSlateElevated
import com.example.ui.theme.HawkeyeCyan
import com.example.ui.theme.OutfieldEmerald
import com.example.ui.theme.StadiumNightBg
import com.example.ui.theme.WicketRed
import com.example.ui.theme.WillowGold

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MatchScreen(
    viewModel: MatchViewModel,
    language: AppLanguage,
    onMatchCompleted: (MatchState) -> Unit,
    onExitMatch: () -> Unit,
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val strings = Localization.strings(language)
    var showScorecard by remember { mutableStateOf(false) }
    var recordedCompletion by remember { mutableStateOf(false) }

    LaunchedEffect(state.phase) {
        if (state.phase == MatchPhase.COMPLETED && !recordedCompletion) {
            recordedCompletion = true
            onMatchCompleted(state)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(StadiumNightBg)
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .navigationBarsPadding(),
    ) {
        // Top Broadcast Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(BroadcastSlate)
                .padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            IconButton(onClick = onExitMatch, modifier = Modifier.minimumInteractiveComponentSize()) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = strings.backToHub, tint = Color.White)
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
                Text(
                    text = state.setup.stadium.name,
                    style = MaterialTheme.typography.titleMedium,
                    color = WillowGold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = "${state.setup.format.name} • ${state.setup.userTeam.shortCode} vs ${state.setup.opponentTeam.shortCode}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            IconButton(
                onClick = { showScorecard = true },
                modifier = Modifier.minimumInteractiveComponentSize().testTag("open_scorecard_btn"),
            ) {
                Icon(Icons.Filled.Assessment, contentDescription = strings.scorecard, tint = HawkeyeCyan)
            }
        }

        when (state.phase) {
            MatchPhase.PRE_TOSS -> {
                PreTossView(
                    state = state,
                    language = language,
                    onCallToss = viewModel::callToss,
                    onChooseAfterToss = viewModel::chooseAfterToss,
                    onRetryPitch = viewModel::fetchAiPitchReport,
                )
            }
            MatchPhase.INNINGS_BREAK -> {
                InningsBreakView(
                    state = state,
                    language = language,
                    onContinue = viewModel::proceedToNextInnings,
                )
            }
            MatchPhase.COMPLETED -> {
                MatchCompletedView(
                    state = state,
                    language = language,
                    onShowScorecard = { showScorecard = true },
                    onExit = onExitMatch,
                )
            }
            MatchPhase.LIVE -> {
                // 2.5D Stadium Canvas + Outcome Banner
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                ) {
                    CricketGroundCanvas(
                        state = state,
                        onShotAngleSelected = viewModel::setShotAngle,
                        onBowlingTargetSelected = viewModel::setBowlingTarget,
                    )

                    val outcome = state.lastBallOutcome
                    androidx.compose.animation.AnimatedVisibility(
                        visible = state.animPhase == DeliveryAnimPhase.SHOT_OUTCOME && outcome != null,
                        modifier = Modifier.align(Alignment.Center),
                    ) {
                        if (outcome != null) {
                            Surface(
                                color = when {
                                    outcome.wicket -> WicketRed
                                    outcome.six -> WillowGold
                                    outcome.boundaryFour -> OutfieldEmerald
                                    else -> BroadcastSlateElevated
                                },
                                shape = MaterialTheme.shapes.large,
                                shadowElevation = 10.dp,
                            ) {
                                Column(
                                    modifier = Modifier.padding(horizontal = 24.dp, vertical = 12.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                ) {
                                    Text(
                                        text = when {
                                            outcome.wicket -> "WICKET!"
                                            outcome.six -> "SIX! +6"
                                            outcome.boundaryFour -> "FOUR! +4"
                                            outcome.extraWide -> "WIDE +1"
                                            else -> "${outcome.runs} RUN${if (outcome.runs == 1) "" else "S"}"
                                        },
                                        style = MaterialTheme.typography.displayMedium,
                                        color = if (outcome.wicket || outcome.runs <= 3) Color.White else Color.Black,
                                    )
                                    Text(
                                        text = outcome.timingLabel,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = if (outcome.wicket || outcome.runs <= 3) Color.White else Color.Black,
                                    )
                                }
                            }
                        }
                    }
                }

                // TV Broadcast Scorebug
                Surface(color = BroadcastSlate, modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Surface(color = Color(state.battingTeam.primaryColorHex), shape = MaterialTheme.shapes.small) {
                                    Text(
                                        text = state.battingTeam.shortCode,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = Color.White,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                    )
                                }
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = "${state.totalRuns}/${state.wickets}",
                                    style = MaterialTheme.typography.headlineLarge,
                                    color = Color.White,
                                )
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = "(${state.oversText} ov)",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = WillowGold,
                                )
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = "CRR ${"%.2f".format(state.currentRunRate)}",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = OutfieldEmerald,
                                )
                                val target = state.targetRuns
                                if (target != null) {
                                    Text(
                                        text = "Need ${(target - state.totalRuns).coerceAtLeast(0)} off ${(state.maxBalls - state.legalBalls).coerceAtLeast(0)}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = HawkeyeCyan,
                                    )
                                }
                            }
                        }

                        Spacer(Modifier.height(4.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            val striker = state.striker
                            val bowler = state.currentBowler
                            Text(
                                text = "${striker?.player?.name ?: "-"}* ${striker?.runs ?: 0}(${striker?.balls ?: 0})",
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color.White,
                            )
                            Text(
                                text = "${bowler?.player?.name ?: "-"} ${bowler?.wickets ?: 0}-${bowler?.runsConceded ?: 0} (${bowler?.oversFormatted ?: "0.0"})",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }

                        // Live Commentary Ticker
                        val latestComm = state.commentary.firstOrNull()
                        if (latestComm != null) {
                            Spacer(Modifier.height(4.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                if (latestComm.aiGenerated) {
                                    Icon(Icons.Filled.AutoAwesome, contentDescription = "AI", tint = WillowGold, modifier = Modifier.size(14.dp))
                                    Spacer(Modifier.width(4.dp))
                                }
                                Text(
                                    text = "${latestComm.overBall} • ${latestComm.text}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = if (latestComm.highlight) WillowGold else MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                    }
                }

                // Interactive Batting / Bowling Controls + Sim Bar
                Surface(color = BroadcastSlateElevated, modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(10.dp)) {
                        if (state.userBattingNow) {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                ShotAggression.entries.forEach { agg ->
                                    val label = when (agg) {
                                        ShotAggression.DEFEND -> strings.defenseShot
                                        ShotAggression.GROUND -> strings.groundedShot
                                        ShotAggression.LOFT -> strings.loftedShot
                                    }
                                    FilterChip(
                                        selected = state.shotAggression == agg,
                                        onClick = { viewModel.setShotAggression(agg) },
                                        label = { Text(label) },
                                        modifier = Modifier.weight(1f),
                                    )
                                }
                            }
                        } else {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                DeliveryType.entries.forEach { dt ->
                                    val label = when (dt) {
                                        DeliveryType.FAST -> strings.paceDelivery
                                        DeliveryType.SWING -> strings.swingDelivery
                                        DeliveryType.VARIATION -> strings.spinDelivery
                                    }
                                    FilterChip(
                                        selected = state.deliveryType == dt,
                                        onClick = { viewModel.setBowlingDelivery(dt) },
                                        label = { Text(label) },
                                        modifier = Modifier.weight(1f),
                                    )
                                }
                            }
                        }

                        Spacer(Modifier.height(6.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Button(
                                onClick = viewModel::onActionTap,
                                enabled = state.animPhase == DeliveryAnimPhase.READY || state.animPhase == DeliveryAnimPhase.BALL_APPROACH,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (state.animPhase == DeliveryAnimPhase.BALL_APPROACH) WillowGold else OutfieldEmerald,
                                    contentColor = Color.Black,
                                ),
                                modifier = Modifier
                                    .weight(1.6f)
                                    .height(50.dp)
                                    .minimumInteractiveComponentSize()
                                    .testTag("match_primary_action_btn"),
                            ) {
                                Icon(Icons.Filled.SportsCricket, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                val btnLabel = when {
                                    state.animPhase == DeliveryAnimPhase.BALL_APPROACH && state.userBattingNow -> strings.tapToHit
                                    state.animPhase == DeliveryAnimPhase.BALL_APPROACH && !state.userBattingNow -> strings.releaseBall
                                    state.userBattingNow -> if (language == AppLanguage.HI) "गेंद खेलें" else "FACE BALL"
                                    else -> if (language == AppLanguage.HI) "गेंद फेंकें" else "BOWL BALL"
                                }
                                Text(btnLabel, fontWeight = FontWeight.Bold)
                            }
                            OutlinedButton(
                                onClick = viewModel::simOver,
                                contentPadding = PaddingValues(horizontal = 8.dp),
                                modifier = Modifier.height(50.dp).minimumInteractiveComponentSize(),
                            ) {
                                Text(strings.simOver, style = MaterialTheme.typography.labelSmall)
                            }
                            OutlinedButton(
                                onClick = viewModel::simInnings,
                                contentPadding = PaddingValues(horizontal = 8.dp),
                                modifier = Modifier.height(50.dp).minimumInteractiveComponentSize(),
                            ) {
                                Text(strings.simInnings, style = MaterialTheme.typography.labelSmall)
                            }
                        }
                    }
                }
            }
        }
    }

    if (showScorecard) {
        ModalBottomSheet(
            onDismissRequest = { showScorecard = false },
            containerColor = BroadcastSlateElevated,
        ) {
            ScorecardSheet(state = state, language = language)
        }
    }
}

@Composable
private fun PreTossView(
    state: MatchState,
    language: AppLanguage,
    onCallToss: (Boolean) -> Unit,
    onChooseAfterToss: (Boolean) -> Unit,
    onRetryPitch: () -> Unit,
) {
    val strings = Localization.strings(language)
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Card(colors = CardDefaults.cardColors(containerColor = BroadcastSlateElevated), shape = MaterialTheme.shapes.large) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.AutoAwesome, contentDescription = null, tint = WillowGold, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(strings.aiPitchReport, style = MaterialTheme.typography.titleMedium, color = WillowGold)
                }
                Spacer(Modifier.height(8.dp))
                if (state.pitchReportLoading && state.pitchReportText.isBlank()) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        CircularProgressIndicator(modifier = Modifier.size(18.dp), color = OutfieldEmerald, strokeWidth = 2.dp)
                        Spacer(Modifier.width(10.dp))
                        Text(if (language == AppLanguage.HI) "पिच का विश्लेषण हो रहा है..." else "Analyzing pitch & overhead conditions...", color = Color.White)
                    }
                } else if (state.pitchReportError != null && state.pitchReportText.isBlank()) {
                    Text(state.pitchReportError, color = WicketRed)
                    Spacer(Modifier.height(8.dp))
                    OutlinedButton(onClick = onRetryPitch) { Text(strings.retry) }
                } else {
                    Text(
                        text = state.pitchReportText.ifBlank {
                            if (language == AppLanguage.HI) state.setup.stadium.pitchType.labelHi else state.setup.stadium.pitchType.labelEn
                        },
                        style = MaterialTheme.typography.bodyLarge,
                        color = Color.White,
                    )
                }
            }
        }

        Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), shape = MaterialTheme.shapes.large) {
            Column(modifier = Modifier.padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Text(strings.tossTitle, style = MaterialTheme.typography.headlineMedium, color = Color.White)
                Spacer(Modifier.height(14.dp))
                if (!state.tossWinnerIsUser) {
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                        Button(
                            onClick = { onCallToss(true) },
                            colors = ButtonDefaults.buttonColors(containerColor = OutfieldEmerald, contentColor = Color.Black),
                            modifier = Modifier.weight(1f).height(52.dp).minimumInteractiveComponentSize().testTag("toss_heads_btn"),
                        ) {
                            Text(strings.heads, fontWeight = FontWeight.Bold)
                        }
                        Button(
                            onClick = { onCallToss(false) },
                            colors = ButtonDefaults.buttonColors(containerColor = WillowGold, contentColor = Color.Black),
                            modifier = Modifier.weight(1f).height(52.dp).minimumInteractiveComponentSize().testTag("toss_tails_btn"),
                        ) {
                            Text(strings.tails, fontWeight = FontWeight.Bold)
                        }
                    }
                } else {
                    Text(
                        text = if (language == AppLanguage.HI) "आपने टॉस जीता! क्या चुनेंगे?" else "You won the toss! Elect to:",
                        style = MaterialTheme.typography.titleMedium,
                        color = OutfieldEmerald,
                    )
                    Spacer(Modifier.height(12.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                        Button(
                            onClick = { onChooseAfterToss(true) },
                            colors = ButtonDefaults.buttonColors(containerColor = OutfieldEmerald, contentColor = Color.Black),
                            modifier = Modifier.weight(1f).height(52.dp).minimumInteractiveComponentSize(),
                        ) {
                            Text(strings.batFirst, fontWeight = FontWeight.Bold)
                        }
                        Button(
                            onClick = { onChooseAfterToss(false) },
                            colors = ButtonDefaults.buttonColors(containerColor = HawkeyeCyan, contentColor = Color.Black),
                            modifier = Modifier.weight(1f).height(52.dp).minimumInteractiveComponentSize(),
                        ) {
                            Text(strings.bowlFirst, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun InningsBreakView(
    state: MatchState,
    language: AppLanguage,
    onContinue: () -> Unit,
) {
    val last = state.completedInnings.lastOrNull()
    Box(modifier = Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
        Card(colors = CardDefaults.cardColors(containerColor = BroadcastSlateElevated), shape = MaterialTheme.shapes.large) {
            Column(modifier = Modifier.padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = if (language == AppLanguage.HI) "पारी समाप्त" else "Innings Break",
                    style = MaterialTheme.typography.displayMedium,
                    color = WillowGold,
                )
                Spacer(Modifier.height(8.dp))
                if (last != null) {
                    Text(
                        text = "${last.team.name}: ${last.runs}/${last.wickets} (${last.oversText} ov)",
                        style = MaterialTheme.typography.titleLarge,
                        color = Color.White,
                    )
                }
                Spacer(Modifier.height(18.dp))
                Button(
                    onClick = onContinue,
                    colors = ButtonDefaults.buttonColors(containerColor = OutfieldEmerald, contentColor = Color.Black),
                    modifier = Modifier.fillMaxWidth().height(52.dp).minimumInteractiveComponentSize(),
                ) {
                    Text(if (language == AppLanguage.HI) "अगली पारी शुरू करें" else "Start Next Innings", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun MatchCompletedView(
    state: MatchState,
    language: AppLanguage,
    onShowScorecard: () -> Unit,
    onExit: () -> Unit,
) {
    val strings = Localization.strings(language)
    Box(modifier = Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
        Card(colors = CardDefaults.cardColors(containerColor = BroadcastSlateElevated), shape = MaterialTheme.shapes.large) {
            Column(modifier = Modifier.padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Text(strings.matchComplete, style = MaterialTheme.typography.labelLarge, color = OutfieldEmerald)
                Spacer(Modifier.height(6.dp))
                Text(state.resultHeadline, style = MaterialTheme.typography.headlineMedium, color = WillowGold, textAlign = TextAlign.Center)
                Spacer(Modifier.height(14.dp))
                state.completedInnings.forEach { inn ->
                    Text(
                        text = "${inn.team.shortCode}: ${inn.runs}/${inn.wickets} (${inn.oversText} ov)",
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White,
                    )
                }
                Spacer(Modifier.height(20.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    OutlinedButton(onClick = onShowScorecard, modifier = Modifier.weight(1f).minimumInteractiveComponentSize()) {
                        Text(strings.scorecard)
                    }
                    Button(
                        onClick = onExit,
                        colors = ButtonDefaults.buttonColors(containerColor = OutfieldEmerald, contentColor = Color.Black),
                        modifier = Modifier.weight(1f).minimumInteractiveComponentSize(),
                    ) {
                        Text(strings.backToHub, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
private fun ScorecardSheet(state: MatchState, language: AppLanguage) {
    val strings = Localization.strings(language)
    Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
        Text(strings.scorecard, style = MaterialTheme.typography.headlineMedium, color = WillowGold)
        Spacer(Modifier.height(10.dp))
        LazyColumn(modifier = Modifier.height(430.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            item {
                Text("${state.battingTeam.name} — ${strings.battingOrder}", style = MaterialTheme.typography.titleMedium, color = OutfieldEmerald)
            }
            items(state.battingLines.filter { it.balls > 0 || it.outFlag }, key = { "bat_${it.player.id}" }) { line ->
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(line.player.name, style = MaterialTheme.typography.bodyLarge, color = Color.White)
                        Text(line.dismissalText, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Text("${line.runs} (${line.balls})  4s:${line.fours} 6s:${line.sixes}", style = MaterialTheme.typography.bodyMedium, color = WillowGold)
                }
            }
            item {
                Spacer(Modifier.height(8.dp))
                Text("${state.bowlingTeam.name} — ${strings.bowlingFigures}", style = MaterialTheme.typography.titleMedium, color = HawkeyeCyan)
            }
            items(state.bowlingLines.filter { it.ballsBowled > 0 }, key = { "bwl_${it.player.id}" }) { line ->
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(line.player.name, style = MaterialTheme.typography.bodyLarge, color = Color.White)
                    Text("${line.oversFormatted}-${line.runsConceded}-${line.wickets} (Eco ${"%.1f".format(line.economy)})", style = MaterialTheme.typography.bodyMedium, color = HawkeyeCyan)
                }
            }
        }
        Spacer(Modifier.height(14.dp))
    }
}
