package com.deeper.habla.feature.lesson

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.deeper.habla.core.common.AnswerChecker
import com.deeper.habla.core.common.AppResult
import com.deeper.habla.core.common.ReviewRating
import com.deeper.habla.core.content.ExerciseTypes
import com.deeper.habla.core.content.LearningRepository
import com.deeper.habla.core.database.ContentItemEntity
import com.deeper.habla.core.database.ExerciseEntity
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
    ) : SessionContent
    /** A review was requested but nothing is due. */
    data object Empty : SessionContent
    data class Done(val summary: SessionSummary) : SessionContent
    data object Failed : SessionContent
}

data class SessionUiState(val content: SessionContent = SessionContent.Loading)

class SessionViewModel(
    private val repository: LearningRepository,
    private val lessonId: String?,
) : ViewModel() {
    private val _state = MutableStateFlow(SessionUiState())
    val state: StateFlow<SessionUiState> = _state.asStateFlow()

    private var sessionId: Long = 0
    private var startedAt: Long = 0
    private var reviewsAttempted = 0
    private var reviewsCorrect = 0
    private var correctCount = 0
    private var correctedCount = 0
    private var wrongCount = 0
    private var listeningCount = 0
    private val newItemIds = mutableSetOf<String>()

    init { load() }

    private fun load() {
        viewModelScope.launch {
            val now = System.currentTimeMillis()
            startedAt = now
            val exercises = repository.sessionExercises(lessonId, now)
            val items = repository.items()
            if (exercises !is AppResult.Success || items !is AppResult.Success) {
                _state.value = SessionUiState(SessionContent.Failed)
                return@launch
            }
            if (exercises.value.isEmpty()) {
                _state.value = SessionUiState(SessionContent.Empty)
                return@launch
            }
            // The log row is written only once there is something to practise.
            when (val started = repository.startSession(now)) {
                is AppResult.Success -> sessionId = started.value
                is AppResult.Failure -> {
                    _state.value = SessionUiState(SessionContent.Failed)
                    return@launch
                }
            }
            _state.value = SessionUiState(
                SessionContent.Active(
                    exercises.value, 0, null, "", Feedback.NONE, false,
                    items = items.value.associateBy { it.id },
                ),
            )
        }
    }

    fun selectOption(option: String) = updateActive { it.copy(selectedOption = option) }

    fun typeAnswer(text: String) = updateActive { it.copy(typedAnswer = text) }

    fun check() {
        val active = activeOrNull() ?: return
        if (active.feedback != Feedback.NONE) return
        val exercise = active.exercises[active.index]
        if (exercise.exerciseType == ExerciseTypes.INTRO) {
            record(exercise, wasCorrect = true, wasRetry = false, rating = null)
            newItemIds += exercise.itemId
            advance(active)
            return
        }
        if (exercise.exerciseType == ExerciseTypes.SPEAKING) return
        val input = active.selectedOption ?: active.typedAnswer
        if (input.isBlank()) return
        val accepted = exercise.acceptedAnswers.split("|").filter { it.isNotBlank() }
        val correct = AnswerChecker.isCorrect(input, exercise.expectedAnswer, accepted)
        if (exercise.exerciseType == ExerciseTypes.REVIEW && !active.retried) {
            reviewsAttempted++
            if (correct) reviewsCorrect++
        }
        if (exercise.exerciseType == ExerciseTypes.LISTENING && !active.retried) listeningCount++
        if (correct) {
            correctCount++
            if (active.retried) correctedCount++
        } else {
            wrongCount++
        }
        val rating = when {
            active.retried -> null
            !correct -> ReviewRating.AGAIN
            exercise.exerciseType == ExerciseTypes.RECOGNITION ||
                exercise.exerciseType == ExerciseTypes.LISTENING ||
                exercise.exerciseType == ExerciseTypes.REVIEW -> ReviewRating.HARD
            else -> ReviewRating.GOOD
        }
        _state.value = SessionUiState(
            active.copy(feedback = if (correct) Feedback.CORRECT else Feedback.WRONG),
        )
        record(exercise, correct, active.retried, rating)
    }

    fun selfAssess(couldSayIt: Boolean) {
        val active = activeOrNull() ?: return
        val exercise = active.exercises[active.index]
        record(
            exercise, wasCorrect = couldSayIt, wasRetry = false,
            rating = if (couldSayIt) ReviewRating.HARD else ReviewRating.AGAIN,
        )
        advance(active)
    }

    fun retry() = updateActive {
        it.copy(
            feedback = Feedback.NONE, retried = true, selectedOption = null, typedAnswer = "",
            nextDueAt = null,
        )
    }

    fun next() {
        val active = activeOrNull() ?: return
        advance(active)
    }

    private fun advance(active: SessionContent.Active) {
        val nextIndex = active.index + 1
        if (nextIndex >= active.exercises.size) {
            finish()
        } else {
            _state.value = SessionUiState(
                active.copy(
                    index = nextIndex, selectedOption = null, typedAnswer = "",
                    feedback = Feedback.NONE, retried = false, nextDueAt = null,
                ),
            )
        }
    }

    private fun finish() {
        viewModelScope.launch {
            val now = System.currentTimeMillis()
            repository.completeSession(
                sessionId = sessionId, lessonId = lessonId,
                startedAtEpochMs = startedAt, nowEpochMs = now,
                reviewsAttempted = reviewsAttempted, reviewsCorrect = reviewsCorrect,
                newItemsSeen = newItemIds.size, listeningCompleted = listeningCount,
            )
            _state.value = SessionUiState(
                SessionContent.Done(
                    SessionSummary(
                        reviews = reviewsAttempted, newItems = newItemIds.size,
                        correct = correctCount, corrected = correctedCount,
                        wrong = wrongCount, listening = listeningCount,
                        minutes = (now - startedAt + 59_999) / 60_000,
                        remainingDue = repository.dueCount(now),
                    ),
                ),
            )
        }
    }

    private fun record(
        exercise: ExerciseEntity,
        wasCorrect: Boolean,
        wasRetry: Boolean,
        rating: ReviewRating?,
    ) {
        viewModelScope.launch {
            repository.recordAnswer(
                sessionId, exercise, wasCorrect, wasRetry, rating,
                System.currentTimeMillis(),
            )
            if (rating != null) {
                val due = repository.nextDueAt(exercise.itemId)
                updateActive {
                    if (it.exercises[it.index].id == exercise.id && it.feedback != Feedback.NONE) {
                        it.copy(nextDueAt = due)
                    } else {
                        it
                    }
                }
            }
        }
    }

    private fun activeOrNull(): SessionContent.Active? =
        _state.value.content as? SessionContent.Active

    private fun updateActive(transform: (SessionContent.Active) -> SessionContent.Active) {
        val active = activeOrNull() ?: return
        _state.value = SessionUiState(transform(active))
    }

    companion object {
        fun factory(repository: LearningRepository, lessonId: String?): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T =
                    SessionViewModel(repository, lessonId) as T
            }
    }
}
