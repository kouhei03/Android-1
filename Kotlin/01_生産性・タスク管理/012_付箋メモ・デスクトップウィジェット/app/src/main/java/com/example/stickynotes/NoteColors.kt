package com.example.stickynotes

object NoteColors {
    val argb: List<Int> = listOf(
        0xFFFFF9C4.toInt(),
        0xFFFFCCBC.toInt(),
        0xFFC8E6C9.toInt(),
        0xFFBBDEFB.toInt(),
        0xFFE1BEE7.toInt(),
        0xFFF8BBD0.toInt()
    )

    val names: List<String> = listOf("黄", "橙", "緑", "青", "紫", "桃")

    fun of(index: Int): Int = argb[index.coerceIn(0, argb.size - 1)]
}
