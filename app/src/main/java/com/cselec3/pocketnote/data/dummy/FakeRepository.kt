package com.cselec3.pocketnote.data.dummy

import androidx.compose.runtime.mutableStateListOf
import com.cselec3.pocketnote.data.model.Page
import com.cselec3.pocketnote.data.model.Notebook
import com.cselec3.pocketnote.data.model.Section

object FakeRepository {

    val pages = mutableStateListOf(
        Page("1", "Jetpack Compose", "This is Jetpack Compose!"),
        Page("2", "Punctation n' Stuff", "Grammar3x"),
        Page("3", "CS Elec 3 MCO 1 Submission!", "4 / 14 / 26")
    )

    val notebooks = mutableStateListOf(
        Notebook(
            id = "1",
            name = "Academics",
            color = 0xFF90CAF9,
            sections = mutableListOf(
                Section("1", "CS Elec 3: Mobile Programming", mutableListOf("1")),
                Section("2", "CS Elec 2: Technical Writing", mutableListOf("2")),
                Section("3", "CS 306: Multimedia", mutableListOf())
            )
        ),
        Notebook(
            id = "2",
            name = "Personal",
            color = 0xFFA5D6A7,
            sections = mutableListOf(
                Section("3", "To Do List:", mutableListOf("3")),
                Section("4", "Goals This Year", mutableListOf())
            )
        )
    )

    // Get page
    fun getPageById(id: String?): Page? {
        return pages.find { it.id == id }
    }

    // Update page
    fun updatePage(updated: Page) {
        val index = pages.indexOfFirst { it.id == updated.id }
        if (index != -1) {
            pages[index] = updated
        }
    }

    // Add page
    fun addPage(page: Page) {
        pages.add(page)
    }

    // Delete page
    fun deletePage(id: String) {
        pages.removeAll { it.id == id }

        notebooks.forEach { notebook ->
            notebook.sections.forEach { section ->
                section.pageIds.remove(id)
            }
        }
    }

    // Move page
    fun movePage(pageId: String, targetSectionId: String) {

        var alreadyInTarget = false

        notebooks.forEach { notebook ->
            notebook.sections.forEach { section ->

                if (section.id == targetSectionId && section.pageIds.contains(pageId)) {
                    alreadyInTarget = true
                }

                section.pageIds.remove(pageId)
            }
        }

        if (!alreadyInTarget) {
            notebooks.forEach { notebook ->
                notebook.sections.forEach { section ->
                    if (section.id == targetSectionId) {
                        section.pageIds.add(pageId)
                    }
                }
            }
        }
    }

    fun createPageInSection(sectionId: String): Page {

        val newPage = Page(
            id = System.currentTimeMillis().toString(),
            title = "Untitled Page",
            content = ""
        )

        pages.add(newPage)

        notebooks.forEach { notebook ->
            notebook.sections.forEach { section ->
                if (section.id == sectionId) {
                    section.pageIds.add(newPage.id)
                }
            }
        }

        return newPage
    }

    fun addNotebook(name: String) {
        notebooks.add(
            Notebook(
                id = System.currentTimeMillis().toString(),
                name = name,
                sections = mutableListOf(),
                color = 0xFFFFFFFF
            )
        )
    }

    fun deleteNotebook(id: String) {
        notebooks.removeAll { it.id == id }
    }

    fun renameNotebook(id: String, newName: String) {
        val index = notebooks.indexOfFirst { it.id == id }
        if (index != -1) {
            notebooks[index] = notebooks[index].copy(name = newName)
        }
    }

    fun changeNotebookColor(id: String, color: Long) {
        val index = notebooks.indexOfFirst { it.id == id }
        if (index != -1) {
            notebooks[index] = notebooks[index].copy(color = color)
        }
    }

    fun addSection(notebookId: String, sectionName: String) {

        val notebook = notebooks.find { it.id == notebookId } ?: return

        notebook.sections.add(
            Section(
                id = System.currentTimeMillis().toString(),
                name = sectionName,
                pageIds = mutableListOf()
            )
        )
    }
}