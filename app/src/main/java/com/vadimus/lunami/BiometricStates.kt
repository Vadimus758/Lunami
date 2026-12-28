package com.vadimus.lunami

sealed class CrescentFingerprintState {
    object Idle : CrescentFingerprintState()
    object Scanning : CrescentFingerprintState()
    object Success : CrescentFingerprintState()
    object Error : CrescentFingerprintState()

    companion object {
        val IDLE: CrescentFingerprintState get() = Idle
        val SCANNING: CrescentFingerprintState get() = Scanning
        val SUCCESS: CrescentFingerprintState get() = Success
        val ERROR: CrescentFingerprintState get() = Error
    }
}