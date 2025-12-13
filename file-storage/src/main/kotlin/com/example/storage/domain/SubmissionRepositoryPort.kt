package com.example.storage.domain

import com.example.storage.domain.entity.Submission

interface SubmissionRepositoryPort {
    fun save(submission: Submission): Submission
    fun findById(id: Long): Submission?
}