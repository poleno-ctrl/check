package com.example.analysis.domain.exception

open class AnalysisDomainException(message: String) : RuntimeException(message)

class StorageServiceUnavailableException(message: String) : AnalysisDomainException(message)

class SubmissionNotFoundException(id: Long) : AnalysisDomainException("Submission with id $id not found in storage")

class EmptyFileException(id: Long) : AnalysisDomainException("File content for submission $id is empty")