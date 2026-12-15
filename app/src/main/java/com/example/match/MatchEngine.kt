package com.example.match

import com.example.model.AppLanguage
import com.example.model.MatchFormat
import com.example.model.PlayerRole
import com.example.model.Team
import kotlin.math.abs
import kotlin.random.Random

object MatchEngine {

    fun createInitialInningsState(
        state: MatchState,
        battingTeam: Team,
        bowlingTeam: Team,
        userBatting: Boolean,
        inningsNumber: Int,
        targetRuns: Int?,
    ): MatchState {
        val batLines = battingTeam.squad.map { BatterInningsLine(player = it) }
        val bowlCandidates = bowlingTeam.squad
            .filter { it.role == PlayerRole.BOWLER || it.role == PlayerRole.ALL_ROUNDER || it.bowlingRating >= 60 }
            .ifEmpty { bowlingTeam.squad.takeLast(5) }
        val bowlLines = bowlCandidates.map { BowlerSpellLine(player = it) }

        return state.copy(
            phase = MatchPhase.LIVE,
            animPhase = DeliveryAnimPhase.READY,
            userBattingNow = userBatting,
            currentInningsNumber = inningsNumber,
            targetRuns = targetRuns,
            battingTeam = battingTeam,
            bowlingTeam = bowlingTeam,
            battingLines = batLines,
            bowlingLines = bowlLines,
            strikerIndex = 0,
            nonStrikerIndex = 1,
            nextBatterIndex = 2,
            currentBowlerIndex = 0,
            totalRuns = 0,
            wickets = 0,
            legalBalls = 0,
            overBadges = emptyList(),
            deliveryProgress = 0f,
            shotFlightProgress = 0f,
            lastBallOutcome = null,
        )
    }

    fun resolveUserBattingBall(
        state: MatchState,
        timingAccuracy01: Float, // 0.50f is exact sweet spot
        shotAngleDeg: Float,
        aggression: ShotAggression,
        language: AppLanguage,
    ): BallOutcome {
        val strikerRating = state.striker?.player?.battingRating ?: 78
        val bowlerRating = (state.currentBowler?.player?.bowlingRating ?: 78) + state.setup.difficulty.aiSkillBonus
        val pitch = state.setup.stadium.pitchType
        val outfield = state.setup.stadium.outfieldSpeed
        val windowScale = state.setup.difficulty.timingWindowScale

        val delta = abs(timingAccuracy01 - 0.50f) / windowScale
        val skillEdge = (strikerRating - bowlerRating) * 0.002f
        val pitchBonus = (1f - pitch.seam) * 0.04f + (outfield - 0.85f) * 0.1f

        val formatPower = when (state.setup.format) {
            MatchFormat.T20 -> 1.12f
            MatchFormat.ODI -> 1.0f
            MatchFormat.TEST -> 0.85f
        }

        val adjustedDelta = (delta - skillEdge).coerceAtLeast(0f)

        val (timingLabel, baseOutcome) = when {
            adjustedDelta <= 0.055f -> {
                val label = if (language == AppLanguage.HI) "परफेक्ट टाइमिंग!" else "PERFECT!"
                when (aggression) {
                    ShotAggression.LOFT -> label to if (Random.nextFloat() < 0.68f * formatPower) 6 else 4
                    ShotAggression.GROUND -> label to if (Random.nextFloat() < (0.72f + pitchBonus)) 4 else 2
                    ShotAggression.DEFEND -> label to if (Random.nextFloat() < 0.45f) 1 else 0
                }
            }
            adjustedDelta <= 0.14f -> {
                val label = if (language == AppLanguage.HI) "अच्छा संपर्क" else "GOOD"
                when (aggression) {
                    ShotAggression.LOFT -> label to if (Random.nextFloat() < 0.25f) 4 else if (Random.nextFloat() < 0.12f) -1 else 2
                    ShotAggression.GROUND -> label to listOf(1, 2, 2, 4, 1).random()
                    ShotAggression.DEFEND -> label to if (Random.nextFloat() < 0.35f) 1 else 0
                }
            }
            adjustedDelta <= 0.25f -> {
                val label = if (timingAccuracy01 < 0.5f) {
                    if (language == AppLanguage.HI) "जल्दी शॉट" else "EARLY"
                } else {
                    if (language == AppLanguage.HI) "देर से शॉट" else "LATE"
                }
                val wicketChance = when (aggression) {
                    ShotAggression.LOFT -> 0.34f
                    ShotAggression.GROUND -> 0.15f
                    ShotAggression.DEFEND -> 0.05f
                }
                if (Random.nextFloat() < wicketChance) label to -1
                else label to listOf(0, 1, 1, 0, 2).random()
            }
            else -> {
                val label = if (language == AppLanguage.HI) "चूक गए!" else "MISTIMED!"
                val wicketChance = when (aggression) {
                    ShotAggression.LOFT -> 0.58f
                    ShotAggression.GROUND -> 0.38f
                    ShotAggression.DEFEND -> 0.18f
                }
                if (Random.nextFloat() < wicketChance) label to -1 else label to 0
            }
        }

        if (baseOutcome == -1) {
            val reasons = if (language == AppLanguage.HI) {
                listOf("क्लीन बोल्ड!", "स्लिप में कैच!", "डीप बाउंड्री पर कैच!", "LBW आउट!")
            } else {
                listOf("Bowled!", "Caught behind!", "Caught in the deep!", "LBW!")
            }
            return BallOutcome(
                runs = 0,
                wicket = true,
                boundaryFour = false,
                six = false,
                extraWide = false,
                dismissalReason = reasons.random(),
                timingLabel = timingLabel,
                shotAngleDeg = shotAngleDeg,
            )
        }

        return BallOutcome(
            runs = baseOutcome,
            wicket = false,
            boundaryFour = baseOutcome == 4,
            six = baseOutcome == 6,
            extraWide = false,
            dismissalReason = "",
            timingLabel = timingLabel,
            shotAngleDeg = shotAngleDeg,
        )
    }

