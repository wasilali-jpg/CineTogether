package com.example.data.local

import androidx.room.TypeConverter

/**
 * Room TypeConverters for persisting complex collections such as List<String>
 * for participant IDs and tags.
 */
class Converters {

  @TypeConverter
  fun fromStringList(list: List<String>?): String? {
    return list?.joinToString(separator = ",")
  }

  @TypeConverter
  fun toStringList(data: String?): List<String>? {
    if (data.isNullOrEmpty()) return emptyList()
    return data.split(",").map { it.trim() }.filter { it.isNotEmpty() }
  }
}
