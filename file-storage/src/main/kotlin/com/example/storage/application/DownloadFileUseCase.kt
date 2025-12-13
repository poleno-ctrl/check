package com.example.storage.application

import com.example.storage.domain.entity.FileContent
import com.example.storage.domain.FileStoragePort
import com.example.storage.domain.SubmissionRepositoryPort
import com.example.storage.domain.exception.SubmissionNotFoundException

class DownloadFileUseCase(
    private val repository: SubmissionRepositoryPort,
    private val fileStorage: FileStoragePort
) {
    fun execute(submissionId: Long): FileContent {
        val submission = repository.findById(submissionId)
            ?: throw SubmissionNotFoundException(submissionId)

        return fileStorage.load(submission.filePath)
    }
}