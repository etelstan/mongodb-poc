package com.example.documentstore.dto

data class PageRequest(
    val page: Int = 0,           // 0-indexed page number
    val size: Int = 10,          // Page size
    val sort: String? = null,    // Field name to sort by (prefix with - for descending)
    val filter: String? = null   // JSON string of filter criteria: {"category":"sample","tags":["demo"]}
)

data class PageResponse<T>(
    val content: List<T>,        // Page content
    val page: Int,               // Current page number
    val size: Int,               // Page size
    val totalElements: Long,     // Total number of elements
    val totalPages: Int,         // Total number of pages
    val hasNextPage: Boolean,    // Whether there's a next page
    val hasPreviousPage: Boolean // Whether there's a previous page
)
