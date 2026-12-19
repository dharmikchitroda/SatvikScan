package com.satvikscan.app.ui.scan

import android.Manifest
import android.app.Application
import android.content.Context
import android.content.pm.PackageManager
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.util.Log
import androidx.core.content.ContextCompat
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.satvikscan.app.data.remote.RetrofitInstance
import com.satvikscan.app.data.local.AppDatabase
import com.satvikscan.app.data.local.PreferenceManager
import com.satvikscan.app.data.local.ScanHistoryEntity
import com.satvikscan.app.data.model.Product
import com.satvikscan.app.data.model.ProductResponse
import com.satvikscan.app.data.repository.ProductRepository
import com.satvikscan.app.util.ingredientsFilter
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.io.IOException

class ScanViewModel(application: Application) : AndroidViewModel(application) {

    private var lastScannedBarcode: String? = null

    fun isNetworkAvailable(): Boolean {

        val connectivityManager =
            getApplication<Application>().getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager

        val network = connectivityManager.activeNetwork ?: return false

        val capabilities = connectivityManager.getNetworkCapabilities(network) ?: return false

        return capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
    }

    fun retryLastScan(onNoBarcodeAndHasInternet: () -> Unit) {
        if (!isNetworkAvailable()) {
            _productUiState.value = ProductUiState.Error("NO_INTERNET")
            return
        }
        val barcode = lastScannedBarcode
        if (barcode != null) {
            changeProductUiState(barcode)
        } else {
            startScanning()
            onNoBarcodeAndHasInternet()
        }
    }

    // make PreferenceManager object
    private val prefManager = PreferenceManager(application)

    // for this portion permission get or not
    private val _cameraPermission = MutableStateFlow(false)
    val cameraPermission: StateFlow<Boolean> = _cameraPermission

    init {
        checkCameraPermission()
    }

    // stop / start scanner
    private var _isScanning = MutableStateFlow(true)
    val isScanning: StateFlow<Boolean> = _isScanning

    // take response reposetry use and inject object
    private val repository = ProductRepository(RetrofitInstance.api)

    // check current status of api response
    private var _productUiState = MutableStateFlow<ProductUiState>(ProductUiState.Idle)
    val productUiState: StateFlow<ProductUiState> = _productUiState

    // for ingrediant
    private val _ingredients = MutableStateFlow<List<IngredientData>>(emptyList())
    val ingredients: StateFlow<List<IngredientData>> = _ingredients

    // for Roomdatabase
    private val database_obj = AppDatabase.getDatabase(application)
    private val scanHistoryDao = database_obj.scanHistoryDao()

    // use for scan unsupported barcode
    private val _barcodeError = MutableStateFlow<String?>(null)
    val barcodeError: StateFlow<String?> = _barcodeError

    sealed interface ProductUiState {

        data object Idle : ProductUiState
        data object Loading : ProductUiState

        data object ProductNotFound : ProductUiState
        data class Success(val product: ProductResponse) :
            ProductUiState // api respons data as actual object provoded by retrofit

        data class Error(val message: String) : ProductUiState
    }

    fun checkCameraPermission() {
        val isGranted = ContextCompat.checkSelfPermission(
            getApplication(),
            Manifest.permission.CAMERA
        ) == PackageManager.PERMISSION_GRANTED
        _cameraPermission.value = isGranted
    }

    fun onPermissionResult(isGranted: Boolean) {
        _cameraPermission.value = isGranted
    }

    fun stopScanning() {
        _isScanning.value = false
    }

    fun startScanning() {
        _isScanning.value = true
        _productUiState.value = ProductUiState.Idle // reset status to idel
        _ingredients.value = emptyList() // Clear previous ingredients
    }

