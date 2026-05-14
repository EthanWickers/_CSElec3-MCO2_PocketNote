package com.cselec3.pocketnote.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

import com.cselec3.pocketnote.data.dummy.FakeRepository

@Composable
fun MovePageSheet(
    currentPageId: String?,
    onSelect: (sectionId: String) -> Unit
) {

    Column(modifier = Modifier.padding(16.dp)) {

        Text("Move to...", style = MaterialTheme.typography.titleMedium)

        Spacer(modifier = Modifier.height(8.dp))

        FakeRepository.notebooks.forEach { notebook ->

            Text(
                text = notebook.name,
                style = MaterialTheme.typography.titleSmall,
                modifier = Modifier.padding(top = 8.dp)
            )

            notebook.sections.forEach { section ->

                val isCurrent = section.pageIds.contains(currentPageId)

                Text(
                    text = "• ${section.name}" + if (isCurrent) " (Current)" else "",
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            if (!isCurrent) {
                                onSelect(section.id)
                            }
                        }
                        .padding(start = 16.dp, top = 4.dp)
                )
            }
        }
    }
}