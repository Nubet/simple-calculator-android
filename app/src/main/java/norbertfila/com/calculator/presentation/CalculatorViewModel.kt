package norbertfila.com.calculator.presentation

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import norbertfila.com.calculator.domain.Calculator
import norbertfila.com.calculator.domain.CalculatorAction
import norbertfila.com.calculator.domain.CalculatorState
import norbertfila.com.calculator.domain.InputMode

class CalculatorViewModel(private val savedStateHandle: SavedStateHandle) : ViewModel() {
    var state by
        mutableStateOf(savedStateHandle.get<CalculatorState>(STATE_KEY) ?: CalculatorState())
        private set

    private var history by
        mutableStateOf(savedStateHandle.get<ArrayList<String>>("history")?.toList().orEmpty())

    val expression: String
        get() {
            state.completedCalculation?.let { calculation ->
                return formatNumber(calculation.leftOperand.toPlainString()) +
                    calculation.operation.symbol +
                    formatNumber(calculation.rightOperand.toPlainString())
            }
            val pending = state.pendingOperation ?: return ""
            return formatNumber(pending.leftOperand.toPlainString()) +
                pending.operation.symbol +
                if (state.mode == InputMode.AwaitingOperand) "" else formatNumber(state.input)
        }

    val visibleHistory: List<String>
        get() =
            (if (state.completedCalculation != null) history.dropLast(1) else history).takeLast(3)

    fun onAction(action: CalculatorAction) {
        state = Calculator.reduce(state, action)
        if (action == CalculatorAction.Equals && state.completedCalculation != null) {
            history = (history + "$expression\n= ${formatNumber(state.input)}").takeLast(4)
        }
        savedStateHandle[STATE_KEY] = state
        savedStateHandle["history"] = ArrayList(history)
    }

    private companion object {
        const val STATE_KEY = "calculator_state"
    }
}
