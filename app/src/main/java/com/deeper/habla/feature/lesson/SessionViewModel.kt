package com.deeper.habla.feature.lesson

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.deeper.habla.core.common.AnswerChecker
import com.deeper.habla.core.common.AppResult
import com.deeper.habla.core.common.ReviewRating
import com.deeper.habla.core.content.ActiveSessionState
import com.deeper.habla.core.content.CourseSource
import com.deeper.habla.core.content.ExerciseTypes
import com.deeper.habla.core.content.LearningRepository
import com.deeper.habla.core.content.LessonReaderContent
import com.deeper.habla.core.database.ContentItemEntity
import com.deeper.habla.core.database.ExerciseEntity
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

enum class Feedback { NONE, CORRECT, WRONG }

data class SessionSummary(
    val reviews: Int,
    val newItems: Int,
    val correct: Int,
    val corrected: Int,
    val wrong: Int,
    val listening: Int,
    val minutes: Long,
    val remainingDue: Int,
)

sealed interface SessionContent {
    data object Loading : SessionContent
    data class Active(
        val exercises: List<ExerciseEntity>,
        val index: Int,
        val selectedOption: String?,
        val typedAnswer: String,
        val feedback: Feedback,
        val retried: Boolean,
        val items: Map<String, ContentItemEntity> = emptyMap(),
        val nextDueAt: Long? = null,
        val reader: LessonReaderContent? = null,
    ) : SessionContent
    /** A review was requested but nothing is due. */
    data object Empty : SessionContent
    data class Done(val summary: SessionSummary) : SessionContent
    data object Failed : SessionContent
}

data class SessionUiState(
    val content: SessionContent = SessionContent.Loading,
    val reviewOnly: Boolean = false,
)

