package com.cselec3.pocketnote.ui.components

import androidx.compose.material3.*
import androidx.compose.runtime.*

@Composable
fun NotebookMenu(
    expanded: Boolean,
    onDismiss: () -> Unit,
    onRename: () -> Unit,
    onDelete: () -> Unit,
    onChangeTheme: () -> Unit
) {

    DropdownMenu(
        expanded = expanded,
        onDismissRequest = onDismiss
    ) {

        DropdownMenuItem(
            text = { Text("Rename") },
            onClick = onRename
        )

        DropdownMenuItem(
            text = { Text("Delete") },
            onClick = onDelete
        )

        DropdownMenuItem(
            text = { Text("Change Theme") },
            onClick = onChangeTheme
        )
    }
}