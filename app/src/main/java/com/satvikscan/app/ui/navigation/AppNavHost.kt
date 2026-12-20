package com.satvikscan.app.ui.navigation

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.BottomAppBar
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.IconButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.ImeAction
import com.satvikscan.app.R
import com.satvikscan.app.ui.diet.CustomExclusionsScreen
import com.satvikscan.app.ui.diet.DietGyanScreen
import com.satvikscan.app.ui.diet.SelectDietScreen
import com.satvikscan.app.ui.history.HistoryScreen
import com.satvikscan.app.ui.home.HomeScreenUI
import com.satvikscan.app.ui.onboarding.WelcomeScreen
import com.satvikscan.app.ui.profile.AboutSatvikScreen
import com.satvikscan.app.ui.profile.LanguageSelectionScreen
import com.satvikscan.app.ui.profile.PrivacyPolicyScreen
import com.satvikscan.app.ui.profile.SendFeedbackScreen
import com.satvikscan.app.ui.profile.UserProfileScreen
import com.satvikscan.app.ui.scan.CameraScanScreen
import com.satvikscan.app.ui.scan.ResultScreen
import com.satvikscan.app.ui.onboarding.splash.ReligiousOnboardingScreen
import com.satvikscan.app.ui.onboarding.splash.ScanDetectOnboardingScreen
import com.satvikscan.app.ui.onboarding.splash.DisclaimerConsentScreen
import com.satvikscan.app.ui.diet.DietViewModel
import com.satvikscan.app.ui.history.HistoryViewModel
import com.satvikscan.app.ui.home.HomeViewModel
import com.satvikscan.app.ui.home.ScanMode
import com.satvikscan.app.ui.onboarding.OnboardingViewModel
import com.satvikscan.app.ui.profile.ProfileViewModel
import com.satvikscan.app.ui.scan.ScanViewModel
import kotlinx.coroutines.launch

