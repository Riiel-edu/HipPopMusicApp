package com.example.csc490seniorproject.screens

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

@Composable
fun WarningDialogHost() {
    val uid = FirebaseAuth.getInstance().currentUser?.uid ?: return
    val warnings = remember(uid) { mutableStateListOf<Pair<String, String>>() }

    DisposableEffect(uid) {
        val registration = FirebaseFirestore.getInstance()
            .collection("users").document(uid)
            .collection("warnings")
            .whereEqualTo("read", false)
            .addSnapshotListener { snapshot, error ->
                if (error != null) return@addSnapshotListener
                warnings.clear()
                snapshot?.documents.orEmpty().forEach {
                    warnings.add(it.id to (it.getString("message") ?: ""))
                }
            }
        onDispose { registration.remove() }
    }

    warnings.firstOrNull()?.let { (caseId, message) ->
        AlertDialog(
            onDismissRequest = {},
            title = { Text("Warning from moderators") },
            text = { Text(message) },
            confirmButton = {
                TextButton(onClick = {
                    FirebaseFirestore.getInstance()
                        .collection("users").document(uid)
                        .collection("warnings").document(caseId)
                        .update("read", true)
                }) { Text("I understand") }
            }
        )
    }
}