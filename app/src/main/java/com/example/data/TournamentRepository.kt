package com.example.data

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

class TournamentRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    private fun requireUserId(): String {
        val uid = auth.currentUser?.uid
        if (uid.isNullOrBlank()) {
            throw IllegalStateException("Usuário precisa estar conectado com o Google.")
        }
        return uid
    }

    private fun isValidHttpsUrl(url: String): Boolean {
        val trimmed = url.trim()
        return trimmed.length in 8..300 &&
            trimmed.startsWith("https://") &&
            !trimmed.any { it.isWhitespace() }
    }

    private fun <T> Flow<T>.logFirestoreErrors(
        uid: String,
        operationType: OperationType,
        path: String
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

    fun observeVerifiedTournaments(): Flow<List<VerifiedTournament>> = flow {
        val uid = requireUserId()
        val path = "verified_tournaments"
        emitAll(
            db.collection(path)
                .whereEqualTo("verified", true)
                .snapshots()
                .map { snapshot ->
                    val cloud = snapshot.toObjects(
                        VerifiedTournament::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                    if (cloud.isNotEmpty()) {
                        cloud.sortedByDescending { it.featured }
                    } else {
                        VerifiedCatalog.curatedTournaments
                    }
                }
                .logFirestoreErrors(uid, OperationType.LIST, path)
        )
    }

    fun observePublicDerbys(): Flow<List<CommunityDerby>> = flow {
        val uid = requireUserId()
        val path = "community_derbys"
        emitAll(
            db.collection(path)
                .whereEqualTo("visibility", "public")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        CommunityDerby::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).filter { !it.isBanned() }
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .logFirestoreErrors(uid, OperationType.LIST, path)
        )
    }

    fun observeMyDerbys(userId: String): Flow<List<CommunityDerby>> = flow {
        val uid = requireUserId()
        val path = "community_derbys"
        emitAll(
            db.collection(path)
                .whereEqualTo("ownerId", userId)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        CommunityDerby::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .logFirestoreErrors(uid, OperationType.LIST, path)
        )
    }

    fun observeMyOrganizerBan(userId: String): Flow<OrganizerBan?> = flow {
        val uid = requireUserId()
        val path = "organizer_bans/$userId"
        emitAll(
            db.collection("organizer_bans").document(userId)
                .snapshots()
                .map { snapshot ->
                    if (snapshot.exists()) {
                        snapshot.toObject(
                            OrganizerBan::class.java,
                            DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                        )
                    } else {
                        null
                    }
                }
                .logFirestoreErrors(uid, OperationType.GET, path)
        )
    }

    fun observeBannedOrganizers(): Flow<List<OrganizerBan>> = flow {
        val uid = requireUserId()
        val path = "organizer_bans"
        emitAll(
            db.collection(path)
                .whereEqualTo("status", "PERMANENT_BANNED")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        OrganizerBan::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .logFirestoreErrors(uid, OperationType.LIST, path)
        )
    }

    fun observeBannedAlerts(): Flow<List<BannedAlert>> = flow {
        val uid = requireUserId()
        val path = "banned_alerts"
        emitAll(
            db.collection(path)
                .whereEqualTo("status", "BANNED")
                .snapshots()
                .map { snapshot ->
                    val cloud = snapshot.toObjects(
                        BannedAlert::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedByDescending { it.createdAt?.seconds ?: 0L }
                    cloud + VerifiedCatalog.curatedBannedAlerts
                }
                .logFirestoreErrors(uid, OperationType.LIST, path)
        )
    }

    fun observeBookmarks(userId: String): Flow<List<Bookmark>> = flow {
        val uid = requireUserId()
        val path = "users/$userId/bookmarks"
        emitAll(
            db.collection("users").document(userId).collection("bookmarks")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        Bookmark::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .logFirestoreErrors(uid, OperationType.LIST, path)
        )
    }

    fun observeSafetyChecklist(userId: String): Flow<List<String>> = flow {
        val uid = requireUserId()
        val path = "users/$userId/safety_progress/checklist"
        emitAll(
            db.collection("users").document(userId)
                .collection("safety_progress").document("checklist")
                .snapshots()
                .map { snapshot ->
                    val progress = snapshot.toObject(
                        SafetyProgress::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                    progress?.checkedIds ?: emptyList()
                }
                .logFirestoreErrors(uid, OperationType.GET, path)
        )
    }

    fun observeMyScamReports(userId: String): Flow<List<ScamReport>> = flow {
        val uid = requireUserId()
        val path = "scam_reports"
        emitAll(
            db.collection(path)
                .whereEqualTo("reporterId", userId)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        ScamReport::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .logFirestoreErrors(uid, OperationType.LIST, path)
        )
    }

    suspend fun createDerby(
        authorName: String,
        guildName: String,
        title: String,
        prizeLabel: String,
        prizeValueCents: Long,
        entryFeeLabel: String,
        mode: GameMode,
        region: RegionCode,
        scheduleDate: String,
        scheduleTime: String,
        platform: PlatformType,
        registrationUrl: String,
        description: String,
        aiVerdict: String,
        aiRiskScore: Int,
        aiSummary: String
    ): Result<String> {
        var docPath = "community_derbys"
        return try {
            val uid = requireUserId()
            val cleanGuild = guildName.trim()
            val cleanTitle = title.trim()
            val cleanPrize = prizeLabel.trim()
            val cleanFee = entryFeeLabel.trim().ifBlank { "Grátis" }
            val cleanDate = scheduleDate.trim()
            val cleanTime = scheduleTime.trim()
            val cleanUrl = registrationUrl.trim()
            val cleanDesc = description.trim()
            val cleanAuthor = authorName.trim().ifBlank { "Jogador FF" }.take(60)

            require(cleanGuild.length in 2..60) { "Informe o nome da guilda (2 a 60 caracteres)." }
            require(cleanTitle.length in 4..80) { "Informe o nome do derby (4 a 80 caracteres)." }
            require(cleanPrize.length in 2..40) { "Informe o prêmio (ex: R$ 200 PIX)." }
            require(prizeValueCents in 0L..100_000_000L) { "Valor de prêmio inválido." }
            require(cleanFee.length in 2..40) { "Informe o valor da inscrição." }
            require(cleanDate.length in 4..40) { "Informe a data do torneio." }
            require(cleanTime.length in 3..16) { "Informe o horário do torneio." }
            require(isValidHttpsUrl(cleanUrl)) { "Use um link seguro começando com https:// (sem espaços)." }
            require(cleanDesc.length <= 400) { "Descrição deve ter no máximo 400 caracteres." }

            val docRef = db.collection("community_derbys").document()
            docPath = docRef.path

            val payload = mutableMapOf<String, Any>(
                "ownerId" to uid,
                "authorName" to cleanAuthor,
                "guildName" to cleanGuild,
                "title" to cleanTitle,
                "prizeLabel" to cleanPrize,
                "prizeValueCents" to prizeValueCents,
                "entryFeeLabel" to cleanFee,
                "mode" to mode.name,
                "region" to region.name,
                "scheduleDate" to cleanDate,
                "scheduleTime" to cleanTime,
                "platform" to platform.name,
                "registrationUrl" to cleanUrl,
                "visibility" to "public",
                "status" to "OPEN",
                "verifiedBadge" to false,
                "aiVerdict" to aiVerdict,
                "aiRiskScore" to aiRiskScore.coerceIn(0, 100).toLong(),
                "aiSummary" to aiSummary.trim().take(380),
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (cleanDesc.isNotEmpty()) {
                payload["description"] = cleanDesc
            }

            docRef.set(payload).await()
            Result.success(docRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: IllegalArgumentException) {
            Result.failure(e)
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun updateDerby(
        derbyId: String,
        guildName: String,
        title: String,
        prizeLabel: String,
        prizeValueCents: Long,
        entryFeeLabel: String,
        mode: GameMode,
        region: RegionCode,
        scheduleDate: String,
        scheduleTime: String,
        platform: PlatformType,
        registrationUrl: String,
        description: String,
        aiVerdict: String,
        aiRiskScore: Int,
        aiSummary: String
    ): Result<Unit> {
        val docPath = "community_derbys/$derbyId"
        return try {
            requireUserId()
            require(derbyId.isNotBlank()) { "ID do derby inválido." }
            val cleanGuild = guildName.trim()
            val cleanTitle = title.trim()
            val cleanPrize = prizeLabel.trim()
            val cleanFee = entryFeeLabel.trim().ifBlank { "Grátis" }
            val cleanDate = scheduleDate.trim()
            val cleanTime = scheduleTime.trim()
            val cleanUrl = registrationUrl.trim()
            val cleanDesc = description.trim()

            require(cleanGuild.length in 2..60) { "Informe o nome da guilda (2 a 60 caracteres)." }
            require(cleanTitle.length in 4..80) { "Informe o nome do derby (4 a 80 caracteres)." }
            require(cleanPrize.length in 2..40) { "Informe o prêmio (ex: R$ 200 PIX)." }
            require(prizeValueCents in 0L..100_000_000L) { "Valor de prêmio inválido." }
            require(cleanFee.length in 2..40) { "Informe o valor da inscrição." }
            require(cleanDate.length in 4..40) { "Informe a data do torneio." }
            require(cleanTime.length in 3..16) { "Informe o horário do torneio." }
            require(isValidHttpsUrl(cleanUrl)) { "Use um link seguro começando com https:// (sem espaços)." }
            require(cleanDesc.length <= 400) { "Descrição deve ter no máximo 400 caracteres." }

            val updates = mapOf<String, Any>(
                "guildName" to cleanGuild,
                "title" to cleanTitle,
                "prizeLabel" to cleanPrize,
                "prizeValueCents" to prizeValueCents,
                "entryFeeLabel" to cleanFee,
                "mode" to mode.name,
                "region" to region.name,
                "scheduleDate" to cleanDate,
                "scheduleTime" to cleanTime,
                "platform" to platform.name,
                "registrationUrl" to cleanUrl,
                "description" to cleanDesc,
                "aiVerdict" to aiVerdict,
                "aiRiskScore" to aiRiskScore.coerceIn(0, 100).toLong(),
                "aiSummary" to aiSummary.trim().take(380),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            db.collection("community_derbys").document(derbyId).update(updates).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: IllegalArgumentException) {
            Result.failure(e)
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun closeDerby(derbyId: String): Result<Unit> {
        val docPath = "community_derbys/$derbyId"
        return try {
            requireUserId()
            require(derbyId.isNotBlank()) { "ID do derby inválido." }
            db.collection("community_derbys").document(derbyId)
                .update(
                    mapOf(
                        "status" to "CLOSED",
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                .await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun markDerbyBanned(derbyId: String): Result<Unit> {
        val docPath = "community_derbys/$derbyId"
        return try {
            requireUserId()
            require(derbyId.isNotBlank()) { "ID do derby inválido." }
            db.collection("community_derbys").document(derbyId)
                .update(
                    mapOf(
                        "status" to "BANNED",
                        "visibility" to "removed",
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                .await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteDerby(derbyId: String): Result<Unit> {
        val docPath = "community_derbys/$derbyId"
        return try {
            requireUserId()
            require(derbyId.isNotBlank()) { "ID do derby inválido." }
            db.collection("community_derbys").document(derbyId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    suspend fun applyPermanentOrganizerBan(
        organizerName: String,
        tournamentTitle: String,
        reason: String,
        evidenceSummary: String,
        aiRiskScore: Int
    ): Result<Unit> {
        val uid = auth.currentUser?.uid ?: "unauthenticated"
        val docPath = "organizer_bans/$uid"
        return try {
            val activeUid = requireUserId()
            val boundedScore = aiRiskScore.coerceIn(75, 100).toLong()
            val banPayload = mapOf(
                "userId" to activeUid,
                "organizerName" to organizerName.trim().ifBlank { "Organizador Banido" }.take(80),
                "bannedTournamentTitle" to tournamentTitle.trim().take(100),
                "reason" to reason.trim().take(500).padEnd(10, '.'),
                "evidenceSummary" to evidenceSummary.trim().take(500),
                "aiRiskScore" to boundedScore,
                "status" to "PERMANENT_BANNED",
                "createdAt" to FieldValue.serverTimestamp()
            )
            db.collection("organizer_bans").document(activeUid).set(banPayload).await()

            // Also publish immutable public warning on Avisos de Golpes wall
            recordBannedAlert(
                tournamentName = tournamentTitle,
                organizerName = organizerName,
                suspiciousUrl = "Link removido por segurança",
                reason = reason,
                testimonial = "Tentativa de fraude bloqueada automaticamente pela IA de verificação.",
                aiRiskScore = aiRiskScore,
                aiSummary = evidenceSummary
            )
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun recordBannedAlert(
        tournamentName: String,
        organizerName: String,
        suspiciousUrl: String,
        reason: String,
        testimonial: String,
        aiRiskScore: Int,
        aiSummary: String
    ): Result<Unit> {
        var docPath = "banned_alerts"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("banned_alerts").document()
            docPath = docRef.path
            val payload = mapOf(
                "reporterId" to uid,
                "tournamentName" to tournamentName.trim().take(100).padEnd(3, ' '),
                "organizerName" to organizerName.trim().ifBlank { "Organizador não identificado" }.take(80),
                "suspiciousUrl" to suspiciousUrl.trim().take(300),
                "reason" to reason.trim().take(500).padEnd(10, '.'),
                "testimonial" to testimonial.trim().take(500),
                "aiRiskScore" to aiRiskScore.coerceIn(75, 100).toLong(),
                "aiSummary" to aiSummary.trim().take(400).padEnd(5, '.'),
                "status" to "BANNED",
                "createdAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun toggleBookmark(
        tournamentId: String,
        title: String,
        prizeLabel: String,
        sourceType: String,
        currentlySaved: Boolean
    ): Result<Unit> {
        val uid = auth.currentUser?.uid ?: "unauthenticated"
        val docPath = "users/$uid/bookmarks/$tournamentId"
        return try {
            val activeUid = requireUserId()
            require(tournamentId.isNotBlank()) { "ID de torneio inválido." }
            val ref = db.collection("users").document(activeUid)
                .collection("bookmarks").document(tournamentId)
            if (currentlySaved) {
                ref.delete().await()
            } else {
                val payload = mapOf(
                    "tournamentId" to tournamentId,
                    "title" to title.trim().take(100),
                    "prizeLabel" to prizeLabel.trim().take(40),
                    "sourceType" to if (sourceType == "COMMUNITY") "COMMUNITY" else "VERIFIED",
                    "createdAt" to FieldValue.serverTimestamp()
                )
                ref.set(payload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun updateSafetyChecklist(checkedIds: List<String>, exists: Boolean): Result<Unit> {
        val uid = auth.currentUser?.uid ?: "unauthenticated"
        val docPath = "users/$uid/safety_progress/checklist"
        return try {
            val activeUid = requireUserId()
            val bounded = checkedIds.distinct().take(10)
            val ref = db.collection("users").document(activeUid)
                .collection("safety_progress").document("checklist")
            val payload = mapOf(
                "checkedIds" to bounded,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (exists) {
                ref.update(payload).await()
            } else {
                ref.set(payload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun submitScamReport(
        tournamentName: String,
        organizerName: String,
        suspiciousUrl: String,
        reason: String,
        hasProofImage: Boolean,
        aiVerdict: String,
        aiRiskScore: Int,
        aiSummary: String,
        status: String
    ): Result<Unit> {
        var docPath = "scam_reports"
        return try {
            val uid = requireUserId()
            val cleanName = tournamentName.trim()
            val cleanUrl = suspiciousUrl.trim()
            val cleanReason = reason.trim()
            require(cleanName.length in 3..100) { "Informe o nome do torneio suspeito (3 a 100 caracteres)." }
            require(cleanUrl.length in 4..300) { "Informe o link ou contato suspeito." }
            require(cleanReason.length in 10..500) { "Descreva o motivo com pelo menos 10 caracteres." }

            val docRef = db.collection("scam_reports").document()
            docPath = docRef.path
            val payload = mapOf(
                "reporterId" to uid,
                "tournamentName" to cleanName,
                "organizerName" to organizerName.trim().take(80),
                "suspiciousUrl" to cleanUrl,
                "reason" to cleanReason,
                "hasProofImage" to hasProofImage,
                "aiVerdict" to aiVerdict,
                "aiRiskScore" to aiRiskScore.coerceIn(0, 100).toLong(),
                "aiSummary" to aiSummary.trim().take(380),
                "status" to status,
                "createdAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: IllegalArgumentException) {
            Result.failure(e)
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }
}
