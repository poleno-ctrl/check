package com.example.storage.infrastructure.entity

import jakarta.persistence.Entity
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.Table
import java.time.LocalDateTime

@Entity
@Table(name = "submissions")
class SubmissionEntity(
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long? = null,
    val studentName: String = "",
    val assignment: String = "",
    val filePath: String = "",
    val submittedAt: LocalDateTime = LocalDateTime.now()
) {
    constructor() : this(null)
}
