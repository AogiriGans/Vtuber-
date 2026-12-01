package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.AchievementEntity
import com.example.data.local.AgencyStateEntity
import com.example.data.local.AppDatabase
import com.example.data.local.BrandCollabEntity
import com.example.data.local.ChatMessageEntity
import com.example.data.local.CollectionItemEntity
import com.example.data.local.CrewMemberEntity
import com.example.data.local.NotificationLogEntity
import com.example.data.local.ScheduleTaskEntity
import com.example.data.local.TalentEntity
import com.example.data.repository.AgencyRepository
import com.example.data.repository.GachaPullOutcome
import com.example.notifications.AgencyNotificationHelper
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

data class GameUiState(
    val isLoading: Boolean = true,
    val agency: AgencyStateEntity = AgencyStateEntity(),
    val talents: List<TalentEntity> = emptyList(),
    val schedules: List<ScheduleTaskEntity> = emptyList(),
    val chats: List<ChatMessageEntity> = emptyList(),
    val brandCollabs: List<BrandCollabEntity> = emptyList(),
    val crewMembers: List<CrewMemberEntity> = emptyList(),
    val achievements: List<AchievementEntity> = emptyList(),
    val collectionItems: List<CollectionItemEntity> = emptyList(),
    val notifications: List<NotificationLogEntity> = emptyList(),
    val gachaOutcomes: List<GachaPullOutcome>? = null,
    val snackbarMessage: String? = null
) {
    val selectedTalent: TalentEntity?
        get() = talents.find { it.id == agency.selectedTalentId }
            ?: talents.firstOrNull { it.isUnlocked }

    val unlockedTalents: List<TalentEntity>
        get() = talents.filter { it.isUnlocked }

    val totalSubscribers: Long
        get() = unlockedTalents.sumOf { it.subscribers }

    val unreadNotificationsCount: Int
        get() = notifications.count { !it.isRead }
}

class GameViewModel(application: Application) : AndroidViewModel(application) {

    private val database = AppDatabase.getInstance(application)
    val notificationHelper = AgencyNotificationHelper(application)
    private val repository = AgencyRepository(database.agencyDao(), notificationHelper)

    private val gachaOutcomesFlow = MutableStateFlow<List<GachaPullOutcome>?>(null)
    private val snackbarFlow = MutableStateFlow<String?>(null)

    private val coreDataFlow = combine(
        repository.agencyState,
        repository.talents,
        repository.scheduleTasks,
        repository.recentChats,
        repository.brandCollabs
    ) { state, talents, schedules, chats, collabs ->
        CoreBundle(state, talents, schedules, chats, collabs)
    }

    private val metaDataFlow = combine(
        repository.crewMembers,
        repository.achievements,
        repository.collectionItems,
        repository.notificationLogs
    ) { crew, achievements, items, notifications ->
        MetaBundle(crew, achievements, items, notifications)
    }

