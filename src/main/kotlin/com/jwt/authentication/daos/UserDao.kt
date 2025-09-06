package com.jwt.authentication.daos
import com.jwt.authentication.models.UserModel
import org.springframework.data.mongodb.repository.MongoRepository

interface UserDao : MongoRepository<UserModel, String> {
    fun findByMobile(mobile: String): UserModel?
}