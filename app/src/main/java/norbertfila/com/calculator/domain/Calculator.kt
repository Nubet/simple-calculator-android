package norbertfila.com.calculator.domain

import java.math.BigDecimal
import java.math.MathContext
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.ln
import kotlin.math.log10
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.math.tan

object Calculator {
    const val MAX_INPUT_DIGITS = 16
    private val precision = MathContext.DECIMAL64
    private val scientificPrecision = MathContext(12)

    fun reduce(state: CalculatorState, action: CalculatorAction): CalculatorState {
        if (action == CalculatorAction.Clear) return CalculatorState()
        if (action == CalculatorAction.ClearEntry) {
            return if (state.entryCleared) CalculatorState()
            else
                state.copy(
                    input = "0",
                    mode = InputMode.EnteringNumber,
                    error = null,
                    completedCalculation = null,
                    completedFunction = null,
                    entryCleared = true,
                )
        }
        if (
            state.hasError &&
                action !is CalculatorAction.Digit &&
                action != CalculatorAction.DecimalPoint &&
                action != CalculatorAction.Delete &&
                action != CalculatorAction.ToggleSign
        ) {
            return state
        }
        val current =
            if (state.hasError) {
                state.copy(
                    input =
                        if (
                            action is CalculatorAction.Digit ||
                                action == CalculatorAction.DecimalPoint
                        )
                            "0"
                        else state.input,
                    mode = InputMode.EnteringNumber,
                    error = null,
                    completedCalculation = null,
                    completedFunction = null,
                    entryCleared = false,
                )
            } else state.copy(entryCleared = false, completedFunction = null)

        return try {
            when (action) {
                is CalculatorAction.Digit -> enterDigit(current, action.value)
                is CalculatorAction.SelectOperation -> selectOperation(current, action.operation)
                is CalculatorAction.ApplyFunction -> applyFunction(current, action.function)
                CalculatorAction.DecimalPoint -> enterDecimalPoint(current)
                CalculatorAction.Equals -> calculateResult(current)
                CalculatorAction.Delete -> deleteDigit(current)
                CalculatorAction.ToggleSign -> toggleSign(current)
                CalculatorAction.Percent -> applyPercent(current)
                CalculatorAction.Clear -> CalculatorState()
                CalculatorAction.ClearEntry -> error("Handled before reducing")
            }
        } catch (_: ArithmeticException) {
            current.copy(error = CalculationError.ArithmeticFailure, completedCalculation = null)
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
            return failedCalculation(left, operation, right, CalculationError.DivisionByZero)
        }
        val result =
            when (operation) {
                Operation.Add -> left.add(right, precision)
                Operation.Subtract -> left.subtract(right, precision)
                Operation.Multiply -> left.multiply(right, precision)
                Operation.Divide -> left.divide(right, precision)
                Operation.Power -> {
                    if (left.signum() == 0 && right.signum() <= 0) {
                        return failedCalculation(
                            left,
                            operation,
                            right,
                            CalculationError.InvalidInput,
                        )
                    }
                    val power = left.toDouble().pow(right.toDouble())
                    if (power.isNaN())
                        return failedCalculation(
                            left,
                            operation,
                            right,
                            CalculationError.InvalidInput,
                        )
                    finiteDecimal(power)
                }
            }
        return CalculatorState(
            input = format(result),
            mode = InputMode.ShowingResult,
            completedCalculation = Calculation(left, operation, right),
        )
    }

    private fun failedCalculation(
        left: BigDecimal,
        operation: Operation,
        right: BigDecimal,
        error: CalculationError,
    ): CalculatorState =
        CalculatorState(
            input = format(right),
            pendingOperation = PendingOperation(left, operation),
            error = error,
        )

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

    private fun applyFunction(
        state: CalculatorState,
        function: ScientificFunction,
    ): CalculatorState {
        if (state.mode == InputMode.AwaitingOperand) return state
        val number = state.input.toDouble()
        val radians = Math.toRadians(number % 360.0)
        val error =
            when {
                function == ScientificFunction.Sqrt && number < 0 ->
                    CalculationError.NegativeSquareRoot
                (function == ScientificFunction.Ln || function == ScientificFunction.Log) &&
                    number <= 0 -> CalculationError.NonPositiveLogarithm
                function == ScientificFunction.Tan && abs(cos(radians)) < 1e-12 ->
                    CalculationError.UndefinedTangent
                else -> null
            }
        if (error != null) return state.copy(error = error, completedCalculation = null)
        val result =
            when (function) {
                ScientificFunction.Sin -> sin(radians).let { if (abs(it) < 1e-15) 0.0 else it }
                ScientificFunction.Cos -> cos(radians).let { if (abs(it) < 1e-15) 0.0 else it }
                ScientificFunction.Tan -> tan(radians).let { if (abs(it) < 1e-15) 0.0 else it }
                ScientificFunction.Ln -> ln(number)
                ScientificFunction.Log -> log10(number)
                ScientificFunction.Sqrt -> sqrt(number)
                ScientificFunction.Square -> number * number
            }
        return state.copy(
            input = format(finiteDecimal(result)),
            completedFunction =
                if (state.pendingOperation == null)
                    FunctionCalculation(function, state.input.toBigDecimal())
                else null,
            mode =
                if (state.pendingOperation == null) InputMode.ShowingResult
                else InputMode.OperandReady,
            completedCalculation = null,
        )
    }

    private fun finiteDecimal(number: Double): BigDecimal {
        if (!number.isFinite()) throw ArithmeticException("Result is not finite")
        return BigDecimal.valueOf(number).round(scientificPrecision)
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

    private fun format(number: BigDecimal): String {
        if (!number.toDouble().isFinite()) throw ArithmeticException("Result is out of range")
        return number.stripTrailingZeros().toPlainString()
    }
}
