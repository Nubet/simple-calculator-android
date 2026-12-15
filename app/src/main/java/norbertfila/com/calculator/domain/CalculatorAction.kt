package norbertfila.com.calculator.domain

sealed interface CalculatorAction {
    data class Digit(val value: Int) : CalculatorAction {
        init {
            require(value in 0..9)
        }
    }

    data class SelectOperation(val operation: Operation) : CalculatorAction

    data class ApplyFunction(val function: ScientificFunction) : CalculatorAction

    data object DecimalPoint : CalculatorAction

    data object Equals : CalculatorAction

    data object Clear : CalculatorAction

    data object ClearEntry : CalculatorAction

    data object Delete : CalculatorAction

    data object ToggleSign : CalculatorAction

    data object Percent : CalculatorAction
}

enum class Operation(val symbol: String) {
    Add("+"),
    Subtract("−"),
    Multiply("×"),
    Divide("÷"),
    Power("^"),
}

enum class ScientificFunction(val label: String) {
    Sin("sin"),
    Cos("cos"),
    Tan("tan"),
    Ln("ln"),
    Log("log"),
    Sqrt("√"),
    Square("x²"),
}
