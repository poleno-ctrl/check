package com.example.analysis.application

import com.example.analysis.domain.entity.PlagiarismReport
import com.example.analysis.domain.ReportRepositoryPort

class GetAssignmentReportsUseCase(
    private val reportRepository: ReportRepositoryPort
) {
    fun execute(assignment: String): List<PlagiarismReport> {
        return reportRepository.findByAssignment(assignment)
    }
}