@Composable
fun AppNavHost(
    modifier: Modifier = Modifier.fillMaxSize()
) {

    val homeViewModel: HomeViewModel = viewModel()
    val scanViewModel: ScanViewModel = viewModel()
    val historyViewModel: HistoryViewModel = viewModel()
    val profileViewModel: ProfileViewModel = viewModel()
    val onboardingViewModel: OnboardingViewModel = viewModel()
    val dietViewModel: DietViewModel = viewModel()
    val navController = rememberNavController() // return navhostcontroller object

    val navBackStackEntry by navController.currentBackStackEntryAsState()

    val currentRoute = navBackStackEntry?.destination?.route
    // for this both top & bottom bar show or hide
    val showBars = currentRoute == RouteName.HomeScreen
    // only topbar show or hide
    val showTopbar = showBars


    // which screen open when user start the app first time and another time
    val startDestination = remember {
        if (onboardingViewModel.isOnboardingCompleted()) RouteName.HomeScreen else RouteName.ReligiousOnboardingScreen
    }

    // dietName show in topbar
    val dietName by dietViewModel.dietName.collectAsState()

    // current cameramode
    val currentCameramode by homeViewModel.scanMode.collectAsState()

    // Hoisted search state for History top bar
    var isSearchActive by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }
    var showClearHistoryDialog by remember { mutableStateOf(false) }
    val scanHistory by historyViewModel.scanHistory.collectAsState()
    val hasHistory = scanHistory.isNotEmpty()
    val focusManager = LocalFocusManager.current

    // Pager state: 0 = History, 1 = Home, 2 = Profile
    val pagerState = rememberPagerState(initialPage = 1, pageCount = { 3 })
    val coroutineScope = rememberCoroutineScope()
    val currentPage = pagerState.currentPage

    // Reset search state when leaving History tab
    LaunchedEffect(pagerState) {
        snapshotFlow { pagerState.currentPage }.collect { page ->
            if (page != 0) {
                isSearchActive = false
                searchQuery = ""
            }
        }
    }

    Scaffold(modifier = modifier,
        topBar = {
            if (showTopbar) {
                Topbar {
                    when(currentPage) {
                        0 -> {
                            HistoryTopBar(
                                isSearchActive = isSearchActive,
                                searchQuery = searchQuery,
                                onSearchActiveChange = { isSearchActive = it },
                                onSearchQueryChange = { searchQuery = it },
                                onDeleteClick = { showClearHistoryDialog = true },
                                hasHistory = hasHistory
                            )
                        }
                        1 -> {
                            homeScreentopbar(dietName)
                        }
                        2 -> {
                            ProfileScreentopbar()
                        }
                    }
                }
            }

    }, bottomBar = {
        if (showBars) {
            BottomBar(
                currentPage = currentPage,
                moveScanscreen = {
                    coroutineScope.launch {
                        pagerState.scrollToPage(1)
                    }
                    if (currentCameramode != ScanMode.BARCODE) homeViewModel.changeScanMode(ScanMode.BARCODE)
                    scanViewModel.startScanning()
                    navController.navigate(RouteName.CameraScreen) {
                        launchSingleTop = true
                    }
                },
                moveHisscreen = {
                    coroutineScope.launch {
                        pagerState.animateScrollToPage(0)
                    }
                },
                moveProfilescreen = {
                    coroutineScope.launch {
                        pagerState.animateScrollToPage(2)
                    }
                }
            )
        }
    }) { paddingValues ->

        NavHost(
            navController, startDestination = startDestination, modifier = Modifier.fillMaxSize()
        ) {

            composable(RouteName.HomeScreen) {
                // BackHandler: if user is on History or Profile page, go back to Home tab
                BackHandler(enabled = currentPage != 1) {
                    coroutineScope.launch {
                        pagerState.animateScrollToPage(1)
                    }
                }

                HorizontalPager(
                    state = pagerState,
                    modifier = Modifier.fillMaxSize()
                ) { page ->
                    when (page) {
                        0 -> {
                            HistoryScreen(
                                paddingValues = paddingValues,
                                onStartScanningClick = {
                                    if (currentCameramode != ScanMode.BARCODE) homeViewModel.changeScanMode(
                                        ScanMode.BARCODE
                                    )
                                    scanViewModel.startScanning()
                                    navController.navigate(RouteName.CameraScreen) {
                                        launchSingleTop = true
                                    }
                                },
                                viewModel = historyViewModel,
                                currentDiet = dietName,
                                isSearchActive = isSearchActive,
                                searchQuery = searchQuery,
                                onSearchActiveChange = { isSearchActive = it },
                                onSearchQueryChange = { searchQuery = it },
                                showClearHistoryDialog = showClearHistoryDialog,
                                onShowClearHistoryDialogChange = { showClearHistoryDialog = it }
                            )
                        }
                        1 -> {
                            HomeScreenUI(
                                paddingValues = paddingValues,
                                onScanPhotoclick = {
                                    if (currentCameramode != ScanMode.OCR) homeViewModel.changeScanMode(
                                        ScanMode.OCR
                                    )
                                    scanViewModel.startScanning()
                                    navController.navigate(RouteName.CameraScreen) {
                                        launchSingleTop = true
                                    }
                                },
                                onScanBarcodescan = {
                                    if (currentCameramode != ScanMode.BARCODE) homeViewModel.changeScanMode(
                                        ScanMode.BARCODE
                                    )

                                    scanViewModel.startScanning()

                                    navController.navigate(RouteName.CameraScreen) {
                                        launchSingleTop = true
                                    }
                                },
                                dietName = dietName
                            )
                        }
                        2 -> {
                            UserProfileScreen(
                                paddingValues = paddingValues,
                                viewModel = profileViewModel,
                                dietName = dietName,
                                onBackClick = {
                                    coroutineScope.launch {
                                        pagerState.animateScrollToPage(1)
                                    }
                                },
                                onChangeDietClick = { navController.navigate(RouteName.SelectDietScreen) },
                                onCustomExclusionsClick = { navController.navigate(RouteName.CustomExclusionsScreen) },
                                onDietGyanClick = { dietType ->
                                    navController.navigate("${RouteName.DietGyanScreen}/$dietType")
                                },
                                onPrivacyPolicyClick = {
                                    navController.navigate(RouteName.PrivacyPolicyScreen)
                                },
                                onAboutClick = {
                                    navController.navigate(RouteName.AboutSatvikScreen)
                                },
                                onFeedbackClick = {
                                    navController.navigate(RouteName.FeedbackScreen)
                                },
                                onLanguageClick = {
                                    navController.navigate(RouteName.LanguageSelectionScreen)
                                }
                            )
                        }
                    }
                }
            }


            composable(RouteName.CameraScreen) {

                val uiState = scanViewModel.productUiState.collectAsState().value

                CameraScanScreen(
                    viewModel = scanViewModel,
                    cameramode = currentCameramode,
                    onBackClick = {
                        scanViewModel.startScanning()
                        navController.popBackStack()
                    }
                )

                LaunchedEffect(uiState) {
                    if ( uiState != ScanViewModel.ProductUiState.Idle &&
                        !(uiState is ScanViewModel.ProductUiState.Error && uiState.message == "NO_INTERNET")
                    ) {
                        navController.navigate(
                            RouteName.ResultScreen
                        ) {
                            // remove the last screen from the stack
                            popUpTo(RouteName.CameraScreen) { inclusive = true }
                            launchSingleTop = true
                        }
                    }
                }

            }

            composable(RouteName.ResultScreen ) {

                ResultScreen(
                    viewModel = scanViewModel,
                    currentScanMode = currentCameramode,
                    modifier = Modifier
                        .fillMaxSize()
                        .statusBarsPadding(),
                    onBackClick = {
                        scanViewModel.startScanning()
                        navController.popBackStack()
                    },
                    onScanAgainClick = {
                        scanViewModel.startScanning()
                        navController.navigate(RouteName.CameraScreen) {
                            popUpTo(RouteName.HomeScreen)
                            launchSingleTop = true
                        }
                    },
                    dietName = dietName,
                    scanIngredient = {
                        if (currentCameramode != ScanMode.OCR) homeViewModel.changeScanMode(ScanMode.OCR)
                        scanViewModel.startScanning()
                        navController.navigate(RouteName.CameraScreen) {
                            popUpTo(RouteName.ResultScreen) { inclusive = true }
                            launchSingleTop = true
                        }
                    },
                    onFeedbackClick = {
                        navController.navigate(RouteName.FeedbackScreen)
                    }
                )

            }
            composable(RouteName.ReligiousOnboardingScreen) {
                ReligiousOnboardingScreen(
                    onLetsBeginClick = {
                        navController.navigate(RouteName.ScanDetectOnboardingScreen)
                    }
                )
            }

            composable(RouteName.ScanDetectOnboardingScreen) {
                ScanDetectOnboardingScreen(
                    onNextClick = {
                        navController.navigate(RouteName.DisclaimerConsentScreen)
                    }
                )
            }

            composable(RouteName.DisclaimerConsentScreen) {
                DisclaimerConsentScreen(
                    onUnderstandClick = {
                        navController.navigate(RouteName.WelcomeScreen) {
                            popUpTo(RouteName.ReligiousOnboardingScreen) { inclusive = true }
                        }
                    }
                )
            }

            composable(RouteName.WelcomeScreen) {
                WelcomeScreen(
                    onContinueClick = { selectedDiet ->
                        // save Diet
                        dietViewModel.updateDiet(selectedDiet)

                        if (selectedDiet == "Custom") {
                            // Don't completeOnboarding() here — wait until user saves exclusions
                            // Don't popUpTo WelcomeScreen — so Back goes back to WelcomeScreen
                            navController.navigate(RouteName.CustomExclusionsScreen)
                        } else {
                            onboardingViewModel.completeOnboarding()
                            navController.navigate(RouteName.HomeScreen) {
                                // Clear entire back stack — onboarding never reachable again
                                popUpTo(0) { inclusive = true }
                            }
                        }
                    })
            }

            composable(RouteName.CustomExclusionsScreen) {
                // Onboarding flow: isOnboardingCompleted() = false (completeOnboarding not called yet)
                // Settings flow: isOnboardingCompleted() = true (already completed long ago)
                val isOnboarding = !onboardingViewModel.isOnboardingCompleted()

                CustomExclusionsScreen(
                    viewModel = dietViewModel,
                    onBackClick = {
                        navController.popBackStack()
                    },
                    onSaveClick = if (isOnboarding) {
                        {
                            onboardingViewModel.completeOnboarding()
                            navController.navigate(RouteName.HomeScreen) {
                                popUpTo(0) { inclusive = true }
                            }
                        }
                    } else null // Settings flow: Save uses onBackClick (existing behavior)
                )
            }

            composable(RouteName.SelectDietScreen) {
                SelectDietScreen(
                    viewModel = dietViewModel,
                    onContinueClick = { selectedDiet ->
                        navController.popBackStack()
                    },
                    onCustomClick = {
                        navController.navigate(RouteName.CustomExclusionsScreen) {
                            popUpTo(RouteName.SelectDietScreen) { inclusive = true }
                        }
                    })
            }

            composable("${RouteName.DietGyanScreen}/{dietType}") { backStackEntry ->
                val dietType = backStackEntry.arguments?.getString("dietType") ?: "Jain"
                DietGyanScreen(
                    dietType = dietType,
                    onBackClick = { navController.popBackStack() }
                )
            }

            composable(RouteName.PrivacyPolicyScreen) {
                PrivacyPolicyScreen(
                    onBackClick = { navController.popBackStack() }
                )
            }

            composable(RouteName.AboutSatvikScreen) {
                AboutSatvikScreen(
                    onBackClick = { navController.popBackStack() },
                    onPrivacyPolicyClick = { navController.navigate(RouteName.PrivacyPolicyScreen) },
                )
            }

            composable(RouteName.FeedbackScreen) {
                SendFeedbackScreen(
                    onBackClick = { navController.popBackStack() }
                )
            }

            composable(RouteName.LanguageSelectionScreen) {
                LanguageSelectionScreen(
                    viewModel = profileViewModel,
                    onBackClick = { navController.popBackStack() },
                    onContinueClick = { navController.popBackStack() }
                )
            }


        }
    }
}




