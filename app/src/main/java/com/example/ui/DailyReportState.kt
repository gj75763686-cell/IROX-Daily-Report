package com.example.ui

import com.example.data.local.SentReportEntity
import com.example.domain.InputFormatters
import com.example.domain.ReportConfig
import java.util.UUID

data class ActivityInputState(
    val title: String = "",
    val quantity: String = "",
    val unit: String = ReportConfig.DEFAULT_UNIT,
    val unitTouched: Boolean = false,
    val durationHour: String = "",
    val durationMinute: String = "",
    val titleError: String? = null,
    val quantityError: String? = null,
    val durationError: String? = null
)

sealed interface ActiveSheet {
    data object Foreman : ActiveSheet
    data object Apprentices : ActiveSheet
    data class Unit(val activityIndex: Int) : ActiveSheet
    data object History : ActiveSheet
}

data class ToastMessage(
    val id: Long = System.currentTimeMillis(),
    val text: String,
    val isError: Boolean
)

enum class ScrollAnchor {
    TOP,
    START_TIME,
    END_TIME,
    PROJECT,
    FOREMAN,
    APPRENTICES,
    ACTIVITY_0,
    ACTIVITY_1,
    ACTIVITY_2,
    ACTIVITY_3
}

data class ScrollRequest(
    val id: Long = System.currentTimeMillis(),
    val anchor: ScrollAnchor
)

data class DailyReportUiState(
    val submissionId: String = UUID.randomUUID().toString(),
    val startHour: String = "",
    val startMinute: String = "",
    val endHour: String = "",
    val endMinute: String = "",
    val project: String = "",
    val foreman: String = "",
    val apprentices: List<String> = emptyList(),
    val activities: List<ActivityInputState> = List(ReportConfig.ACTIVITY_COUNT) { ActivityInputState() },
    val notes: String = "",
    val startTimeError: String? = null,
    val endTimeError: String? = null,
    val projectError: String? = null,
    val foremanError: String? = null,
    val apprenticesError: String? = null,
    val isSubmitting: Boolean = false,
    val activeSheet: ActiveSheet? = null,
    val toast: ToastMessage? = null,
    val scrollRequest: ScrollRequest? = null,
    val recentReports: List<SentReportEntity> = emptyList()
) {
    val startTimePreview: String
        get() = InputFormatters.formatTimeText(startHour, startMinute)

    val endTimePreview: String
        get() = InputFormatters.formatTimeText(endHour, endMinute)
}
