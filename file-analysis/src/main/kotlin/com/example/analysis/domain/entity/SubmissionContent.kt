package com.example.analysis.domain.entity

data class SubmissionContent(
    val id: Long,
    val studentName: String,
    val assignment: String,
    val content: ByteArray
) {
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (javaClass != other?.javaClass) return false
        other as SubmissionContent
        return id == other.id
    }
    override fun hashCode(): Int = id.hashCode()
}