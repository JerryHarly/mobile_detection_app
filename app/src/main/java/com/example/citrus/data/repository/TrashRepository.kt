package com.example.citrus.data.repository

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.RectF
import android.util.Log
import com.example.citrus.data.AppDatabase
import com.example.citrus.data.retrofit.ApiService
import com.example.citrus.data.retrofit.response.Detection
import com.example.citrus.data.retrofit.response.TrashPredictResponse
import com.example.citrus.data.model.HistoryEntity
import com.example.citrus.data.model.HistoryWithDisease
import com.example.citrus.data.model.DiseaseEntity
import com.example.citrus.util.Resource
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import org.tensorflow.lite.DataType
import org.tensorflow.lite.Interpreter
import org.tensorflow.lite.TensorFlowLite
import org.tensorflow.lite.support.common.ops.NormalizeOp
import org.tensorflow.lite.support.image.ImageProcessor
import org.tensorflow.lite.support.image.TensorImage
import org.tensorflow.lite.support.image.ops.ResizeOp
import org.tensorflow.lite.support.tensorbuffer.TensorBuffer
import java.io.File
import java.io.FileInputStream
import java.nio.MappedByteBuffer
import java.nio.channels.FileChannel
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class TrashRepository @Inject constructor(
    @ApplicationContext private val context: Context,
    private val apiService: ApiService
) {
    private var interpreter: Interpreter? = null
    // Update labels to match exactly with the new model definition
    private val labels = listOf("Citrus canker", "Citrus greening", "Citrus mealybugs", "Die back")
    private val historyDao = AppDatabase.getDatabase(context).historyDao()

    private fun setupInterpreter(): Boolean {
        if (interpreter != null) return true
        return try {
            TensorFlowLite.init()
            val model = loadModelFile()
            interpreter = Interpreter(model, Interpreter.Options().setNumThreads(4))
            true
        } catch (e: Exception) {
            Log.e("TrashRepository", "Gagal load model: ${e.message}")
            false
        }
    }

    private fun loadModelFile(): MappedByteBuffer {
        // Pastikan nama file ini sesuai dengan file di folder assets Anda
        val fileDescriptor = context.assets.openFd("best_float32.tflite")
        val inputStream = FileInputStream(fileDescriptor.fileDescriptor)
        val fileChannel = inputStream.channel
        return fileChannel.map(
            FileChannel.MapMode.READ_ONLY,
            fileDescriptor.startOffset,
            fileDescriptor.declaredLength
        )
    }

    fun detectObject(bitmap: Bitmap): TrashPredictResponse? {
        if (!setupInterpreter()) return null

        try {
            val inputTensor = interpreter?.getInputTensor(0) ?: return null
            val inputShape = inputTensor.shape()
            val h = inputShape[1]
            val w = inputShape[2]

            val imageProcessor = ImageProcessor.Builder()
                .add(ResizeOp(h, w, ResizeOp.ResizeMethod.BILINEAR))
                .add(NormalizeOp(0f, 255f))
                .build()
            
            var tensorImage = TensorImage(DataType.FLOAT32)
            tensorImage.load(bitmap)
            tensorImage = imageProcessor.process(tensorImage)

            val outputTensor = interpreter?.getOutputTensor(0) ?: return null
            val outputShape = outputTensor.shape() // Expected: [1, 8, 8400]
            val outputBuffer = TensorBuffer.createFixedSize(outputShape, DataType.FLOAT32)
            
            synchronized(this) {
                interpreter?.run(tensorImage.buffer, outputBuffer.buffer)
            }

            val outputArray = outputBuffer.floatArray
            val numChannels = outputShape[1]
            val numElements = outputShape[2]
            val numClasses = numChannels - 4

            val detections = mutableListOf<Detection>()
            val confidenceThreshold = 0.25f 

            // YOLOv8 format: [batch, channels, boxes] -> 8 < 8400
            val isChannelFirst = outputShape[1] < outputShape[2]

            for (i in 0 until numElements) {
                var maxScore = 0f
                var classIdx = -1
                
                for (c in 0 until numClasses) {
                    val score = if (isChannelFirst) {
                        outputArray[i + (4 + c) * numElements]
                    } else {
                        outputArray[i * numChannels + (4 + c)]
                    }
                    
                    if (score > maxScore) {
                        maxScore = score
                        classIdx = c
                    }
                }

                if (maxScore > confidenceThreshold) {
                    val cx = if (isChannelFirst) outputArray[i + 0 * numElements] else outputArray[i * numChannels + 0]
                    val cy = if (isChannelFirst) outputArray[i + 1 * numElements] else outputArray[i * numChannels + 1]
                    val bw = if (isChannelFirst) outputArray[i + 2 * numElements] else outputArray[i * numChannels + 2]
                    val bh = if (isChannelFirst) outputArray[i + 3 * numElements] else outputArray[i * numChannels + 3]

                    // YOLOv8 normally outputs normalized coordinates or raw pixels depending on export
                    val factorX = if (cx > 1.5f) w.toFloat() else 1.0f
                    val factorY = if (cy > 1.5f) h.toFloat() else 1.0f

                    val left = (cx - bw / 2f) / factorX
                    val top = (cy - bh / 2f) / factorY
                    val right = (cx + bw / 2f) / factorX
                    val bottom = (cy + bh / 2f) / factorY

                    val rect = RectF(
                        left.coerceIn(0f, 1f),
                        top.coerceIn(0f, 1f),
                        right.coerceIn(0f, 1f),
                        bottom.coerceIn(0f, 1f)
                    )
                    detections.add(Detection(maxScore, labels[classIdx], rect))
                }
            }

            val finalDetections = applyNMS(detections, 0.45f)

            if (finalDetections.isNotEmpty()) {
                return TrashPredictResponse(
                    confidence = finalDetections[0].confidence,
                    prediction = finalDetections[0].label,
                    detections = finalDetections
                )
            }
        } catch (e: Exception) {
            Log.e("TrashRepository", "Inference error: ${e.message}")
        }
        return null
    }

    private fun applyNMS(detections: List<Detection>, iouThreshold: Float): List<Detection> {
        val sorted = detections.sortedByDescending { it.confidence }
        val result = mutableListOf<Detection>()
        val ignored = BooleanArray(sorted.size)
        for (i in sorted.indices) {
            if (ignored[i]) continue
            result.add(sorted[i])
            for (j in i + 1 until sorted.size) {
                if (calculateIoU(sorted[i].boundingBox, sorted[j].boundingBox) > iouThreshold) {
                    ignored[j] = true
                }
            }
        }
        return result
    }

    private fun calculateIoU(a: RectF, b: RectF): Float {
        val interLeft = Math.max(a.left, b.left)
        val interTop = Math.max(a.top, b.top)
        val interRight = Math.min(a.right, b.right)
        val interBottom = Math.min(a.bottom, b.bottom)

        if (interLeft >= interRight || interTop >= interBottom) return 0f
        
        val interArea = (interRight - interLeft) * (interBottom - interTop)
        val areaA = (a.right - a.left) * (a.bottom - a.top)
        val areaB = (b.right - b.left) * (b.bottom - b.top)
        
        return interArea / (areaA + areaB - interArea)
    }

    suspend fun predictTrash(imageFile: File): Flow<Resource<TrashPredictResponse>> = flow {
        emit(Resource.Loading)
        try {
            val bitmap = BitmapFactory.decodeFile(imageFile.path)
            val result = detectObject(bitmap)
            if (result != null) emit(Resource.Success(result)) else emit(Resource.Error("No detection"))
        } catch (e: Exception) { emit(Resource.Error(e.message ?: "Error")) }
    }.flowOn(Dispatchers.IO)

    // Room Database Functions
    suspend fun saveHistory(history: HistoryEntity) {
        historyDao.insertHistory(history)
    }

    fun getAllHistory(): Flow<List<HistoryEntity>> {
        return historyDao.getAllHistory()
    }

    fun getAllHistoryWithDisease(): Flow<List<HistoryWithDisease>> {
        return historyDao.getAllHistoryWithDisease()
    }

    fun getHistoryWithDiseaseById(id: Int): Flow<HistoryWithDisease?> {
        return historyDao.getHistoryWithDiseaseById(id)
    }

    suspend fun getHistoryById(id: Int): HistoryEntity? {
        return historyDao.getHistoryById(id)
    }

    suspend fun deleteHistory(history: HistoryEntity) {
        historyDao.deleteHistory(history)
    }

    suspend fun insertDisease(disease: DiseaseEntity) {
        historyDao.insertDisease(disease)
    }
}
