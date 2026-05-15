package com.example.nammasantheledger.ui.navigation

import androidx.compose.runtime.*
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.nammasantheledger.ui.screens.HomeScreen
import com.example.nammasantheledger.ui.screens.AddTransactionScreen
import com.example.nammasantheledger.ui.screens.CustomerDetailScreen
import com.example.nammasantheledger.ui.screens.LoginScreen
import com.example.nammasantheledger.viewmodel.LedgerViewModel

object Routes {
    const val LOGIN = "login"
    const val HOME = "home"
    const val CUSTOMER_DETAIL = "customer_detail/{customerId}"
    const val ADD_TRANSACTION = "add_transaction/{customerId}/{customerName}"
    fun customerDetail(id: Int) = "customer_detail/$id"
    fun addTransaction(id: Int, name: String) = "add_transaction/$id/${name.replace("/", "_")}"
}

@Composable
fun AppNavigation() {
    val navController = rememberNavController()
    val viewModel: LedgerViewModel = viewModel(factory = LedgerViewModel.Factory)

    NavHost(navController = navController, startDestination = Routes.LOGIN) {

        // ── LOGIN SCREEN ──────────────────────────────────────
        composable(Routes.LOGIN) {
            LoginScreen(
                onLoginSuccess = {
                    navController.navigate(Routes.HOME) {
                        // Remove login from back stack so back button doesn't go back to login
                        popUpTo(Routes.LOGIN) { inclusive = true }
                    }
                }
            )
        }

        // ── HOME SCREEN ───────────────────────────────────────
        composable(Routes.HOME) {
            LaunchedEffect(Unit) {
                viewModel.refreshAll()
            }
            HomeScreen(
                viewModel = viewModel,
                onNavigateToDetail = { navController.navigate(Routes.customerDetail(it)) },
                onNavigateToAddTransaction = { id, name ->
                    navController.navigate(Routes.addTransaction(id, name))
                }
            )
        }

        // ── CUSTOMER DETAIL SCREEN ────────────────────────────
        composable(
            route = Routes.CUSTOMER_DETAIL,
            arguments = listOf(navArgument("customerId") { type = NavType.IntType })
        ) { back ->
            val id = back.arguments?.getInt("customerId") ?: return@composable
            CustomerDetailScreen(
                customerId = id, viewModel = viewModel,
                onBack = { navController.popBackStack() },
                onAddTransaction = { custId, custName ->
                    navController.navigate(Routes.addTransaction(custId, custName))
                }
            )
        }

        // ── ADD TRANSACTION SCREEN ────────────────────────────
        composable(
            route = Routes.ADD_TRANSACTION,
            arguments = listOf(
                navArgument("customerId") { type = NavType.IntType },
                navArgument("customerName") { type = NavType.StringType }
            )
        ) { back ->
            val id = back.arguments?.getInt("customerId") ?: return@composable
            val name = back.arguments?.getString("customerName") ?: ""
            AddTransactionScreen(
                customerId = id, customerName = name,
                viewModel = viewModel, onDone = { navController.popBackStack() }
            )
        }
    }
}