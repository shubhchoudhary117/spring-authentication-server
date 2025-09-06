package com.jwt.authentication.dtos

import com.jwt.authentication.models.UserModel

data class LoginResModal(
    var user:UserModel?,
    var status:String,
    var authorization:Boolean,
    var token:String
)
