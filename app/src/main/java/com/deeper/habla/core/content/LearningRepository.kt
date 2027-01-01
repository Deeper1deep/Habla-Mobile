package com.deeper.habla.core.content

import com.deeper.habla.core.common.AppError
import com.deeper.habla.core.common.AppResult
import com.deeper.habla.core.common.DayActivity
import com.deeper.habla.core.common.weekActivity
import com.deeper.habla.core.common.LearningState
import com.deeper.habla.core.common.ReviewRating
import com.deeper.habla.core.common.SrsScheduler
import com.deeper.habla.core.common.SrsState
import com.deeper.habla.core.database.AnswerLogEntity
import com.deeper.habla.core.database.ContentItemEntity
import com.deeper.habla.core.database.ContentVersionEntity
import com.deeper.habla.core.database.ExerciseEntity
import com.deeper.habla.core.database.HablaDatabase
import com.deeper.habla.core.database.LessonEntity
import com.deeper.habla.core.database.LessonProgressEntity
import com.deeper.habla.core.database.ReviewStateEntity
import com.deeper.habla.core.database.SessionLogEntity
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow

data class TodaySummary(
    val lesson: LessonEntity?,
    val dueCount: Int,
    val unfinishedSession: Boolean,
    val completedLessons: Int,
    val totalLessons: Int,
    val week: List<DayActivity>,
)

