package org.app.library.services

import org.springframework.amqp.rabbit.annotation.RabbitListener
import org.springframework.stereotype.Component

@Component
class RabbitMQListener {
    @RabbitListener(queues = ["student-queue"])
    fun receiveMessage(message: String) {
        println("Received message: $message")
        // Do something with the message
        // Example: Create library card for student
    }
}