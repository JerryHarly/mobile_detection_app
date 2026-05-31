package com.example.citrus.data.retrofit.response

import android.graphics.RectF
import com.google.gson.annotations.SerializedName

data class TrashPredictResponse(
    @field:SerializedName("confidence")
    val confidence: Float,

    @field:SerializedName("prediction")
    val prediction: String,

    // Gunakan list untuk mendukung multiple detections
    val detections: List<Detection>? = null,

    // Tetap pertahankan untuk kompatibilitas jika perlu
    val boundingBox: RectF? = null
)

data class Detection(
    val confidence: Float,
    val label: String,
    val boundingBox: RectF
)
