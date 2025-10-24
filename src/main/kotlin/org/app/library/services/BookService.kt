package org.app.library.services


import org.app.grpc.StudentResponse
import org.app.library.dto.*
import org.app.library.models.Book
import org.app.library.models.BookIssue
import org.app.library.repositories.BookIssueRepository
import org.app.library.repositories.BookRepository
import org.slf4j.LoggerFactory

import org.springframework.data.domain.PageRequest
import org.springframework.stereotype.Service
import java.net.ConnectException
import java.util.*
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable

@Service
class BookService(
    private val bookRepository: BookRepository,
    private val bookIssueRepository: BookIssueRepository,
    private val bookTransactionService: BookTransactionService,
    private val studentsGrpcClient: StudentsGrpcClient
) {


    private val logger = LoggerFactory.getLogger(BookService::class.java)
    fun receiveData(userJson:String){
        try {
//            val objectMapper = jacksonObjectMapper()
        } catch (e: Exception) {
            println(" Error => ${e.message}")
            println("******************************************")
            println("Error deserializing message: $userJson Error => ${e.message}")
        }
    }



    fun saveBook(bookDto: BookDto) {
        val book = Book(
            id = null,
            title = bookDto.bookTitle,
            author = bookDto.bookAuthor,
            isbn = bookDto.bookIsbn,
            borrowed = false
        )
        bookRepository.save(book)
    }


    fun getBooks(page: Int, size: Int): Page<Book> {
        val pageable = PageRequest.of(page, size)
        return bookRepository.findAvailableBooks(pageable)
    }


    fun issueBook(bookIssue: BookIssue) {
        bookIssueRepository.save(bookIssue)
        logger.debug("Book Id : {} ",bookIssue.bookId)
        bookIssue.bookId.let { bookTransactionService.markBookAsBorrowed(it) }
    }

    fun studentExists(admNo: String): StudentExistsResponse {
        val exists = studentsGrpcClient.studentExists(admNo)  // Returns Boolean
        return StudentExistsResponse(exists = exists)  // Wrap in DTO
    }

    fun getStudentByAdmNo(admNo: String): StudentResponse {
        return studentsGrpcClient.getStudentByAdmNo(admNo)
    }

//    fun studentExists(admNo: String): StudentExistsResponse {
//        logger.info("Service Student Exists: {}", admNo)
//        return usersClient.studentExists(admNo) //Client
//    }

//    fun getStudentByAdmNo(admNo: String): UserDto {
//        return usersClient.getUserByAdmNo(admNo)
//    }

    fun bookIsAllocatedTheStudent(
        bookId: String,
        studentId: String
    ): Boolean {
        return bookIssueRepository
            .existsByBookIdAndStudentIdAndReturnDateIsNull(bookId, studentId)
    }

    fun getBookByIsbn(bookIsbn: String): Book {
        return bookRepository.getBookByIsbn(bookIsbn)
    }



    fun existsByIsbnAndBorrowed(isbn: String): Boolean {
        return bookRepository.existsByIsbnAndBorrowedTrue(isbn)
    }

    fun existsByIsbnAndBorrowedNot(isbn: String): Boolean {
        return bookRepository.existsByIsbnAndBorrowedFalse(isbn)
    }



    fun bookIsAvailable(bookId: String): Boolean {
        return bookIssueRepository.existsByBookIdAndReturnDateIsNull(bookId)

    }

    fun findByBookIdAndReturnDateIsNull(string: String): BookIssue {
        return bookIssueRepository.findByBookIdAndReturnDateIsNull(string)
    }

    fun returnBook(student: StudentResponse, book: Book) {
        bookTransactionService.markBookAsReturned(
            student.id.toString(),
            book.id.toString(),
            Date()
        )

        bookTransactionService.markBookAsNotBorrowed(book.isbn)
    }

    fun getBooksAndStudents(): MutableList<BookIssuesDto> {
        val bookIssueDto = mutableListOf<BookIssuesDto>()
        bookIssueRepository.getBooksAndStudents().forEach { dto ->
            if (dto is Array<*>) {
                println("============ $dto  ============")
                val id = dto[0].toString().toLong()
                val title = dto[1].toString()
                val isbn = dto[2].toString()
                val name = dto[3].toString()
                val admNo = dto[4].toString()
                val expectedDate = dto[5]?.toString() // Handle null return date
                val returnDate = dto[5]?.toString() // Handle null return date
                val dateIssued = dto[6].toString()
                val bookIssue = BookIssuesDto(
                    id,
                    title,
                    isbn,
                    name,
                    "Unknown",
                    admNo,
                    expectedDate,
                    returnDate,
                    dateIssued,
                    false
                )
                bookIssueDto.add(bookIssue)
            }
        }

        return bookIssueDto

    }


    fun getBorrowedBooks(pageable: Pageable): Page<BookIssuesDto> {
        val borrowedBooksPage = bookRepository.findBorrowedBooks(pageable)

        return borrowedBooksPage.map { borrowedBook ->
            val student = studentsGrpcClient.getStudentById(
                UUID.fromString(borrowedBook.getStudentId())
            )

            BookIssuesDto(
                id = borrowedBook.getIssueId(),
                title = borrowedBook.getTitle(),
                isbn = borrowedBook.getIsbn(),
                name = student?.name ?: "Unknown",
                studentName = student?.name ?: "Unknown",
                admNno = student?.admNo ?: "Unknown",
                expectedDate = borrowedBook.getExpectedDate()?.toString() ?: "",
                returnDate = borrowedBook.getReturnDate()?.toString() ?: "",
                dateIssued = borrowedBook.getDateIssued()?.toString() ?: "",
                borrowed = borrowedBook.getBorrowed()
            )
        }
    }

    //    @Deprecated("This has been deprecated")
    fun getBooksTransactionsHistory(): MutableList<BookTransactionHistory> {
        val transactionHistory = mutableListOf<BookTransactionHistory>()
        bookIssueRepository.getBooksTransactionsHistory().forEach { dto ->
            if (dto is Array<*>) {
                val name = dto[0].toString()
                val transaction = dto[1].toString().toInt()

                val transactionDto = BookTransactionHistory(
                    name, transaction
                )

                transactionHistory.add(transactionDto)
            }
        }
        return transactionHistory
    }


}