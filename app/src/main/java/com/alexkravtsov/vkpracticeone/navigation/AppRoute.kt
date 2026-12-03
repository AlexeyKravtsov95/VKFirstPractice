package com.alexkravtsov.vkpracticeone.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.alexkravtsov.vkpracticeone.presentation.applist.AppListScreen
import com.alexkravtsov.vkpracticeone.presentation.detailcard.AppDetailsScreen

@Composable
fun AppRoot() {
    val navController = rememberNavController()
    NavHost(navController = navController, startDestination = AppListRoute) {
        composable<AppListRoute> {
            AppListScreen(
                onAppClick = { app -> navController.navigate(AppDetailsRoute(app)) }
            )
        }
        composable<AppDetailsRoute>(
            typeMap = AppModelNavTypeMap
        ) {
            AppDetailsScreen(
                onShowcaseAppClick = { showcaseApp ->
                    navController.navigate(AppDetailsRoute(showcaseApp)) {
                        popUpTo<AppDetailsRoute> { inclusive = true }
                    }
                },
                onBackClick = { navController.popBackStack() }
            )
        }
    }
}
