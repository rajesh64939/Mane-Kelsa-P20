package com.manekelsa.app.models

data class EmergencyRequest(
    val id: String = "",
    val userId: String = "",
    val profession: String = "",
    val urgency: String = "High",
    val timestamp: Long = System.currentTimeMillis(),
    val status: String = "Pending"
) {
    fun toMap(): Map<String, Any> {
        return mapOf(
            "id" to id,
            "userId" to userId,
            "profession" to profession,
            "urgency" to urgency,
            "timestamp" to timestamp,
            "status" to status
        )
    }
}
