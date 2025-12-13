package com.example.storage.domain.exception

sealed class StorageDomainException(message: String) : RuntimeException(message)

class SubmissionNotFoundException(id: Long) : StorageDomainException("Submission with id $id not found")
class PhysicalFileNotFoundException(path: String) : StorageDomainException("Physical file not found at path: $path")
class FileStorageException(message: String) : StorageDomainException(message)
class AnalysisServiceUnavailableException(message: String) : StorageDomainException(message)