package com.example.data.db

import androidx.room.TypeConverter
import com.example.data.model.InstanceType

class Converters {
    @TypeConverter
    fun fromInstanceType(type: InstanceType?): String? = type?.name

    @TypeConverter
    fun toInstanceType(value: String?): InstanceType? = value?.let {
        try {
            InstanceType.valueOf(it)
        } catch (_: Exception) {
            InstanceType.SONARR
        }
    }
}
