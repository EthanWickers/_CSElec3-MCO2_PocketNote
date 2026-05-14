package com.cselec3.pocketnote.ui.components

import androidx.compose.material3.*
import androidx.compose.runtime.Composable

@Composable
fun DeleteNotebookDialog(
    notebookName: String,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit
) {

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Delete Notebook") },
        text = { Text("Delete \"$notebookName\"? This cannot be undone.") },
        confirmButton = {
            TextButton(onClick = onConfirm) {
                Text("Delete")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}