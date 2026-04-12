package com.screencontext.sync

import com.google.auth.oauth2.GoogleCredentials
import com.google.cloud.firestore.Firestore
import com.google.firebase.FirebaseApp
import com.google.firebase.FirebaseOptions
import com.google.firebase.cloud.FirestoreClient
import com.screencontext.Config
import com.screencontext.ui.Suggestion
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.FileInputStream
import java.time.ZoneOffset

class FirestoreSync {

    private val db: Firestore? by lazy { initFirestore() }

    private fun initFirestore(): Firestore? {
        return try {
            // This file is placed by you — never committed to git
            val serviceAccount = FileInputStream("src/main/resources/firebase-service-account.json")

            val options = FirebaseOptions.builder()
                .setCredentials(GoogleCredentials.fromStream(serviceAccount))
                .setProjectId(Config.firebaseProjectId)
                .build()

            if (FirebaseApp.getApps().isEmpty()) {
                FirebaseApp.initializeApp(options)
            }

            FirestoreClient.getFirestore()
        } catch (e: Exception) {
            println("[FirestoreSync] Skipping Firestore — ${e.message}")
            null // App still works without Firebase
        }
    }

    suspend fun saveSuggestion(suggestion: Suggestion) = withContext(Dispatchers.IO) {
        val firestore = db ?: run {
            println("[FirestoreSync] Firestore not initialised — skipping sync")
            return@withContext
        }

        val data = mapOf(
            "id" to suggestion.id,
            "text" to suggestion.text,
            "ocrSnippet" to suggestion.ocrSnippet,
            "timestamp" to suggestion.timestamp.toEpochSecond(ZoneOffset.UTC),
            "device" to "desktop"
        )

        firestore.collection("suggestions")
            .document(suggestion.id)
            .set(data)
            .get()

        println("[FirestoreSync] Saved ${suggestion.id}")
    }
}
