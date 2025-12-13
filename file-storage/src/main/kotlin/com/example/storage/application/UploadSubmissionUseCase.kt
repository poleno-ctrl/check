package com.example.storage.application

import com.example.storage.domain.AnalysisNotificationPort
import com.example.storage.domain.FileStoragePort
import com.example.storage.domain.entity.Submission
import com.example.storage.domain.SubmissionRepositoryPort
import java.io.InputStream

class UploadSubmissionUseCase(
    private val repository: SubmissionRepositoryPort,
    private val fileStorage: FileStoragePort,
    private val analysisPort: AnalysisNotificationPort
) {
    fun execute(student: String, assignment: String, fileName: String, content: InputStream): Submission {
        val savedPath = fileStorage.save(content, fileName)

        val submission = Submission(
            studentName = student,
            assignment = assignment,
            filePath = savedPath
        )
        val savedSubmission = repository.save(submission)

        savedSubmission.id?.let {
            analysisPort.notifyAnalysisSystem(it)
        }

        return savedSubmission
    }
}