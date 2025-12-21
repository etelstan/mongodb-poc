package com.example.documentstore.repository

import com.example.documentstore.model.DocumentGroup
import org.springframework.data.mongodb.repository.MongoRepository
import org.springframework.stereotype.Repository

@Repository
interface DocumentGroupRepository : MongoRepository<DocumentGroup, String> {
    fun findByName(name: String): List<DocumentGroup>
}
