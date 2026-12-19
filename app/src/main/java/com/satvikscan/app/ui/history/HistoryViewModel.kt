package com.satvikscan.app.ui.history

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.satvikscan.app.data.local.AppDatabase
import com.satvikscan.app.data.local.ScanHistoryEntity
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class HistoryViewModel(application: Application) : AndroidViewModel(application) {

    // for Roomdatabase
    private val database_obj = AppDatabase.getDatabase(application)
    private val scanHistoryDao = database_obj.scanHistoryDao()

    // StateFlow to observe scan history updates in UI
    val scanHistory: StateFlow<List<ScanHistoryEntity>> = scanHistoryDao.getAllScans().stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    // delete history using room
    fun deleteScan(barcode: String) {
        viewModelScope.launch {
            scanHistoryDao.deleteScan(barcode)
        }
    }

    // Clear History
    fun clearAllScans() {
        viewModelScope.launch {
            scanHistoryDao.clearAllScans()
        }
    }
}
