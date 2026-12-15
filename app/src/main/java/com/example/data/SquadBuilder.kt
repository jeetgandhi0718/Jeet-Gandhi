package com.example.data

import com.example.model.BattingHand
import com.example.model.BowlingStyle
import com.example.model.Player
import com.example.model.PlayerRole

internal fun makePlayer(
    id: String,
    name: String,
    nationality: String,
    role: PlayerRole,
    batRating: Int,
    bowlRating: Int,
    hand: BattingHand = BattingHand.RIGHT,
    bowlStyle: BowlingStyle = when (role) {
        PlayerRole.BOWLER -> BowlingStyle.FAST
        PlayerRole.ALL_ROUNDER -> BowlingStyle.MEDIUM_PACE
        else -> BowlingStyle.OFF_SPIN
    },
    matches: Int = 95,
    runs: Int = (batRating * 42).coerceAtLeast(180),
    batAvg: Double = ((batRating - 38) * 1.05).coerceIn(11.5, 58.5),
    strikeRate: Double = ((batRating + 55) * 0.92).coerceIn(78.0, 168.0),
    wickets: Int = if (role == PlayerRole.BOWLER || role == PlayerRole.ALL_ROUNDER) (bowlRating * 2) else (bowlRating / 4),
    bowlAvg: Double = if (bowlRating >= 75) (42.0 - (bowlRating - 70) * 0.65).coerceIn(19.0, 38.0) else 41.5,
    economy: Double = if (bowlRating >= 75) (8.6 - (bowlRating - 75) * 0.11).coerceIn(5.4, 8.9) else 8.8,
): Player = Player(
    id = id,
    name = name,
    nationality = nationality,
    role = role,
    battingHand = hand,
    bowlingStyle = bowlStyle,
    battingRating = batRating,
    bowlingRating = bowlRating,
    fieldingRating = ((batRating + bowlRating) / 2 + 6).coerceIn(62, 95),
    matches = matches,
    runs = runs,
    batAvg = batAvg,
    strikeRate = strikeRate,
    wickets = wickets,
    bowlAvg = bowlAvg,
    economy = economy,
)
