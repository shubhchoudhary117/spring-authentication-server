package com.jwt.authentication.security.Jwt

import com.jwt.authentication.models.Role
import io.jsonwebtoken.Claims
import io.jsonwebtoken.Jwts
import io.jsonwebtoken.SignatureAlgorithm
import io.jsonwebtoken.io.Decoders
import io.jsonwebtoken.security.Keys
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Component
import java.security.Key
import java.util.*

@Component
class JwtUtil {

    private val logger = LoggerFactory.getLogger(JwtUtil::class.java)
    private val SECRET_KEY = "6D5A7134743777397A24432646294A404E635266556A586E3272357538782F41"
    private val EXPIRE_DATE = 30 * 24 * 60 * 60 * 1000L

    /**
     * Generates a JWT token for the given username.
     */
    fun generateToken(username: String, roles: List<Role>): String {
        // Extract role names from the List<Role>
        val roleNames = roles.map { it.name } // Convert List<Role> to List<String> of role names

        return Jwts.builder()
            .setSubject(username)
            .claim("roles", roleNames) // Add roles claim as List<String>
            .setIssuedAt(Date())
            .setExpiration(Date(System.currentTimeMillis() + EXPIRE_DATE))
            .signWith(getSignInKey(), SignatureAlgorithm.HS256)
            .compact()
    }

    /**
     * Extracts the user ID (username) from the token.
     */
    fun getUserId(token: String): String? {
        return try {
            extractClaim(token, Claims::getSubject)
        } catch (e: Exception) {
            logger.error("Failed to extract user ID from token: ${e.message}")
            null
        }
    }

    /**
     * Checks if the token is expired.
     */
    fun isTokenExpired(token: String): Boolean {
        return extractExpiration(token).before(Date())
    }

    /**
     * Extracts the expiration date from the token.
     */
    fun extractExpiration(token: String): Date {
        return extractClaim(token, Claims::getExpiration)
    }

    /**
     * Retrieves the signing key for JWTs.
     */
    private fun getSignInKey(): Key {
        val keyBytes = Decoders.BASE64.decode(SECRET_KEY)
        return Keys.hmacShaKeyFor(keyBytes)
    }

    /**
     * Extracts all claims from the token.
     */
    private fun extractAllClaims(token: String): Claims {
        return Jwts.parserBuilder()
            .setSigningKey(getSignInKey())
            .build()
            .parseClaimsJws(token)
            .body
    }

    /**
     * Extracts a specific claim from the token.
     */
    private fun <T> extractClaim(token: String, claimsResolver: (Claims) -> T): T {
        val claims = extractAllClaims(token)
        return claimsResolver(claims)
    }

    fun getRoles(token: String): List<Role> {
        // Extract the roles as a List<String> from the token
        val roleNames = extractAllClaims(token).get("roles", List::class.java) as List<String>

        // Convert List<String> back to List<Role> if you need Role objects
        return roleNames.map { Role(name = it) }
    }
}
