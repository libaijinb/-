package com.example.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface LifeOSDao {

    // Document Queries
    @Query("SELECT * FROM documents ORDER BY createdAt DESC")
    fun getAllDocuments(): Flow<List<DocumentEntity>>

    @Query("SELECT * FROM documents WHERE id = :id")
    suspend fun getDocumentById(id: Int): DocumentEntity?

    @Query("SELECT * FROM documents WHERE mdPath = :path LIMIT 1")
    suspend fun getDocumentByMdPath(path: String): DocumentEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDocument(document: DocumentEntity): Long

    @Update
    suspend fun updateDocument(document: DocumentEntity)

    @Delete
    suspend fun deleteDocument(document: DocumentEntity)

    @Query("SELECT * FROM study_artifacts WHERE sourceDocumentId = :documentId LIMIT 1")
    suspend fun getStudyArtifact(documentId: Int): StudyArtifactEntity?

    @Query("SELECT * FROM study_artifacts WHERE sourceDocumentId = :documentId LIMIT 1")
    fun observeStudyArtifact(documentId: Int): Flow<StudyArtifactEntity?>

    @Upsert
    suspend fun upsertStudyArtifact(artifact: StudyArtifactEntity)

    @Query("DELETE FROM study_artifacts WHERE sourceDocumentId = :documentId")
    suspend fun deleteStudyArtifact(documentId: Int)

    // Insight Queries
    @Query("SELECT * FROM insights ORDER BY createdAt DESC")
    fun getAllInsights(): Flow<List<InsightEntity>>

    @Query("SELECT * FROM insights WHERE documentId = :documentId ORDER BY createdAt DESC")
    fun getInsightsForDocument(documentId: Int): Flow<List<InsightEntity>>

    @Query("SELECT * FROM insights WHERE documentId = :documentId ORDER BY createdAt DESC")
    suspend fun getInsightsForDocumentOnce(documentId: Int): List<InsightEntity>

    @Query("SELECT * FROM insights WHERE id = :id LIMIT 1")
    suspend fun getInsightById(id: Int): InsightEntity?

    @Query("SELECT * FROM insights WHERE mdPath = :path LIMIT 1")
    suspend fun getInsightByMdPath(path: String): InsightEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertInsight(insight: InsightEntity): Long

    @Update
    suspend fun updateInsight(insight: InsightEntity)

    @Delete
    suspend fun deleteInsight(insight: InsightEntity)

    @Query("DELETE FROM knowledge_links WHERE (sourceType = :type AND sourceId = :id) OR (targetType = :type AND targetId = :id)")
    suspend fun deleteKnowledgeLinksForEntity(type: String, id: Int)

    @Query("DELETE FROM daily_workspace_items WHERE itemType = :itemType AND itemId = :itemId")
    suspend fun deleteDailyWorkspaceItemsForEntity(itemType: String, itemId: Int)

    // Learning Task Queries
    @Query("SELECT * FROM learning_tasks ORDER BY dueDate ASC, createdAt DESC")
    fun getAllLearningTasks(): Flow<List<LearningTaskEntity>>

    @Query("SELECT * FROM learning_tasks WHERE id = :id LIMIT 1")
    suspend fun getLearningTaskById(id: Int): LearningTaskEntity?

    @Query("SELECT * FROM learning_tasks WHERE mdPath = :path LIMIT 1")
    suspend fun getLearningTaskByMdPath(path: String): LearningTaskEntity?

    @Query("SELECT * FROM learning_tasks WHERE linkedDocId = :documentId ORDER BY createdAt DESC")
    suspend fun getLearningTasksForDocument(documentId: Int): List<LearningTaskEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLearningTask(task: LearningTaskEntity): Long

    @Update
    suspend fun updateLearningTask(task: LearningTaskEntity)

    @Delete
    suspend fun deleteLearningTask(task: LearningTaskEntity)

    // Coaching Message Queries
    @Query("SELECT * FROM coaching_messages WHERE documentId = :documentId ORDER BY createdAt ASC")
    fun getCoachingMessagesForDocument(documentId: Int): Flow<List<CoachingMessageEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCoachingMessage(message: CoachingMessageEntity): Long

    @Query("DELETE FROM coaching_messages WHERE documentId = :documentId")
    suspend fun clearCoachingMessagesForDocument(documentId: Int)

    @Query("SELECT id FROM coaching_messages WHERE documentId = :documentId")
    suspend fun getCoachingMessageIdsForDocument(documentId: Int): List<Int>

    // Daily Check-in Queries
    @Query("SELECT * FROM daily_check_ins WHERE date = :date LIMIT 1")
    suspend fun getDailyCheckInForDate(date: String): DailyCheckInEntity?

    @Query("SELECT * FROM daily_check_ins ORDER BY date DESC")
    fun getAllDailyCheckIns(): Flow<List<DailyCheckInEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDailyCheckIn(checkIn: DailyCheckInEntity): Long

    @Query("SELECT * FROM habits WHERE isActive = 1 ORDER BY createdAt DESC")
    fun getActiveHabits(): Flow<List<HabitEntity>>

    @Query("SELECT * FROM habits WHERE id = :id LIMIT 1")
    suspend fun getHabitById(id: Int): HabitEntity?

    @Query("SELECT * FROM habits WHERE mdPath = :path LIMIT 1")
    suspend fun getHabitByMdPath(path: String): HabitEntity?

    @Query("SELECT * FROM habits WHERE sourceDocumentId = :documentId ORDER BY createdAt DESC")
    suspend fun getHabitsForDocument(documentId: Int): List<HabitEntity>

    @Query("SELECT * FROM habits WHERE sourceInsightId = :insightId ORDER BY createdAt DESC")
    suspend fun getHabitsForInsight(insightId: Int): List<HabitEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHabit(habit: HabitEntity): Long

    @Update
    suspend fun updateHabit(habit: HabitEntity)

    @Delete
    suspend fun deleteHabit(habit: HabitEntity)

    @Query("SELECT * FROM habit_check_ins ORDER BY date DESC, createdAt DESC")
    fun getAllHabitCheckIns(): Flow<List<HabitCheckInEntity>>

    @Query("SELECT * FROM habit_check_ins WHERE habitId = :habitId AND date = :date LIMIT 1")
    suspend fun getHabitCheckIn(habitId: Int, date: String): HabitCheckInEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHabitCheckIn(checkIn: HabitCheckInEntity): Long

    @Delete
    suspend fun deleteHabitCheckIn(checkIn: HabitCheckInEntity)

    @Query("DELETE FROM habit_check_ins WHERE habitId = :habitId")
    suspend fun deleteHabitCheckInsForHabit(habitId: Int)

    @Query("SELECT * FROM knowledge_links ORDER BY createdAt DESC")
    fun getAllKnowledgeLinks(): Flow<List<KnowledgeLinkEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertKnowledgeLink(link: KnowledgeLinkEntity): Long

    @Delete
    suspend fun deleteKnowledgeLink(link: KnowledgeLinkEntity)

    @Query("SELECT * FROM life_domains WHERE isActive = 1 ORDER BY sortOrder, name")
    fun getActiveLifeDomains(): Flow<List<LifeDomainEntity>>

    @Query("SELECT * FROM life_domains ORDER BY sortOrder, name")
    suspend fun getLifeDomainsOnce(): List<LifeDomainEntity>

    @Upsert
    suspend fun upsertLifeDomain(domain: LifeDomainEntity)

    @Upsert
    suspend fun upsertLifeDomains(domains: List<LifeDomainEntity>)

    @Query("DELETE FROM life_domains WHERE id = :id")
    suspend fun deleteLifeDomainById(id: String)

    @Query("SELECT * FROM daily_workspace_items WHERE date = :date ORDER BY isInWorkspace DESC, sortOrder, addedAt")
    fun getDailyWorkspaceItems(date: String): Flow<List<DailyWorkspaceItemEntity>>

    @Query("SELECT * FROM daily_workspace_items WHERE date = :date ORDER BY isInWorkspace DESC, sortOrder, addedAt")
    suspend fun getDailyWorkspaceItemsOnce(date: String): List<DailyWorkspaceItemEntity>

    @Upsert
    suspend fun upsertDailyWorkspaceItem(item: DailyWorkspaceItemEntity)

    @Upsert
    suspend fun upsertDailyWorkspaceItems(items: List<DailyWorkspaceItemEntity>)

    @Query("DELETE FROM daily_workspace_items WHERE date = :date AND itemType = :itemType AND itemId = :itemId")
    suspend fun deleteDailyWorkspaceItem(date: String, itemType: String, itemId: Int)

    @Query("DELETE FROM daily_workspace_items WHERE date = :date")
    suspend fun clearDailyWorkspace(date: String)
}
