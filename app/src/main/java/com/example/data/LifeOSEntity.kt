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
    val createdAt: Long = System.currentTimeMillis()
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
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "learning_tasks")
data class LearningTaskEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val description: String,
    val linkedDocId: Int,
    val isCompleted: Boolean = false,
    val dueDate: String, // YYYY-MM-DD
    val createdAt: Long = System.currentTimeMillis()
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
    val createdAt: Long = System.currentTimeMillis()
)
