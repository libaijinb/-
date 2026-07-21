package com.example

import android.app.Application
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.DailyWorkspaceItemEntity
import com.example.data.DocumentEntity
import com.example.data.HabitCheckInEntity
import com.example.data.HabitEntity
import com.example.data.InsightEntity
import com.example.data.KnowledgeLinkEntity
import com.example.data.LearningTaskEntity
import com.example.data.LifeOSDatabase
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class ContentDeletionDaoTest {
    private lateinit var database: LifeOSDatabase

    @Before
    fun setUp() {
        val application = ApplicationProvider.getApplicationContext<Application>()
        database = Room.inMemoryDatabaseBuilder(application, LifeOSDatabase::class.java)
            .allowMainThreadQueries()
            .build()
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun `deletion queries find dependents and remove cross feature traces`() = runTest {
        val dao = database.lifeOSDao()
        val documentId = dao.insertDocument(
            DocumentEntity(
                title = "Temporary note",
                content = "Body",
                summary = "",
                domains = "Career",
                cognitiveLevel = "INSIGHT",
                mdPath = "04-Knowledge/Notes/temp.md"
            )
        ).toInt()
        val insightId = dao.insertInsight(
            InsightEntity(
                documentId = documentId,
                content = "Temporary insight",
                domains = "Career",
                cognitiveLevel = "INSIGHT",
                mdPath = "04-Knowledge/Notes/insight-temp.md"
            )
        ).toInt()
        val actionId = dao.insertLearningTask(
            LearningTaskEntity(
                title = "Temporary action",
                description = "Do it",
                linkedDocId = documentId,
                dueDate = "2026-07-21",
                mdPath = "02-Actions/temp.md"
            )
        ).toInt()
        val habitId = dao.insertHabit(
            HabitEntity(
                title = "Temporary habit",
                sourceDocumentId = documentId,
                sourceInsightId = insightId,
                mdPath = "03-Habits/temp.md"
            )
        ).toInt()
        dao.insertHabitCheckIn(HabitCheckInEntity(habitId = habitId, date = "2026-07-21"))
        dao.insertKnowledgeLink(
            KnowledgeLinkEntity(
                sourceType = "insight",
                sourceId = insightId,
                targetType = "document",
                targetId = documentId,
                relation = "来源于"
            )
        )
        dao.upsertDailyWorkspaceItem(DailyWorkspaceItemEntity("2026-07-20", "insight", insightId))
        dao.upsertDailyWorkspaceItem(DailyWorkspaceItemEntity("2026-07-21", "insight", insightId))

        assertEquals(listOf(insightId), dao.getInsightsForDocumentOnce(documentId).map { it.id })
        assertEquals(listOf(actionId), dao.getLearningTasksForDocument(documentId).map { it.id })
        assertEquals(listOf(habitId), dao.getHabitsForDocument(documentId).map { it.id })
        assertEquals(listOf(habitId), dao.getHabitsForInsight(insightId).map { it.id })

        dao.deleteKnowledgeLinksForEntity("insight", insightId)
        dao.deleteDailyWorkspaceItemsForEntity("insight", insightId)
        dao.deleteHabitCheckInsForHabit(habitId)

        assertTrue(dao.getAllKnowledgeLinks().first().isEmpty())
        assertTrue(dao.getDailyWorkspaceItemsOnce("2026-07-20").isEmpty())
        assertTrue(dao.getDailyWorkspaceItemsOnce("2026-07-21").isEmpty())
        assertTrue(dao.getAllHabitCheckIns().first().isEmpty())
    }
}
