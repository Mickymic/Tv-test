package com.silo.tv

import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.util.UUID

class SiloApiClient(
    private val baseUrl: String,
    private val accessToken: String = "",
    private val profileId: String = ""
) {
    fun login(username: String, password: String): JSONObject {
        val connection = URL(baseUrl.trimEnd('/') + "/api/v2/auth/login").openConnection() as HttpURLConnection
        try {
            connection.requestMethod = "POST"
            connection.connectTimeout = 12000
            connection.readTimeout = 15000
            connection.doOutput = true
            connection.setRequestProperty("Accept", "application/json")
            connection.setRequestProperty("Content-Type", "application/json")
            connection.setRequestProperty("X-Silo-Device-Id", UUID.randomUUID().toString())
            connection.setRequestProperty("X-Silo-Device-Name", "Silo TV")
            connection.setRequestProperty("X-Silo-Device-Platform", "Android TV")
            connection.outputStream.use {
                it.write(JSONObject().put("username", username).put("password", password).toString().toByteArray(Charsets.UTF_8))
            }
            val status = connection.responseCode
            val stream = if (status in 200..299) connection.inputStream else connection.errorStream
            val body = stream?.bufferedReader()?.use { it.readText() }.orEmpty()
            if (status !in 200..299) throw IllegalStateException("Silo sign-in failed (HTTP $status). Check the login details.")
            return JSONObject(body)
        } finally { connection.disconnect() }
    }

    fun get(path: String): JSONObject {
        require(path.startsWith("/api/v2/")) { "Only Silo API v2 paths are allowed." }
        val connection = URL(baseUrl.trimEnd('/') + path).openConnection() as HttpURLConnection
        try {
            connection.requestMethod = "GET"
            connection.connectTimeout = 12000
            connection.readTimeout = 15000
            connection.setRequestProperty("Accept", "application/json")
            connection.setRequestProperty("Authorization", "Bearer $accessToken")
            if (profileId.isNotBlank()) connection.setRequestProperty("X-Profile-Id", profileId)
            val status = connection.responseCode
            val stream = if (status in 200..299) connection.inputStream else connection.errorStream
            val body = stream?.bufferedReader()?.use { it.readText() }.orEmpty()
            if (status !in 200..299) throw IllegalStateException("Silo returned HTTP $status.")
            return JSONObject(body)
        } finally { connection.disconnect() }
    }

    fun profiles() = get("/api/v2/profiles")
    fun libraries() = get("/api/v2/user/libraries")
}
