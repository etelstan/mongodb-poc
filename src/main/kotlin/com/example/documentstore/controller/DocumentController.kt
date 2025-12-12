package com.example.documentstore.controller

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
     * DELETE endpoint to delete a document by ID
     */
    @DeleteMapping("/{id}")
    fun deleteDocument(@PathVariable id: String): ResponseEntity<Void> {
        documentService.deleteDocument(id)
        return ResponseEntity.noContent().build()
    }
}
