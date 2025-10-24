package org.app.library.dto

data class BookIssuesDto(
    val id: Long,
    val title: String,
    val isbn: String,
    val name: String,
    val studentName: String,
    val admNno: String,
    val expectedDate: String?,
    val returnDate: String?,
    val dateIssued: String,
    val borrowed: Boolean,
)