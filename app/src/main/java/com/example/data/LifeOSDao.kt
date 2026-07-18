package com.example.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface LifeOSDao {

    // Document Queries
    @Query("SELECT * FROM documents ORDER BY createdAt DESC")
    fun getAllDocuments(): Flow<List<DocumentEntity>>

    @Query("SELECT * FROM documents WHERE id = :id")
    suspend fun getDocumentById(id: Int): DocumentEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDocument(document: DocumentEntity): Long

    @Update
    suspend fun updateDocument(document: DocumentEntity)

    @Delete
    suspend fun deleteDocument(document: DocumentEntity)

    // Insight Queries
    @Query("SELECT * FROM insights ORDER BY createdAt DESC")
    fun getAllInsights(): Flow<List<InsightEntity>>

    @Query("SELECT * FROM insights WHERE documentId = :documentId ORDER BY createdAt DESC")
    fun getInsightsForDocument(documentId: Int): Flow<List<InsightEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertInsight(insight: InsightEntity): Long

    @Update
    suspend fun updateInsight(insight: InsightEntity)

    @Delete
    suspend fun deleteInsight(insight: InsightEntity)

    // Learning Task Queries
    @Query("SELECT * FROM learning_tasks ORDER BY dueDate ASC, createdAt DESC")
    fun getAllLearningTasks(): Flow<List<LearningTaskEntity>>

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

    // Daily Check-in Queries
    @Query("SELECT * FROM daily_check_ins WHERE date = :date LIMIT 1")
    suspend fun getDailyCheckInForDate(date: String): DailyCheckInEntity?

    @Query("SELECT * FROM daily_check_ins ORDER BY date DESC")
    fun getAllDailyCheckIns(): Flow<List<DailyCheckInEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDailyCheckIn(checkIn: DailyCheckInEntity): Long
}
