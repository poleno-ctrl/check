package com.example.storage.presentation

import com.example.storage.application.DownloadFileUseCase
import com.example.storage.application.GetSubmissionInfoUseCase
import com.example.storage.application.UploadSubmissionUseCase
import com.example.storage.domain.entity.Submission
import org.springframework.core.io.InputStreamResource
import org.springframework.core.io.Resource
import org.springframework.http.HttpHeaders
import org.springframework.http.HttpStatus
import org.springframework.http.MediaType
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*
import org.springframework.web.multipart.MultipartFile

data class SubmissionResponseDto(val id: Long, val studentName: String, val assignment: String)

@RestController
@RequestMapping("/files")
class SubmissionController(
    private val uploadUseCase: UploadSubmissionUseCase,
    private val getInfoUseCase: GetSubmissionInfoUseCase,
    private val downloadUseCase: DownloadFileUseCase
) {

    @PostMapping(consumes = [MediaType.MULTIPART_FORM_DATA_VALUE])
    @ResponseStatus(HttpStatus.CREATED)
    fun upload(
        @RequestParam("file") file: MultipartFile,
        @RequestParam("student") student: String,
        @RequestParam("assignment") assignment: String
    ): SubmissionResponseDto {
        val submission = uploadUseCase.execute(
            student = student,
            assignment = assignment,
            fileName = file.originalFilename ?: "unknown",
            content = file.inputStream
        )
        return submission.toDto()
    }

    @GetMapping("/{id}/info")
    fun getInfo(@PathVariable id: Long): SubmissionResponseDto {
        val submission = getInfoUseCase.execute(id)
        return submission.toDto()
    }

    @GetMapping("/{id}/upload")
    fun download(@PathVariable id: Long): ResponseEntity<Resource> {
        val fileContent = downloadUseCase.execute(id)

        val resource = InputStreamResource(fileContent.inputStream)

        return ResponseEntity.ok()
            .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"${fileContent.fileName}\"")
            .contentType(MediaType.APPLICATION_OCTET_STREAM)
            .contentLength(fileContent.size ?: -1)
            .body(resource)
    }

    private fun Submission.toDto() = SubmissionResponseDto(
        id = this.id!!,
        studentName = this.studentName,
        assignment = this.assignment
    )
}