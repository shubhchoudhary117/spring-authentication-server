package com.jwt.authentication.security.services

import com.jwt.authentication.daos.UserDao
import org.springframework.security.core.userdetails.UserDetails
import org.springframework.security.core.userdetails.UserDetailsService
import org.springframework.security.core.userdetails.UsernameNotFoundException
import org.springframework.stereotype.Service

@Service
class CustomUserDetailsService(
    private val userRepository: UserDao // Use MongoDB repository
) : UserDetailsService {

    override fun loadUserByUsername(username: String): UserDetails {
        val user = userRepository.findByMobile(username)
            ?: throw UsernameNotFoundException("User not found: $username")
        return CustomUserDetails(user)
    }
}
