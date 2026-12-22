package com.example.ui

import android.graphics.Bitmap
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ai.AiVerdict
import com.example.ai.AiVerificationResult
import com.example.ai.TournamentAiVerifier
import com.example.data.BannedAlert
import com.example.data.Bookmark
import com.example.data.CommunityDerby
import com.example.data.GameMode
import com.example.data.OrganizerBan
import com.example.data.PlatformType
import com.example.data.RegionCode
import com.example.data.ScamReport
import com.example.data.SearchFilterState
import com.example.data.TournamentRepository
import com.example.data.UiState
import com.example.data.VerifiedTournament
import com.example.data.friendlyFirestoreMessage
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

sealed interface AiCheckUiState {
    data object Idle : AiCheckUiState
    data class Analyzing(val message: String) : AiCheckUiState
    data class Result(val result: AiVerificationResult, val bannedTriggered: Boolean = false) : AiCheckUiState
    data class Error(val message: String) : AiCheckUiState
}

class MainViewModel(
    private val repository: TournamentRepository,
    private val aiVerifier: TournamentAiVerifier,
    val currentUserId: String,
    val currentUserName: String
) : ViewModel() {

    private val _filterState = MutableStateFlow(SearchFilterState())
    val filterState: StateFlow<SearchFilterState> = _filterState.asStateFlow()

    private val _events = MutableSharedFlow<String>(extraBufferCapacity = 4)
    val events: SharedFlow<String> = _events.asSharedFlow()

    private val _isSubmitting = MutableStateFlow(false)
    val isSubmitting: StateFlow<Boolean> = _isSubmitting.asStateFlow()

    private val _derbyAiState = MutableStateFlow<AiCheckUiState>(AiCheckUiState.Idle)
    val derbyAiState: StateFlow<AiCheckUiState> = _derbyAiState.asStateFlow()

    private val _reportAiState = MutableStateFlow<AiCheckUiState>(AiCheckUiState.Idle)
    val reportAiState: StateFlow<AiCheckUiState> = _reportAiState.asStateFlow()

    private val _showBanModal = MutableStateFlow(false)
    val showBanModal: StateFlow<Boolean> = _showBanModal.asStateFlow()

    private var safetyDocExists = false
    private var hasShownInitialBanNotice = false

    val verifiedTournaments: StateFlow<UiState<List<VerifiedTournament>>> =
        repository.observeVerifiedTournaments()
            .asUiState("Falha ao carregar torneios verificados.")

    val publicDerbys: StateFlow<UiState<List<CommunityDerby>>> =
        repository.observePublicDerbys()
            .asUiState("Falha ao carregar derbys da comunidade.")

    val myDerbys: StateFlow<UiState<List<CommunityDerby>>> =
        repository.observeMyDerbys(currentUserId)
            .asUiState("Falha ao carregar seus derbys.")

    val myOrganizerBan: StateFlow<OrganizerBan?> =
        repository.observeMyOrganizerBan(currentUserId)
            .map { ban ->
                if (ban != null && !hasShownInitialBanNotice) {
                    hasShownInitialBanNotice = true
                    _showBanModal.value = true
                }
                ban
            }
            .catch { error ->
                unwrapAndRethrowIfPureCancel(error)
                emit(null)
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
                initialValue = null
            )

    val bannedOrganizers: StateFlow<List<OrganizerBan>> =
        repository.observeBannedOrganizers()
            .catch { error ->
                unwrapAndRethrowIfPureCancel(error)
                emit(emptyList())
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
                initialValue = emptyList()
            )

    val bannedAlerts: StateFlow<UiState<List<BannedAlert>>> =
        repository.observeBannedAlerts()
            .asUiState("Falha ao carregar avisos de golpes.")

    val bookmarks: StateFlow<List<Bookmark>> =
        repository.observeBookmarks(currentUserId)
            .catch { error ->
                unwrapAndRethrowIfPureCancel(error)
                emit(emptyList())
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
                initialValue = emptyList()
            )

    val safetyCheckedIds: StateFlow<Set<String>> =
        repository.observeSafetyChecklist(currentUserId)
            .map { list ->
                if (list.isNotEmpty()) safetyDocExists = true
                list.toSet()
            }
            .catch { error ->
                unwrapAndRethrowIfPureCancel(error)
                emit(emptySet())
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
                initialValue = emptySet()
            )

    val myScamReports: StateFlow<UiState<List<ScamReport>>> =
        repository.observeMyScamReports(currentUserId)
            .asUiState("Falha ao carregar suas denúncias.")

    val filteredTournaments: StateFlow<List<VerifiedTournament>> = combine(
        verifiedTournaments,
        filterState,
        bookmarks
    ) { state, filter, saved ->
        val list = (state as? UiState.Success)?.data ?: emptyList()
        val savedIds = saved.map { it.tournamentId }.toSet()
        val q = filter.query.trim().lowercase()
        list.filter { item ->
            val matchesQuery = q.isEmpty() ||
                item.title.lowercase().contains(q) ||
                item.organizer.lowercase().contains(q) ||
                item.regionEnum().label.lowercase().contains(q) ||
                item.modeEnum().label.lowercase().contains(q) ||
                item.platformEnum().label.lowercase().contains(q)
            val matchesMode = filter.mode == null || item.modeEnum() == filter.mode
            val matchesRegion = filter.region == null || item.regionEnum() == filter.region
            val matchesDate = filter.dateBucket == null || item.dateBucketEnum() == filter.dateBucket
            val matchesPrize = item.prizeValueCents >= filter.prizeRange.minCents
            val matchesSaved = !filter.savedOnly || savedIds.contains(item.id)
            matchesQuery && matchesMode && matchesRegion && matchesDate && matchesPrize && matchesSaved
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
        initialValue = emptyList()
    )

    fun dismissBanModal() {
        _showBanModal.value = false
    }

    fun reopenBanModal() {
        if (myOrganizerBan.value != null) {
            _showBanModal.value = true
        }
    }

    fun resetDerbyAiState() {
        _derbyAiState.value = AiCheckUiState.Idle
    }

    fun resetReportAiState() {
        _reportAiState.value = AiCheckUiState.Idle
    }

    fun updateSearchQuery(query: String) {
        _filterState.update { it.copy(query = query) }
    }

    fun selectMode(mode: GameMode?) {
        _filterState.update { it.copy(mode = if (it.mode == mode) null else mode) }
    }

    fun selectRegion(region: RegionCode?) {
        _filterState.update { it.copy(region = if (it.region == region) null else region) }
    }

    fun selectDateBucket(bucket: com.example.data.DateBucket?) {
        _filterState.update { it.copy(dateBucket = if (it.dateBucket == bucket) null else bucket) }
    }

    fun selectPrizeRange(range: com.example.data.PrizeRangeFilter) {
        _filterState.update { it.copy(prizeRange = range) }
    }

    fun toggleSavedOnly() {
        _filterState.update { it.copy(savedOnly = !it.savedOnly) }
    }

    fun clearFilters() {
        _filterState.value = SearchFilterState()
    }

    fun toggleBookmark(
        tournamentId: String,
        title: String,
        prizeLabel: String,
        sourceType: String,
        currentlySaved: Boolean
    ) {
        viewModelScope.launch {
            val result = repository.toggleBookmark(
                tournamentId = tournamentId,
                title = title,
                prizeLabel = prizeLabel,
                sourceType = sourceType,
                currentlySaved = currentlySaved
            )
            result.onSuccess {
                _events.tryEmit(
                    if (currentlySaved) "Removido dos salvos." else "Torneio salvo nos seus favoritos!"
                )
            }.onFailure { err ->
                _events.tryEmit(err.message?.takeIf { err is IllegalArgumentException } ?: friendlyFirestoreMessage(err))
            }
        }
    }

    fun toggleSafetyRule(ruleId: String) {
        viewModelScope.launch {
            val current = safetyCheckedIds.value.toMutableSet()
            if (!current.add(ruleId)) current.remove(ruleId)
            val result = repository.updateSafetyChecklist(current.toList(), safetyDocExists)
            result.onSuccess { safetyDocExists = true }
                .onFailure { err -> _events.tryEmit(friendlyFirestoreMessage(err)) }
        }
    }

    fun publishDerbyWithAi(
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
        proofBitmap: Bitmap?,
        onPublished: () -> Unit
    ) {
        if (_isSubmitting.value) return
        if (myOrganizerBan.value != null) {
            _showBanModal.value = true
            return
        }

        viewModelScope.launch {
            _isSubmitting.value = true
            _derbyAiState.value = AiCheckUiState.Analyzing("A IA está analisando sinais positivos e de golpe...")
            try {
                val analysis = aiVerifier.analyzeTournamentSubmission(
                    guildName = guildName,
                    title = title,
                    prizeLabel = prizeLabel,
                    prizeValueReais = prizeValueCents / 100L,
                    entryFeeLabel = entryFeeLabel,
                    registrationUrl = registrationUrl,
                    description = description,
                    platform = platform.label,
                    proofBitmap = proofBitmap
                )

                when {
                    analysis.verdict == AiVerdict.SCAM_PROVEN && analysis.riskScore >= 75 -> {
                        // Confirmed scam: permanently ban account from creating tournaments!
                        repository.applyPermanentOrganizerBan(
                            organizerName = guildName.ifBlank { currentUserName },
                            tournamentTitle = title,
                            reason = analysis.scamSignals.joinToString("; ").ifBlank { analysis.summary },
                            evidenceSummary = analysis.summary,
                            aiRiskScore = analysis.riskScore
                        )
                        _derbyAiState.value = AiCheckUiState.Result(analysis, bannedTriggered = true)
                        _showBanModal.value = true
                        _events.tryEmit("Golpe detectado pela IA! Criação de torneios bloqueada permanentemente.")
                    }
                    analysis.verdict == AiVerdict.SUSPICIOUS -> {
                        _derbyAiState.value = AiCheckUiState.Result(analysis, bannedTriggered = false)
                        _events.tryEmit("A IA encontrou sinais suspeitos. Revise as informações antes de publicar.")
                    }
                    else -> {
                        val saveResult = repository.createDerby(
                            authorName = currentUserName,
                            guildName = guildName,
                            title = title,
                            prizeLabel = prizeLabel,
                            prizeValueCents = prizeValueCents,
                            entryFeeLabel = entryFeeLabel,
                            mode = mode,
                            region = region,
                            scheduleDate = scheduleDate,
                            scheduleTime = scheduleTime,
                            platform = platform,
                            registrationUrl = registrationUrl,
                            description = description,
                            aiVerdict = analysis.verdict.name,
                            aiRiskScore = analysis.riskScore,
                            aiSummary = analysis.summary
                        )
                        saveResult.onSuccess {
                            _derbyAiState.value = AiCheckUiState.Result(analysis, bannedTriggered = false)
                            _events.tryEmit("Aprovado pela IA e divulgado na comunidade!")
                            onPublished()
                        }.onFailure { err ->
                            _derbyAiState.value = AiCheckUiState.Error(
                                if (err is IllegalArgumentException) err.message ?: "Verifique os campos."
                                else friendlyFirestoreMessage(err)
                            )
                        }
                    }
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "AI derby verification timed out", e)
                _derbyAiState.value = AiCheckUiState.Error("A análise da IA demorou demais. Tente novamente.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "AI derby verification failed", e)
                _derbyAiState.value = AiCheckUiState.Error(
                    e.localizedMessage ?: "Não foi possível concluir a análise da IA agora."
                )
            } finally {
                _isSubmitting.value = false
            }
        }
    }

    fun editDerbyWithAi(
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
        proofBitmap: Bitmap?,
        onSaved: () -> Unit
    ) {
        if (_isSubmitting.value) return
        viewModelScope.launch {
            _isSubmitting.value = true
            _derbyAiState.value = AiCheckUiState.Analyzing("Reavaliando alterações com a IA...")
            try {
                val analysis = aiVerifier.analyzeTournamentSubmission(
                    guildName = guildName,
                    title = title,
                    prizeLabel = prizeLabel,
                    prizeValueReais = prizeValueCents / 100L,
                    entryFeeLabel = entryFeeLabel,
                    registrationUrl = registrationUrl,
                    description = description,
                    platform = platform.label,
                    proofBitmap = proofBitmap
                )
                if (analysis.verdict == AiVerdict.SCAM_PROVEN && analysis.riskScore >= 75) {
                    repository.markDerbyBanned(derbyId)
                    repository.applyPermanentOrganizerBan(
                        organizerName = guildName.ifBlank { currentUserName },
                        tournamentTitle = title,
                        reason = analysis.scamSignals.joinToString("; ").ifBlank { analysis.summary },
                        evidenceSummary = analysis.summary,
                        aiRiskScore = analysis.riskScore
                    )
                    _derbyAiState.value = AiCheckUiState.Result(analysis, bannedTriggered = true)
                    _showBanModal.value = true
                } else if (analysis.verdict == AiVerdict.SUSPICIOUS) {
                    _derbyAiState.value = AiCheckUiState.Result(analysis)
                } else {
                    repository.updateDerby(
                        derbyId = derbyId,
                        guildName = guildName,
                        title = title,
                        prizeLabel = prizeLabel,
                        prizeValueCents = prizeValueCents,
                        entryFeeLabel = entryFeeLabel,
                        mode = mode,
                        region = region,
                        scheduleDate = scheduleDate,
                        scheduleTime = scheduleTime,
                        platform = platform,
                        registrationUrl = registrationUrl,
                        description = description,
                        aiVerdict = analysis.verdict.name,
                        aiRiskScore = analysis.riskScore,
                        aiSummary = analysis.summary
                    ).onSuccess {
                        _derbyAiState.value = AiCheckUiState.Result(analysis)
                        _events.tryEmit("Derby atualizado e verificado pela IA!")
                        onSaved()
                    }.onFailure { err ->
                        _derbyAiState.value = AiCheckUiState.Error(friendlyFirestoreMessage(err))
                    }
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "AI derby edit timed out", e)
                _derbyAiState.value = AiCheckUiState.Error("A análise da IA demorou demais. Tente novamente.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "AI derby edit failed", e)
                _derbyAiState.value = AiCheckUiState.Error(
                    e.localizedMessage ?: "Erro ao reavaliar o derby com a IA."
                )
            } finally {
                _isSubmitting.value = false
            }
        }
    }

    fun analyzeAndSubmitScamReport(
        tournamentName: String,
        organizerName: String,
        suspiciousUrl: String,
        reason: String,
        proofBitmap: Bitmap?,
        onSuccess: () -> Unit
    ) {
        if (_isSubmitting.value) return
        viewModelScope.launch {
            _isSubmitting.value = true
            _reportAiState.value = AiCheckUiState.Analyzing(
                if (proofBitmap != null) "A IA está analisando o print e o relato de golpe..."
                else "A IA está analisando os sinais de golpe na denúncia..."
            )
            try {
                val analysis = aiVerifier.analyzeScamReport(
                    tournamentName = tournamentName,
                    organizerName = organizerName,
                    suspiciousUrl = suspiciousUrl,
                    reason = reason,
                    proofBitmap = proofBitmap
                )
                val isConfirmedScam = analysis.verdict == AiVerdict.SCAM_PROVEN && analysis.riskScore >= 75
                val status = if (isConfirmedScam) "BANNED_CONFIRMED" else "ANALYZED"

                val saveResult = repository.submitScamReport(
                    tournamentName = tournamentName,
                    organizerName = organizerName,
                    suspiciousUrl = suspiciousUrl,
                    reason = reason,
                    hasProofImage = proofBitmap != null,
                    aiVerdict = analysis.verdict.name,
                    aiRiskScore = analysis.riskScore,
                    aiSummary = analysis.summary,
                    status = status
                )

                saveResult.onSuccess {
                    if (isConfirmedScam) {
                        repository.recordBannedAlert(
                            tournamentName = tournamentName,
                            organizerName = organizerName.ifBlank { "Organizador Denunciado" },
                            suspiciousUrl = suspiciousUrl,
                            reason = reason,
                            testimonial = reason,
                            aiRiskScore = analysis.riskScore,
                            aiSummary = analysis.summary
                        )
                        // If the report matches one of the current user's own derbys, enforce removal & ban
                        val matchedOwn = ((myDerbys.value as? UiState.Success)?.data ?: emptyList())
                            .firstOrNull {
                                it.title.equals(tournamentName.trim(), ignoreCase = true) && !it.isBanned()
                            }
                        if (matchedOwn != null) {
                            repository.markDerbyBanned(matchedOwn.id)
                            repository.applyPermanentOrganizerBan(
                                organizerName = matchedOwn.guildName,
                                tournamentTitle = matchedOwn.title,
                                reason = reason,
                                evidenceSummary = analysis.summary,
                                aiRiskScore = analysis.riskScore
                            )
                            _showBanModal.value = true
                        }
                        _events.tryEmit("Golpe confirmado pela IA e adicionado aos Avisos de Golpes!")
                    } else {
                        _events.tryEmit("Denúncia analisada pela IA e registrada com sucesso.")
                    }
                    _reportAiState.value = AiCheckUiState.Result(analysis, bannedTriggered = isConfirmedScam)
                    onSuccess()
                }.onFailure { err ->
                    _reportAiState.value = AiCheckUiState.Error(
                        if (err is IllegalArgumentException) err.message ?: "Verifique os campos."
                        else friendlyFirestoreMessage(err)
                    )
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "AI scam report timed out", e)
                _reportAiState.value = AiCheckUiState.Error("A análise da IA demorou demais. Tente novamente.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "AI scam report failed", e)
                _reportAiState.value = AiCheckUiState.Error(
                    e.localizedMessage ?: "Falha na análise da IA. Tente novamente."
                )
            } finally {
                _isSubmitting.value = false
            }
        }
    }

    fun closeDerby(derbyId: String) {
        viewModelScope.launch {
            repository.closeDerby(derbyId)
                .onSuccess { _events.tryEmit("Inscrições do derby encerradas.") }
                .onFailure { _events.tryEmit(friendlyFirestoreMessage(it)) }
        }
    }

    fun deleteDerby(derbyId: String) {
        viewModelScope.launch {
            repository.deleteDerby(derbyId)
                .onSuccess { _events.tryEmit("Derby removido.") }
                .onFailure { _events.tryEmit(friendlyFirestoreMessage(it)) }
        }
    }

    private fun <T> Flow<T>.asUiState(fallbackError: String): StateFlow<UiState<T>> =
        this.map<T, UiState<T>> { UiState.Success(it) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val rootError = firestoreError ?: error
                emit(UiState.Error(friendlyFirestoreMessage(rootError).ifBlank { fallbackError }))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
                initialValue = UiState.Loading
            )

    private fun unwrapAndRethrowIfPureCancel(error: Throwable) {
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
    }

    private companion object {
        const val TAG = "MainVM"
        const val STOP_TIMEOUT_MS = 5000L
    }
}
