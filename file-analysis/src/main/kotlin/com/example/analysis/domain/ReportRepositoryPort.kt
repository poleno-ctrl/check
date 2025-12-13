package com.example.analysis.domain

import com.example.analysis.domain.entity.PlagiarismReport

interface ReportRepositoryPort {
    fun save(report: PlagiarismReport): PlagiarismReport
    fun findByAssignment(assignment: String): List<PlagiarismReport>
    fun findPotentialDuplicate(assignment: String, contentHash: String): PlagiarismReport?
}