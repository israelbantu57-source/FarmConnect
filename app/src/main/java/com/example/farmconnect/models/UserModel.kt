package com.example.farmconnect.models

data class UserModel(
    var uid: String = "",
    var name: String = "",
    var email: String = "",
    var phone: String = "",
    var role: String = "",
    var location: String = "",
    var profileImageUrl: String = ""
)