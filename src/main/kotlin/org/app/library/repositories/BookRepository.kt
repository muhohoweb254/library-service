package org.app.library.repositories
import org.app.library.dto.BorrowedBookDto
import org.app.library.models.Book
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Modifying
import org.springframework.data.jpa.repository.Query
import org.springframework.transaction.annotation.Transactional
import java.time.LocalDateTime

interface BorrowedBookProjection {
    fun getIssueId(): Long
    fun getBookId(): Long
    fun getStudentId(): String
    fun getDateIssued(): LocalDateTime?
    fun getExpectedDate(): LocalDateTime?
    fun getReturnDate(): LocalDateTime?
    fun getTitle(): String
    fun getAuthor(): String
    fun getIsbn(): String
    fun getBorrowed(): Boolean
}

interface BookRepository:JpaRepository<Book,Long>{

    fun getBookByIsbn(isbn:String):Book

    fun existsByIsbnAndBorrowedTrue(isbn: String): Boolean
    fun existsByIsbnAndBorrowedFalse(isbn: String): Boolean

    @Query(
        value = """
        SELECT 
            bi.id AS issueId,
            bi.book_id AS bookId,
            bi.student_id AS studentId,
            bi.date_issued AS dateIssued,
            bi.expected_date AS expectedDate,
            bi.return_date AS returnDate,
            b.title AS title,
            b.author AS author,
            b.isbn AS isbn,
            b.borrowed AS borrowed
        FROM 
            book_issues bi
        JOIN 
            books b ON CAST(bi.book_id AS BIGINT) = b.id
        WHERE 
            bi.return_date IS NULL
        ORDER BY 
            bi.date_issued DESC
    """,
        nativeQuery = true
    )
    fun findBorrowedBooks(pageable: Pageable): Page<BorrowedBookProjection>

    // Add this query to fetch books where borrowed = false
    @Query("SELECT b FROM Book b WHERE b.borrowed = false")
    fun findAvailableBooks(pageable: Pageable): Page<Book>

    @Modifying
    @Transactional
    @Query("UPDATE Book b SET b.borrowed = true WHERE b.id = :bookId")
    fun markBookAsBorrowed(bookId: String): Int

    override fun findAll(pageable: Pageable): Page<Book>
}