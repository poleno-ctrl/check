package com.example.storage.domain.entity

import java.io.InputStream

data class FileContent(
    val fileName: String,
    val inputStream: InputStream,
    val size: Long? = null
)