package com.example.analysis.presentation

import com.example.analysis.domain.exception.EmptyFileException
import com.example.analysis.domain.exception.StorageServiceUnavailableException
import com.example.analysis.domain.exception.SubmissionNotFoundException
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.RestControllerAdvice
import java.time.LocalDateTime

data class ErrorResponse(
    val status: Int,
    val error: String,
    val message: String,
    val timestamp: LocalDateTime = LocalDateTime.now()
)

@RestControllerAdvice
class GlobalExceptionHandler {

    @ExceptionHandler(SubmissionNotFoundException::class)
    fun handleNotFound(e: SubmissionNotFoundException): ResponseEntity<ErrorResponse> {
        val status = HttpStatus.NOT_FOUND
        return ResponseEntity
            .status(status)
            .body(ErrorResponse(status.value(), "Not Found", e.message ?: "Resource not found"))
    }

    @ExceptionHandler(StorageServiceUnavailableException::class)
    fun handleStorageError(e: StorageServiceUnavailableException): ResponseEntity<ErrorResponse> {
        val status = HttpStatus.SERVICE_UNAVAILABLE
        return ResponseEntity
            .status(status)
            .body(ErrorResponse(status.value(), "Dependency Failure", e.message ?: "Storage service unavailable"))
    }

    @ExceptionHandler(EmptyFileException::class)
    fun handleEmptyFile(e: EmptyFileException): ResponseEntity<ErrorResponse> {
        val status = HttpStatus.UNPROCESSABLE_ENTITY
        return ResponseEntity
            .status(status)
            .body(ErrorResponse(status.value(), "Invalid Content", e.message ?: "File content is empty"))
    }

    @ExceptionHandler(Exception::class)
    fun handleGeneral(e: Exception): ResponseEntity<ErrorResponse> {
        val status = HttpStatus.INTERNAL_SERVER_ERROR
        return ResponseEntity
            .status(status)
            .body(ErrorResponse(status.value(), "Internal Server Error", e.message ?: "An unexpected error occurred"))
    }
}