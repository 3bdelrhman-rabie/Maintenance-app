package com.repairshop.app.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.repairshop.app.ui.expenses.ExpensesScreen
import com.repairshop.app.ui.servicerecord.ServiceRecordDetailScreen
import com.repairshop.app.ui.servicerecord.ServiceRecordFormScreen
import com.repairshop.app.ui.servicerecord.ServiceRecordListScreen

@Composable
fun NavGraph(
    navController: NavHostController,
    modifier: Modifier = Modifier
) {
    NavHost(
        navController = navController,
        startDestination = Screen.ServiceRecordList.route,
        modifier = modifier
    ) {
        composable(Screen.ServiceRecordList.route) {
            ServiceRecordListScreen(
                onRecordClick = { recordId ->
                    navController.navigate(Screen.ServiceRecordDetail.createRoute(recordId))
                },
                onAddClick = {
                    navController.navigate(Screen.ServiceRecordForm.createRoute())
                }
            )
        }

        composable(
            route = Screen.ServiceRecordDetail.route,
            arguments = listOf(
                navArgument("recordId") { type = NavType.LongType }
            )
        ) { backStackEntry ->
            val recordId = backStackEntry.arguments?.getLong("recordId") ?: return@composable
            ServiceRecordDetailScreen(
                recordId = recordId,
                onNavigateBack = { navController.popBackStack() },
                onEditClick = {
                    navController.navigate(Screen.ServiceRecordForm.createRoute(recordId))
                }
            )
        }

        composable(
            route = Screen.ServiceRecordForm.route,
            arguments = listOf(
                navArgument("recordId") {
                    type = NavType.LongType
                    defaultValue = 0L
                }
            )
        ) { backStackEntry ->
            val recordId = backStackEntry.arguments?.getLong("recordId")?.takeIf { it > 0 }
            ServiceRecordFormScreen(
                recordId = recordId,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(Screen.Expenses.route) {
            ExpensesScreen()
        }
    }
}
