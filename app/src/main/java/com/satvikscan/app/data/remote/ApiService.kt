package com.satvikscan.app.data.remote

import com.satvikscan.app.data.model.ProductResponse
import retrofit2.http.GET
import retrofit2.http.Path

interface ApiService {

    @GET("api/v0/product/{barcode}.json")
    suspend fun getProductDetails(@Path("barcode") barcode: String): ProductResponse

}