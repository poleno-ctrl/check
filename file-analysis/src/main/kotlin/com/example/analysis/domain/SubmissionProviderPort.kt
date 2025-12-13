package com.example.analysis.domain

import com.example.analysis.domain.entity.SubmissionContent

interface SubmissionProviderPort {
    fun fetchSubmission(submissionId: Long): SubmissionContent
}