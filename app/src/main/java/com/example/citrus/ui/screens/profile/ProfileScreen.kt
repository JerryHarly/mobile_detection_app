package com.example.citrus.ui.screens.profile

import android.net.Uri
import android.util.Log
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowForwardIos
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import coil.compose.AsyncImage
import coil.request.CachePolicy
import coil.request.ImageRequest
import com.example.citrus.R
import com.example.citrus.data.model.ProfileState
import com.example.citrus.ui.navigation.Screen

@Composable
fun ProfileScreen(
    navController: NavController,
    viewModel: ProfileViewModel = hiltViewModel()
) {
    val profileState by viewModel.profileState.collectAsState()
    val context = LocalContext.current
    var showLogoutDialog by remember { mutableStateOf(false) }

    ProfileContent(
        profileState = profileState,
        onUpdateName = { viewModel.updateName(it) },
        onUpdatePhone = { viewModel.updatePhone(it) },
        onUploadImage = { uri -> 
            viewModel.uploadProfileImage(
                context, 
                uri, 
                onSuccess = {
                    Toast.makeText(context, "Foto profil berhasil diperbarui", Toast.LENGTH_SHORT).show()
                }, 
                onFailure = { error ->
                    Toast.makeText(context, error, Toast.LENGTH_SHORT).show()
                }
            ) 
        },
        onNavigateToChangePassword = { 
            if (profileState.isGoogleUser) {
                Toast.makeText(context, "Akun Google tidak perlu ubah sandi di sini", Toast.LENGTH_LONG).show()
            } else {
                navController.navigate("change_password") 
            }
        },
        onLogoutClick = { showLogoutDialog = true }
    )

    if (showLogoutDialog) {
        AlertDialog(
            onDismissRequest = { showLogoutDialog = false },
            title = { Text("Logout") },
            text = { Text("Apakah Anda yakin ingin keluar?") },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.logout()
                        showLogoutDialog = false
                        navController.navigate(Screen.Login.route) {
                            popUpTo(0) { inclusive = true }
                        }
                    }
                ) {
                    Text("Keluar", color = Color.Red)
                }
            },
            dismissButton = {
                TextButton(onClick = { showLogoutDialog = false }) {
                    Text("Batal")
                }
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileContent(
    profileState: ProfileState,
    onUpdateName: (String) -> Unit,
    onUpdatePhone: (String) -> Unit,
    onUploadImage: (Uri) -> Unit,
    onNavigateToChangePassword: () -> Unit,
    onLogoutClick: () -> Unit
) {
    var showNameDialog by remember { mutableStateOf(false) }
    var showPhoneDialog by remember { mutableStateOf(false) }

    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        uri?.let { onUploadImage(it) }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.White)
        ) {
            // Header Profile Picture
            item {
                Spacer(modifier = Modifier.height(24.dp))
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    ProfilePicture(
                        photoUriString = profileState.photoUri,
                        onEditClick = { launcher.launch("image/*") }
                    )
                }
                Spacer(modifier = Modifier.height(32.dp))
            }

            // Section Akun
            item {
                SectionHeader("Akun")
                ProfileCard {
                    Column {
                        EditableItem(
                            label = "Nama",
                            value = profileState.name ?: "-",
                            onEditClick = { showNameDialog = true }
                        )
                        HorizontalDivider(color = Color(0xFFEEEEEE), thickness = 1.dp)
                        EditableItem(
                            label = "Telepon",
                            value = profileState.phone ?: "-",
                            onEditClick = { showPhoneDialog = true }
                        )
                        HorizontalDivider(color = Color(0xFFEEEEEE), thickness = 1.dp)
                        StaticItem(
                            label = "Email",
                            value = profileState.email ?: "-"
                        )
                    }
                }
                Spacer(modifier = Modifier.height(24.dp))
            }

            // Section Keamanan
            item {
                SectionHeader("Keamanan")
                ProfileCard {
                    Column {
                        if (!profileState.isGoogleUser) {
                            ClickableItem(
                                title = "Ubah kata sandi",
                                onClick = onNavigateToChangePassword
                            )
                            HorizontalDivider(color = Color(0xFFEEEEEE), thickness = 1.dp)
                        }
                        ClickableItem(
                            title = "Keluar",
                            onClick = onLogoutClick,
                            titleColor = Color.Red,
                            icon = Icons.Default.Logout
                        )
                    }
                }
                Spacer(modifier = Modifier.height(32.dp))
            }
        }

        if (profileState.isLoading) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.3f)),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = Color(0xFF4B675C))
            }
        }
    }

    // Dialogs
    if (showNameDialog) {
        EditDialog(
            label = "Nama",
            initialValue = profileState.name ?: "",
            onDismiss = { showNameDialog = false },
            onConfirm = {
                onUpdateName(it)
                showNameDialog = false
            }
        )
    }
    if (showPhoneDialog) {
        EditDialog(
            label = "Telepon",
            initialValue = profileState.phone ?: "",
            onDismiss = { showPhoneDialog = false },
            onConfirm = {
                onUpdatePhone(it)
                showPhoneDialog = false
            }
        )
    }
}

