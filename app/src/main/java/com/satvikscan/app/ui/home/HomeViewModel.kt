package com.satvikscan.app.ui.home

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

enum class ScanMode {
    BARCODE,
    OCR
}

class HomeViewModel : ViewModel() {

    // open camera according mode like ocr/scanning
    private val _scanMode = MutableStateFlow(ScanMode.BARCODE)
    val scanMode: StateFlow<ScanMode> = _scanMode

    fun changeScanMode(mode: ScanMode) {
        _scanMode.value = mode
    }
}
