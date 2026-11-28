package com.example.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import java.util.concurrent.TimeUnit

class ApiConnectorClient {
    private val client = OkHttpClient.Builder()
        .connectTimeout(10, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .build()

    suspend fun executeCall(
        endpointUrl: String,
        method: String = "GET",
        jsonBody: String = ""
    ): ApiConnectorResult = withContext(Dispatchers.IO) {
        val trimmedUrl = endpointUrl.trim()
        if (trimmedUrl.isEmpty()) {
            return@withContext ApiConnectorResult(
                isLoading = false,
                url = "(empty default call)",
                statusCode = null,
                latencyMs = 0L,
                responseBody = "API Connector default call is empty. Enter an HTTPS endpoint URL above to execute a live request.",
                errorMessage = null
            )
        }
        val start = System.currentTimeMillis()
        try {
            val builder = Request.Builder().url(trimmedUrl)
            if (method.equals("POST", ignoreCase = true)) {
                val body = jsonBody.ifBlank { "{}" }
                    .toRequestBody("application/json; charset=utf-8".toMediaTypeOrNull())
                builder.post(body)
            } else {
                builder.get()
            }
            client.newCall(builder.build()).execute().use { response ->
                val elapsed = System.currentTimeMillis() - start
                val bodyText = response.body?.string().orEmpty().take(4000)
                ApiConnectorResult(
                    isLoading = false,
                    url = trimmedUrl,
                    statusCode = response.code,
                    latencyMs = elapsed,
                    responseBody = bodyText.ifBlank { "(empty response body)" },
                    errorMessage = if (response.isSuccessful) null else "HTTP ${response.code} ${response.message}"
                )
            }
        } catch (e: Exception) {
            val elapsed = System.currentTimeMillis() - start
            ApiConnectorResult(
                isLoading = false,
                url = trimmedUrl,
                statusCode = null,
                latencyMs = elapsed,
                responseBody = "",
                errorMessage = e.localizedMessage ?: "Request failed"
            )
        }
    }
}
