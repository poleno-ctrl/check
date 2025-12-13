package com.example.storage.domain.entity

import java.time.LocalDateTime

data class Submission(
    val studentName: String,
    val assignment: String,
    val filePath: String,
    val submittedAt: LocalDateTime = LocalDateTime.now(),
    val id: Long? = null
)