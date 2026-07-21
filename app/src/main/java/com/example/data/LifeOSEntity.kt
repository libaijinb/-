package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "documents")
data class DocumentEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val content: String,
    val summary: String,
    val domains: String, // Comma separated, e.g. "Programming, Career"
    val cognitiveLevel: String, // FACT, INSIGHT, PRINCIPLE, MODEL
    val terminologyJson: String? = null,
    val language: String = "中文",
    val coreDebates: String? = null,
    val actionableSteps: String? = null,
    val isFlashNote: Boolean = false,
    val createdAt: Long = System.currentTimeMillis(),
    val mdPath: String? = null,
    val sourceLabel: String? = null,
    val status: String = "active",
    val primaryDomainId: String = "",
    val secondaryDomainIds: String = "",
    val sourceAttachmentPath: String? = null,
    val sourceMimeType: String? = null,
    val sourceSha256: String? = null,
    val sourceParseVersion: Int = 1
)

@Entity(tableName = "study_artifacts")
data class StudyArtifactEntity(
    @PrimaryKey val sourceDocumentId: Int,
    val sourceAttachmentPath: String,
    val sourceDigest: String,
    val mindmapMarkdownPath: String? = null,
    val reviewHtmlPath: String? = null,
    val status: String = "idle",
    val coveragePercent: Int = 0,
    val missingSourceAnchors: String = "",
    val sourceIndex: String = "",
    val errorMessage: String? = null,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "insights")
data class InsightEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val documentId: Int, // Refers to DocumentEntity
    val content: String,
    val domains: String,
    val cognitiveLevel: String, // FACT, INSIGHT, PRINCIPLE, MODEL
    val isConfirmed: Boolean = false, // True if user confirmed Principle Candidate -> Confirmed Principle
    val confidence: Float = 1.0f,
    val createdAt: Long = System.currentTimeMillis(),
    val aiActionGuide: String? = null,
    val mdPath: String? = null,
    val sourceLabel: String? = null,
    val primaryDomainId: String = "",
    val secondaryDomainIds: String = ""
)

@Entity(tableName = "learning_tasks")
data class LearningTaskEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val description: String,
    val linkedDocId: Int,
    val isCompleted: Boolean = false,
    val dueDate: String, // YYYY-MM-DD
    val createdAt: Long = System.currentTimeMillis(),
    val domains: String = "",
    val priority: Int = 2,
    val estimatedMinutes: Int = 10,
    val mdPath: String? = null,
    val primaryDomainId: String = "",
    val secondaryDomainIds: String = ""
)

@Entity(tableName = "coaching_messages")
data class CoachingMessageEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val documentId: Int, // The document the coaching session is about
    val role: String, // "user" or "model"
    val content: String,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "daily_check_ins")
data class DailyCheckInEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val date: String, // YYYY-MM-DD
    val reflectionText: String,
    val coachFeedback: String,
    val isCompleted: Boolean = false,
    val createdAt: Long = System.currentTimeMillis(),
    val mdPath: String? = null
)

@Entity(tableName = "habits")
data class HabitEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val description: String = "",
    val domains: String = "学习与成长",
    val frequency: String = "daily",
    val targetCount: Int = 1,
    val sourceDocumentId: Int? = null,
    val sourceInsightId: Int? = null,
    val isActive: Boolean = true,
    val createdAt: Long = System.currentTimeMillis(),
    val mdPath: String? = null,
    val primaryDomainId: String = "",
    val secondaryDomainIds: String = ""
)

@Entity(tableName = "habit_check_ins")
data class HabitCheckInEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val habitId: Int,
    val date: String,
    val note: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "knowledge_links")
data class KnowledgeLinkEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val sourceType: String,
    val sourceId: Int,
    val targetType: String,
    val targetId: Int,
    val relation: String,
    val sourcePath: String? = null,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "life_domains")
data class LifeDomainEntity(
    @PrimaryKey val id: String,
    val name: String,
    val aliases: String = "",
    val sortOrder: Int = 0,
    val isActive: Boolean = true,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "daily_workspace_items",
    primaryKeys = ["date", "itemType", "itemId"]
)
data class DailyWorkspaceItemEntity(
    val date: String,
    val itemType: String,
    val itemId: Int,
    val isInWorkspace: Boolean = false,
    val sortOrder: Int = 0,
    val addedAt: Long = System.currentTimeMillis()
)
