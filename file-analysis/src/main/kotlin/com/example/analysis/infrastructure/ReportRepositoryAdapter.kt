package com.example.analysis.infrastructure

import com.example.analysis.domain.entity.PlagiarismReport
import com.example.analysis.domain.ReportRepositoryPort
import com.example.analysis.infrastructure.entity.ReportJpaEntity
import com.example.analysis.infrastructure.repository.JpaReportRepository
import org.springframework.stereotype.Component

@Component
class ReportRepositoryAdapter(
    private val jpaRepository: JpaReportRepository
) : ReportRepositoryPort {

    override fun save(report: PlagiarismReport): PlagiarismReport {
        val entity = report.toJpa()
        val savedEntity = jpaRepository.save(entity)
        return savedEntity.toDomain()
    }

    override fun findByAssignment(assignment: String): List<PlagiarismReport> {
        return jpaRepository.findByAssignment(assignment).map { it.toDomain() }
    }

    override fun findPotentialDuplicate(assignment: String, contentHash: String): PlagiarismReport? {
        return jpaRepository.findFirstByAssignmentAndContentHash(assignment, contentHash)?.toDomain()
    }

    private fun PlagiarismReport.toJpa() = ReportJpaEntity(
        id = this.id,
        submissionId = this.submissionId,
        assignment = this.assignment,
        studentName = this.studentName,
        contentHash = this.contentHash,
        isPlagiarism = this.isPlagiarism,
        originalSubmissionId = this.originalSubmissionId,
        wordCloudImageUrl = this.wordCloudImageUrl,
        checkedAt = this.checkedAt
    )

    private fun ReportJpaEntity.toDomain() = PlagiarismReport(
        id = this.id,
        submissionId = this.submissionId,
        assignment = this.assignment,
        studentName = this.studentName,
        contentHash = this.contentHash,
        isPlagiarism = this.isPlagiarism,
        originalSubmissionId = this.originalSubmissionId,
        wordCloudImageUrl = this.wordCloudImageUrl,
        checkedAt = this.checkedAt
    )
}