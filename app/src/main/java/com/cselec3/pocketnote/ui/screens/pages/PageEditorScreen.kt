package com.cselec3.pocketnote.ui.screens.pages

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController

import com.cselec3.pocketnote.data.dummy.FakeRepository
import com.cselec3.pocketnote.data.model.Page
import com.cselec3.pocketnote.ui.components.EditorToolbar
import com.cselec3.pocketnote.ui.components.PageNavigationBar
import com.cselec3.pocketnote.ui.editor.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PageEditorScreen(
    navController: NavController,
    pageId: String?
) {
    val page = FakeRepository.getPageById(pageId)

    var title by remember(pageId) {
        mutableStateOf(page?.title ?: "Untitled Page")
    }

    var content by remember(pageId) {
        val annotated = jsonToAnnotatedString(page?.content ?: "")
        mutableStateOf(TextFieldValue(annotatedString = annotated))
    }

    val activeStyles by remember(content) {
        derivedStateOf { getActiveStyles(content) }
    }

    val undoStack = remember { mutableStateListOf<TextFieldValue>() }
    val redoStack = remember { mutableStateListOf<TextFieldValue>() }



    fun pushUndo(old: TextFieldValue) {
        undoStack.add(old)
        redoStack.clear()
    }

    fun undo() {
        if (undoStack.isNotEmpty()) {
            redoStack.add(content)
            content = undoStack.removeAt(undoStack.lastIndex)
        }
    }

    fun redo() {
        if (redoStack.isNotEmpty()) {
            undoStack.add(content)
            content = redoStack.removeAt(redoStack.lastIndex)
        }
    }

    fun applyStyle(transform: (TextFieldValue) -> TextFieldValue) {
        pushUndo(content)
        content = transform(content)
    }

    fun save() {
        val serialized = annotatedStringToJson(content.annotatedString)
        if (page != null) {
            FakeRepository.updatePage(page.copy(title = title, content = serialized))
        } else {
            FakeRepository.addPage(
                Page(
                    id      = System.currentTimeMillis().toString(),
                    title   = title,
                    content = serialized
                )
            )
        }
    }



    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    TextField(
                        value         = title,
                        onValueChange = { title = it },
                        singleLine    = true,
                        textStyle     = TextStyle(fontWeight = FontWeight.Bold),
                        colors        = TextFieldDefaults.colors(
                            focusedContainerColor   = MaterialTheme.colorScheme.surface,
                            unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                            focusedIndicatorColor   = androidx.compose.ui.graphics.Color.Transparent,
                            unfocusedIndicatorColor = androidx.compose.ui.graphics.Color.Transparent
                        )
                    )
                },
                navigationIcon = {
                    IconButton(onClick = {
                        save()
                        navController.popBackStack()
                    }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = {
                        save()
                        navController.popBackStack()
                    }) {
                        Icon(Icons.Default.Save, contentDescription = "Save")
                    }
                }
            )
        },
        bottomBar = {
            Column {
                PageNavigationBar(
                    navController = navController,
                    currentPageId = pageId,
                    onPageChange  = {}
                )
                EditorToolbar(
                    activeStyles = activeStyles,

                    onUndoClick      = { undo() },
                    onRedoClick      = { redo() },

                    onBoldClick      = {
                        applyStyle {
                            toggleInlineStyle(it,
                                SpanStyle(fontWeight = FontWeight.Bold)
                            ) { s -> s.fontWeight == FontWeight.Bold }
                        }
                    },
                    onItalicClick    = {
                        applyStyle {
                            toggleInlineStyle(it,
                                SpanStyle(fontStyle = FontStyle.Italic)
                            ) { s -> s.fontStyle == FontStyle.Italic }
                        }
                    },
                    onUnderlineClick = {
                        applyStyle {
                            toggleInlineStyle(it,
                                SpanStyle(textDecoration = TextDecoration.Underline)
                            ) { s -> s.textDecoration?.contains(TextDecoration.Underline) == true }
                        }
                    },

                    onH1Click        = { applyStyle { toggleHeading(it, 1) } },
                    onH2Click        = { applyStyle { toggleHeading(it, 2) } },
                    onH3Click        = { applyStyle { toggleHeading(it, 3) } },

                    onBulletClick    = { applyStyle { toggleBullet(it) } },
                    onNumberClick    = { applyStyle { applyNumberedList(it) } }
                )
            }
        }
    ) { padding ->

        Box(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
        ) {
            val scrollState = rememberScrollState()

            BasicTextField(
                value         = content,
                onValueChange = { new ->
                    val merged = mergeTypingChange(content, new)
                    if (merged.annotatedString.text != content.annotatedString.text) {
                        undoStack.add(content)
                        redoStack.clear()
                    }
                    content = merged
                },
                modifier      = Modifier
                    .fillMaxWidth()
                    .verticalScroll(scrollState)
                    .padding(16.dp)
                    .wrapContentHeight(Alignment.Top),
                textStyle     = MaterialTheme.typography.bodyLarge.copy(
                    color = MaterialTheme.colorScheme.onBackground
                ),
                cursorBrush   = SolidColor(MaterialTheme.colorScheme.primary),
                decorationBox = { innerTextField ->
                    Box(contentAlignment = Alignment.TopStart) {
                        if (content.annotatedString.text.isEmpty()) {
                            Text(
                                text  = "Start writing…",
                                style = MaterialTheme.typography.bodyLarge.copy(
                                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.4f)
                                )
                            )
                        }
                        innerTextField()
                    }
                }
            )
        }
    }
}