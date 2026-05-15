package com.manekelsa.app.models

/**
 * Data class representing a Worker in Firestore.
 * Using 'var' and default values to ensure Firestore can 
 * correctly deserialize the object using its no-arg constructor.
 */
data class Worker(
    var id: String = "",
    var name: String = "",
    var profession: String = "",
    var skill: String = "",
    var experience: Int = 0,
    var phone: String = "",
    var email: String = "",
    var address: String = "",
    var imageUrl: String = "",
    var dailyRate: Double = 0.0,
    var available: Boolean = true,
    var rating: Double = 0.0,
    
    // NEW FIELDS for Rating & Availability System
    var averageRating: Double = 0.0,
    var totalRatings: Int = 0,
    var availabilityStatus: String = "Available" // Available, Busy, Not Available
) {
    fun toMap(): Map<String, Any> {
        return mapOf(
            "id" to id,
            "name" to name,
            "profession" to profession,
            "skill" to skill,
            "experience" to experience,
            "phone" to phone,
            "email" to email,
            "address" to address,
            "imageUrl" to imageUrl,
            "dailyRate" to dailyRate,
            "available" to available,
            "rating" to rating,
            "averageRating" to averageRating,
            "totalRatings" to totalRatings,
            "availabilityStatus" to availabilityStatus
        )
    }
}
