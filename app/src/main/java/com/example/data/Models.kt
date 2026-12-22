package com.example.data

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

enum class GameMode(val label: String) {
    SOLO("Solo"),
    DUO("Duo"),
    SQUAD("Squad"),
    DERBY("Derby");

    companion object {
        fun fromRaw(raw: String): GameMode =
            entries.firstOrNull { it.name == raw.uppercase() } ?: SQUAD
    }
}

enum class RegionCode(val label: String) {
    BR("Brasil"),
    LATAM("LATAM"),
    NORTE("Norte"),
    NORDESTE("Nordeste"),
    SUDESTE("Sudeste"),
    SUL("Sul");

    companion object {
        fun fromRaw(raw: String): RegionCode =
            entries.firstOrNull { it.name == raw.uppercase() } ?: BR
    }
}

enum class PlatformType(val label: String) {
    DISCORD("Discord"),
    GAMETV("Game.tv"),
    FORMULARIO("Formulário"),
    WHATSAPP("Grupo WhatsApp"),
    OUTRO("Site Oficial");

    companion object {
        fun fromRaw(raw: String): PlatformType =
            entries.firstOrNull { it.name == raw.uppercase() } ?: DISCORD
    }
}

enum class DateBucket(val label: String) {
    HOJE("Hoje"),
    SEMANA("Esta semana"),
    MES("Este mês");

    companion object {
        fun fromRaw(raw: String): DateBucket =
            entries.firstOrNull { it.name == raw.uppercase() } ?: SEMANA
    }
}

enum class PrizeRangeFilter(val label: String, val minCents: Long) {
    ALL("Todos os prêmios", 0L),
    FROM_500("R$ 500+", 50_000L),
    FROM_1000("R$ 1.000+", 100_000L),
    FROM_5000("R$ 5.000+", 500_000L)
}

@Keep
@IgnoreExtraProperties
data class VerifiedTournament(
    @DocumentId val id: String = "",
    val title: String = "",
    val organizer: String = "",
    val prizeLabel: String = "",
    val prizeValueCents: Long = 0L,
    val entryFeeLabel: String = "Grátis",
    val scheduleDate: String = "",
    val scheduleTime: String = "",
    val dateBucket: String = DateBucket.SEMANA.name,
    val region: String = RegionCode.BR.name,
    val mode: String = GameMode.SQUAD.name,
    val platform: String = PlatformType.DISCORD.name,
    val registrationUrl: String = "https://www.game.tv/",
    val payoutHistory: String = "",
    val verified: Boolean = true,
    val featured: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null
) {
    fun modeEnum(): GameMode = GameMode.fromRaw(mode)
    fun regionEnum(): RegionCode = RegionCode.fromRaw(region)
    fun platformEnum(): PlatformType = PlatformType.fromRaw(platform)
    fun dateBucketEnum(): DateBucket = DateBucket.fromRaw(dateBucket)
}

@Keep
@IgnoreExtraProperties
data class CommunityDerby(
    @DocumentId val id: String = "",
    val ownerId: String = "",
    val authorName: String = "",
    val guildName: String = "",
    val title: String = "",
    val prizeLabel: String = "",
    val prizeValueCents: Long = 0L,
    val entryFeeLabel: String = "Grátis",
    val mode: String = GameMode.DERBY.name,
    val region: String = RegionCode.BR.name,
    val scheduleDate: String = "",
    val scheduleTime: String = "",
    val platform: String = PlatformType.DISCORD.name,
    val registrationUrl: String = "",
    val description: String = "",
    val visibility: String = "public",
    val status: String = "OPEN",
    val verifiedBadge: Boolean = false,
    val aiVerdict: String = "PENDING",
    val aiRiskScore: Long = 0L,
    val aiSummary: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun modeEnum(): GameMode = GameMode.fromRaw(mode)
    fun regionEnum(): RegionCode = RegionCode.fromRaw(region)
    fun platformEnum(): PlatformType = PlatformType.fromRaw(platform)
    fun isClosed(): Boolean = status == "CLOSED"
    fun isBanned(): Boolean = status == "BANNED"
}

@Keep
@IgnoreExtraProperties
data class OrganizerBan(
    @DocumentId val id: String = "",
    val userId: String = "",
    val organizerName: String = "",
    val bannedTournamentTitle: String = "",
    val reason: String = "",
    val evidenceSummary: String = "",
    val aiRiskScore: Long = 0L,
    val status: String = "PERMANENT_BANNED",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class BannedAlert(
    @DocumentId val id: String = "",
    val reporterId: String = "",
    val tournamentName: String = "",
    val organizerName: String = "",
    val suspiciousUrl: String = "",
    val reason: String = "",
    val testimonial: String = "",
    val aiRiskScore: Long = 0L,
    val aiSummary: String = "",
    val status: String = "BANNED",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class Bookmark(
    @DocumentId val id: String = "",
    val tournamentId: String = "",
    val title: String = "",
    val prizeLabel: String = "",
    val sourceType: String = "VERIFIED",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class SafetyProgress(
    @DocumentId val id: String = "",
    val checkedIds: List<String> = emptyList(),
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class ScamReport(
    @DocumentId val id: String = "",
    val reporterId: String = "",
    val tournamentName: String = "",
    val organizerName: String = "",
    val suspiciousUrl: String = "",
    val reason: String = "",
    val hasProofImage: Boolean = false,
    val aiVerdict: String = "PENDING",
    val aiRiskScore: Long = 0L,
    val aiSummary: String = "",
    val status: String = "SUBMITTED",
    @ServerTimestamp val createdAt: Timestamp? = null
)

data class SafetyRuleItem(
    val id: String,
    val title: String,
    val description: String,
    val isWarning: Boolean
)

data class SearchFilterState(
    val query: String = "",
    val mode: GameMode? = null,
    val region: RegionCode? = null,
    val dateBucket: DateBucket? = null,
    val prizeRange: PrizeRangeFilter = PrizeRangeFilter.ALL,
    val savedOnly: Boolean = false
) {
    fun activeCount(): Int {
        var count = 0
        if (mode != null) count++
        if (region != null) count++
        if (dateBucket != null) count++
        if (prizeRange != PrizeRangeFilter.ALL) count++
        if (savedOnly) count++
        return count
    }
}

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}
