package com.example.diabates.room

import androidx.room.TypeConverter
import androidx.room.TypeConverters

@TypeConverters
class UserTypeConverter {

    @TypeConverter
    fun fromAnyToString(attribute: Any?): String {
        return when (attribute) {
            null -> ""
            is String -> attribute
            is Int -> attribute.toString()
            is Double -> attribute.toString()
            is Long -> attribute.toString()
            is Boolean -> attribute.toString()
            else -> throw IllegalArgumentException("Unsupported type: ${attribute::class.java}")
        }
    }

    @TypeConverter
    fun fromStringToAny(attribute: String?):Any{
        if (attribute == null)
            return ""
        return attribute
    }


}