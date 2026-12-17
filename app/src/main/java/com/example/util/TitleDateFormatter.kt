package com.example.util

import com.example.ui.i18n.AppLanguage
import com.example.ui.i18n.stringsForLanguage
import java.text.SimpleDateFormat
import java.util.Date

object TitleDateFormatter {
    fun formatSavedDate(timestamp: Long, language: AppLanguage = AppLanguage.ENGLISH): String {
        val strings = stringsForLanguage(language)
        if (timestamp <= 0L) return strings.dateUnavailable
        return SimpleDateFormat("dd MMMM yyyy", language.toJavaLocale()).format(Date(timestamp))
    }

    fun formatSavedTime(timestamp: Long, language: AppLanguage = AppLanguage.ENGLISH): String {
        if (timestamp <= 0L) return ""
        return SimpleDateFormat("hh:mm a", language.toJavaLocale()).format(Date(timestamp))
    }

    fun formatSavedDateTime(timestamp: Long, language: AppLanguage = AppLanguage.ENGLISH): String {
        val strings = stringsForLanguage(language)
        if (timestamp <= 0L) return strings.dateUnavailable
        return "${formatSavedDate(timestamp, language)} • ${formatSavedTime(timestamp, language)}"
    }

    fun formatUsageDateTime(timestamp: Long?, language: AppLanguage = AppLanguage.ENGLISH): String {
        val strings = stringsForLanguage(language)
        if (timestamp == null || timestamp <= 0L) return strings.dateNotRecorded
        return "${formatSavedDate(timestamp, language)} • ${formatSavedTime(timestamp, language)}"
    }
}
