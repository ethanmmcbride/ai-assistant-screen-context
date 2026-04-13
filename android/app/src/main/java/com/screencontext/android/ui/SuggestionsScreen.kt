package com.screencontext.android.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.screencontext.android.data.Suggestion
import com.screencontext.android.data.SuggestionsViewModel
import com.screencontext.android.ui.theme.*
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun SuggestionsScreen(vm: SuggestionsViewModel = viewModel()) {
    val suggestions by vm.suggestions.collectAsState()
    val isLoading by vm.isLoading.collectAsState()
    val error by vm.error.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Background)
            .statusBarsPadding()
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Header
        Text(
            text = "Screen Context AI",
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold,
            color = Purple,
            fontFamily = FontFamily.Monospace
        )

        Text(
            text = "Suggestions from your desktop",
            fontSize = 12.sp,
            color = OnSurface
        )

        HorizontalDivider(color = Divider)

        Text(
            text = "SUGGESTIONS",
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            color = OnSurface,
            letterSpacing = 2.sp
        )

        when {
            isLoading -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = Purple)
                }
            }

            error != null -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Error: $error",
                        color = Color(0xFFFF6B6B),
                        fontSize = 13.sp
                    )
                }
            }

            suggestions.isEmpty() -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "No suggestions yet.\nCapture something on your desktop.",
                        color = Color(0xFF44445A),
                        fontSize = 13.sp,
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                        lineHeight = 20.sp
                    )
                }
            }

            else -> {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(suggestions, key = { it.id }) { suggestion ->
                        SuggestionCard(suggestion)
                    }
                }
            }
        }
    }
}

@Composable
fun SuggestionCard(suggestion: Suggestion) {
    val formatter = remember { SimpleDateFormat("HH:mm:ss", Locale.getDefault()) }
    val timeString = remember(suggestion.timestamp) {
        formatter.format(Date(suggestion.timestamp * 1000))
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(Surface)
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = timeString,
            fontSize = 10.sp,
            color = Muted,
            fontFamily = FontFamily.Monospace
        )

        Text(
            text = suggestion.text,
            fontSize = 13.sp,
            color = OnBackground,
            lineHeight = 20.sp
        )

        if (suggestion.ocrSnippet.isNotBlank()) {
            Text(
                text = "From: \"${suggestion.ocrSnippet}...\"",
                fontSize = 10.sp,
                color = Muted,
                fontFamily = FontFamily.Monospace,
                maxLines = 2
            )
        }
    }
}
