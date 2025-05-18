// Filename: DateUtils.kt
package com.example.rk_buildwithgrit.data

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

fun getTodayDateString(): String {
    val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
    return sdf.format(Date())
}