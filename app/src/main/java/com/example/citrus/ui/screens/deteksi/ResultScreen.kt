package com.example.citrus.ui.screens.deteksi

import android.graphics.BitmapFactory
import android.widget.Toast
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import coil.compose.rememberAsyncImagePainter
import com.example.citrus.data.model.DiseaseData
import com.example.citrus.util.Resource
import java.io.File

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ResultScreen(
    imagePath: String,
    navController: NavController,
    viewModel: ScanViewModel = hiltViewModel()
) {
    val scanResult by viewModel.scanResult.collectAsState()
    val context = LocalContext.current
    val textMeasurer = rememberTextMeasurer()

    val imageFile = File(imagePath)
    val options = BitmapFactory.Options().apply { inJustDecodeBounds = true }
    BitmapFactory.decodeFile(imageFile.absolutePath, options)
    val nativeWidth = options.outWidth.toFloat()
    val nativeHeight = options.outHeight.toFloat()

    LaunchedEffect(imagePath) {
        viewModel.scanImage(imageFile)
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { 
                    Text(
                        "Keterangan", 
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
        },
        containerColor = Color(0xFFF8F9FA)
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(400.dp),
                shape = RoundedCornerShape(16.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black),
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        painter = rememberAsyncImagePainter(imageFile),
                        contentDescription = "Analyzed Image",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Fit
                    )

                    if (scanResult is Resource.Success) {
                        val detections = (scanResult as Resource.Success).data.detections
                        detections?.let { list ->
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                val scale = Math.min(size.width / nativeWidth, size.height / nativeHeight)
                                val dx = (size.width - nativeWidth * scale) / 2
                                val dy = (size.height - nativeHeight * scale) / 2

                                list.forEach { detection ->
                                    val box = detection.boundingBox
                                    val left = dx + (box.left * nativeWidth * scale)
                                    val top = dy + (box.top * nativeHeight * scale)
                                    val width = box.width() * nativeWidth * scale
                                    val height = box.height() * nativeHeight * scale

                                    drawRect(
                                        color = Color.Green,
                                        topLeft = Offset(left, top),
                                        size = Size(width, height),
                                        style = Stroke(width = 2.dp.toPx())
                                    )

                                    val labelText = "${detection.label} ${(detection.confidence * 100).toInt()}%"
                                    val textLayoutResult = textMeasurer.measure(
                                        text = labelText,
                                        style = TextStyle(color = Color.Green, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                    )
                                    
                                    drawRect(
                                        color = Color.Black.copy(alpha = 0.6f),
                                        topLeft = Offset(left, top - textLayoutResult.size.height),
                                        size = Size(textLayoutResult.size.width.toFloat(), textLayoutResult.size.height.toFloat())
                                    )

                                    drawText(
                                        textLayoutResult = textLayoutResult,
                                        topLeft = Offset(left, top - textLayoutResult.size.height)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(16.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    horizontalAlignment = Alignment.Start
                ) {
                    when (val result = scanResult) {
                        is Resource.Loading -> {
                            Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    CircularProgressIndicator(color = Color(0xFF45624E))
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text("Sedang menganalisis...", style = MaterialTheme.typography.bodyMedium)
                                }
                            }
                        }
                        is Resource.Success -> {
                            val prediction = result.data.prediction
                            val diseaseInfo = DiseaseData.getInfo(prediction)

                            Text(
                                text = prediction,
                                style = MaterialTheme.typography.headlineMedium.copy(
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color(0xFF45624E)
                                ),
                                modifier = Modifier.align(Alignment.CenterHorizontally)
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Surface(
                                color = Color(0xFFE8F5E9),
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.align(Alignment.CenterHorizontally)
                            ) {
                                Text(
                                    text = "Kepercayaan: ${(result.data.confidence * 100).toInt()}%",
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                                    style = MaterialTheme.typography.labelLarge,
                                    color = Color(0xFF2E7D32)
                                )
                            }

                            Spacer(modifier = Modifier.height(24.dp))

                            Text(
                                text = "Penyebab",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF45624E)
                            )
                            Text(
                                text = diseaseInfo.cause,
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color.DarkGray
                            )
                            
                            Spacer(modifier = Modifier.height(16.dp))
                            
                            Text(
                                text = "Solusi & Penanganan",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF45624E)
                            )
                            Text(
                                text = diseaseInfo.treatment,
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color.DarkGray
                            )
                        }
                        is Resource.Error -> {
                            Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Icon(Icons.Default.Close, contentDescription = null, tint = Color.Red, modifier = Modifier.size(48.dp))
                                    Text("Gagal Menganalisis", color = Color.Red, fontWeight = FontWeight.Bold)
                                    Text(result.message, style = MaterialTheme.typography.bodySmall)
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                OutlinedButton(
                    onClick = { navController.popBackStack() },
                    modifier = Modifier.weight(1f).height(56.dp),
                    shape = RoundedCornerShape(12.dp),
                    border = ButtonDefaults.outlinedButtonBorder.copy(width = 1.dp)
                ) {
                    Icon(Icons.Default.Close, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Tutup")
                }

                Button(
                    onClick = { 
                        if (scanResult is Resource.Success) {
                            val data = (scanResult as Resource.Success).data
                            viewModel.saveHistory(
                                title = data.prediction,
                                imagePath = imagePath,
                                confidence = data.confidence,
                                detections = data.detections
                            )
                            Toast.makeText(context, "Riwayat berhasil disimpan", Toast.LENGTH_SHORT).show()
                            navController.popBackStack() 
                        }
                    },
                    modifier = Modifier.weight(1f).height(56.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF45624E))
                ) {
                    Icon(Icons.Default.Save, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Simpan")
                }
            }
        }
    }
}
