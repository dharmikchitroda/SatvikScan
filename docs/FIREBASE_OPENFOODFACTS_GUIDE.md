# 🌿 SatvikScan: Firebase Firestore + OpenFoodFacts Hybrid Integration Guide

> **Document Type:** Architecture & Integration Guide  
> **Repository:** SatvikScan Android App  
This repository's code is being indexed right now. Try again in a few minutes.
repo:dharmikchitroda/SatvikScan language:Batchfile> **Key File:** `app/src/main/java/com/satvikscan/app/data/repository/ProductRepository.kt`

---

## 📌 1. Core Concept (Funda)

1. **Firebase Firestore (Primary & Verified):**
   - Jab user barcode scan karta hai, app pehle Firestore ke `products/{barcode}` me check karti hai.
   - **Golden Rule:** Agar `verificationStatus == "VERIFIED"` hai (jo tune Admin portal me manually green tick kiya hai), tabhi Firebase ka verified data (Studio White-BG Packshot + Sahi Ingredients) return hoga.

2. **OpenFoodFacts API (Secondary Backup):**
   - Agar status `AUTO_IMPORTED` (Needs Review) hai ya barcode Firestore me nahi mila, to app fallback karegi.

3. **Cloud Remote Switch (Bina Play Store Update ke Control):**
   - OpenFoodFacts par jana hai ya nahi, ye Firestore ke **`settings/app_config`** document me **`enableOpenFoodFacts`** field se control hota hai.
   - **Default:** `true` (OpenFoodFacts chalu).
   - **Future me band karna ho:** Tu bas Firebase Console me jakar `enableOpenFoodFacts: false` karega, aur poori duniya ke sabhi users ke phone me OpenFoodFacts turant band ho jayega — **BINA KOI PLAY STORE UPDATE NIKALE!**

---

## 🔄 2. Complete Workflow

```text
               [ Barcode Scan Hua ]
                         │
                         ▼
          ┌─────────────────────────────┐
          │   Firebase Firestore Check  │
          │   (products/{barcode})      │
          └─────────────────────────────┘
                         │
        ┌────────────────┴────────────────┐
        │                                 │
 status == "VERIFIED"?             Not "VERIFIED" ya Not Found?
        │                                 │
        ▼                                 ▼
 ┌──────────────────────┐        ┌───────────────────────────────┐
 │ 100% Verified        │        │ Check Cloud Switch:           │
 │ Firebase Data Use    │        │ Firestore 'settings/app_config│
 │ (White-BG Packshot)  │        └───────────────┬───────────────┘
 └──────────────────────┘                        │
        │                       ┌────────────────┴────────────────┐
        │                       │ enableOpenFoodFacts == true?    │
        │                       ▼                                 ▼
        │             ┌───────────────────┐             ┌───────────────────┐
        │             │ Call OpenFoodFacts│             │ Product Not Found │
        │             │ Retrofit API      │             │ (No 3rd party API)│
        │             └─────────┬─────────┘             └───────────────────┘
        │                       │
        └────────────────┬──────┘
                         ▼
          [ ResultScreen Par Show ]
```

---

## 💻 3. Final Clean Code (`ProductRepository.kt`)

```kotlin
package com.satvikscan.app.data.repository

import android.util.Log
import com.satvikscan.app.Api_Calling.ApiService
import com.satvikscan.app.data.model.Product
import com.satvikscan.app.data.model.ProductResponse
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume

// with use dependecy injection (DI) , call time inject object , will should use  hilt , take paramter obeject of reposetry

class ProductRepository(private val apiService: ApiService) {

    private val firestore = FirebaseFirestore.getInstance()

    // FUTURE TOGGLE:
    // just false conection break api calling to oepn foodfacr
    // Cloud switch: settings/app_config se bina app update ke control

    suspend fun getProduct(barcode: String): ProductResponse {
        try {
            // check documnent Firebase Firestore
            val doc = fetchFirestoreDoc("products", barcode)

            if (doc != null && doc.exists()) {
                val status = doc.getString("verificationStatus")
                Log.d("ProductRepo", "Firestore barcode $barcode status: $status")

                //  take only verified
                if (status == "VERIFIED") {
                    val name = doc.getString("productName") ?: "Unknown Product"
                    val ingredients = doc.getString("ingredientsText") ?: ""

                    // Images: frontImageUrl, imageUrl or nested images.front
                    val frontImg = doc.getString("frontImageUrl")
                        ?: doc.getString("imageUrl")
                        ?: (doc.get("images") as? Map<*, *>)?.get("front") as? String

                    Log.d("ProductRepo", "Serving 100% VERIFIED product from Firebase: $name")

                    return ProductResponse(
                        code = barcode,
                        status = 1,
                        product = Product(
                            productName = name,
                            ingredientsText = ingredients,
                            imageUrl = frontImg,
                            imageThumbUrl = frontImg,
                            imageSmallUrl = frontImg
                        )
                    )
                }
            }
        } catch (e: Exception) {
            Log.e("ProductRepo", "Firebase lookup error for $barcode: ${e.message}")
        }

        // if didnt fetch verified for perticular barcode so   fallback to OpenFoodFacts
        // Cloud Switch: settings/app_config se check karo (Default = true)
        val isFallbackEnabled = fetchFirestoreDoc("settings", "app_config")?.getBoolean("enableOpenFoodFacts") ?: true

        return if (isFallbackEnabled) {
            Log.d("ProductRepo", "Falling back to OpenFoodFacts API for barcode: $barcode")
            apiService.getProductDetails(barcode)
        } else {
            ProductResponse(code = barcode, status = 0, product = null)
        }
    }

    private suspend fun fetchFirestoreDoc(collection: String, documentId: String): DocumentSnapshot? =
        suspendCancellableCoroutine { continuation ->
            firestore.collection(collection).document(documentId).get()
                .addOnSuccessListener { doc ->
                    if (continuation.isActive) continuation.resume(doc)
                }
                .addOnFailureListener { e ->
                    Log.w("ProductRepo", "Firestore error on $collection/$documentId: ${e.message}")
                    if (continuation.isActive) continuation.resume(null)
                }
        }
}
```

---

## 🎛️ 4. Future Me Kaise Control Karein?

Firestore Console me jao:
- **Collection:** `settings`
- **Document ID:** `app_config`
- **Field:** `enableOpenFoodFacts` (boolean)
  - `true` ➔ OpenFoodFacts backup chalu.
  - `false` ➔ OpenFoodFacts poori duniya ke phones me turant band!

**Play Store update ki zaroorat:** **0% (Khatam!)**
