package com.arista.app.util

import android.content.Context
import android.content.res.Resources
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.LocaleListCompat
import java.util.Locale

enum class AppLanguage(val tag: String?) {
    SYSTEM(null),
    INDONESIAN("id"),
    ENGLISH("en");

    companion object {
        fun fromStored(value: String?): AppLanguage {
            return entries.firstOrNull { it.name == value } ?: SYSTEM
        }
    }
}

object LanguageManager {
    private const val PREFS_NAME = "arista_prefs"
    private const val KEY_LANGUAGE = "app_language"

    fun getSelectedLanguage(context: Context): AppLanguage {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return AppLanguage.fromStored(prefs.getString(KEY_LANGUAGE, null))
    }

    fun setLanguage(context: Context, language: AppLanguage) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_LANGUAGE, language.name)
            .apply()

        applyLocale(language)
    }

    fun applyInitialLocaleIfNeeded(context: Context) {
        val selected = getSelectedLanguage(context)
        applyLocale(selected)
    }

    private fun applyLocale(language: AppLanguage) {
        val targetTag = when (language) {
            AppLanguage.INDONESIAN -> "id"
            AppLanguage.ENGLISH -> "en"
            AppLanguage.SYSTEM -> {
                val systemLocale = Resources.getSystem().configuration.locales[0] ?: Locale.getDefault()
                when (systemLocale.language.lowercase(Locale.ROOT)) {
                    "in", "id" -> "id"
                    "en" -> "en"
                    else -> "id"
                }
            }
        }
        val currentTags = AppCompatDelegate.getApplicationLocales().toLanguageTags()
        if (currentTags != targetTag) {
            AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags(targetTag))
        }
    }
}
