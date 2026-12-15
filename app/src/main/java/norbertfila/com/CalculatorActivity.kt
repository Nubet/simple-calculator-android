package norbertfila.com

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import norbertfila.com.calculator.presentation.CalculatorScreen
import norbertfila.com.ui.theme.SimpleCalculatorTheme

class CalculatorActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT),
        )
        setContent {
            SimpleCalculatorTheme {
                CalculatorScreen(
                    advanced = intent.getBooleanExtra(EXTRA_ADVANCED, false),
                    onBack = { finish() },
                )
            }
        }
    }

    companion object {
        const val EXTRA_ADVANCED = "advanced"
    }
}
