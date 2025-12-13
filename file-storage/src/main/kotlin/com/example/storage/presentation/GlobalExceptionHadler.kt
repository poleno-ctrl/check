package com.example.storage.presentation

import com.example.storage.domain.exception.AnalysisServiceUnavailableException
import com.example.storage.domain.exception.PhysicalFileNotFoundException
import com.example.storage.domain.exception.SubmissionNotFoundException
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
    fun handleNotFound(e: SubmissionNotFoundException) = ResponseEntity
        .status(HttpStatus.NOT_FOUND)
        .body(ErrorResponse(404, "Not Found", e.message ?: ""))

    @ExceptionHandler(PhysicalFileNotFoundException::class)
    fun handlePhysicalMissing(e: PhysicalFileNotFoundException) = ResponseEntity
        .status(HttpStatus.INTERNAL_SERVER_ERROR)
        .body(ErrorResponse(500, "Integrity Error", "Metadata exists but file is missing"))

    @ExceptionHandler(AnalysisServiceUnavailableException::class)
    fun handleAnalysisError(e: AnalysisServiceUnavailableException) = ResponseEntity
        .status(HttpStatus.ACCEPTED)
        .body(ErrorResponse(202, "Analysis Delayed", "File saved, but analysis service unavailable: ${e.message}"))
}