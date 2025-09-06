package com.jwt.authentication.services.services

import com.jwt.authentication.dtos.LoginReqDto
import com.jwt.authentication.models.UserModel
import jakarta.servlet.http.HttpServletRequest

interface AuthService {
    fun login(body:LoginReqDto,request: HttpServletRequest):UserModel;
}