package com.aistudio.sanctuary.lkmzpq.database

import android.content.Context
import android.util.Log
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.Date

class FirebaseSyncManager(
    private val context: Context,
    private val repository: SanctuaryRepository
) {
    private val auth = FirebaseAuth.getInstance()
    private val db = FirebaseFirestore.getInstance()

    fun getCurrentUserEmail(): String? = auth.currentUser?.email

    suspend fun signInWithGoogle(idToken: String): Boolean = withContext(Dispatchers.IO) {
        try {
            val credential = GoogleAuthProvider.getCredential(idToken, null)
            auth.signInWithCredential(credential).await()
            true
        } catch (e: Exception) {
            Log.e("FirebaseSyncManager", "Error signing in with Google", e)
            false
        }
    }

    suspend fun syncDataToCloud(): Boolean = withContext(Dispatchers.IO) {
        try {
            var currentUser = auth.currentUser
            if (currentUser == null) {
                val authResult = auth.signInAnonymously().await()
                currentUser = authResult.user
            }

            if (currentUser == null) return@withContext false

            val userId = currentUser.uid
            
            // Backup Mood Logs
            val moodLogs = repository.getAllMoodLogsSync()
            val moodData = moodLogs.associateBy { it.id.toString() }
            if (moodData.isNotEmpty()) {
                db.collection("users").document(userId)
                    .collection("moodLogs").document("backup")
                    .set(mapOf("data" to moodData), SetOptions.merge()).await()
            }



            // Backup Badges
            val badges = repository.getAllBadgesSync()
            val badgeData = badges.associateBy { it.badgeId }
            if (badgeData.isNotEmpty()) {
                db.collection("users").document(userId)
                    .collection("badges").document("backup")
                    .set(mapOf("data" to badgeData), SetOptions.merge()).await()
            }
            
            // Update last sync time
            db.collection("users").document(userId)
                .set(mapOf("lastSyncAt" to Date().time), SetOptions.merge()).await()

            true
        } catch (e: Exception) {
            Log.e("FirebaseSyncManager", "Error syncing data to cloud", e)
            false
        }
    }
}
