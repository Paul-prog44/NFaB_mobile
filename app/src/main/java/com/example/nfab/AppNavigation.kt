package com.example.nfab

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.nfab.SessionManager
import com.example.nfab.screens.HomeScreen
import com.example.nfab.screens.LoginScreen
import com.example.nfab.screens.RegisterScreen

@Composable
fun AppNavigation(
    modifier: Modifier = Modifier
) {
    val navController = rememberNavController()
    val session by SessionManager.session.collectAsState()

    // Réagit aux changements de session (connexion / déconnexion)
    LaunchedEffect(session) {
        if (session != null) {
            navController.navigate(AppRoutes.HOME) {
                popUpTo(AppRoutes.LOGIN) { inclusive = true }
                launchSingleTop = true
            }
        } else {
            navController.navigate(AppRoutes.LOGIN) {
                popUpTo(0) { inclusive = true }
                launchSingleTop = true
            }
        }
    }

    NavHost(
        navController = navController,
        startDestination = AppRoutes.LOGIN,
        modifier = modifier
    ) {
        composable(AppRoutes.LOGIN) {
            LoginScreen(
                onNavigateToRegister = {
                    navController.navigate(AppRoutes.REGISTER)
                }
            )
        }

        composable(AppRoutes.REGISTER) {
            RegisterScreen(
                onNavigateToLogin = {
                    navController.popBackStack()
                }
            )
        }

        composable(AppRoutes.HOME) {
            HomeScreen(
                onLogout = {
                    SessionManager.logout()
                }
            )
        }
    }
}