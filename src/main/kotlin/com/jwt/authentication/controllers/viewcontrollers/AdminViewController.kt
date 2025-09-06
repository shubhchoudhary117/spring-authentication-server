package com.jwt.authentication.controllers.viewcontrollers

import org.springframework.stereotype.Controller
import org.springframework.ui.Model
import org.springframework.web.bind.annotation.GetMapping


@Controller
class AdminViewController {

    @GetMapping("/login")
    fun products(model: Model): String {
        return "auth/login"
    }
}