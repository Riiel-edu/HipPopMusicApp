package com.example.csc490seniorproject.moderation

import androidx.compose.material3.Text
import androidx.compose.runtime.*
import com.google.firebase.firestore.FirebaseFirestore

@Composable
fun ModerationUserName (uid: String, label: String = "User"
    ) {
        var name by remember(uid) {
            mutableStateOf("Loading…")
        }

        DisposableEffect(uid) {
            val listener = if (uid.isNotBlank()) {
                FirebaseFirestore.getInstance()
                    .collection("users")
                    .document(uid)
                    .addSnapshotListener { document, error ->
                        name = when {
                            error != null -> "Name unavailable: ${error.message}"
                            document == null || !document.exists() ->
                                "Deleted account"
                            else ->
                                document.getString("username")
                                    ?.takeIf { it.isNotBlank() }
                                    ?: document.getString("displayName")
                                        ?.takeIf { it.isNotBlank() }
                                    ?: "Unnamed account"
                        }
                    }
            } else {
                name = "Unknown account"
                null
            }

            onDispose {
                listener?.remove()
            }
        }

        Text(text = "$label: $name")
}