package com.cselec3.pocketnote.ui.components

import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.navigation.NavController
import com.cselec3.pocketnote.ui.navigation.NavRoutes
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*

@Composable
fun BottomNavBar(navController: NavController) {
    NavigationBar {
        NavigationBarItem(
            selected = true,
            onClick = { navController.navigate(NavRoutes.PAGES) },
            label = { Text("Pages") },
            icon = { Icon(Icons.Default.Description, contentDescription = null) }
        )

        NavigationBarItem(
            selected = false,
            onClick = { navController.navigate(NavRoutes.NOTEBOOKS) },
            label = { Text("Notebooks") },
            icon = { Icon(Icons.Default.Book, contentDescription = null) }
        )
    }
}