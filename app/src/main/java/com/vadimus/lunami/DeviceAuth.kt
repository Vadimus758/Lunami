package com.vadimus.lunami

import kotlin.random.Random

class DeviceAuth {
    /**
     * Генерирует красивый публичный ID вида "1234-5678".
     * Используется для отображения в профиле, но не для идентификации в Firestore.
     */
    fun generatePrettyId(): String {
        val part1 = Random.nextInt(1000, 9999)
        val part2 = Random.nextInt(1000, 9999)
        return "$part1-$part2"
    }
}