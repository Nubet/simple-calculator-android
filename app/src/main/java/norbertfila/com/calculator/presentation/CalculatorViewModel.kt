package norbertfila.com.calculator.presentation

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import java.io.Serializable
import norbertfila.com.calculator.domain.Calculation
import norbertfila.com.calculator.domain.Calculator
import norbertfila.com.calculator.domain.CalculatorAction
import norbertfila.com.calculator.domain.CalculatorState

class CalculatorViewModel(private val savedStateHandle: SavedStateHandle) : ViewModel() {
    private var session by
        mutableStateOf(
            savedStateHandle.get<CalculatorSession>(SESSION_KEY) ?: CalculatorSession(),
        )

    val state: CalculatorState
        get() = session.calculator

    val history: List<Calculation>
        get() = session.history

    fun onAction(action: CalculatorAction) {
        val next = Calculator.reduce(state, action)
        val history =
            if (
                action == CalculatorAction.Clear ||
                    (action == CalculatorAction.ClearEntry && state.entryCleared)
            )
                emptyList()
            else archiveCompletedCalculation(state, next, action)
        session = CalculatorSession(next, history)
        saveState()
    }

    private fun archiveCompletedCalculation(
        previous: CalculatorState,
        next: CalculatorState,
        action: CalculatorAction,
    ): List<Calculation> {
        val completed = previous.completedCalculation ?: return history
        val isLeavingResult = next.completedCalculation == null
        if (!isLeavingResult && action != CalculatorAction.Equals) return history
        return (history + completed).takeLast(MAX_HISTORY_ENTRIES)
    }

    private fun saveState() {
        savedStateHandle[SESSION_KEY] = session
    }

    private companion object {
        const val SESSION_KEY = "calculator_session"
        const val MAX_HISTORY_ENTRIES = 3
    }
}

private data class CalculatorSession(
    val calculator: CalculatorState = CalculatorState(),
    val history: List<Calculation> = emptyList(),
) : Serializable
