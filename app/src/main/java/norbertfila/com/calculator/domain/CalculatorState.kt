package norbertfila.com.calculator.domain

data class CalculatorState(
    val input: String = "0",
    val operand: String? = null,
    val operation: Operation? = null,
    val startsNewInput: Boolean = true,
    val hasError: Boolean = false,
)
