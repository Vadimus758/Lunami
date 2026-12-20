package com.vadimus.lunami

import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore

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
    val messageData = hashMapOf(
        "text" to text,
        "senderId" to myHardwareId,
        "senderNickname" to myNickname,
        "senderName" to myDisplayName,
        "type" to "text",
        "replyToText" to replyToText,
        "replyToSender" to replyToSender,
        "editedAt" to 0L,
        "timestamp" to FieldValue.serverTimestamp()
    )
    db.collection("chats").document(chatRoomId).collection("messages").add(messageData)
    updateChatAfterSend(db, chatRoomId, myHardwareId, myDisplayName, text)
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
    fileSize: Long
) {
    val preview = if (type == "image") "Фото" else "Файл: $fileName"
    val messageData = hashMapOf(
        "text" to "",
        "senderId" to myHardwareId,
        "senderNickname" to myNickname,
        "senderName" to myDisplayName,
        "type" to type,
        "fileUrl" to fileUrl,
        "fileName" to fileName,
        "fileSize" to fileSize,
        "replyToText" to "",
        "replyToSender" to "",
        "editedAt" to 0L,
        "timestamp" to FieldValue.serverTimestamp()
    )
    db.collection("chats").document(chatRoomId).collection("messages").add(messageData)
    updateChatAfterSend(db, chatRoomId, myHardwareId, myDisplayName, preview)
}

private fun updateChatAfterSend(
    db: FirebaseFirestore,
    chatRoomId: String,
    myHardwareId: String,
    myDisplayName: String,
    preview: String
) {
    db.collection("chats").document(chatRoomId).get().addOnSuccessListener { chatDoc ->
        val participants = chatDoc.get("participants") as? List<*>
        val otherId = participants?.find { it != myHardwareId } as? String
        val updates = hashMapOf<String, Any>(
            "lastMessage" to preview,
            "lastSenderName" to myDisplayName,
            "lastSenderId" to myHardwareId,
            "lastTimestamp" to FieldValue.serverTimestamp(),
            "unreadCounts.$myHardwareId" to 0L,
            "lastReadTime.$myHardwareId" to FieldValue.serverTimestamp()
        )
        if (otherId != null) updates["unreadCounts.$otherId"] = FieldValue.increment(1)
        db.collection("chats").document(chatRoomId).update(updates)
    }
}