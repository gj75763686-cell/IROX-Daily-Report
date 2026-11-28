package com.example.data.remote

import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class ActivityPayload(
    val index: Int,
    val title: String,
    val quantity: Double?,
    val unit: String,
    val duration: String
)

@JsonClass(generateAdapter = true)
data class DailyReportPayload(
    val reportType: String = "daily_work_report",
    val submissionId: String,
    val submittedAt: String,
    val startHour: String,
    val startMinute: String,
    val endHour: String,
    val endMinute: String,
    val startTime: String,
    val endTime: String,
    val project: String,
    val foreman: String,
    val apprentices: List<String>,
    val activities: List<ActivityPayload>,
    val notes: String
)

@JsonClass(generateAdapter = true)
data class WebhookResponse(
    val success: Boolean? = null,
    val status: String? = null,
    val message: String? = null,
    val missing: List<String>? = null
)

sealed interface SubmitResult {
    data object Success : SubmitResult
    data class ServerError(val statusCode: Int, val serverMessage: String?) : SubmitResult
    data object Timeout : SubmitResult
    data object NetworkError : SubmitResult
}
