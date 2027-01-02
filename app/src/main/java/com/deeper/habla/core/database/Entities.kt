package com.deeper.habla.core.database

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "lessons")
data class LessonEntity(
    @PrimaryKey val id: String,
    val level: String,
    val unitIndex: Int,
    val lessonIndex: Int,
    val titleAr: String,
    val objectiveAr: String,
    val grammarNoteAr: String,
    val estimatedMinutes: Int,
    val contentVersion: Int,
)

@Entity(
    tableName = "content_items",
    foreignKeys = [ForeignKey(
        entity = LessonEntity::class,
        parentColumns = ["id"],
        childColumns = ["lessonId"],
        onDelete = ForeignKey.CASCADE,
    )],
    indices = [Index("lessonId")],
)
data class ContentItemEntity(
    @PrimaryKey val id: String,
    val lessonId: String,
    val itemType: String,
    val spanishText: String,
    val arabicMeaning: String,
    val pronunciationHintAr: String,
    val exampleSpanish: String,
    val exampleArabic: String,
    val notesAr: String,
    val contentVersion: Int,
    val status: String,
)

@Entity(tableName = "audio_assets")
data class AudioAssetEntity(
    @PrimaryKey val id: String,
    val filename: String,
    val spanishText: String,
    val languageTag: String,
    val accent: String,
    val voiceId: String,
    val source: String,
    val durationMs: Long,
    val format: String,
    val contentVersion: Int,
    val checksum: String,
    val reviewStatus: String,
)

@Entity(
    tableName = "exercises",
    foreignKeys = [
        ForeignKey(entity = LessonEntity::class, parentColumns = ["id"], childColumns = ["lessonId"], onDelete = ForeignKey.CASCADE),
        ForeignKey(entity = ContentItemEntity::class, parentColumns = ["id"], childColumns = ["itemId"], onDelete = ForeignKey.CASCADE),
    ],
    indices = [Index("lessonId"), Index("itemId")],
)
data class ExerciseEntity(
    @PrimaryKey val id: String,
    val lessonId: String,
    val itemId: String,
    val exerciseType: String,
    val sortOrder: Int,
    val promptAr: String,
    val spanishPrompt: String,
    val expectedAnswer: String,
    val acceptedAnswers: String,
    val options: String,
    val explanationAr: String,
    val audioAssetId: String?,
)

@Entity(
    tableName = "review_states",
    foreignKeys = [ForeignKey(
        entity = ContentItemEntity::class,
        parentColumns = ["id"],
        childColumns = ["itemId"],
        onDelete = ForeignKey.CASCADE,
    )],
    indices = [Index("dueAtEpochMs")],
)
data class ReviewStateEntity(
    @PrimaryKey val itemId: String,
    val state: String,
    val dueAtEpochMs: Long,
    val intervalDays: Double,
    val easeFactor: Double,
    val repetitions: Int,
    val lapses: Int,
    val lastReviewedAtEpochMs: Long?,
    val lastResult: String?,
    val algorithmVersion: Int,
    val updatedAtEpochMs: Long,
)

@Entity(tableName = "lesson_progress")
data class LessonProgressEntity(
    @PrimaryKey val lessonId: String,
    val status: String,
    val startedAtEpochMs: Long?,
    val completedAtEpochMs: Long?,
    val lastActivityAtEpochMs: Long?,
)

@Entity(tableName = "session_logs")
data class SessionLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val startedAtEpochMs: Long,
    val finishedAtEpochMs: Long?,
    val activeDurationSeconds: Long,
    val reviewsAttempted: Int,
    val reviewsCorrect: Int,
    val newItemsSeen: Int,
    val listeningCompleted: Int,
    val completed: Boolean,
)

@Entity(
    tableName = "answer_logs",
    indices = [Index("sessionId"), Index("itemId")],
)
data class AnswerLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val sessionId: Long,
    val itemId: String,
    val exerciseId: String,
    val answeredAtEpochMs: Long,
    val wasCorrect: Boolean,
    val wasRetry: Boolean,
    val answerType: String,
    val responseDurationMs: Long,
)

@Entity(tableName = "content_versions")
data class ContentVersionEntity(
    @PrimaryKey val version: Int,
    val schemaCompatibleFrom: Int,
    val installedAtEpochMs: Long,
    val contentChecksum: String,
)

/**
 * Snapshot of the single unfinished session, so leaving the app resumes the
 * same exercise instead of starting over. Cleared when the session completes.
 */
@Entity(tableName = "active_session")
data class ActiveSessionEntity(
    @PrimaryKey val id: Int = 1,
    val sessionId: Long,
    val lessonId: String?,
    val startedAtEpochMs: Long,
    val exercisesJson: String,
    val index: Int,
    val reviewsAttempted: Int,
    val reviewsCorrect: Int,
    val correctCount: Int,
    val correctedCount: Int,
    val wrongCount: Int,
    val listeningCount: Int,
    val newItemIds: String,
    val scheduledItemIds: String,
    val updatedAtEpochMs: Long,
)
