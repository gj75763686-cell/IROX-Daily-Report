package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.IroxDatabase
import com.example.data.local.SentReportDao
import com.example.data.local.SentReportEntity
import com.example.data.remote.ActivityPayload
import com.example.data.remote.DailyReportPayload
import com.example.data.remote.SubmitResult
import com.example.data.remote.WebhookClient
import com.example.domain.InputFormatters
import com.example.domain.ReportConfig
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import java.util.UUID

class DailyReportViewModel(
    application: Application,
    private val webhookClient: WebhookClient = WebhookClient(),
    private val sentReportDao: SentReportDao = IroxDatabase.getInstance(application).sentReportDao()
) : AndroidViewModel(application) {

    constructor(application: Application) : this(
        application = application,
        webhookClient = WebhookClient(),
        sentReportDao = IroxDatabase.getInstance(application).sentReportDao()
    )

    private val _uiState = MutableStateFlow(DailyReportUiState())
    val uiState: StateFlow<DailyReportUiState> = _uiState.asStateFlow()

    private var toastDismissJob: Job? = null

    init {
        viewModelScope.launch {
            sentReportDao.observeRecentReports().collect { history ->
                _uiState.update { it.copy(recentReports = history) }
            }
        }
    }

    fun onStartHourChange(raw: String) {
        val cleaned = InputFormatters.digitsOf(raw, 2)
        _uiState.update { it.copy(startHour = cleaned, startTimeError = null) }
    }

    fun onStartMinuteChange(raw: String) {
        val cleaned = InputFormatters.digitsOf(raw, 2)
        _uiState.update { it.copy(startMinute = cleaned, startTimeError = null) }
    }

    fun onEndHourChange(raw: String) {
        val cleaned = InputFormatters.digitsOf(raw, 2)
        _uiState.update { it.copy(endHour = cleaned, endTimeError = null) }
    }

    fun onEndMinuteChange(raw: String) {
        val cleaned = InputFormatters.digitsOf(raw, 2)
        _uiState.update { it.copy(endMinute = cleaned, endTimeError = null) }
    }

    fun onProjectChange(value: String) {
        _uiState.update { it.copy(project = value, projectError = null) }
    }

    fun onForemanSelected(foreman: String) {
        _uiState.update {
            it.copy(
                foreman = foreman,
                foremanError = if (foreman.isNotBlank()) null else it.foremanError,
                activeSheet = null
            )
        }
    }

    fun onApprenticesConfirmed(selected: List<String>) {
        val ordered = ReportConfig.APPRENTICES.filter { it in selected }
        _uiState.update {
            it.copy(
                apprentices = ordered,
                apprenticesError = if (ordered.isNotEmpty()) null else it.apprenticesError,
                activeSheet = null
            )
        }
    }

    fun onRemoveApprentice(name: String) {
        _uiState.update { state ->
            state.copy(apprentices = state.apprentices.filterNot { it == name })
        }
    }

    fun onActivityTitleChange(index: Int, raw: String) {
        val cleaned = InputFormatters.stripLineBreaks(raw)
        updateActivity(index) { it.copy(title = cleaned, titleError = null) }
    }

    fun onActivityQuantityChange(index: Int, raw: String) {
        val cleaned = InputFormatters.cleanQuantity(raw)
        updateActivity(index) { it.copy(quantity = cleaned, quantityError = null) }
    }

    fun onActivityUnitSelected(index: Int, unit: String) {
        _uiState.update { state ->
            val updated = state.activities.mapIndexed { i, act ->
                when {
                    i == index -> act.copy(unit = unit, unitTouched = true)
                    i > index && !act.unitTouched -> act.copy(unit = unit)
                    else -> act
                }
            }
            state.copy(activities = updated, activeSheet = null)
        }
    }

    fun onActivityDurationHourChange(index: Int, raw: String) {
        val cleaned = InputFormatters.digitsOf(raw, 3)
        updateActivity(index) { it.copy(durationHour = cleaned, durationError = null) }
    }

    fun onActivityDurationMinuteChange(index: Int, raw: String) {
        val cleaned = InputFormatters.digitsOf(raw, 2)
        updateActivity(index) { it.copy(durationMinute = cleaned, durationError = null) }
    }

    fun onNotesChange(value: String) {
        _uiState.update { it.copy(notes = value) }
    }

    fun openSheet(sheet: ActiveSheet) {
        _uiState.update { it.copy(activeSheet = sheet) }
    }

    fun closeSheet() {
        _uiState.update { it.copy(activeSheet = null) }
    }

    fun dismissToast() {
        toastDismissJob?.cancel()
        _uiState.update { it.copy(toast = null) }
    }

    fun clearScrollRequest() {
        _uiState.update { it.copy(scrollRequest = null) }
    }

    fun resetForm() {
        _uiState.update { state ->
            DailyReportUiState(
                submissionId = UUID.randomUUID().toString(),
                recentReports = state.recentReports,
                scrollRequest = ScrollRequest(anchor = ScrollAnchor.TOP)
            )
        }
    }

    fun reuseReport(entity: SentReportEntity) {
        val payload = webhookClient.deserializePayload(entity.payloadJson) ?: return
        val restoredActivities = List(ReportConfig.ACTIVITY_COUNT) { idx ->
            val act = payload.activities.getOrNull(idx)
            if (act != null && (act.title.isNotBlank() || act.quantity != null || act.duration.isNotBlank())) {
                val durParts = act.duration.split(":")
                val qtyStr = act.quantity?.let { q ->
                    if (q % 1.0 == 0.0) q.toLong().toString() else q.toString()
                }.orEmpty()
                ActivityInputState(
                    title = act.title,
                    quantity = qtyStr,
                    unit = act.unit.ifBlank { ReportConfig.DEFAULT_UNIT },
                    unitTouched = act.unit.isNotBlank(),
                    durationHour = durParts.getOrNull(0).orEmpty(),
                    durationMinute = durParts.getOrNull(1)?.trimStart('0')?.ifEmpty { "0" }.orEmpty()
                )
            } else {
                ActivityInputState()
            }
        }
        _uiState.update { state ->
            state.copy(
                submissionId = UUID.randomUUID().toString(),
                startHour = payload.startHour,
                startMinute = payload.startMinute,
                endHour = payload.endHour,
                endMinute = payload.endMinute,
                project = payload.project,
                foreman = payload.foreman,
                apprentices = payload.apprentices,
                activities = restoredActivities,
                notes = payload.notes,
                startTimeError = null,
                endTimeError = null,
                projectError = null,
                foremanError = null,
                apprenticesError = null,
                activeSheet = null,
                scrollRequest = ScrollRequest(anchor = ScrollAnchor.TOP)
            )
        }
        showToast("اطلاعات گزارش در فرم بارگذاری شد.", isError = false)
    }

    fun deleteHistoryReport(id: Long) {
        viewModelScope.launch {
            sentReportDao.deleteById(id)
        }
    }

    fun submit() {
        val current = _uiState.value
        if (current.isSubmitting) return

        val validationResult = validateAndBuildPayload(current)
        if (validationResult.payload == null) {
            _uiState.update {
                validationResult.validatedState.copy(
                    scrollRequest = validationResult.firstErrorAnchor?.let { anchor ->
                        ScrollRequest(anchor = anchor)
                    }
                )
            }
            showToast("لطفاً موارد مشخص‌شده را تکمیل کنید.", isError = true)
            return
        }

        val payload = validationResult.payload
        _uiState.update {
            validationResult.validatedState.copy(isSubmitting = true)
        }

        viewModelScope.launch {
            when (val result = webhookClient.submitReport(payload)) {
                is SubmitResult.Success -> {
                    val activeActivitiesCount = payload.activities.count { it.title.isNotBlank() }
                    sentReportDao.insert(
                        SentReportEntity(
                            submissionId = payload.submissionId,
                            submittedAtEpochMs = System.currentTimeMillis(),
                            project = payload.project,
                            foreman = payload.foreman,
                            startTime = payload.startTime,
                            endTime = payload.endTime,
                            apprenticeCount = payload.apprentices.size,
                            activityCount = activeActivitiesCount,
                            payloadJson = webhookClient.serializePayload(payload)
                        )
                    )
                    _uiState.update { state ->
                        DailyReportUiState(
                            submissionId = UUID.randomUUID().toString(),
                            recentReports = state.recentReports,
                            scrollRequest = ScrollRequest(anchor = ScrollAnchor.TOP)
                        )
                    }
                    showToast("گزارش شما با موفقیت ثبت شد.", isError = false)
                }

                is SubmitResult.ServerError -> {
                    _uiState.update { it.copy(isSubmitting = false) }
                    val msg = result.serverMessage
                        ?: "ارسال گزارش انجام نشد. لطفاً دوباره تلاش کنید. (کد خطا: ${result.statusCode})"
                    showToast(msg, isError = true)
                }

                is SubmitResult.Timeout -> {
                    _uiState.update { it.copy(isSubmitting = false) }
                    showToast("پاسخی از سرور نیامد (اینترنت کند است). دوباره تلاش کنید.", isError = true)
                }

                is SubmitResult.NetworkError -> {
                    _uiState.update { it.copy(isSubmitting = false) }
                    showToast(
                        "ارتباط با سرور برقرار نشد؛ اینترنت یا فیلترشکن را بررسی کنید و دوباره تلاش کنید.",
                        isError = true
                    )
                }
            }
        }
    }

    private fun updateActivity(index: Int, transform: (ActivityInputState) -> ActivityInputState) {
        _uiState.update { state ->
            val updated = state.activities.mapIndexed { i, item ->
                if (i == index) transform(item) else item
            }
            state.copy(activities = updated)
        }
    }

    private fun showToast(text: String, isError: Boolean) {
        toastDismissJob?.cancel()
        val message = ToastMessage(text = text, isError = isError)
        _uiState.update { it.copy(toast = message) }
        toastDismissJob = viewModelScope.launch {
            delay(if (isError) 6500L else 4500L)
            _uiState.update { state ->
                if (state.toast?.id == message.id) state.copy(toast = null) else state
            }
        }
    }

    private data class ValidationResult(
        val validatedState: DailyReportUiState,
        val payload: DailyReportPayload?,
        val firstErrorAnchor: ScrollAnchor?
    )

    private fun validateAndBuildPayload(state: DailyReportUiState): ValidationResult {
        var hasError = false
        var firstAnchor: ScrollAnchor? = null

        fun mark(anchor: ScrollAnchor) {
            hasError = true
            if (firstAnchor == null) firstAnchor = anchor
        }

        val startErr = when {
            state.startHour.isBlank() -> {
                mark(ScrollAnchor.START_TIME)
                "وارد کردن ساعت الزامی است."
            }
            InputFormatters.isClockTimeOutOfRange(state.startHour, state.startMinute) -> {
                mark(ScrollAnchor.START_TIME)
                "ساعت باید ۰ تا ۲۳ و دقیقه ۰ تا ۵۹ باشد."
            }
            else -> null
        }

        val endErr = when {
            state.endHour.isBlank() -> {
                mark(ScrollAnchor.END_TIME)
                "وارد کردن ساعت الزامی است."
            }
            InputFormatters.isClockTimeOutOfRange(state.endHour, state.endMinute) -> {
                mark(ScrollAnchor.END_TIME)
                "ساعت باید ۰ تا ۲۳ و دقیقه ۰ تا ۵۹ باشد."
            }
            else -> null
        }

        val projectErr = if (state.project.trim().isEmpty()) {
            mark(ScrollAnchor.PROJECT)
            "وارد کردن نام پروژه الزامی است."
        } else null

        val foremanErr = if (state.foreman.trim().isEmpty()) {
            mark(ScrollAnchor.FOREMAN)
            "انتخاب نام استادکار الزامی است."
        } else null

        val apprenticesErr = if (state.apprentices.isEmpty()) {
            mark(ScrollAnchor.APPRENTICES)
            "انتخاب حداقل یک شاگرد الزامی است."
        } else null

        val hasAnyTitle = state.activities.any { it.title.trim().isNotEmpty() }

        val activityPayloads = mutableListOf<ActivityPayload>()
        val validatedActivities = state.activities.mapIndexed { idx, act ->
            val anchor = when (idx) {
                0 -> ScrollAnchor.ACTIVITY_0
                1 -> ScrollAnchor.ACTIVITY_1
                2 -> ScrollAnchor.ACTIVITY_2
                else -> ScrollAnchor.ACTIVITY_3
            }
            val title = InputFormatters.stripLineBreaks(act.title).trim().replace(Regex("\\s+"), " ")
            val qtyRaw = act.quantity.trim()
            val hasQty = qtyRaw.isNotEmpty()
            val hasDur = act.durationHour.isNotEmpty() || act.durationMinute.isNotEmpty()

            var titleErr: String? = null
            var qtyErr: String? = null
            var durErr: String? = null

            if (idx == 0 && !hasAnyTitle) {
                mark(anchor)
                titleErr = "حداقل عنوان یک فعالیت را وارد کنید."
            }

            var quantityNum: Double? = null
            if (hasQty) {
                val parsed = qtyRaw.toDoubleOrNull()
                if (parsed == null || !parsed.isFinite()) {
                    mark(anchor)
                    qtyErr = "مقدار نامعتبر است."
                } else {
                    quantityNum = parsed
                }
            }

            if (act.durationMinute.isNotEmpty() && (act.durationMinute.toIntOrNull() ?: 99) > 59) {
                mark(anchor)
                durErr = "دقیقه باید بین ۰ تا ۵۹ باشد."
            }

            if (title.isNotEmpty()) {
                if (!hasQty) {
                    mark(anchor)
                    qtyErr = qtyErr ?: "مقدار را وارد کنید."
                }
                if (!hasDur) {
                    mark(anchor)
                    durErr = durErr ?: "مدت را وارد کنید."
                }
            } else if (hasQty || hasDur) {
                mark(anchor)
                titleErr = titleErr ?: "عنوان فعالیت را وارد کنید."
            }

            val durText = InputFormatters.formatTimeText(act.durationHour, act.durationMinute)
            activityPayloads.add(
                ActivityPayload(
                    index = idx + 1,
                    title = title,
                    quantity = quantityNum,
                    unit = if (hasQty) act.unit.ifBlank { ReportConfig.DEFAULT_UNIT } else "",
                    duration = durText
                )
            )

            act.copy(
                titleError = titleErr,
                quantityError = qtyErr,
                durationError = durErr
            )
        }

        val validatedState = state.copy(
            startTimeError = startErr,
            endTimeError = endErr,
            projectError = projectErr,
            foremanError = foremanErr,
            apprenticesError = apprenticesErr,
            activities = validatedActivities
        )

        if (hasError) {
            return ValidationResult(validatedState, null, firstAnchor)
        }

        val payload = DailyReportPayload(
            reportType = "daily_work_report",
            submissionId = state.submissionId,
            submittedAt = currentIsoTimestamp(),
            startHour = InputFormatters.normalizePart(state.startHour, 2),
            startMinute = InputFormatters.normalizePart(state.startMinute, 2),
            endHour = InputFormatters.normalizePart(state.endHour, 2),
            endMinute = InputFormatters.normalizePart(state.endMinute, 2),
            startTime = InputFormatters.formatTimeText(state.startHour, state.startMinute),
            endTime = InputFormatters.formatTimeText(state.endHour, state.endMinute),
            project = state.project.trim(),
            foreman = state.foreman.trim(),
            apprentices = state.apprentices.toList(),
            activities = activityPayloads,
            notes = state.notes.trim()
        )

        return ValidationResult(validatedState, payload, null)
    }

    private fun currentIsoTimestamp(): String {
        val sdf = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.US)
        sdf.timeZone = TimeZone.getTimeZone("UTC")
        return sdf.format(Date())
    }
}
