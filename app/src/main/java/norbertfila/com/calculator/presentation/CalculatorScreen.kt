package norbertfila.com.calculator.presentation

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import norbertfila.com.R
import norbertfila.com.calculator.domain.CalculatorAction
import norbertfila.com.calculator.domain.CalculatorState
import norbertfila.com.ui.theme.SimpleCalculatorTheme

@Composable
fun CalculatorScreen(viewModel: CalculatorViewModel = viewModel()) {
    CalculatorContent(viewModel.state, viewModel::onAction)
}

@Composable
private fun CalculatorContent(state: CalculatorState, onAction: (CalculatorAction) -> Unit) {
    Scaffold { padding ->
        BoxWithConstraints(Modifier.fillMaxSize().padding(padding).padding(12.dp)) {
            Column(
                Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .height(maxOf(maxHeight, 600.dp * LocalDensity.current.fontScale))
            ) {
                CalculatorDisplay(state, onAction, Modifier.weight(2f))
                CalculatorKeypad(
                    selectedOperation = state.operation.takeIf { state.startsNewInput },
                    onAction = onAction,
                    modifier = Modifier.weight(5f).fillMaxWidth()
                )
            }
        }
    }
}

@Composable
private fun CalculatorDisplay(
    state: CalculatorState,
    onAction: (CalculatorAction) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth().padding(12.dp),
        horizontalAlignment = Alignment.End,
        verticalArrangement = Arrangement.Bottom
    ) {
        Text(
            text = state.operation?.let { "${state.operand} ${it.symbol}" }.orEmpty(),
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            maxLines = 1
        )
        Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.CenterEnd) {
            Text(
                text = if (state.hasError) stringResource(R.string.calculation_error) else state.input,
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                fontSize = if (state.input.length > 10) 36.sp else 56.sp,
                textAlign = TextAlign.End,
                maxLines = 1,
                color = if (state.hasError) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface
            )
        }
        TextButton(onClick = { onAction(CalculatorAction.Delete) }) {
            Text(stringResource(R.string.delete_digit))
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun CalculatorPreview() {
    SimpleCalculatorTheme {
        CalculatorContent(CalculatorState(), {})
    }
}
