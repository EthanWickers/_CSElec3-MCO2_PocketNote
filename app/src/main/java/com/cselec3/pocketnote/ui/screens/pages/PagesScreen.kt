package com.cselec3.pocketnote.ui.screens.pages

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.navigation.NavController
import kotlinx.coroutines.launch

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Clear
import androidx.compose.ui.unit.dp

import com.cselec3.pocketnote.data.dummy.FakeRepository
import com.cselec3.pocketnote.ui.components.PageCard
import com.cselec3.pocketnote.ui.components.MovePageSheet

fun getNotebookColorForPage(pageId: String): Color? {
    FakeRepository.notebooks.forEach { notebook ->
        notebook.sections.forEach { section ->
            if (section.pageIds.contains(pageId)) {
                return if (notebook.color == 0xFFFFFFFFL) null else Color(notebook.color)
            }
        }
    }
    return null
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PagesScreen(navController: NavController) {

    val pages = FakeRepository.pages

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    var showMoveSheet by remember { mutableStateOf(false) }
    var selectedPageId by remember { mutableStateOf<String?>(null) }

    var query by remember { mutableStateOf("") }

    val filteredPages = if (query.isBlank()) {
        pages
    } else {
        pages.filter {
            it.title.contains(query, ignoreCase = true) ||
                    extractPlainText(it.content).contains(query, ignoreCase = true)
        }
    }

    if (showMoveSheet) {
        ModalBottomSheet(onDismissRequest = { showMoveSheet = false }) {
            MovePageSheet(
                currentPageId = selectedPageId,
                onSelect = { sectionId ->
                    selectedPageId?.let {
                        FakeRepository.movePage(it, sectionId)
                        scope.launch { snackbarHostState.showSnackbar("Page moved") }
                    }
                    showMoveSheet = false
                }
            )
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("PocketNote") },
                actions = {
                    IconButton(onClick = { navController.navigate("editor/null") }) {
                        Icon(Icons.Default.Add, contentDescription = "Add Page")
                    }

                    var expanded by remember { mutableStateOf(false) }
                    Box {
                        IconButton(onClick = { expanded = true }) {
                            Icon(Icons.Default.MoreVert, contentDescription = "Menu")
                        }
                        DropdownMenu(
                            expanded         = expanded,
                            onDismissRequest = { expanded = false }
                        ) {
                            DropdownMenuItem(
                                text    = { Text("Settings (Soon)") },
                                onClick = { expanded = false }
                            )
                        }
                    }
                }
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }

    ) { padding ->

        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
        ) {

            // Search bar
            TextField(
                value         = query,
                onValueChange = { query = it },
                placeholder   = { Text("Search notes...") },
                leadingIcon   = { Icon(Icons.Default.Search, contentDescription = null) },
                trailingIcon  = {
                    if (query.isNotEmpty()) {
                        IconButton(onClick = { query = "" }) {
                            Icon(Icons.Default.Clear, contentDescription = "Clear search")
                        }
                    }
                },
                singleLine = true,
                modifier   = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                shape  = MaterialTheme.shapes.large,
                colors = TextFieldDefaults.colors(
                    focusedIndicatorColor   = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent
                )
            )

            // Match counter
            if (query.isNotBlank()) {
                Text(
                    text     = "${filteredPages.size} result${if (filteredPages.size != 1) "s" else ""} found",
                    style    = MaterialTheme.typography.labelMedium,
                    modifier = Modifier.padding(start = 16.dp, bottom = 4.dp)
                )
            }

            LazyColumn(modifier = Modifier.weight(1f)) {
                items(filteredPages) { page ->
                    PageCard(
                        page          = page,
                        notebookColor = getNotebookColorForPage(page.id),
                        searchQuery   = query,

                        onClick = { navController.navigate("editor/${page.id}") },

                        onDelete = {
                            FakeRepository.deletePage(page.id)
                            scope.launch { snackbarHostState.showSnackbar("Page deleted") }
                        },

                        onCopy = {
                            FakeRepository.addPage(
                                page.copy(
                                    id    = System.currentTimeMillis().toString(),
                                    title = page.title + " (Copy)"
                                )
                            )
                            scope.launch { snackbarHostState.showSnackbar("Page copied") }
                        },

                        onMove = {
                            selectedPageId = page.id
                            showMoveSheet  = true
                        }
                    )
                }
            }
        }
    }
}

private fun extractPlainText(content: String): String {
    if (content.isBlank() || !content.trimStart().startsWith("{")) return content
    return try {
        org.json.JSONObject(content).optString("text", content)
    } catch (e: Exception) {
        content
    }
}