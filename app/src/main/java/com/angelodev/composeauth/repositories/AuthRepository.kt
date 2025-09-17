package com.angelodev.composeauth.repositories

import androidx.compose.runtime.mutableStateOf
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.suspendCancellableCoroutine
import javax.inject.Inject

class AuthRepository @Inject constructor(
    private val firebaseAuth: FirebaseAuth
) {
    private val _isLoading = mutableStateOf(false)
    val isLoading = _isLoading

    suspend fun login(email: String, password: String): Result<Unit> =
        suspendCancellableCoroutine { cont ->
            _isLoading.value = true
            firebaseAuth.signInWithEmailAndPassword(email, password)
                .addOnCompleteListener { task ->
                    if (task.isSuccessful) {
                        cont.resume(Result.success(Unit)) {}
                    } else {
                        cont.resume(Result.failure(task.exception ?: Exception("Login failed"))) {}
                    }
                    _isLoading.value = false
                }
        }
}