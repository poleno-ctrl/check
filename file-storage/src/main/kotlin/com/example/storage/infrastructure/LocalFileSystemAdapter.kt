package com.example.storage.infrastructure

import com.example.storage.domain.entity.FileContent
import com.example.storage.domain.FileStoragePort
import com.example.storage.domain.exception.FileStorageException
import com.example.storage.domain.exception.PhysicalFileNotFoundException
import org.springframework.beans.factory.annotation.Value
import org.springframework.stereotype.Component
import java.io.File
import java.io.FileInputStream
import java.io.InputStream
import java.nio.file.Files
import java.nio.file.Paths
import java.nio.file.StandardCopyOption
import java.util.UUID

@Component
class LocalFileSystemAdapter(
    @Value("\${file.upload-dir:./uploads}") private val uploadDir: String
) : FileStoragePort {

    init {
        Files.createDirectories(Paths.get(uploadDir))
    }

    override fun save(inputStream: InputStream, originalFileName: String): String {
        try {
            val fileName = "${UUID.randomUUID()}_${originalFileName}"
            val targetPath = Paths.get(uploadDir, fileName)

            Files.copy(inputStream, targetPath, StandardCopyOption.REPLACE_EXISTING)

            return targetPath.toAbsolutePath().toString()
        } catch (e: Exception) {
            throw FileStorageException("Failed to save file: ${e.message}")
        }
    }

    override fun load(filePath: String): FileContent {
        val file = File(filePath)
        if (!file.exists()) {
            throw PhysicalFileNotFoundException(filePath)
        }

        return FileContent(
            fileName = file.name,
            inputStream = FileInputStream(file),
            size = file.length()
        )
    }
}