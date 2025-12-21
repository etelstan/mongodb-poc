package com.example.documentstore.repository

import com.example.documentstore.model.DocumentRecord
import org.springframework.data.mongodb.repository.MongoRepository
import org.springframework.data.mongodb.repository.Query
import org.springframework.stereotype.Repository

@Repository
interface DocumentRepository : MongoRepository<DocumentRecord, String> {
    fun findByCategory(category: String): List<DocumentRecord>
    
    /**
     * Find documents where tags array contains any of the specified tags
     */
    @Query("{ 'tags': { \$in: ?0 } }")
    fun findByTagsIn(tags: Array<String>): List<DocumentRecord>
}
