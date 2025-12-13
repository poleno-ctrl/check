package com.example.analysis.infrastructure.config

import com.example.analysis.application.AnalyzeSubmissionUseCase
import com.example.analysis.application.GetAssignmentReportsUseCase
import com.example.analysis.domain.ReportRepositoryPort
import com.example.analysis.domain.SubmissionProviderPort
import com.example.analysis.domain.WordCloudGeneratorPort
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration

@Configuration
class UseCaseConfiguration {

    @Bean
    fun analyzeSubmissionUseCase(
        provider: SubmissionProviderPort,
        repository: ReportRepositoryPort,
        wordCloudGenerator: WordCloudGeneratorPort
    ) = AnalyzeSubmissionUseCase(provider, repository, wordCloudGenerator)

    @Bean
    fun getAssignmentReportsUseCase(
        repository: ReportRepositoryPort
    ) = GetAssignmentReportsUseCase(repository)
}