class LearningRepository(
    private val db: HablaDatabase,
    private val content: CourseSource = CourseContent,
) {
    private val contentDao = db.contentDao()
    private val progressDao = db.progressDao()

    suspend fun seedIfNeeded(nowEpochMs: Long): AppResult<Unit> = runCatchingApp {
        // Re-runs when the bundled course grows, so an upgrade over an existing
        // install picks up new lessons. Every insert ignores rows that are already
        // there, which keeps the learner's progress and review schedule intact.
        val bundledLessons = content.lessons()
        if (contentDao.lessonCount() < bundledLessons.size) {
            contentDao.insertLessons(bundledLessons)
            contentDao.insertItems(content.items())
            contentDao.insertAudioAssets(content.audioAssets())
            contentDao.insertExercises(content.exercises())
            progressDao.insertReviewStates(
                content.items().map { item ->
                    ReviewStateEntity(
                        itemId = item.id, state = LearningState.NEW.name,
                        dueAtEpochMs = nowEpochMs, intervalDays = 0.0,
                        easeFactor = SrsScheduler.INITIAL_EASE, repetitions = 0,
                        lapses = 0, lastReviewedAtEpochMs = null, lastResult = null,
                        algorithmVersion = SrsScheduler.ALGORITHM_VERSION,
                        updatedAtEpochMs = nowEpochMs,
                    )
                },
            )
            contentDao.upsertContentVersion(
                ContentVersionEntity(
                    version = content.contentVersion,
                    schemaCompatibleFrom = 1,
                    installedAtEpochMs = nowEpochMs,
                    contentChecksum = "bundled-v${content.contentVersion}",
                ),
            )
        }
    }

    suspend fun today(nowEpochMs: Long): AppResult<TodaySummary> = runCatchingApp {
        val lessons = contentDao.lessons()
        val progress = lessons.map { progressDao.lessonProgress(it.id) }
        val nextLesson = lessons.firstOrNull { lesson ->
            progress.firstOrNull { it?.lessonId == lesson.id }?.status != "COMPLETED"
        }
        TodaySummary(
            lesson = nextLesson,
            dueCount = progressDao.dueReviews(nowEpochMs, MAX_DUE_COUNT).size,
            unfinishedSession = progressDao.latestSession()?.completed == false,
            completedLessons = progress.count { it?.status == "COMPLETED" },
            totalLessons = lessons.size,
            week = weekActivity(
                progressDao.finishedSessions().mapNotNull { it.finishedAtEpochMs },
                nowEpochMs,
            ),
        )
    }

    /** A null [lessonId] builds a review-only session from the due queue. */
    suspend fun sessionExercises(lessonId: String?, nowEpochMs: Long): AppResult<List<ExerciseEntity>> =
        runCatchingApp {
            val due = progressDao.dueReviews(nowEpochMs, MAX_REVIEW_ITEMS)
            val reviewExercises = due.mapNotNull { state ->
                val item = contentDao.item(state.itemId) ?: return@mapNotNull null
                val distractors = content.items()
                    .filter { it.id != item.id && it.lessonId == item.lessonId }
                    .map { it.arabicMeaning }.take(3)
                ExerciseEntity(
                    id = "review-${item.id}-$nowEpochMs",
                    lessonId = item.lessonId, itemId = item.id,
                    exerciseType = ExerciseTypes.REVIEW, sortOrder = 0,
                    promptAr = "اختار الإجابة الصح", spanishPrompt = item.spanishText,
                    expectedAnswer = item.arabicMeaning, acceptedAnswers = "",
                    options = (distractors + item.arabicMeaning).sorted().joinToString("|"),
                    explanationAr = "معنى ${item.spanishText} هو ${item.arabicMeaning}. ${item.notesAr}",
                    audioAssetId = "audio-${item.id}",
                )
            }
            val lessonExercises = lessonId?.let { contentDao.exercisesForLesson(it) }.orEmpty()
            interleave(reviewExercises, lessonExercises)
        }

    suspend fun startSession(nowEpochMs: Long): AppResult<Long> = runCatchingApp {
        progressDao.insertSession(
            SessionLogEntity(
                startedAtEpochMs = nowEpochMs, finishedAtEpochMs = null,
                activeDurationSeconds = 0, reviewsAttempted = 0, reviewsCorrect = 0,
                newItemsSeen = 0, listeningCompleted = 0, completed = false,
            ),
        )
    }

    suspend fun recordAnswer(
        sessionId: Long,
        exercise: ExerciseEntity,
        wasCorrect: Boolean,
        wasRetry: Boolean,
        rating: ReviewRating?,
        nowEpochMs: Long,
    ): AppResult<Unit> = runCatchingApp {
        progressDao.insertAnswer(
            AnswerLogEntity(
                sessionId = sessionId, itemId = exercise.itemId,
                exerciseId = exercise.id, answeredAtEpochMs = nowEpochMs,
                wasCorrect = wasCorrect, wasRetry = wasRetry,
                answerType = exercise.exerciseType, responseDurationMs = 0,
            ),
        )
        if (rating != null && !wasRetry) {
            val existing = progressDao.reviewState(exercise.itemId)
            val current = existing?.toSrsState() ?: SrsScheduler.initial(nowEpochMs)
            val next = SrsScheduler.schedule(current, rating, nowEpochMs)
            progressDao.upsertReviewState(
                ReviewStateEntity(
                    itemId = exercise.itemId, state = next.state.name,
                    dueAtEpochMs = next.dueAtEpochMs, intervalDays = next.intervalDays,
                    easeFactor = next.easeFactor, repetitions = next.repetitions,
                    lapses = next.lapses, lastReviewedAtEpochMs = nowEpochMs,
                    lastResult = if (wasCorrect) "CORRECT" else "INCORRECT",
                    algorithmVersion = SrsScheduler.ALGORITHM_VERSION,
                    updatedAtEpochMs = nowEpochMs,
                ),
            )
        }
    }

    suspend fun completeSession(
        sessionId: Long,
        lessonId: String?,
        startedAtEpochMs: Long,
        nowEpochMs: Long,
        reviewsAttempted: Int,
        reviewsCorrect: Int,
        newItemsSeen: Int,
        listeningCompleted: Int,
    ): AppResult<Unit> = runCatchingApp {
        progressDao.upsertSession(
            SessionLogEntity(
                id = sessionId, startedAtEpochMs = startedAtEpochMs,
                finishedAtEpochMs = nowEpochMs,
                activeDurationSeconds = (nowEpochMs - startedAtEpochMs) / 1000,
                reviewsAttempted = reviewsAttempted, reviewsCorrect = reviewsCorrect,
                newItemsSeen = newItemsSeen, listeningCompleted = listeningCompleted,
                completed = true,
            ),
        )
        if (lessonId != null) progressDao.upsertLessonProgress(
            LessonProgressEntity(
                lessonId = lessonId, status = "COMPLETED",
                startedAtEpochMs = startedAtEpochMs, completedAtEpochMs = nowEpochMs,
                lastActivityAtEpochMs = nowEpochMs,
            ),
        )
    }

    suspend fun items(): AppResult<List<ContentItemEntity>> = runCatchingApp { contentDao.items() }

    suspend fun nextDueAt(itemId: String): Long? = progressDao.reviewState(itemId)?.dueAtEpochMs

    suspend fun dueCount(nowEpochMs: Long): Int =
        progressDao.dueReviews(nowEpochMs, MAX_DUE_COUNT).size

    fun observeItems() = contentDao.observeItems()
    fun observeReviewStates() = progressDao.observeReviewStates()
    fun observeLessonProgress() = progressDao.observeLessonProgress()
    fun observeLessons() = contentDao.observeLessons()
    fun observeFinishedSessions() = progressDao.observeFinishedSessions()
    fun observeRecentReviewResults() = progressDao.observeRecentReviewResults(RECENT_ANSWERS)

    fun observeStateCounts() = progressDao.observeStateCounts()
    fun observeCompletedSessions(): Flow<Int> = progressDao.observeCompletedSessions()

    private fun ReviewStateEntity.toSrsState(): SrsState = SrsState(
        state = runCatching { LearningState.valueOf(state) }.getOrDefault(LearningState.NEW),
        repetitions = repetitions, intervalDays = intervalDays,
        easeFactor = easeFactor, lapses = lapses, dueAtEpochMs = dueAtEpochMs,
    )

    private fun interleave(
        reviews: List<ExerciseEntity>,
        lesson: List<ExerciseEntity>,
    ): List<ExerciseEntity> {
        if (reviews.isEmpty()) return lesson
        val result = mutableListOf<ExerciseEntity>()
        val reviewQueue = ArrayDeque(reviews)
        lesson.forEachIndexed { index, exercise ->
            result += exercise
            if (index % 3 == 2 && reviewQueue.isNotEmpty()) result += reviewQueue.removeFirst()
        }
        result += reviewQueue
        return result
    }

    private suspend fun <T> runCatchingApp(block: suspend () -> T): AppResult<T> = try {
        AppResult.Success(block())
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        AppResult.Failure(AppError.Unknown(e))
    }

    companion object {
        const val MAX_REVIEW_ITEMS = 12
        const val MAX_DUE_COUNT = 100
        const val RECENT_ANSWERS = 20
    }
}

