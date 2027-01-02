package com.deeper.habla.core.database

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface ContentDao {
    @Query("SELECT * FROM lessons ORDER BY level ASC, unitIndex ASC, lessonIndex ASC")
    fun observeLessons(): Flow<List<LessonEntity>>

    @Query("SELECT * FROM lessons ORDER BY level ASC, unitIndex ASC, lessonIndex ASC")
    suspend fun lessons(): List<LessonEntity>

    @Query("SELECT * FROM content_items WHERE lessonId = :lessonId")
    suspend fun itemsForLesson(lessonId: String): List<ContentItemEntity>

    @Query("SELECT * FROM content_items ORDER BY lessonId ASC, rowid ASC")
    suspend fun items(): List<ContentItemEntity>

    @Query("SELECT * FROM content_items ORDER BY lessonId ASC, rowid ASC")
    fun observeItems(): Flow<List<ContentItemEntity>>

    @Query("SELECT * FROM content_items WHERE id = :itemId")
    suspend fun item(itemId: String): ContentItemEntity?

    @Query("SELECT * FROM exercises WHERE lessonId = :lessonId ORDER BY sortOrder ASC")
    suspend fun exercisesForLesson(lessonId: String): List<ExerciseEntity>

    @Query("SELECT * FROM audio_assets WHERE id = :assetId")
    suspend fun audioAsset(assetId: String): AudioAssetEntity?

    @Query("SELECT * FROM lessons WHERE id = :lessonId")
    suspend fun lesson(lessonId: String): LessonEntity?

    @Query("SELECT COUNT(*) FROM lessons")
    suspend fun lessonCount(): Int

    @Upsert
    suspend fun upsertLessons(lessons: List<LessonEntity>)

    @Upsert
    suspend fun upsertItems(items: List<ContentItemEntity>)

    @Upsert
    suspend fun upsertExercises(exercises: List<ExerciseEntity>)

    @Upsert
    suspend fun upsertAudioAssets(assets: List<AudioAssetEntity>)

    @Upsert
    suspend fun upsertContentVersion(version: ContentVersionEntity)

    @Query("SELECT * FROM content_versions ORDER BY version DESC LIMIT 1")
    suspend fun latestContentVersion(): ContentVersionEntity?
}

@Dao
interface ProgressDao {
    @Query("SELECT * FROM review_states WHERE itemId = :itemId")
    suspend fun reviewState(itemId: String): ReviewStateEntity?

    @Query(
        "SELECT * FROM review_states WHERE state NOT IN ('NEW', 'SEEN') AND dueAtEpochMs <= :nowEpochMs " +
            "ORDER BY dueAtEpochMs ASC LIMIT :limit",
    )
    suspend fun dueReviews(nowEpochMs: Long, limit: Int): List<ReviewStateEntity>

    @Query(
        "SELECT COUNT(*) FROM review_states WHERE state NOT IN ('NEW', 'SEEN') AND dueAtEpochMs <= :nowEpochMs",
    )
    suspend fun dueCount(nowEpochMs: Long): Int

    @Query("SELECT state, COUNT(*) AS count FROM review_states GROUP BY state")
    fun observeStateCounts(): Flow<List<StateCount>>

    @Upsert
    suspend fun upsertReviewState(state: ReviewStateEntity)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertReviewStates(states: List<ReviewStateEntity>)

    @Query("SELECT * FROM lesson_progress")
    fun observeLessonProgress(): Flow<List<LessonProgressEntity>>

    @Query("SELECT * FROM lesson_progress")
    suspend fun lessonProgressList(): List<LessonProgressEntity>

    @Query("SELECT * FROM lesson_progress WHERE lessonId = :lessonId")
    suspend fun lessonProgress(lessonId: String): LessonProgressEntity?

    @Upsert
    suspend fun upsertLessonProgress(progress: LessonProgressEntity)

    @Insert
    suspend fun insertSession(session: SessionLogEntity): Long

    @Upsert
    suspend fun upsertSession(session: SessionLogEntity)

    @Query("SELECT * FROM session_logs WHERE completed = 1")
    fun observeFinishedSessions(): Flow<List<SessionLogEntity>>

    @Query("SELECT * FROM session_logs WHERE completed = 1")
    suspend fun finishedSessions(): List<SessionLogEntity>

    @Query("SELECT * FROM review_states")
    fun observeReviewStates(): Flow<List<ReviewStateEntity>>

    @Query(
        "SELECT wasCorrect FROM answer_logs WHERE wasRetry = 0 " +
            "ORDER BY id DESC LIMIT :limit",
    )
    fun observeRecentResults(limit: Int): Flow<List<Boolean>>

    @Insert
    suspend fun insertAnswer(answer: AnswerLogEntity)

    @Query("SELECT * FROM active_session WHERE id = 1")
    suspend fun activeSession(): ActiveSessionEntity?

    @Upsert
    suspend fun upsertActiveSession(session: ActiveSessionEntity)

    @Query("DELETE FROM active_session")
    suspend fun clearActiveSession()

    @Query("DELETE FROM answer_logs")
    suspend fun clearAnswerLogs()

    @Query("DELETE FROM session_logs")
    suspend fun clearSessionLogs()

    @Query("DELETE FROM lesson_progress")
    suspend fun clearLessonProgress()

    @Query(
        "UPDATE review_states SET state = 'NEW', dueAtEpochMs = :nowEpochMs, intervalDays = 0, " +
            "easeFactor = 2.5, repetitions = 0, lapses = 0, lastReviewedAtEpochMs = NULL, " +
            "lastResult = NULL, updatedAtEpochMs = :nowEpochMs",
    )
    suspend fun resetReviewStates(nowEpochMs: Long)
}

data class StateCount(val state: String, val count: Int)
