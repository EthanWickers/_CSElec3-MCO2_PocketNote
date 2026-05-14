package com.cselec3.pocketnote.ui.navigation

import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.navigation.compose.*
import com.cselec3.pocketnote.ui.components.BottomNavBar
import com.cselec3.pocketnote.ui.screens.notebooks.NotebooksScreen
import com.cselec3.pocketnote.ui.screens.pages.PagesScreen
import com.cselec3.pocketnote.ui.screens.pages.PageEditorScreen
import com.cselec3.pocketnote.ui.screens.notebooks.NotebookDetailScreen
import androidx.compose.runtime.getValue
import com.cselec3.pocketnote.ui.screens.search.SearchScreen

@Composable
fun AppNavigation() {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    val hideBottomBar = currentRoute?.startsWith("editor") == true

    Scaffold(
        bottomBar = {
            if (!hideBottomBar) {
                BottomNavBar(navController)
            }
        }
    ) { padding ->
        NavHost(
            navController = navController,
            startDestination = NavRoutes.PAGES
        ) {
            composable("search") {
                SearchScreen(navController)
            }

            composable(NavRoutes.PAGES) {
                PagesScreen(navController)
            }
            composable(NavRoutes.NOTEBOOKS) {
                NotebooksScreen(navController)
            }
            composable("editor/{pageId}") { backStackEntry ->
                val pageId = backStackEntry.arguments?.getString("pageId")

                PageEditorScreen(
                    navController = navController,
                    pageId = pageId
                )
            }
            composable("notebookDetail/{notebookId}") { backStackEntry ->
                val notebookId = backStackEntry.arguments?.getString("notebookId")

                NotebookDetailScreen(
                    navController = navController,
                    notebookId = notebookId
                )
            }
        }
    }
}