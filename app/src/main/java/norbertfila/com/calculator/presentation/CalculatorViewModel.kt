package norbertfila.com.calculator.presentation

import android.os.Bundle
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.core.os.bundleOf
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import norbertfila.com.calculator.domain.Calculator
import norbertfila.com.calculator.domain.CalculatorAction
import norbertfila.com.calculator.domain.CalculatorState
import norbertfila.com.calculator.domain.Operation

class CalculatorViewModel(private val savedStateHandle: SavedStateHandle) : ViewModel() {
    var state by mutableStateOf(restoreState(savedStateHandle[STATE_KEY]))
        private set

    fun onAction(action: CalculatorAction) {
        state = Calculator.reduce(state, action)
        savedStateHandle[STATE_KEY] = bundleOf(
            "input" to state.input,
            "operand" to state.operand,
            "operation" to state.operation?.name,
            "startsNewInput" to state.startsNewInput,
            "hasError" to state.hasError
        )
    }

    private fun restoreState(saved: Bundle?): CalculatorState {
        if (saved == null) return CalculatorState()
        return CalculatorState(
            input = saved.getString("input", "0"),
            operand = saved.getString("operand"),
            operation = saved.getString("operation")?.let(Operation::valueOf),
            startsNewInput = saved.getBoolean("startsNewInput", true),
            hasError = saved.getBoolean("hasError")
        )
    }

    private companion object {
        const val STATE_KEY = "calculator"
    }
}
