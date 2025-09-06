package com.jwt.authentication.exceptions

import jakarta.servlet.http.HttpServletRequest
import jakarta.servlet.http.HttpServletResponse
import org.springframework.security.access.AccessDeniedException
import org.springframework.security.web.access.AccessDeniedHandler
import org.springframework.stereotype.Component

@Component
class CustomAccessDeniedHandler : AccessDeniedHandler {

    override fun handle(
        request: HttpServletRequest,
        response: HttpServletResponse,
        accessDeniedException: AccessDeniedException
    ) {
        response.status = HttpServletResponse.SC_FORBIDDEN
        response.contentType = "application/json"

        // Create a structured response JSON
        val responseJson = """
            {
                "status": 403,
                "message": "Access Denied you have'nt access of this route:",
                "error": "${accessDeniedException.message}"
            }
        """.trimIndent()

        response.writer.write(responseJson)
    }
}
