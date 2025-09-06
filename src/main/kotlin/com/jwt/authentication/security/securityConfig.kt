package com.jwt.authentication.security

import com.jwt.authentication.enums.Roles
import com.jwt.authentication.exceptions.CustomAccessDeniedHandler
import com.jwt.authentication.security.filters.JwtFilter
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.core.Ordered
import org.springframework.core.annotation.Order
import org.springframework.security.authentication.AuthenticationManager
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration
import org.springframework.security.config.annotation.web.builders.HttpSecurity
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder
import org.springframework.security.crypto.password.PasswordEncoder
import org.springframework.security.web.SecurityFilterChain
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter
import org.springframework.web.cors.CorsConfiguration
import org.springframework.web.cors.UrlBasedCorsConfigurationSource
import org.springframework.web.filter.CorsFilter

@Configuration
@EnableWebSecurity
class SecurityConfig(private val customAccessDeniedHandler:CustomAccessDeniedHandler, private val jwtFilter:JwtFilter) {
    @Bean
    fun securityFilterChain(http:HttpSecurity):SecurityFilterChain{
        http.cors{}
            .csrf { it.disable() }
            .authorizeHttpRequests{
                it.requestMatchers("/login", "/css/**", "/js/**", "/plugins/**", "/dist/**").permitAll()
                it.requestMatchers("/api/v1/auth/**").permitAll()
                it.requestMatchers("/users").hasAuthority(Roles.ADMIN.role)
                it.anyRequest().authenticated()
            }
            .exceptionHandling{exceptionHandling->{
                exceptionHandling.accessDeniedHandler (customAccessDeniedHandler) }
            }
            .addFilterBefore(jwtFilter,UsernamePasswordAuthenticationFilter::class.java)
        return http.build()
    }


    @Bean
    fun passwordEncoder(): PasswordEncoder {
        return BCryptPasswordEncoder()
    }

    @Bean
    fun authenticationManager(authConfig: AuthenticationConfiguration): AuthenticationManager {
        return authConfig.authenticationManager
    }
    @Bean
    @Order(Ordered.HIGHEST_PRECEDENCE)
    fun corsFilter(): CorsFilter {
        val source = UrlBasedCorsConfigurationSource()
        val config = CorsConfiguration().apply {
            addAllowedOrigin("*")
            addAllowedMethod("*")
            addAllowedHeader("*")
        }
        source.registerCorsConfiguration("/**", config)
        return CorsFilter(source)
    }
}