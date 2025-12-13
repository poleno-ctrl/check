package com.example.storage.application

import com.example.storage.domain.entity.Submission
import com.example.storage.domain.SubmissionRepositoryPort
import com.example.storage.domain.exception.SubmissionNotFoundException

class GetSubmissionInfoUseCase(
    private val repository: SubmissionRepositoryPort
) {
    fun execute(id: Long): Submission {
        return repository.findById(id) ?: throw SubmissionNotFoundException(id)
    }
}