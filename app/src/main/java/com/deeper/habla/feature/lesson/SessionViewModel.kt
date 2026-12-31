package com.deeper.habla.feature.lesson

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.deeper.habla.core.common.AnswerChecker
import com.deeper.habla.core.common.AppResult
import com.deeper.habla.core.common.ReviewRating
import com.deeper.habla.core.content.ExerciseTypes
import com.deeper.habla.core.content.LearningRepository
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
    ) : SessionContent
    data class Done(val summary: SessionSummary) : SessionContent
    data object Failed : SessionContent
}

data class SessionUiState(val content: SessionContent = SessionContent.Loading)

class SessionViewModel(
    private val repository: LearningRepository,
    private val lessonId: String,
) : ViewModel() {
    private val _state = MutableStateFlow(SessionUiState())
    val state: StateFlow<SessionUiState> = _state.asStateFlow()

    private var sessionId: Long = 0
    private var startedAt: Long = 0
    private var reviewsAttempted = 0
    private var reviewsCorrect = 0
    private var correctCount = 0
    private var correctedCount = 0
    private var listeningCount = 0
    private val newItemIds = mutableSetOf<String>()

    init { load() }

    private fun load() {
        viewModelScope.launch {
            val now = System.currentTimeMillis()
            startedAt = now
            when (val started = repository.startSession(now)) {
                is AppResult.Success -> sessionId = started.value
                is AppResult.Failure -> {
                    _state.value = SessionUiState(SessionContent.Failed)
                    return@launch
                }
            }
            _state.value = when (val result = repository.sessionExercises(lessonId, now)) {
                is AppResult.Success -> SessionUiState(
                    SessionContent.Active(result.value, 0, null, "", Feedback.NONE, false),
                )
                is AppResult.Failure -> SessionUiState(SessionContent.Failed)
            }
        }
    }

    fun selectOption(option: String) = updateActive { it.copy(selectedOption = option) }

    fun typeAnswer(text: String) = updateActive { it.copy(typedAnswer = text) }

    fun check() {
        val active = activeOrNull() ?: return
        val exercise = active.exercises[active.index]
        if (exercise.exerciseType == ExerciseTypes.INTRO) {
            record(exercise, wasCorrect = true, wasRetry = false, rating = null)
            newItemIds += exercise.itemId
            advance(active)
            return
        }
        if (exercise.exerciseType == ExerciseTypes.SPEAKING) return
        val input = active.selectedOption ?: active.typedAnswer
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
        }
        val rating = when {
            active.retried -> null
            !correct -> ReviewRating.AGAIN
            exercise.exerciseType == ExerciseTypes.RECOGNITION ||
                exercise.exerciseType == ExerciseTypes.LISTENING ||
                exercise.exerciseType == ExerciseTypes.REVIEW -> ReviewRating.HARD
            else -> ReviewRating.GOOD
        }
        record(exercise, correct, active.retried, rating)
        _state.value = SessionUiState(
            active.copy(feedback = if (correct) Feedback.CORRECT else Feedback.WRONG),
        )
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
        it.copy(feedback = Feedback.NONE, retried = true, selectedOption = null, typedAnswer = "")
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
                    feedback = Feedback.NONE, retried = false,
                ),
            )
        }
    }

    private fun finish() {
        viewModelScope.launch {
            repository.completeSession(
                sessionId = sessionId, lessonId = lessonId,
                startedAtEpochMs = startedAt, nowEpochMs = System.currentTimeMillis(),
                reviewsAttempted = reviewsAttempted, reviewsCorrect = reviewsCorrect,
                newItemsSeen = newItemIds.size, listeningCompleted = listeningCount,
            )
            _state.value = SessionUiState(
                SessionContent.Done(
                    SessionSummary(
                        reviews = reviewsAttempted, newItems = newItemIds.size,
                        correct = correctCount, corrected = correctedCount,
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
        }
    }

    private fun activeOrNull(): SessionContent.Active? =
        _state.value.content as? SessionContent.Active

    private fun updateActive(transform: (SessionContent.Active) -> SessionContent.Active) {
        val active = activeOrNull() ?: return
        _state.value = SessionUiState(transform(active))
    }

    companion object {
        fun factory(repository: LearningRepository, lessonId: String): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T =
                    SessionViewModel(repository, lessonId) as T
            }
    }
}
