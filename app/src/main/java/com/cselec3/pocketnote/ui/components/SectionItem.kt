package com.cselec3.pocketnote.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController

import com.cselec3.pocketnote.data.dummy.FakeRepository

@Composable
fun SectionItem(
    sectionId: String,
    sectionName: String,
    pageIds: List<String>,
    navController: NavController
) {

    var expanded by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp)
    ) {

        // Section Header
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { expanded = !expanded }
        ) {
            Row(
                modifier = Modifier
                    .padding(16.dp)
                    .fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {

                Text(sectionName)

                Icon(
                    imageVector = if (expanded)
                        Icons.Default.KeyboardArrowUp
                    else
                        Icons.Default.KeyboardArrowDown,
                    contentDescription = "Expand"
                )
            }
        }

        if (expanded) {
            Column(
                modifier = Modifier.padding(start = 16.dp, top = 6.dp)
            ) {

                pageIds.forEach { pageId ->

                    val page = FakeRepository.getPageById(pageId)

                    Text(
                        text = page?.title ?: "Untitled",
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                navController.navigate("editor/$pageId")
                            }
                            .padding(12.dp)
                    )
                }

                // Create Page inside Section
                TextButton(
                    onClick = {
                        val newPage = FakeRepository.createPageInSection(sectionId)
                        navController.navigate("editor/${newPage.id}")
                    }
                ) {
                    Text("+ Add Page")
                }
            }
        }
    }
}