package norbertfila.com.calculator.presentation

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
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
import norbertfila.com.calculator.domain.CalculationError
import norbertfila.com.calculator.domain.CalculatorAction
import norbertfila.com.calculator.domain.CalculatorState
import norbertfila.com.ui.theme.SimpleCalculatorTheme

@Composable
fun CalculatorScreen(viewModel: CalculatorViewModel = viewModel()) {
    CalculatorContent(
        viewModel.state,
        viewModel.state.expressionText(),
        viewModel.history.map { "${it.expressionText()}\n= ${formatNumber(it.result)}" },
        viewModel::onAction,
    )
}

@Composable
private fun CalculatorContent(
    state: CalculatorState,
    expression: String,
    history: List<String>,
    onAction: (CalculatorAction) -> Unit,
) {
    val fontScale = LocalDensity.current.fontScale
    Scaffold { padding ->
        BoxWithConstraints(
            Modifier.fillMaxSize().padding(padding).padding(horizontal = 20.dp, vertical = 12.dp),
        ) {
            Column(
                Modifier.fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .height(maxOf(maxHeight, 520.dp * fontScale)),
            ) {
                Column(
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                    horizontalAlignment = Alignment.End,
                    verticalArrangement = Arrangement.Bottom,
                ) {
                    Column(
                        modifier =
                            Modifier.weight(1f)
                                .fillMaxWidth()
                                .verticalScroll(rememberScrollState()),
                        horizontalAlignment = Alignment.End,
                        verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.Bottom),
                    ) {
                        history.forEachIndexed { index, calculation ->
                            Text(
                                text = calculation,
                                modifier = Modifier.horizontalScroll(rememberScrollState()),
                                color =
                                    MaterialTheme.colorScheme.onSurface.copy(
                                        alpha = 0.06f + index * 0.07f,
                                    ),
                                fontSize = 16.sp,
                                textAlign = TextAlign.End,
                            )
                        }
                    }
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(top = 12.dp, bottom = 16.dp),
                        horizontalAlignment = Alignment.End,
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        if (expression.isNotEmpty()) {
                            Text(
                                expression,
                                modifier = Modifier.horizontalScroll(rememberScrollState()),
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                fontSize = 24.sp,
                                maxLines = 1,
                            )
                        }
                        Text(
                            text =
                                when {
                                    state.error == CalculationError.DivisionByZero ->
                                        stringResource(R.string.calculation_error)
                                    state.error == CalculationError.ArithmeticFailure ->
                                        stringResource(R.string.arithmetic_error)
                                    state.isShowingResult -> "= ${formatNumber(state.input)}"
                                    else -> formatNumber(state.input)
                                },
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                            color =
                                if (state.hasError) MaterialTheme.colorScheme.error
                                else MaterialTheme.colorScheme.onSurface,
                            fontSize =
                                if (state.hasError || state.input.length > 12) 30.sp else 42.sp,
                            maxLines = 1,
                        )
                    }
                }
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                CalculatorKeypad(
                    onAction,
                    Modifier.fillMaxWidth().height(300.dp * fontScale).padding(top = 8.dp),
                )
            }
        }
    }
}

@Preview(showBackground = true, widthDp = 320, heightDp = 620)
@Composable
private fun CalculatorPreview() {
    SimpleCalculatorTheme {
        CalculatorContent(
            CalculatorState(input = "21250"),
            "36,942−15,692",
            listOf("6,664÷5+7\n= 1,339.8", "42×6\n= 252", "5,600−252\n= 5,348"),
            {},
        )
    }
}
