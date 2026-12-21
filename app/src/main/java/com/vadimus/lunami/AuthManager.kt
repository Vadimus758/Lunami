package com.vadimus.lunami

import android.util.Log
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

object AuthManager {
    private val auth: FirebaseAuth
        get() = FirebaseAuth.getInstance()

    val currentUser: FirebaseUser?
        get() = auth.currentUser

    val uid: String?
        get() = auth.currentUser?.uid

    /**
     * Анонимный вход. Если пользователь уже вошёл — возвращает текущего.
     * При ошибке выбрасывает исключение.
     */
    suspend fun signInAnonymously(): FirebaseUser = suspendCancellableCoroutine { cont ->
        val current = auth.currentUser
        if (current != null) {
            cont.resume(current)
            return@suspendCancellableCoroutine
        }
        auth.signInAnonymously()
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    val user = task.result?.user
                    if (user != null) {
                        Log.d("LunamiAuth", "Anonymous sign-in success: ${user.uid}")
                        cont.resume(user)
                    } else {
                        cont.resumeWithException(IllegalStateException("User is null after sign-in"))
                    }
                } else {
                    Log.e("LunamiAuth", "Anonymous sign-in failed", task.exception)
                    cont.resumeWithException(task.exception ?: IllegalStateException("Unknown auth error"))
                }
            }
    }

    fun signOut() {
        auth.signOut()
    }
}