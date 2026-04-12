package com.screencontext

import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import androidx.compose.ui.window.rememberWindowState
import com.screencontext.ui.App

fun main() = application {
    val windowState = rememberWindowState(width = 480.dp, height = 700.dp)

    Window(
        onCloseRequest = ::exitApplication,
        title = "Screen Context AI",
        state = windowState,
        resizable = true
    ) {
        App()
    }
}
