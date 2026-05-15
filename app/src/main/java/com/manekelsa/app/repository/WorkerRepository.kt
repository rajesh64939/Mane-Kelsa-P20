package com.manekelsa.app.repository

import android.net.Uri
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.google.firebase.storage.FirebaseStorage
import com.manekelsa.app.models.Worker
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import java.util.UUID

class WorkerRepository(
    private val firestore: FirebaseFirestore,
    private val storage: FirebaseStorage
) {
    private val workersCollection = firestore.collection("workers")

    suspend fun addWorker(worker: Worker, imageUri: Uri?): Boolean {
        return try {
            val workerId = UUID.randomUUID().toString()
            worker.id = workerId

            if (imageUri != null) {
                val imageRef = storage.reference.child("worker_images/$workerId.jpg")
                imageRef.putFile(imageUri).await()
                val downloadUrl = imageRef.downloadUrl.await()
                worker.imageUrl = downloadUrl.toString()
            }

            workersCollection.document(workerId).set(worker.toMap()).await()
            true
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    fun getWorkersRealtime(): Flow<List<Worker>> = callbackFlow {
        val listenerRegistration = workersCollection
            .orderBy("rating", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                if (snapshot != null) {
                    val workers = snapshot.documents.mapNotNull { doc ->
                        doc.toObject(Worker::class.java)
                    }
                    trySend(workers)
                }
            }

        awaitClose {
            listenerRegistration.remove()
        }
    }

    suspend fun updateWorkerAvailability(workerId: String, isAvailable: Boolean): Boolean {
        return try {
            workersCollection.document(workerId).update("available", isAvailable).await()
            true
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    suspend fun updateWorkerStatus(workerId: String, status: String): Boolean {
        return try {
            workersCollection.document(workerId).update("availabilityStatus", status).await()
            true
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    suspend fun submitReview(workerId: String, rating: Float, comment: String, userId: String, userName: String): Boolean {
        return try {
            val reviewId = UUID.randomUUID().toString()
            val review = com.manekelsa.app.models.Review(
                id = reviewId,
                workerId = workerId,
                userId = userId,
                userName = userName,
                rating = rating,
                comment = comment
            )

            firestore.runTransaction { transaction ->
                val workerRef = workersCollection.document(workerId)
                val workerDoc = transaction.get(workerRef)
                val currentRating = workerDoc.getDouble("averageRating") ?: 0.0
                val totalRatings = workerDoc.getLong("totalRatings") ?: 0
                
                val newTotalRatings = totalRatings + 1
                val newAverageRating = ((currentRating * totalRatings) + rating) / newTotalRatings

                transaction.set(firestore.collection("reviews").document(reviewId), review.toMap())
                transaction.update(workerRef, mapOf(
                    "averageRating" to newAverageRating,
                    "totalRatings" to newTotalRatings.toInt()
                ))
            }.await()
            true
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }
}
