package com.example.data.remote

import com.example.domain.ReportConfig
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.IOException
import java.net.SocketTimeoutException
import java.util.concurrent.TimeUnit

class WebhookClient {
    private val moshi: Moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()

    // serializeNulls() ensures `"quantity": null` is included verbatim like JS JSON.stringify
    private val payloadAdapter = moshi.adapter(DailyReportPayload::class.java).serializeNulls()
    private val responseAdapter = moshi.adapter(WebhookResponse::class.java)

    private val client: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(ReportConfig.TIMEOUT_MS, TimeUnit.MILLISECONDS)
        .readTimeout(ReportConfig.TIMEOUT_MS, TimeUnit.MILLISECONDS)
        .writeTimeout(ReportConfig.TIMEOUT_MS, TimeUnit.MILLISECONDS)
        .callTimeout(ReportConfig.TIMEOUT_MS, TimeUnit.MILLISECONDS)
        .build()

    fun serializePayload(payload: DailyReportPayload): String = payloadAdapter.toJson(payload)

    fun deserializePayload(json: String): DailyReportPayload? =
        runCatching { payloadAdapter.fromJson(json) }.getOrNull()

    suspend fun submitReport(payload: DailyReportPayload): SubmitResult = withContext(Dispatchers.IO) {
        val jsonBody = payloadAdapter.toJson(payload)
        try {
            executeOnce(jsonBody)
        } catch (_: IOException) {
            // One automatic retry on network failure matching HTML implementation
            delay(ReportConfig.RETRY_DELAY_MS)
            try {
                executeOnce(jsonBody)
            } catch (_: SocketTimeoutException) {
                SubmitResult.Timeout
            } catch (_: IOException) {
                SubmitResult.NetworkError
            }
        }
    }

    private fun executeOnce(jsonBody: String): SubmitResult {
        val request = Request.Builder()
            .url(ReportConfig.WEBHOOK_URL)
            .post(jsonBody.toRequestBody("application/json; charset=utf-8".toMediaType()))
            .build()

        client.newCall(request).execute().use { response ->
            val rawBody = response.body?.string().orEmpty()
            val parsed = if (rawBody.isNotBlank()) {
                runCatching { responseAdapter.fromJson(rawBody) }.getOrNull()
            } else {
                null
            }

            if (!response.isSuccessful || parsed?.success == false) {
                val invalidMsg = if (parsed?.status == "invalid_report" && !parsed.message.isNullOrBlank()) {
                    val missingSuffix = parsed.missing?.takeIf { it.isNotEmpty() }
                        ?.joinToString("، ")
                        ?.let { " ($it)" }
                        .orEmpty()
                    parsed.message + missingSuffix
                } else {
                    null
                }
                return SubmitResult.ServerError(
                    statusCode = response.code,
                    serverMessage = invalidMsg
                )
            }
            return SubmitResult.Success
        }
    }
}
