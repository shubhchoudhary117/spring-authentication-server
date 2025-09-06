package com.jwt.authentication.security.filters

import com.jwt.authentication.daos.UserDao
import com.jwt.authentication.security.Jwt.JwtUtil
import jakarta.servlet.FilterChain
import jakarta.servlet.http.HttpServletRequest
import jakarta.servlet.http.HttpServletResponse
import org.springframework.http.HttpHeaders
import org.springframework.http.HttpStatus
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken
import org.springframework.security.core.authority.SimpleGrantedAuthority
import org.springframework.security.core.context.SecurityContextHolder
import org.springframework.stereotype.Component
import org.springframework.web.filter.OncePerRequestFilter

@Component
class JwtFilter(private val jwtUtil:JwtUtil,private val userDao:UserDao):OncePerRequestFilter() {
    override fun doFilterInternal(
        request: HttpServletRequest,
        response: HttpServletResponse,
        filterChain: FilterChain
    ) {
       val authHeader=request.getHeader(HttpHeaders.AUTHORIZATION);
        try {
            if(authHeader!==null && authHeader.startsWith("Bearer")){
                val token=authHeader.removePrefix("Bearer");
                val userName=jwtUtil.getUserId(token);
                val roles=jwtUtil.getRoles(token);
                if(userName!=null && roles!=null){
                    val client=this.userDao.findByMobile(userName);
                    if(client!=null){
                        val authorities= roles.map { SimpleGrantedAuthority(it.name) };
                        val authentication = UsernamePasswordAuthenticationToken(client, null, authorities)
                        SecurityContextHolder.getContext().authentication = authentication
                    }
                    else {
                        throw IllegalArgumentException("Invalid user.")
                    }
                }
                else {
                    throw IllegalArgumentException("Invalid token.")
                }
            }
            // Proceed with the filter chain if everything is valid
            filterChain.doFilter(request, response)

        }
        catch (ex: Exception){
            // Handle any exceptions (invalid token or user) here
            response.status = HttpStatus.UNAUTHORIZED.value()
            response.contentType = "application/json"
            response.writer.write(
                """
                {
                    "error": "Unauthorized",
                    "message": "${ex.message}"
                }
                """.trimIndent()
            )
        }


    }

}