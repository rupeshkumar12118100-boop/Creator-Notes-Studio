package com.example.ui.i18n

import java.util.Locale

enum class AppLanguage(
    val code: String,
    val displayName: String,
    val shortLabel: String
) {
    HINDI(
        code = "hi",
        displayName = "हिंदी (Hindi)",
        shortLabel = "हिंदी"
    ),
    ENGLISH(
        code = "en",
        displayName = "English",
        shortLabel = "English"
    );

    fun toJavaLocale(): Locale = when (this) {
        HINDI -> Locale("hi", "IN")
        ENGLISH -> Locale.ENGLISH
    }

    companion object {
        val DEFAULT: AppLanguage = HINDI

        fun fromCode(code: String?): AppLanguage {
            return entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: DEFAULT
        }
    }
}
