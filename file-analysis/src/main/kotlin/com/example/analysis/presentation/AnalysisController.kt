package com.example.analysis.presentation

import com.example.analysis.application.AnalyzeSubmissionUseCase
import com.example.analysis.application.GetAssignmentReportsUseCase
import com.example.analysis.domain.entity.PlagiarismReport
import org.springframework.web.bind.annotation.*

data class AnalyzeRequestDto(val submissionId: Long)

data class ReportResponseDto(
    val submissionId: Long,
    val isPlagiarism: Boolean,
    val assignment: String,
    val wordCloudImageUrl: String,
    val originalId: Long?
)

@RestController
@RequestMapping("/analysis")
class AnalysisController(
    private val analyzeUseCase: AnalyzeSubmissionUseCase,
    private val getReportsUseCase: GetAssignmentReportsUseCase
) {

    @PostMapping
    fun startAnalysis(@RequestBody request: AnalyzeRequestDto): ReportResponseDto {
        val domainReport = analyzeUseCase.execute(request.submissionId)
        return domainReport.toDto()
    }

    @GetMapping("/reports/{assignment}")
    fun getReports(@PathVariable assignment: String): List<ReportResponseDto> {
        return getReportsUseCase.execute(assignment).map { it.toDto() }
    }

    private fun PlagiarismReport.toDto() = ReportResponseDto(
        submissionId = this.submissionId,
        isPlagiarism = this.isPlagiarism,
        assignment = this.assignment,
        wordCloudImageUrl = this.wordCloudImageUrl,
        originalId = this.originalSubmissionId
    )
}