    val uiState: StateFlow<GameUiState> = combine(
        coreDataFlow,
        metaDataFlow,
        gachaOutcomesFlow,
        snackbarFlow
    ) { core, meta, gacha, snackbar ->
        GameUiState(
            isLoading = core.state == null,
            agency = core.state ?: AgencyStateEntity(),
            talents = core.talents,
            schedules = core.schedules,
            chats = core.chats,
            brandCollabs = core.collabs,
            crewMembers = meta.crew,
            achievements = meta.achievements,
            collectionItems = meta.items,
            notifications = meta.notifications,
            gachaOutcomes = gacha,
            snackbarMessage = snackbar
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = GameUiState()
    )

    init {
        viewModelScope.launch {
            repository.seedInitialFeedIfEmpty()
            while (isActive) {
                delay(1000L)
                val speed = uiState.value.agency.speedMultiplier.coerceIn(1, 5)
                repository.advanceSimulationTick(speed)
            }
        }
    }

    fun setSpeedMultiplier(multiplier: Int) {
        viewModelScope.launch {
            repository.setSpeedMultiplier(multiplier)
            snackbarFlow.value = "Kecepatan simulasi diubah ke ${multiplier}x"
        }
    }

    fun selectTalent(talentId: String) {
        viewModelScope.launch {
            repository.selectTalent(talentId)
        }
    }

    fun startScheduleTask(taskId: String, talentId: String) {
        viewModelScope.launch {
            val err = repository.startScheduleTask(taskId, talentId)
            snackbarFlow.value = err ?: "Jadwal kegiatan dimulai!"
        }
    }

    fun restTalent(talentId: String) {
        viewModelScope.launch {
            if (uiState.value.agency.coins < 400L) {
                snackbarFlow.value = "Koin tidak cukup (butuh 400 Koin untuk Spa & Istirahat)."
            } else {
                repository.restTalent(talentId)
                snackbarFlow.value = "Stamina dan mood talent pulih!"
            }
        }
    }

    fun trainTalent(talentId: String) {
        viewModelScope.launch {
            val err = repository.trainTalent(talentId)
            snackbarFlow.value = err ?: "Latihan selesai! Statistik & EXP talent meningkat."
        }
    }

    fun sendFanReply(talentId: String, actionLabel: String, replyText: String) {
        viewModelScope.launch {
            repository.sendFanInteractionReply(talentId, actionLabel, replyText)
        }
    }

    fun performGachaPull(count: Int) {
        viewModelScope.launch {
            val result = repository.performGachaPull(count)
            result.onSuccess { outcomes ->
                gachaOutcomesFlow.value = outcomes
            }.onFailure { err ->
                snackbarFlow.value = err.message ?: "Gagal melakukan audisi gacha."
            }
        }
    }

    fun dismissGachaOutcomes() {
        gachaOutcomesFlow.value = null
    }

    fun startBrandCollab(collabId: String, talentId: String) {
        viewModelScope.launch {
            val err = repository.startBrandCollab(collabId, talentId)
            snackbarFlow.value = err ?: "Kampanye kolaborasi merek dimulai!"
        }
    }

    fun upgradeFacility(facility: String) {
        viewModelScope.launch {
            val err = repository.upgradeStudioFacility(facility)
            snackbarFlow.value = err ?: "Fasilitas studio berhasil ditingkatkan!"
        }
    }

    fun updateCrewStrategy(
        crewName: String,
        strategy: String,
        promo: Int,
        stamina: Int,
        training: Int
    ) {
        viewModelScope.launch {
            repository.updateCrewStrategyAndAllocation(crewName, strategy, promo, stamina, training)
            snackbarFlow.value = "Strategi dan pembagian sumber daya kru diperbarui!"
        }
    }

    fun claimWeeklyCrewChallenge() {
        viewModelScope.launch {
            val err = repository.claimWeeklyCrewChallenge()
            snackbarFlow.value = err ?: "Hadiah tantangan mingguan kru (+300 Gems, +6.000 Koin) diklaim!"
        }
    }

    fun claimSeasonalEventReward() {
        viewModelScope.launch {
            val err = repository.claimSeasonalEventReward()
            snackbarFlow.value = err ?: "Hadiah Event Musim Dingin (+250 Gems, +4.500 Koin) diklaim!"
        }
    }

    fun sendSocialChat(channel: String, message: String) {
        viewModelScope.launch {
            repository.sendSocialChatMessage(channel, message)
        }
    }

    fun claimAchievement(id: String) {
        viewModelScope.launch {
            repository.claimAchievement(id)
            snackbarFlow.value = "Pencapaian berhasil diklaim!"
        }
    }

    fun updateProfileNames(producerName: String, agencyName: String) {
        viewModelScope.launch {
            repository.updateProducerAndAgencyName(producerName, agencyName)
            snackbarFlow.value = "Profil produser & nama agensi diperbarui!"
        }
    }

    fun toggleNotifications(enabled: Boolean) {
        viewModelScope.launch {
            repository.toggleNotifications(enabled)
            snackbarFlow.value = if (enabled) "Notifikasi push diaktifkan." else "Notifikasi push dijeda."
        }
    }

    fun markNotificationsRead() {
        viewModelScope.launch {
            repository.markNotificationsRead()
        }
    }

    fun triggerPushReminder(category: String) {
        viewModelScope.launch {
            when (category) {
                "JADWAL" -> repository.pushLocalAlert(
                    title = "Pengingat Jadwal Harian",
                    message = "Slot Sore & Malam menunggu talent terbaikmu untuk siaran langsung!",
                    category = "JADWAL"
                )
                "EVENT" -> repository.pushLocalAlert(
                    title = "Pembaruan Event Musim Dingin",
                    message = "Bonus Token Event 2x sedang aktif! Tukarkan token untuk kostum & Star Gems.",
                    category = "EVENT"
                )
                else -> repository.pushLocalAlert(
                    title = "Aktivitas Kru & Tantangan Mingguan",
                    message = "Kru ${uiState.value.agency.crewName} butuh dukunganmu untuk menuntaskan misi mingguan!",
                    category = "KRU"
                )
            }
            snackbarFlow.value = "Notifikasi push ($category) dikirim!"
        }
    }

    fun clearSnackbar() {
        snackbarFlow.value = null
    }

    private data class CoreBundle(
        val state: AgencyStateEntity?,
        val talents: List<TalentEntity>,
        val schedules: List<ScheduleTaskEntity>,
        val chats: List<ChatMessageEntity>,
        val collabs: List<BrandCollabEntity>
    )

    private data class MetaBundle(
        val crew: List<CrewMemberEntity>,
        val achievements: List<AchievementEntity>,
        val items: List<CollectionItemEntity>,
        val notifications: List<NotificationLogEntity>
    )
}
