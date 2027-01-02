package com.deeper.habla.core.content

import androidx.room.withTransaction
import com.deeper.habla.core.common.AnswerChecker
import com.deeper.habla.core.common.AppError
import com.deeper.habla.core.common.AppResult
import com.deeper.habla.core.common.DayActivity
import com.deeper.habla.core.common.LearningState
import com.deeper.habla.core.common.ReviewRating
import com.deeper.habla.core.common.SrsScheduler
import com.deeper.habla.core.common.SrsState
import com.deeper.habla.core.common.weekActivity
import com.deeper.habla.core.database.ActiveSessionEntity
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

    /**
     * Seeds or refreshes bundled content. Runs in one transaction so a crash or
     * process death can never leave a half-seeded database. Existing progress
     * and review schedules are kept: review states use insert-ignore and content
     * rows are upserted in place.
     */
    suspend fun seedIfNeeded(nowEpochMs: Long): AppResult<Unit> = runCatchingApp {
        val lessons = content.lessons()
        val items = content.items()
        val audio = content.audioAssets()
        val exercises = content.exercises()
        val checksum = content.contentChecksum
        val latest = contentDao.latestContentVersion()
        if (contentDao.lessonCount() == lessons.size && latest?.contentChecksum == checksum) {
            return@runCatchingApp
        }
        db.withTransaction {
            contentDao.upsertLessons(lessons)
            contentDao.upsertItems(items)
            contentDao.upsertAudioAssets(audio)
            contentDao.upsertExercises(exercises)
            progressDao.insertReviewStates(
                items.map { item ->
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
                    contentChecksum = checksum,
                ),
            )
        }
    }

    suspend fun today(nowEpochMs: Long): AppResult<TodaySummary> = runCatchingApp {
        val lessons = contentDao.lessons()
        val progressById = progressDao.lessonProgressList().associateBy { it.lessonId }
        val nextLesson = lessons.firstOrNull { progressById[it.id]?.status != "COMPLETED" }
        TodaySummary(
            lesson = nextLesson,
            dueCount = progressDao.dueCount(nowEpochMs),
            unfinishedSession = progressDao.activeSession() != null,
            completedLessons = progressById.values.count { it.status == "COMPLETED" },
            totalLessons = lessons.size,
            week = weekActivity(
                progressDao.finishedSessions().mapNotNull { it.finishedAtEpochMs },
                nowEpochMs,
            ),
        )
    }

    /**
     * A null [lessonId] builds a review-only session from the due queue. Lesson
     * sessions take only a few due reviews so the planned work stays near ten
     * minutes; a long overdue queue is trimmed rather than piled onto one day.
     */
    suspend fun sessionExercises(lessonId: String?, nowEpochMs: Long): AppResult<List<ExerciseEntity>> =
        runCatchingApp {
            val reviewLimit = if (lessonId == null) MAX_REVIEW_ITEMS else MAX_LESSON_REVIEWS
            val due = progressDao.dueReviews(nowEpochMs, reviewLimit)
            val allItems = contentDao.items()
            val byLesson = allItems.groupBy { it.lessonId }
            val reviewExercises = due.mapIndexedNotNull { index, state ->
                val item = contentDao.item(state.itemId) ?: return@mapIndexedNotNull null
                val siblings = byLesson[item.lessonId].orEmpty().filter { it.id != item.id }
                val distractors = siblings.map { it.arabicMeaning }.distinct().take(3)
                val options = (distractors + item.arabicMeaning).distinct().sorted().joinToString("|")
                val baseId = "review-${item.id}-$nowEpochMs"
                when {
                    lessonId == null && index % 3 == 2 -> ExerciseEntity(
                        id = "$baseId-recall", lessonId = item.lessonId, itemId = item.id,
                        exerciseType = ExerciseTypes.RECALL, sortOrder = index,
                        promptAr = "اكتبها بالإسباني: ${item.arabicMeaning}",
                        spanishPrompt = "", expectedAnswer = item.spanishText,
                        acceptedAnswers = AnswerChecker.vocabularyVariants(item.spanishText).joinToString("|"),
                        options = "",
                        explanationAr = "الصح هو ${item.spanishText}. ${item.notesAr}",
                        audioAssetId = "audio-${item.id}",
                    )
                    index % 3 == 1 -> ExerciseEntity(
                        id = "$baseId-listening", lessonId = item.lessonId, itemId = item.id,
                        exerciseType = ExerciseTypes.LISTENING, sortOrder = index,
                        promptAr = "اسمع واختار المعنى الصح",
                        spanishPrompt = item.spanishText,
                        expectedAnswer = item.arabicMeaning, acceptedAnswers = "",
                        options = options,
                        explanationAr = "اللي سمعته هو ${item.spanishText} ومعناه ${item.arabicMeaning}. ${item.notesAr}",
                        audioAssetId = "audio-${item.id}",
                    )
                    else -> ExerciseEntity(
                        id = "$baseId-choice", lessonId = item.lessonId, itemId = item.id,
                        exerciseType = ExerciseTypes.REVIEW, sortOrder = index,
                        promptAr = "اختار الإجابة الصح",
                        spanishPrompt = item.spanishText,
                        expectedAnswer = item.arabicMeaning, acceptedAnswers = "",
                        options = options,
                        explanationAr = "معنى ${item.spanishText} هو ${item.arabicMeaning}. ${item.notesAr}",
                        audioAssetId = "audio-${item.id}",
                    )
                }
            }
            if (lessonId == null) return@runCatchingApp reviewExercises
            val lessonExercises = contentDao.exercisesForLesson(lessonId)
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
        db.withTransaction {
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
        db.withTransaction {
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
            if (lessonId != null) {
                val existing = progressDao.lessonProgress(lessonId)
                progressDao.upsertLessonProgress(
                    LessonProgressEntity(
                        lessonId = lessonId, status = "COMPLETED",
                        startedAtEpochMs = existing?.startedAtEpochMs ?: startedAtEpochMs,
                        completedAtEpochMs = nowEpochMs,
                        lastActivityAtEpochMs = nowEpochMs,
                    ),
                )
            }
            progressDao.clearActiveSession()
        }
    }

    suspend fun saveActiveSession(state: ActiveSessionState): AppResult<Unit> = runCatchingApp {
        progressDao.upsertActiveSession(
            ActiveSessionEntity(
                id = 1,
                sessionId = state.sessionId,
                lessonId = state.lessonId,
                startedAtEpochMs = state.startedAtEpochMs,
                exercisesJson = SessionSnapshot.exercisesToJson(state.exercises),
                index = state.index,
                reviewsAttempted = state.reviewsAttempted,
                reviewsCorrect = state.reviewsCorrect,
                correctCount = state.correctCount,
                correctedCount = state.correctedCount,
                wrongCount = state.wrongCount,
                listeningCount = state.listeningCount,
                newItemIds = SessionSnapshot.idsToJson(state.newItemIds),
                scheduledItemIds = SessionSnapshot.idsToJson(state.scheduledItemIds),
                updatedAtEpochMs = System.currentTimeMillis(),
            ),
        )
    }

    suspend fun activeSession(): ActiveSessionState? {
        val entity = progressDao.activeSession() ?: return null
        val exercises = runCatching { SessionSnapshot.exercisesFromJson(entity.exercisesJson) }
            .getOrNull() ?: return null
        return ActiveSessionState(
            sessionId = entity.sessionId,
            lessonId = entity.lessonId,
            startedAtEpochMs = entity.startedAtEpochMs,
            exercises = exercises,
            index = entity.index.coerceIn(0, (exercises.size - 1).coerceAtLeast(0)),
            reviewsAttempted = entity.reviewsAttempted,
            reviewsCorrect = entity.reviewsCorrect,
            correctCount = entity.correctCount,
            correctedCount = entity.correctedCount,
            wrongCount = entity.wrongCount,
            listeningCount = entity.listeningCount,
            newItemIds = SessionSnapshot.idsFromJson(entity.newItemIds),
            scheduledItemIds = SessionSnapshot.idsFromJson(entity.scheduledItemIds),
        )
    }

    suspend fun lessonReader(lessonId: String): LessonReaderContent? {
        val lesson = contentDao.lesson(lessonId) ?: return null
        val turns = content.dialogue(lessonId)
        val comprehension = content.comprehension(lessonId)
        if (lesson.grammarNoteAr.isBlank() && turns.isEmpty() && comprehension == null) return null
        return LessonReaderContent(
            titleAr = lesson.titleAr,
            grammarNoteAr = lesson.grammarNoteAr,
            turns = turns,
            comprehension = comprehension,
        )
    }

    suspend fun items(): AppResult<List<ContentItemEntity>> = runCatchingApp { contentDao.items() }

    suspend fun nextDueAt(itemId: String): Long? = progressDao.reviewState(itemId)?.dueAtEpochMs

    suspend fun dueCount(nowEpochMs: Long): Int = progressDao.dueCount(nowEpochMs)

    suspend fun resetProgress(nowEpochMs: Long): AppResult<Unit> = runCatchingApp {
        db.withTransaction {
            progressDao.clearActiveSession()
            progressDao.clearAnswerLogs()
            progressDao.clearSessionLogs()
            progressDao.clearLessonProgress()
            progressDao.resetReviewStates(nowEpochMs)
        }
    }

    fun observeItems() = contentDao.observeItems()
    fun observeReviewStates() = progressDao.observeReviewStates()
    fun observeLessonProgress() = progressDao.observeLessonProgress()
    fun observeLessons() = contentDao.observeLessons()
    fun observeFinishedSessions() = progressDao.observeFinishedSessions()
    fun observeRecentAnswerResults() = progressDao.observeRecentResults(RECENT_ANSWERS)
    fun observeStateCounts() = progressDao.observeStateCounts()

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
        const val MAX_LESSON_REVIEWS = 4
        const val RECENT_ANSWERS = 20
    }
}
