package com.example

import com.example.data.remote.ActivityPayload
import com.example.data.remote.DailyReportPayload
import com.example.data.remote.WebhookClient
import com.example.domain.InputFormatters
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {

    @Test
    fun persianAndArabicDigitsNormalizeToLatin() {
        assertEquals("1234567890", InputFormatters.toLatinDigits("۱۲۳۴۵۶۷۸۹۰"))
        assertEquals("0987654321", InputFormatters.toLatinDigits("٠٩٨٧٦٥٤٣٢١"))
    }

    @Test
    fun cleanQuantityHandlesDecimalSeparatorsAndLimits() {
        assertEquals("12.5", InputFormatters.cleanQuantity("۱۲٫۵"))
        assertEquals("45.2599", InputFormatters.cleanQuantity("45،25.99"))
        assertEquals("123456789", InputFormatters.cleanQuantity("123456789012"))
    }

    @Test
    fun timeFormattingAndRangeValidationMatchHtml() {
        assertEquals("", InputFormatters.formatTimeText("", ""))
        assertEquals("8:05", InputFormatters.formatTimeText("08", "5"))
        assertEquals("0:30", InputFormatters.formatTimeText("", "30"))
        assertFalse(InputFormatters.isClockTimeOutOfRange("23", "59"))
        assertTrue(InputFormatters.isClockTimeOutOfRange("24", "00"))
        assertTrue(InputFormatters.isClockTimeOutOfRange("12", "60"))
    }

    @Test
    fun payloadSerializationIncludesNullQuantity() {
        val client = WebhookClient()
        val payload = DailyReportPayload(
            submissionId = "test-id",
            submittedAt = "2026-11-26T00:00:00.000Z",
            startHour = "8",
            startMinute = "5",
            endHour = "17",
            endMinute = "0",
            startTime = "8:05",
            endTime = "17:00",
            project = "کیلان",
            foreman = "مسعود یعقوبی",
            apprentices = listOf("حامد"),
            activities = listOf(
                ActivityPayload(1, "جوشکاری", 12.5, "متر", "2:30"),
                ActivityPayload(2, "", null, "", "")
            ),
            notes = ""
        )
        val json = client.serializePayload(payload)
        assertTrue(json.contains("\"quantity\":null"))
        assertTrue(json.contains("\"reportType\":\"daily_work_report\""))
        assertTrue(json.contains("\"startTime\":\"8:05\""))
    }
}
