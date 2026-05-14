package com.cselec3.pocketnote.ui.screens.notebooks

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.MoreVert

import com.cselec3.pocketnote.data.dummy.FakeRepository
import com.cselec3.pocketnote.ui.components.CreateNotebookDialog
import com.cselec3.pocketnote.ui.components.NotebookMenu
import com.cselec3.pocketnote.ui.components.ColorPickerDialog
import com.cselec3.pocketnote.ui.components.RenameNotebookDialog
import com.cselec3.pocketnote.ui.components.DeleteNotebookDialog


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotebooksScreen(navController: NavController) {

    var showDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Notebooks") },

                actions = {

                    // Create Notebook
                    IconButton(onClick = { showDialog = true }) {
                        Icon(Icons.Default.Add, contentDescription = "Add Notebook")
                    }

                    // Menu (Blank)
                    IconButton(onClick = { /* TODO */ }) {
                        Icon(Icons.Default.MoreVert, contentDescription = "Menu")
                    }
                }
            )
        }
    ) { padding ->

        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
        ) {

            items(FakeRepository.notebooks) { notebook ->

                var menuExpanded by remember { mutableStateOf(false) }
                var showRenameDialog by remember { mutableStateOf(false) }
                var showDeleteDialog by remember { mutableStateOf(false) }
                var showColorPicker by remember { mutableStateOf(false) }

                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = androidx.compose.ui.graphics.Color(notebook.color)
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(1.2f)
                        .clickable {
                            navController.navigate("notebookDetail/${notebook.id}")
                        }
                ) {

                    if (showColorPicker) {
                        ColorPickerDialog(
                            onDismiss = { showColorPicker = false },
                            onSelect = { color ->
                                FakeRepository.changeNotebookColor(notebook.id, color)
                                showColorPicker = false
                            }
                        )
                    }

                    if (showRenameDialog) {
                        RenameNotebookDialog(
                            currentName = notebook.name,
                            onDismiss = { showRenameDialog = false },
                            onConfirm = { newName ->
                                FakeRepository.renameNotebook(notebook.id, newName)
                                showRenameDialog = false
                            }
                        )
                    }

                    if (showDeleteDialog) {
                        DeleteNotebookDialog(
                            notebookName = notebook.name,
                            onDismiss = { showDeleteDialog = false },
                            onConfirm = {
                                FakeRepository.deleteNotebook(notebook.id)
                                showDeleteDialog = false
                            }
                        )
                    }

                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(12.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {

                            Text(
                                text = notebook.name,
                                style = MaterialTheme.typography.titleMedium,
                                maxLines = 1,
                                overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )

                            Box {

                                IconButton(onClick = { menuExpanded = true }) {
                                    Icon(Icons.Default.MoreVert, contentDescription = "Options")
                                }

                                NotebookMenu(
                                    expanded = menuExpanded,
                                    onDismiss = { menuExpanded = false },

                                    onRename = {
                                        showRenameDialog = true
                                        menuExpanded = false
                                    },

                                    onDelete = {
                                        showDeleteDialog = true
                                        menuExpanded = false
                                    },

                                    onChangeTheme = {
                                        showColorPicker = true
                                        menuExpanded = false
                                    }
                                )
                            }
                        }

                        Text(
                            text = "${notebook.sections.size} sections",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            }
        }
    }

    if (showDialog) {
        CreateNotebookDialog(
            onDismiss = { showDialog = false },
            onCreate = { name ->
                FakeRepository.addNotebook(name)
                showDialog = false
            }
        )
    }
}