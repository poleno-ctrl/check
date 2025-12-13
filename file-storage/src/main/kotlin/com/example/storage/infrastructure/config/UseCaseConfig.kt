package com.example.storage.infrastructure.config

import com.example.storage.application.DownloadFileUseCase
import com.example.storage.application.GetSubmissionInfoUseCase
import com.example.storage.application.UploadSubmissionUseCase
import com.example.storage.domain.AnalysisNotificationPort
import com.example.storage.domain.FileStoragePort
import com.example.storage.domain.SubmissionRepositoryPort
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration

@Configuration
class UseCaseConfig {

    @Bean
    fun uploadSubmissionUseCase(
        repo: SubmissionRepositoryPort,
        storage: FileStoragePort,
        analysis: AnalysisNotificationPort
    ) = UploadSubmissionUseCase(repo, storage, analysis)

    @Bean
    fun getSubmissionInfoUseCase(repo: SubmissionRepositoryPort)
            = GetSubmissionInfoUseCase(repo)

    @Bean
    fun downloadFileUseCase(repo: SubmissionRepositoryPort, storage: FileStoragePort)
            = DownloadFileUseCase(repo, storage)
}