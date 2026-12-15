package norbertfila.com.calculator.presentation

import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import norbertfila.com.R
import norbertfila.com.calculator.domain.Calculation
import norbertfila.com.calculator.domain.CalculationError
import norbertfila.com.calculator.domain.CalculatorAction
import norbertfila.com.calculator.domain.CalculatorState
import norbertfila.com.calculator.domain.InputMode
import norbertfila.com.calculator.domain.Operation
import norbertfila.com.ui.theme.SimpleCalculatorTheme

@Composable
fun CalculatorScreen(
    advanced: Boolean = false,
    onBack: () -> Unit = {},
    viewModel: CalculatorViewModel = viewModel(),
) {
    val context = LocalContext.current
    val error = viewModel.state.error
    LaunchedEffect(error) {
        val message =
            when (error) {
                CalculationError.DivisionByZero -> R.string.calculation_error
                CalculationError.ArithmeticFailure -> R.string.arithmetic_error
                CalculationError.InvalidInput -> R.string.invalid_input
                null -> null
            }
        if (message != null) Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
    }
    CalculatorContent(viewModel.state, viewModel.history, viewModel::onAction, advanced, onBack)
}

@Composable
private fun CalculatorContent(
    state: CalculatorState,
    history: List<Calculation>,
    onAction: (CalculatorAction) -> Unit,
    advanced: Boolean = false,
    onBack: () -> Unit = {},
) {
    val fontScale = LocalDensity.current.fontScale
    Scaffold { padding ->
        Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
            BoxWithConstraints(
                Modifier.widthIn(max = 1100.dp)
                    .fillMaxSize()
                    .padding(horizontal = 20.dp, vertical = 8.dp),
            ) {
                val wide = maxWidth >= 600.dp && maxWidth > maxHeight
                val minimumHeight =
                    when {
                        wide -> 304.dp
                        advanced -> 660.dp
                        else -> 520.dp
                    } * fontScale
                Column(
                    Modifier.fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .height(maxOf(maxHeight, minimumHeight)),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        TextButton(onClick = onBack) { Text(stringResource(R.string.back)) }
                        Text(
                            stringResource(
                                if (advanced) R.string.advanced_calculator
                                else R.string.simple_calculator,
                            ),
                            Modifier.weight(1f).padding(horizontal = 12.dp),
                            style = MaterialTheme.typography.titleMedium,
                        )
                        if (advanced)
                            Text(stringResource(R.string.degrees), Modifier.padding(12.dp))
                    }
                    if (wide) {
                        Row(
                            Modifier.weight(1f).fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(20.dp),
                        ) {
                            DisplayPanel(
                                state,
                                history,
                                Modifier.weight(if (advanced) 0.28f else 0.4f).fillMaxSize(),
                            )
                            CalculatorKeypad(
                                onAction,
                                Modifier.weight(if (advanced) 0.72f else 0.6f).fillMaxSize(),
                                advanced,
                                wide = true,
                            )
                        }
                    } else {
                        Column(Modifier.widthIn(max = 600.dp).fillMaxWidth().weight(1f)) {
                            DisplayPanel(state, history, Modifier.weight(1f).fillMaxWidth())
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                            CalculatorKeypad(
                                onAction,
                                Modifier.fillMaxWidth()
                                    .height((if (advanced) 448.dp else 280.dp) * fontScale)
                                    .padding(top = 8.dp),
                                advanced,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DisplayPanel(state: CalculatorState, history: List<Calculation>, modifier: Modifier) {
    Column(modifier) {
        CalculationHistory(history, Modifier.weight(1f).fillMaxWidth())
        CalculatorDisplay(state, Modifier.fillMaxWidth().padding(top = 12.dp, bottom = 16.dp))
    }
}

@Preview(showBackground = true, widthDp = 320, heightDp = 620)
@Composable
private fun CalculatorPreview() {
    val calculation =
        Calculation(
            "36942".toBigDecimal(),
            Operation.Subtract,
            "15692".toBigDecimal(),
            "21250".toBigDecimal(),
        )
    SimpleCalculatorTheme {
        CalculatorContent(
            CalculatorState(
                input = "21250",
                mode = InputMode.ShowingResult,
                completedCalculation = calculation,
            ),
            listOf(
                Calculation(
                    "42".toBigDecimal(),
                    Operation.Multiply,
                    "6".toBigDecimal(),
                    "252".toBigDecimal(),
                ),
            ),
            {},
        )
    }
}
