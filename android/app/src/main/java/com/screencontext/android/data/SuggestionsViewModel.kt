package com.screencontext.android.data

import androidx.lifecycle.ViewModel
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.Query
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

class SuggestionsViewModel : ViewModel() {

    private val db = FirebaseFirestore.getInstance()
    private var listener: ListenerRegistration? = null

    private val _suggestions = MutableStateFlow<List<Suggestion>>(emptyList())
    val suggestions: StateFlow<List<Suggestion>> = _suggestions

    private val _isLoading = MutableStateFlow(true)
    val isLoading: StateFlow<Boolean> = _isLoading

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error

    init {
        startListening()
    }

    private fun startListening() {
        listener = db.collection("suggestions")
            .orderBy("timestamp", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->
                _isLoading.value = false

                if (error != null) {
                    _error.value = error.message
                    return@addSnapshotListener
                }

                if (snapshot != null) {
                    _suggestions.value = snapshot.documents.mapNotNull { doc ->
                        try {
                            Suggestion(
                                id = doc.getString("id") ?: doc.id,
                                text = doc.getString("text") ?: "",
                                ocrSnippet = doc.getString("ocrSnippet") ?: "",
                                timestamp = doc.getLong("timestamp") ?: 0L,
                                device = doc.getString("device") ?: ""
                            )
                        } catch (e: Exception) {
                            null
                        }
                    }
                }
            }
    }

    override fun onCleared() {
        super.onCleared()
        listener?.remove()
    }
}
