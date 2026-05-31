package com.example.citrus.ui.screens.profile

import android.content.Context
import android.net.Uri
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.citrus.data.model.ProfileState
import com.example.citrus.data.model.UserDao
import com.example.citrus.data.model.UserEntity
import com.example.citrus.util.reduceFileImage
import com.example.citrus.util.uriToFile
import com.google.firebase.auth.EmailAuthProvider
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.io.File
import javax.inject.Inject

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val auth: FirebaseAuth,
    private val userDao: UserDao
) : ViewModel() {

    private val _profileState = MutableStateFlow(ProfileState())
    val profileState: StateFlow<ProfileState> = _profileState.asStateFlow()

    init {
        loadUserProfile()
    }

    private fun loadUserProfile() {
        val currentUser = auth.currentUser
        val userId = currentUser?.uid ?: return

        // Periksa apakah user login via Google
        val isGoogleUser = currentUser.providerData.any { it.providerId == GoogleAuthProvider.PROVIDER_ID }

        viewModelScope.launch {
            // Berlangganan ke data lokal
            userDao.getUserById(userId).collect { userEntity ->
                if (userEntity != null) {
                    _profileState.update { 
                        it.copy(
                            name = userEntity.name,
                            email = userEntity.email,
                            phone = userEntity.phone,
                            photoUri = userEntity.photoUri,
                            isLocationEnabled = userEntity.isLocationEnabled,
                            isGoogleUser = isGoogleUser,
                            isLoading = false
                        )
                    }
                } else {
                    // Jika data lokal kosong, inisialisasi dari Firebase Auth
                    val newUser = UserEntity(
                        id = userId,
                        name = currentUser.displayName,
                        email = currentUser.email,
                        phone = null,
                        photoUri = null,
                        isLocationEnabled = false
                    )
                    userDao.insertOrUpdateUser(newUser)
                    _profileState.update { 
                        it.copy(
                            name = newUser.name,
                            email = newUser.email,
                            isGoogleUser = isGoogleUser,
                            isLoading = false
                        )
                    }
                }
            }
        }
    }

    fun updateName(newName: String) {
        val userId = auth.currentUser?.uid ?: return
        viewModelScope.launch {
            userDao.updateName(userId, newName)
        }
    }

    fun updatePhone(newPhone: String) {
        val userId = auth.currentUser?.uid ?: return
        viewModelScope.launch {
            userDao.updatePhone(userId, newPhone)
        }
    }

    fun updateLocationPreference(isEnabled: Boolean) {
        val userId = auth.currentUser?.uid ?: return
        viewModelScope.launch {
            userDao.updateLocationPreference(userId, isEnabled)
        }
    }

    fun uploadProfileImage(
        context: Context,
        uri: Uri,
        onSuccess: () -> Unit,
        onFailure: (String) -> Unit
    ) {
        val userId = auth.currentUser?.uid ?: return

        viewModelScope.launch {
            try {
                _profileState.update { it.copy(isLoading = true) }

                // 1. Proses Gambar Secara Lokal
                val file = uriToFile(uri, context).reduceFileImage()
                
                // 2. Simpan ke Internal Storage (Agar permanen dan tidak hilang saat cache dihapus)
                val profileDir = File(context.filesDir, "profile_pics")
                if (!profileDir.exists()) profileDir.mkdirs()
                
                val permanentFile = File(profileDir, "profile_${userId}.jpg")
                file.inputStream().use { input ->
                    permanentFile.outputStream().use { output ->
                        input.copyTo(output)
                    }
                }

                val localPath = permanentFile.absolutePath

                // 3. Simpan Path ke Database Lokal
                userDao.updatePhoto(userId, localPath)
                
                _profileState.update { it.copy(photoUri = localPath, isLoading = false) }
                onSuccess()
            } catch (e: Exception) {
                _profileState.update { it.copy(isLoading = false) }
                Log.e("ProfileViewModel", "Error saving local image: ${e.message}")
                onFailure("Gagal menyimpan gambar: ${e.message}")
            }
        }
    }

    fun updatePassword(
        oldPassword: String,
        newPassword: String,
        onSuccess: () -> Unit,
        onFailure: (String) -> Unit
    ) {
        val user = auth.currentUser
        val email = user?.email

        if (user != null && !email.isNullOrEmpty()) {
            _profileState.update { it.copy(isLoading = true) }
            val credential = EmailAuthProvider.getCredential(email, oldPassword)
            user.reauthenticate(credential)
                .addOnCompleteListener { reauthTask ->
                    if (reauthTask.isSuccessful) {
                        user.updatePassword(newPassword)
                            .addOnCompleteListener { updateTask ->
                                _profileState.update { it.copy(isLoading = false) }
                                if (updateTask.isSuccessful) {
                                    onSuccess()
                                } else {
                                    onFailure(updateTask.exception?.message ?: "Gagal mengubah password")
                                }
                            }
                    } else {
                        _profileState.update { it.copy(isLoading = false) }
                        onFailure(reauthTask.exception?.message ?: "Password lama salah")
                    }
                }
        }
    }

    fun logout() {
        auth.signOut()
    }
}
