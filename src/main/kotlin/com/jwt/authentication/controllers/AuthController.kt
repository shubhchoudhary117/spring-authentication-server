package com.jwt.authentication.controllers

import com.jwt.authentication.dtos.LoginReqDto
import com.jwt.authentication.dtos.LoginResModal
import com.jwt.authentication.exceptions.throwableExceptions.ServiceException
import com.jwt.authentication.security.Jwt.JwtUtil
import com.jwt.authentication.services.otherServices.LoginAttemptService
import com.jwt.authentication.services.services.AuthService
import jakarta.servlet.http.HttpServletRequest
import org.apache.tomcat.websocket.AuthenticationException
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.CrossOrigin
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/v1/auth")
@CrossOrigin("*")
class AuthController(private val authService:AuthService,private val jwtUtil:JwtUtil,private val loginAttemptService:LoginAttemptService) {
    @GetMapping("/test")
    fun testingFun():String{
        return "Testing done";
    }

    @PostMapping("/login")
    fun loginUser(@RequestBody body: LoginReqDto,request: HttpServletRequest): Any {
        try {
            val user = this.authService.login(body,request)
            loginAttemptService.loginSucceeded(body.username)

            val token = jwtUtil.generateToken(
                user?.username?.toString() ?: throw ServiceException(
                    message = "Username cannot be null",
                    status = HttpStatus.UNAUTHORIZED
                ),
                user?.roles ?: emptyList()
            )
            return ResponseEntity.ok(
                LoginResModal(
                    user = user,
                    token = token,
                    authorization = true,
                    status = "Success"
                )
            )
        } catch (e: AuthenticationException) {
            loginAttemptService.loginFailed(request.remoteAddr)
            throw ServiceException(
                message = "Invalid credentials",
                status = HttpStatus.UNAUTHORIZED
            )
        }
    }
}