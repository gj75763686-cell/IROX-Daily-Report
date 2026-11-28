package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "sent_reports")
data class SentReportEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val submissionId: String,
    val submittedAtEpochMs: Long,
    val project: String,
    val foreman: String,
    val startTime: String,
    val endTime: String,
    val apprenticeCount: Int,
    val activityCount: Int,
    val payloadJson: String
)
