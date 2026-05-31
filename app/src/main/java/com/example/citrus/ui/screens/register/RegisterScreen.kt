package com.example.citrus.ui.screens.register

import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Alignment.Companion.CenterHorizontally
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.example.citrus.R
import com.example.citrus.ui.navigation.Screen
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.common.api.ApiException

@Composable
fun RegisterScreen(navController: NavController, viewModel: RegisterViewModel = hiltViewModel()) {
    val isLoading by viewModel.isLoading.collectAsState()
    val context = LocalContext.current

    val googleSignInLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        val task = GoogleSignIn.getSignedInAccountFromIntent(result.data)
        try {
            val account = task.getResult(ApiException::class.java)
            account?.idToken?.let { idToken ->
                viewModel.registerWithGoogle(
                    idToken = idToken,
                    onSuccess = {
                        Toast.makeText(context, "Login Google berhasil!", Toast.LENGTH_SHORT).show()
                        navController.navigate(Screen.Home.route)
                    },
                    onFailure = { error ->
                        Toast.makeText(context, "Error: $error", Toast.LENGTH_SHORT).show()
                    }
                )
            }
        } catch (e: ApiException) {
            Toast.makeText(context, "Google Sign-In gagal: ${e.message}", Toast.LENGTH_SHORT).show()
        }
    }

    RegisterContent(
        isLoading = isLoading,
        onRegisterClick = { nama, email, password, konfirmasiPassword, noHandphone ->
            viewModel.onRegisterClick(
                name = nama.trim(),
                phone = noHandphone.trim(),
                email = email.trim(),
                password = password.trim(),
                confirmPassword = konfirmasiPassword.trim(),
                onSuccess = {
                    Toast.makeText(context, "Registrasi berhasil!", Toast.LENGTH_SHORT).show()
                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.Register.route) { inclusive = true }
                    }
                },
                onFailure = { error ->
                    Toast.makeText(context, error, Toast.LENGTH_SHORT).show()
                }
            )
        },
        onGoogleSignInClick = {
            val signInIntent = viewModel.getGoogleSignInIntent()
            if (signInIntent != null) {
                googleSignInLauncher.launch(signInIntent)
            } else {
                Toast.makeText(context, "Gagal mendapatkan Google Sign-In intent", Toast.LENGTH_SHORT).show()
            }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RegisterContent(
    isLoading: Boolean,
    onRegisterClick: (String, String, String, String, String) -> Unit,
    onGoogleSignInClick: () -> Unit
) {
    val nama = rememberSaveable { mutableStateOf("") }
    val email = rememberSaveable { mutableStateOf("") }
    val password = rememberSaveable { mutableStateOf("") }
    val konfirmasiPassword = rememberSaveable { mutableStateOf("") }
    val noHandphone = rememberSaveable { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.Start
    ) {
        Text(text = "Daftar", fontSize = 28.sp, fontWeight = FontWeight.Bold)

        Spacer(modifier = Modifier.padding(10.dp))

        Text("Segera daftarkan diri anda ke aplikasi")

        Spacer(modifier = Modifier.padding(10.dp))

        Text("Nama Anda")
        Spacer(modifier = Modifier.padding(5.dp))
        TextField(
            value = nama.value,
            onValueChange = { nama.value = it },
            modifier = Modifier.fillMaxWidth(),
            colors = TextFieldDefaults.colors(
                focusedContainerColor = Color(0xFFE5E5E5),
                unfocusedContainerColor = Color(0xFFE5E5E5),
                disabledContainerColor = Color(0xFFE5E5E5),
            )
        )

        Spacer(modifier = Modifier.padding(5.dp))

        Text("Email")
        Spacer(modifier = Modifier.padding(5.dp))
        TextField(
            value = email.value,
            onValueChange = { email.value = it },
            modifier = Modifier.fillMaxWidth(),
            colors = TextFieldDefaults.colors(
                focusedContainerColor = Color(0xFFE5E5E5),
                unfocusedContainerColor = Color(0xFFE5E5E5),
                disabledContainerColor = Color(0xFFE5E5E5),
            )
        )

        Spacer(modifier = Modifier.padding(5.dp))

        Text("Password")
        Spacer(modifier = Modifier.padding(5.dp))
        TextField(
            value = password.value,
            onValueChange = { password.value = it },
            modifier = Modifier.fillMaxWidth(),
            colors = TextFieldDefaults.colors(
                focusedContainerColor = Color(0xFFE5E5E5),
                unfocusedContainerColor = Color(0xFFE5E5E5),
                disabledContainerColor = Color(0xFFE5E5E5),
            ),
            visualTransformation = PasswordVisualTransformation()
        )

        Spacer(modifier = Modifier.padding(5.dp))

        Text("Konfirmasi Password")
        Spacer(modifier = Modifier.padding(5.dp))
        TextField(
            value = konfirmasiPassword.value,
            onValueChange = { konfirmasiPassword.value = it },
            modifier = Modifier.fillMaxWidth(),
            colors = TextFieldDefaults.colors(
                focusedContainerColor = Color(0xFFE5E5E5),
                unfocusedContainerColor = Color(0xFFE5E5E5),
                disabledContainerColor = Color(0xFFE5E5E5),
            ),
            visualTransformation = PasswordVisualTransformation()
        )

        Spacer(modifier = Modifier.padding(5.dp))

        Text("No Handphone")
        Spacer(modifier = Modifier.padding(5.dp))
        TextField(
            value = noHandphone.value,
            onValueChange = { noHandphone.value = it },
            modifier = Modifier.fillMaxWidth(),
            colors = TextFieldDefaults.colors(
                focusedContainerColor = Color(0xFFE5E5E5),
                unfocusedContainerColor = Color(0xFFE5E5E5),
                disabledContainerColor = Color(0xFFE5E5E5),
            ),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
        )

        Spacer(modifier = Modifier.padding(10.dp))

        Button(
            onClick = {
                onRegisterClick(
                    nama.value,
                    email.value,
                    password.value,
                    konfirmasiPassword.value,
                    noHandphone.value
                )
            },
            colors = ButtonDefaults.buttonColors(Color(0xFF273526)),
            modifier = Modifier.fillMaxWidth(),
            enabled = !isLoading
        ) {
            if (isLoading) {
                CircularProgressIndicator(color = Color.White, strokeWidth = 2.dp)
            } else {
                Text(text = "Daftar", color = Color.White)
            }
        }

        Spacer(modifier = Modifier.padding(10.dp))

        Text(
            text = "Atau",
            modifier = Modifier.align(CenterHorizontally),
            fontSize = 12.sp
        )

        Spacer(modifier = Modifier.padding(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center
        ) {
            Image(
                painter = painterResource(id = R.drawable.google),
                contentDescription = "Google",
                modifier = Modifier
                    .size(60.dp)
                    .clickable {
                        onGoogleSignInClick()
                    }
            )
        }
    }
}