    fun resolveUserBowlingBall(
        state: MatchState,
        releaseAccuracy01: Float,
        deliveryType: DeliveryType,
        length: PitchLength,
        line: PitchLine,
        language: AppLanguage,
    ): BallOutcome {
        val bowlerRating = state.currentBowler?.player?.bowlingRating ?: 80
        val batterRating = (state.striker?.player?.battingRating ?: 80) + state.setup.difficulty.aiSkillBonus
        val pitch = state.setup.stadium.pitchType
        val delta = abs(releaseAccuracy01 - 0.50f) / state.setup.difficulty.timingWindowScale

        if (delta > 0.36f && Random.nextFloat() < 0.45f) {
            return BallOutcome(
                runs = 1,
                wicket = false,
                boundaryFour = false,
                six = false,
                extraWide = true,
                dismissalReason = "",
                timingLabel = if (language == AppLanguage.HI) "वाइड बॉल" else "WIDE",
                shotAngleDeg = 0f,
            )
        }

        val lengthBonus = when (length) {
            PitchLength.YORKER -> if (deliveryType == DeliveryType.FAST) 0.10f else 0.04f
            PitchLength.GOOD -> 0.09f
            PitchLength.FULL -> 0.05f
            PitchLength.SHORT -> if (pitch.bounce > 0.65f) 0.08f else 0.01f
        }
        val lineBonus = if (line == PitchLine.OFF_STUMP || line == PitchLine.MIDDLE) 0.06f else 0.01f
        val pitchHelp = if (deliveryType == DeliveryType.VARIATION) pitch.spin * 0.08f else pitch.seam * 0.08f
        val accuracyBonus = (0.18f - delta).coerceAtLeast(-0.10f)
        val ratingEdge = (bowlerRating - batterRating) * 0.002f

        val wicketScore = 0.06f + lengthBonus + lineBonus + pitchHelp + accuracyBonus + ratingEdge
        val roll = Random.nextFloat()

        return when {
            roll < wicketScore.coerceIn(0.04f, 0.34f) -> {
                val reasons = if (language == AppLanguage.HI) {
                    listOf("शानदार यॉर्कर — बोल्ड!", "किनारा लगा और कैच!", "LBW आउट!", "स्लिप में कैच!")
                } else {
                    listOf("Clean Bowled!", "Edged & Caught!", "Plumb LBW!", "Caught at Cover!")
                }
                BallOutcome(
                    runs = 0,
                    wicket = true,
                    boundaryFour = false,
                    six = false,
                    extraWide = false,
                    dismissalReason = reasons.random(),
                    timingLabel = if (language == AppLanguage.HI) "शानदार गेंद!" else "BRILLIANT BALL!",
                    shotAngleDeg = 120f,
                )
            }
            delta > 0.24f -> {
                val runs = listOf(4, 4, 6, 2).random()
                BallOutcome(
                    runs = runs,
                    wicket = false,
                    boundaryFour = runs == 4,
                    six = runs == 6,
                    extraWide = false,
                    dismissalReason = "",
                    timingLabel = if (language == AppLanguage.HI) "ढीली गेंद" else "LOOSE BALL",
                    shotAngleDeg = Random.nextInt(15, 345).toFloat(),
                )
            }
            else -> {
                val runs = when {
                    roll < 0.56f -> 0
                    roll < 0.80f -> 1
                    roll < 0.92f -> 2
                    else -> 4
                }
                BallOutcome(
                    runs = runs,
                    wicket = false,
                    boundaryFour = runs == 4,
                    six = false,
                    extraWide = false,
                    dismissalReason = "",
                    timingLabel = if (runs == 0) {
                        if (language == AppLanguage.HI) "डॉट बॉल" else "DOT BALL"
                    } else {
                        if (language == AppLanguage.HI) "अच्छी गेंद" else "GOOD LENGTH"
                    },
                    shotAngleDeg = Random.nextInt(25, 330).toFloat(),
                )
            }
        }
    }