@Composable
fun Topbar(
    content: @Composable () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                Brush.verticalGradient(
                    colors = listOf(Color(0xFFBEF3CE), Color(0xFFFAFAFA))
                )
            )
            .statusBarsPadding()
            .height(48.dp)
            .padding(horizontal = 16.dp),
        contentAlignment = Alignment.CenterStart
    ) {
        content()
    }
}


@Composable
fun BottomBar(
    currentPage: Int,
    moveScanscreen: () -> Unit,
    moveHisscreen: () -> Unit,
    moveProfilescreen: () -> Unit
) {
    BottomAppBar(
        containerColor = Color.White, tonalElevation = 0.dp
    ) {
        Row(
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {

            // History
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.clickable {
                    moveHisscreen()
                }) {
                Icon(
                    painter = painterResource(R.drawable.baseline_history_24),
                    contentDescription = stringResource(R.string.bottom_bar_history),
                    tint = if (currentPage == 0) Color(0xFF1B3A2D) else Color.Gray,
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = stringResource(R.string.bottom_bar_history),
                    fontSize = 11.sp,
                    color = if (currentPage == 0) Color(0xFF1B3A2D) else Color.Gray
                )
            }

            // Scan
            Column(
                horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.clickable {
                    moveScanscreen()
                }) {
                Box(
                    modifier = Modifier
                        .size(54.dp)
                        .background(
                            brush = Brush.verticalGradient(
                                colors = listOf(Color(0xFF2E7D32), Color(0xFF1B5E20))
                            ), shape = CircleShape
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        painter = painterResource(R.drawable.barcode_scan__1_),
                        contentDescription = stringResource(R.string.bottom_bar_scan),
                        tint = Color.White,
                        modifier = Modifier.size(50.dp)
                    )
                }
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = stringResource(R.string.bottom_bar_scan),
                    fontSize = 11.sp,
                    color = Color(0xFF1B3A2D),
                    fontWeight = FontWeight.Bold
                )
            }

            // Profile
            Column(
                horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.clickable {
                    moveProfilescreen()
                }) {
                Icon(
                    painter = painterResource(R.drawable.user),
                    contentDescription = stringResource(R.string.bottom_bar_profile),
                    tint = if (currentPage == 2) Color(0xFF1B3A2D) else Color.Gray,
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = stringResource(R.string.bottom_bar_profile),
                    fontSize = 11.sp,
                    color = if (currentPage == 2) Color(0xFF1B3A2D) else Color.Gray
                )
            }
        }
    }
}

