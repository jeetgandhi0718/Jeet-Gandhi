package com.example.match

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.firebase.GeminiAiService
import com.example.model.AppLanguage
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.random.Random

private const val TAG = "MatchViewModel"

class MatchViewModel(
    setup: MatchSetup,
    private val aiService: GeminiAiService,
    private var language: AppLanguage,
    private var aiEnabled: Boolean,
) : ViewModel() {

    private val _state = MutableStateFlow(MatchState(setup = setup))
    val state: StateFlow<MatchState> = _state.asStateFlow()

    private var deliveryJob: Job? = null
    private var pitchJob: Job? = null

    init {
        if (aiEnabled) {
            fetchAiPitchReport()
        }
    }

    fun updateLanguageAndAi(lang: AppLanguage, enabled: Boolean) {
        language = lang
        aiEnabled = enabled
    }

    fun fetchAiPitchReport() {
        pitchJob?.cancel()
        val s = _state.value.setup
        pitchJob = viewModelScope.launch {
            _state.update { it.copy(pitchReportLoading = true, pitchReportError = null) }
            try {
                aiService.streamPitchReport(
                    stadiumName = s.stadium.name,
                    city = s.stadium.city,
                    pitchLabel = if (language == AppLanguage.HI) s.stadium.pitchType.labelHi else s.stadium.pitchType.labelEn,
                    format = s.format.name,
                    battingTeam = s.userTeam.name,
                    bowlingTeam = s.opponentTeam.name,
                    language = language,
                ).collect { partial ->
                    _state.update {
                        it.copy(
                            pitchReportText = partial,
                            pitchReportLoading = false,
                        )
                    }
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Failed to stream AI pitch report", e)
                _state.update {
                    it.copy(
                        pitchReportLoading = false,
                        pitchReportError = e.localizedMessage ?: "AI pitch report unavailable.",
                    )
                }
            }
        }
    }

    fun callToss(userPickedHeads: Boolean) {
        val coinHeads = Random.nextBoolean()
        val userWonToss = coinHeads == userPickedHeads
        if (userWonToss) {
            _state.update { it.copy(tossWinnerIsUser = true) }
        } else {
            val aiBats = Random.nextBoolean()
            val battingTeam = if (aiBats) _state.value.setup.opponentTeam else _state.value.setup.userTeam
            val bowlingTeam = if (aiBats) _state.value.setup.userTeam else _state.value.setup.opponentTeam
            _state.update { current ->
                MatchEngine.createInitialInningsState(
                    state = current.copy(tossWinnerIsUser = false),
                    battingTeam = battingTeam,
                    bowlingTeam = bowlingTeam,
                    userBatting = !aiBats,
                    inningsNumber = 1,
                    targetRuns = null,
                )
            }
        }
    }

    fun chooseAfterToss(userBatsFirst: Boolean) {
        val battingTeam = if (userBatsFirst) _state.value.setup.userTeam else _state.value.setup.opponentTeam
        val bowlingTeam = if (userBatsFirst) _state.value.setup.opponentTeam else _state.value.setup.userTeam
        _state.update { current ->
            MatchEngine.createInitialInningsState(
                state = current,
                battingTeam = battingTeam,
                bowlingTeam = bowlingTeam,
                userBatting = userBatsFirst,
                inningsNumber = 1,
                targetRuns = null,
            )
        }
    }

    fun setShotAggression(aggression: ShotAggression) {
        _state.update { it.copy(shotAggression = aggression) }
    }

    fun setShotAngle(deg: Float) {
        _state.update { it.copy(shotAngleDeg = deg) }
    }

    fun setBowlingDelivery(type: DeliveryType) {
        _state.update { it.copy(deliveryType = type) }
    }

    fun setBowlingTarget(length: PitchLength, line: PitchLine) {
        _state.update { it.copy(targetLength = length, targetLine = line) }
    }

    fun startDelivery() {
        val current = _state.value
        if (current.phase != MatchPhase.LIVE || current.animPhase != DeliveryAnimPhase.READY) return

        deliveryJob?.cancel()
        deliveryJob = viewModelScope.launch {
            // Bowler run-up
            _state.update { it.copy(animPhase = DeliveryAnimPhase.BOWLER_RUNUP, deliveryProgress = 0f) }
            for (step in 1..10) {
                delay(24)
                _state.update { it.copy(deliveryProgress = step / 10f) }
            }

            // Ball approach (timing cursor sweeps from 0f to 1f across ~750ms)
            _state.update {
                it.copy(
                    animPhase = DeliveryAnimPhase.BALL_APPROACH,
                    deliveryProgress = 0f,
                    timingCursor = 0f,
                )
            }
            val totalTicks = 30
            for (tick in 1..totalTicks) {
                delay(25)
                val progress = tick / totalTicks.toFloat()
                _state.update {
                    it.copy(
                        deliveryProgress = progress,
                        timingCursor = progress,
                    )
                }
                if (_state.value.animPhase != DeliveryAnimPhase.BALL_APPROACH) return@launch
            }

            // User didn't tap in time -> late swing / auto resolve
            if (_state.value.animPhase == DeliveryAnimPhase.BALL_APPROACH) {
                if (_state.value.userBattingNow) {
                    resolveBallPlay(0.95f)
                } else {
                    resolveBallPlay(0.90f)
                }
            }
        }
    }

    fun onActionTap() {
        val current = _state.value
        when {
            current.phase != MatchPhase.LIVE -> Unit
            current.animPhase == DeliveryAnimPhase.READY -> startDelivery()
            current.animPhase == DeliveryAnimPhase.BALL_APPROACH -> {
                deliveryJob?.cancel()
                resolveBallPlay(current.timingCursor)
            }
        }
    }

    private fun resolveBallPlay(cursorValue: Float) {
        viewModelScope.launch {
            val current = _state.value
            val outcome = if (current.userBattingNow) {
                MatchEngine.resolveUserBattingBall(
                    state = current,
                    timingAccuracy01 = cursorValue,
                    shotAngleDeg = current.shotAngleDeg,
                    aggression = current.shotAggression,
                    language = language,
                )
            } else {
                MatchEngine.resolveUserBowlingBall(
                    state = current,
                    releaseAccuracy01 = cursorValue,
                    deliveryType = current.deliveryType,
                    length = current.targetLength,
                    line = current.targetLine,
                    language = language,
                )
            }

            val nextState = MatchEngine.applyOutcome(current, outcome, language)
            _state.value = nextState.copy(
                animPhase = DeliveryAnimPhase.SHOT_OUTCOME,
                shotFlightProgress = 0f,
            )

            for (step in 1..14) {
                delay(25)
                _state.update { it.copy(shotFlightProgress = step / 14f) }
            }
            delay(450)
            _state.update { it.copy(animPhase = DeliveryAnimPhase.READY) }

            // Trigger Gemini AI broadcast commentary on wickets, boundaries, or end of over
            val isHighlight = outcome.wicket || outcome.six || outcome.boundaryFour ||
                (nextState.legalBalls > 0 && nextState.legalBalls % 6 == 0)
            if (aiEnabled && isHighlight) {
                enhanceCommentaryWithAi(nextState, outcome)
            }
        }
    }

    private fun enhanceCommentaryWithAi(matchState: MatchState, outcome: BallOutcome) {
        val topEntry = matchState.commentary.firstOrNull() ?: return
        val batterName = matchState.striker?.player?.name ?: "Batter"
        val bowlerName = matchState.currentBowler?.player?.name ?: "Bowler"
        val summary = "${matchState.battingTeam.shortCode} ${matchState.totalRuns}/${matchState.wickets} (${matchState.oversText} ov) vs ${matchState.bowlingTeam.shortCode}. " +
            "Striker: $batterName, Bowler: $bowlerName, Outcome: ${outcome.runs} runs, wicket=${outcome.wicket} (${outcome.dismissalReason}), timing=${outcome.timingLabel}."
        viewModelScope.launch {
            val result = aiService.generateCommentaryLine(summary, language)
            result.onSuccess { aiLine ->
                _state.update { current ->
                    val updatedList = current.commentary.map { entry ->
                        if (entry.id == topEntry.id) entry.copy(text = aiLine, aiGenerated = true) else entry
                    }
                    current.copy(commentary = updatedList, aiError = null)
                }
            }.onFailure { err ->
                _state.update { it.copy(aiError = err.localizedMessage ?: "AI commentary failed.") }
            }
        }
    }

    fun simOver() {
        deliveryJob?.cancel()
        _state.update { current ->
            if (current.phase != MatchPhase.LIVE) current
            else {
                val ballsLeftInOver = (6 - (current.legalBalls % 6)).let { if (it == 0) 6 else it }
                MatchEngine.simBalls(current, ballsLeftInOver, language).copy(animPhase = DeliveryAnimPhase.READY)
            }
        }
    }

    fun simInnings() {
        deliveryJob?.cancel()
        _state.update { current ->
            if (current.phase != MatchPhase.LIVE) current
            else MatchEngine.simCurrentInnings(current, language).copy(animPhase = DeliveryAnimPhase.READY)
        }
    }

    fun simFullMatch() {
        deliveryJob?.cancel()
        _state.update { current ->
            MatchEngine.simEntireMatch(current, language).copy(animPhase = DeliveryAnimPhase.READY)
        }
    }

    fun proceedToNextInnings() {
        _state.update { current ->
            if (current.phase == MatchPhase.INNINGS_BREAK) MatchEngine.startNextInnings(current)
            else current
        }
    }

    override fun onCleared() {
        super.onCleared()
        deliveryJob?.cancel()
        pitchJob?.cancel()
    }
}
