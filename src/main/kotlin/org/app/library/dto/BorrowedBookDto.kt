package org.app.library.dto

import java.time.LocalDateTime

data class BorrowedBookDto(
    val issueId: Long,
    val bookId: Long,
    val studentId: String,
    val dateIssued: LocalDateTime?,
    val expectedDate: LocalDateTime?,
    val returnDate: LocalDateTime?,
    val title: String,
    val author: String,
    val isbn: String,
    val borrowed: Boolean
)
