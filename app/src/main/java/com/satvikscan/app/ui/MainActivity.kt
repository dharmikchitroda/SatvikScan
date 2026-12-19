package com.satvikscan.app.ui

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import com.satvikscan.app.ui.navigation.AppNavHost
import com.satvikscan.app.ui.theme.SatvikScanTheme
import com.satvikscan.app.ui.profile.ProfileViewModel

class MainActivity : AppCompatActivity() {

    private val viewModel: ProfileViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {

        installSplashScreen()

        super.onCreate(savedInstanceState)

        // Applies the initial detected/saved language on app startup
        viewModel.applyStoredLanguage()

        setContent {
            SatvikScanTheme {
                AppNavHost()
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