package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "agency_state")
data class AgencyStateEntity(
    @PrimaryKey val id: Int = 1,
    val producerName: String = "Produser Aria",
    val agencyName: String = "VStar Studio",
    val coins: Long = 15000L,
    val gems: Int = 1600,
    val eventTokens: Int = 120,
    val reputationExp: Int = 120,
    val careerLevel: Int = 1,
    val dayCount: Int = 1,
    val minuteOfDay: Int = 540, // 09:00
    val speedMultiplier: Int = 1, // 1, 2, 5
    val studioMicLevel: Int = 1,
    val studioStageLevel: Int = 1,
    val studioMarketingLevel: Int = 1,
    val totalStreams: Int = 3,
    val totalSuperchats: Long = 1250L,
    val gachaPullCount: Int = 0,
    val gachaPityCounter: Int = 0,
    val selectedTalentId: String = "talent_kiana",
    val crewName: String = "AstraNova Guild",
    val crewStrategy: String = "Ekspansi Agresif",
    val crewAllocPromo: Int = 40,
    val crewAllocStamina: Int = 30,
    val crewAllocTraining: Int = 30,
    val weeklyChallengeProgress: Int = 2,
    val weeklyChallengeTarget: Int = 8,
    val weeklyChallengeClaimed: Boolean = false,
    val eventMissionClaimedTier: Int = 0,
    val notificationsEnabled: Boolean = true,
    val lastDailyRevenue: Long = 1800L,
    val lastDailyExpense: Long = 750L
)

@Entity(tableName = "talents")
data class TalentEntity(
    @PrimaryKey val id: String,
    val name: String,
    val title: String,
    val rarity: String, // "R", "SR", "SSR", "UR"
    val archetype: String,
    val bio: String,
    val voiceStat: Int,
    val gamingStat: Int,
    val charismaStat: Int,
    val varietyStat: Int,
    val stamina: Int,
    val maxStamina: Int,
    val mood: Int,
    val subscribers: Long,
    val peakCcv: Int,
    val totalRevenue: Long,
    val level: Int,
    val exp: Int,
    val dupes: Int,
    val isUnlocked: Boolean,
    val accentHex: Long,
    val portraitKey: String,
    val trendHistoryCsv: String
)

@Entity(tableName = "schedule_tasks")
data class ScheduleTaskEntity(
    @PrimaryKey val id: String,
    val talentId: String,
    val slotLabel: String, // "Pagi", "Siang", "Sore", "Malam"
    val activityType: String,
    val title: String,
    val durationSeconds: Int,
    val remainingSeconds: Int,
    val rewardCoins: Long,
    val rewardSubs: Long,
    val rewardExp: Int,
    val staminaCost: Int,
    val isActive: Boolean,
    val isCompleted: Boolean
)

@Entity(tableName = "chat_messages")
data class ChatMessageEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val channel: String, // "FAN_STREAM", "GLOBAL_LOUNGE", "CREW_CHAT"
    val talentId: String,
    val senderName: String,
    val senderBadge: String,
    val message: String,
    val superchatAmount: Long,
    val timeLabel: String,
    val isFromPlayer: Boolean
)

@Entity(tableName = "brand_collabs")
data class BrandCollabEntity(
    @PrimaryKey val id: String,
    val brandName: String,
    val productTitle: String,
    val category: String,
    val description: String,
    val minSubsRequired: Long,
    val durationSeconds: Int,
    val remainingSeconds: Int,
    val rewardCoins: Long,
    val rewardGems: Int,
    val rewardSubs: Long,
    val status: String, // "AVAILABLE", "ACTIVE", "COMPLETED"
    val assignedTalentId: String?
)

@Entity(tableName = "crew_members")
data class CrewMemberEntity(
    @PrimaryKey val id: String,
    val name: String,
    val role: String,
    val specialty: String,
    val powerScore: Int,
    val morale: Int,
    val allocatedResource: String,
    val badgeTag: String
)

@Entity(tableName = "achievements")
data class AchievementEntity(
    @PrimaryKey val id: String,
    val title: String,
    val description: String,
    val category: String,
    val progress: Int,
    val target: Int,
    val rewardGems: Int,
    val isClaimed: Boolean
)

@Entity(tableName = "collection_items")
data class CollectionItemEntity(
    @PrimaryKey val id: String,
    val name: String,
    val category: String,
    val rarity: String,
    val description: String,
    val isUnlocked: Boolean,
    val unlockedAtDay: Int
)

@Entity(tableName = "notification_logs")
data class NotificationLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val message: String,
    val category: String, // "JADWAL", "EVENT", "KRU"
    val timeLabel: String,
    val isRead: Boolean
)
