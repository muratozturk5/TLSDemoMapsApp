package com.muratozturk.tlsdemomapapp.common

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

abstract class MVIBaseViewModel<State, Event, Effect>(protected val savedStateHandle: SavedStateHandle) :
    ViewModel() {

    private val _uiState by lazy(initializer = {
        MutableStateFlow(value = initialState(savedStateHandle))
    })

    val uiState get() = _uiState.asStateFlow()

    private val _effect = MutableSharedFlow<Effect>(
        replay = 0,
        extraBufferCapacity = 1,
        onBufferOverflow = BufferOverflow.DROP_OLDEST
    )
    val effect: SharedFlow<Effect> = _effect.asSharedFlow()

    abstract fun handleEvent(event: Event)

    abstract fun initialState(savedStateHandle: SavedStateHandle): State
    protected fun updateState(block: State.() -> State) {
        _uiState.update(function = block)
    }

    protected fun sendEffect(effect: Effect) {
        viewModelScope.launch {
            _effect.emit(effect)
        }
    }
}