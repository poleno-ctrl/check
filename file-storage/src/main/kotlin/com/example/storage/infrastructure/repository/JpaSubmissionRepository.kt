package com.example.storage.infrastructure.repository

import com.example.storage.infrastructure.entity.SubmissionEntity
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository

@Repository
interface JpaSubmissionRepository : JpaRepository<SubmissionEntity, Long>