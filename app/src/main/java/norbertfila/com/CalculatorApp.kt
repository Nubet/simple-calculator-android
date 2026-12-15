package norbertfila.com

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import norbertfila.com.calculator.presentation.CalculatorScreen
import norbertfila.com.home.HomeScreen

private enum class Screen {
    Home,
    Simple,
    Advanced,
}

@Composable
fun CalculatorApp(onClose: () -> Unit) {
    val navController = rememberNavController()
    NavHost(navController = navController, startDestination = Screen.Home.name) {
        composable(Screen.Home.name) {
            HomeScreen(
                onSelectCalculator = { advanced ->
                    navController.navigate(
                        if (advanced) Screen.Advanced.name else Screen.Simple.name,
                    ) {
                        launchSingleTop = true
                    }
                },
                onClose = onClose,
            )
        }
        composable(Screen.Simple.name) {
            CalculatorScreen(advanced = false, onBack = { navController.popBackStack() })
        }
        composable(Screen.Advanced.name) {
            CalculatorScreen(advanced = true, onBack = { navController.popBackStack() })
        }
    }
}
