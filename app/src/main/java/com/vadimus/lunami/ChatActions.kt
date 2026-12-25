package com.vadimus.lunami

import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions

fun sendTextMessage(
    db: FirebaseFirestore,
    chatRoomId: String,
    myHardwareId: String,
    myNickname: String,
    myDisplayName: String,
    text: String,
    replyToText: String = "",
    replyToSender: String = ""
) {
    val chatRef = db.collection("chats").document(chatRoomId)
    val msgRef = chatRef.collection("messages").document()

    val messageData = hashMapOf<String, Any>(
        "text" to text,
        "senderId" to myHardwareId,
        "senderNickname" to myNickname,
        "senderName" to myDisplayName,
        "timestamp" to FieldValue.serverTimestamp(),
        "type" to "text",
        "fileUrl" to "",
        "fileName" to "",
        "fileSize" to 0L,
        "replyToText" to replyToText,
        "replyToSender" to replyToSender
    )
    msgRef.set(messageData)

    chatRef.get().addOnSuccessListener { chatDoc ->
        val participants = chatDoc.get("participants") as? List<*>
        val other = participants?.find { it != myHardwareId } as? String
        val updates = hashMapOf<String, Any>(
            "lastMessage" to text,
            "lastSenderId" to myHardwareId,
            "lastSenderName" to myDisplayName,
            "lastTimestamp" to FieldValue.serverTimestamp()
        )
        if (other != null) {
            updates["unreadCounts.$other"] = FieldValue.increment(1)
        }
        chatRef.set(updates, SetOptions.merge())
    }
}

fun sendAttachmentMessage(
    db: FirebaseFirestore,
    chatRoomId: String,
    myHardwareId: String,
    myNickname: String,
    myDisplayName: String,
    type: String,
    fileUrl: String,
    fileName: String,
    fileSize: Long,
    text: String = "",
    replyToText: String = "",
    replyToSender: String = ""
) {
    val chatRef = db.collection("chats").document(chatRoomId)
    val msgRef = chatRef.collection("messages").document()

    val messageData = hashMapOf<String, Any>(
        "text" to text,
        "senderId" to myHardwareId,
        "senderNickname" to myNickname,
        "senderName" to myDisplayName,
        "timestamp" to FieldValue.serverTimestamp(),
        "type" to type,
        "fileUrl" to fileUrl,
        "fileName" to fileName,
        "fileSize" to fileSize,
        "replyToText" to replyToText,
        "replyToSender" to replyToSender
    )
    msgRef.set(messageData)

    val preview = when {
        text.isNotBlank() -> text
        type == "image" -> "Фото"
        else -> fileName.ifBlank { "Файл" }
    }

    chatRef.get().addOnSuccessListener { chatDoc ->
        val participants = chatDoc.get("participants") as? List<*>
        val other = participants?.find { it != myHardwareId } as? String
        val updates = hashMapOf<String, Any>(
            "lastMessage" to preview,
            "lastSenderId" to myHardwareId,
            "lastSenderName" to myDisplayName,
            "lastTimestamp" to FieldValue.serverTimestamp()
        )
        if (other != null) {
            updates["unreadCounts.$other"] = FieldValue.increment(1)
        }
        chatRef.set(updates, SetOptions.merge())
    }
}