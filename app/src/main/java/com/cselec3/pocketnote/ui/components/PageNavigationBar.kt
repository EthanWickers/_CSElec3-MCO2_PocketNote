package com.cselec3.pocketnote.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.clickable
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.foundation.text.KeyboardOptions
import androidx.navigation.NavController

import com.cselec3.pocketnote.data.dummy.FakeRepository
@Composable
fun PageNavigationBar(
    navController: NavController,
    currentPageId: String?,
    onPageChange: (Int) -> Unit
) {
    var showDialog by remember { mutableStateOf(false) }

    val section = FakeRepository.notebooks
        .flatMap { it.sections }
        .find { it.pageIds.contains(currentPageId) }

    val pageIds      = section?.pageIds ?: emptyList()
    val currentIndex = pageIds.indexOf(currentPageId).coerceAtLeast(0)
    val totalPages   = pageIds.size
    val currentPage  = if (pageIds.isNotEmpty()) currentIndex + 1 else 0

    val hasPrev = currentIndex > 0
    val hasNext = currentIndex < pageIds.lastIndex

    fun navigateTo(targetId: String) {
        navController.navigate("editor/$targetId") {
            popUpTo("editor/{pageId}") { inclusive = true }
        }
    }

    Surface(tonalElevation = 3.dp) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {

            // ⏮ First
            IconButton(
                onClick = { if (pageIds.isNotEmpty()) navigateTo(pageIds.first()) },
                enabled = pageIds.isNotEmpty() && currentIndex != 0
            ) {
                Icon(Icons.Default.FirstPage, contentDescription = "First")
            }

            // ◀ Previous
            IconButton(
                onClick = { navigateTo(pageIds[currentIndex - 1]) },
                enabled = hasPrev
            ) {
                Icon(Icons.Default.NavigateBefore, contentDescription = "Previous")
            }

            // Page indicator
            Text(
                text = if (totalPages > 0) "Page $currentPage / $totalPages" else "—",
                modifier = Modifier
                    .clickable(enabled = totalPages > 1) { showDialog = true }
                    .padding(horizontal = 8.dp)
            )

            // ▶ Next
            IconButton(
                onClick = { navigateTo(pageIds[currentIndex + 1]) },
                enabled = hasNext
            ) {
                Icon(Icons.Default.NavigateNext, contentDescription = "Next")
            }

            // ⏭ Last
            IconButton(
                onClick = { if (pageIds.isNotEmpty()) navigateTo(pageIds.last()) },
                enabled = pageIds.isNotEmpty() && currentIndex != pageIds.lastIndex
            ) {
                Icon(Icons.Default.LastPage, contentDescription = "Last")
            }
        }
    }

    if (showDialog) {
        var input by remember { mutableStateOf("") }
        val inputNumber = input.toIntOrNull()
        val isValid = inputNumber != null && inputNumber in 1..totalPages

        AlertDialog(
            onDismissRequest = { showDialog = false },
            title = { Text("Go to Page") },
            text = {
                Column {
                    Text(
                        "Enter a page number (1 – $totalPages)",
                        style = MaterialTheme.typography.bodySmall
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    TextField(
                        value = input,
                        onValueChange = { input = it.filter { c -> c.isDigit() } },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        isError = input.isNotEmpty() && !isValid,
                        supportingText = {
                            if (input.isNotEmpty() && !isValid) {
                                Text("Must be between 1 and $totalPages")
                            }
                        }
                    )
                }
            },
            confirmButton = {
                TextButton(
                    enabled = isValid,
                    onClick = {
                        showDialog = false
                        navigateTo(pageIds[inputNumber!! - 1])
                    }
                ) {
                    Text("Go")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}