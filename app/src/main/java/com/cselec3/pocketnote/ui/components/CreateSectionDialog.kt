package com.cselec3.pocketnote.ui.components

import androidx.compose.material3.*
import androidx.compose.runtime.*

@Composable
fun CreateSectionDialog(
    onDismiss: () -> Unit,
    onCreate: (String) -> Unit
) {

    var name by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("New Section") },
        text = {
            TextField(
                value = name,
                onValueChange = { name = it },
                placeholder = { Text("Section name") }
            )
        },
        confirmButton = {
            TextButton(
                onClick = {
                    if (name.isNotBlank()) {
                        onCreate(name)
                    }
                }
            ) {
                Text("Create")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}