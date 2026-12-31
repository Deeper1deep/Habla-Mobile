package com.deeper.habla.feature.today

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.deeper.habla.core.common.AppResult
import com.deeper.habla.core.common.DayActivity
import com.deeper.habla.core.common.lastSevenDays
import com.deeper.habla.core.content.LearningRepository
import com.deeper.habla.core.content.TodaySummary
import java.time.ZoneId
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map

import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface TodayContent {
    data object Loading : TodayContent
    data class Ready(val summary: TodaySummary) : TodayContent
    data object Failed : TodayContent
}

data class TodayUiState(val content: TodayContent = TodayContent.Loading)

class TodayViewModel(private val repository: LearningRepository) : ViewModel() {
    private val _state = MutableStateFlow(TodayUiState())
    val state: StateFlow<TodayUiState> = _state.asStateFlow()

    val week: StateFlow<List<DayActivity>> = repository.observeCompletedSessionLogs()

        .map { logs ->
            lastSevenDays(
                logs.mapNotNull { it.finishedAtEpochMs },
                System.currentTimeMillis(),
                ZoneId.systemDefault(),
            )
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    fun load() {
        viewModelScope.launch {
            if (_state.value.content !is TodayContent.Ready) {
                _state.value = TodayUiState(TodayContent.Loading)
            }
            val now = System.currentTimeMillis()
            repository.seedIfNeeded(now)

            _state.value = when (val result = repository.today(now)) {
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
