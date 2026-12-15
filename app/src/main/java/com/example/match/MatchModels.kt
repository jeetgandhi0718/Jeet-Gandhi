package com.example.match

import com.example.model.CompetitionCategory
import com.example.model.DifficultyLevel
import com.example.model.MatchFormat
import com.example.model.Player
import com.example.model.Stadium
import com.example.model.Team

enum class ShotAggression { DEFEND, GROUND, LOFT }
enum class DeliveryType { FAST, SWING, VARIATION }
enum class PitchLength(val normalizedY: Float) { YORKER(0.84f), FULL(0.70f), GOOD(0.52f), SHORT(0.32f) }
enum class PitchLine(val normalizedX: Float) { OUTSIDE_OFF(-0.35f), OFF_STUMP(-0.15f), MIDDLE(0.0f), LEG_SIDE(0.22f) }

enum class MatchPhase { PRE_TOSS, LIVE, INNINGS_BREAK, COMPLETED }
enum class DeliveryAnimPhase { READY, BOWLER_RUNUP, BALL_APPROACH, SHOT_OUTCOME }

data class BatterInningsLine(
    val player: Player,
    val runs: Int = 0,
    val balls: Int = 0,
    val fours: Int = 0,
    val sixes: Int = 0,
    val outFlag: Boolean = false,
    val dismissalText: String = "not out",
) {
    val strikeRate: Double
        get() = if (balls == 0) 0.0 else (runs * 100.0) / balls
}

data class BowlerSpellLine(
    val player: Player,
    val ballsBowled: Int = 0,
    val runsConceded: Int = 0,
    val wickets: Int = 0,
) {
    val oversFormatted: String
        get() = "${ballsBowled / 6}.${ballsBowled % 6}"
    val economy: Double
        get() = if (ballsBowled == 0) 0.0 else (runsConceded * 6.0) / ballsBowled
}

data class CommentaryEntry(
    val id: Long,
    val overBall: String,
    val badge: String,
    val text: String,
    val highlight: Boolean = false,
    val aiGenerated: Boolean = false,
)

data class BallOutcome(
    val runs: Int,
    val wicket: Boolean,
    val boundaryFour: Boolean,
    val six: Boolean,
    val extraWide: Boolean,
    val dismissalReason: String,
    val timingLabel: String,
    val shotAngleDeg: Float,
)

data class MatchSetup(
    val format: MatchFormat,
    val userTeam: Team,
    val opponentTeam: Team,
    val stadium: Stadium,
    val difficulty: DifficultyLevel,
    val competitionId: String? = null,
    val competitionCategory: CompetitionCategory? = null,
    val competitionTitle: String? = null,
    val tournamentSaveId: String? = null,
    val careerProfileId: String? = null,
)

data class InningsSummary(
    val team: Team,
    val runs: Int,
    val wickets: Int,
    val balls: Int,
    val batters: List<BatterInningsLine>,
    val bowlers: List<BowlerSpellLine>,
) {
    val oversText: String get() = "${balls / 6}.${balls % 6}"
}

data class MatchState(
    val setup: MatchSetup,
    val phase: MatchPhase = MatchPhase.PRE_TOSS,
    val animPhase: DeliveryAnimPhase = DeliveryAnimPhase.READY,
    val tossWinnerIsUser: Boolean = false,
    val userBattingNow: Boolean = true,
    val currentInningsNumber: Int = 1,
    val targetRuns: Int? = null,
    val completedInnings: List<InningsSummary> = emptyList(),
    val battingTeam: Team = setup.userTeam,
    val bowlingTeam: Team = setup.opponentTeam,
    val battingLines: List<BatterInningsLine> = emptyList(),
    val bowlingLines: List<BowlerSpellLine> = emptyList(),
    val strikerIndex: Int = 0,
    val nonStrikerIndex: Int = 1,
    val nextBatterIndex: Int = 2,
    val currentBowlerIndex: Int = 0,
    val totalRuns: Int = 0,
    val wickets: Int = 0,
    val legalBalls: Int = 0,
    val maxBalls: Int = setup.format.oversPerInnings * 6,
    val overBadges: List<String> = emptyList(),
    val shotAggression: ShotAggression = ShotAggression.GROUND,
    val shotAngleDeg: Float = 45f,
    val deliveryType: DeliveryType = DeliveryType.FAST,
    val targetLength: PitchLength = PitchLength.GOOD,
    val targetLine: PitchLine = PitchLine.OFF_STUMP,
    val deliveryProgress: Float = 0f,
    val timingCursor: Float = 0.5f,
    val shotFlightProgress: Float = 0f,
    val lastBallOutcome: BallOutcome? = null,
    val pitchReportText: String = "",
    val pitchReportLoading: Boolean = false,
    val pitchReportError: String? = null,
    val commentary: List<CommentaryEntry> = emptyList(),
    val aiError: String? = null,
    val resultHeadline: String = "",
    val userWonMatch: Boolean? = null,
) {
    val oversText: String get() = "${legalBalls / 6}.${legalBalls % 6}"
    val currentRunRate: Double get() = if (legalBalls == 0) 0.0 else (totalRuns * 6.0) / legalBalls
    val requiredRunRate: Double?
        get() {
            val target = targetRuns ?: return null
            val remainingBalls = (maxBalls - legalBalls).coerceAtLeast(1)
            val needed = (target - totalRuns).coerceAtLeast(0)
            return (needed * 6.0) / remainingBalls
        }
    val striker: BatterInningsLine? get() = battingLines.getOrNull(strikerIndex)
    val nonStriker: BatterInningsLine? get() = battingLines.getOrNull(nonStrikerIndex)
    val currentBowler: BowlerSpellLine? get() = bowlingLines.getOrNull(currentBowlerIndex)
}
