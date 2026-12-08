package com.omarkarimli.calculator.presentation.navigation

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.tween
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.IntOffset
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.omarkarimli.calculator.presentation.calculator.CalculatorRoute
import com.omarkarimli.calculator.presentation.calculator.CalculatorViewModel
import com.omarkarimli.calculator.presentation.converter.ConverterRoute
import com.omarkarimli.calculator.presentation.history.HistoryRoute
import com.omarkarimli.calculator.presentation.settings.SettingsRoute

object Routes {
    const val CALCULATOR = "calculator"
    const val HISTORY = "history"
    const val CONVERTER = "converter"
    const val SETTINGS = "settings"
}

/**
 * The calculator stays at the bottom of the back stack, so its ViewModel (expression, result,
 * memory indicator, angle mode) survives while other screens are open.
 */
@Composable
fun AppNavHost(
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController(),
) {
    val animationSpec: FiniteAnimationSpec<IntOffset> = tween(
        durationMillis = 350,
        easing = FastOutSlowInEasing
    )

    NavHost(
        navController = navController,
        startDestination = Routes.CALCULATOR,
        modifier = modifier,
        enterTransition = {
            slideInHorizontally(
                initialOffsetX = { fullWidth -> fullWidth },
                animationSpec = animationSpec
            )
        },
        exitTransition = {
            slideOutHorizontally(
                targetOffsetX = { fullWidth -> -fullWidth },
                animationSpec = animationSpec
            )
        },
        popEnterTransition = {
            slideInHorizontally(
                initialOffsetX = { fullWidth -> -fullWidth },
                animationSpec = animationSpec
            )
        },
        popExitTransition = {
            slideOutHorizontally(
                targetOffsetX = { fullWidth -> fullWidth },
                animationSpec = animationSpec
            )
        }
    ) {
        composable(Routes.CALCULATOR) { entry ->
            // A calculation picked on the history screen is handed over through this entry's saved state.
            val selection by entry.savedStateHandle
                .getStateFlow<String?>(CalculatorViewModel.KEY_HISTORY_SELECTION, null)
                .collectAsStateWithLifecycle()
            CalculatorRoute(
                historySelection = selection,
                onHistorySelectionConsumed = {
                    entry.savedStateHandle[CalculatorViewModel.KEY_HISTORY_SELECTION] = null
                },
                onOpenHistory = { navController.navigateSingle(Routes.HISTORY) },
                onOpenConverter = { navController.navigateSingle(Routes.CONVERTER) },
                onOpenSettings = { navController.navigateSingle(Routes.SETTINGS) },
            )
        }
        composable(Routes.HISTORY) {
            HistoryRoute(
                onBack = { navController.popBackStack() },
                onReuse = { expression ->
                    navController.previousBackStackEntry?.savedStateHandle
                        ?.set(CalculatorViewModel.KEY_HISTORY_SELECTION, expression)
                    navController.popBackStack()
                },
            )
        }
        composable(Routes.CONVERTER) { ConverterRoute(onBack = { navController.popBackStack() }) }
        composable(Routes.SETTINGS) { SettingsRoute(onBack = { navController.popBackStack() }) }
    }
}

private fun NavHostController.navigateSingle(route: String) = navigate(route) { launchSingleTop = true }