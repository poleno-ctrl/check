package com.example.storage.domain

interface AnalysisNotificationPort {
    fun notifyAnalysisSystem(submissionId: Long)
}