package com.vadimus.lunami

data class ChatMessage(
    val id: String = "",
    val text: String = "",
    val senderId: String = "",
    val senderNickname: String = "",
    val senderName: String = "",
    val timestamp: Long = 0L,
    val type: String = "text",
    val fileUrl: String = "",
    val fileName: String = "",
    val fileSize: Long = 0L,
    val replyToText: String = "",
    val replyToSender: String = "",
    val editedAt: Long = 0L
)

data class ChatItem(
    val chatId: String = "",
    val otherUserName: String = "",
    val lastMessage: String = "",
    val lastSenderName: String = "",
    val lastTimestamp: Long = 0L,
    val unreadCount: Int = 0,
    val lastSenderId: String = "",
    val otherAvatarUrl: String = ""
)