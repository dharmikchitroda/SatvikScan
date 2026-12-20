package com.satvikscan.app.ui.onboarding.splash

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.satvikscan.app.R

@Composable
fun DisclaimerConsentScreen(
    onUnderstandClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    var isDataDisclaimerChecked by remember { mutableStateOf(false) }
    var isTermsChecked by remember { mutableStateOf(false) }
    val isButtonEnabled = isDataDisclaimerChecked && isTermsChecked

    val primaryGreen = Color(0xFF00C853)
    val satvikGreen = Color(0xFF1B3A2D)
    val darkCharcoal = Color(0xFF0F172A)
    val slateGrey = Color(0xFF64748B)
    val bodyGrey = Color(0xFF475569)
    val inactiveIndicator = Color(0xFFE5E7EB)
    val cardBgColor = Color.White
    val cardBorderColor = Color(0xFFE2E8F0)

    // Root Column: fillMaxSize, NO scroll here (design preserve)
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFFF7F7F7))
            .padding(bottom = 28.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        // ✅ Image Box: weight(1.15f) SAME as original (design unchanged)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1.15f)
                .padding(top = 24.dp, start = 20.dp, end = 20.dp),
            contentAlignment = Alignment.Center
        ) {
            Image(
                painter = painterResource(id = R.drawable.spash3image),
                contentDescription = "Scan Result Mockup Preview",
                contentScale = ContentScale.Fit,
                modifier = Modifier.fillMaxSize()
            )
        }

        // ✅ Content Column: weight(0.85f) SAME + yahan verticalScroll add kiya
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(0.85f)
                .verticalScroll(rememberScrollState())   // <-- SIRF YAHAN SCROLL
                .padding(horizontal = 24.dp, vertical = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Top
        ) {

            // Tagline + progress (natural height, no weight)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp, bottom = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Text("SatvikScan : ", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = primaryGreen)
                    Text("Read & Acknowledge", fontSize = 14.sp, fontWeight = FontWeight.Medium, color = slateGrey)
                }
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(Modifier.width(42.dp).height(5.dp).clip(RoundedCornerShape(3.dp)).background(inactiveIndicator))
                    Box(Modifier.width(42.dp).height(5.dp).clip(RoundedCornerShape(3.dp)).background(inactiveIndicator))
                    Box(Modifier.width(42.dp).height(5.dp).clip(RoundedCornerShape(3.dp)).background(satvikGreen))
                }
            }

            // ✅ Inner Column: weight(1f) HATAYA (scroll ke andar weight crash karta hai)
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text = buildAnnotatedString {
                        withStyle(SpanStyle(color = darkCharcoal)) { append("Please ") }
                        withStyle(SpanStyle(color = primaryGreen)) { append("Read ") }
                        withStyle(SpanStyle(color = darkCharcoal)) { append("& ") }
                        withStyle(SpanStyle(color = primaryGreen)) { append("Acknowledge") }
                    },
                    fontSize = 18.sp,
                    fontWeight = FontWeight.ExtraBold,
                    textAlign = TextAlign.Center
                )

                // CheckBox Cards Container
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // CHECKBOX CARD 1
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .clickable { isDataDisclaimerChecked = !isDataDisclaimerChecked },
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = if (isDataDisclaimerChecked) Color(0xFFF6FEF9) else cardBgColor),
                        border = BorderStroke(1.2.dp, if (isDataDisclaimerChecked) satvikGreen.copy(alpha = 0.7f) else cardBorderColor),
                        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                    ) {
                        Column(Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 8.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Checkbox(
                                    checked = isDataDisclaimerChecked,
                                    onCheckedChange = { isDataDisclaimerChecked = it },
                                    colors = CheckboxDefaults.colors(checkedColor = satvikGreen, checkmarkColor = Color.White, uncheckedColor = Color(0xFF94A3B8)),
                                    modifier = Modifier.size(22.dp)
                                )
                                Spacer(Modifier.width(10.dp))
                                Text("Our Verified List & Accuracy Goal", fontSize = 13.5.sp, fontWeight = FontWeight.Bold, color = darkCharcoal)
                            }
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = buildAnnotatedString {
                                    append("Results are powered by our ")
                                    withStyle(SpanStyle(fontWeight = FontWeight.Bold, color = satvikGreen)) { append("Satvik verified database") }
                                    append(". We check and add products daily for the ")
                                    withStyle(SpanStyle(fontWeight = FontWeight.Bold, color = darkCharcoal)) { append("highest accuracy") }
                                    append("! For complete certainty, verify via ")
                                    withStyle(SpanStyle(fontWeight = FontWeight.Bold, color = darkCharcoal)) { append("Capture & Discover") }
                                    append(" or physical packaging.")
                                },
                                fontSize = 11.5.sp, color = bodyGrey, lineHeight = 15.sp,
                                modifier = Modifier.padding(start = 32.dp, end = 4.dp)
                            )
                        }
                    }

                    // CHECKBOX CARD 2
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .clickable { isTermsChecked = !isTermsChecked },
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = if (isTermsChecked) Color(0xFFF6FEF9) else cardBgColor),
                        border = BorderStroke(1.2.dp, if (isTermsChecked) satvikGreen.copy(alpha = 0.7f) else cardBorderColor),
                        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                    ) {
                        Column(Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 8.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Checkbox(
                                    checked = isTermsChecked,
                                    onCheckedChange = { isTermsChecked = it },
                                    colors = CheckboxDefaults.colors(checkedColor = satvikGreen, checkmarkColor = Color.White, uncheckedColor = Color(0xFF94A3B8)),
                                    modifier = Modifier.size(22.dp)
                                )
                                Spacer(Modifier.width(10.dp))
                                Text("Helpful Guidance & Terms", fontSize = 13.5.sp, fontWeight = FontWeight.Bold, color = darkCharcoal)
                            }
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = buildAnnotatedString {
                                    append("I agree to the ")
                                    withStyle(SpanStyle(fontWeight = FontWeight.Bold, color = darkCharcoal)) { append("Terms of Service & Privacy Policy") }
                                    append(". SatvikScan is made to help and guide you. Because brands sometimes change ingredients without notice, the final eating decision is your personal choice.")
                                },
                                fontSize = 11.5.sp, color = bodyGrey, lineHeight = 15.sp,
                                modifier = Modifier.padding(start = 32.dp, end = 4.dp)
                            )
                        }
                    }
                }
            }
        }

        // ✅ Button: SAME as original, scroll ke BAHAR, hamesha neeche dikhega
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 24.dp, end = 24.dp, top = 8.dp)
        ) {
            Button(
                onClick = onUnderstandClick,
                enabled = isButtonEnabled,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .shadow(elevation = if (isButtonEnabled) 8.dp else 0.dp, shape = CircleShape, spotColor = satvikGreen.copy(alpha = 0.5f), ambientColor = satvikGreen.copy(alpha = 0.3f)),
                shape = CircleShape,
                border = BorderStroke(1.dp, if (isButtonEnabled) satvikGreen else Color(0xFFCBD5E1)),
                colors = ButtonDefaults.buttonColors(containerColor = satvikGreen, disabledContainerColor = Color(0xFFF1F5F9), contentColor = Color.White, disabledContentColor = Color(0xFF94A3B8)),
                elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp, pressedElevation = 0.dp)
            ) {
                Text("I UNDERSTAND", fontSize = 17.sp, fontWeight = FontWeight.Bold, color = if (isButtonEnabled) Color.White else Color(0xFF94A3B8))
            }
        }
    }
}
