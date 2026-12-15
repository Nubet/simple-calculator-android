package norbertfila.com

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import norbertfila.com.ui.theme.SimpleCalculatorTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            SimpleCalculatorTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    CalculatorScreen(
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }
}

@Composable
fun CalculatorScreen(modifier: Modifier = Modifier) {
    var displayNumber by remember { mutableStateOf("") }

    Column(modifier = modifier.fillMaxSize()) {

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(2f),
            contentAlignment = Alignment.BottomEnd
        ) {
            Text(displayNumber, fontSize = 64.sp)
        }

        Row(modifier = Modifier.weight(1f)) {
            CalculatorButton("C", Modifier.weight(1f)){
                displayNumber = ""
            }
            CalculatorButton("±", Modifier.weight(1f))
            CalculatorButton("%", Modifier.weight(1f))
            CalculatorButton("÷", Modifier.weight(1f))
        }

        Row(modifier = Modifier.weight(1f)) {
            CalculatorButton("7", Modifier.weight(1f)){
                displayNumber += "7";
            }
            CalculatorButton("8", Modifier.weight(1f))
            {
                displayNumber += "8";
            }
            CalculatorButton("9", Modifier.weight(1f))
            {
                displayNumber += "9";
            }
            CalculatorButton("×", Modifier.weight(1f))
        }

        Row(modifier = Modifier.weight(1f)) {
            CalculatorButton("4", Modifier.weight(1f)){
                displayNumber += "4";
            }
            CalculatorButton("5", Modifier.weight(1f)){
                displayNumber += "5";
            }
            CalculatorButton("6", Modifier.weight(1f)){
                displayNumber += "6";
            }
            CalculatorButton("−", Modifier.weight(1f))
        }

        Row(modifier = Modifier.weight(1f)) {
            CalculatorButton("1", Modifier.weight(1f)){
                displayNumber += "1";
            }
            CalculatorButton("2", Modifier.weight(1f)){
                displayNumber += "2";
            }
            CalculatorButton("3", Modifier.weight(1f)){
                displayNumber += "3";
            }
            CalculatorButton("+", Modifier.weight(1f))
        }

        Row(modifier = Modifier.weight(1f)) {
            CalculatorButton("0", Modifier.weight(2f))
            CalculatorButton(".", Modifier.weight(1f)){
                displayNumber += ".";
            }
            CalculatorButton("=", Modifier.weight(1f))
        }
    }
}

@Composable
fun CalculatorButton(
    text: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit = {}
) {
    Button(
        onClick = onClick,
        modifier = modifier.fillMaxHeight(),
        shape = RectangleShape
    ) {
        Text(text, fontSize = 24.sp)
    }
}

@Preview(showBackground = true)
@Composable
fun CalculatorPreview() {
    SimpleCalculatorTheme {
        CalculatorScreen()
    }
}
