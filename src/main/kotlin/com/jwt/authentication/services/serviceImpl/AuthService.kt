package com.jwt.authentication.services.serviceImpl

import com.jwt.authentication.daos.UserDao
import com.jwt.authentication.dtos.LoginReqDto
import com.jwt.authentication.exceptions.throwableExceptions.ServiceException
import com.jwt.authentication.models.UserModel
import com.jwt.authentication.services.otherServices.LoginAttemptService
import com.jwt.authentication.services.services.AuthService
import jakarta.servlet.http.HttpServletRequest
import org.apache.tomcat.util.http.fileupload.impl.InvalidContentTypeException
import org.springframework.http.HttpStatus
import org.springframework.security.core.userdetails.UsernameNotFoundException
import org.springframework.security.crypto.password.PasswordEncoder
import org.springframework.stereotype.Service

@Service
class AuthServiceImpl(private val userDao:UserDao, val passwordEncoder:PasswordEncoder,private val loginAttempService:LoginAttemptService):AuthService{
    override fun login(body: LoginReqDto,request:HttpServletRequest): UserModel {
        // Check if user is blocked first
        if (loginAttempService.isBlocked(request.remoteAddr)) {
            throw ServiceException(
                message = "Account temporarily locked. Please try again later.",
                status = HttpStatus.TOO_MANY_REQUESTS
            )
        }

        val existUser = this.userDao.findByMobile(request.remoteAddr)
            ?: throw ServiceException(
                message = "User not found",
                status = HttpStatus.NOT_FOUND
            ).also {
                // Count invalid username as failed attempt
                loginAttempService.loginFailed(request.remoteAddr)
            }

        if (!passwordEncoder.matches(body.password, existUser.password)) {
            loginAttempService.loginFailed(request.remoteAddr)
            val remaining = LoginAttemptService.MAX_ATTEMPT - loginAttempService.getAttempts(request.remoteAddr)
            throw ServiceException(
                message = "Invalid password. Remaining attempts: $remaining",
                status = HttpStatus.UNAUTHORIZED
            )
        }

        // Successful login - reset attempts
        loginAttempService.loginSucceeded(request.remoteAddr)
        return existUser
    }

}