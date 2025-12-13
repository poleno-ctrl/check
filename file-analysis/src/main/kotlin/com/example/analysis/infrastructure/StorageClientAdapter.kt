package com.example.analysis.infrastructure

import com.example.analysis.domain.entity.SubmissionContent
import com.example.analysis.domain.SubmissionProviderPort
import com.example.analysis.domain.exception.EmptyFileException
import com.example.analysis.domain.exception.StorageServiceUnavailableException
import com.example.analysis.domain.exception.SubmissionNotFoundException
import org.springframework.beans.factory.annotation.Value
import org.springframework.http.HttpStatus
import org.springframework.stereotype.Component
import org.springframework.web.client.HttpClientErrorException
import org.springframework.web.client.HttpServerErrorException
import org.springframework.web.client.ResourceAccessException
import org.springframework.web.client.RestClient

private data class ExternalSubmissionDto(val id: Long, val studentName: String, val assignment: String)

@Component
class StorageClientAdapter(
    @Value("\${service.storage-url}") private val storageUrl: String
) : SubmissionProviderPort {

    private val restClient = RestClient.create()

    override fun fetchSubmission(submissionId: Long): SubmissionContent {
        try {
            val info = restClient.get()
                .uri("$storageUrl/files/$submissionId/info")
                .retrieve()
                .body(ExternalSubmissionDto::class.java)
                ?: throw SubmissionNotFoundException(submissionId)

            val bytes = restClient.get()
                .uri("$storageUrl/files/$submissionId/upload")
                .retrieve()
                .body(ByteArray::class.java)

            if (bytes == null || bytes.isEmpty()) {
                throw EmptyFileException(submissionId)
            }

            return SubmissionContent(
                id = info.id,
                studentName = info.studentName,
                assignment = info.assignment,
                content = bytes
            )

        } catch (ex: HttpClientErrorException) {
            if (ex.statusCode == HttpStatus.NOT_FOUND) {
                throw SubmissionNotFoundException(submissionId)
            }
            throw StorageServiceUnavailableException("Storage service returned client error: ${ex.statusCode}")

        } catch (ex: HttpServerErrorException) {
            throw StorageServiceUnavailableException("Storage service internal error: ${ex.statusCode}")

        } catch (ex: ResourceAccessException) {
            throw StorageServiceUnavailableException("Storage service is unreachable: ${ex.message}")

        } catch (ex: Exception) {
            throw StorageServiceUnavailableException("Unknown error while fetching submission: ${ex.message}")
        }
    }
}