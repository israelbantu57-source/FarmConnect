package com.example.farmconnect.models

data class MessageModel(
    var id: String = "",
    var senderId: String = "",
    var senderName: String = "",
    var text: String = "",
    var timestamp: Long = 0L
)