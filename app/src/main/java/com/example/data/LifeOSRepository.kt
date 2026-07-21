package com.example.data

import kotlinx.coroutines.flow.Flow

class LifeOSRepository(private val dao: LifeOSDao) {

    val allDocuments: Flow<List<DocumentEntity>> = dao.getAllDocuments()
    val allInsights: Flow<List<InsightEntity>> = dao.getAllInsights()
    val allLearningTasks: Flow<List<LearningTaskEntity>> = dao.getAllLearningTasks()
    val allDailyCheckIns: Flow<List<DailyCheckInEntity>> = dao.getAllDailyCheckIns()
    val activeHabits: Flow<List<HabitEntity>> = dao.getActiveHabits()
    val allHabitCheckIns: Flow<List<HabitCheckInEntity>> = dao.getAllHabitCheckIns()
    val allKnowledgeLinks: Flow<List<KnowledgeLinkEntity>> = dao.getAllKnowledgeLinks()
    val activeLifeDomains: Flow<List<LifeDomainEntity>> = dao.getActiveLifeDomains()

    suspend fun getDocumentById(id: Int): DocumentEntity? = dao.getDocumentById(id)
    suspend fun getDocumentByMdPath(path: String): DocumentEntity? = dao.getDocumentByMdPath(path)

    suspend fun insertDocument(document: DocumentEntity): Long = dao.insertDocument(document)
    
    suspend fun updateDocument(document: DocumentEntity) = dao.updateDocument(document)

    suspend fun deleteDocument(document: DocumentEntity) = dao.deleteDocument(document)

    suspend fun getStudyArtifact(documentId: Int): StudyArtifactEntity? = dao.getStudyArtifact(documentId)
    fun observeStudyArtifact(documentId: Int): Flow<StudyArtifactEntity?> = dao.observeStudyArtifact(documentId)
    suspend fun upsertStudyArtifact(artifact: StudyArtifactEntity) = dao.upsertStudyArtifact(artifact)
    suspend fun deleteStudyArtifact(documentId: Int) = dao.deleteStudyArtifact(documentId)

    fun getInsightsForDocument(documentId: Int): Flow<List<InsightEntity>> =
        dao.getInsightsForDocument(documentId)

    suspend fun getInsightsForDocumentOnce(documentId: Int): List<InsightEntity> =
        dao.getInsightsForDocumentOnce(documentId)

    suspend fun insertInsight(insight: InsightEntity): Long = dao.insertInsight(insight)
    suspend fun getInsightById(id: Int): InsightEntity? = dao.getInsightById(id)
    suspend fun getInsightByMdPath(path: String): InsightEntity? = dao.getInsightByMdPath(path)

    suspend fun updateInsight(insight: InsightEntity) = dao.updateInsight(insight)

    suspend fun deleteInsight(insight: InsightEntity) = dao.deleteInsight(insight)

    suspend fun deleteKnowledgeLinksForEntity(type: String, id: Int) =
        dao.deleteKnowledgeLinksForEntity(type, id)

    suspend fun deleteDailyWorkspaceItemsForEntity(itemType: String, itemId: Int) =
        dao.deleteDailyWorkspaceItemsForEntity(itemType, itemId)

    suspend fun insertLearningTask(task: LearningTaskEntity): Long = dao.insertLearningTask(task)
    suspend fun getLearningTaskById(id: Int): LearningTaskEntity? = dao.getLearningTaskById(id)
    suspend fun getLearningTaskByMdPath(path: String): LearningTaskEntity? = dao.getLearningTaskByMdPath(path)
    suspend fun getLearningTasksForDocument(documentId: Int): List<LearningTaskEntity> =
        dao.getLearningTasksForDocument(documentId)

    suspend fun updateLearningTask(task: LearningTaskEntity) = dao.updateLearningTask(task)

    suspend fun deleteLearningTask(task: LearningTaskEntity) = dao.deleteLearningTask(task)

