package com.cselec3.pocketnote.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Composable
fun ColorPickerDialog(
    onDismiss: () -> Unit,
    onSelect: (Long) -> Unit
) {

    val colors = listOf(
        0xFFC1121F,
        0xFF219EBC,
        0xFFFFC300
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Select Theme") },
        text = {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {

                colors.forEach { colorValue ->

                    Box(
                        modifier = Modifier
                            .size(50.dp)
                            .background(Color(colorValue))
                            .clickable {
                                onSelect(colorValue)
                            }
                    )
                }
            }
        },
        confirmButton = {}
    )
}