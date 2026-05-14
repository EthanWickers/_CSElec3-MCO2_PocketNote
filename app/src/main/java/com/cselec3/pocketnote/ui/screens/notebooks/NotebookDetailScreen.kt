package com.cselec3.pocketnote.ui.screens.notebooks

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack

import com.cselec3.pocketnote.data.dummy.FakeRepository
import com.cselec3.pocketnote.ui.components.SectionItem
import com.cselec3.pocketnote.ui.components.CreateSectionDialog

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotebookDetailScreen(
    navController: NavController,
    notebookId: String?
) {
    val notebook = FakeRepository.notebooks.find { it.id == notebookId }

    var showDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(notebook?.name ?: "Notebook") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->

        // LazyColumn replaces the plain Column+forEach so sections scroll freely
        // regardless of how many there are.
        LazyColumn(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(0.dp)
        ) {

            items(notebook?.sections ?: emptyList()) { section ->
                SectionItem(
                    sectionId   = section.id,
                    sectionName = section.name,
                    pageIds     = section.pageIds,
                    navController = navController
                )
            }

            item {
                Spacer(modifier = Modifier.height(8.dp))

                TextButton(
                    onClick  = { showDialog = true },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("+ Add Section")
                }
            }
        }
    }

    if (showDialog && notebookId != null) {
        CreateSectionDialog(
            onDismiss = { showDialog = false },
            onCreate  = { name ->
                FakeRepository.addSection(notebookId, name)
                showDialog = false
            }
        )
    }
}