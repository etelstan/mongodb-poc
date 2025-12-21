package com.example.documentstore.service

import com.example.documentstore.dto.PageRequest
import com.example.documentstore.dto.PageResponse
import com.example.documentstore.model.DocumentRecord
import com.example.documentstore.repository.DocumentRepository
import com.fasterxml.jackson.module.kotlin.jacksonObjectMapper
import org.springframework.data.domain.Sort
import org.springframework.data.mongodb.core.MongoTemplate
import org.springframework.data.mongodb.core.query.Criteria
import org.springframework.data.mongodb.core.query.Query
import org.springframework.data.mongodb.core.query.Update
import org.springframework.stereotype.Service
import kotlin.math.ceil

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

    /**
     * Query documents with paging, sorting, and filtering for data grid display.
     * 
     * Parameters:
     * - page: 0-indexed page number
     * - size: page size
     * - sort: field name to sort by (prefix with - for descending, e.g., "-createdAt")
     * - filter: JSON string with filter criteria, e.g., {"category":"sample","tags":"demo"}
     */
    fun getDocumentsForGrid(pageRequest: PageRequest): PageResponse<DocumentRecord> {
        // Build query with filters
        val query = Query()
        
        // Parse and apply filters if provided
        if (!pageRequest.filter.isNullOrBlank()) {
            val mapper = jacksonObjectMapper()
            try {
                @Suppress("UNCHECKED_CAST")
                val filterMap = mapper.readValue(pageRequest.filter, Map::class.java) as Map<String, Any>
                filterMap.forEach { (key, value) ->
                    when {
                        value is String && key == "tags" -> {
                            // Support filtering by single tag
                            query.addCriteria(Criteria.where(key).`in`(value))
                        }
                        value is String && (key == "id" || key == "category" || key == "group") -> {
                            // Exact match for string fields
                            query.addCriteria(Criteria.where(key).`is`(value))
                        }
                        value is List<*> && key == "tags" -> {
                            // Support filtering by multiple tags (any match)
                            query.addCriteria(Criteria.where(key).`in`(value))
                        }
                        else -> {
                            // For other fields, try generic matching
                            query.addCriteria(Criteria.where(key).`is`(value))
                        }
                    }
                }
            } catch (e: Exception) {
                // Invalid filter JSON, ignore and return all documents
            }
        }
        
        // Get total count before paging
        val totalElements = mongoTemplate.count(query, DocumentRecord::class.java)
        
        // Apply sorting
        if (!pageRequest.sort.isNullOrBlank()) {
            val sortField = pageRequest.sort
            val sortOrder = if (sortField.startsWith("-")) {
                // Descending sort
                Sort.Order.desc(sortField.substring(1))
            } else {
                // Ascending sort
                Sort.Order.asc(sortField)
            }
            query.with(Sort.by(sortOrder))
        }
        
        // Apply paging
        val skip = pageRequest.page * pageRequest.size
        query.skip(skip.toLong()).limit(pageRequest.size)
        
        // Execute query
        val content = mongoTemplate.find(query, DocumentRecord::class.java)
        
        // Calculate pagination metadata
        val totalPages = ceil(totalElements.toDouble() / pageRequest.size).toInt()
        val hasNextPage = pageRequest.page < (totalPages - 1)
        val hasPreviousPage = pageRequest.page > 0
        
        return PageResponse(
            content = content,
            page = pageRequest.page,
            size = pageRequest.size,
            totalElements = totalElements,
            totalPages = totalPages,
            hasNextPage = hasNextPage,
            hasPreviousPage = hasPreviousPage
        )
    }
}
