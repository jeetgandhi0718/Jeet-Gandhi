package com.example.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

@Keep
@IgnoreExtraProperties
data class CareerProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val playerName: String = "",
    val nationality: String = "India",
    val role: String = PlayerRole.ALL_ROUNDER.name,
    val battingHand: String = BattingHand.RIGHT.name,
    val bowlingStyle: String = BowlingStyle.MEDIUM_PACE.name,
    val currentClub: String = "",
    val nationalTeamId: String = "ind",
    val seasonYear: Long = 1L,
    val age: Long = 19L,
    val battingSkill: Long = 62L,
    val bowlingSkill: Long = 58L,
    val fieldingSkill: Long = 65L,
    val stamina: Long = 70L,
    val xpPoints: Long = 150L,
    val matchesPlayed: Long = 0L,
    val runsScored: Long = 0L,
    val wicketsTaken: Long = 0L,
    val centuries: Long = 0L,
    val fiveWicketHauls: Long = 0L,
    val morale: Long = 78L,
    val reputation: Long = 25L,
    val contractLeague: String = "Club Circuit",
    val status: String = "ACTIVE",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
) {
    fun toCreateMap(uid: String): Map<String, Any> = mapOf(
        "userId" to uid,
        "playerName" to playerName.trim().take(40),
        "nationality" to nationality.trim().take(40),
        "role" to role,
        "battingHand" to battingHand,
        "bowlingStyle" to bowlingStyle,
        "currentClub" to currentClub.trim().take(60),
        "nationalTeamId" to nationalTeamId,
        "seasonYear" to seasonYear.coerceIn(1L, 30L),
        "age" to age.coerceIn(16L, 45L),
        "battingSkill" to battingSkill.coerceIn(1L, 99L),
        "bowlingSkill" to bowlingSkill.coerceIn(1L, 99L),
        "fieldingSkill" to fieldingSkill.coerceIn(1L, 99L),
        "stamina" to stamina.coerceIn(1L, 99L),
        "xpPoints" to xpPoints.coerceIn(0L, 1_000_000L),
        "matchesPlayed" to matchesPlayed.coerceIn(0L, 2000L),
        "runsScored" to runsScored.coerceIn(0L, 200_000L),
        "wicketsTaken" to wicketsTaken.coerceIn(0L, 10_000L),
        "centuries" to centuries.coerceIn(0L, 500L),
        "fiveWicketHauls" to fiveWicketHauls.coerceIn(0L, 500L),
        "morale" to morale.coerceIn(0L, 100L),
        "reputation" to reputation.coerceIn(0L, 100L),
        "contractLeague" to contractLeague.trim().take(60),
        "status" to status,
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp(),
    )
}

@Keep
@IgnoreExtraProperties
data class TournamentSave(
    @DocumentId val id: String = "",
    val userId: String = "",
    val competitionId: String = "",
    val title: String = "",
    val category: String = CompetitionCategory.ICC_TROPHY.name,
    val format: String = MatchFormat.T20.name,
    val selectedTeamId: String = "ind",
    val currentRound: Long = 1L,
    val totalRounds: Long = 5L,
    val userWins: Long = 0L,
    val userLosses: Long = 0L,
    val userPoints: Long = 0L,
    val leaderTeamId: String = "ind",
    val status: String = "ACTIVE",
    val championTeamId: String? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
) {
    fun toCreateMap(uid: String): Map<String, Any> = buildMap {
        put("userId", uid)
        put("competitionId", competitionId.take(60))
        put("title", title.take(80))
        put("category", category)
        put("format", format)
        put("selectedTeamId", selectedTeamId.take(40))
        put("currentRound", currentRound.coerceIn(0L, 50L))
        put("totalRounds", totalRounds.coerceIn(1L, 50L))
        put("userWins", userWins.coerceIn(0L, 50L))
        put("userLosses", userLosses.coerceIn(0L, 50L))
        put("userPoints", userPoints.coerceIn(0L, 100L))
        put("leaderTeamId", leaderTeamId.take(40))
        put("status", status)
        if (!championTeamId.isNullOrBlank()) {
            put("championTeamId", championTeamId.take(40))
        }
        put("createdAt", FieldValue.serverTimestamp())
        put("updatedAt", FieldValue.serverTimestamp())
    }
}

@Keep
@IgnoreExtraProperties
data class TrophyRecord(
    @DocumentId val id: String = "",
    val userId: String = "",
    val competitionId: String = "",
    val title: String = "",
    val category: String = CompetitionCategory.ICC_TROPHY.name,
    val format: String = MatchFormat.T20.name,
    val wonWithTeam: String = "",
    val winCount: Long = 1L,
    val lastWonYear: Long = 2026L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
) {
    fun toCreateMap(uid: String): Map<String, Any> = mapOf(
        "userId" to uid,
        "competitionId" to competitionId.take(60),
        "title" to title.take(80),
        "category" to category)
        .plus(
            mapOf(
                "format" to format,
                "wonWithTeam" to wonWithTeam.take(60),
                "winCount" to winCount.coerceIn(1L, 999L),
                "lastWonYear" to lastWonYear.coerceIn(2024L, 2100L),
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp(),
            )
        )
}

@Keep
@IgnoreExtraProperties
data class UserPreferences(
    @DocumentId val id: String = "",
    val userId: String = "",
    val language: String = AppLanguage.EN.code,
    val difficulty: String = DifficultyLevel.PRO.name,
    val aiCommentaryEnabled: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
) {
    fun toCreateMap(uid: String): Map<String, Any> = mapOf(
        "userId" to uid,
        "language" to language,
        "difficulty" to difficulty,
        "aiCommentaryEnabled" to aiCommentaryEnabled,
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp(),
    )
}
