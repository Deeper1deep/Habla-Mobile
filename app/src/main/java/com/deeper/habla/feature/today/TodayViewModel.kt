package com.deeper.habla.feature.today

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.deeper.habla.core.common.AppResult
import com.deeper.habla.core.content.LearningRepository
import com.deeper.habla.core.content.TodaySummary
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

sealed interface TodayContent {
    data object Loading : TodayContent
    data class Ready(val summary: TodaySummary) : TodayContent
    data object Failed : TodayContent
}

data class TodayUiState(val content: TodayContent = TodayContent.Loading)

class TodayViewModel(private val repository: LearningRepository) : ViewModel() {
    private val _state = MutableStateFlow(TodayUiState())
    val state: StateFlow<TodayUiState> = _state.asStateFlow()

    fun load() {
        viewModelScope.launch {
            // Keep the last content on screen while refreshing after a session.
            if (_state.value.content !is TodayContent.Ready) {
                _state.value = TodayUiState(TodayContent.Loading)
            }
            val now = System.currentTimeMillis()
            // Parsing the bundled course and seeding Room must stay off the main thread.
            val result = withContext(Dispatchers.IO) {
                when (val seeded = repository.seedIfNeeded(now)) {
                    is AppResult.Failure -> seeded
                    is AppResult.Success -> repository.today(now)
                }
            }
            _state.value = when (result) {
                is AppResult.Success -> TodayUiState(TodayContent.Ready(result.value))
                is AppResult.Failure -> TodayUiState(TodayContent.Failed)
            }
        }
    }

    companion object {
        fun factory(repository: LearningRepository): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T =
                    TodayViewModel(repository) as T
            }
    }
}
