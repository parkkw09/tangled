package com.bunker.tangled.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.bunker.tangled.ui.list.MyListScreen
import com.bunker.tangled.ui.player.PlayerScreen
import com.bunker.tangled.ui.search.SearchScreen

sealed class Screen(val route: String) {
    object MyList : Screen("my_list")
    object Search : Screen("search")
    object Player : Screen("player/{videoId}") {
        fun createRoute(videoId: String) = "player/$videoId"
    }
}

@Composable
fun TangledNavHost(navController: NavHostController) {
    NavHost(
        navController = navController,
        startDestination = Screen.MyList.route
    ) {
        composable(Screen.MyList.route) {
            MyListScreen(
                onSearchClick = { navController.navigate(Screen.Search.route) },
                onVideoClick = { videoId ->
                    navController.navigate(Screen.Player.createRoute(videoId))
                }
            )
        }
        composable(Screen.Search.route) {
            SearchScreen(
                onBackClick = { navController.popBackStack() },
                onVideoClick = { videoId ->
                    navController.navigate(Screen.Player.createRoute(videoId))
                }
            )
        }
        composable(
            route = Screen.Player.route,
            arguments = listOf(navArgument("videoId") { type = NavType.StringType })
        ) { backStackEntry ->
            val videoId = backStackEntry.arguments?.getString("videoId") ?: return@composable
            PlayerScreen(
                videoId = videoId,
                onBackClick = { navController.popBackStack() }
            )
        }
    }
}