class SessionViewModel(
    private val repository: LearningRepository,
    private val requestedLessonId: String?,
) : ViewModel() {
    private val _state = MutableStateFlow(SessionUiState(reviewOnly = requestedLessonId == null))
    val state: StateFlow<SessionUiState> = _state.asStateFlow()

    private var sessionId: Long = 0
    private var startedAt: Long = 0
    private var currentLessonId: String? = requestedLessonId
    private var reviewsAttempted = 0
    private var reviewsCorrect = 0
    private var correctCount = 0
    private var correctedCount = 0
    private var wrongCount = 0
    private var listeningCount = 0
    private val newItemIds = mutableSetOf<String>()
    private val scheduledItemIds = mutableSetOf<String>()
    private val pending = mutableListOf<Job>()
    private var finishing = false

    init { load() }

    private fun load() {
        viewModelScope.launch {
            val now = System.currentTimeMillis()
            val saved = repository.activeSession()
            if (saved != null) {
                restore(saved)
                return@launch
            }
            val exercisesResult = repository.sessionExercises(requestedLessonId, now)
            val itemsResult = repository.items()
            if (exercisesResult !is AppResult.Success || itemsResult !is AppResult.Success) {
                _state.value = SessionUiState(SessionContent.Failed, requestedLessonId == null)
                return@launch
            }
            val exercises = exercisesResult.value
            if (exercises.isEmpty()) {
                _state.value = SessionUiState(SessionContent.Empty, requestedLessonId == null)
                return@launch
            }
            val started = repository.startSession(now)
            if (started !is AppResult.Success) {
                _state.value = SessionUiState(SessionContent.Failed, requestedLessonId == null)
                return@launch
            }
            sessionId = started.value
            startedAt = now
            currentLessonId = requestedLessonId
            val reader = requestedLessonId?.let { repository.lessonReader(it) }
            val active = SessionContent.Active(
                exercises = exercises,
                index = 0,
                selectedOption = null,
                typedAnswer = "",
                feedback = Feedback.NONE,
                retried = false,
                items = itemsResult.value.associateBy { it.id },
                reader = reader,
            )
            _state.value = SessionUiState(active, requestedLessonId == null)
            persist(active)
        }
    }

    private suspend fun restore(saved: ActiveSessionState) {
        if (saved.exercises.isEmpty()) {
            _state.value = SessionUiState(SessionContent.Empty, saved.lessonId == null)
            return
        }
        val itemsResult = repository.items()
        if (itemsResult !is AppResult.Success) {
            _state.value = SessionUiState(SessionContent.Failed, saved.lessonId == null)
            return
        }
        sessionId = saved.sessionId
        startedAt = saved.startedAtEpochMs
        currentLessonId = saved.lessonId
        reviewsAttempted = saved.reviewsAttempted
        reviewsCorrect = saved.reviewsCorrect
        correctCount = saved.correctCount
        correctedCount = saved.correctedCount
        wrongCount = saved.wrongCount
        listeningCount = saved.listeningCount
        newItemIds.clear()
        newItemIds.addAll(saved.newItemIds)
        scheduledItemIds.clear()
        scheduledItemIds.addAll(saved.scheduledItemIds)
        val reader = saved.lessonId?.let { repository.lessonReader(it) }
        _state.value = SessionUiState(
            SessionContent.Active(
                exercises = saved.exercises,
                index = saved.index,
                selectedOption = null,
                typedAnswer = "",
                feedback = Feedback.NONE,
                retried = false,
                items = itemsResult.value.associateBy { it.id },
                reader = reader,
            ),
            reviewOnly = saved.lessonId == null,
        )
    }

    fun selectOption(option: String) = updateActive { it.copy(selectedOption = option) }

    fun typeAnswer(text: String) = updateActive { it.copy(typedAnswer = text) }

    fun check() {
        val active = activeOrNull() ?: return
        if (active.feedback != Feedback.NONE) return
        val exercise = active.exercises.getOrNull(active.index) ?: return
        if (exercise.exerciseType == ExerciseTypes.READER || exercise.exerciseType == ExerciseTypes.SPEAKING) return
        if (exercise.exerciseType == ExerciseTypes.INTRO) {
            record(exercise, wasCorrect = true, wasRetry = false, rating = null)
            newItemIds += exercise.itemId
            advance(active)
            return
        }
        val input = active.selectedOption ?: active.typedAnswer
        if (input.isBlank()) return
        val accepted = exercise.acceptedAnswers.split("|").filter { it.isNotBlank() }
        val correct = AnswerChecker.isCorrect(input, exercise.expectedAnswer, accepted)
        val isReview = exercise.id.startsWith(REVIEW_PREFIX)
        if (isReview && !active.retried) {
            reviewsAttempted++
            if (correct) reviewsCorrect++
        }
        if (exercise.exerciseType == ExerciseTypes.LISTENING && !active.retried) listeningCount++
        if (!active.retried) {
            if (correct) correctCount++ else wrongCount++
        } else if (correct) {
            correctedCount++
        }
        // Schedule at most once per item per session. Repeating the same word in
        // five exercise types must not walk it through five SM-2 steps in a row.
        var rating: ReviewRating? = null
        if (!active.retried && exercise.itemId !in scheduledItemIds) {
            rating = if (correct) ReviewRating.GOOD else ReviewRating.AGAIN
            scheduledItemIds += exercise.itemId
        }
        _state.value = SessionUiState(
            active.copy(feedback = if (correct) Feedback.CORRECT else Feedback.WRONG),
            reviewOnly = active.lessonIdOrReview(),
        )
        record(exercise, correct, active.retried, rating)
    }

    fun selfAssess(couldSayIt: Boolean) {
        val active = activeOrNull() ?: return
        if (active.feedback != Feedback.NONE) return
        val exercise = active.exercises.getOrNull(active.index) ?: return
        if (exercise.exerciseType != ExerciseTypes.SPEAKING) return
        if (couldSayIt) correctCount++ else wrongCount++
        var rating: ReviewRating? = null
        if (exercise.itemId !in scheduledItemIds) {
            rating = if (couldSayIt) ReviewRating.GOOD else ReviewRating.AGAIN
            scheduledItemIds += exercise.itemId
        }
        record(exercise, wasCorrect = couldSayIt, wasRetry = false, rating = rating)
        advance(active)
    }

    fun retry() = updateActive {
        if (it.feedback == Feedback.WRONG) {
            it.copy(
                feedback = Feedback.NONE, retried = true, selectedOption = null, typedAnswer = "",
                nextDueAt = null,
            )
        } else {
            it
        }
    }

    fun next() {
        val active = activeOrNull() ?: return
        val exercise = active.exercises.getOrNull(active.index) ?: return
        if (exercise.exerciseType == ExerciseTypes.SPEAKING) return
        if (active.feedback == Feedback.NONE && exercise.exerciseType != ExerciseTypes.READER) return
        advance(active)
    }

    private fun SessionContent.Active.lessonIdOrReview(): Boolean = currentLessonId == null

    private fun advance(active: SessionContent.Active) {
        val nextIndex = active.index + 1
        if (nextIndex >= active.exercises.size) {
            finish()
        } else {
            val next = active.copy(
                index = nextIndex, selectedOption = null, typedAnswer = "",
                feedback = Feedback.NONE, retried = false, nextDueAt = null,
            )
            _state.value = SessionUiState(next, reviewOnly = currentLessonId == null)
            persist(next)
        }
    }

    private fun finish() {
        if (finishing) return
        finishing = true
        viewModelScope.launch {
            // Let every queued answer write land before completing the session.
            pending.toList().forEach { it.join() }
            pending.clear()
            val now = System.currentTimeMillis()
            val completed = repository.completeSession(
                sessionId = sessionId, lessonId = currentLessonId,
                startedAtEpochMs = startedAt, nowEpochMs = now,
                reviewsAttempted = reviewsAttempted, reviewsCorrect = reviewsCorrect,
                newItemsSeen = newItemIds.size, listeningCompleted = listeningCount,
            )
            if (completed !is AppResult.Success) {
                _state.value = SessionUiState(SessionContent.Failed, reviewOnly = currentLessonId == null)
                return@launch
            }
            val remaining = repository.dueCount(now)
            _state.value = SessionUiState(
                SessionContent.Done(
                    SessionSummary(
                        reviews = reviewsAttempted, newItems = newItemIds.size,
                        correct = correctCount, corrected = correctedCount,
                        wrong = wrongCount, listening = listeningCount,
                        minutes = (now - startedAt + 59_999) / 60_000,
                        remainingDue = remaining,
                    ),
                ),
                reviewOnly = currentLessonId == null,
            )
        }
    }

    private fun record(
        exercise: ExerciseEntity,
        wasCorrect: Boolean,
        wasRetry: Boolean,
        rating: ReviewRating?,
    ) {
        enqueue {
            repository.recordAnswer(
                sessionId, exercise, wasCorrect, wasRetry, rating,
                System.currentTimeMillis(),
            )
            if (rating != null) {
                val due = repository.nextDueAt(exercise.itemId)
                updateActive {
                    if (it.exercises.getOrNull(it.index)?.id == exercise.id && it.feedback != Feedback.NONE) {
                        it.copy(nextDueAt = due)
                    } else {
                        it
                    }
                }
            }
            activeOrNull()?.let { persist(it) }
        }
    }

    private fun persist(active: SessionContent.Active) {
        if (finishing) return
        val snapshot = ActiveSessionState(
            sessionId = sessionId,
            lessonId = currentLessonId,
            startedAtEpochMs = startedAt,
            exercises = active.exercises,
            index = active.index,
            reviewsAttempted = reviewsAttempted,
            reviewsCorrect = reviewsCorrect,
            correctCount = correctCount,
            correctedCount = correctedCount,
            wrongCount = wrongCount,
            listeningCount = listeningCount,
            newItemIds = newItemIds.toSet(),
            scheduledItemIds = scheduledItemIds.toSet(),
        )
        enqueue { repository.saveActiveSession(snapshot) }
    }

    private fun enqueue(block: suspend () -> Unit) {
        pending.removeAll { it.isCompleted }
        val job = viewModelScope.launch { block() }
        pending += job
    }

    private fun activeOrNull(): SessionContent.Active? =
        _state.value.content as? SessionContent.Active

    private fun updateActive(transform: (SessionContent.Active) -> SessionContent.Active) {
        val active = activeOrNull() ?: return
        _state.value = SessionUiState(transform(active), reviewOnly = currentLessonId == null)
    }

    companion object {
        private const val REVIEW_PREFIX = "review-"
        fun factory(repository: LearningRepository, lessonId: String?): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T =
                    SessionViewModel(repository, lessonId) as T
            }
    }
}
