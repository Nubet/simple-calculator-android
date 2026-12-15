package norbertfila.com.calculator.presentation

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import norbertfila.com.calculator.domain.Calculation

private const val RECENT_ENTRY_ALPHA = 0.20f
private const val ENTRY_FADE_STEP = 0.07f

@Composable
internal fun CalculationHistory(calculations: List<Calculation>, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.End,
        verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.Bottom),
    ) {
        calculations.forEachIndexed { index, calculation ->
            val age = calculations.lastIndex - index
            Text(
                text = "${calculation.expressionText()}\n= ${formatNumber(calculation.result)}",
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                color =
                    MaterialTheme.colorScheme.onSurface.copy(
                        alpha = RECENT_ENTRY_ALPHA - age * ENTRY_FADE_STEP,
                    ),
                fontSize = 16.sp,
                textAlign = TextAlign.End,
            )
        }
    }
}
