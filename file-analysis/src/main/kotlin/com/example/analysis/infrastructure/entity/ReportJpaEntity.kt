package com.example.analysis.infrastructure.entity

import jakarta.persistence.Entity
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.Table
import java.time.LocalDateTime

@Entity
@Table(name = "reports")
class ReportJpaEntity(
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long? = null,
    val submissionId: Long = 0,
    val assignment: String = "",
    val studentName: String = "",
    val contentHash: String = "",
    val isPlagiarism: Boolean = false,
    val originalSubmissionId: Long? = null,
    val wordCloudImageUrl: String = "",
    val checkedAt: LocalDateTime = LocalDateTime.now()
) {
    constructor() : this(null)
}
