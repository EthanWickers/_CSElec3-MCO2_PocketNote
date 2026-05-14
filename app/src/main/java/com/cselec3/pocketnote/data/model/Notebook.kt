package com.cselec3.pocketnote.data.model

data class Notebook(
    val id: String,
    val name: String,
    val sections: MutableList<Section>,
    var color: Long = 0xFFFFFFFF
)