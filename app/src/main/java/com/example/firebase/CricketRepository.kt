package com.example.firebase

import android.content.Context
import com.example.R
import com.example.model.AppLanguage
import com.example.model.CareerProfile
import com.example.model.DifficultyLevel
import com.example.model.TournamentSave
import com.example.model.TrophyRecord
import com.example.model.UserPreferences
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class CricketRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth,
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(): String =
        auth.currentUser?.uid
            ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")

    private fun checkUserIdMatches(expectedUserId: String): String {
        val uid = requireUserId()
        check(uid == expectedUserId) { "Signed-in user changed; refusing cross-user operation." }
        return uid
    }

    private fun <T> Flow<T>.unwrapFirestoreErrors(
        uid: String,
        operationType: OperationType,
        path: String,
    ): Flow<T> = catch { error ->
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        val exceptionToLog = firestoreError ?: (error as? Exception)
        if (exceptionToLog != null && auth.currentUser?.uid == uid) {
            handleFirestoreError(exceptionToLog, operationType, path)
        }
        throw error
    }

    fun observePreferences(userId: String): Flow<UserPreferences> = flow {
        val uid = checkUserIdMatches(userId)
        val path = "users/$uid/settings/preferences"
        emitAll(
            db.collection("users").document(uid)
                .collection("settings").document("preferences")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObject(UserPreferences::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        ?: UserPreferences(id = "preferences", userId = uid)
                }
                .unwrapFirestoreErrors(uid, OperationType.GET, path)
        )
    }

    suspend fun savePreferences(
        userId: String,
        language: AppLanguage,
        difficulty: DifficultyLevel,
        aiCommentaryEnabled: Boolean,
    ): Result<Unit> {
        val path = "users/$userId/settings/preferences"
        return try {
            val uid = checkUserIdMatches(userId)
            val docRef = db.collection("users").document(uid)
                .collection("settings").document("preferences")
            val existing = docRef.get().await()
            if (existing.exists()) {
                docRef.update(
                    mapOf(
                        "language" to language.code,
                        "difficulty" to difficulty.name,
                        "aiCommentaryEnabled" to aiCommentaryEnabled,
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                ).await()
            } else {
                val model = UserPreferences(
                    userId = uid,
                    language = language.code,
                    difficulty = difficulty.name,
                    aiCommentaryEnabled = aiCommentaryEnabled,
                )
                docRef.set(model.toCreateMap(uid)).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    fun observeCareers(userId: String): Flow<List<CareerProfile>> = flow {
        val uid = checkUserIdMatches(userId)
        val path = "users/$uid/careers"
        emitAll(
            db.collection("users").document(uid).collection("careers")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(CareerProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .unwrapFirestoreErrors(uid, OperationType.LIST, path)
        )
    }

    suspend fun createCareer(userId: String, profile: CareerProfile): Result<String> {
        val path = "users/$userId/careers"
        return try {
            val uid = checkUserIdMatches(userId)
            val trimmedName = profile.playerName.trim()
            require(trimmedName.length in 2..40) { "Player name must be 2 to 40 characters." }
            val docRef = db.collection("users").document(uid).collection("careers").document()
            docRef.set(profile.toCreateMap(uid)).await()
            Result.success(docRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateCareerStats(
        userId: String,
        careerId: String,
        updates: Map<String, Any>,
    ): Result<Unit> {
        val path = "users/$userId/careers/$careerId"
        return try {
            val uid = checkUserIdMatches(userId)
            require(careerId.isNotBlank()) { "Career ID cannot be blank" }
            val payload = updates.toMutableMap().apply {
                remove("id")
                remove("userId")
                remove("createdAt")
                put("updatedAt", FieldValue.serverTimestamp())
            }
            db.collection("users").document(uid)
                .collection("careers").document(careerId)
                .update(payload)
                .await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    fun observeTournaments(userId: String): Flow<List<TournamentSave>> = flow {
        val uid = checkUserIdMatches(userId)
        val path = "users/$uid/tournaments"
        emitAll(
            db.collection("users").document(uid).collection("tournaments")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(TournamentSave::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .unwrapFirestoreErrors(uid, OperationType.LIST, path)
        )
    }

    suspend fun createTournament(userId: String, save: TournamentSave): Result<String> {
        val path = "users/$userId/tournaments"
        return try {
            val uid = checkUserIdMatches(userId)
            val docRef = db.collection("users").document(uid).collection("tournaments").document()
            docRef.set(save.toCreateMap(uid)).await()
            Result.success(docRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateTournament(
        userId: String,
        tournamentId: String,
        currentRound: Long,
        userWins: Long,
        userLosses: Long,
        userPoints: Long,
        leaderTeamId: String,
        status: String,
        championTeamId: String? = null,
    ): Result<Unit> {
        val path = "users/$userId/tournaments/$tournamentId"
        return try {
            val uid = checkUserIdMatches(userId)
            require(tournamentId.isNotBlank()) { "Tournament ID cannot be blank" }
            val updates = buildMap<String, Any> {
                put("currentRound", currentRound.coerceIn(0L, 50L))
                put("userWins", userWins.coerceIn(0L, 50L))
                put("userLosses", userLosses.coerceIn(0L, 50L))
                put("userPoints", userPoints.coerceIn(0L, 100L))
                put("leaderTeamId", leaderTeamId.take(40))
                put("status", status)
                if (!championTeamId.isNullOrBlank()) {
                    put("championTeamId", championTeamId.take(40))
                }
                put("updatedAt", FieldValue.serverTimestamp())
            }
            db.collection("users").document(uid)
                .collection("tournaments").document(tournamentId)
                .update(updates)
                .await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    fun observeTrophies(userId: String): Flow<List<TrophyRecord>> = flow {
        val uid = checkUserIdMatches(userId)
        val path = "users/$uid/trophies"
        emitAll(
            db.collection("users").document(uid).collection("trophies")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(TrophyRecord::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .unwrapFirestoreErrors(uid, OperationType.LIST, path)
        )
    }

    suspend fun awardTrophy(userId: String, record: TrophyRecord): Result<Unit> {
        val safeDocId = record.competitionId.replace(Regex("[^a-zA-Z0-9_\\-]"), "_")
        val path = "users/$userId/trophies/$safeDocId"
        return try {
            val uid = checkUserIdMatches(userId)
            val docRef = db.collection("users").document(uid)
                .collection("trophies").document(safeDocId)
            val existing = docRef.get().await()
            if (existing.exists()) {
                val prevCount = (existing.getLong("winCount") ?: 0L).coerceAtLeast(1L)
                docRef.update(
                    mapOf(
                        "wonWithTeam" to record.wonWithTeam.take(60),
                        "winCount" to (prevCount + 1L).coerceAtMost(999L),
                        "lastWonYear" to record.lastWonYear.coerceIn(2024L, 2100L),
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                ).await()
            } else {
                docRef.set(record.toCreateMap(uid)).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }
}
