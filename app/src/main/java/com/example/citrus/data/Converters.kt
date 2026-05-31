package com.example.citrus.data

import androidx.room.TypeConverter
import com.example.citrus.data.retrofit.response.Detection
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

class Converters {
    @TypeConverter
    fun fromDetectionList(value: List<Detection>?): String {
        return Gson().toJson(value)
    }

    @TypeConverter
    fun toDetectionList(value: String): List<Detection>? {
        val listType = object : TypeToken<List<Detection>>() {}.type
        return Gson().fromJson(value, listType)
    }
}
