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

    @Query("SELECT COUNT(*) FROM lessons")
    suspend fun lessonCount(): Int

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertLessons(lessons: List<LessonEntity>)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertItems(items: List<ContentItemEntity>)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertExercises(exercises: List<ExerciseEntity>)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAudioAssets(assets: List<AudioAssetEntity>)

    @Upsert
    suspend fun upsertContentVersion(version: ContentVersionEntity)
}

@Dao
interface ProgressDao {
    @Query("SELECT * FROM review_states WHERE itemId = :itemId")
    suspend fun reviewState(itemId: String): ReviewStateEntity?

    @Query(
        "SELECT * FROM review_states WHERE state != 'NEW' AND dueAtEpochMs <= :nowEpochMs " +
            "ORDER BY dueAtEpochMs ASC LIMIT :limit",
    )
    suspend fun dueReviews(nowEpochMs: Long, limit: Int): List<ReviewStateEntity>

    @Query(
        "SELECT COUNT(*) FROM review_states WHERE state != 'NEW' AND dueAtEpochMs <= :nowEpochMs",
    )
    fun observeDueCount(nowEpochMs: Long): Flow<Int>

    @Query("SELECT state, COUNT(*) AS count FROM review_states GROUP BY state")
    fun observeStateCounts(): Flow<List<StateCount>>

    @Upsert
    suspend fun upsertReviewState(state: ReviewStateEntity)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertReviewStates(states: List<ReviewStateEntity>)

    @Query("SELECT * FROM lesson_progress")
    fun observeLessonProgress(): Flow<List<LessonProgressEntity>>

    @Query("SELECT * FROM lesson_progress WHERE lessonId = :lessonId")
    suspend fun lessonProgress(lessonId: String): LessonProgressEntity?

    @Upsert
    suspend fun upsertLessonProgress(progress: LessonProgressEntity)

    @Insert
    suspend fun insertSession(session: SessionLogEntity): Long

    @Upsert
    suspend fun upsertSession(session: SessionLogEntity)

    @Query("SELECT * FROM session_logs ORDER BY id DESC LIMIT 1")
    suspend fun latestSession(): SessionLogEntity?

    @Query("SELECT COUNT(*) FROM session_logs WHERE completed = 1")
    fun observeCompletedSessions(): Flow<Int>

    @Query("SELECT * FROM session_logs WHERE completed = 1")
    fun observeFinishedSessions(): Flow<List<SessionLogEntity>>

    @Query("SELECT * FROM session_logs WHERE completed = 1")
    suspend fun finishedSessions(): List<SessionLogEntity>

    @Query("SELECT * FROM review_states")
    fun observeReviewStates(): Flow<List<ReviewStateEntity>>

    @Query(
        "SELECT wasCorrect FROM answer_logs WHERE answerType = 'REVIEW' AND wasRetry = 0 " +
            "ORDER BY id DESC LIMIT :limit",
    )
    fun observeRecentReviewResults(limit: Int): Flow<List<Boolean>>

    @Insert
    suspend fun insertAnswer(answer: AnswerLogEntity)
}

data class StateCount(val state: String, val count: Int)

