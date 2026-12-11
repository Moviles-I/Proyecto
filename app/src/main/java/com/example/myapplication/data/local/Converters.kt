package com.example.myapplication.data.local

import androidx.room.TypeConverter
import com.example.myapplication.domain.model.Category
import com.example.myapplication.domain.model.Status

class Converters {

    @TypeConverter
    fun fromCategory(value: Category?): String? {
        return value?.name
    }

    @TypeConverter
    fun toCategory(value: String?): Category? {
        return value?.let {
            try {
                Category.valueOf(it)
            } catch (e: Exception) {
                Category.ROADWAY
            }
        }
    }

    @TypeConverter
    fun fromStatus(value: Status?): String? {
        return value?.name
    }

    @TypeConverter
    fun toStatus(value: String?): Status? {
        return value?.let {
            try {
                Status.valueOf(it)
            } catch (e: Exception) {
                Status.PENDING
            }
        }
    }
}