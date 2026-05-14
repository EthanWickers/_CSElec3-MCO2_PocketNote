package com.cselec3.pocketnote.ui.components

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import com.cselec3.pocketnote.data.model.Page
import org.json.JSONObject

private fun extractPlainText(content: String): String {
    if (content.isBlank() || !content.trimStart().startsWith("{")) return content
    return try {
        JSONObject(content).optString("text", content)
    } catch (e: Exception) {
        content
    }
}

private fun highlight(text: String, query: String): AnnotatedString {
    if (query.isBlank()) return AnnotatedString(text)

    val regex = Regex(Regex.escape(query), RegexOption.IGNORE_CASE)

    return buildAnnotatedString {
        var last = 0
        regex.findAll(text).forEach { match ->
            append(text.substring(last, match.range.first))
            withStyle(SpanStyle(background = Color(0xFFFFEB3B), fontWeight = FontWeight.Bold)) {
                append(match.value)
            }
            last = match.range.last + 1
        }
        append(text.substring(last))
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun PageCard(
    page: Page,
    onClick: () -> Unit,
    onDelete: () -> Unit,
    onCopy: () -> Unit,
    onMove: () -> Unit,
    notebookColor: Color? = null,
    searchQuery: String = ""
) {
    var showDeleteDialog by remember { mutableStateOf(false) }
    var expanded by remember { mutableStateOf(false) }

    val contentColor = notebookColor?.let {
        val luminance = 0.299f * it.red + 0.587f * it.green + 0.114f * it.blue
        if (luminance > 0.5f) Color.Black else Color.White
    }

    val plainContent = remember(page.content) { extractPlainText(page.content) }

    Box {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp)
                .combinedClickable(
                    onClick     = onClick,
                    onLongClick = { expanded = true }
                ),
            colors = CardDefaults.cardColors(
                containerColor = notebookColor ?: MaterialTheme.colorScheme.surface,
                contentColor   = contentColor  ?: MaterialTheme.colorScheme.onSurface
            )
        ) {
            Column(modifier = Modifier.padding(16.dp)) {

                Text(
                    text  = highlight(page.title, searchQuery),
                    style = MaterialTheme.typography.titleMedium
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text     = highlight(plainContent.take(120), searchQuery),
                    maxLines = 2,
                    style    = MaterialTheme.typography.bodyMedium
                )
            }
        }

        DropdownMenu(
            expanded          = expanded,
            onDismissRequest  = { expanded = false }
        ) {
            DropdownMenuItem(
                text    = { Text("Open") },
                onClick = { expanded = false; onClick() }
            )
            DropdownMenuItem(
                text    = { Text("Copy") },
                onClick = { expanded = false; onCopy() }
            )
            DropdownMenuItem(
                text    = { Text("Move") },
                onClick = { expanded = false; onMove() }
            )
            DropdownMenuItem(
                text    = { Text("Delete") },
                onClick = { expanded = false; showDeleteDialog = true }
            )
        }

        if (showDeleteDialog) {
            AlertDialog(
                onDismissRequest = { showDeleteDialog = false },
                title            = { Text("Delete Page") },
                text             = { Text("Are you sure you want to delete \"${page.title}\"?") },
                confirmButton    = {
                    TextButton(onClick = { showDeleteDialog = false; onDelete() }) {
                        Text("Delete")
                    }
                },
                dismissButton    = {
                    TextButton(onClick = { showDeleteDialog = false }) {
                        Text("Cancel")
                    }
                }
            )
        }
    }
}