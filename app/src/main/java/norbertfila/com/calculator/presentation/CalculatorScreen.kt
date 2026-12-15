package norbertfila.com.calculator.presentation

import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import norbertfila.com.calculator.domain.Calculation
import norbertfila.com.calculator.domain.CalculatorAction
import norbertfila.com.calculator.domain.CalculatorState
import norbertfila.com.calculator.domain.InputMode
import norbertfila.com.calculator.domain.Operation
import norbertfila.com.ui.theme.SimpleCalculatorTheme
import norbertfila.com.R

private val MinimumContentHeight = 520.dp
private val KeypadHeight = 300.dp

@Composable
fun CalculatorScreen(
    advanced: Boolean = false,
    onBack: () -> Unit = {},
    viewModel: CalculatorViewModel = viewModel(),
) {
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
        BoxWithConstraints(
            Modifier.fillMaxSize().padding(padding).padding(horizontal = 20.dp, vertical = 12.dp),
        ) {
            Column(
                Modifier.fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .height(maxOf(maxHeight, MinimumContentHeight * fontScale)),
            ) {
                Row(Modifier.fillMaxWidth()) {
                    TextButton(onClick = onBack) { Text(stringResource(R.string.back)) }
                    Text(
                        stringResource(if (advanced) R.string.advanced_calculator else R.string.simple_calculator),
                        Modifier.padding(12.dp),
                    )
                }
                CalculationHistory(history, Modifier.weight(1f).fillMaxWidth())
                CalculatorDisplay(
                    state,
                    Modifier.fillMaxWidth().padding(top = 12.dp, bottom = 16.dp),
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                CalculatorKeypad(
                    onAction,
                    Modifier.fillMaxWidth().height(KeypadHeight * fontScale).padding(top = 8.dp),
                )
            }
        }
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
