package com.manekelsa.app.models

/**
 * Data class representing a User in Firestore.
 * Using 'var' and default values to ensure Firestore can 
 * correctly deserialize the object using its no-arg constructor.
 */
data class User(
    var userId: String = "",
    var name: String = "",
    var email: String = "",
    var phone: String = "",
    var address: String = "",
    var profileImage: String = "",
    var role: String = "user"
) {
    fun toMap(): Map<String, Any> {
        return mapOf(
            "userId" to userId,
            "name" to name,
            "email" to email,
            "phone" to phone,
            "address" to address,
            "profileImage" to profileImage,
            "role" to role
        )
    }
}
