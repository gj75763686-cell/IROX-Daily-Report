package com.example.domain

object ReportConfig {
    const val WEBHOOK_URL = "https://dpihhthgwur.app.n8n.cloud/webhook/irox-daily-report-v2"
    const val TIMEOUT_MS = 20_000L
    const val RETRY_DELAY_MS = 1_200L
    const val ACTIVITY_COUNT = 4
    const val DEFAULT_UNIT = "عدد"

    val PROJECTS = listOf("کیلان", "آبسرد")
    val FOREMEN = listOf(
        "مسعود یعقوبی",
        "مهدی موسوی",
        "امیر نوری",
        "صادق موسوی",
        "مجتبی موسوی",
        "احمد موسوی"
    )
    val APPRENTICES = listOf(
        "مصطفی موسوی",
        "دلاور حسینی",
        "رمضان زارعی",
        "حامد"
    )
    val UNITS = listOf("متر", "ساعت", "عدد", "کیلوگرم", "متر مربع")
    val ACTIVITY_LABELS = listOf(
        "فعالیت اول",
        "فعالیت دوم",
        "فعالیت سوم",
        "فعالیت چهارم"
    )
}
