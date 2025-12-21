package com.example.documentstore.service

import com.example.documentstore.model.DocumentGroup
import com.example.documentstore.repository.DocumentGroupRepository
import org.springframework.stereotype.Service
import java.time.LocalDateTime

@Service
class DocumentGroupService(private val documentGroupRepository: DocumentGroupRepository) {

    /**
     * Create a new document group
     */
    fun createGroup(group: DocumentGroup): DocumentGroup {
        group.createdAt = LocalDateTime.now()
        group.updatedAt = LocalDateTime.now()
        return documentGroupRepository.save(group)
    }

    /**
     * Retrieve a group by ID
     */
    fun getGroupById(id: String): DocumentGroup? {
        return documentGroupRepository.findById(id).orElse(null)
    }

    /**
     * Retrieve all groups
     */
    fun getAllGroups(): List<DocumentGroup> {
        return documentGroupRepository.findAll()
    }

    /**
     * Retrieve groups by name
     */
    fun getGroupsByName(name: String): List<DocumentGroup> {
        return documentGroupRepository.findByName(name)
    }

    /**
     * Update a group
     */
    fun updateGroup(id: String, updates: Map<String, Any>): DocumentGroup? {
        val existingGroup = documentGroupRepository.findById(id).orElse(null) ?: return null
        
        updates.forEach { (key, value) ->
            when (key) {
                "name" -> existingGroup.name = value as? String
                "description" -> existingGroup.description = value as? String
            }
        }
        
        existingGroup.updatedAt = LocalDateTime.now()
        return documentGroupRepository.save(existingGroup)
    }

    /**
     * Delete a group by ID
     */
    fun deleteGroup(id: String) {
        documentGroupRepository.deleteById(id)
    }
}