    fun applyOutcome(state: MatchState, outcome: BallOutcome, language: AppLanguage): MatchState {
        if (state.phase != MatchPhase.LIVE) return state

        val updatedBats = state.battingLines.toMutableList()
        val updatedBowls = state.bowlingLines.toMutableList()

        val strikerIdx = state.strikerIndex
        val bowlerIdx = state.currentBowlerIndex
        val strikerLine = updatedBats.getOrNull(strikerIdx)
        val bowlerLine = updatedBowls.getOrNull(bowlerIdx)

        var newStrikerIdx = strikerIdx
        var newNonStrikerIdx = state.nonStrikerIndex
        var newNextBatterIdx = state.nextBatterIndex
        var newWickets = state.wickets
        val newLegalBalls = if (outcome.extraWide) state.legalBalls else state.legalBalls + 1
        val newTotalRuns = state.totalRuns + outcome.runs

        if (strikerLine != null && !outcome.extraWide) {
            updatedBats[strikerIdx] = strikerLine.copy(
                runs = strikerLine.runs + outcome.runs,
                balls = strikerLine.balls + 1,
                fours = strikerLine.fours + if (outcome.boundaryFour) 1 else 0,
                sixes = strikerLine.sixes + if (outcome.six) 1 else 0,
                outFlag = outcome.wicket,
                dismissalText = if (outcome.wicket) outcome.dismissalReason else "not out",
            )
        }

        if (bowlerLine != null) {
            updatedBowls[bowlerIdx] = bowlerLine.copy(
                ballsBowled = bowlerLine.ballsBowled + if (outcome.extraWide) 0 else 1,
                runsConceded = bowlerLine.runsConceded + outcome.runs,
                wickets = bowlerLine.wickets + if (outcome.wicket) 1 else 0,
            )
        }

        if (outcome.wicket) {
            newWickets += 1
            if (newWickets < 10 && newNextBatterIdx < updatedBats.size) {
                newStrikerIdx = newNextBatterIdx
                newNextBatterIdx += 1
            }
        } else if (!outcome.extraWide && outcome.runs % 2 == 1) {
            val tmp = newStrikerIdx
            newStrikerIdx = newNonStrikerIdx
            newNonStrikerIdx = tmp
        }

        val overCompleted = !outcome.extraWide && newLegalBalls > 0 && newLegalBalls % 6 == 0
        var newBowlerIdx = bowlerIdx
        val badgeText = when {
            outcome.extraWide -> "WD"
            outcome.wicket -> "W"
            else -> outcome.runs.toString()
        }
        val newOverBadges = if (overCompleted) emptyList() else (state.overBadges + badgeText).takeLast(7)

        if (overCompleted) {
            val tmp = newStrikerIdx
            newStrikerIdx = newNonStrikerIdx
            newNonStrikerIdx = tmp
            if (updatedBowls.size > 1) {
                newBowlerIdx = (bowlerIdx + 1) % updatedBowls.size
            }
        }

        val targetReached = state.targetRuns != null && newTotalRuns >= state.targetRuns
        val inningsEnded = newWickets >= 10 || newLegalBalls >= state.maxBalls || targetReached

        val ballLabel = if (outcome.extraWide) {
            "${state.legalBalls / 6}.${state.legalBalls % 6}"
        } else {
            "${(newLegalBalls - 1) / 6}.${((newLegalBalls - 1) % 6) + 1}"
        }
        val bowlerName = bowlerLine?.player?.name ?: "Bowler"
        val batterName = strikerLine?.player?.name ?: "Batter"
        val localComm = buildFallbackCommentary(
            overBall = ballLabel,
            batterName = batterName,
            bowlerName = bowlerName,
            outcome = outcome,
            language = language,
        )
        val entry = CommentaryEntry(
            id = System.nanoTime(),
            overBall = ballLabel,
            badge = badgeText,
            text = localComm,
            highlight = outcome.wicket || outcome.boundaryFour || outcome.six,
            aiGenerated = false,
        )

        val updatedState = state.copy(
            battingLines = updatedBats,
            bowlingLines = updatedBowls,
            strikerIndex = newStrikerIdx,
            nonStrikerIndex = newNonStrikerIdx,
            nextBatterIndex = newNextBatterIdx,
            currentBowlerIndex = newBowlerIdx,
            totalRuns = newTotalRuns,
            wickets = newWickets,
            legalBalls = newLegalBalls,
            overBadges = newOverBadges,
            lastBallOutcome = outcome,
            commentary = (listOf(entry) + state.commentary).take(40),
        )

        return if (inningsEnded) finalizeInnings(updatedState, language) else updatedState
    }

