package com.jwt.authentication.exceptions.throwableExceptions

import org.springframework.http.HttpStatus

class ServiceException(
    val status: HttpStatus = HttpStatus.INTERNAL_SERVER_ERROR,
    override val message: String = "Something went wrong"
) : RuntimeException(message)
