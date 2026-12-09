Button(
    onClick = {
        if (inputText.isNotBlank()) {
            val messageData = hashMapOf(
                "text" to inputText,
                "senderId" to myHardwareId,
                "senderNickname" to myNickname,
                "timestamp" to System.currentTimeMillis()
            )
            
            // 1. Сохраняем само сообщение в подколлекцию
            db.collection("chats").document(chatRoomId).collection("messages").add(messageData)
            
            // 2. Обновляем карточку чата (безопасным способом)
            db.collection("chats").document(chatRoomId).get().addOnSuccessListener { chatDoc: DocumentSnapshot ->
                if (chatDoc.exists()) {
                    val participants = chatDoc.get("participants") as? List<*>
                    val otherId = participants?.find { it != myHardwareId } as? String

                    // Сначала обновляем последнее сообщение (это сработает всегда)
                    val updates = hashMapOf<String, Any>(
                        "lastMessage" to inputText,
                        "lastSenderName" to myNickname,
                        "lastTimestamp" to System.currentTimeMillis()
                    )
                    db.collection("chats").document(chatRoomId).update(updates)

                    // Затем, если есть собеседник, увеличиваем счетчик
                    if (otherId != null) {
                        db.collection("chats").document(chatRoomId)
                            .update("unreadCounts.$otherId", FieldValue.increment(1))
                    }
                }
            }
            inputText = ""
        }
    },
    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF9D4EDD))
) {
    Text("Отправить", color = Color.White)
}