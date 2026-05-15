package com.manekelsa.app.repository

import com.google.firebase.firestore.FirebaseFirestore
import com.manekelsa.app.models.EmergencyRequest
import kotlinx.coroutines.tasks.await

class EmergencyRepository(private val firestore: FirebaseFirestore) {

    private val emergencyCollection = firestore.collection("emergency_requests")

    suspend fun sendEmergencyRequest(request: EmergencyRequest): Boolean {
        return try {
            val docRef = emergencyCollection.document()
            val finalRequest = request.copy(id = docRef.id)
            docRef.set(finalRequest.toMap()).await()
            true
        } catch (e: Exception) {
            false
        }
    }
}
