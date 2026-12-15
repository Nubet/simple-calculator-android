package norbertfila.com.calculator.presentation

import androidx.annotation.StringRes
import java.math.BigDecimal
import java.text.NumberFormat
import java.util.Locale
import norbertfila.com.R
import norbertfila.com.calculator.domain.Calculation
import norbertfila.com.calculator.domain.CalculationError
import norbertfila.com.calculator.domain.CalculatorState
import norbertfila.com.calculator.domain.InputMode
import norbertfila.com.calculator.domain.ScientificFunction

@StringRes
internal fun CalculationError.messageResource(): Int =
    when (this) {
        CalculationError.DivisionByZero -> R.string.calculation_error
        CalculationError.ArithmeticFailure -> R.string.arithmetic_error
        CalculationError.InvalidInput -> R.string.invalid_input
        CalculationError.NegativeSquareRoot -> R.string.negative_square_root
        CalculationError.NonPositiveLogarithm -> R.string.non_positive_logarithm
        CalculationError.UndefinedTangent -> R.string.undefined_tangent
    }

internal fun formatNumber(input: String): String {
    val parts = input.removePrefix("-").split('.', limit = 2)
    val integer = NumberFormat.getIntegerInstance(Locale.US).format(parts[0].toBigInteger())
    val sign = if (input.startsWith('-')) "−" else ""
    return sign + integer + if (parts.size == 2) ".${parts[1]}" else ""
}

internal fun formatNumber(number: BigDecimal): String =
    formatNumber(number.stripTrailingZeros().toPlainString())

internal fun Calculation.expressionText(): String =
    formatNumber(leftOperand) + operation.symbol + formatNumber(rightOperand)

internal fun CalculatorState.expressionText(): String {
    completedFunction?.let {
        val operand = formatNumber(it.operand)
        return when (it.function) {
            ScientificFunction.Sin,
            ScientificFunction.Cos,
            ScientificFunction.Tan -> "${it.function.label}($operand°)"
            ScientificFunction.Square -> "($operand)²"
            else -> "${it.function.label}($operand)"
        }
    }
    completedCalculation?.let {
        return it.expressionText()
    }
    val pending = pendingOperation ?: return ""
    val rightOperand = if (mode == InputMode.AwaitingOperand) "" else formatNumber(input)
    return formatNumber(pending.leftOperand) + pending.operation.symbol + rightOperand
}
