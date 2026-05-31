package com.example.citrus.ui.screens.history

import android.graphics.BitmapFactory
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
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
import com.example.citrus.ui.screens.deteksi.ScanViewModel
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HistoryDetailScreen(
    historyId: Int,
    navController: NavController,
    viewModel: ScanViewModel = hiltViewModel()
) {
    val historyWithDisease by viewModel.historyDetail.collectAsState()
    val textMeasurer = rememberTextMeasurer()
    var showDeleteDialog by remember { mutableStateOf(false) }

    LaunchedEffect(historyId) {
        viewModel.getHistoryById(historyId)
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { 
                    Text(
                        "Detail Riwayat", 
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
                actions = {
                    IconButton(onClick = { showDeleteDialog = true }) {
                        Icon(imageVector = Icons.Default.Delete, contentDescription = "Delete", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = Color(0xFF45624E)
                )
            )
        },
        containerColor = Color(0xFFF8F9FA)
    ) { innerPadding ->
        historyWithDisease?.let { relation ->
            val history = relation.history
            val diseaseInfo = relation.disease?.let { 
                com.example.citrus.data.model.DiseaseInfo(it.cause, it.treatment) 
            } ?: DiseaseData.getInfo(history.title)

            val imageFile = File(history.imagePath)
            val options = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            BitmapFactory.decodeFile(imageFile.absolutePath, options)
            val nativeWidth = options.outWidth.toFloat()
            val nativeHeight = options.outHeight.toFloat()

            if (showDeleteDialog) {
                AlertDialog(
                    onDismissRequest = { showDeleteDialog = false },
                    title = { Text("Hapus Riwayat") },
                    text = { Text("Apakah Anda yakin ingin menghapus riwayat ini?") },
                    confirmButton = {
                        TextButton(onClick = {
                            viewModel.deleteHistory(history)
                            showDeleteDialog = false
                            navController.popBackStack()
                        }) {
                            Text("Hapus", color = Color.Red)
                        }
                    },
                    dismissButton = {
                        TextButton(onClick = { showDeleteDialog = false }) {
                            Text("Batal")
                        }
                    }
                )
            }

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
                            contentDescription = "History Image",
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Fit
                        )

                        // Draw all bounding boxes if they exist
                        history.detections?.let { detections ->
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                val scale = Math.min(size.width / nativeWidth, size.height / nativeHeight)
                                val dx = (size.width - nativeWidth * scale) / 2
                                val dy = (size.height - nativeHeight * scale) / 2

                                detections.forEach { detection ->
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
                        Text(
                            text = history.title,
                            style = MaterialTheme.typography.headlineMedium.copy(
                                fontWeight = FontWeight.ExtraBold,
                                color = Color(0xFF45624E)
                            ),
                            modifier = Modifier.align(Alignment.CenterHorizontally)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        
                        Surface(
                            color = Color(0xFFE8F5E9),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.align(Alignment.CenterHorizontally)
                        ) {
                            Text(
                                text = "Kepercayaan: ${(history.confidence * 100).toInt()}%",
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

                        Spacer(modifier = Modifier.height(24.dp))
                        HorizontalDivider(color = Color(0xFFEEEEEE))
                        Spacer(modifier = Modifier.height(16.dp))
                        
                        val dateFormat = SimpleDateFormat("dd MMMM yyyy, HH:mm", Locale.getDefault())
                        val dateString = dateFormat.format(Date(history.date))
                        
                        Text(
                            text = "Tanggal Deteksi:",
                            style = MaterialTheme.typography.labelMedium,
                            color = Color.Gray
                        )
                        Text(
                            text = dateString,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        } ?: Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator(color = Color(0xFF45624E))
        }
    }
}
