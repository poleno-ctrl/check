package com.example.analysis.domain

interface WordCloudGeneratorPort {
    fun generate(content: ByteArray): String
}
