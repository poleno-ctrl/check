package com.example.analysis.domain.entity

import java.time.LocalDateTime

data class PlagiarismReport(
    val id: Long? = null,
    val submissionId: Long,
    val assignment: String,
    val studentName: String,
    val contentHash: String,
    val isPlagiarism: Boolean,
    val originalSubmissionId: Long? = null,
    val wordCloudImageUrl: String,
    val checkedAt: LocalDateTime = LocalDateTime.now()
)