package com.cselec3.pocketnote.data.model

data class Section(
    val id: String,
    val name: String,
    val pageIds: MutableList<String>
)