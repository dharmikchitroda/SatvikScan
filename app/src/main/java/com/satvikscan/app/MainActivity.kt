package com.satvikscan.app

import android.app.Application
import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.lifecycleScope
import com.satvikscan.app.ui.CommonUi
import com.satvikscan.app.ui.theme.SatvikScanTheme
import com.satvikscan.app.viewmodel.SatvikViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

    private val viewModel: SatvikViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {

        installSplashScreen()

        super.onCreate(savedInstanceState)

        // Applies the initial detected/saved language on app startup
        viewModel.applyStoredLanguage()

        setContent {
            SatvikScanTheme {
                CommonUi()
            }
        }
//        response()
    }

    //    fun response() {
    //        lifecycleScope.launch {
    //            delay(2000)
    //            print("kya hal chal bhai")
//}
    //        }


}
