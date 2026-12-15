package norbertfila.com.calculator.presentation

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import norbertfila.com.R
import norbertfila.com.calculator.domain.Calculator
import norbertfila.com.calculator.domain.CalculatorState
import norbertfila.com.calculator.domain.InputMode

@Composable
internal fun CalculatorDisplay(state: CalculatorState, modifier: Modifier = Modifier) {
    val expression = state.expressionText()
    val result = resultText(state)
    val expressionScroll = rememberScrollState()
    val resultScroll = rememberScrollState()
    val textMeasurer = rememberTextMeasurer()
    val textStyle = LocalTextStyle.current
    LaunchedEffect(expression, expressionScroll.maxValue) {
        expressionScroll.scrollTo(expressionScroll.maxValue)
    }
    LaunchedEffect(result, resultScroll.maxValue) {
        resultScroll.scrollTo(resultScroll.maxValue)
    }

    BoxWithConstraints(modifier) {
        val compact = maxHeight < 112.dp * LocalDensity.current.fontScale.coerceAtMost(1.5f)
        val maximumFontSize = if (compact) 24f else 42f
        val measuredWidth =
            textMeasurer
                .measure(
                    result,
                    style = textStyle.copy(fontSize = maximumFontSize.sp),
                    softWrap = false,
                    maxLines = 1,
                )
                .size
                .width
        val numberFontSize =
            (maximumFontSize * (constraints.maxWidth - 1).coerceAtLeast(1) /
                    measuredWidth.coerceAtLeast(1))
                .coerceIn(20f, maximumFontSize)
                .sp
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.End,
            verticalArrangement = Arrangement.spacedBy(4.dp, Alignment.Bottom),
        ) {
            if (expression.isNotEmpty() && !(compact && state.hasError)) {
                Text(
                    text = expression,
                    modifier = Modifier.horizontalScroll(expressionScroll),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = if (compact) 16.sp else 24.sp,
                    maxLines = 1,
                )
            }
            Text(
                text = result,
                modifier =
                    (if (state.hasError) Modifier.fillMaxWidth()
                        else Modifier.horizontalScroll(resultScroll))
                        .semantics {
                            liveRegion = LiveRegionMode.Polite
                        },
                color =
                    if (state.hasError) MaterialTheme.colorScheme.error
                    else MaterialTheme.colorScheme.onSurface,
                fontSize =
                    if (state.hasError) {
                        if (compact) 14.sp else 18.sp
                    } else numberFontSize,
                maxLines =
                    if (state.hasError) {
                        if (compact) 2 else 3
                    } else 1,
                textAlign = androidx.compose.ui.text.style.TextAlign.End,
            )
            if (
                !state.hasError &&
                    state.mode == InputMode.EnteringNumber &&
                    state.input.count(Char::isDigit) >= Calculator.MAX_INPUT_DIGITS
            ) {
                Text(
                    stringResource(R.string.input_limit, Calculator.MAX_INPUT_DIGITS),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.labelMedium,
                )
            }
        }
    }
}

@Composable
private fun resultText(state: CalculatorState): String {
    state.error?.let {
        return stringResource(it.messageResource())
    }
    return if (state.isShowingResult) "= ${formatNumber(state.input)}"
    else formatNumber(state.input)
}
