package norbertfila.com.calculator.domain

import java.math.BigDecimal
import java.math.MathContext

object Calculator {
    private const val MAX_INPUT_DIGITS = 16
    private val precision = MathContext.DECIMAL64

    fun reduce(state: CalculatorState, action: CalculatorAction): CalculatorState {
        if (action == CalculatorAction.Clear) return CalculatorState()
        val current = if (state.hasError) CalculatorState() else state

        return try {
            when (action) {
                is CalculatorAction.Digit -> enterDigit(current, action.value)
                is CalculatorAction.SelectOperation -> selectOperation(current, action.operation)
                CalculatorAction.DecimalPoint -> enterDecimalPoint(current)
                CalculatorAction.Equals -> calculateResult(current)
                CalculatorAction.Delete -> deleteDigit(current)
                CalculatorAction.ToggleSign ->
                    current.copy(
                        input =
                            toggleSign(
                                if (current.operation != null && current.startsNewInput) "0"
                                else current.input,
                            ),
                        startsNewInput = false,
                    )
                CalculatorAction.Percent -> applyPercent(current)
                CalculatorAction.Clear -> CalculatorState()
            }
        } catch (_: ArithmeticException) {
            CalculatorState(hasError = true)
        }
    }

    private fun enterDigit(state: CalculatorState, digit: Int): CalculatorState {
        val input = if (state.startsNewInput) "0" else state.input
        if (input.count(Char::isDigit) >= MAX_INPUT_DIGITS) return state
        val nextInput =
            when (input) {
                "0" -> digit.toString()
                "-0" -> "-$digit"
                else -> input + digit
            }
        return state.copy(input = nextInput, startsNewInput = false)
    }

    private fun enterDecimalPoint(state: CalculatorState): CalculatorState {
        val input = if (state.startsNewInput) "0" else state.input
        return state.copy(
            input = if ('.' in input) input else "$input.",
            startsNewInput = false,
        )
    }

    private fun selectOperation(state: CalculatorState, operation: Operation): CalculatorState {
        val result =
            if (state.operation != null && !state.startsNewInput) {
                calculateResult(state)
            } else state
        return result.copy(operand = result.input, operation = operation, startsNewInput = true)
    }

    private fun calculateResult(state: CalculatorState): CalculatorState {
        val operation = state.operation ?: return state
        val left = state.operand?.toBigDecimal() ?: return state
        val right = state.input.toBigDecimal()
        val result =
            when (operation) {
                Operation.Add -> left.add(right, precision)
                Operation.Subtract -> left.subtract(right, precision)
                Operation.Multiply -> left.multiply(right, precision)
                Operation.Divide -> left.divide(right, precision)
            }
        return CalculatorState(input = format(result))
    }

    private fun applyPercent(state: CalculatorState): CalculatorState {
        val fraction = state.input.toBigDecimal().movePointLeft(2)
        val result =
            when (state.operation) {
                Operation.Add,
                Operation.Subtract ->
                    (state.operand?.toBigDecimal() ?: BigDecimal.ZERO).multiply(fraction, precision)
                else -> fraction
            }
        return state.copy(input = format(result), startsNewInput = false)
    }

    private fun deleteDigit(state: CalculatorState): CalculatorState {
        if (state.startsNewInput) return state
        val input = state.input.dropLast(1).takeUnless { it.isEmpty() || it == "-" } ?: "0"
        return state.copy(input = input)
    }

    private fun toggleSign(input: String): String =
        when {
            input.startsWith('-') -> input.drop(1)
            else -> "-$input"
        }

    private fun format(number: BigDecimal): String = number.stripTrailingZeros().toPlainString()
}
