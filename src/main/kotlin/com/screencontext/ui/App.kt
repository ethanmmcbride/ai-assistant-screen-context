package com.screencontext.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Screenshot
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.screencontext.api.ClaudeClient
import com.screencontext.capture.ScreenCaptureManager
import com.screencontext.ocr.OcrEngine
import com.screencontext.sync.FirestoreSync
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.Dispatchers
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

data class Suggestion(
    val id: String = java.util.UUID.randomUUID().toString(),
    val text: String,
    val ocrSnippet: String,
    val timestamp: LocalDateTime = LocalDateTime.now()
)

@Composable
fun App() {
    val coroutineScope = rememberCoroutineScope()
    var suggestions by remember { mutableStateOf(listOf<Suggestion>()) }
    var isCapturing by remember { mutableStateOf(false) }
    var statusMessage by remember { mutableStateOf("Ready — press Capture to analyse your screen") }
    var rawOcrText by remember { mutableStateOf("") }
    var showOcrPreview by remember { mutableStateOf(false) }

    val captureManager = remember { ScreenCaptureManager() }
    val ocrEngine = remember { OcrEngine() }
    val claudeClient = remember { ClaudeClient() }
    val firestoreSync = remember { FirestoreSync() }

    MaterialTheme(
        colorScheme = darkColorScheme(
            primary = Color(0xFF7C6AF7),
            background = Color(0xFF0F0F13),
            surface = Color(0xFF1A1A22),
            onBackground = Color(0xFFE8E8F0),
            onSurface = Color(0xFFB0B0C8),
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = "Screen Context AI",
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
                fontFamily = FontFamily.Monospace
            )

            Text(
                text = statusMessage,
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurface
            )

            Button(
                onClick = {
                    coroutineScope.launch {
                        isCapturing = true
                        statusMessage = "Capturing screen..."
                        try {
                            val screenshot = withContext(Dispatchers.IO) {
                                captureManager.captureWithSelection()
                            }

                            statusMessage = "Running OCR..."
                            val ocrText = ocrEngine.extractText(screenshot)
                            rawOcrText = ocrText

                            if (ocrText.isBlank()) {
                                statusMessage = "No text detected on screen."
                                isCapturing = false
                                return@launch
                            }

                            statusMessage = "Asking Claude..."
                            val suggestion = claudeClient.getSuggestion(ocrText)

                            val entry = Suggestion(
                                text = suggestion,
                                ocrSnippet = ocrText.take(120)
                            )
                            suggestions = listOf(entry) + suggestions
                            firestoreSync.saveSuggestion(entry)

                            statusMessage = "Done — ${suggestions.size} suggestion(s) saved"
                        } catch (e: Exception) {
                            statusMessage = "Error: ${e.message}"
                        } finally {
                            isCapturing = false
                        }
                    }
                },
                enabled = !isCapturing,
                modifier = Modifier.fillMaxWidth().height(50.dp),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                shape = RoundedCornerShape(10.dp)
            ) {
                if (isCapturing) {
                    CircularProgressIndicator(modifier = Modifier.size(20.dp), color = Color.White, strokeWidth = 2.dp)
                    Spacer(Modifier.width(10.dp))
                    Text("Working...")
                } else {
                    Icon(Icons.Default.Screenshot, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Capture & Analyse Screen")
                }
            }

            if (rawOcrText.isNotBlank()) {
                TextButton(onClick = { showOcrPreview = !showOcrPreview }) {
                    Text(
                        if (showOcrPreview) "Hide OCR text" else "Show OCR text",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                if (showOcrPreview) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 120.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color(0xFF111118))
                            .padding(12.dp)
                    ) {
                        Text(
                            text = rawOcrText.take(500),
                            fontSize = 10.sp,
                            fontFamily = FontFamily.Monospace,
                            color = Color(0xFF88889A)
                        )
                    }
                }
            }

            Divider(color = Color(0xFF2A2A38))

            Text(
                text = "SUGGESTIONS",
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                letterSpacing = 2.sp
            )

            if (suggestions.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxWidth().padding(top = 40.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text("No suggestions yet", color = Color(0xFF44445A), fontSize = 13.sp)
                }
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(suggestions) { suggestion ->
                        SuggestionCard(suggestion)
                    }
                }
            }
        }
    }
}

@Composable
fun SuggestionCard(suggestion: Suggestion) {
    val formatter = DateTimeFormatter.ofPattern("HH:mm:ss")
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(MaterialTheme.colorScheme.surface)
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = suggestion.timestamp.format(formatter),
            fontSize = 10.sp,
            color = Color(0xFF55556A),
            fontFamily = FontFamily.Monospace
        )
        Text(
            text = suggestion.text,
            fontSize = 13.sp,
            color = MaterialTheme.colorScheme.onBackground,
            lineHeight = 20.sp
        )
        Text(
            text = "From: \"${suggestion.ocrSnippet}...\"",
            fontSize = 10.sp,
            color = Color(0xFF55556A),
            fontFamily = FontFamily.Monospace,
            maxLines = 2
        )
    }
}
