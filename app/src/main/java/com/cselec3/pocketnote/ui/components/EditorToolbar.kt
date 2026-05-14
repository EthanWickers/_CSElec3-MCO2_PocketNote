package com.cselec3.pocketnote.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import com.cselec3.pocketnote.ui.editor.ActiveStyles

@Composable
fun EditorToolbar(
    activeStyles: ActiveStyles,
    onBoldClick: () -> Unit,
    onItalicClick: () -> Unit,
    onUnderlineClick: () -> Unit,
    onH1Click: () -> Unit,
    onH2Click: () -> Unit,
    onH3Click: () -> Unit,
    onBulletClick: () -> Unit,
    onNumberClick: () -> Unit,
    onUndoClick: () -> Unit,
    onRedoClick: () -> Unit
) {
    Surface(tonalElevation = 3.dp) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 4.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(2.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {

            ToolbarIconButton(icon = Icons.Default.Undo,  label = "Undo", onClick = onUndoClick)
            ToolbarIconButton(icon = Icons.Default.Redo,  label = "Redo", onClick = onRedoClick)

            ToolbarDivider()

            ToolbarIconButton(
                icon    = Icons.Default.FormatBold,
                label   = "Bold",
                active  = activeStyles.bold,
                onClick = onBoldClick
            )
            ToolbarIconButton(
                icon    = Icons.Default.FormatItalic,
                label   = "Italic",
                active  = activeStyles.italic,
                onClick = onItalicClick
            )
            ToolbarIconButton(
                icon    = Icons.Default.FormatUnderlined,
                label   = "Underline",
                active  = activeStyles.underline,
                onClick = onUnderlineClick
            )

            ToolbarDivider()

            ToolbarTextButton(
                label   = "H1",
                active  = activeStyles.headingLevel == 1,
                onClick = onH1Click
            )
            ToolbarTextButton(
                label   = "H2",
                active  = activeStyles.headingLevel == 2,
                onClick = onH2Click
            )
            ToolbarTextButton(
                label   = "H3",
                active  = activeStyles.headingLevel == 3,
                onClick = onH3Click
            )

            ToolbarDivider()

            ToolbarIconButton(
                icon    = Icons.Default.FormatListBulleted,
                label   = "Bullet",
                onClick = onBulletClick
            )
            ToolbarIconButton(
                icon    = Icons.Default.FormatListNumbered,
                label   = "Number",
                onClick = onNumberClick
            )
        }
    }
}

@Composable
private fun ToolbarIconButton(
    icon: ImageVector,
    label: String,
    active: Boolean = false,
    onClick: () -> Unit
) {
    val containerColor = if (active)
        MaterialTheme.colorScheme.secondaryContainer
    else
        androidx.compose.ui.graphics.Color.Transparent

    Surface(
        color  = containerColor,
        shape  = MaterialTheme.shapes.small,
        modifier = Modifier.size(40.dp)
    ) {
        IconButton(onClick = onClick) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (active)
                    MaterialTheme.colorScheme.onSecondaryContainer
                else
                    MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
private fun ToolbarTextButton(
    label: String,
    active: Boolean = false,
    onClick: () -> Unit
) {
    val containerColor = if (active)
        MaterialTheme.colorScheme.secondaryContainer
    else
        androidx.compose.ui.graphics.Color.Transparent

    Surface(
        color    = containerColor,
        shape    = MaterialTheme.shapes.small,
        modifier = Modifier.size(40.dp)
    ) {
        IconButton(onClick = onClick) {
            Text(
                text  = label,
                style = MaterialTheme.typography.labelMedium.copy(
                    fontWeight = FontWeight.Bold,
                    color = if (active)
                        MaterialTheme.colorScheme.onSecondaryContainer
                    else
                        MaterialTheme.colorScheme.onSurface
                )
            )
        }
    }
}

@Composable
private fun ToolbarDivider() {
    Divider(
        modifier  = Modifier
            .height(24.dp)
            .width(1.dp),
        color     = MaterialTheme.colorScheme.outlineVariant
    )
}