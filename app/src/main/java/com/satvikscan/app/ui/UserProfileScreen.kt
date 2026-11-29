package com.satvikscan.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.satvikscan.app.R
import com.satvikscan.app.viewmodel.SatvikViewModel

@Composable
fun UserProfileScreen(
    paddingValues: PaddingValues,
    viewModel: SatvikViewModel,
    onBackClick: () -> Unit,
    onChangeDietClick: () -> Unit,
    onCustomExclusionsClick: () -> Unit,
    onDietGyanClick: (String) -> Unit = {},
    onPrivacyPolicyClick: () -> Unit = {},
    onAboutClick: () -> Unit = {},
    onFeedbackClick: () -> Unit = {},
    onLanguageClick: () -> Unit = {}
) {
    // val isDarkMode by viewModel.isDarkMode.collectAsState()
    val isDarkMode = false
    val dietName by viewModel.dietName.collectAsState()

    val CardBg = Color(0xFFF5F3F3)           // Main Card / List item Background (#f5f3f3)
    val RowIconColor = Color(0xFF333333)     // Dark Gray/Black for main setting icons





    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(if (isDarkMode) Color(0xFF121212) else Color(0xFFFAF9F9))
            .padding(paddingValues)
    ) {


        // Main content inside Column (non-scrollable layout)
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // 2. DIET PREFERENCES section
            SectionHeader(title = stringResource(R.string.profile_section_diet), isDarkMode = isDarkMode, headerColor = Color(0xFF7E8B85))

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        onChangeDietClick()
                    },
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(
                    containerColor = if (isDarkMode) Color(0xFF2E2420) else Color(0xFFFCEEE4)
                ),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Rounded Square Background for Diet Leaf Icon
                    Box(
                        modifier = Modifier
                            .size(52.dp)
                            .background(
                                if (isDarkMode) Color(0xFF4D382B) else Color(0xFFFFF2EC),
                                shape = RoundedCornerShape(14.dp)
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        val iconRes = when (dietName) {
                            "Swaminarayan" -> R.drawable.swaminarayan_tilak
                            "Jain" -> R.drawable.jain_logo
                            "Pure Vegetarian" -> R.drawable.vegetarian_logo
                            else -> R.drawable.custom_icon
                        }
                        Icon(
                            painter = painterResource(iconRes),
                            contentDescription = "Diet preferences",
                            tint = when (dietName) {
                                "Swaminarayan" -> Color(0xFFD35400)
                                "Jain" -> Color(0xFF2E7D32)
                                "Pure Vegetarian" -> Color(0xFF1B5E20)
                                else -> Color(0xFF1B3A2D)
                            },
                            modifier = Modifier.size(28.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(16.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(R.string.profile_active_diet),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFFD35400),
                            letterSpacing = 1.sp
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = when (dietName) {
                                "Swaminarayan" -> stringResource(R.string.diet_swami_title_strict)
                                "Jain" -> stringResource(R.string.diet_jain_title_strict)
                                "Pure Vegetarian" -> stringResource(R.string.diet_veg_title)
                                else -> stringResource(R.string.diet_custom_title)
                            },
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isDarkMode) Color(0xFFFFCCAA) else Color(0xFF5D4037)
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = when (dietName) {
                                "Swaminarayan" -> stringResource(R.string.diet_swami_desc)
                                "Jain" -> stringResource(R.string.diet_jain_desc)
                                "Pure Vegetarian" -> stringResource(R.string.diet_veg_desc)
                                else -> stringResource(R.string.diet_custom_desc)
                            },
                            fontSize = 13.sp,
                            color = if (isDarkMode) Color(0xFFCCB3A3) else Color(0xFF7E726B)
                        )
                    }
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                        contentDescription = "Go",
                        tint = if (isDarkMode) Color(0xFFFFCCAA) else Color(0xFFD35400),
                        modifier = Modifier.size(24.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))


            // 3. RELIGION GUIDE section
            SectionHeader(title = stringResource(R.string.profile_section_religion), isDarkMode = isDarkMode, headerColor = Color(0xFF7E8B85))

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(
                    containerColor = if (isDarkMode) Color(0xFF1E1E1E) else CardBg
                ),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
            ) {
                Column {
                    // Only show the guide matching the active diet
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onDietGyanClick(dietName) }
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(46.dp)
                                .background(
                                    if (isDarkMode) Color(0xFF2C2C2C) else Color.White,
                                    shape = CircleShape
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                painter = painterResource(
                                    when (dietName) {
                                        "Jain" -> R.drawable.jain_guide_logo
                                        "Pure Vegetarian" -> R.drawable.vegetarian_logo
                                        else -> R.drawable.swaminarayan_guide_logo
                                    }
                                ),
                                contentDescription = when (dietName) {
                                    "Jain" -> stringResource(R.string.profile_guide_jain)
                                    "Pure Vegetarian" -> stringResource(R.string.profile_guide_veg)
                                    else -> stringResource(R.string.profile_guide_swami)
                                },
                                tint = when (dietName) {
                                    "Jain" -> if (isDarkMode) Color(0xFF4CAF50) else Color(0xFF2E7D32)
                                    "Pure Vegetarian" -> if (isDarkMode) Color(0xFF4CAF50) else Color(0xFF1B5E20)
                                    else -> if (isDarkMode) Color(0xFFFFB74D) else Color(0xFFD35400)
                                },
                                modifier = Modifier.size(26.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(16.dp))
                        Text(
                            text = when (dietName) {
                                "Jain" -> stringResource(R.string.profile_guide_jain)
                                "Swaminarayan" -> stringResource(R.string.profile_guide_swami)
                                "Pure Vegetarian" -> stringResource(R.string.profile_guide_veg)
                                else -> stringResource(R.string.profile_guide_custom)
                            },
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isDarkMode) Color.White else Color(0xFF1F1F1F),
                            modifier = Modifier.weight(1f)
                        )
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                            contentDescription = "Go",
                            tint = Color.Gray,
                            modifier = Modifier.size(24.dp)
                        )
                    }

                    HorizontalDivider(
                        modifier = Modifier.padding(horizontal = 16.dp),
                        color = if (isDarkMode) Color(0xFF2A2A2A) else Color(0xFFE5E3E3)
                    )

                    // App Language Row
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onLanguageClick() }
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(46.dp)
                                .background(
                                    if (isDarkMode) Color(0xFF2C2C2C) else Color.White,
                                    shape = CircleShape
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                painter = painterResource(R.drawable.ic_language),
                                contentDescription = "App Language",
                                tint = if (isDarkMode) Color(0xFF90CAF9) else Color(0xFF333333),
                                modifier = Modifier.size(26.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(16.dp))
                        Text(
                            text = stringResource(R.string.profile_app_language),
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isDarkMode) Color.White else Color(0xFF1F1F1F),
                            modifier = Modifier.weight(1f)
                        )
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                            contentDescription = "Go",
                            tint = Color.Gray,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // 4. SUPPORT & ABOUT section
            SectionHeader(title = stringResource(R.string.profile_section_support), isDarkMode = isDarkMode, headerColor = Color(0xFF7E8B85))

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(
                    containerColor = if (isDarkMode) Color(0xFF1E1E1E) else CardBg
                ),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
            ) {
                Column {
                    // Send Feedback
                    SupportRow(
                        icon = painterResource(R.drawable.feedback_icon),
                        title = stringResource(R.string.profile_send_feedback),
                        isDarkMode = isDarkMode,
                        iconColor = RowIconColor,
                        onClick = { onFeedbackClick() }
                    )

                    HorizontalDivider(
                        modifier = Modifier.padding(horizontal = 16.dp),
                        color = if (isDarkMode) Color(0xFF2A2A2A) else Color(0xFFE5E3E3)
                    )

                    // Privacy Policy
                    SupportRow(
                        icon = painterResource(R.drawable.policy_icon),
                        title = stringResource(R.string.profile_privacy_policy),
                        isDarkMode = isDarkMode,
                        iconColor = RowIconColor,
                        onClick = { onPrivacyPolicyClick() }
                    )

                    HorizontalDivider(
                        modifier = Modifier.padding(horizontal = 16.dp),
                        color = if (isDarkMode) Color(0xFF2A2A2A) else Color(0xFFE5E3E3)
                    )

                    // About SatvikScan
                    SupportRow(
                        icon = painterResource(R.drawable.info_icon),
                        title = stringResource(R.string.profile_about),
                        isDarkMode = isDarkMode,
                        iconColor = RowIconColor,
                        onClick = { onAboutClick() }
                    )
                }
            }

            // Pushes version and badge down to the bottom of the screen dynamically
            Spacer(modifier = Modifier.weight(1f))

            // 5. Version info footer
            Text(
                text = "v1.0.0",
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
                color = Color.Gray
            )

            Spacer(modifier = Modifier.height(4.dp))

            // Made for Jain & Swaminarayan pill badge
            Box(
                modifier = Modifier
                    .background(
                        if (isDarkMode) Color(0xFF382920) else Color(0xFFFFF2EC),
                        shape = RoundedCornerShape(100.dp)
                    )
                    .padding(horizontal = 16.dp, vertical = 6.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = stringResource(R.string.profile_badge),
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFFD35400),
                    letterSpacing = 0.5.sp
                )
            }

            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}

@Composable
fun SectionHeader(title: String, isDarkMode: Boolean, headerColor: Color) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 4.dp, bottom = 8.dp)
    ) {
        Text(
            text = title,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = if (isDarkMode) Color.Gray else headerColor,
            letterSpacing = 1.sp
        )
    }
}

@Composable
fun SupportRow(
    icon: Painter,
    title: String,
    isDarkMode: Boolean,
    iconColor: Color,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(46.dp)
                .background(
                    if (isDarkMode) Color(0xFF2C2C2C) else Color.White,
                    shape = CircleShape
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                painter = icon,
                contentDescription = title,
                tint = Color.Unspecified,
                modifier = Modifier.size(26.dp)
            )
        }
        Spacer(modifier = Modifier.width(16.dp))
        Text(
            text = title,
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            color = if (isDarkMode) Color.White else Color(0xFF1F1F1F),
            modifier = Modifier.weight(1f)
        )
        Icon(
            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
            contentDescription = "Go",
            tint = Color.Gray,
            modifier = Modifier.size(24.dp)
        )
    }
}