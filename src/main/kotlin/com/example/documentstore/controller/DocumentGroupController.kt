package com.example.documentstore.controller

import com.example.documentstore.model.DocumentGroup
import com.example.documentstore.service.DocumentGroupService
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/api/groups")
class DocumentGroupController(private val documentGroupService: DocumentGroupService) {

    /**
     * POST endpoint to create a new document group
     */
    @PostMapping
    fun createGroup(@RequestBody group: DocumentGroup): ResponseEntity<DocumentGroup> {
        val savedGroup = documentGroupService.createGroup(group)
        return ResponseEntity.status(HttpStatus.CREATED).body(savedGroup)
    }

    /**
     * GET endpoint to retrieve a group by ID
     */
    @GetMapping("/{id}")
    fun getGroupById(@PathVariable id: String): ResponseEntity<DocumentGroup> {
        val group = documentGroupService.getGroupById(id)
        return if (group != null) {
            ResponseEntity.ok(group)
        } else {
            ResponseEntity.notFound().build()
        }
    }

    /**
     * GET endpoint to retrieve all groups
     */
    @GetMapping
    fun getAllGroups(): ResponseEntity<List<DocumentGroup>> {
        val groups = documentGroupService.getAllGroups()
        return ResponseEntity.ok(groups)
    }

    /**
     * GET endpoint to retrieve groups by name
     */
    @GetMapping("/by-name/{name}")
    fun getGroupsByName(@PathVariable name: String): ResponseEntity<List<DocumentGroup>> {
        val groups = documentGroupService.getGroupsByName(name)
        return ResponseEntity.ok(groups)
    }

    /**
     * PATCH endpoint to update a group
     */
    @PatchMapping("/{id}")
    fun updateGroup(@PathVariable id: String, @RequestBody updates: Map<String, Any>): ResponseEntity<DocumentGroup> {
        val updatedGroup = documentGroupService.updateGroup(id, updates)
        return if (updatedGroup != null) {
            ResponseEntity.ok(updatedGroup)
        } else {
            ResponseEntity.notFound().build()
        }
    }

    /**
     * DELETE endpoint to delete a group by ID
     */
    @DeleteMapping("/{id}")
    fun deleteGroup(@PathVariable id: String): ResponseEntity<Void> {
        documentGroupService.deleteGroup(id)
        return ResponseEntity.noContent().build()
    }
}
