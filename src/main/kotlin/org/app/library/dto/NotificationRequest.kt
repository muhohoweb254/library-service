package org.app.library.dto

data class NotificationRequest(
    val recipient: String,
    val subject: String,
    val message: String
)