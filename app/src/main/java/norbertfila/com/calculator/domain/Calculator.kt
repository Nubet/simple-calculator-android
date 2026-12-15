package norbertfila.com.calculator.domain

import java.math.BigDecimal
import java.math.MathContext

object Calculator {
    private const val MAX_INPUT_DIGITS = 16
    private val precision = MathContext.DECIMAL64

    fun reduce(state: CalculatorState, action: CalculatorAction): CalculatorState {
        if (action == CalculatorAction.Clear) return CalculatorState()
        if (state.hasError && action == CalculatorAction.Delete) return CalculatorState()
        if (
            state.hasError &&
                action !is CalculatorAction.Digit &&
                action != CalculatorAction.DecimalPoint
        ) {
            return state
        }
        val current = if (state.hasError) CalculatorState() else state

        return try {
            when (action) {
                is CalculatorAction.Digit -> enterDigit(current, action.value)
                is CalculatorAction.SelectOperation -> selectOperation(current, action.operation)
                CalculatorAction.DecimalPoint -> enterDecimalPoint(current)
                CalculatorAction.Equals -> calculateResult(current)
                CalculatorAction.Delete -> deleteDigit(current)
                CalculatorAction.ToggleSign -> toggleSign(current)
                CalculatorAction.Percent -> applyPercent(current)
                CalculatorAction.Clear -> CalculatorState()
            }
        } catch (_: ArithmeticException) {
            CalculatorState(error = CalculationError.ArithmeticFailure)
        }
    }

    private fun enterDigit(state: CalculatorState, digit: Int): CalculatorState {
        val input = editableInput(state)
        if (input.count(Char::isDigit) >= MAX_INPUT_DIGITS) return state
        val nextInput =
            when (input) {
                "0" -> digit.toString()
                "-0" -> "-$digit"
                else -> input + digit
            }
        return state.copy(
            input = nextInput,
            mode = InputMode.EnteringNumber,
            completedCalculation = null,
        )
    }

    private fun enterDecimalPoint(state: CalculatorState): CalculatorState {
        val input = editableInput(state)
        return state.copy(
            input = if ('.' in input) input else "$input.",
            mode = InputMode.EnteringNumber,
            completedCalculation = null,
        )
    }

    private fun editableInput(state: CalculatorState): String =
        if (state.mode == InputMode.EnteringNumber) state.input else "0"

    private fun selectOperation(state: CalculatorState, operation: Operation): CalculatorState {
        val result =
            if (state.pendingOperation != null && state.mode != InputMode.AwaitingOperand) {
                calculateResult(state)
            } else state
        if (result.hasError) return result
        return result.copy(
            pendingOperation = PendingOperation(result.input.toBigDecimal(), operation),
            mode = InputMode.AwaitingOperand,
            completedCalculation = null,
        )
    }

    private fun calculateResult(state: CalculatorState): CalculatorState {
        if (state.mode == InputMode.AwaitingOperand) return state
        val pending = state.pendingOperation
        if (pending != null) {
            return evaluate(pending.leftOperand, pending.operation, state.input.toBigDecimal())
        }
        val previous =
            state.completedCalculation ?: return state.copy(mode = InputMode.ShowingResult)
        return evaluate(state.input.toBigDecimal(), previous.operation, previous.rightOperand)
    }

    private fun evaluate(
        left: BigDecimal,
        operation: Operation,
        right: BigDecimal,
    ): CalculatorState {
        if (operation == Operation.Divide && right.signum() == 0) {
            return CalculatorState(error = CalculationError.DivisionByZero)
        }
        val result =
            when (operation) {
                Operation.Add -> left.add(right, precision)
                Operation.Subtract -> left.subtract(right, precision)
                Operation.Multiply -> left.multiply(right, precision)
                Operation.Divide -> left.divide(right, precision)
            }
        return CalculatorState(
            input = format(result),
            mode = InputMode.ShowingResult,
            completedCalculation = Calculation(left, operation, right, result),
        )
    }

    private fun applyPercent(state: CalculatorState): CalculatorState {
        if (state.mode == InputMode.AwaitingOperand) return state
        val fraction = state.input.toBigDecimal().movePointLeft(2)
        val pending = state.pendingOperation
        val result =
            if (pending?.operation == Operation.Add || pending?.operation == Operation.Subtract) {
                pending.leftOperand.multiply(fraction, precision)
            } else fraction
        return state.copy(
            input = format(result),
            mode = if (pending == null) InputMode.ShowingResult else InputMode.OperandReady,
            completedCalculation = null,
        )
    }

    private fun deleteDigit(state: CalculatorState): CalculatorState {
        if (state.mode == InputMode.AwaitingOperand) {
            return state.copy(pendingOperation = null, mode = InputMode.EnteringNumber)
        }
        val input = state.input.dropLast(1).takeUnless { it.isEmpty() || it == "-" } ?: "0"
        return state.copy(
            input = input,
            mode = InputMode.EnteringNumber,
            completedCalculation = null,
        )
    }

    private fun toggleSign(state: CalculatorState): CalculatorState {
        val input = if (state.mode == InputMode.AwaitingOperand) "0" else state.input
        return state.copy(
            input = if (input.startsWith('-')) input.drop(1) else "-$input",
            mode =
                if (state.mode == InputMode.AwaitingOperand) InputMode.EnteringNumber
                else state.mode,
            completedCalculation = null,
        )
    }

    private fun format(number: BigDecimal): String = number.stripTrailingZeros().toPlainString()
}
