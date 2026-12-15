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

    private var completedExpression by
        mutableStateOf(savedStateHandle.get<String>("expression").orEmpty())
    private var history by
        mutableStateOf(savedStateHandle.get<ArrayList<String>>("history")?.toList().orEmpty())

    val expression: String
        get() = completedExpression.ifEmpty {
            state.operation
                ?.let { operation ->
                    formatNumber(state.operand ?: "0") +
                        operation.symbol +
                        if (state.startsNewInput) "" else formatNumber(state.input)
                }
                .orEmpty()
        }

    val visibleHistory: List<String>
        get() = (if (completedExpression.isNotEmpty()) history.dropLast(1) else history).takeLast(3)

    fun onAction(action: CalculatorAction) {
        val previous = state
        state = Calculator.reduce(state, action)
        if (action == CalculatorAction.Equals && previous.operation != null && !state.hasError) {
            completedExpression =
                formatNumber(previous.operand ?: "0") +
                    previous.operation.symbol +
                    formatNumber(previous.input)
            history = (history + "$completedExpression\n= ${formatNumber(state.input)}").takeLast(4)
        } else if (action != CalculatorAction.Equals) {
            completedExpression = ""
        }
        savedStateHandle["expression"] = completedExpression
        savedStateHandle["history"] = ArrayList(history)
        savedStateHandle[STATE_KEY] =
            bundleOf(
                "input" to state.input,
                "operand" to state.operand,
                "operation" to state.operation?.name,
                "startsNewInput" to state.startsNewInput,
                "hasError" to state.hasError,
            )
    }

    private fun restoreState(saved: Bundle?): CalculatorState {
        if (saved == null) return CalculatorState()
        return CalculatorState(
            input = saved.getString("input", "0"),
            operand = saved.getString("operand"),
            operation = saved.getString("operation")?.let(Operation::valueOf),
            startsNewInput = saved.getBoolean("startsNewInput", true),
            hasError = saved.getBoolean("hasError"),
        )
    }

    private companion object {
        const val STATE_KEY = "calculator"
    }
}
