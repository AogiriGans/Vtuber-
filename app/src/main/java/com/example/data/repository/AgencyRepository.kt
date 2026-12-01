package com.example.data.repository

import com.example.data.local.AchievementEntity
import com.example.data.local.AgencyDao
import com.example.data.local.AgencyStateEntity
import com.example.data.local.BrandCollabEntity
import com.example.data.local.ChatMessageEntity
import com.example.data.local.CollectionItemEntity
import com.example.data.local.CrewMemberEntity
import com.example.data.local.NotificationLogEntity
import com.example.data.local.ScheduleTaskEntity
import com.example.data.local.SeedData
import com.example.data.local.TalentEntity
import com.example.notifications.AgencyNotificationHelper
import kotlinx.coroutines.flow.Flow
import kotlin.random.Random

data class GachaPullOutcome(
    val talent: TalentEntity,
    val isNew: Boolean,
    val bonusGemsRefunded: Int
)

class AgencyRepository(
    private val dao: AgencyDao,
    private val notificationHelper: AgencyNotificationHelper
) {
    val agencyState: Flow<AgencyStateEntity?> = dao.observeAgencyState()
    val talents: Flow<List<TalentEntity>> = dao.observeTalents()
    val scheduleTasks: Flow<List<ScheduleTaskEntity>> = dao.observeScheduleTasks()
    val recentChats: Flow<List<ChatMessageEntity>> = dao.observeRecentChats()
    val brandCollabs: Flow<List<BrandCollabEntity>> = dao.observeBrandCollabs()
    val crewMembers: Flow<List<CrewMemberEntity>> = dao.observeCrewMembers()
    val achievements: Flow<List<AchievementEntity>> = dao.observeAchievements()
    val collectionItems: Flow<List<CollectionItemEntity>> = dao.observeCollectionItems()
    val notificationLogs: Flow<List<NotificationLogEntity>> = dao.observeNotificationLogs()

    suspend fun ensureSeeded() {
        if (dao.getAgencyState() == null) {
            dao.upsertAgencyState(AgencyStateEntity())
        }
        if (dao.getAllTalents().isEmpty()) {
            dao.upsertTalents(SeedData.initialTalents())
        }
        if (dao.getAllScheduleTasks().isEmpty()) {
            dao.upsertScheduleTasks(SeedData.initialSchedules())
        }
        if (dao.getAllBrandCollabs().isEmpty()) {
            dao.upsertBrandCollabs(SeedData.initialBrandCollabs())
        }
        if (dao.getAllCrewMembers().isEmpty()) {
            dao.upsertCrewMembers(SeedData.initialCrewMembers())
        }
        if (dao.getAllAchievements().isEmpty()) {
            dao.upsertAchievements(SeedData.initialAchievements())
        }
        if (dao.getAllCollectionItems().isEmpty()) {
            dao.upsertCollectionItems(SeedData.initialCollectionItems())
        }
        val logs = dao.getAllScheduleTasks() // already seeded; check initial chats via simple count
        // Seed initial messages & notifications only on fresh install when dayCount == 1 and pullCount == 0
        val state = dao.getAgencyState()
        if (state != null && state.dayCount == 1 && state.minuteOfDay == 540 && state.totalStreams == 3) {
            // Check if chats already exist would need a query; let's avoid duplicate seeding by checking a quick flag or letting SeedData insert once
        }
    }

    suspend fun seedInitialFeedIfEmpty() {
        if (dao.getAgencyState() == null) {
            dao.upsertAgencyState(AgencyStateEntity())
            dao.upsertTalents(SeedData.initialTalents())
            dao.upsertScheduleTasks(SeedData.initialSchedules())
            dao.upsertBrandCollabs(SeedData.initialBrandCollabs())
            dao.upsertCrewMembers(SeedData.initialCrewMembers())
            dao.upsertAchievements(SeedData.initialAchievements())
            dao.upsertCollectionItems(SeedData.initialCollectionItems())
            dao.insertChatMessages(SeedData.initialChatMessages())
            SeedData.initialNotifications().forEach { dao.insertNotificationLog(it) }
        }
    }

    suspend fun setSpeedMultiplier(multiplier: Int) {
        val state = dao.getAgencyState() ?: return
        dao.upsertAgencyState(state.copy(speedMultiplier = multiplier.coerceIn(1, 5)))
    }

    suspend fun selectTalent(talentId: String) {
        val state = dao.getAgencyState() ?: return
        dao.upsertAgencyState(state.copy(selectedTalentId = talentId))
    }

    suspend fun updateProducerAndAgencyName(producerName: String, agencyName: String) {
        val state = dao.getAgencyState() ?: return
        dao.upsertAgencyState(
            state.copy(
                producerName = producerName.ifBlank { state.producerName },
                agencyName = agencyName.ifBlank { state.agencyName }
            )
        )
    }

    suspend fun toggleNotifications(enabled: Boolean) {
        val state = dao.getAgencyState() ?: return
        dao.upsertAgencyState(state.copy(notificationsEnabled = enabled))
    }

    suspend fun markNotificationsRead() {
        dao.markAllNotificationsRead()
    }

    suspend fun pushLocalAlert(title: String, message: String, category: String) {
        val state = dao.getAgencyState() ?: return
        val timeLabel = formatClock(state.dayCount, state.minuteOfDay)
        dao.insertNotificationLog(
            NotificationLogEntity(
                title = title,
                message = message,
                category = category,
                timeLabel = timeLabel,
                isRead = false
            )
        )
        if (state.notificationsEnabled) {
            notificationHelper.showPushNotification(title, message)
        }
    }

    suspend fun startScheduleTask(taskId: String, talentId: String): String? {
        val task = dao.getAllScheduleTasks().find { it.id == taskId } ?: return "Jadwal tidak ditemukan."
        val talent = dao.getTalentById(talentId) ?: return "Talent tidak ditemukan."
        if (!talent.isUnlocked) return "Talent belum direkrut."
        if (talent.stamina < task.staminaCost) return "Stamina ${talent.name} tidak cukup! Beri istirahat dulu."

        val updatedTalent = talent.copy(stamina = (talent.stamina - task.staminaCost).coerceAtLeast(0))
        dao.updateTalent(updatedTalent)
        dao.upsertScheduleTask(
            task.copy(
                talentId = talentId,
                remainingSeconds = task.durationSeconds,
                isActive = true,
                isCompleted = false
            )
        )
        return null
    }

    suspend fun restTalent(talentId: String) {
        val state = dao.getAgencyState() ?: return
        val talent = dao.getTalentById(talentId) ?: return
        if (state.coins < 400L) return
        dao.upsertAgencyState(state.copy(coins = state.coins - 400L))
        dao.updateTalent(
            talent.copy(
                stamina = talent.maxStamina,
                mood = (talent.mood + 20).coerceAtMost(100)
            )
        )
    }

    suspend fun trainTalent(talentId: String): String? {
        val state = dao.getAgencyState() ?: return "State tidak siap"
        val talent = dao.getTalentById(talentId) ?: return "Talent tidak ditemukan"
        val cost = 1200L * talent.level
        if (state.coins < cost) return "Dana agensi kurang (butuh $cost Koin)."
        if (talent.stamina < 15) return "Stamina talent terlalu rendah untuk latihan."

        val newExp = talent.exp + 55
        val levelUp = newExp >= 100
        val updated = talent.copy(
            level = if (levelUp) talent.level + 1 else talent.level,
            exp = if (levelUp) newExp - 100 else newExp,
            voiceStat = (talent.voiceStat + if (levelUp) 3 else 1).coerceAtMost(99),
            gamingStat = (talent.gamingStat + if (levelUp) 2 else 1).coerceAtMost(99),
            charismaStat = (talent.charismaStat + if (levelUp) 3 else 1).coerceAtMost(99),
            varietyStat = (talent.varietyStat + if (levelUp) 2 else 1).coerceAtMost(99),
            stamina = (talent.stamina - 15).coerceAtLeast(0),
            mood = (talent.mood + 4).coerceAtMost(100)
        )
        dao.updateTalent(updated)
        dao.upsertAgencyState(
            state.copy(
                coins = state.coins - cost,
                reputationExp = state.reputationExp + 25
            )
        )
        return null
    }

    suspend fun startBrandCollab(collabId: String, talentId: String): String? {
        val collab = dao.getAllBrandCollabs().find { it.id == collabId } ?: return "Kontrak tidak ada."
        val talent = dao.getTalentById(talentId) ?: return "Talent tidak ditemukan."
        if (!talent.isUnlocked) return "Talent belum terbuka."
        if (talent.subscribers < collab.minSubsRequired) {
            return "${talent.name} butuh minimal ${collab.minSubsRequired} subscriber untuk kontrak ${collab.brandName}."
        }
        dao.updateBrandCollab(
            collab.copy(
                status = "ACTIVE",
                assignedTalentId = talentId,
                remainingSeconds = collab.durationSeconds
            )
        )
        return null
    }

    suspend fun upgradeStudioFacility(facility: String): String? {
        val state = dao.getAgencyState() ?: return "Error"
        val currentLevel = when (facility) {
            "MIC" -> state.studioMicLevel
            "STAGE" -> state.studioStageLevel
            else -> state.studioMarketingLevel
        }
        val cost = 2500L * currentLevel * currentLevel
        if (state.coins < cost) return "Dana tidak cukup (butuh $cost Koin)."

        val updated = when (facility) {
            "MIC" -> state.copy(coins = state.coins - cost, studioMicLevel = currentLevel + 1, reputationExp = state.reputationExp + 60)
            "STAGE" -> state.copy(coins = state.coins - cost, studioStageLevel = currentLevel + 1, reputationExp = state.reputationExp + 80)
            else -> state.copy(coins = state.coins - cost, studioMarketingLevel = currentLevel + 1, reputationExp = state.reputationExp + 70)
        }
        val newRank = SeedData.careerRankFor(updated.reputationExp)
        dao.upsertAgencyState(updated.copy(careerLevel = newRank.level))
        return null
    }

    suspend fun performGachaPull(count: Int): Result<List<GachaPullOutcome>> {
        val state = dao.getAgencyState() ?: return Result.failure(IllegalStateException("State kosong"))
        val gemCost = if (count >= 10) 1400 else 150 * count
        if (state.gems < gemCost) {
            return Result.failure(IllegalStateException("Star Gems tidak cukup (butuh $gemCost Gems)."))
        }

        val allTalents = dao.getAllTalents().toMutableList()
        var pity = state.gachaPityCounter
        var totalPulls = state.gachaPullCount
        val outcomes = mutableListOf<GachaPullOutcome>()
        var extraGems = 0

        repeat(count) {
            pity++
            totalPulls++
            val roll = Random.nextInt(100)
            val targetRarity = when {
                pity >= 30 || roll < 4 -> {
                    pity = 0
                    if (Random.nextInt(100) < 28) "UR" else "SSR"
                }
                roll < 24 -> "SR"
                else -> "R"
            }

            val pool = allTalents.filter { it.rarity == targetRarity }.ifEmpty { allTalents }
            val pickedIndex = allTalents.indexOf(pool.random())
            val picked = allTalents[pickedIndex]
            val wasNew = !picked.isUnlocked
            val updated = if (wasNew) {
                picked.copy(isUnlocked = true, stamina = picked.maxStamina, mood = 95)
            } else {
                extraGems += when (picked.rarity) {
                    "UR" -> 120
                    "SSR" -> 80
                    "SR" -> 40
                    else -> 20
                }
                picked.copy(
                    dupes = picked.dupes + 1,
                    voiceStat = (picked.voiceStat + 2).coerceAtMost(99),
                    charismaStat = (picked.charismaStat + 2).coerceAtMost(99)
                )
            }
            allTalents[pickedIndex] = updated
            outcomes += GachaPullOutcome(
                talent = updated,
                isNew = wasNew,
                bonusGemsRefunded = if (wasNew) 0 else extraGems
            )
        }

        dao.upsertTalents(allTalents)
        val newRep = state.reputationExp + (count * 15)
        dao.upsertAgencyState(
            state.copy(
                gems = state.gems - gemCost + extraGems,
                gachaPullCount = totalPulls,
                gachaPityCounter = pity,
                reputationExp = newRep,
                careerLevel = SeedData.careerRankFor(newRep).level,
                eventTokens = state.eventTokens + (count * 15)
            )
        )

        // Update Gacha achievement & unlock costume if UR/SSR obtained
        updateAchievementProgress("ach_gacha_scout", totalPulls)
        if (outcomes.any { it.talent.rarity == "UR" }) {
            unlockCollectionItem("item_mahkota_ur", state.dayCount)
        }
        if (outcomes.any { it.talent.rarity == "SSR" || it.talent.rarity == "UR" }) {
            pushLocalAlert(
                title = "Rekrutmen Langka Berhasil!",
                message = "Talent bintang tinggi ${outcomes.first { it.talent.rarity == "SSR" || it.talent.rarity == "UR" }.talent.name} resmi bergabung!",
                category = "EVENT"
            )
        }
        return Result.success(outcomes)
    }

    suspend fun sendFanInteractionReply(talentId: String, actionLabel: String, replyText: String) {
        val state = dao.getAgencyState() ?: return
        val talent = dao.getTalentById(talentId) ?: return
        val timeLabel = formatClock(state.dayCount, state.minuteOfDay)

        dao.insertChatMessage(
            ChatMessageEntity(
                channel = "FAN_STREAM",
                talentId = talentId,
                senderName = "${talent.name} (Anda)",
                senderBadge = "TALENT",
                message = replyText,
                superchatAmount = 0L,
                timeLabel = timeLabel,
                isFromPlayer = true
            )
        )

        val bonusSubs = (45L + talent.charismaStat * 2 + state.studioStageLevel * 20L)
        val superchat = if (Random.nextInt(100) < 65) (150L + talent.voiceStat * 4L) else 0L
        val fanReply = generateFanReaction(actionLabel, talent.name)
        dao.insertChatMessage(
            ChatMessageEntity(
                channel = "FAN_STREAM",
                talentId = talentId,
                senderName = fanReply.first,
                senderBadge = if (superchat > 0) "SUPERCHAT" else "FANS",
                message = fanReply.second,
                superchatAmount = superchat,
                timeLabel = timeLabel,
                isFromPlayer = false
            )
        )
        dao.trimFanStreamChats()

        val newSubs = talent.subscribers + bonusSubs
        val updatedTrend = appendTrend(talent.trendHistoryCsv, newSubs)
        dao.updateTalent(
            talent.copy(
                subscribers = newSubs,
                peakCcv = maxOf(talent.peakCcv, (newSubs / 12).toInt().coerceAtLeast(120)),
                totalRevenue = talent.totalRevenue + superchat + 120L,
                mood = (talent.mood + 2).coerceAtMost(100),
                trendHistoryCsv = updatedTrend
            )
        )
        dao.upsertAgencyState(
            state.copy(
                coins = state.coins + superchat + 120L,
                totalSuperchats = state.totalSuperchats + superchat,
                reputationExp = state.reputationExp + 8,
                eventTokens = state.eventTokens + 10
            )
        )
    }

    suspend fun sendSocialChatMessage(channel: String, messageText: String) {
        val state = dao.getAgencyState() ?: return
        if (messageText.isBlank()) return
        val timeLabel = formatClock(state.dayCount, state.minuteOfDay)
        dao.insertChatMessage(
            ChatMessageEntity(
                channel = channel,
                talentId = "",
                senderName = state.producerName,
                senderBadge = SeedData.careerRankFor(state.reputationExp).title,
                message = messageText.trim(),
                superchatAmount = 0L,
                timeLabel = timeLabel,
                isFromPlayer = true
            )
        )

        // Offline simulated real-time reply from peer player / crew member
        val reply = if (channel == "CREW_CHAT") {
            val responders = listOf(
                "Raka Pratama" to "Siap Bos ${state.producerName}! Strategi '${state.crewStrategy}' langsung kita eksekusi.",
                "Nadia Kusuma" to "Oke dicatat! Klip highlight hari ini bakal langsung kupoles biar trending.",
                "Dimas Wijaya" to "Mantap! Komunitas lagi ramai banget bahas talent ${state.agencyName}."
            )
            val pick = responders.random()
            ChatMessageEntity(
                channel = channel,
                talentId = "",
                senderName = pick.first,
                senderBadge = "Kru",
                message = pick.second,
                superchatAmount = 0L,
                timeLabel = timeLabel,
                isFromPlayer = false
            )
        } else {
            val peers = listOf(
                "Produser Kenji" to "Keren progres ${state.agencyName}! Jangan lupa ikutan event musim dingin.",
                "SoraManager" to "Setuju banget! Mode 5x bikin farming koin dari collab makin ngebut.",
                "LunaProducer" to "Wah mantap, mampir dong ke leaderboard global, persaingan lagi ketat!"
            )
            val pick = peers.random()
            ChatMessageEntity(
                channel = channel,
                talentId = "",
                senderName = pick.first,
                senderBadge = "Agensi Lain",
                message = pick.second,
                superchatAmount = 0L,
                timeLabel = timeLabel,
                isFromPlayer = false
            )
        }
        dao.insertChatMessage(reply)
    }

    suspend fun updateCrewStrategyAndAllocation(
        crewName: String,
        strategy: String,
        promo: Int,
        stamina: Int,
        training: Int
    ) {
        val state = dao.getAgencyState() ?: return
        dao.upsertAgencyState(
            state.copy(
                crewName = crewName.ifBlank { state.crewName },
                crewStrategy = strategy,
                crewAllocPromo = promo,
                crewAllocStamina = stamina,
                crewAllocTraining = training
            )
        )
    }

    suspend fun claimWeeklyCrewChallenge(): String? {
        val state = dao.getAgencyState() ?: return "Error"
        if (state.weeklyChallengeProgress < state.weeklyChallengeTarget) {
            return "Target mingguan kru belum tercapai."
        }
        if (state.weeklyChallengeClaimed) return "Hadiah minggu ini sudah diklaim."
        dao.upsertAgencyState(
            state.copy(
                gems = state.gems + 300,
                coins = state.coins + 6000L,
                weeklyChallengeClaimed = true,
                reputationExp = state.reputationExp + 120
            )
        )
        unlockCollectionItem("item_trofi_kru", state.dayCount)
        updateAchievementProgress("ach_crew_teamwork", 1)
        return null
    }

    suspend fun claimSeasonalEventReward(): String? {
        val state = dao.getAgencyState() ?: return "Error"
        val nextThreshold = (state.eventMissionClaimedTier + 1) * 150
        if (state.eventTokens < nextThreshold) {
            return "Butuh $nextThreshold Token Event untuk hadiah tingkat ${state.eventMissionClaimedTier + 1}."
        }
        dao.upsertAgencyState(
            state.copy(
                gems = state.gems + 250,
                coins = state.coins + 4500L,
                eventMissionClaimedTier = state.eventMissionClaimedTier + 1
            )
        )
        if (state.eventMissionClaimedTier == 0) {
            unlockCollectionItem("item_kostum_winter", state.dayCount)
        }
        return null
    }

    suspend fun claimAchievement(id: String) {
        val state = dao.getAgencyState() ?: return
        val list = dao.getAllAchievements().toMutableList()
        val idx = list.indexOfFirst { it.id == id }
        if (idx == -1) return
        val ach = list[idx]
        if (ach.isClaimed || ach.progress < ach.target) return
        list[idx] = ach.copy(isClaimed = true)
        dao.upsertAchievements(list)
        dao.upsertAgencyState(
            state.copy(
                gems = state.gems + ach.rewardGems,
                reputationExp = state.reputationExp + 50
            )
        )
    }

    suspend fun advanceSimulationTick(tickSeconds: Int) {
        var state = dao.getAgencyState() ?: return
        val talents = dao.getAllTalents().toMutableList()
        val tasks = dao.getAllScheduleTasks().toMutableList()
        val collabs = dao.getAllBrandCollabs().toMutableList()

        val prevDay = state.dayCount
        val totalMinutes = state.minuteOfDay + (tickSeconds * 4)
        val newDay = prevDay + (totalMinutes / 1440)
        val newMinute = totalMinutes % 1440
        val timeLabel = formatClock(newDay, newMinute)

        var coinsDelta = 0L
        var gemsDelta = 0
        var repDelta = 0
        var eventTokensDelta = 0
        var completedTasksCount = 0
        var completedCollabsCount = 0

        // 1. Tick active schedule tasks
        for (i in tasks.indices) {
            val t = tasks[i]
            if (t.isActive && !t.isCompleted) {
                val rem = (t.remainingSeconds - tickSeconds).coerceAtLeast(0)
                if (rem == 0) {
                    val micMult = 1.0 + (state.studioMicLevel - 1) * 0.15
                    val promoMult = 1.0 + (state.crewAllocPromo / 200.0)
                    val earnedCoins = (t.rewardCoins * micMult).toLong()
                    val earnedSubs = (t.rewardSubs * promoMult).toLong()
                    coinsDelta += earnedCoins
                    repDelta += t.rewardExp
                    eventTokensDelta += 25
                    completedTasksCount++

                    val talentIdx = talents.indexOfFirst { it.id == t.talentId }
                    if (talentIdx >= 0) {
                        val tl = talents[talentIdx]
                        val updatedSubs = tl.subscribers + earnedSubs
                        talents[talentIdx] = tl.copy(
                            subscribers = updatedSubs,
                            totalRevenue = tl.totalRevenue + earnedCoins,
                            exp = (tl.exp + 30) % 100,
                            level = tl.level + if (tl.exp + 30 >= 100) 1 else 0,
                            trendHistoryCsv = appendTrend(tl.trendHistoryCsv, updatedSubs)
                        )
                    }
                    tasks[i] = t.copy(
                        remainingSeconds = t.durationSeconds,
                        isActive = false,
                        isCompleted = true
                    )
                    pushLocalAlert(
                        title = "Jadwal Selesai: ${t.title}",
                        message = "Slot ${t.slotLabel} selesai! +$earnedCoins Koin & +$earnedSubs Subscriber.",
                        category = "JADWAL"
                    )
                } else {
                    tasks[i] = t.copy(remainingSeconds = rem)
                }
            }
        }

        // 2. Tick active brand collabs
        for (i in collabs.indices) {
            val c = collabs[i]
            if (c.status == "ACTIVE") {
                val rem = (c.remainingSeconds - tickSeconds).coerceAtLeast(0)
                if (rem == 0) {
                    val mktMult = 1.0 + (state.studioMarketingLevel - 1) * 0.18
                    val earnedCoins = (c.rewardCoins * mktMult).toLong()
                    coinsDelta += earnedCoins
                    gemsDelta += c.rewardGems
                    repDelta += 110
                    eventTokensDelta += 50
                    completedCollabsCount++

                    val tIdx = talents.indexOfFirst { it.id == c.assignedTalentId }
                    if (tIdx >= 0) {
                        val tl = talents[tIdx]
                        val newSubs = tl.subscribers + c.rewardSubs
                        talents[tIdx] = tl.copy(
                            subscribers = newSubs,
                            totalRevenue = tl.totalRevenue + earnedCoins,
                            trendHistoryCsv = appendTrend(tl.trendHistoryCsv, newSubs)
                        )
                    }
                    collabs[i] = c.copy(remainingSeconds = 0, status = "COMPLETED")
                    if (c.id == "collab_neobrew") {
                        unlockCollectionItem("item_merch_neobrew", newDay)
                    }
                    pushLocalAlert(
                        title = "Collab ${c.brandName} Sukses!",
                        message = "Kampanye ${c.productTitle} tuntas! +$earnedCoins Koin & +${c.rewardGems} Gems.",
                        category = "EVENT"
                    )
                } else {
                    collabs[i] = c.copy(remainingSeconds = rem)
                }
            }
        }

        // 3. Daily economy cycle when day increments
        var dailyRev = state.lastDailyRevenue
        var dailyExp = state.lastDailyExpense
        if (newDay > prevDay) {
            val unlocked = talents.filter { it.isUnlocked }
            val totalSubs = unlocked.sumOf { it.subscribers }
            val studioMult = 1.0 + (state.studioStageLevel - 1) * 0.15 + (state.studioMarketingLevel - 1) * 0.12
            dailyRev = ((650L + totalSubs / 25L) * studioMult).toLong()
            dailyExp = (450L + unlocked.size * 180L)
            coinsDelta += (dailyRev - dailyExp)
            // Recover stamina gently each new day
            for (i in talents.indices) {
                if (talents[i].isUnlocked) {
                    val regen = 18 + (state.crewAllocStamina / 5)
                    talents[i] = talents[i].copy(
                        stamina = (talents[i].stamina + regen).coerceAtMost(talents[i].maxStamina),
                        mood = (talents[i].mood + 5).coerceAtMost(100)
                    )
                }
            }
            // Reset completed schedules for the new day
            for (i in tasks.indices) {
                if (tasks[i].isCompleted) {
                    tasks[i] = tasks[i].copy(isCompleted = false, remainingSeconds = tasks[i].durationSeconds)
                }
            }
            // Trigger automatic seasonal event / crew notification occasionally
            if (newDay % 2 == 0) {
                pushLocalAlert(
                    title = "Pembaruan Event & Kru Hari ke-$newDay",
                    message = "Bonus Festival Musim Dingin aktif! Kru ${state.crewName} siap mengejar target mingguan.",
                    category = "KRU"
                )
            }
        }

        // 4. Live simulated fan comment stream
        val selectedTalent = talents.find { it.id == state.selectedTalentId } ?: talents.first()
        if (Random.nextInt(100) < 35) {
            val fanSample = generateAmbientFanComment(selectedTalent.name)
            val superchat = if (Random.nextInt(100) < 20) 100L + Random.nextInt(4) * 50L else 0L
            coinsDelta += superchat
            dao.insertChatMessage(
                ChatMessageEntity(
                    channel = "FAN_STREAM",
                    talentId = selectedTalent.id,
                    senderName = fanSample.first,
                    senderBadge = if (superchat > 0) "SUPERCHAT" else "LIVE",
                    message = fanSample.second,
                    superchatAmount = superchat,
                    timeLabel = timeLabel,
                    isFromPlayer = false
                )
            )
            dao.trimFanStreamChats()
        }

        // 5. Occasional simulated peer chat in Global / Crew lounge
        if (Random.nextInt(100) < 12) {
            val isCrew = Random.nextBoolean()
            val (sender, badge, msg) = if (isCrew) {
                listOf(
                    Triple("Raka Pratama", "Kru", "Jadwal sore lagi optimal banget buat naikin subs!"),
                    Triple("Sinta Lestari", "Kru", "Kualitas audio studio kita makin jernih setelah upgrade."),
                    Triple("Dimas Wijaya", "Kru", "Jangan lupa klaim hadiah tantangan mingguan kalau sudah 8/8!")
                ).random()
            } else {
                listOf(
                    Triple("Produser Kenji", "Top 5", "Ada yang sudah dapat Celeste Astral UR di gacha hari ini?"),
                    Triple("ViviStar_ID", "Agensi Pro", "Collab VoltFizz beneran ngasih banyak star gems!"),
                    Triple("ArifStudio", "Rintisan", "Mode 5x bikin simulasi manajemen berasa super lancar.")
                ).random()
            }
            dao.insertChatMessage(
                ChatMessageEntity(
                    channel = if (isCrew) "CREW_CHAT" else "GLOBAL_LOUNGE",
                    talentId = "",
                    senderName = sender,
                    senderBadge = badge,
                    message = msg,
                    superchatAmount = 0L,
                    timeLabel = timeLabel,
                    isFromPlayer = false
                )
            )
        }

        val newRep = state.reputationExp + repDelta
        val newWeeklyProgress = (state.weeklyChallengeProgress + completedTasksCount + completedCollabsCount)
            .coerceAtMost(state.weeklyChallengeTarget)

        val wasWeeklyDone = state.weeklyChallengeProgress >= state.weeklyChallengeTarget
        val isNowWeeklyDone = newWeeklyProgress >= state.weeklyChallengeTarget
        if (!wasWeeklyDone && isNowWeeklyDone) {
            pushLocalAlert(
                title = "Tantangan Mingguan Kru Tercapai!",
                message = "Selamat! Kru ${state.crewName} menuntaskan target mingguan. Klaim 300 Gems di menu Kru!",
                category = "KRU"
            )
        }

        state = state.copy(
            coins = (state.coins + coinsDelta).coerceAtLeast(0L),
            gems = state.gems + gemsDelta,
            eventTokens = state.eventTokens + eventTokensDelta,
            reputationExp = newRep,
            careerLevel = SeedData.careerRankFor(newRep).level,
            dayCount = newDay,
            minuteOfDay = newMinute,
            totalStreams = state.totalStreams + completedTasksCount,
            weeklyChallengeProgress = newWeeklyProgress,
            lastDailyRevenue = dailyRev,
            lastDailyExpense = dailyExp
        )

        dao.upsertAgencyState(state)
        dao.upsertTalents(talents)
        dao.upsertScheduleTasks(tasks)
        dao.upsertBrandCollabs(collabs)

        // Sync key achievements
        val totalSubsAll = talents.filter { it.isUnlocked }.sumOf { it.subscribers }.toInt()
        val doneCollabs = collabs.count { it.status == "COMPLETED" }
        updateAchievementProgress("ach_first_stream", state.totalStreams)
        updateAchievementProgress("ach_subs_50k", totalSubsAll)
        updateAchievementProgress("ach_collab_master", doneCollabs)
    }

    private suspend fun updateAchievementProgress(id: String, progress: Int) {
        val list = dao.getAllAchievements().toMutableList()
        val idx = list.indexOfFirst { it.id == id }
        if (idx >= 0) {
            val current = list[idx]
            if (progress > current.progress) {
                list[idx] = current.copy(progress = progress.coerceAtMost(current.target))
                dao.upsertAchievements(list)
            }
        }
    }

    private suspend fun unlockCollectionItem(id: String, day: Int) {
        val list = dao.getAllCollectionItems().toMutableList()
        val idx = list.indexOfFirst { it.id == id }
        if (idx >= 0 && !list[idx].isUnlocked) {
            list[idx] = list[idx].copy(isUnlocked = true, unlockedAtDay = day)
            dao.upsertCollectionItems(list)
        }
    }

    private fun appendTrend(csv: String, newValue: Long): String {
        val parts = csv.split(",").filter { it.isNotBlank() }.takeLast(5)
        return (parts + newValue.toString()).joinToString(",")
    }

    private fun formatClock(day: Int, minuteOfDay: Int): String {
        val hh = (minuteOfDay / 60).toString().padStart(2, '0')
        val mm = (minuteOfDay % 60).toString().padStart(2, '0')
        return "H$day • $hh:$mm"
    }

    private fun generateFanReaction(actionLabel: String, talentName: String): Pair<String, String> {
        return when (actionLabel) {
            "Nyanyi" -> "IdolSupporter" to "Suara $talentName merdu banget!! Auto clip dan share ke teman!"
            "Q&A" -> "KopiPagiFans" to "Makasih sudah baca pertanyaan aku kak $talentName, lucu banget jawabannya!"
            "Hype" -> "CyberWota" to "LETSGOOO $talentName!! Hype chat meledak!!"
            else -> "LoyalViewer" to "Bercandaan $talentName selalu bikin mood balik lagi!"
        }
    }

    private fun generateAmbientFanComment(talentName: String): Pair<String, String> {
        val fans = listOf("KitsuneID", "SoraChan_Fans", "CyberNeko", "RamenLover", "BintangMalam", "WibuSantuy")
        val msgs = listOf(
            "Halo $talentName! Baru pulang kerja langsung nonton stream.",
            "Kapan collab lagi bareng talent lain di VStar?",
            "Kualitas audio hari ini jernih banget!",
            "Semangat ngejar target subscriber minggu ini!",
            "Lagu kemarin masih muter terus di kepala nih~"
        )
        return fans.random() to msgs.random()
    }
}
