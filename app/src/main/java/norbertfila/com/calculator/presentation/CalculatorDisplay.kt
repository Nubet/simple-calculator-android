package norbertfila.com.calculator.presentation

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import norbertfila.com.R
import norbertfila.com.calculator.domain.CalculationError
import norbertfila.com.calculator.domain.CalculatorState

@Composable
internal fun CalculatorDisplay(state: CalculatorState, modifier: Modifier = Modifier) {
    val expression = state.expressionText()

    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.End,
        verticalArrangement = Arrangement.spacedBy(4.dp, Alignment.Bottom),
    ) {
        if (expression.isNotEmpty()) {
            Text(
                text = expression,
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontSize = 24.sp,
                maxLines = 1,
            )
        }
        Text(
            text = resultText(state),
            modifier =
                Modifier.horizontalScroll(rememberScrollState()).semantics {
                    liveRegion = LiveRegionMode.Polite
                },
            color =
                if (state.hasError) MaterialTheme.colorScheme.error
                else MaterialTheme.colorScheme.onSurface,
            fontSize = if (state.hasError || state.input.length > 12) 30.sp else 42.sp,
            maxLines = 1,
        )
    }
}

@Composable
private fun resultText(state: CalculatorState): String =
    when (state.error) {
        CalculationError.DivisionByZero -> stringResource(R.string.calculation_error)
        CalculationError.ArithmeticFailure -> stringResource(R.string.arithmetic_error)
        CalculationError.InvalidInput -> stringResource(R.string.invalid_input)
        null ->
            if (state.isShowingResult) "= ${formatNumber(state.input)}"
            else formatNumber(state.input)
    }
