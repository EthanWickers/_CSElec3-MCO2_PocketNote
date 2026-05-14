package com.cselec3.pocketnote.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.cselec3.pocketnote.data.model.Notebook

@Composable
fun NotebookCard(notebook: Notebook, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .padding(8.dp)
            .fillMaxWidth()
            .clickable { onClick() }
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(notebook.name, style = MaterialTheme.typography.titleMedium)
            Text("${notebook.sections.size} sections")
        }
    }
}