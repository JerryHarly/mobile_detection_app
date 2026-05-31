package com.example.citrus.ui.screens.register

import android.content.Intent
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.citrus.data.model.UserDao
import com.example.citrus.data.model.UserEntity
import com.google.android.gms.auth.api.signin.GoogleSignInClient
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.GoogleAuthProvider
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class RegisterViewModel @Inject constructor(
    private val auth: FirebaseAuth,
    private val userDao: UserDao, // Inject UserDao
    private val googleSignInClient: GoogleSignInClient
) : ViewModel() {

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    fun onRegisterClick(
        name: String,
        phone: String,
        email: String,
        password: String,
        confirmPassword: String,
        onSuccess: () -> Unit,
        onFailure: (String) -> Unit
    ) {
        when {
            email.isEmpty() || password.isEmpty() || confirmPassword.isEmpty() -> {
                onFailure("Semua field harus diisi.")
            }
            !android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches() -> {
                onFailure("Format email tidak valid.")
            }
            password.length < 6 -> {
                onFailure("Password harus memiliki minimal 6 karakter.")
            }
            password != confirmPassword -> {
                onFailure("Password dan konfirmasi password tidak cocok.")
            }
            else -> {
                registerWithEmailPassword(name, phone, email, password, onSuccess, onFailure)
            }
        }
    }

    private fun registerWithEmailPassword(
        name: String,
        phone: String,
        email: String,
        password: String,
        onSuccess: () -> Unit,
        onFailure: (String) -> Unit
    ) {
        _isLoading.value = true
        auth.createUserWithEmailAndPassword(email, password)
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    val user = auth.currentUser
                    if (user != null) {
                        // Simpan ke database lokal (Room)
                        saveUserToLocalDatabase(user, name, phone, onSuccess)
                    } else {
                        _isLoading.value = false
                        onFailure("Gagal mendapatkan data user setelah registrasi.")
                    }
                } else {
                    _isLoading.value = false
                    onFailure(task.exception?.message ?: "Terjadi kesalahan.")
                }
            }
    }

    fun registerWithGoogle(
        idToken: String,
        onSuccess: () -> Unit,
        onFailure: (String) -> Unit
    ) {
        _isLoading.value = true
        val credential = GoogleAuthProvider.getCredential(idToken, null)
        auth.signInWithCredential(credential)
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    val user = auth.currentUser
                    user?.let {
                        // Simpan data user Google ke Room
                        saveUserToLocalDatabase(it, it.displayName ?: "User", "", onSuccess)
                    }
                } else {
                    _isLoading.value = false
                    onFailure(task.exception?.message ?: "Google Sign-In failed")
                }
            }
    }

    fun getGoogleSignInIntent(): Intent? {
        return try {
            googleSignInClient.signInIntent
        } catch (e: Exception) {
            Log.e("RegisterViewModel", "Gagal mendapatkan Google Sign-In Intent", e)
            null
        }
    }

    private fun saveUserToLocalDatabase(
        user: FirebaseUser, 
        name: String, 
        phone: String,
        onSuccess: () -> Unit
    ) {
        val userEntity = UserEntity(
            id = user.uid,
            name = name,
            email = user.email,
            phone = phone,
            isLocationEnabled = false
        )

        // Menjalankan operasi database di background thread menggunakan viewModelScope
        viewModelScope.launch {
            try {
                userDao.insertOrUpdateUser(userEntity)
                _isLoading.value = false
                onSuccess()
            } catch (e: Exception) {
                Log.e("RegisterViewModel", "Gagal menyimpan user ke database", e)
                _isLoading.value = false
            }
        }
    }
}
