package com.satvikscan.app.ui.onboarding

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import com.satvikscan.app.data.local.PreferenceManager

class OnboardingViewModel(application: Application) : AndroidViewModel(application) {

    // make PreferenceManager object
    private val prefManager = PreferenceManager(application)

    // check app first open and check onboarding open or homescreen
    fun hasSelectedDiet(): Boolean {
        return prefManager.getdiet() != null
    }

    fun isOnboardingCompleted(): Boolean {
        return prefManager.isOnboardingCompleted() && prefManager.getdiet() != null
    }

    fun completeOnboarding() {
        prefManager.setOnboardingCompleted(true)
    }

    fun resetAppOnboarding() {
        prefManager.clearAllPreferences()
    }
}
