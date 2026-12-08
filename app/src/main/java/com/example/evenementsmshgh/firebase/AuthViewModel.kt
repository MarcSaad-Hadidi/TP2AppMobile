package com.example.evenementsmshgh.firebase

import android.util.Log
import androidx.lifecycle.ViewModel
import com.example.evenementsmshgh.R
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import kotlinx.coroutines.flow.MutableStateFlow

class AuthViewModel : ViewModel() {

    val auth = Firebase.auth

    val currentUser = MutableStateFlow<FirebaseUser?>(auth.currentUser)
    val error = MutableStateFlow<Int?>(null)
    val loading = MutableStateFlow(false)

    fun signUp(
        email: String,
        password: String,
        onError: () -> Unit = {}
    ) {
        if (loading.value) return

        error.value = null
        loading.value = true

        auth.createUserWithEmailAndPassword(email, password)
            .addOnSuccessListener { result ->
                currentUser.value = result.user
                loading.value = false
                Log.d("Auth", "Sign-up success")
            }
            .addOnFailureListener { e ->
                error.value = R.string.signup_error
                loading.value = false
                Log.e("Auth", "Sign-up failed", e)
                onError()
            }
    }

    fun signIn(
        email: String,
        password: String,
        onError: () -> Unit = {}
    ) {
        if (loading.value) return

        error.value = null
        loading.value = true

        auth.signInWithEmailAndPassword(email, password)
            .addOnSuccessListener { result ->
                currentUser.value = result.user
                loading.value = false
                Log.d("Auth", "Sign-in success")
            }
            .addOnFailureListener { e ->
                error.value = R.string.signin_error
                loading.value = false
                Log.e("Auth", "Sign-in failed", e)
                onError()
            }
    }

    fun signOut() {
        auth.signOut()
        currentUser.value = null
        error.value = null
    }
}