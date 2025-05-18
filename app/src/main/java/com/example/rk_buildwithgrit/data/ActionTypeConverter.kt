// Filename: ActionTypeConverter.kt
package com.example.rk_buildwithgrit.data

import androidx.room.TypeConverter

class ActionTypeConverter {
    @TypeConverter
    fun fromActionType(value: ActionType?): String? {
        return value?.name
    }

    @TypeConverter
    fun toActionType(value: String?): ActionType? {
        return value?.let { ActionType.valueOf(it) }
    }
}