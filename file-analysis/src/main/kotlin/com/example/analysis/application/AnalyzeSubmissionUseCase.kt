package com.example.analysis.application

import com.example.analysis.domain.entity.PlagiarismReport
import com.example.analysis.domain.ReportRepositoryPort
import com.example.analysis.domain.SubmissionProviderPort
import com.example.analysis.domain.WordCloudGeneratorPort
import java.security.MessageDigest

class AnalyzeSubmissionUseCase(
    private val submissionProvider: SubmissionProviderPort,
    private val reportRepository: ReportRepositoryPort,
    private val wordCloudGenerator: WordCloudGeneratorPort
) {
    fun execute(submissionId: Long): PlagiarismReport {
        val submission = submissionProvider.fetchSubmission(submissionId)

        val wordCloudUrl = wordCloudGenerator.generate(submission.content)

        val hash = calculateHash(submission.content)

        val existingReport = reportRepository.findPotentialDuplicate(
            assignment = submission.assignment,
            contentHash = hash
        )

        val isPlagiarism = existingReport != null && existingReport.studentName != submission.studentName
        val originalId = if (isPlagiarism) existingReport?.submissionId else null

        val newReport = PlagiarismReport(
            submissionId = submission.id,
            assignment = submission.assignment,
            studentName = submission.studentName,
            contentHash = hash,
            isPlagiarism = isPlagiarism,
            originalSubmissionId = originalId,
            wordCloudImageUrl = wordCloudUrl
        )

        return reportRepository.save(newReport)
    }

    private fun calculateHash(bytes: ByteArray): String {
        val digest = MessageDigest.getInstance("SHA-256")
        return digest.digest(bytes).joinToString("") { "%02x".format(it) }
    }
}