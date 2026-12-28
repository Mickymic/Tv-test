package com.silo.tv

import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

class SiloApiClient(
    private val baseUrl: String,
    private val apiKey: String,
    private val profileId: String = ""
) {
    fun get(path: String): JSONObject {
        require(path.startsWith("/api/v2/")) { "Only Silo API v2 paths are allowed." }
        val connection = URL(baseUrl.trimEnd('/') + path).openConnection() as HttpURLConnection
        try {
            connection.requestMethod = "GET"
            connection.connectTimeout = 12000
            connection.readTimeout = 15000
            connection.setRequestProperty("Accept", "application/json")
            connection.setRequestProperty("Authorization", "Bearer $apiKey")
            if (profileId.isNotBlank()) connection.setRequestProperty("X-Profile-Id", profileId)
            val status = connection.responseCode
            val stream = if (status in 200..299) connection.inputStream else connection.errorStream
            val body = stream?.bufferedReader()?.use { it.readText() }.orEmpty()
            if (status !in 200..299) {
                val detail = try { JSONObject(body).optString("detail", body) } catch (_: Exception) { body }
                throw IllegalStateException("Silo returned HTTP $status: $detail")
            }
            return JSONObject(body)
        } finally { connection.disconnect() }
    }

    fun profiles() = get("/api/v2/profiles")
    fun libraries() = get("/api/v2/user/libraries")
}
