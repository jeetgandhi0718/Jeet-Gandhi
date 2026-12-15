package com.example.ui

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.CricketCatalog
import com.example.firebase.CareerEventChoice
import com.example.firebase.CareerStoryEvent
import com.example.firebase.CricketRepository
import com.example.firebase.GeminiAiService
import com.example.match.MatchState
import com.example.model.AppLanguage
import com.example.model.BattingHand
import com.example.model.BowlingStyle
import com.example.model.CareerProfile
import com.example.model.Competition
import com.example.model.DifficultyLevel
import com.example.model.PlayerRole
import com.example.model.TournamentSave
import com.example.model.TrophyRecord
import com.example.model.UserPreferences
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

private const val TAG = "PavilionVM"
private const val STOP_TIMEOUT_MS = 5000L

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

sealed interface CareerAiUiState {
    data object Idle : CareerAiUiState
    data object Loading : CareerAiUiState
    data class Ready(val event: CareerStoryEvent) : CareerAiUiState
    data class Outcome(val note: String) : CareerAiUiState
    data class Error(val message: String) : CareerAiUiState
}

class PavilionViewModel(
    private val repository: CricketRepository,
    val aiService: GeminiAiService,
    val currentUserId: String,
) : ViewModel() {

    private fun <T> kotlinx.coroutines.flow.Flow<T>.toUiStateFlow(
        initialValue: UiState<T>,
        errorFallback: String,
    ): StateFlow<UiState<T>> =
        map<T, UiState<T>> { UiState.Success(it) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val rootError = firestoreError ?: error
                Log.w(TAG, errorFallback, rootError)
                emit(UiState.Error(rootError.message ?: errorFallback))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
                initialValue = initialValue,
            )

    val preferencesState: StateFlow<UiState<UserPreferences>> =
        repository.observePreferences(currentUserId)
            .toUiStateFlow(UiState.Loading, "Failed to observe preferences")

    val careersState: StateFlow<UiState<List<CareerProfile>>> =
        repository.observeCareers(currentUserId)
            .toUiStateFlow(UiState.Loading, "Failed to observe careers")

    val tournamentsState: StateFlow<UiState<List<TournamentSave>>> =
        repository.observeTournaments(currentUserId)
            .toUiStateFlow(UiState.Loading, "Failed to observe tournaments")

    val trophiesState: StateFlow<UiState<List<TrophyRecord>>> =
        repository.observeTrophies(currentUserId)
            .toUiStateFlow(UiState.Loading, "Failed to observe trophies")

    private val _careerAiState = MutableStateFlow<CareerAiUiState>(CareerAiUiState.Idle)
    val careerAiState: StateFlow<CareerAiUiState> = _careerAiState.asStateFlow()

    private val _actionError = MutableStateFlow<String?>(null)
    val actionError: StateFlow<String?> = _actionError.asStateFlow()

    fun clearActionError() {
        _actionError.value = null
    }

    fun updateSettings(language: AppLanguage, difficulty: DifficultyLevel, aiEnabled: Boolean) {
        viewModelScope.launch {
            repository.savePreferences(currentUserId, language, difficulty, aiEnabled)
                .onFailure { _actionError.value = it.localizedMessage ?: "Failed to save settings." }
        }
    }

    fun createCareer(
        playerName: String,
        nationality: String,
        nationalTeamId: String,
        role: PlayerRole,
        battingHand: BattingHand,
        bowlingStyle: BowlingStyle,
    ) {
        viewModelScope.launch {
            val baseBat = when (role) {
                PlayerRole.BATTER, PlayerRole.WICKET_KEEPER -> 68L
                PlayerRole.ALL_ROUNDER -> 63L
                PlayerRole.BOWLER -> 42L
            }
            val baseBowl = when (role) {
                PlayerRole.BOWLER -> 69L
                PlayerRole.ALL_ROUNDER -> 62L
                else -> 32L
            }
            val clubName = when (nationalTeamId) {
                "ind" -> "Mumbai XI Academy"
                "ksa" -> "Riyadh Falcons Academy"
                "aus" -> "Sydney Club Stars"
                "eng" -> "Surrey County XI"
                "pak" -> "Lahore Lions Club"
                else -> "$nationality Emerging XI"
            }
            val profile = CareerProfile(
                userId = currentUserId,
                playerName = playerName.trim(),
                nationality = nationality,
                role = role.name,
                battingHand = battingHand.name,
                bowlingStyle = bowlingStyle.name,
                currentClub = clubName,
                nationalTeamId = nationalTeamId,
                battingSkill = baseBat,
                bowlingSkill = baseBowl,
                contractLeague = "Club & Domestic Trials",
            )
            repository.createCareer(currentUserId, profile)
                .onFailure { _actionError.value = it.localizedMessage ?: "Could not create career." }
        }
    }

    fun upgradeCareerSkill(profile: CareerProfile, skillKey: String) {
        if (profile.xpPoints < 100L) {
            _actionError.value = "Need 100 XP to upgrade skill. Play matches or Training Nets!"
            return
        }
        val currentVal = when (skillKey) {
            "battingSkill" -> profile.battingSkill
            "bowlingSkill" -> profile.bowlingSkill
            "fieldingSkill" -> profile.fieldingSkill
            else -> profile.stamina
        }
        if (currentVal >= 99L) return
        viewModelScope.launch {
            repository.updateCareerStats(
                userId = currentUserId,
                careerId = profile.id,
                updates = mapOf(
                    skillKey to (currentVal + 2L).coerceAtMost(99L),
                    "xpPoints" to (profile.xpPoints - 100L).coerceAtLeast(0L),
                ),
            ).onFailure { _actionError.value = it.localizedMessage ?: "Failed to upgrade skill." }
        }
    }

    fun rewardNetsXp(profile: CareerProfile, xpEarned: Long) {
        viewModelScope.launch {
            repository.updateCareerStats(
                userId = currentUserId,
                careerId = profile.id,
                updates = mapOf(
                    "xpPoints" to (profile.xpPoints + xpEarned).coerceAtMost(1_000_000L),
                    "morale" to (profile.morale + 3L).coerceAtMost(100L),
                ),
            ).onFailure { _actionError.value = it.localizedMessage }
        }
    }

    fun triggerAiCareerEvent(profile: CareerProfile, language: AppLanguage) {
        viewModelScope.launch {
            _careerAiState.value = CareerAiUiState.Loading
            aiService.generateCareerEvent(profile, language)
                .onSuccess { _careerAiState.value = CareerAiUiState.Ready(it) }
                .onFailure { _careerAiState.value = CareerAiUiState.Error(it.localizedMessage ?: "AI career event unavailable.") }
        }
    }

    fun resolveAiCareerChoice(profile: CareerProfile, choice: CareerEventChoice) {
        viewModelScope.launch {
            val newBat = (profile.battingSkill + choice.battingDelta).coerceIn(1L, 99L)
            val newBowl = (profile.bowlingSkill + choice.bowlingDelta).coerceIn(1L, 99L)
            val newMorale = (profile.morale + choice.moraleDelta).coerceIn(0L, 100L)
            val newRep = (profile.reputation + choice.reputationDelta).coerceIn(0L, 100L)
            val newLeague = when {
                newRep >= 70L -> "International & IPL / SDPL Marquee"
                newRep >= 45L -> "Premier T20 Franchises (IPL / SDPL / BBL)"
                else -> profile.contractLeague
            }
            repository.updateCareerStats(
                userId = currentUserId,
                careerId = profile.id,
                updates = mapOf(
                    "battingSkill" to newBat,
                    "bowlingSkill" to newBowl,
                    "morale" to newMorale,
                    "reputation" to newRep,
                    "contractLeague" to newLeague,
                ),
            ).onSuccess {
                _careerAiState.value = CareerAiUiState.Outcome(choice.outcomeNote)
            }.onFailure {
                _careerAiState.value = CareerAiUiState.Error(it.localizedMessage ?: "Could not save career choice.")
            }
        }
    }

    fun dismissCareerAiEvent() {
        _careerAiState.value = CareerAiUiState.Idle
    }

    fun startTournament(competition: Competition, teamId: String, onCreated: (String) -> Unit = {}) {
        viewModelScope.launch {
            val save = TournamentSave(
                userId = currentUserId,
                competitionId = competition.id,
                title = competition.titleEn,
                category = competition.category.name,
                format = competition.format.name,
                selectedTeamId = teamId,
                currentRound = 1L,
                totalRounds = competition.totalRounds.toLong(),
                userWins = 0L,
                userLosses = 0L,
                userPoints = 0L,
                leaderTeamId = teamId,
                status = "ACTIVE",
            )
            repository.createTournament(currentUserId, save)
                .onSuccess { id -> onCreated(id) }
                .onFailure { _actionError.value = it.localizedMessage ?: "Could not start tournament." }
        }
    }

    fun recordMatchCompletion(
        matchState: MatchState,
        activeCareer: CareerProfile?,
        activeTournament: TournamentSave?,
    ) {
        viewModelScope.launch {
            val won = matchState.userWonMatch == true

            // 1. Update Career Profile if this was a Career match
            if (matchState.setup.careerProfileId != null && activeCareer != null) {
                val userInnings = matchState.completedInnings.filter { it.team.id == matchState.setup.userTeam.id }
                val matchRuns = userInnings.flatMap { it.batters }.firstOrNull()?.runs?.toLong() ?: 24L
                val matchWickets = matchState.completedInnings
                    .filter { it.team.id == matchState.setup.opponentTeam.id }
                    .flatMap { it.bowlers }.firstOrNull()?.wickets?.toLong() ?: 0L
                val xpGain = if (won) 180L else 95L
                val newMatches = activeCareer.matchesPlayed + 1L
                val newSeason = 1L + (newMatches / 6L)
                val newRep = (activeCareer.reputation + if (won) 6L else 2L).coerceAtMost(100L)
                val newClub = if (newRep >= 50L && activeCareer.contractLeague.contains("Club")) {
                    if (activeCareer.nationalTeamId == "ksa") "Riyadh Falcons" else "Mumbai Indians"
                } else activeCareer.currentClub

                repository.updateCareerStats(
                    userId = currentUserId,
                    careerId = activeCareer.id,
                    updates = mapOf(
                        "matchesPlayed" to newMatches,
                        "seasonYear" to newSeason.coerceAtMost(30L),
                        "age" to (19L + newSeason - 1L).coerceAtMost(45L),
                        "runsScored" to activeCareer.runsScored + matchRuns,
                        "wicketsTaken" to activeCareer.wicketsTaken + matchWickets,
                        "centuries" to activeCareer.centuries + if (matchRuns >= 100L) 1L else 0L,
                        "fiveWicketHauls" to activeCareer.fiveWicketHauls + if (matchWickets >= 5L) 1L else 0L,
                        "xpPoints" to activeCareer.xpPoints + xpGain,
                        "morale" to (activeCareer.morale + if (won) 6L else -3L).coerceIn(10L, 100L),
                        "reputation" to newRep,
                        "currentClub" to newClub,
                        "contractLeague" to if (newRep >= 70L) "International & Global T20" else if (newRep >= 45L) "Premier T20 League" else activeCareer.contractLeague,
                    ),
                )
            }

            // 2. Advance Tournament or Award Trophy
            if (activeTournament != null && activeTournament.status == "ACTIVE") {
                advanceTournamentRound(activeTournament, won)
            } else if (won && matchState.setup.competitionId != null && matchState.setup.competitionCategory != null) {
                val comp = CricketCatalog.competitionById(matchState.setup.competitionId)
                if (comp != null && comp.totalRounds <= 1) {
                    repository.awardTrophy(
                        currentUserId,
                        TrophyRecord(
                            userId = currentUserId,
                            competitionId = comp.id,
                            title = comp.titleEn,
                            category = comp.category.name,
                            format = comp.format.name,
                            wonWithTeam = matchState.setup.userTeam.name,
                            winCount = 1L,
                            lastWonYear = 2026L,
                        )
                    )
                }
            }
        }
    }

    fun advanceTournamentRound(tournament: TournamentSave, userWonRound: Boolean) {
        viewModelScope.launch {
            val nextWins = tournament.userWins + if (userWonRound) 1L else 0L
            val nextLosses = tournament.userLosses + if (!userWonRound) 1L else 0L
            val nextPoints = tournament.userPoints + if (userWonRound) 2L else 0L
            val isFinalCompleted = tournament.currentRound >= tournament.totalRounds
            val nextRound = if (isFinalCompleted) tournament.totalRounds else tournament.currentRound + 1L
            val comp = CricketCatalog.competitionById(tournament.competitionId)
            val rivalId = comp?.teamIds?.firstOrNull { it != tournament.selectedTeamId } ?: tournament.selectedTeamId
            val userWonTournament = isFinalCompleted && nextWins >= nextLosses

            val status = if (isFinalCompleted) "COMPLETED" else "ACTIVE"
            val championId = if (isFinalCompleted) {
                if (userWonTournament) tournament.selectedTeamId else rivalId
            } else null

            repository.updateTournament(
                userId = currentUserId,
                tournamentId = tournament.id,
                currentRound = nextRound,
                userWins = nextWins,
                userLosses = nextLosses,
                userPoints = nextPoints,
                leaderTeamId = if (nextWins >= nextLosses) tournament.selectedTeamId else rivalId,
                status = status,
                championTeamId = championId,
            ).onFailure {
                _actionError.value = it.localizedMessage ?: "Failed to update tournament."
            }

            if (userWonTournament && comp != null) {
                val teamName = CricketCatalog.teamById(tournament.selectedTeamId).name
                repository.awardTrophy(
                    currentUserId,
                    TrophyRecord(
                        userId = currentUserId,
                        competitionId = comp.id,
                        title = comp.titleEn,
                        category = comp.category.name,
                        format = comp.format.name,
                        wonWithTeam = teamName,
                        winCount = 1L,
                        lastWonYear = 2026L,
                    ),
                )
            }
        }
    }
}