    fun changeProductUiState(barcode: String) {
        lastScannedBarcode = barcode

        viewModelScope.launch {

            _productUiState.value = ProductUiState.Loading

            if (!isNetworkAvailable()) {
                _productUiState.value = ProductUiState.Error("NO_INTERNET")
                return@launch
            }

            try {
                val currentLang = prefManager.getLanguage().ifEmpty { "en" }
                val currentDiet = prefManager.getdiet() ?: "Swaminarayan"
                val customAvoidList = prefManager.getCustomExclusions()

                val response =
                    repository.getProduct(barcode, currentLang) // return the dataclass object (json->kotlin object )

                // product not found state
                if (response.status == 0 || response.product == null) {

                    _productUiState.value = ProductUiState.ProductNotFound

                } else {
                    //Ingredients text parse and restricted items take
                    val rawIngredientData = response.product?.ingredientsText

                    val filteredList = ingredientsFilter(
                        rawIngredientData = rawIngredientData,
                        currentDiet = currentDiet,
                        customExclusions = customAvoidList
                    )

                    _ingredients.value = filteredList
                    _productUiState.value = ProductUiState.Success(response)

                    // save the result in history screen using of Room
                    val name = response.product?.productName ?: "Unknown Product"
                    val rawIngredients = response.product?.ingredientsText ?: ""
                    val isSafe = filteredList.isEmpty()

                    viewModelScope.launch {
                        scanHistoryDao.insertScan(
                            ScanHistoryEntity(
                                barcode = barcode,
                                productName = name,
                                ingredientsText = rawIngredients,
                                isSatvik = isSafe,
                                timestamp = System.currentTimeMillis(),
                                dietName = currentDiet,
                                imageUrl = response.product?.imageUrl
                            )
                        )

                    }
                }


            } catch (e: Exception) {
                Log.e("ScanViewModel", "API request failed", e)
                if (e is IOException) {
                    _productUiState.value = ProductUiState.Error("NO_INTERNET")
                } else {
                    _productUiState.value =
                        ProductUiState.Error(e.message ?: "Unknown Error occurred")
                }
            }

        }
    }

    fun startOcrScanning() {
        _productUiState.value = ProductUiState.Loading
    }

    // for ocr features
    fun processOcrText(detectedText: String) {
        viewModelScope.launch {
            // _productUiState.value = ProductUiState.Loading

            try {

                if (detectedText.isBlank()) {
                    _productUiState.value =
                        ProductUiState.Error("No text found in the image. Please try again.")
                    return@launch
                } else {
                    val currentDiet = prefManager.getdiet() ?: "Swaminarayan"
                    val customAvoidList = prefManager.getCustomExclusions()

                    val filteredList = ingredientsFilter(
                        rawIngredientData = detectedText,
                        currentDiet = currentDiet,
                        customExclusions = customAvoidList
                    )

                    _ingredients.value = filteredList

                    val productResponse = ProductResponse(
                        code = "OCR_${System.currentTimeMillis()}",
                        status = 1,
                        product = Product(
                            productName = "OCR Scanned Packet",
                            ingredientsText = detectedText,
                            imageUrl = null,
                            imageThumbUrl = null,
                            imageSmallUrl = null
                        )
                    )

                    _productUiState.value = ProductUiState.Success(productResponse)

                    // save in roomDb
                    // Calculate sequential index based on current saved OCRscans

                    val currentHistory = scanHistoryDao.getAllScans().first()
                    val count = currentHistory.count {
                        it.imageUrl.isNullOrEmpty() && it.isSatvik == filteredList.isEmpty()
                    }
                    val allocatedIndex = count % 3

                    scanHistoryDao.insertScan(
                        ScanHistoryEntity(
                            barcode = "OCR_${System.currentTimeMillis()}", // unique ID
                            productName = "Scanned Packet",
                            ingredientsText = detectedText,
                            isSatvik = filteredList.isEmpty(),
                            timestamp = System.currentTimeMillis(),
                            dietName = currentDiet,
                            imageUrl = null, // OCR dont have an image
                            imageIndex = allocatedIndex
                        )
                    )
                }
            } catch (e: Exception) {
                _productUiState.value = ProductUiState.Error(e.message ?: "Unknown Error occurred")
            }
        }
    }

    fun setOcrError(message: String) {
        _productUiState.value = ProductUiState.Error(message)
    }

    fun setBarcodeError(message: String?) {
        _barcodeError.value = message
    }

    fun clearBarcodeError() {
        _barcodeError.value = null
    }
}
