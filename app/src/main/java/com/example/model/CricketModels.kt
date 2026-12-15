package com.example.model

enum class MatchFormat(val oversPerInnings: Int, val maxInningsPerSide: Int, val labelEn: String, val labelHi: String) {
    T20(20, 1, "T20", "टी20"),
    ODI(50, 1, "ODI", "वनडे"),
    TEST(90, 2, "Test", "टेस्ट"),
}

enum class PlayerRole(val shortCode: String, val labelEn: String, val labelHi: String) {
    BATTER("BAT", "Batter", "बल्लेबाज़"),
    BOWLER("BOWL", "Bowler", "गेंदबाज़"),
    ALL_ROUNDER("AR", "All-Rounder", "ऑलराउंडर"),
    WICKET_KEEPER("WK", "Wicket-Keeper", "विकेटकीपर"),
}

enum class BattingHand(val labelEn: String, val labelHi: String) {
    RIGHT("Right-Hand", "दाएँ हाथ"),
    LEFT("Left-Hand", "बाएँ हाथ"),
}

enum class BowlingStyle(val labelEn: String, val labelHi: String, val isSpin: Boolean) {
    FAST("Express Pace", "तेज़ गेंदबाज़", false),
    MEDIUM_PACE("Medium Seam", "मध्यम गति सीम", false),
    OFF_SPIN("Off Spin", "ऑफ स्पिन", true),
    LEG_SPIN("Leg Spin", "लेग स्पिन", true),
}

enum class PitchType(val labelEn: String, val labelHi: String, val bounce: Float, val spin: Float, val seam: Float) {
    FLAT_BATTING("Flat Batting Deck", "बल्लेबाज़ी पिच", 0.55f, 0.35f, 0.35f),
    GREEN_SEAMER("Green Seamer", "ग्रीन सीम पिच", 0.75f, 0.25f, 0.85f),
    DUSTY_TURNER("Dusty Turner", "स्पिन मददगार पिच", 0.45f, 0.88f, 0.35f),
    BALANCED("Sporting Balanced", "संतुलित स्पोर्टिंग पिच", 0.65f, 0.55f, 0.60f),
}

enum class CompetitionCategory(val labelEn: String, val labelHi: String) {
    ICC_TROPHY("ICC Trophies", "आईसीसी ट्रॉफियां"),
    TEST_TROPHY("Test Trophies", "टेस्ट ट्रॉफियां"),
    PREMIER_LEAGUE("Premier Leagues", "प्रीमियर लीग"),
    T20I_SERIES("T20I Series", "टी20I सीरीज़"),
}

enum class AppLanguage(val code: String, val displayName: String) {
    EN("EN", "English"),
    HI("HI", "हिंदी"),
}

enum class DifficultyLevel(val labelEn: String, val labelHi: String, val timingWindowScale: Float, val aiSkillBonus: Int) {
    ROOKIE("Rookie", "रूकी (आसान)", 1.30f, -6),
    PRO("Pro", "प्रो (मध्यम)", 1.00f, 0),
    LEGEND("Legend", "लेजेंड (कठिन)", 0.78f, 7),
}

data class Player(
    val id: String,
    val name: String,
    val nationality: String,
    val role: PlayerRole,
    val battingHand: BattingHand,
    val bowlingStyle: BowlingStyle,
    val battingRating: Int,
    val bowlingRating: Int,
    val fieldingRating: Int,
    val matches: Int,
    val runs: Int,
    val batAvg: Double,
    val strikeRate: Double,
    val wickets: Int,
    val bowlAvg: Double,
    val economy: Double,
)

data class Team(
    val id: String,
    val name: String,
    val shortCode: String,
    val country: String,
    val leagueId: String,
    val primaryColorHex: Long,
    val secondaryColorHex: Long,
    val homeStadiumId: String,
    val squad: List<Player>,
) {
    val battingOverall: Int
        get() = if (squad.isEmpty()) 75 else squad.sortedByDescending { it.battingRating }.take(7).map { it.battingRating }.average().toInt()
    val bowlingOverall: Int
        get() = if (squad.isEmpty()) 75 else squad.sortedByDescending { it.bowlingRating }.take(5).map { it.bowlingRating }.average().toInt()
}

data class Stadium(
    val id: String,
    val name: String,
    val city: String,
    val country: String,
    val capacity: Int,
    val pitchType: PitchType,
    val boundaryMeters: Int,
    val outfieldSpeed: Float,
    val floodlit: Boolean = true,
)

data class Competition(
    val id: String,
    val titleEn: String,
    val titleHi: String,
    val subtitleEn: String,
    val subtitleHi: String,
    val category: CompetitionCategory,
    val format: MatchFormat,
    val country: String,
    val totalRounds: Int,
    val teamIds: List<String>,
    val defaultStadiumId: String,
)
