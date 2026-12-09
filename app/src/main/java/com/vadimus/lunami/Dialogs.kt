val chatRef = db.collection("chats").document(chatRoomId)
chatRef.get().addOnSuccessListener { chatDoc: DocumentSnapshot ->
    // Всегда перезаписываем участников, чтобы исправить "фантомные" чаты
    val initialUnread = hashMapOf<String, Long>(myHardwareId to 0L, targetHardwareId to 0L)
    
    val chatData = hashMapOf<String, Any>(
        "participants" to listOf(myHardwareId, targetHardwareId),
        "unreadCounts" to initialUnread
    )
    
    // Если чат новый, добавляем приветственное сообщение
    if (!chatDoc.exists()) {
        chatData["lastMessage"] = "Чат создан"
        chatData["lastTimestamp"] = System.currentTimeMillis()
    }
    
    chatRef.set(chatData, com.google.firebase.firestore.SetOptions.merge()).addOnSuccessListener {
        onUserFound(targetHardwareId, targetNickname, chatRoomId)
    }
}