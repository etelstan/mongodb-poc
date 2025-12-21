package com.example.documentstore.controller

import com.example.documentstore.dto.PageRequest
import com.example.documentstore.model.DocumentRecord
import com.example.documentstore.service.DocumentService
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/api/documents")
class DocumentController(private val documentService: DocumentService) {

    /**
     * POST endpoint to store a new JSON document in MongoDB
     * Request body should contain the document with id, content, category, and tags
     */
    @PostMapping
    fun createDocument(@RequestBody document: DocumentRecord): ResponseEntity<DocumentRecord> {
        val savedDocument = documentService.saveDocument(document)
        return ResponseEntity.status(HttpStatus.CREATED).body(savedDocument)
    }

    /**
     * GET endpoint to retrieve a document by its ID (primary key)
     */
    @GetMapping("/{id}")
    fun getDocumentById(@PathVariable id: String): ResponseEntity<DocumentRecord> {
        val document = documentService.getDocumentById(id)
        return if (document != null) {
            ResponseEntity.ok(document)
        } else {
            ResponseEntity.notFound().build()
        }
    }

    /**
     * GET endpoint to retrieve documents by category (non-key attribute)
     */
    @GetMapping("/by-category/{category}")
    fun getDocumentsByCategory(@PathVariable category: String): ResponseEntity<List<DocumentRecord>> {
        val documents = documentService.getDocumentsByCategory(category)
        return ResponseEntity.ok(documents)
    }

    /**
     * GET endpoint to retrieve all documents
     */
    @GetMapping
    fun getAllDocuments(): ResponseEntity<List<DocumentRecord>> {
        val documents = documentService.getAllDocuments()
        return ResponseEntity.ok(documents)
    }

    /**
     * GET endpoint to search documents by arbitrary (possibly nested) property path.
     * Example: GET /api/documents/search?path=content.title&value=Hello
     */
    @GetMapping("/search")
    fun searchByProperty(@RequestParam path: String, @RequestParam value: String): ResponseEntity<List<DocumentRecord>> {
        val documents = documentService.searchByPath(path, value)
        return ResponseEntity.ok(documents)
    }

    /**
     * GET endpoint to retrieve documents by tag(s).
     * Accepts one or more tags and returns documents where tags array contains any of the specified tags.
     * Example: GET /api/documents/by-tags?tags=sample,demo
     */
    @GetMapping("/by-tags")
    fun getDocumentsByTags(@RequestParam tags: String): ResponseEntity<List<DocumentRecord>> {
        val tagArray = tags.split(",").map { it.trim() }.toTypedArray()
        val documents = documentService.getDocumentsByTags(tagArray)
        return ResponseEntity.ok(documents)
    }

    /**
     * PATCH endpoint to partially update a document by ID.
     * Performs server-side atomic update without full read-modify-write cycle.
     * Request body is a map of fields to update: { "category": "new-value", "content.title": "new-title" }
     * To unset/remove a field, pass null as value: { "category": null }
     */
    @PatchMapping("/{id}")
    fun partialUpdateDocument(@PathVariable id: String, @RequestBody updates: Map<String, Any?>): ResponseEntity<Void> {
        val filterNulls = updates.filterValues { it != null }
        val success = documentService.partialUpdateDocument(id, filterNulls as Map<String, Any>)
        return if (success) {
            ResponseEntity.noContent().build()
        } else {
            ResponseEntity.notFound().build()
        }
    }

    /**
     * GET endpoint for data grid display with paging, sorting, and filtering.
     * Query parameters:
     * - page: 0-indexed page number (default: 0)
     * - size: page size (default: 10)
     * - sort: field to sort by (prefix with - for descending, e.g., "-id")
     * - filter: JSON string with filter criteria, e.g., {"category":"sample"}
     * 
     * Examples:
     * GET /api/documents/grid?page=0&size=10
     * GET /api/documents/grid?page=0&size=20&sort=id
     * GET /api/documents/grid?page=0&size=10&sort=-id&filter={"category":"sample"}
     * GET /api/documents/grid?page=0&size=10&filter={"tags":"demo"}
     */
    @GetMapping("/grid")
    fun getDocumentsForGrid(
        @RequestParam(defaultValue = "0") page: Int,
        @RequestParam(defaultValue = "10") size: Int,
        @RequestParam(required = false) sort: String?,
        @RequestParam(required = false) filter: String?
    ): ResponseEntity<Any> {
        val pageRequest = PageRequest(page = page, size = size, sort = sort, filter = filter)
        val result = documentService.getDocumentsForGrid(pageRequest)
        return ResponseEntity.ok(result)
    }

    /**
     * DELETE endpoint to delete a document by ID
     */
    @DeleteMapping("/{id}")
    fun deleteDocument(@PathVariable id: String): ResponseEntity<Void> {
        documentService.deleteDocument(id)
        return ResponseEntity.noContent().build()
    }
}

