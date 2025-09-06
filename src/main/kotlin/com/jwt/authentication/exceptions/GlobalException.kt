package com.jwt.authentication.exceptions
import com.jwt.authentication.exceptions.throwableExceptions.ServiceException
import org.slf4j.LoggerFactory
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.RestControllerAdvice

@RestControllerAdvice
class GlobalExceptionHandler  {
    private val logger = LoggerFactory.getLogger(this::class.java)

    @ExceptionHandler(ServiceException::class)
    fun handleCustomException(ex: ServiceException): ResponseEntity<ErrorResponse> {
        logger.warn("CustomException caught: ${ex.message}")
        val response = ErrorResponse(
            status = ex.status.value(),
            message = ex.message
        )
        return ResponseEntity(response, ex.status)
    }

    @ExceptionHandler(Exception::class)
    fun handleGenericException(ex: Exception): ResponseEntity<ErrorResponse> {
        logger.error("Unhandled Exception: ", ex)
        val response = ErrorResponse(
            status = HttpStatus.INTERNAL_SERVER_ERROR.value(),
            message = "An unexpected error occurred"
        )
        return ResponseEntity(response, HttpStatus.INTERNAL_SERVER_ERROR)
    }
}


data class ErrorResponse(
    val status:Int,
    val message: String,

    )
