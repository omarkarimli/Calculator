package com.omarkarimli.calculator.presentation.history

import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.omarkarimli.calculator.domain.model.HistoryItem
import com.omarkarimli.calculator.domain.usecase.history.ClearHistoryUseCase
import com.omarkarimli.calculator.domain.usecase.history.DeleteHistoryItemUseCase
import com.omarkarimli.calculator.domain.usecase.history.ObserveHistoryUseCase
import com.omarkarimli.calculator.domain.usecase.history.RestoreHistoryItemUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@Immutable
data class HistoryState(
    val items: List<HistoryItem> = emptyList(),
    val isLoading: Boolean = true,
    val showClearConfirmation: Boolean = false,
)

sealed interface HistoryIntent {
    data class UseExpression(val item: HistoryItem) : HistoryIntent
    data class UseResult(val item: HistoryItem) : HistoryIntent
    data class Copy(val item: HistoryItem) : HistoryIntent
    data class Delete(val item: HistoryItem) : HistoryIntent
    data class Undo(val item: HistoryItem) : HistoryIntent
    data object RequestClearAll : HistoryIntent
    data object ConfirmClearAll : HistoryIntent
    data object DismissClearAll : HistoryIntent
}

sealed interface HistoryEffect {
    /** Return to the calculator with this expression loaded. */
    data class Reuse(val expression: String) : HistoryEffect
    data class CopyToClipboard(val text: String) : HistoryEffect
    data class ShowUndo(val item: HistoryItem) : HistoryEffect
}

@HiltViewModel
class HistoryViewModel @Inject constructor(
    observeHistory: ObserveHistoryUseCase,
    private val deleteItem: DeleteHistoryItemUseCase,
    private val restoreItem: RestoreHistoryItemUseCase,
    private val clearHistory: ClearHistoryUseCase,
) : ViewModel() {

    private val showConfirmation = MutableStateFlow(false)

    val state: StateFlow<HistoryState> = combine(observeHistory(), showConfirmation) { items, confirm ->
        HistoryState(items = items, isLoading = false, showClearConfirmation = confirm && items.isNotEmpty())
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), HistoryState())

    private val _effects = Channel<HistoryEffect>(Channel.BUFFERED)
    val effects: Flow<HistoryEffect> = _effects.receiveAsFlow()

    fun onIntent(intent: HistoryIntent) {
        when (intent) {
            is HistoryIntent.UseExpression -> send(HistoryEffect.Reuse(intent.item.expression))
            is HistoryIntent.UseResult -> send(HistoryEffect.Reuse(intent.item.result))
            is HistoryIntent.Copy -> send(HistoryEffect.CopyToClipboard(intent.item.result))
            is HistoryIntent.Delete -> viewModelScope.launch {
                deleteItem(intent.item.id)
                _effects.send(HistoryEffect.ShowUndo(intent.item))
            }
            is HistoryIntent.Undo -> viewModelScope.launch { restoreItem(intent.item) }
            HistoryIntent.RequestClearAll -> showConfirmation.value = true
            HistoryIntent.DismissClearAll -> showConfirmation.value = false
            HistoryIntent.ConfirmClearAll -> viewModelScope.launch {
                showConfirmation.value = false
                clearHistory()
            }
        }
    }

    private fun send(effect: HistoryEffect) {
        viewModelScope.launch { _effects.send(effect) }
    }
}
