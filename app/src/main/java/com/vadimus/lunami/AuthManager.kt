package com.vadimus.lunami

import android.util.Log
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

object AuthManager {
    private val auth: FirebaseAuth = FirebaseAuth.getInstance()

    private val _currentUser = mutableStateOf<FirebaseUser?>(auth.currentUser)
    val currentUserState: State<FirebaseUser?> get() = _currentUser

    init {
        auth.addAuthStateListener { firebaseAuth ->
            _currentUser.value = firebaseAuth.currentUser
        }
    }

    val currentUser: FirebaseUser?
        get() = _currentUser.value

    val uid: String?
        get() = _currentUser.value?.uid

    suspend fun signInAnonymously(): FirebaseUser = suspendCancellableCoroutine { cont ->
        val current = auth.currentUser
        if (current != null) {
            _currentUser.value = current
            cont.resume(current)
            return@suspendCancellableCoroutine
        }

        auth.signInAnonymously()
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    val user = task.result?.user
                    if (user != null) {
                        _currentUser.value = user
                        Log.d("LunamiAuth", "Anonymous sign-in success: ${user.uid}")
                        cont.resume(user)
                    } else {
                        cont.resumeWithException(
                            IllegalStateException("User is null after sign-in")
                        )
                    }
                } else {
                    Log.e("LunamiAuth", "Anonymous sign-in failed", task.exception)
                    cont.resumeWithException(
                        task.exception ?: IllegalStateException("Unknown auth error")
                    )
                }
            }
    }

    fun signOut() {
        auth.signOut()
        _currentUser.value = null
    }
}