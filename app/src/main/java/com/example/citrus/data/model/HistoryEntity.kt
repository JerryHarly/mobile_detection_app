package com.example.citrus.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.citrus.data.retrofit.response.Detection

@Entity(tableName = "scan_history")
data class HistoryEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val title: String,
    val diseaseId: String?,
    val imagePath: String,
    val confidence: Float,
    val date: Long = System.currentTimeMillis(),
    // Menyimpan daftar deteksi lengkap
    val detections: List<Detection>? = null
)
