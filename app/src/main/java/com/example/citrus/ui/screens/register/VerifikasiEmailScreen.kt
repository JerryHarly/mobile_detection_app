package com.example.citrus.ui.screens.register

import androidx.compose.runtime.*
import androidx.navigation.NavController

// File ini sudah tidak digunakan. Fitur verifikasi email telah dihapus.
// Silakan hapus file ini jika sudah tidak diperlukan.

@Composable
fun VerifikasiEmailScreen(
    email: String,
    navController: NavController,
    viewModel: RegisterViewModel
) {
    // Navigasi otomatis ke Home karena fitur verifikasi dihapus
    LaunchedEffect(Unit) {
        navController.navigate("home") {
            popUpTo("register") { inclusive = true }
        }
    }
}
