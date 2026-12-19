package com.satvikscan.app.ui.diet

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import com.satvikscan.app.data.local.PreferenceManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

class DietViewModel(application: Application) : AndroidViewModel(application) {

    // make PreferenceManager object
    private val prefManager = PreferenceManager(application)

    // load diet name
    private val _dietName = MutableStateFlow(prefManager.getdiet() ?: "Swaminarayan")
    val dietName: StateFlow<String> = _dietName

    // load Custom diet name
    private val _customAvoidList = MutableStateFlow(prefManager.getCustomExclusions())
    val customAvoidList: StateFlow<Set<String>> = _customAvoidList

    // when user changes deit
    fun updateDiet(diet: String) {
        _dietName.value = diet
        prefManager.SaveDiet(diet)
    }

    fun addCustomAvoidIngredient(ingredient: String) {

        val clean = ingredient.trim().lowercase()
        if (clean.isEmpty()) return // here stop the fun when empty

        val currentSet = _customAvoidList.value.toMutableSet()

        // currentSet me ae add karenga already nahi hain to true and added
        if (currentSet.add(clean)) {
            _customAvoidList.value = currentSet
            prefManager.saveCustomExclusions(currentSet)
        }
    }

    fun removeCustomAvoidIngredient(ingredient: String) {
        val clean = ingredient.trim().lowercase()
        val currentSet = _customAvoidList.value.toMutableSet()
        if (currentSet.remove(clean)) {
            _customAvoidList.value = currentSet
            prefManager.saveCustomExclusions(currentSet)
        }
    }
}
