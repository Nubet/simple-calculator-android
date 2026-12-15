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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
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
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import norbertfila.com.R
import norbertfila.com.calculator.domain.Calculation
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
        val message = error?.messageResource()
        if (message != null) Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
    }
    CalculatorContent(viewModel.state, viewModel::onAction, advanced, onBack)
}

@Composable
private fun CalculatorContent(
    state: CalculatorState,
    onAction: (CalculatorAction) -> Unit,
    advanced: Boolean = false,
    onBack: () -> Unit = {},
) {
    val fontScale = LocalDensity.current.fontScale
    Scaffold { padding ->
        Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
            Column(
                Modifier.widthIn(max = 1100.dp)
                    .fillMaxSize()
                    .padding(horizontal = 20.dp, vertical = 8.dp),
            ) {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    val backDescription = stringResource(R.string.back)
                    TextButton(
                        onClick = onBack,
                        modifier =
                            Modifier.width(56.dp).heightIn(min = 48.dp).semantics {
                                contentDescription = backDescription
                            },
                    ) {
                        Text("←", fontSize = 24.sp, maxLines = 1)
                    }
                    Text(
                        stringResource(
                            if (advanced) R.string.advanced_calculator
                            else R.string.simple_calculator,
                        ),
                        Modifier.weight(1f).padding(horizontal = 12.dp),
                        style = MaterialTheme.typography.titleMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    if (advanced)
                        Text(
                            stringResource(R.string.degrees),
                            Modifier.padding(horizontal = 8.dp),
                            style = MaterialTheme.typography.labelMedium,
                        )
                }
                BoxWithConstraints(Modifier.weight(1f).fillMaxWidth()) {
                    val wide = maxWidth >= 600.dp && maxWidth > maxHeight
                    val rowHeight = 56.dp * fontScale.coerceIn(1f, 1.5f)
                    val tablet = maxWidth >= 600.dp && maxHeight >= 400.dp
                    if (tablet) {
                        val tabletRowHeight = 72.dp * fontScale.coerceIn(1f, 1.5f)
                        val contentHeight = tabletRowHeight * if (advanced && !wide) 8 else 5
                        val panelHeight = minOf(maxHeight, contentHeight + 176.dp)
                        Column(
                            Modifier.widthIn(
                                    max =
                                        if (advanced) {
                                            if (wide) 960.dp else 560.dp
                                        } else 440.dp,
                                )
                                .fillMaxWidth()
                                .height(panelHeight)
                                .align(Alignment.Center),
                        ) {
                            CalculatorDisplay(
                                state,
                                Modifier.fillMaxWidth().height(160.dp).padding(vertical = 12.dp),
                            )
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                            ScrollableKeypad(
                                state,
                                onAction,
                                Modifier.weight(1f).fillMaxWidth().padding(top = 12.dp),
                                advanced,
                                wide,
                                contentHeight,
                            )
                        }
                    } else if (wide) {
                        Row(
                            Modifier.fillMaxSize(),
                            horizontalArrangement = Arrangement.spacedBy(20.dp),
                        ) {
                            CalculatorDisplay(
                                state,
                                Modifier.weight(if (advanced) 0.28f else 0.4f)
                                    .fillMaxSize()
                                    .padding(top = 12.dp, bottom = 16.dp),
                            )
                            ScrollableKeypad(
                                state,
                                onAction,
                                Modifier.weight(if (advanced) 0.72f else 0.6f).fillMaxSize(),
                                advanced,
                                wide = true,
                                contentHeight = rowHeight * 5,
                            )
                        }
                    } else {
                        val contentHeight = rowHeight * if (advanced) 8 else 5
                        val keypadHeight =
                            minOf(
                                contentHeight,
                                maxHeight - minOf(128.dp, maxHeight * 0.5f),
                            )
                        Column(
                            Modifier.widthIn(max = 600.dp).fillMaxSize().align(Alignment.Center),
                        ) {
                            CalculatorDisplay(
                                state,
                                Modifier.weight(1f).fillMaxWidth().padding(vertical = 8.dp),
                            )
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                            ScrollableKeypad(
                                state,
                                onAction,
                                Modifier.fillMaxWidth().height(keypadHeight),
                                advanced,
                                wide = false,
                                contentHeight = contentHeight,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ScrollableKeypad(
    state: CalculatorState,
    onAction: (CalculatorAction) -> Unit,
    modifier: Modifier,
    advanced: Boolean,
    wide: Boolean,
    contentHeight: androidx.compose.ui.unit.Dp,
) {
    BoxWithConstraints(modifier) {
        val scrollable = maxHeight < contentHeight
        val scroll = rememberScrollState()
        LaunchedEffect(scroll.maxValue) {
            scroll.scrollTo(scroll.maxValue)
        }
        Column(Modifier.fillMaxSize()) {
            if (scrollable) {
                Text(
                    stringResource(R.string.scroll_keypad),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Column(Modifier.weight(1f).fillMaxWidth().verticalScroll(scroll)) {
                CalculatorKeypad(
                    onAction,
                    Modifier.fillMaxWidth().height(contentHeight),
                    advanced,
                    wide,
                    state.pendingOperation?.operation,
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
        )
    SimpleCalculatorTheme {
        CalculatorContent(
            CalculatorState(
                input = "21250",
                mode = InputMode.ShowingResult,
                completedCalculation = calculation,
            ),
            {},
        )
    }
}
