package com.example.nextrace.presentation.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.nextrace.presentation.assets.AddEditAssetScreen
import com.example.nextrace.presentation.assets.AssetDetailScreen
import com.example.nextrace.presentation.assets.AssetListScreen
import com.example.nextrace.presentation.assign.AssignPickScreen
import com.example.nextrace.presentation.assign.AssignScreen
import com.example.nextrace.presentation.audit.AuditScreen
import com.example.nextrace.presentation.auth.AuthViewModel
import com.example.nextrace.presentation.auth.LoginScreen
import com.example.nextrace.presentation.auth.RegisterScreen
import com.example.nextrace.presentation.camera.CameraScreen
import com.example.nextrace.presentation.damage.DamagedAssetsScreen
import com.example.nextrace.presentation.damage.DamagedAssetsViewModel
import com.example.nextrace.presentation.damage.ReportDamageScreen

@Composable
fun NavGraph() {
    val navController = rememberNavController()
    val authViewModel: AuthViewModel = hiltViewModel()
    val currentUser by authViewModel.currentUser.collectAsState(initial = null)
    val authChecked by authViewModel.authChecked.collectAsState()

    if (!authChecked) return

    val startDestination = if (currentUser != null) Screen.AssetList.route else Screen.Login.route

    // Shared DamagedAssetsViewModel for badge count
    val damagedViewModel: DamagedAssetsViewModel = hiltViewModel()
    val damagedCount by damagedViewModel.damagedCount.collectAsState()

    Scaffold(
        bottomBar = {
            NexTraceBottomBar(
                navController = navController,
                damagedCount = damagedCount
            )
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = startDestination,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(Screen.Login.route) {
                LoginScreen(
                    onLoginSuccess = {
                        navController.navigate(Screen.AssetList.route) {
                            popUpTo(Screen.Login.route) { inclusive = true }
                        }
                    },
                    onNavigateToRegister = { navController.navigate(Screen.Register.route) }
                )
            }

            composable(Screen.Register.route) {
                RegisterScreen(
                    onRegisterSuccess = {
                        navController.navigate(Screen.AssetList.route) {
                            popUpTo(Screen.Login.route) { inclusive = true }
                        }
                    },
                    onNavigateToLogin = { navController.popBackStack() }
                )
            }

            composable(Screen.AssetList.route) {
                AssetListScreen(
                    onAddAsset = { navController.navigate(Screen.AddAsset.route) },
                    onAssetClick = { assetId -> navController.navigate(Screen.AssetDetail.createRoute(assetId)) },
                    onLogout = {
                        navController.navigate(Screen.Login.route) {
                            popUpTo(0) { inclusive = true }
                        }
                    }
                )
            }

            composable(Screen.AddAsset.route) {
                AddEditAssetScreen(
                    assetId = null,
                    onBack = { navController.popBackStack() },
                    navController = navController
                )
            }

            composable(
                route = Screen.EditAsset.route,
                arguments = listOf(navArgument("assetId") { type = NavType.StringType })
            ) { backStack ->
                val assetId = backStack.arguments?.getString("assetId")
                AddEditAssetScreen(
                    assetId = assetId,
                    onBack = { navController.popBackStack() },
                    navController = navController
                )
            }

            composable(
                route = Screen.AssetDetail.route,
                arguments = listOf(navArgument("assetId") { type = NavType.StringType })
            ) { backStack ->
                val assetId = backStack.arguments?.getString("assetId") ?: return@composable
                AssetDetailScreen(
                    assetId = assetId,
                    onBack = { navController.popBackStack() },
                    onEdit = { navController.navigate(Screen.EditAsset.createRoute(assetId)) },
                    onAssign = { navController.navigate(Screen.Assign.createRoute(assetId)) },
                    onAudit = { navController.navigate(Screen.Audit.route) },
                    onReportDamage = { navController.navigate(Screen.ReportDamage.createRoute(assetId)) }
                )
            }

            composable(
                route = Screen.Assign.route,
                arguments = listOf(navArgument("assetId") { type = NavType.StringType })
            ) { backStack ->
                val assetId = backStack.arguments?.getString("assetId") ?: return@composable
                AssignScreen(
                    assetId = assetId,
                    onBack = { navController.popBackStack() },
                    navController = navController
                )
            }

            composable(Screen.AssignPick.route) {
                AssignPickScreen(
                    onAssetSelected = { assetId ->
                        navController.navigate(Screen.Assign.createRoute(assetId)) {
                            popUpTo(Screen.AssignPick.route) { inclusive = true }
                        }
                    },
                    onBack = { navController.popBackStack() },
                    navController = navController
                )
            }

            composable(Screen.Audit.route) {
                AuditScreen(
                    onBack = { navController.popBackStack() },
                    navController = navController
                )
            }

            composable(Screen.Damaged.route) {
                DamagedAssetsScreen()
            }

            composable(
                route = Screen.ReportDamage.route,
                arguments = listOf(navArgument("assetId") { type = NavType.StringType })
            ) {
                ReportDamageScreen(onBack = { navController.popBackStack() })
            }

            composable(
                route = Screen.Camera.route,
                arguments = listOf(navArgument("mode") { type = NavType.StringType })
            ) { backStack ->
                val mode = backStack.arguments?.getString("mode") ?: Screen.Camera.MODE_BARCODE
                CameraScreen(
                    mode = mode,
                    onBack = { navController.popBackStack() },
                    navController = navController
                )
            }
        }
    }
}