    fun getCoachingMessagesForDocument(documentId: Int): Flow<List<CoachingMessageEntity>> =
        dao.getCoachingMessagesForDocument(documentId)

    suspend fun insertCoachingMessage(message: CoachingMessageEntity): Long =
        dao.insertCoachingMessage(message)

    suspend fun clearCoachingMessagesForDocument(documentId: Int) =
        dao.clearCoachingMessagesForDocument(documentId)

    suspend fun getCoachingMessageIdsForDocument(documentId: Int): List<Int> =
        dao.getCoachingMessageIdsForDocument(documentId)

    suspend fun getDailyCheckInForDate(date: String): DailyCheckInEntity? =
        dao.getDailyCheckInForDate(date)

    suspend fun insertDailyCheckIn(checkIn: DailyCheckInEntity): Long =
        dao.insertDailyCheckIn(checkIn)

    suspend fun insertHabit(habit: HabitEntity): Long = dao.insertHabit(habit)
    suspend fun getHabitById(id: Int): HabitEntity? = dao.getHabitById(id)
    suspend fun getHabitByMdPath(path: String): HabitEntity? = dao.getHabitByMdPath(path)
    suspend fun getHabitsForDocument(documentId: Int): List<HabitEntity> =
        dao.getHabitsForDocument(documentId)
    suspend fun getHabitsForInsight(insightId: Int): List<HabitEntity> =
        dao.getHabitsForInsight(insightId)
    suspend fun updateHabit(habit: HabitEntity) = dao.updateHabit(habit)
    suspend fun deleteHabit(habit: HabitEntity) = dao.deleteHabit(habit)
    suspend fun getHabitCheckIn(habitId: Int, date: String): HabitCheckInEntity? =
        dao.getHabitCheckIn(habitId, date)
    suspend fun insertHabitCheckIn(checkIn: HabitCheckInEntity): Long = dao.insertHabitCheckIn(checkIn)
    suspend fun deleteHabitCheckIn(checkIn: HabitCheckInEntity) = dao.deleteHabitCheckIn(checkIn)
    suspend fun deleteHabitCheckInsForHabit(habitId: Int) = dao.deleteHabitCheckInsForHabit(habitId)
    suspend fun insertKnowledgeLink(link: KnowledgeLinkEntity): Long = dao.insertKnowledgeLink(link)
    suspend fun deleteKnowledgeLink(link: KnowledgeLinkEntity) = dao.deleteKnowledgeLink(link)
    suspend fun getLifeDomainsOnce(): List<LifeDomainEntity> = dao.getLifeDomainsOnce()
    suspend fun upsertLifeDomain(domain: LifeDomainEntity) = dao.upsertLifeDomain(domain)
    suspend fun upsertLifeDomains(domains: List<LifeDomainEntity>) = dao.upsertLifeDomains(domains)
    suspend fun deleteLifeDomainById(id: String) = dao.deleteLifeDomainById(id)
    fun getDailyWorkspaceItems(date: String): Flow<List<DailyWorkspaceItemEntity>> =
        dao.getDailyWorkspaceItems(date)
    suspend fun getDailyWorkspaceItemsOnce(date: String): List<DailyWorkspaceItemEntity> =
        dao.getDailyWorkspaceItemsOnce(date)
    suspend fun upsertDailyWorkspaceItem(item: DailyWorkspaceItemEntity) =
        dao.upsertDailyWorkspaceItem(item)
    suspend fun upsertDailyWorkspaceItems(items: List<DailyWorkspaceItemEntity>) =
        dao.upsertDailyWorkspaceItems(items)
    suspend fun deleteDailyWorkspaceItem(date: String, itemType: String, itemId: Int) =
        dao.deleteDailyWorkspaceItem(date, itemType, itemId)
    suspend fun clearDailyWorkspace(date: String) = dao.clearDailyWorkspace(date)
}
