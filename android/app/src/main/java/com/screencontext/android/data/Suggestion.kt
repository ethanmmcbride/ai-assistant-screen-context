package com.screencontext.android.data

data class Suggestion(
    val id: String = "",
    val text: String = "",
    val ocrSnippet: String = "",
    val timestamp: Long = 0L,
    val device: String = ""
)
