package com.example.documentstore.repository

import com.example.documentstore.model.DocumentRecord
import org.springframework.data.mongodb.repository.MongoRepository
import org.springframework.stereotype.Repository

@Repository
interface DocumentRepository : MongoRepository<DocumentRecord, String> {
    fun findByCategory(category: String): List<DocumentRecord>
}
