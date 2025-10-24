package org.app.library.controllers

import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.CrossOrigin
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import java.net.InetAddress

@RestController
@RequestMapping("/api/library/health")
class HealthController {

    @GetMapping("")
    fun health(): ResponseEntity<Map<String, String>> {
        val response = HashMap<String, String>()

        // Get the host IP address and hostname
        val inetAddress = InetAddress.getLocalHost()
        val ipAddress = inetAddress.hostAddress
        val hostname = inetAddress.hostName
        val address = inetAddress.address


        response["status"] = "success"
        response["hostIpAddress"] = ipAddress
        response["hostName"] = hostname
        response["ci/cd"] = "test CI/CD"
        response["address"] = address.toString()

        return ResponseEntity.status(200).body(response)
    }
}