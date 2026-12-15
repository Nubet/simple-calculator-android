package norbertfila.com.calculator.presentation

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import norbertfila.com.calculator.domain.Calculator
import norbertfila.com.calculator.domain.CalculatorAction
import norbertfila.com.calculator.domain.CalculatorState

class CalculatorViewModel(private val savedStateHandle: SavedStateHandle) : ViewModel() {
    var state by
        mutableStateOf(savedStateHandle.get<CalculatorState>(STATE_KEY) ?: CalculatorState())
        private set

    fun onAction(action: CalculatorAction) {
        state = Calculator.reduce(state, action)
        savedStateHandle[STATE_KEY] = state
    }

    private companion object {
        const val STATE_KEY = "calculator_state"
    }
}
