package norbertfila.com

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import norbertfila.com.home.HomeScreen
import norbertfila.com.ui.theme.SimpleCalculatorTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT),
        )
        setContent {
            SimpleCalculatorTheme {
                HomeScreen(
                    onSelectCalculator = { advanced ->
                        startActivity(
                            Intent(this, CalculatorActivity::class.java)
                                .putExtra(CalculatorActivity.EXTRA_ADVANCED, advanced),
                        )
                    },
                    onClose = { finishAndRemoveTask() },
                )
            }
        }
    }
}
