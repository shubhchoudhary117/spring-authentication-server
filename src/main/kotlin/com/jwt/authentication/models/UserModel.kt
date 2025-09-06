package com.jwt.authentication.models

import org.springframework.data.annotation.Id
import org.springframework.data.mongodb.core.mapping.DBRef
import org.springframework.data.mongodb.core.mapping.Document

@Document(collection = "roles")
data class Role(
    @Id val id: String? = null,
    val name: String
)

enum class UserRole{
    User,
    Admin,
    Guest,
}

@Document("users")
data class UserModel(
    @Id val id: String? = null,
    val name:String="",
    val username: String,
    val password: String = "",
    val mobile: String = "",
    val city: String = "",
    val state: String = "",
    val userRole:UserRole = UserRole.Guest,
    @DBRef val roles: MutableList<Role> = mutableListOf()
)