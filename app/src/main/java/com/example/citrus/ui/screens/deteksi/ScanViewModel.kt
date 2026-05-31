package com.example.citrus.ui.screens.deteksi

import android.content.Context
import android.graphics.Bitmap
import android.graphics.RectF
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.citrus.data.model.HistoryEntity
import com.example.citrus.data.model.HistoryWithDisease
import com.example.citrus.data.model.DiseaseEntity
import com.example.citrus.data.repository.TrashRepository
import com.example.citrus.data.retrofit.response.Detection
import com.example.citrus.data.retrofit.response.TrashPredictResponse
import com.example.citrus.util.Resource
import com.example.citrus.util.createCustomTempFile
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.io.File
import java.io.FileOutputStream
import javax.inject.Inject

@HiltViewModel
class ScanViewModel @Inject constructor(
    private val trashRepository: TrashRepository
) : ViewModel() {

    private val _scanResult = MutableStateFlow<Resource<TrashPredictResponse>>(Resource.Loading)
    val scanResult: StateFlow<Resource<TrashPredictResponse>> = _scanResult.asStateFlow()

    private val _detectionResult = MutableStateFlow<TrashPredictResponse?>(null)
    val detectionResult: StateFlow<TrashPredictResponse?> = _detectionResult.asStateFlow()

    private val _isStableDetection = MutableStateFlow<File?>(null)
    val isStableDetection: StateFlow<File?> = _isStableDetection.asStateFlow()

    private val _historyDetail = MutableStateFlow<HistoryWithDisease?>(null)
    val historyDetail: StateFlow<HistoryWithDisease?> = _historyDetail.asStateFlow()

    val historyList = trashRepository.getAllHistory()

    private var lastDetections = mutableListOf<Detection>()
    private val maxBufferSize = 5 
    private var emptyFrameCount = 0
    private val maxEmptyFrames = 3 

    fun scanImage(imageFile: File) {
        viewModelScope.launch {
            trashRepository.predictTrash(imageFile).collect { resource ->
                _scanResult.value = resource
            }
        }
    }

    fun onFrameAnalyzed(bitmap: Bitmap, context: Context) {
        val rawResult = trashRepository.detectObject(bitmap)
        
        if (rawResult != null && rawResult.detections != null && rawResult.detections.isNotEmpty()) {
            emptyFrameCount = 0
            val currentBest = rawResult.detections[0]
            
            lastDetections.add(currentBest)
            if (lastDetections.size > maxBufferSize) lastDetections.removeAt(0)
            
            val averagedDetection = calculateAveragedDetection(lastDetections)
            
            val stableResponse = TrashPredictResponse(
                confidence = averagedDetection.confidence,
                prediction = averagedDetection.label,
                detections = listOf(averagedDetection)
            )
            _detectionResult.value = stableResponse

            if (averagedDetection.confidence > 0.85f) {
                handleStableDetection(bitmap, context)
            }
        } else {
            emptyFrameCount++
            if (emptyFrameCount >= maxEmptyFrames) {
                _detectionResult.value = null
                lastDetections.clear()
            }
        }
    }

    private fun calculateAveragedDetection(buffer: List<Detection>): Detection {
        if (buffer.isEmpty()) return Detection(0f, "", RectF())
        val mostFrequentLabel = buffer.groupBy { it.label }.maxBy { it.value.size }.key
        val filteredBuffer = buffer.filter { it.label == mostFrequentLabel }
        
        var avgConf = 0f
        var avgLeft = 0f
        var avgTop = 0f
        var avgRight = 0f
        var avgBottom = 0f
        
        filteredBuffer.forEach {
            avgConf += it.confidence
            avgLeft += it.boundingBox.left
            avgTop += it.boundingBox.top
            avgRight += it.boundingBox.right
            avgBottom += it.boundingBox.bottom
        }
        
        val size = filteredBuffer.size.toFloat()
        return Detection(
            confidence = avgConf / size,
            label = mostFrequentLabel,
            boundingBox = RectF(avgLeft / size, avgTop / size, avgRight / size, avgBottom / size)
        )
    }

    private fun handleStableDetection(bitmap: Bitmap, context: Context) {
        if (_isStableDetection.value != null) return 
        
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val file = createCustomTempFile(context)
                FileOutputStream(file).use { out ->
                    bitmap.compress(Bitmap.CompressFormat.JPEG, 90, out)
                }
                _isStableDetection.value = file
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun saveHistory(
        title: String, 
        imagePath: String, 
        confidence: Float,
        detections: List<Detection>? = null
    ) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val mappedDiseaseId = when (title) {
                    "Canker", "Citrus Canker" -> "Citrus Canker"
                    "Greening", "Citrus Greening" -> "Citrus Greening"
                    "Mealybugs", "Citrus Mealybugs" -> "Citrus Mealybugs"
                    "Die Back" -> "Die Back"
                    "Healthy" -> "Healthy"
                    else -> null
                }

                val history = HistoryEntity(
                    title = title,
                    diseaseId = mappedDiseaseId,
                    imagePath = imagePath,
                    confidence = confidence,
                    detections = detections
                )
                trashRepository.saveHistory(history)
            } catch (e: Exception) {
                Log.e("ScanViewModel", "Gagal menyimpan riwayat: ${e.message}")
            }
        }
    }

    fun getHistoryById(id: Int) {
        viewModelScope.launch {
            trashRepository.getHistoryWithDiseaseById(id).collect {
                _historyDetail.value = it
            }
        }
    }

    fun deleteHistory(history: HistoryEntity) {
        viewModelScope.launch(Dispatchers.IO) {
            trashRepository.deleteHistory(history)
        }
    }

    fun resetStableDetection() {
        _isStableDetection.value = null
    }
}
