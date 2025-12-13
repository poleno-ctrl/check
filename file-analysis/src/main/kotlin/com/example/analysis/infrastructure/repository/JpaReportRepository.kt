package com.example.analysis.infrastructure.repository

import com.example.analysis.infrastructure.entity.ReportJpaEntity
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository

@Repository
interface JpaReportRepository : JpaRepository<ReportJpaEntity, Long> {
    fun findByAssignment(assignment: String): List<ReportJpaEntity>

    fun findFirstByAssignmentAndContentHash(assignment: String, contentHash: String): ReportJpaEntity?
}