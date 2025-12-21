package com.example.documentstore.service

import com.example.documentstore.model.DocumentRecord
import com.example.documentstore.repository.DocumentRepository
import org.springframework.data.mongodb.core.MongoTemplate
import org.springframework.data.mongodb.core.query.Criteria
import org.springframework.data.mongodb.core.query.Query
import org.springframework.data.mongodb.core.query.Update
import org.springframework.stereotype.Service

@Service
class DocumentService(
    private val documentRepository: DocumentRepository,
    private val mongoTemplate: MongoTemplate
) {

    /**
     * Store a new document in MongoDB
     */
    fun saveDocument(document: DocumentRecord): DocumentRecord {
        return documentRepository.save(document)
    }

    /**
     * Retrieve a document by its ID (primary key)
     */
    fun getDocumentById(id: String): DocumentRecord? {
        return documentRepository.findById(id).orElse(null)
    }

    /**
     * Retrieve documents by category (non-key attribute)
     */
    fun getDocumentsByCategory(category: String): List<DocumentRecord> {
        return documentRepository.findByCategory(category)
    }

    /**
     * Delete a document by ID
     */
    fun deleteDocument(id: String) {
        documentRepository.deleteById(id)
    }

    /**
     * Get all documents
     */
    fun getAllDocuments(): List<DocumentRecord> {
        return documentRepository.findAll()
    }

    /**
     * Search documents by an arbitrary dot-notated property path (supports nested properties)
     * Example: path="content.title" value="My Title"
     */
    fun searchByPath(path: String, value: Any): List<DocumentRecord> {
        val criteria = Criteria.where(path).`is`(value)
        val query = Query.query(criteria)
        return mongoTemplate.find(query, DocumentRecord::class.java)
    }

    /**
     * Find documents where tags array contains any of the specified tags
     */
    fun getDocumentsByTags(tags: Array<String>): List<DocumentRecord> {
        return documentRepository.findByTagsIn(tags)
    }

    /**
     * Partially update a document by ID using MongoDB update operators.
     * Supports server-side atomic updates without full read-modify-write cycle.
     * Example updates map: { "category": "new-category", "content.title": "New Title" }
     */
    fun partialUpdateDocument(id: String, updates: Map<String, Any>): Boolean {
        val query = Query.query(Criteria.where("_id").`is`(id))
        val update = Update()
        
        for ((key, value) in updates) {
            if (value == null) {
                // If value is null, unset the field
                update.unset(key)
            } else {
                // Otherwise set the field
                update.set(key, value)
            }
        }
        
        val result = mongoTemplate.updateFirst(query, update, DocumentRecord::class.java)
        return result.modifiedCount > 0
    }
}
