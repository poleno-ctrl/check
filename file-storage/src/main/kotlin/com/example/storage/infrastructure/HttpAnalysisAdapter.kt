package com.example.storage.infrastructure

import com.example.storage.domain.AnalysisNotificationPort
import com.example.storage.domain.exception.AnalysisServiceUnavailableException
import com.example.storage.infrastructure.dto.AnalysisRequestDto
import org.slf4j.LoggerFactory
import org.springframework.beans.factory.annotation.Value
import org.springframework.stereotype.Component
import org.springframework.web.client.RestClient

@Component
class HttpAnalysisAdapter(
    @Value("\${analysis.service.url}") private val analysisServiceUrl: String
) : AnalysisNotificationPort {

    private val logger = LoggerFactory.getLogger(HttpAnalysisAdapter::class.java)
    private val restClient = RestClient.create()

    override fun notifyAnalysisSystem(submissionId: Long) {
        try {
            restClient.post()
                .uri("$analysisServiceUrl/analysis")
                .body(AnalysisRequestDto(submissionId))
                .retrieve()
                .toBodilessEntity()

            logger.info("Successfully triggered analysis for submission $submissionId")

        } catch (e: Exception) {
            logger.error("Failed to trigger analysis for $submissionId: ${e.message}")
            throw AnalysisServiceUnavailableException("Analysis service is unreachable")
        }
    }
}