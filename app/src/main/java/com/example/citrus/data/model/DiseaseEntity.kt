package com.example.citrus.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "diseases")
data class DiseaseEntity(
    @PrimaryKey val id: String, // e.g., "Black Spot", "Canker"
    val cause: String,
    val treatment: String
)
