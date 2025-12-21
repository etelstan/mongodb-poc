package com.example.documentstore.model

import org.springframework.data.annotation.Id
import org.springframework.data.mongodb.core.mapping.Document
import com.fasterxml.jackson.annotation.JsonAnySetter
import com.fasterxml.jackson.annotation.JsonAnyGetter

@Document(collection = "documents")
data class DocumentRecord(
    @Id
    var id: String? = null,
    var content: Map<String, Any>? = null,
    var category: String? = null,
    var tags: Array<String>? = null,
    var group: String? = null  // Reference to parent DocumentGroup by ID
) {
    // Map to hold arbitrary top-level properties
    @JsonAnySetter
    @JsonAnyGetter
    private val additionalProperties: MutableMap<String, Any> = mutableMapOf()

    // Allow setting arbitrary properties
    fun setProperty(key: String, value: Any) {
        additionalProperties[key] = value
    }

    // Allow getting arbitrary properties
    fun getProperty(key: String): Any? {
        return additionalProperties[key]
    }

    // Get all additional properties
    fun getAdditionalProperties(): Map<String, Any> {
        return additionalProperties.toMap()
    }

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (javaClass != other?.javaClass) return false

        other as DocumentRecord

        if (id != other.id) return false
        if (content != other.content) return false
        if (category != other.category) return false
        if (!tags.contentEquals(other.tags)) return false
        if (group != other.group) return false
        if (additionalProperties != other.additionalProperties) return false

        return true
    }

    override fun hashCode(): Int {
        var result = id?.hashCode() ?: 0
        result = 31 * result + (content?.hashCode() ?: 0)
        result = 31 * result + (category?.hashCode() ?: 0)
        result = 31 * result + (tags?.contentHashCode() ?: 0)
        result = 31 * result + (group?.hashCode() ?: 0)
        result = 31 * result + additionalProperties.hashCode()
        return result
    }
}
