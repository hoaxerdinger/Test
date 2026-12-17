package com.example.data

import android.content.Context
import com.example.R
import com.example.model.HeroSave
import com.example.model.PartyMemberSummary
import com.example.model.PartyRoom
import com.example.model.WeatherType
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

class CrystalRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(): String =
        auth.currentUser?.uid ?: throw IllegalStateException("User must be signed in with Google.")

    fun observeHeroSave(userId: String): Flow<HeroSave?> = flow {
        val uid = requireUserId()
        require(uid == userId) { "UID mismatch" }
        val docRef = db.collection("users").document(userId)
        emitAll(
            docRef.snapshots()
                .map { snapshot ->
                    if (!snapshot.exists()) null
                    else snapshot.toObject(HeroSave::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val toLog = firestoreError ?: (error as? Exception)
                    if (toLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(toLog, OperationType.GET, docRef.path)
                    }
                    throw error
                }
        )
    }

    suspend fun createInitialHeroSave(heroName: String): Result<HeroSave> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val path = "users/$uid"
        return try {
            val safeName = heroName.trim().ifBlank { "Luneth" }.take(24)
            val initial = HeroSave(id = uid, userId = uid, heroName = safeName)
            val payload = initial.toCreateMap(uid).toMutableMap().apply {
                put("createdAt", FieldValue.serverTimestamp())
                put("updatedAt", FieldValue.serverTimestamp())
            }
            db.collection("users").document(uid).set(payload).await()
            Result.success(initial)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun saveHeroProgress(hero: HeroSave): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val path = "users/$uid"
        return try {
            require(hero.userId.isBlank() || hero.userId == uid) { "Cannot overwrite another user's save" }
            val updates = mutableMapOf<String, Any>(
                "heroName" to hero.heroName.trim().ifBlank { "Luneth" }.take(24),
                "jobId" to hero.jobId,
                "level" to hero.level.coerceIn(1L, 99L),
                "xp" to hero.xp.coerceAtLeast(0L),
                "gil" to hero.gil.coerceAtLeast(0L),
                "statPoints" to hero.statPoints.coerceAtLeast(0L),
                "skillPoints" to hero.skillPoints.coerceAtLeast(0L),
                "strStat" to hero.strStat.coerceIn(1L, 999L),
                "agiStat" to hero.agiStat.coerceIn(1L, 999L),
                "vitStat" to hero.vitStat.coerceIn(1L, 999L),
                "intStat" to hero.intStat.coerceIn(1L, 999L),
                "sprStat" to hero.sprStat.coerceIn(1L, 999L),
                "currentHp" to hero.currentHp.coerceAtLeast(0L),
                "currentMp" to hero.currentMp.coerceAtLeast(0L),
                "mapX" to hero.mapX.coerceIn(0L, 23L),
                "mapY" to hero.mapY.coerceIn(0L, 17L),
                "storyChapter" to hero.storyChapter.coerceIn(1L, 5L),
                "soloPartyMode" to hero.soloPartyMode,
                "equippedWeaponId" to hero.equippedWeaponId,
                "equippedArmorId" to hero.equippedArmorId,
                "equippedAccessoryId" to hero.equippedAccessoryId,
                "unlockedJobs" to hero.unlockedJobs.take(15),
                "jobLevels" to hero.jobLevels,
                "skillRanks" to hero.skillRanks,
                "equippedSkillIds" to hero.equippedSkillIds.take(6),
                "inventory" to hero.inventory,
                "gearTiers" to hero.gearTiers,
                "gearElements" to hero.gearElements,
                "activeQuests" to hero.activeQuests.take(20),
                "completedQuests" to hero.completedQuests.take(30),
                "questProgress" to hero.questProgress,
                "weather" to hero.weather,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            db.collection("users").document(uid).update(updates).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    // --- MULTIPLAYER CO-OP PARTY ROOMS ---

    fun observeMyParties(userId: String): Flow<List<PartyRoom>> = flow {
        val uid = requireUserId()
        require(uid == userId) { "UID mismatch" }
        val path = "parties"
        emitAll(
            db.collection("parties")
                .whereArrayContains("memberUids", userId)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(PartyRoom::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .filter { it.status != "CLOSED" }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val toLog = firestoreError ?: (error as? Exception)
                    if (toLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(toLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observePartyRoom(roomCode: String): Flow<PartyRoom?> = flow {
        val uid = requireUserId()
        val docRef = db.collection("parties").document(roomCode)
        emitAll(
            docRef.snapshots()
                .map { snapshot ->
                    if (!snapshot.exists()) null
                    else snapshot.toObject(PartyRoom::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val toLog = firestoreError ?: (error as? Exception)
                    if (toLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(toLog, OperationType.GET, docRef.path)
                    }
                    throw error
                }
        )
    }

    suspend fun createPartyRoom(
        roomCode: String,
        title: String,
        hero: HeroSave,
        bossId: String,
        weather: WeatherType
    ): Result<String> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val cleanCode = roomCode.trim().uppercase().replace(Regex("[^A-Z0-9]"), "").take(10)
        if (cleanCode.length < 3) return Result.failure(IllegalArgumentException("Room code must be at least 3 chars"))
        val path = "parties/$cleanCode"
        return try {
            val boss = GameCatalog.enemiesById[bossId] ?: GameCatalog.enemies.first { it.isBoss }
            val stats = GameCatalog.computeStats(hero)
            val member = PartyMemberSummary(
                heroName = hero.heroName,
                jobId = hero.jobId,
                level = hero.level,
                hp = hero.currentHp.coerceIn(1L, stats.maxHp.toLong()),
                maxHp = stats.maxHp.toLong(),
                mp = hero.currentMp.coerceIn(0L, stats.maxMp.toLong()),
                maxMp = stats.maxMp.toLong(),
                ready = true
            )
            val payload = mapOf(
                "hostId" to uid,
                "roomCode" to cleanCode,
                "title" to title.trim().ifBlank { "${hero.heroName}'s Party" }.take(40),
                "status" to "LOBBY",
                "memberUids" to listOf(uid),
                "members" to mapOf(uid to member.toMap()),
                "bossId" to boss.id,
                "bossName" to boss.name,
                "bossHp" to boss.maxHp.toLong(),
                "bossMaxHp" to boss.maxHp.toLong(),
                "weather" to weather.name,
                "turnCount" to 0L,
                "lastEvent" to "${hero.heroName} opened party $cleanCode!",
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            db.collection("parties").document(cleanCode).set(payload).await()
            Result.success(cleanCode)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun joinPartyRoom(roomCode: String, hero: HeroSave): Result<PartyRoom> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val cleanCode = roomCode.trim().uppercase().replace(Regex("[^A-Z0-9]"), "")
        if (cleanCode.length < 3) return Result.failure(IllegalArgumentException("Enter a valid room code."))
        val path = "parties/$cleanCode"
        return try {
            val docRef = db.collection("parties").document(cleanCode)
            val snap = docRef.get().await()
            if (!snap.exists()) {
                return Result.failure(IllegalStateException("Party $cleanCode not found."))
            }
            val room = snap.toObject(PartyRoom::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                ?: return Result.failure(IllegalStateException("Invalid party data."))
            if (room.status == "CLOSED") {
                return Result.failure(IllegalStateException("Party $cleanCode is closed."))
            }
            if (uid in room.memberUids) {
                return Result.success(room)
            }
            if (room.status != "LOBBY") {
                return Result.failure(IllegalStateException("Battle already in progress!"))
            }
            if (room.memberUids.size >= 4) {
                return Result.failure(IllegalStateException("Party is full (4/4 heroes)."))
            }
            val stats = GameCatalog.computeStats(hero)
            val member = PartyMemberSummary(
                heroName = hero.heroName,
                jobId = hero.jobId,
                level = hero.level,
                hp = hero.currentHp.coerceIn(1L, stats.maxHp.toLong()),
                maxHp = stats.maxHp.toLong(),
                mp = hero.currentMp.coerceIn(0L, stats.maxMp.toLong()),
                maxMp = stats.maxMp.toLong(),
                ready = false
            )
            val nextMembers = room.members.toMutableMap().apply { put(uid, member.toMap()) }
            val nextUids = room.memberUids + uid
            docRef.update(
                mapOf(
                    "memberUids" to nextUids,
                    "members" to nextMembers,
                    "lastEvent" to "${hero.heroName} joined the party!",
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(room.copy(memberUids = nextUids, members = nextMembers))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun leavePartyRoom(room: PartyRoom, heroName: String): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val path = "parties/${room.roomCode}"
        return try {
            val docRef = db.collection("parties").document(room.roomCode)
            if (room.hostId == uid) {
                docRef.update(
                    mapOf(
                        "status" to "CLOSED",
                        "lastEvent" to "Host disbanded the party.",
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                val nextUids = room.memberUids.filter { it != uid }
                val nextMembers = room.members.toMutableMap().apply { remove(uid) }
                docRef.update(
                    mapOf(
                        "memberUids" to nextUids,
                        "members" to nextMembers,
                        "lastEvent" to "$heroName left the party.",
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun startCoopRaid(room: PartyRoom, bossId: String, weather: WeatherType): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        if (room.hostId != uid) return Result.failure(IllegalStateException("Only the host can start the raid."))
        val boss = GameCatalog.enemiesById[bossId] ?: GameCatalog.enemies.first { it.isBoss }
        val scaledMaxHp = (boss.maxHp * (1f + (room.memberUids.size - 1) * 0.6f)).toLong()
        val path = "parties/${room.roomCode}"
        return try {
            val resetMembers = room.parsedMembers().mapValues { (_, m) ->
                m.copy(hp = m.maxHp, mp = m.maxMp, ready = true).toMap()
            }
            db.collection("parties").document(room.roomCode).update(
                mapOf(
                    "status" to "BATTLE",
                    "bossId" to boss.id,
                    "bossName" to boss.name,
                    "bossHp" to scaledMaxHp,
                    "bossMaxHp" to scaledMaxHp,
                    "weather" to weather.name,
                    "turnCount" to 0L,
                    "members" to resetMembers,
                    "lastEvent" to "${boss.name} descends! Battle begins!",
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun returnCoopToLobby(room: PartyRoom): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        if (room.hostId != uid) return Result.failure(IllegalStateException("Only the host can reset the lobby."))
        val path = "parties/${room.roomCode}"
        return try {
            db.collection("parties").document(room.roomCode).update(
                mapOf(
                    "status" to "LOBBY",
                    "lastEvent" to "Party returned to camp.",
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun executeCoopAction(
        room: PartyRoom,
        updatedMembers: Map<String, PartyMemberSummary>,
        newBossHp: Long,
        newStatus: String,
        eventMessage: String
    ): Result<Unit> {
        requireUserId()
        val path = "parties/${room.roomCode}"
        return try {
            db.collection("parties").document(room.roomCode).update(
                mapOf(
                    "members" to updatedMembers.mapValues { it.value.toMap() },
                    "bossHp" to newBossHp.coerceAtLeast(0L),
                    "turnCount" to (room.turnCount + 1L),
                    "status" to newStatus,
                    "lastEvent" to eventMessage.take(180),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }
}
