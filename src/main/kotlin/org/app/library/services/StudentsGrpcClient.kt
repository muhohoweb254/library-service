package org.app.library.services

import net.devh.boot.grpc.client.inject.GrpcClient
import org.app.grpc.*
import org.app.library.dto.StudentExistsResponse
import org.springframework.stereotype.Service
import java.util.UUID

@Service
class StudentsGrpcClient {

    @GrpcClient("students-service")
    private lateinit var studentStub: StudentServiceGrpc.StudentServiceBlockingStub

    fun getStudentByAdmNo(admNo: String): StudentResponse {
        val request = AdmNoRequest.newBuilder()
            .setAdmNo(admNo)
            .build()

        return studentStub.getStudentByAdmNo(request)
    }

    fun studentExists(admNo: String): Boolean {
        val request = AdmNoRequest.newBuilder()
            .setAdmNo(admNo)
            .build()

        return studentStub.studentExists(request).exists
    }

    fun getAllStudents(): MutableList<StudentResponse> {
        val request = EmptyRequest.newBuilder().build()
        val students = mutableListOf<StudentResponse>()

        val responseIterator = studentStub.getAllStudents(request)
        responseIterator.forEach { student ->
            students.add(student)
        }
        return students
    }

    fun getAllStudents(onStudentReceived: (StudentResponse) -> Unit) {
        val request = EmptyRequest.newBuilder().build()
        val responseIterator = studentStub.getAllStudents(request)

        responseIterator.forEach { student ->
            onStudentReceived(student)
        }
    }

    fun getStudentById(studentId: UUID): StudentResponse? {
        return try {
            val request = StudentIdRequest.newBuilder()
                .setId(studentId.toString())
                .build()

            studentStub.getStudentById(request)
        } catch (e: Exception) {
            null
        }
    }

    fun getStudentsByIds(studentIds: List<UUID>): List<StudentResponse> {
        return try {
            val request = StudentIdsRequest.newBuilder()
                .addAllIds(studentIds.map { it.toString() })
                .build()

            studentStub.getStudentsByIds(request).studentsList
        } catch (e: Exception) {
            emptyList()
        }
    }
}