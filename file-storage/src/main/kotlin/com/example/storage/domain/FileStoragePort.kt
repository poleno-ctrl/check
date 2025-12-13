package com.example.storage.domain

import com.example.storage.domain.entity.FileContent
import java.io.InputStream

interface FileStoragePort {
    fun save(inputStream: InputStream, originalFileName: String): String

    fun load(filePath: String): FileContent
}