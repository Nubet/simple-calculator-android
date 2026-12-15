package norbertfila.com.calculator.domain

import java.io.Serializable
import java.math.BigDecimal

private val decimalInput = Regex("-?[0-9]+(?:\\.[0-9]*)?")

data class CalculatorState(
    val input: String = "0",
    val pendingOperation: PendingOperation? = null,
    val mode: InputMode = InputMode.EnteringNumber,
    val error: CalculationError? = null,
    val completedCalculation: Calculation? = null,
    val completedFunction: FunctionCalculation? = null,
    val entryCleared: Boolean = false,
) : Serializable {
    init {
        require(decimalInput.matches(input)) { "Input must use plain decimal notation" }
        require(mode != InputMode.AwaitingOperand || pendingOperation != null)
        require(mode != InputMode.OperandReady || pendingOperation != null)
        require(mode != InputMode.ShowingResult || pendingOperation == null)
        require(completedCalculation == null || mode == InputMode.ShowingResult)
    }

    val hasError: Boolean
        get() = error != null

    val isShowingResult: Boolean
        get() = mode == InputMode.ShowingResult
}

enum class InputMode {
    EnteringNumber,
    AwaitingOperand,
    OperandReady,
    ShowingResult,
}

enum class CalculationError {
    DivisionByZero,
    ArithmeticFailure,
    InvalidInput,
    NegativeSquareRoot,
    NonPositiveLogarithm,
    UndefinedTangent,
}

data class PendingOperation(val leftOperand: BigDecimal, val operation: Operation) : Serializable

data class FunctionCalculation(val function: ScientificFunction, val operand: BigDecimal) :
    Serializable

data class Calculation(
    val leftOperand: BigDecimal,
    val operation: Operation,
    val rightOperand: BigDecimal,
) : Serializable
