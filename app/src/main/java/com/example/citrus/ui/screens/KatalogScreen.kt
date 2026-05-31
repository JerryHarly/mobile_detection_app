package com.example.citrus.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.example.citrus.data.model.DiseaseEntity
import com.example.citrus.ui.screens.deteksi.ScanViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun KatalogScreen(
    navController: NavController,
    viewModel: ScanViewModel = hiltViewModel()
) {
    var selectedDisease by remember { mutableStateOf<DiseaseEntity?>(null) }

    val displayList = listOf(
        DiseaseEntity("Citrus Canker", "Infeksi bakteri Xanthomonas citri. Bakteri ini masuk melalui luka pada pohon atau melalui stomata daun.", "Semprot dengan bakterisida tembaga, hindari pemangkasan saat pohon basah, dan gunakan bibit yang bebas penyakit."),
        DiseaseEntity("Citrus Greening", "Disebabkan oleh bakteri Candidatus Liberibacter asiaticus yang disebarkan oleh kutu loncat jeruk (psyllid).", "Kendalikan populasi kutu loncat dengan insektisida, cabut pohon yang sudah terinfeksi parah agar tidak menular, dan berikan nutrisi ekstra."),
        DiseaseEntity("Citrus Mealybugs", "Hama kutu putih yang menghisap cairan tanaman dan mengeluarkan embun madu yang memicu jamur jelaga.", "Gunakan sabun insektisida atau minyak neem, lepaskan predator alami seperti kepik, dan bersihkan bagian yang terinfeksi dengan air bertekanan."),
        DiseaseEntity("Die Back", "Kematian ranting dari ujung ke bawah, sering disebabkan oleh kombinasi stres lingkungan, jamur, atau kekurangan nutrisi.", "Pangkas bagian yang mati hingga jaringan sehat, berikan pemupukan berimbang, dan pastikan sistem drainase tanah baik."),
        DiseaseEntity("Healthy", "Tanaman dalam kondisi sehat dan mendapatkan perawatan yang optimal.", "Pertahankan rutinitas penyiraman, pemupukan, dan pemantauan rutin untuk pencegahan dini.")
    )

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { 
                    Text(
                        "Katalog Penyakit", 
                        style = TextStyle(
                            color = Color.White,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Medium
                        )
                    ) 
                },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack, 
                            contentDescription = "Back",
                            tint = Color.White
                        )
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = Color(0xFF45624E)
                )
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
                .background(Color.White)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(displayList) { disease ->
                DiseaseItemCard(disease) {
                    selectedDisease = disease
                }
            }
        }

        if (selectedDisease != null) {
            AlertDialog(
                onDismissRequest = { selectedDisease = null },
                title = { Text(selectedDisease!!.id, fontWeight = FontWeight.Bold) },
                text = {
                    Column {
                        Text("Penyebab:", fontWeight = FontWeight.Bold, color = Color(0xFF45624E))
                        Text(selectedDisease!!.cause)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("Solusi & Penanganan:", fontWeight = FontWeight.Bold, color = Color(0xFF45624E))
                        Text(selectedDisease!!.treatment)
                    }
                },
                confirmButton = {
                    TextButton(onClick = { selectedDisease = null }) {
                        Text("Tutup")
                    }
                }
            )
        }
    }
}

@Composable
fun DiseaseItemCard(disease: DiseaseEntity, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFF1F8E9)),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(text = disease.id, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color(0xFF2E7D32))
                Text(text = "Lihat penyebab & solusi", fontSize = 12.sp, color = Color.Gray)
            }
            Icon(
                painter = androidx.compose.ui.res.painterResource(id = com.example.citrus.R.drawable.vector4),
                contentDescription = null,
                modifier = Modifier.size(24.dp),
                tint = Color(0xFF45624E)
            )
        }
    }
}