    private fun buildFallbackCommentary(
        overBall: String,
        batterName: String,
        bowlerName: String,
        outcome: BallOutcome,
        language: AppLanguage,
    ): String {
        if (language == AppLanguage.HI) {
            return when {
                outcome.wicket -> "$bowlerName की गेंद पर $batterName आउट! (${outcome.dismissalReason})"
                outcome.six -> "$batterName का गगनचुंबी छक्का! $bowlerName की गेंद बाउंड्री के पार 6 रन!"
                outcome.boundaryFour -> "$batterName का करारा चौका! शानदार टाइमिंग से 4 रन।"
                outcome.extraWide -> "$bowlerName की दिशाहीन गेंद, अंपायर का वाइड इशारा।"
                outcome.runs == 0 -> "$bowlerName की सटीक गेंद, $batterName कोई रन नहीं ले सके।"
                else -> "$batterName ने $bowlerName की गेंद पर ${outcome.runs} रन लिए।"
            }
        }
        return when {
            outcome.wicket -> "OUT! $bowlerName strikes — $batterName departs (${outcome.dismissalReason})."
            outcome.six -> "SIX! $batterName launches $bowlerName high over the ropes!"
            outcome.boundaryFour -> "FOUR! Crisp timing from $batterName racing across the turf."
            outcome.extraWide -> "Wide called down the channel by the umpire against $bowlerName."
            outcome.runs == 0 -> "Dot ball. $bowlerName keeps $batterName quiet on $overBall."
            else -> "$batterName works $bowlerName into the gap for ${outcome.runs}."
        }
    }

    fun finalizeInnings(state: MatchState, language: AppLanguage): MatchState {
        val summary = InningsSummary(
            team = state.battingTeam,
            runs = state.totalRuns,
            wickets = state.wickets,
            balls = state.legalBalls,
            batters = state.battingLines,
            bowlers = state.bowlingLines,
        )
        val allInnings = state.completedInnings + summary
        val totalInningsInMatch = state.setup.format.maxInningsPerSide * 2

        // For Test mode (2 innings per side) or limited overs (1 innings per side):
        // To keep mobile matches crisp, if it's the final innings OR target chased on final innings, complete match!
        val isFinalInnings = allInnings.size >= totalInningsInMatch ||
            (state.targetRuns != null && state.totalRuns >= state.targetRuns && allInnings.size >= 2)

        if (isFinalInnings) {
            val teamATotal = allInnings.filter { it.team.id == state.setup.userTeam.id }.sumOf { it.runs }
            val teamBTotal = allInnings.filter { it.team.id == state.setup.opponentTeam.id }.sumOf { it.runs }
            val userWon: Boolean? = when {
                teamATotal > teamBTotal -> true
                teamBTotal > teamATotal -> false
                else -> null
            }
            val headline = when {
                userWon == true -> {
                    val margin = teamATotal - teamBTotal
                    if (language == AppLanguage.HI) "${state.setup.userTeam.name} ने $margin रन से शानदार जीत दर्ज की!"
                    else "${state.setup.userTeam.name} win by $margin runs!"
                }
                userWon == false -> {
                    val margin = teamBTotal - teamATotal
                    if (language == AppLanguage.HI) "${state.setup.opponentTeam.name} ने $margin रन से मैच जीता।"
                    else "${state.setup.opponentTeam.name} win by $margin runs."
                }
                else -> if (language == AppLanguage.HI) "मैच टाई रहा!" else "Match Tied!"
            }
            return state.copy(
                phase = MatchPhase.COMPLETED,
                completedInnings = allInnings,
                resultHeadline = headline,
                userWonMatch = userWon,
            )
        }

        // Transition to next innings break
        return state.copy(
            phase = MatchPhase.INNINGS_BREAK,
            completedInnings = allInnings,
        )
    }

