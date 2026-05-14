package com.cselec3.pocketnote.ui.screens.search

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight

import com.cselec3.pocketnote.data.dummy.FakeRepository

data class PageLocation(
    val notebookName: String,
    val sectionName: String
)

fun findPageLocation(pageId: String): PageLocation? {

    FakeRepository.notebooks.forEach { notebook ->
        notebook.sections.forEach { section ->
            if (section.pageIds.contains(pageId)) {
                return PageLocation(
                    notebook.name,
                    section.name
                )
            }
        }
    }

    return null
}

fun highlightAllMatches(text: String, query: String): AnnotatedString {

    if (query.isBlank()) return AnnotatedString(text)

    val regex = Regex(query, RegexOption.IGNORE_CASE)

    return buildAnnotatedString {

        var lastIndex = 0

        regex.findAll(text).forEach { match ->

            append(text.substring(lastIndex, match.range.first))

            withStyle(
                SpanStyle(
                    background = Color.Yellow,
                    fontWeight = FontWeight.Bold
                )
            ) {
                append(match.value)
            }

            lastIndex = match.range.last + 1
        }

        append(text.substring(lastIndex))
    }
}

@Composable
fun ExpandableLocation(location: PageLocation) {

    var expanded by remember { mutableStateOf(false) }

    Column {

        Text(
            text = "📂 ${location.sectionName}",
            style = MaterialTheme.typography.labelMedium,
            modifier = Modifier
                .clickable { expanded = !expanded }
        )

        if (expanded) {
            Text(
                text = "Notebook: ${location.notebookName}",
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.padding(start = 12.dp)
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SearchScreen(navController: NavController) {

    var query by remember { mutableStateOf("") }
    val pages = FakeRepository.pages

    val results = pages.filter {
        val location = findPageLocation(it.id)

        it.title.contains(query, true) ||
                it.content.contains(query, true) ||
                location?.notebookName?.contains(query, true) == true ||
                location?.sectionName?.contains(query, true) == true
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Search") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, "Back")
                    }
                }
            )
        }
    ) { padding ->

        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
        ) {

            // Search bar BELOW top bar
            TextField(
                value = query,
                onValueChange = { query = it },
                placeholder = { Text("Search pages, notebooks, sections...") },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(8.dp),
                singleLine = true
            )

            // Match counter
            Text(
                text = "Found Matches: ${results.size}",
                style = MaterialTheme.typography.labelMedium,
                modifier = Modifier.padding(start = 12.dp, bottom = 8.dp)
            )

            LazyColumn {
                items(results) { page ->

                    val location = findPageLocation(page.id)

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(8.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceVariant
                        )
                    ) {
                        Column(
                            modifier = Modifier
                                .clickable {
                                    navController.navigate("editor/${page.id}")
                                }
                                .padding(16.dp)
                        ) {

                            Text(
                                text = highlightAllMatches(page.title, query),
                                style = MaterialTheme.typography.titleMedium
                            )

                            Spacer(modifier = Modifier.height(6.dp))

                            Text(
                                text = highlightAllMatches(page.content.take(120), query),
                                style = MaterialTheme.typography.bodyMedium
                            )

                            Spacer(modifier = Modifier.height(6.dp))

                            location?.let {
                                Text(
                                    text = "📂 ${it.notebookName} > ${it.sectionName}",
                                    style = MaterialTheme.typography.labelSmall
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}