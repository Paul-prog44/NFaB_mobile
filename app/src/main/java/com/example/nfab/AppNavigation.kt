package com.example.nfab

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.nfab.SessionManager
import com.example.nfab.screens.AddFriendScreen
import com.example.nfab.screens.BirthdaysScreen
import com.example.nfab.screens.FriendDetail
import com.example.nfab.screens.HomeScreen
import com.example.nfab.screens.LoginScreen
import com.example.nfab.screens.RegisterScreen

@Composable
fun AppNavigation(
    modifier: Modifier = Modifier
) {
    val navController = rememberNavController()
    val session by SessionManager.session.collectAsState()

    LaunchedEffect(session, navController.currentBackStackEntry) {
        val currentRoute = navController.currentBackStackEntry?.destination?.route
        if (session != null && (currentRoute == AppRoutes.LOGIN || currentRoute == AppRoutes.REGISTER)) {
            navController.navigate(AppRoutes.HOME) {
                popUpTo(0) { inclusive = true }
                launchSingleTop = true
            }
        } else if (session == null && currentRoute != AppRoutes.LOGIN && currentRoute != AppRoutes.REGISTER) {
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
                onNavigateToAddFriend = {
                    navController.navigate(AppRoutes.ADD_FRIEND)
                },
                onNavigateToBirthdays = {
                    navController.navigate(AppRoutes.BIRTHDAYS)
                },
                onLogout = {
                    SessionManager.logout()
                }
            )
        }

        composable(AppRoutes.ADD_FRIEND) {
            AddFriendScreen(
                onFriendCreated = {
                    navController.popBackStack()
                },
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }

        composable(AppRoutes.BIRTHDAYS) {
            BirthdaysScreen(
                onNavigateToAddFriend = {
                    navController.navigate(AppRoutes.ADD_FRIEND)
                },
                onFriendClick = { friendId ->
                    navController.navigate(AppRoutes.friendDetail(friendId))
                },
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }

        composable(
            route = AppRoutes.FRIEND_DETAIL,
            arguments = listOf(navArgument("friendId") { type = NavType.IntType })
        ) { backStackEntry ->
            val friendId = backStackEntry.arguments?.getInt("friendId") ?: return@composable
            FriendDetail(
                friendId = friendId,
                onFriendUpdated = {
                    navController.popBackStack()
                },
                onFriendDeleted = {
                    navController.popBackStack()
                },
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }
    }
}