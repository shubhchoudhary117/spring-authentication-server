package com.jwt.authentication.services.otherServices

import org.springframework.stereotype.Service
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.TimeUnit

@Service
class LoginAttemptService {
    companion object {
        const val MAX_ATTEMPT = 5
        private val LOCK_TIME = TimeUnit.MINUTES.toMillis(1)
    }

    private val attemptsCache = ConcurrentHashMap<String, Int>()
    private val lockCache = ConcurrentHashMap<String, Long>()

    fun getAttempts(key: String): Int {
        // If locked but time expired, reset attempts
        if (isLockExpired(key)) {
            attemptsCache.remove(key)
            lockCache.remove(key)
        }
        return attemptsCache[key] ?: 0
    }

    fun loginSucceeded(key: String) {
        attemptsCache.remove(key)
        lockCache.remove(key)
    }

    fun loginFailed(key: String) {
        // Get current attempts (this handles expiration checks)
        val currentAttempts = getAttempts(key)
        val newAttempts = currentAttempts + 1

        attemptsCache[key] = newAttempts

        if (newAttempts >= MAX_ATTEMPT) {
            lockCache[key] = System.currentTimeMillis()
        }
    }

    fun isBlocked(key: String): Boolean {
        println(attemptsCache)
        val lockTime = lockCache[key] ?: return false
        return System.currentTimeMillis() - lockTime <= LOCK_TIME
    }

    private fun isLockExpired(key: String): Boolean {
        val lockTime = lockCache[key] ?: return false
        return System.currentTimeMillis() - lockTime > LOCK_TIME
    }
}