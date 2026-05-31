package com.example.citrus.ui.screens.login

import android.content.Context
import android.content.Intent
import android.util.Log
import androidx.lifecycle.ViewModel
import com.google.android.gms.auth.api.signin.GoogleSignInClient
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject

@HiltViewModel
class LoginViewModel @Inject constructor(
    private val auth: FirebaseAuth,
    private val googleSignInClient: GoogleSignInClient,
    @ApplicationContext private val context: Context
) : ViewModel() {

    private val sharedPreferences = context.getSharedPreferences("login_prefs", Context.MODE_PRIVATE)

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    private val _savedEmail = MutableStateFlow("")
    val savedEmail: StateFlow<String> = _savedEmail.asStateFlow()

    init {
        _savedEmail.value = sharedPreferences.getString("remembered_email", "") ?: ""
    }

    fun loginWithEmailPassword(
        email: String,
        password: String,
        rememberMe: Boolean,
        onSuccess: () -> Unit,
        onFailure: (String) -> Unit
    ) {
        if (email.isEmpty() || password.isEmpty()) {
            onFailure("Email dan password tidak boleh kosong.")
            return
        }

        _isLoading.value = true
        auth.signInWithEmailAndPassword(email, password)
            .addOnCompleteListener { task ->
                _isLoading.value = false
                if (task.isSuccessful) {
                    val user = auth.currentUser
                    if (user != null) {
                        if (rememberMe) {
                            sharedPreferences.edit().putString("remembered_email", email).apply()
                        } else {
                            sharedPreferences.edit().remove("remembered_email").apply()
                        }
                        onSuccess()
                    } else {
                        onFailure("Gagal mengambil data user.")
                    }
                } else {
                    onFailure(task.exception?.message ?: "Error tidak diketahui")
                }
            }
    }

    fun loginWithGoogle(
        idToken: String,
        onSuccess: () -> Unit,
        onFailure: (String) -> Unit
    ) {
        _isLoading.value = true
        val credential = GoogleAuthProvider.getCredential(idToken, null)
        auth.signInWithCredential(credential)
            .addOnCompleteListener { task ->
                _isLoading.value = false
                if (task.isSuccessful) {
                    onSuccess()
                } else {
                    onFailure(task.exception?.message ?: "Google Sign-In gagal.")
                }
            }
    }

    fun getGoogleSignInIntent(): Intent? {
        return try {
            googleSignInClient.signInIntent
        } catch (e: Exception) {
            Log.e("LoginViewModel", "Gagal mendapatkan Google Sign-In Intent", e)
            null
        }
    }
}
