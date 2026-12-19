package com.example.capstone.database

import com.example.capstone.model.MoodEntry
import com.google.firebase.firestore.FirebaseFirestore

object FirebaseManager {
    // Lazy-initialized Firestore instance (safe & avoids warning)
    private val db: FirebaseFirestore by lazy {
        FirebaseFirestore.getInstance()
    }

    fun saveMood(
        entry: MoodEntry,
        onSuccess: () -> Unit,
        onFailure: (Exception) -> Unit
    ) {
        db.collection("moods")
            .add(entry)
            .addOnSuccessListener { onSuccess() }
            .addOnFailureListener { onFailure(it) }
    }

    fun fetchAllMoods(
        onSuccess: (List<MoodEntry>) -> Unit,
        onFailure: (Exception) -> Unit
    ) {
        db.collection("moods")
            .get()
            .addOnSuccessListener { result ->
                val moods = result.documents.mapNotNull { doc ->
                    doc.toObject(MoodEntry::class.java)?.copy(id = doc.id)
                }
                onSuccess(moods)
            }
            .addOnFailureListener { onFailure(it) }
    }

    fun fetchMoodCounts(
        onResult: (Map<String, Int>) -> Unit,
        onError: (Exception) -> Unit
    ) {
        db.collection("moods")
            .get()
            .addOnSuccessListener { result ->
                val moodCounts = mutableMapOf<String, Int>()
                result.documents.forEach { doc ->
                    val mood = doc.getString("mood") ?: return@forEach
                    moodCounts[mood] = (moodCounts[mood] ?: 0) + 1
                }
                onResult(moodCounts)
            }
            .addOnFailureListener { onError(it) }
    }

    fun deleteMood(
        moodId: String,
        onSuccess: () -> Unit,
        onFailure: (Exception) -> Unit
    ) {
        db.collection("moods")
            .document(moodId)
            .delete()
            .addOnSuccessListener { onSuccess() }
            .addOnFailureListener { onFailure(it) }
    }
}
