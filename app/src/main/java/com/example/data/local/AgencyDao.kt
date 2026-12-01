package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface AgencyDao {

    @Query("SELECT * FROM agency_state WHERE id = 1")
    fun observeAgencyState(): Flow<AgencyStateEntity?>

    @Query("SELECT * FROM agency_state WHERE id = 1")
    suspend fun getAgencyState(): AgencyStateEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAgencyState(state: AgencyStateEntity)

    @Query("SELECT * FROM talents ORDER BY isUnlocked DESC, subscribers DESC")
    fun observeTalents(): Flow<List<TalentEntity>>

    @Query("SELECT * FROM talents")
    suspend fun getAllTalents(): List<TalentEntity>

    @Query("SELECT * FROM talents WHERE id = :id")
    suspend fun getTalentById(id: String): TalentEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertTalents(talents: List<TalentEntity>)

    @Update
    suspend fun updateTalent(talent: TalentEntity)

    @Query("SELECT * FROM schedule_tasks ORDER BY id ASC")
    fun observeScheduleTasks(): Flow<List<ScheduleTaskEntity>>

    @Query("SELECT * FROM schedule_tasks")
    suspend fun getAllScheduleTasks(): List<ScheduleTaskEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertScheduleTask(task: ScheduleTaskEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertScheduleTasks(tasks: List<ScheduleTaskEntity>)

    @Query("SELECT * FROM chat_messages ORDER BY id DESC LIMIT 120")
    fun observeRecentChats(): Flow<List<ChatMessageEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertChatMessage(message: ChatMessageEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertChatMessages(messages: List<ChatMessageEntity>)

    @Query("DELETE FROM chat_messages WHERE channel = 'FAN_STREAM' AND id NOT IN (SELECT id FROM chat_messages WHERE channel = 'FAN_STREAM' ORDER BY id DESC LIMIT 40)")
    suspend fun trimFanStreamChats()

    @Query("SELECT * FROM brand_collabs ORDER BY minSubsRequired ASC")
    fun observeBrandCollabs(): Flow<List<BrandCollabEntity>>

    @Query("SELECT * FROM brand_collabs")
    suspend fun getAllBrandCollabs(): List<BrandCollabEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertBrandCollabs(collabs: List<BrandCollabEntity>)

    @Update
    suspend fun updateBrandCollab(collab: BrandCollabEntity)

    @Query("SELECT * FROM crew_members ORDER BY powerScore DESC")
    fun observeCrewMembers(): Flow<List<CrewMemberEntity>>

    @Query("SELECT * FROM crew_members")
    suspend fun getAllCrewMembers(): List<CrewMemberEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertCrewMembers(members: List<CrewMemberEntity>)

    @Query("SELECT * FROM achievements ORDER BY isClaimed ASC, id ASC")
    fun observeAchievements(): Flow<List<AchievementEntity>>

    @Query("SELECT * FROM achievements")
    suspend fun getAllAchievements(): List<AchievementEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAchievements(achievements: List<AchievementEntity>)

    @Query("SELECT * FROM collection_items ORDER BY isUnlocked DESC, rarity DESC")
    fun observeCollectionItems(): Flow<List<CollectionItemEntity>>

    @Query("SELECT * FROM collection_items")
    suspend fun getAllCollectionItems(): List<CollectionItemEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertCollectionItems(items: List<CollectionItemEntity>)

    @Query("SELECT * FROM notification_logs ORDER BY id DESC LIMIT 50")
    fun observeNotificationLogs(): Flow<List<NotificationLogEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNotificationLog(log: NotificationLogEntity)

    @Query("UPDATE notification_logs SET isRead = 1")
    suspend fun markAllNotificationsRead()
}
