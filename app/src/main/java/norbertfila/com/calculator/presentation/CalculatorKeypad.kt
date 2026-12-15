package norbertfila.com.calculator.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import norbertfila.com.R
import norbertfila.com.calculator.domain.CalculatorAction
import norbertfila.com.calculator.domain.CalculatorAction.*
import norbertfila.com.calculator.domain.Operation

private val keyRows = listOf(
    listOf(Clear, ToggleSign, Percent, SelectOperation(Operation.Divide)),
    listOf(Digit(7), Digit(8), Digit(9), SelectOperation(Operation.Multiply)),
    listOf(Digit(4), Digit(5), Digit(6), SelectOperation(Operation.Subtract)),
    listOf(Digit(1), Digit(2), Digit(3), SelectOperation(Operation.Add)),
    listOf(Digit(0), DecimalPoint, Equals)
)

@Composable
fun CalculatorKeypad(
    selectedOperation: Operation?,
    onAction: (CalculatorAction) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        keyRows.forEach { row ->
            Row(Modifier.weight(1f), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                row.forEach { action ->
                    CalculatorKey(
                        action = action,
                        selected = action is SelectOperation && action.operation == selectedOperation,
                        onClick = { onAction(action) },
                        modifier = Modifier.weight(if (action == Digit(0)) 2f else 1f).fillMaxHeight()
                    )
                }
            }
        }
    }
}

@Composable
private fun CalculatorKey(action: CalculatorAction, selected: Boolean, onClick: () -> Unit, modifier: Modifier) {
    val colors = MaterialTheme.colorScheme
    val background = when {
        selected || action == Equals -> colors.primary
        action is SelectOperation -> colors.secondaryContainer
        action is Digit || action == DecimalPoint -> colors.surfaceContainerHigh
        else -> colors.tertiaryContainer
    }
    val foreground = when {
        selected || action == Equals -> colors.onPrimary
        action is SelectOperation -> colors.onSecondaryContainer
        action is Digit || action == DecimalPoint -> colors.onSurface
        else -> colors.onTertiaryContainer
    }
    val label = when (action) {
        is Digit -> action.value.toString()
        is SelectOperation -> action.operation.symbol
        Clear -> "C"
        ToggleSign -> "±"
        Percent -> "%"
        DecimalPoint -> "."
        Equals -> "="
        Delete -> "⌫"
    }
    val description = when (action) {
        Clear -> stringResource(R.string.clear)
        ToggleSign -> stringResource(R.string.toggle_sign)
        Percent -> stringResource(R.string.percent)
        DecimalPoint -> stringResource(R.string.decimal_point)
        Equals -> stringResource(R.string.equals)
        Delete -> stringResource(R.string.delete_digit)
        is SelectOperation -> stringResource(when (action.operation) {
            Operation.Add -> R.string.add
            Operation.Subtract -> R.string.subtract
            Operation.Multiply -> R.string.multiply
            Operation.Divide -> R.string.divide
        })
        is Digit -> label
    }
    Button(
        onClick = onClick,
        modifier = modifier.semantics { contentDescription = description },
        shape = MaterialTheme.shapes.large,
        colors = ButtonDefaults.buttonColors(containerColor = background, contentColor = foreground)
    ) {
        Text(label, fontSize = 28.sp)
    }
}
