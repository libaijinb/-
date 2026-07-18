package com.example.data

import kotlinx.coroutines.flow.Flow

class LifeOSRepository(private val dao: LifeOSDao) {

    val allDocuments: Flow<List<DocumentEntity>> = dao.getAllDocuments()
    val allInsights: Flow<List<InsightEntity>> = dao.getAllInsights()
    val allLearningTasks: Flow<List<LearningTaskEntity>> = dao.getAllLearningTasks()
    val allDailyCheckIns: Flow<List<DailyCheckInEntity>> = dao.getAllDailyCheckIns()

    suspend fun getDocumentById(id: Int): DocumentEntity? = dao.getDocumentById(id)

    suspend fun insertDocument(document: DocumentEntity): Long = dao.insertDocument(document)
    
    suspend fun updateDocument(document: DocumentEntity) = dao.updateDocument(document)

    suspend fun deleteDocument(document: DocumentEntity) = dao.deleteDocument(document)

    fun getInsightsForDocument(documentId: Int): Flow<List<InsightEntity>> =
        dao.getInsightsForDocument(documentId)

    suspend fun insertInsight(insight: InsightEntity): Long = dao.insertInsight(insight)

    suspend fun updateInsight(insight: InsightEntity) = dao.updateInsight(insight)

    suspend fun deleteInsight(insight: InsightEntity) = dao.deleteInsight(insight)

    suspend fun insertLearningTask(task: LearningTaskEntity): Long = dao.insertLearningTask(task)

    suspend fun updateLearningTask(task: LearningTaskEntity) = dao.updateLearningTask(task)

    suspend fun deleteLearningTask(task: LearningTaskEntity) = dao.deleteLearningTask(task)

    fun getCoachingMessagesForDocument(documentId: Int): Flow<List<CoachingMessageEntity>> =
        dao.getCoachingMessagesForDocument(documentId)

    suspend fun insertCoachingMessage(message: CoachingMessageEntity): Long =
        dao.insertCoachingMessage(message)

    suspend fun clearCoachingMessagesForDocument(documentId: Int) =
        dao.clearCoachingMessagesForDocument(documentId)

    suspend fun getDailyCheckInForDate(date: String): DailyCheckInEntity? =
        dao.getDailyCheckInForDate(date)

    suspend fun insertDailyCheckIn(checkIn: DailyCheckInEntity): Long =
        dao.insertDailyCheckIn(checkIn)
}