@Composable
fun ProfilePicture(photoUriString: String?, onEditClick: () -> Unit) {
    val context = LocalContext.current
    
    Box(
        contentAlignment = Alignment.BottomEnd,
        modifier = Modifier.size(140.dp)
    ) {
        if (!photoUriString.isNullOrEmpty()) {
            AsyncImage(
                model = ImageRequest.Builder(context)
                    .data(photoUriString)
                    .crossfade(true)
                    .diskCachePolicy(CachePolicy.DISABLED)
                    .memoryCachePolicy(CachePolicy.DISABLED)
                    .build(),
                contentDescription = "Profile Picture",
                modifier = Modifier
                    .fillMaxSize()
                    .clip(CircleShape)
                    .background(Color(0xFFE0E0E0)),
                contentScale = ContentScale.Crop,
                error = painterResource(id = R.drawable.icon_profile),
                placeholder = painterResource(id = R.drawable.icon_profile),
                onError = { state ->
                    Log.e("ProfilePicture", "Coil Error: ${state.result.throwable.message}")
                }
            )
        } else {
            Image(
                painter = painterResource(id = R.drawable.icon_profile),
                contentDescription = "Default Profile",
                modifier = Modifier
                    .fillMaxSize()
                    .clip(CircleShape)
                    .background(Color(0xFFE0E0E0)),
                contentScale = ContentScale.Crop
            )
        }

        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(Color(0xFF4B675C))
                .clickable { onEditClick() }
                .padding(8.dp),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                Icons.Default.PhotoCamera,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Composable
fun SectionHeader(title: String) {
    Text(
        text = title,
        fontSize = 18.sp,
        fontWeight = FontWeight.Bold,
        modifier = Modifier.padding(horizontal = 24.dp, vertical = 8.dp)
    )
}

@Composable
fun ProfileCard(content: @Composable () -> Unit) {
    Box(
        modifier = Modifier
            .padding(horizontal = 16.dp)
            .shadow(4.dp, RoundedCornerShape(12.dp))
            .clip(RoundedCornerShape(12.dp))
            .background(Color.White)
            .fillMaxWidth()
    ) {
        content()
    }
}

@Composable
fun EditableItem(label: String, value: String, onEditClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(label, color = Color.Gray, fontSize = 14.sp)
            Text(value, fontSize = 16.sp, fontWeight = FontWeight.Medium)
        }
        Icon(
            Icons.Default.Edit,
            contentDescription = null,
            tint = Color(0xFF4B675C),
            modifier = Modifier
                .size(20.dp)
                .clickable { onEditClick() }
        )
    }
}

@Composable
fun StaticItem(label: String, value: String) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp)
    ) {
        Text(label, color = Color.Gray, fontSize = 14.sp)
        Text(value, fontSize = 16.sp, fontWeight = FontWeight.Medium)
    }
}

@Composable
fun ClickableItem(
    title: String, 
    onClick: () -> Unit,
    titleColor: Color = Color.Black,
    icon: androidx.compose.ui.graphics.vector.ImageVector = Icons.Default.ArrowForwardIos
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title, 
            fontSize = 16.sp, 
            fontWeight = FontWeight.Medium, 
            modifier = Modifier.weight(1f),
            color = titleColor
        )
        Icon(
            imageVector = icon,
            contentDescription = null,
            modifier = Modifier.size(if (icon == Icons.Default.ArrowForwardIos) 16.dp else 20.dp),
            tint = if (titleColor == Color.Red) Color.Red else Color.Gray
        )
    }
}

@Composable
fun EditDialog(
    label: String,
    initialValue: String,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit
) {
    var text by remember { mutableStateOf(initialValue) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Edit $label") },
        text = { OutlinedTextField(value = text, onValueChange = { text = it }) },
        confirmButton = { TextButton(onClick = { onConfirm(text) }) { Text("Simpan") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Batal") } }
  )
}

@Preview(showBackground = true)
@Composable
fun ProfileScreenPreview() {
    ProfileContent(
        profileState = ProfileState(
            name = "John Doe",
            email = "john@example.com",
            phone = "08123456789",
            isLocationEnabled = true,
            isLoading = false
        ),
        onUpdateName = {},
        onUpdatePhone = {},
        onUploadImage = {},
        onNavigateToChangePassword = {},
        onLogoutClick = {}
    )
}
