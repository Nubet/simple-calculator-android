package norbertfila.com.calculator.presentation

import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import norbertfila.com.R
import norbertfila.com.calculator.domain.CalculatorAction
import norbertfila.com.calculator.domain.CalculatorAction.*
import norbertfila.com.calculator.domain.Operation
import norbertfila.com.calculator.domain.ScientificFunction

private val keyRows =
    listOf(
        listOf(Clear, ClearEntry, Delete),
        listOf(Digit(7), Digit(8), Digit(9)),
        listOf(Digit(4), Digit(5), Digit(6)),
        listOf(Digit(1), Digit(2), Digit(3)),
        listOf(ToggleSign, Digit(0), DecimalPoint),
    )

private val operatorKeys =
    listOf(Operation.Divide, Operation.Multiply, Operation.Subtract, Operation.Add).map {
        SelectOperation(it)
    } + Equals

@Composable
fun CalculatorKeypad(
    onAction: (CalculatorAction) -> Unit,
    modifier: Modifier = Modifier,
    advanced: Boolean = false,
    wide: Boolean = false,
    selectedOperation: Operation? = null,
) {
    if (advanced && wide) {
        Row(modifier, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            ScientificKeypad(onAction, Modifier.weight(0.36f).fillMaxSize(), selectedOperation)
            BasicKeypad(onAction, Modifier.weight(0.64f).fillMaxSize(), selectedOperation)
        }
    } else {
        Column(modifier, verticalArrangement = Arrangement.spacedBy(8.dp)) {
            if (advanced) {
                ScientificKeypad(onAction, Modifier.fillMaxWidth().weight(3f), selectedOperation)
            }
            BasicKeypad(onAction, Modifier.fillMaxWidth().weight(5f), selectedOperation)
        }
    }
}

@Composable
private fun ScientificKeypad(
    onAction: (CalculatorAction) -> Unit,
    modifier: Modifier,
    selectedOperation: Operation?,
) {
    val actions =
        ScientificFunction.entries.map { ApplyFunction(it) } +
            listOf(SelectOperation(Operation.Power), Percent)
    Column(
        modifier
            .clip(RoundedCornerShape(24.dp))
            .background(MaterialTheme.colorScheme.surfaceContainer),
    ) {
        actions.chunked(3).forEach { row ->
            Row(Modifier.weight(1f)) {
                row.forEach { action ->
                    CalculatorKey(
                        action,
                        onAction,
                        Modifier.weight(1f).fillMaxSize(),
                        action is SelectOperation && action.operation == selectedOperation,
                    )
                }
            }
        }
    }
}

@Composable
private fun BasicKeypad(
    onAction: (CalculatorAction) -> Unit,
    modifier: Modifier,
    selectedOperation: Operation?,
) {
    Row(modifier, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Column(Modifier.weight(1f)) {
            keyRows.forEach { row ->
                Row(Modifier.weight(1f)) {
                    row.forEach { action ->
                        CalculatorKey(action, onAction, Modifier.weight(1f).fillMaxSize())
                    }
                }
            }
        }
        Column(
            Modifier.width(56.dp * LocalDensity.current.fontScale.coerceIn(1f, 1.5f))
                .clip(RoundedCornerShape(24.dp))
                .background(MaterialTheme.colorScheme.surfaceContainer),
        ) {
            operatorKeys.forEach { action ->
                CalculatorKey(
                    action,
                    onAction,
                    Modifier.weight(1f).fillMaxWidth(),
                    action is SelectOperation && action.operation == selectedOperation,
                )
            }
        }
    }
}

@Composable
private fun CalculatorKey(
    action: CalculatorAction,
    onAction: (CalculatorAction) -> Unit,
    modifier: Modifier,
    isSelected: Boolean = false,
) {
    val label = action.label()
    val description = action.descriptionResource()?.let { stringResource(it) } ?: label
    val colors = MaterialTheme.colorScheme
    TextButton(
        onClick = { onAction(action) },
        modifier =
            modifier.semantics {
                contentDescription = description
                if (action is SelectOperation) selected = isSelected
            },
        shape = RoundedCornerShape(18.dp),
        contentPadding = PaddingValues(0.dp),
        colors =
            ButtonDefaults.textButtonColors(
                containerColor =
                    if (action == Equals || isSelected) colors.primary else Color.Transparent,
                contentColor =
                    when {
                        action == Equals || isSelected -> colors.onPrimary
                        action == Clear || action == ClearEntry || action == Delete ->
                            colors.primary
                        else -> colors.onSurface
                    },
            ),
    ) {
        Text(
            label,
            maxLines = 1,
            fontSize =
                if (
                    action is ApplyFunction ||
                        action == ClearEntry ||
                        action == SelectOperation(Operation.Power)
                )
                    18.sp
                else if (action == Clear || action == Delete || action == Percent) 22.sp else 30.sp,
        )
    }
}

private fun CalculatorAction.label(): String =
    when (this) {
        is Digit -> value.toString()
        is SelectOperation -> if (operation == Operation.Power) "x^y" else operation.symbol
        Clear -> "AC"
        ClearEntry -> "CE"
        is ApplyFunction -> function.label
        Delete -> "⌫"
        ToggleSign -> "±"
        Percent -> "%"
        DecimalPoint -> "."
        Equals -> "="
    }

@StringRes
private fun CalculatorAction.descriptionResource(): Int? =
    when (this) {
        Clear -> R.string.clear
        ClearEntry -> R.string.clear_entry
        is ApplyFunction ->
            when (function) {
                ScientificFunction.Sin -> R.string.sine
                ScientificFunction.Cos -> R.string.cosine
                ScientificFunction.Tan -> R.string.tangent
                ScientificFunction.Ln -> R.string.natural_log
                ScientificFunction.Log -> R.string.logarithm
                ScientificFunction.Sqrt -> R.string.square_root
                ScientificFunction.Square -> R.string.square
            }
        Delete -> R.string.delete_digit
        ToggleSign -> R.string.toggle_sign
        Percent -> R.string.percent
        DecimalPoint -> R.string.decimal_point
        Equals -> R.string.equals
        is SelectOperation ->
            when (operation) {
                Operation.Add -> R.string.add
                Operation.Subtract -> R.string.subtract
                Operation.Multiply -> R.string.multiply
                Operation.Divide -> R.string.divide
                Operation.Power -> R.string.power
            }
        is Digit -> null
    }
