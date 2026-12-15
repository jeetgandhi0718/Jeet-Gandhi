package com.example.firebase

import android.util.Log
import com.example.model.AppLanguage
import com.example.model.CareerProfile
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.withTimeout
import org.json.JSONObject

private const val TAG = "GeminiAiService"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_SERVER_ERROR_PHRASES = listOf(
    "unavailable",
    "overloaded",
    "high demand",
    "resource exhausted",
    "resource_exhausted",
    "quota",
    "rate limit",
    "too many requests",
    "deadline exceeded",
)

data class CareerEventChoice(
    val label: String,
    val battingDelta: Int,
    val bowlingDelta: Int,
    val moraleDelta: Int,
    val reputationDelta: Int,
    val outcomeNote: String,
)

data class CareerStoryEvent(
    val title: String,
    val scenario: String,
    val choices: List<CareerEventChoice>,
)

class GeminiAiService {

    private fun createTextModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            generationConfig = generationConfig {
                maxOutputTokens = 1024
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            },
        )

    private val primaryTextModel by lazy {
        createTextModel("gemini-4-hydrogen", ThinkingLevel.LOW)
    }

    private val fallbackTextModel by lazy {
        createTextModel("gemini-3.5-flash-lite", ThinkingLevel.MINIMAL)
    }

    private val careerEventSchema = Schema.obj(
        properties = mapOf(
            "title" to Schema.string(description = "Short dramatic headline for the cricket career event"),
            "scenario" to Schema.string(description = "2-3 sentence realistic situation faced by the cricketer"),
            "choices" to Schema.array(
                items = Schema.obj(
                    properties = mapOf(
                        "label" to Schema.string(description = "Action button label under 6 words"),
                        "battingDelta" to Schema.integer(description = "Change in batting skill (-2 to +3)"),
                        "bowlingDelta" to Schema.integer(description = "Change in bowling skill (-2 to +3)"),
                        "moraleDelta" to Schema.integer(description = "Change in morale (-10 to +15)"),
                        "reputationDelta" to Schema.integer(description = "Change in reputation (-5 to +12)"),
                        "outcomeNote" to Schema.string(description = "1 sentence consequence message"),
                    ),
                ),
                description = "Exactly 2 or 3 tactical choices for the player",
            ),
        ),
    )

    private fun careerEventConfig(level: ThinkingLevel) = generationConfig {
        responseMimeType = "application/json"
        responseSchema = careerEventSchema
        maxOutputTokens = 4096
        thinkingConfig = thinkingConfig {
            thinkingLevel = level
        }
    }

    private val primaryCareerModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-4-hydrogen",
            generationConfig = careerEventConfig(ThinkingLevel.LOW),
        )
    }

    private val fallbackCareerModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.5-flash-lite",
            generationConfig = careerEventConfig(ThinkingLevel.MINIMAL),
        )
    }

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) return true
        if (e is ServerException) {
            val message = e.message.orEmpty().lowercase()
            if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
                TRANSIENT_SERVER_ERROR_PHRASES.any { phrase -> phrase in message }
        }
        return false
    }

    private suspend fun <T> runWithFallback(
        primary: GenerativeModel = primaryTextModel,
        fallback: GenerativeModel = fallbackTextModel,
        block: suspend (GenerativeModel) -> T,
    ): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primary) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out after ${PRIMARY_TIMEOUT_MS}ms; falling back", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) throw e
            Log.w(TAG, "Primary model hit transient error; falling back", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallback) }
    }

    fun streamPitchReport(
        stadiumName: String,
        city: String,
        pitchLabel: String,
        format: String,
        battingTeam: String,
        bowlingTeam: String,
        language: AppLanguage,
    ): Flow<String> = flow {
        val langDirective = if (language == AppLanguage.HI) {
            "Write strictly in natural Hindi (Devanagari script) using authentic cricket broadcast terms."
        } else {
            "Write in crisp TV cricket broadcast English."
        }
        val prompt = """
            You are a veteran international cricket pitch analyst standing at the pitch.
            Stadium: $stadiumName ($city). Pitch type: $pitchLabel. Format: $format.
            Matchup: $battingTeam vs $bowlingTeam.
            Give a 2-sentence realistic pre-match pitch & weather report with a toss recommendation.
            $langDirective
        """.trimIndent()

        val text = runWithFallback { model ->
            val sb = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    sb.append(delta)
                    emit(sb.toString())
                }
            }
            sb.toString()
        }
        if (text.isBlank()) {
            throw IllegalStateException("AI model returned an empty pitch report.")
        }
    }

    suspend fun generateCommentaryLine(
        eventSummary: String,
        language: AppLanguage,
    ): Result<String> = try {
        val langDirective = if (language == AppLanguage.HI) {
            "Respond in 1 vivid Hindi (Devanagari) commentary sentence."
        } else {
            "Respond in 1 vivid English TV cricket commentary sentence."
        }
        val prompt = """
            You are a passionate live cricket commentator.
            Ball event: $eventSummary
            $langDirective No hashtags or emojis.
        """.trimIndent()

        val full = runWithFallback { model ->
            val sb = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                sb.append(chunk.text.orEmpty())
            }
            sb.toString().trim()
        }
        if (full.isBlank()) Result.failure(IllegalStateException("Empty commentary response"))
        else Result.success(full)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Log.e(TAG, "Commentary generation failed", e)
        Result.failure(e)
    }

    suspend fun generateCareerEvent(
        profile: CareerProfile,
        language: AppLanguage,
    ): Result<CareerStoryEvent> = try {
        val langDirective = if (language == AppLanguage.HI) {
            "All JSON text fields (title, scenario, label, outcomeNote) MUST be written in natural Hindi (Devanagari)."
        } else {
            "All JSON text fields (title, scenario, label, outcomeNote) must be written in English."
        }
        val prompt = """
            Create a realistic pro cricket career event for:
            Player: ${profile.playerName} (${profile.nationality}, ${profile.role})
            Club: ${profile.currentClub} | League: ${profile.contractLeague} | Season: ${profile.seasonYear}
            Stats: ${profile.matchesPlayed} matches, ${profile.runsScored} runs, ${profile.wicketsTaken} wickets, Morale ${profile.morale}/100, Rep ${profile.reputation}/100.
            Could involve franchise auctions (IPL, Saudi Dunes League, BBL), net technique tweaks, press conference questions, or national selector trials.
            $langDirective
        """.trimIndent()

        val jsonStr = runWithFallback(
            primary = primaryCareerModel,
            fallback = fallbackCareerModel,
        ) { model ->
            val sb = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                sb.append(chunk.text.orEmpty())
            }
            sb.toString()
        }
        if (jsonStr.isBlank()) {
            return Result.failure(IllegalStateException("AI model returned empty career event JSON."))
        }
        val obj = JSONObject(jsonStr)
        val choicesArr = obj.getJSONArray("choices")
        val choices = (0 until choicesArr.length()).map { idx ->
            val c = choicesArr.getJSONObject(idx)
            CareerEventChoice(
                label = c.getString("label"),
                battingDelta = c.optInt("battingDelta", 0).coerceIn(-2, 3),
                bowlingDelta = c.optInt("bowlingDelta", 0).coerceIn(-2, 3),
                moraleDelta = c.optInt("moraleDelta", 0).coerceIn(-10, 15),
                reputationDelta = c.optInt("reputationDelta", 0).coerceIn(-5, 12),
                outcomeNote = c.optString("outcomeNote", ""),
            )
        }
        Result.success(
            CareerStoryEvent(
                title = obj.getString("title"),
                scenario = obj.getString("scenario"),
                choices = choices,
            )
        )
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Log.e(TAG, "Career event generation failed", e)
        Result.failure(e)
    }
}
