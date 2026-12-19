package com.satvikscan.app.ui.profile

import android.app.Application
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.LocaleListCompat
import androidx.lifecycle.AndroidViewModel
import com.satvikscan.app.data.local.PreferenceManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import java.util.Locale

class ProfileViewModel(application: Application) : AndroidViewModel(application) {

    // make PreferenceManager object
    private val prefManager = PreferenceManager(application)

    // Supported languages in this app
    private val supportedLanguages = listOf("en", "hi", "gu")

    // load app language — smart init
    private val _appLanguage = MutableStateFlow(resolveInitialLanguage())
    val appLanguage: StateFlow<String> = _appLanguage

    /* Decides which language to use:
      - First install (nothing saved) → auto-detect from phone language
      - Returning user (saved in prefs) → use saved preference
     */
    private fun resolveInitialLanguage(): String {
        // get from we saved in preferce
        val saved = prefManager.getLanguage()

        return if (saved.isNotEmpty()) {
            // User already selected a language before → respect their choice
            saved
        } else {
            // First time install → detect phone language
            val phoneLang = Locale.getDefault().language // return  "gu", "hi", "en"
            val detected = if (phoneLang in supportedLanguages) phoneLang
            else "en"
            // Save it so we don't auto-detect again next time
            prefManager.saveLanguage(detected)
            detected
        }
    }

    // when user manually changes app language from the in-app button
    fun updateLanguage(lang: String) {
        _appLanguage.value = lang
        prefManager.saveLanguage(lang)
        // Apply locale immediately — Android strings switch without restart
        AppCompatDelegate.setApplicationLocales(
            LocaleListCompat.forLanguageTags(lang)
        )
    }

    // Called once from MainActivity before UI loads — applies the resolved language
    fun applyStoredLanguage() {
        val lang = _appLanguage.value
        AppCompatDelegate.setApplicationLocales(
            LocaleListCompat.forLanguageTags(lang)
        )
    }
}
