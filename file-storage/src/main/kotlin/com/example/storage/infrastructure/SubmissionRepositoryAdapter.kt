package com.example.storage.infrastructure

import com.example.storage.domain.entity.Submission
import com.example.storage.domain.SubmissionRepositoryPort
import com.example.storage.infrastructure.entity.SubmissionEntity
import com.example.storage.infrastructure.repository.JpaSubmissionRepository
import jakarta.persistence.*
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Component
import org.springframework.stereotype.Repository
import java.time.LocalDateTime

@Component
class SubmissionRepositoryAdapter(
    private val jpaRepository: JpaSubmissionRepository
) : SubmissionRepositoryPort {

    override fun save(submission: Submission): Submission {
        val entity = submission.toEntity()
        return jpaRepository.save(entity).toDomain()
    }

    override fun findById(id: Long): Submission? {
        return jpaRepository.findById(id).map { it.toDomain() }.orElse(null)
    }

    private fun Submission.toEntity() = SubmissionEntity(
        id = this.id,
        studentName = this.studentName,
        assignment = this.assignment,
        filePath = this.filePath,
        submittedAt = this.submittedAt
    )

    private fun SubmissionEntity.toDomain() = Submission(
        id = this.id,
        studentName = this.studentName,
        assignment = this.assignment,
        filePath = this.filePath,
        submittedAt = this.submittedAt
    )
}