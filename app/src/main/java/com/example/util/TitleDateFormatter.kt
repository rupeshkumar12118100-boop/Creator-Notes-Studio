package com.example.util

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object TitleDateFormatter {
    fun formatSavedDate(timestamp: Long): String {
        if (timestamp <= 0L) return "Date unavailable"
        return SimpleDateFormat("dd MMMM yyyy", Locale.getDefault()).format(Date(timestamp))
    }

    fun formatSavedTime(timestamp: Long): String {
        if (timestamp <= 0L) return ""
        return SimpleDateFormat("hh:mm a", Locale.getDefault()).format(Date(timestamp))
    }

    fun formatSavedDateTime(timestamp: Long): String {
        if (timestamp <= 0L) return "Date unavailable"
        return "${formatSavedDate(timestamp)} • ${formatSavedTime(timestamp)}"
    }

    fun formatUsageDateTime(timestamp: Long?): String {
        if (timestamp == null || timestamp <= 0L) return "Not recorded"
        return "${formatSavedDate(timestamp)} • ${formatSavedTime(timestamp)}"
    }
}
