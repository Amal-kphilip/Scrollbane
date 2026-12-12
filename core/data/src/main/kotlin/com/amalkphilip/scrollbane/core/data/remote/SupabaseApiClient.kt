package com.amalkphilip.scrollbane.core.data.remote

import com.amalkphilip.scrollbane.core.data.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import java.net.HttpURLConnection
import java.net.URL
import javax.inject.Inject
import javax.inject.Singleton

data class HttpResponse(
    val code: Int,
    val body: String,
) {
    val isSuccessful: Boolean get() = code in 200..299
}

@Singleton
class SupabaseApiClient
    @Inject
    constructor() {
        val json = Json { ignoreUnknownKeys = true }

        val isConfigured: Boolean
            get() = BuildConfig.SUPABASE_URL.isNotBlank() && BuildConfig.SUPABASE_PUBLISHABLE_KEY.isNotBlank()

        suspend fun postJson(
            path: String,
            payload: JsonObject,
            bearerToken: String? = null,
            extraHeaders: Map<String, String> = emptyMap(),
        ): HttpResponse =
            withContext(Dispatchers.IO) {
                val baseUrl = BuildConfig.SUPABASE_URL.trimEnd('/')
                val url = URL("$baseUrl$path")
                val conn =
                    (url.openConnection() as HttpURLConnection).apply {
                        requestMethod = "POST"
                        connectTimeout = 10_000
                        readTimeout = 15_000
                        doOutput = true
                        setRequestProperty("Content-Type", "application/json")
                        setRequestProperty("apikey", BuildConfig.SUPABASE_PUBLISHABLE_KEY)
                        if (!bearerToken.isNullOrBlank()) {
                            setRequestProperty("Authorization", "Bearer $bearerToken")
                        }
                        extraHeaders.forEach { (key, value) ->
                            setRequestProperty(key, value)
                        }
                    }
                conn.outputStream.use { it.write(payload.toString().toByteArray(Charsets.UTF_8)) }
                val code = conn.responseCode
                val stream = if (code in 200..299) conn.inputStream else conn.errorStream
                val body = stream?.bufferedReader()?.use { it.readText() }.orEmpty()
                conn.disconnect()
                HttpResponse(code, body)
            }

        suspend fun get(
            path: String,
            bearerToken: String? = null,
        ): HttpResponse =
            withContext(Dispatchers.IO) {
                val baseUrl = BuildConfig.SUPABASE_URL.trimEnd('/')
                val url = URL("$baseUrl$path")
                val conn =
                    (url.openConnection() as HttpURLConnection).apply {
                        requestMethod = "GET"
                        connectTimeout = 10_000
                        readTimeout = 15_000
                        setRequestProperty("apikey", BuildConfig.SUPABASE_PUBLISHABLE_KEY)
                        if (!bearerToken.isNullOrBlank()) {
                            setRequestProperty("Authorization", "Bearer $bearerToken")
                        }
                    }
                val code = conn.responseCode
                val stream = if (code in 200..299) conn.inputStream else conn.errorStream
                val body = stream?.bufferedReader()?.use { it.readText() }.orEmpty()
                conn.disconnect()
                HttpResponse(code, body)
            }
    }
