package org.app.library

import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.runApplication
//import org.springframework.cloud.aws.messaging.config.annotation.EnableSqs

@SpringBootApplication
//@EnableFeignClients
//@EnableSqs  // Enable SQS listener support
class LibraryApplication

fun main(args: Array<String>) {
    runApplication<LibraryApplication>(*args)
}