    fun startNextInnings(state: MatchState): MatchState {
        val nextNumber = state.completedInnings.size + 1
        val nextBattingTeam = state.bowlingTeam
        val nextBowlingTeam = state.battingTeam
        val nextUserBatting = nextBattingTeam.id == state.setup.userTeam.id

        val nextTarget: Int? = if (nextNumber == state.setup.format.maxInningsPerSide * 2) {
            val battingTeamPrev = state.completedInnings.filter { it.team.id == nextBattingTeam.id }.sumOf { it.runs }
            val bowlingTeamTotal = state.completedInnings.filter { it.team.id == nextBowlingTeam.id }.sumOf { it.runs }
            (bowlingTeamTotal - battingTeamPrev + 1).coerceAtLeast(1)
        } else null

        return createInitialInningsState(
            state = state,
            battingTeam = nextBattingTeam,
            bowlingTeam = nextBowlingTeam,
            userBatting = nextUserBatting,
            inningsNumber = nextNumber,
            targetRuns = nextTarget,
        )
    }

    fun simBalls(state: MatchState, ballsToSim: Int, language: AppLanguage): MatchState {
        var current = state
        var count = 0
        while (current.phase == MatchPhase.LIVE && count < ballsToSim) {
            val outcome = if (current.userBattingNow) {
                val timing = 0.50f + (Random.nextFloat() - 0.5f) * 0.28f
                resolveUserBattingBall(
                    state = current,
                    timingAccuracy01 = timing,
                    shotAngleDeg = Random.nextInt(15, 345).toFloat(),
                    aggression = listOf(ShotAggression.GROUND, ShotAggression.GROUND, ShotAggression.LOFT, ShotAggression.DEFEND).random(),
                    language = language,
                )
            } else {
                val release = 0.50f + (Random.nextFloat() - 0.5f) * 0.26f
                resolveUserBowlingBall(
                    state = current,
                    releaseAccuracy01 = release,
                    deliveryType = DeliveryType.entries.random(),
                    length = PitchLength.entries.random(),
                    line = PitchLine.entries.random(),
                    language = language,
                )
            }
            current = applyOutcome(current, outcome, language)
            count++
        }
        return current
    }

    fun simCurrentInnings(state: MatchState, language: AppLanguage): MatchState {
        var current = state
        while (current.phase == MatchPhase.LIVE) {
            current = simBalls(current, 6, language)
        }
        return current
    }

    fun simEntireMatch(state: MatchState, language: AppLanguage): MatchState {
        var current = state
        if (current.phase == MatchPhase.PRE_TOSS) {
            val userBats = Random.nextBoolean()
            current = createInitialInningsState(
                state = current,
                battingTeam = if (userBats) current.setup.userTeam else current.setup.opponentTeam,
                bowlingTeam = if (userBats) current.setup.opponentTeam else current.setup.userTeam,
                userBatting = userBats,
                inningsNumber = 1,
                targetRuns = null,
            )
        }
        var guard = 0
        while (current.phase != MatchPhase.COMPLETED && guard < 10) {
            if (current.phase == MatchPhase.INNINGS_BREAK) {
                current = startNextInnings(current)
            }
            current = simCurrentInnings(current, language)
            guard++
        }
        return current
    }
}
