package com.manekelsa.app.repository

import com.google.firebase.auth.AuthResult
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.manekelsa.app.models.User
import kotlinx.coroutines.tasks.await

class AuthRepository(private val auth: FirebaseAuth, private val firestore: FirebaseFirestore) {

    suspend fun login(email: String, password: String): AuthResult {
        return auth.signInWithEmailAndPassword(email, password).await()
    }

    suspend fun register(email: String, password: String, name: String, phone: String, address: String): AuthResult {
        val result = auth.createUserWithEmailAndPassword(email, password).await()
        val userId = result.user?.uid
        if (userId != null) {
            val user = User(
                userId = userId,
                name = name,
                email = email,
                phone = phone,
                address = address
            )
            try {
                firestore.collection("users").document(userId).set(user.toMap()).await()
            } catch (e: Exception) {
                // If firestore fails, we should still return the result but maybe log it
                e.printStackTrace()
                throw Exception("Auth successful but failed to save profile: ${e.message}")
            }
        }
        return result
    }
    
    fun getCurrentUser() = auth.currentUser
    
    fun logout() = auth.signOut()
}