@Composable
fun HistoryTopBar(
    isSearchActive: Boolean,
    searchQuery: String,
    onSearchActiveChange: (Boolean) -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onDeleteClick: () -> Unit,
    hasHistory: Boolean = true
) {
    val focusManager = LocalFocusManager.current
    if (isSearchActive) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = {
                onSearchQueryChange("")
                onSearchActiveChange(false)
                focusManager.clearFocus()
            }) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Close Search",
                    tint = Color(0xFF1B3A2D)
                )
            }
            TextField(
                value = searchQuery,
                onValueChange = { onSearchQueryChange(it) },
                placeholder = { Text(stringResource(R.string.topbar_search_placeholder), color = Color.Gray) },
                textStyle = TextStyle(
                    color = Color.Black,
                    fontSize = 16.sp
                ),
                modifier = Modifier
                    .weight(1f)
                    .height(50.dp),
                colors = TextFieldDefaults.colors(
                    focusedTextColor = Color.Black,
                    unfocusedTextColor = Color.Black,
                    focusedContainerColor = Color.Transparent,
                    unfocusedContainerColor = Color.Transparent,
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent,
                    cursorColor = Color(0xFF1B3A2D)
                ),
                singleLine = true,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions(onSearch = { focusManager.clearFocus() })
            )

            if (searchQuery.isNotEmpty()) {
                IconButton(onClick = { onSearchQueryChange("") }) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Clear Text",
                        tint = Color(0xFF1B3A2D)
                    )
                }
            }
        }
    } else {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = stringResource(R.string.topbar_history_title),
                fontSize = 24.sp,
                fontWeight = FontWeight.ExtraBold,
                color = Color(0xFF1B3A2D),
                textAlign = TextAlign.Center
            )

            Row(verticalAlignment = Alignment.CenterVertically) {
                if (hasHistory) {
                    IconButton(onClick = { onSearchActiveChange(true) }) {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = "Search",
                            tint = Color(0xFF1B3A2D),
                            modifier = Modifier.size(28.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(4.dp))
                    IconButton(onClick = onDeleteClick) {
                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = "Clear History",
                            tint = Color(0xFF1B3A2D),
                            modifier = Modifier.size(28.dp)
                        )
                    }
                }
            }
        }
    }
}
@Composable
fun homeScreentopbar(dietName: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        // SatvikScan Logo with leaf icon
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {

            Text(
                "SatvikScan",
                fontSize = 24.sp,
                fontWeight = FontWeight.ExtraBold,
                color = Color(0xFF1B3A2D)
            )
        }

        // Premium Diet Capsule
        val dietIconRes = when {
            dietName.contains("Swaminarayan", ignoreCase = true) -> R.drawable.swaminarayan_tilak
            dietName.contains("Jain", ignoreCase = true) -> R.drawable.jain_logo
            dietName.contains("Vegetarian", ignoreCase = true) -> R.drawable.vegetarian_logo
            dietName.contains("Custom", ignoreCase = true) -> R.drawable.custom_icon
            else -> R.drawable.leaf_svg
        }
        val dietIconTint = when {
            dietName.contains("Swaminarayan", ignoreCase = true) -> Color(0xFF5D4037)
            dietName.contains("Jain", ignoreCase = true) -> Color(0xFF2E7D32)
            dietName.contains("Vegetarian", ignoreCase = true) -> Color(0xFF1B5E20)
            dietName.contains("Custom", ignoreCase = true) -> Color(0xFF455A64)
            else -> Color(0xFF2E7D32)
        }
        val dietDisplayName = when {
            dietName.contains("Swaminarayan", ignoreCase = true) -> stringResource(R.string.diet_swami_title)
            dietName.contains("Jain", ignoreCase = true) -> stringResource(R.string.diet_jain_title)
            dietName.contains("Vegetarian", ignoreCase = true) -> stringResource(R.string.diet_veg_title)
            dietName.contains("Custom", ignoreCase = true) -> stringResource(R.string.diet_custom_title)
            else -> dietName
        }

        Box(
            modifier = Modifier
                .background(
                    color = Color.White,
                    shape = RoundedCornerShape(24.dp)
                )
                .border(
                    width = 1.dp,
                    color = Color(0xFF1B3A2D).copy(alpha = 0.15f),
                    shape = RoundedCornerShape(24.dp)
                )
                .padding(horizontal = 14.dp, vertical = 7.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    painter = painterResource(id = dietIconRes),
                    contentDescription = null,
                    tint = dietIconTint,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = dietDisplayName,
                    fontSize = 12.sp,
                    color = Color(0xFF1B3A2D),
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 0.3.sp
                )
            }
        }
    }
}

@Composable
fun ProfileScreentopbar() {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = stringResource(R.string.topbar_settings_title),
            fontSize = 24.sp,
            fontWeight = FontWeight.ExtraBold,
            color = Color(0xFF1B3A2D)
        )
    }
}


