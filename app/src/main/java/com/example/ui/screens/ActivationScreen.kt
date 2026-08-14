package com.example.ui.screens

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.AminoApplication
import com.example.R
import com.example.ui.components.NeonGamingCard
import com.example.ui.components.NeonGlowButton
import com.example.ui.theme.GamingBackground
import com.example.ui.theme.GamingCardBorder
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonFire
import com.example.ui.theme.NeonGreen
import com.example.ui.theme.NeonOrange
import com.example.ui.theme.NeonRed
import com.example.ui.theme.TelegramBlue
import com.example.ui.theme.TextDim
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextWhite
import kotlinx.coroutines.delay

@Composable
fun ActivationScreen(
    onActivated: () -> Unit
) {
    val context = LocalContext.current
    var step by remember { mutableIntStateOf(1) }
    var codeInput by remember { mutableStateOf("") }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var countdownSeconds by remember { mutableIntStateOf(10) }
    val keyboardController = LocalSoftwareKeyboardController.current

    // Countdown logic for Step 2
    LaunchedEffect(step) {
        if (step == 2) {
            countdownSeconds = 10
            while (countdownSeconds > 0) {
                delay(1000)
                countdownSeconds--
            }
            // Auto complete and activate app
            AminoApplication.instance.preferencesManager.isActivated = true
            AminoApplication.instance.preferencesManager.activationDate = System.currentTimeMillis()
            onActivated()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(GamingBackground)
            .imePadding()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // App Branding Logo
            Box(
                modifier = Modifier
                    .size(110.dp)
                    .clip(CircleShape)
                    .border(BorderStroke(2.dp, NeonOrange), CircleShape)
                    .background(Color(0xFF140A10)),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(id = R.drawable.app_logo),
                    contentDescription = "AMINO AIMBOT Logo",
                    modifier = Modifier.size(96.dp).clip(CircleShape),
                    contentScale = ContentScale.Crop
                )
            }

            Spacer(modifier = Modifier.height(18.dp))

            // App Title
            Text(
                text = "AMINO AIMBOT 🔥☠️",
                fontSize = 24.sp,
                fontWeight = FontWeight.Black,
                color = NeonOrange,
                textAlign = TextAlign.Center
            )

            Text(
                text = "بوابة التفعيل والأمان المتقدمة",
                fontSize = 13.sp,
                color = TextMuted,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(top = 4.dp)
            )

            Spacer(modifier = Modifier.height(28.dp))

            AnimatedContent(
                targetState = step,
                transitionSpec = {
                    (fadeIn() + slideInVertically()).togetherWith(fadeOut() + slideOutVertically())
                },
                label = "activation_step_transition"
            ) { currentStep ->
                if (currentStep == 1) {
                    // STEP 1: Code Verification Screen
                    NeonGamingCard(
                        borderColor = NeonOrange.copy(alpha = 0.5f)
                    ) {
                        Column(
                            modifier = Modifier.padding(20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Text(
                                    text = "أدخل كود التفعيل",
                                    color = TextWhite,
                                    fontSize = 17.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Icon(
                                    imageVector = Icons.Default.Key,
                                    contentDescription = null,
                                    tint = NeonOrange,
                                    modifier = Modifier.size(20.dp)
                                )
                            }

                            Spacer(modifier = Modifier.height(8.dp))

                            Text(
                                text = "يرجى إدخال كود التفعيل المعتمد للمتابعة إلى لوحة التحكم.",
                                color = TextMuted,
                                fontSize = 12.sp,
                                textAlign = TextAlign.Center,
                                lineHeight = 18.sp
                            )

                            Spacer(modifier = Modifier.height(20.dp))

                            // Code input field
                            OutlinedTextField(
                                value = codeInput,
                                onValueChange = {
                                    if (it.length <= 8) {
                                        codeInput = it
                                        errorMessage = null
                                    }
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("activation_code_input"),
                                placeholder = {
                                    Text(
                                        "اكتب كود التفعيل هنا",
                                        color = TextDim,
                                        fontSize = 14.sp,
                                        modifier = Modifier.fillMaxWidth(),
                                        textAlign = TextAlign.Center
                                    )
                                },
                                singleLine = true,
                                textStyle = androidx.compose.ui.text.TextStyle(
                                    color = TextWhite,
                                    fontSize = 20.sp,
                                    fontWeight = FontWeight.Bold,
                                    textAlign = TextAlign.Center,
                                    letterSpacing = 4.sp
                                ),
                                keyboardOptions = KeyboardOptions(
                                    keyboardType = KeyboardType.Number,
                                    imeAction = ImeAction.Done
                                ),
                                keyboardActions = KeyboardActions(
                                    onDone = {
                                        keyboardController?.hide()
                                        verifyCode(codeInput, onValid = { step = 2 }, onError = { errorMessage = it })
                                    }
                                ),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = NeonOrange,
                                    unfocusedBorderColor = GamingCardBorder,
                                    focusedContainerColor = Color(0xFF0C0E17),
                                    unfocusedContainerColor = Color(0xFF0C0E17)
                                ),
                                shape = RoundedCornerShape(12.dp)
                            )

                            // Error state
                            AnimatedVisibility(visible = errorMessage != null) {
                                Row(
                                    modifier = Modifier
                                        .padding(top = 10.dp)
                                        .fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Warning,
                                        contentDescription = null,
                                        tint = NeonRed,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = errorMessage ?: "",
                                        color = NeonRed,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Medium
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(20.dp))

                            // Submit Verification Button
                            NeonGlowButton(
                                text = "تأكيد التفعيل",
                                testTag = "verify_code_button",
                                onClick = {
                                    keyboardController?.hide()
                                    verifyCode(codeInput, onValid = { step = 2 }, onError = { errorMessage = it })
                                },
                                icon = Icons.Default.CheckCircle,
                                gradient = listOf(NeonOrange, NeonFire)
                            )

                            Spacer(modifier = Modifier.height(16.dp))

                            // Blue Developer Telegram Button
                            DeveloperTelegramButton(
                                onClick = {
                                    openUrl(context, "https://t.me/amin_Jaddi")
                                }
                            )
                        }
                    }
                } else {
                    // STEP 2: Join Developer Channel & 10-second countdown
                    NeonGamingCard(
                        borderColor = NeonCyan.copy(alpha = 0.5f)
                    ) {
                        Column(
                            modifier = Modifier.padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "تم التحقق بنجاح! 🎉",
                                color = NeonGreen,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold
                            )

                            Spacer(modifier = Modifier.height(12.dp))

                            Text(
                                text = "يرجى الانضمام إلى قناة المطور الرسمية للحصول على أحدث التحديثات والخوادم السريعة:",
                                color = TextMuted,
                                fontSize = 13.sp,
                                textAlign = TextAlign.Center,
                                lineHeight = 19.sp
                            )

                            Spacer(modifier = Modifier.height(20.dp))

                            // Telegram Channel Button
                            NeonGlowButton(
                                text = "انضمام لقناة التلغرام الرسمية",
                                testTag = "join_telegram_channel_button",
                                onClick = {
                                    openUrl(context, "https://t.me/amino_free_fire")
                                },
                                icon = Icons.Default.Send,
                                gradient = listOf(TelegramBlue, Color(0xFF00A8FF))
                            )

                            Spacer(modifier = Modifier.height(24.dp))

                            // 10s Circular Countdown Progress
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier.size(80.dp)
                            ) {
                                CircularProgressIndicator(
                                    progress = { (10 - countdownSeconds) / 10f },
                                    modifier = Modifier.size(80.dp),
                                    color = NeonCyan,
                                    trackColor = Color(0xFF1E2235),
                                    strokeWidth = 5.dp
                                )
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(
                                        text = "$countdownSeconds",
                                        color = NeonCyan,
                                        fontSize = 22.sp,
                                        fontWeight = FontWeight.Black
                                    )
                                    Text(
                                        text = "ثوانٍ",
                                        color = TextMuted,
                                        fontSize = 9.sp
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(14.dp))

                            Text(
                                text = "جاري فتح التطبيق تلقائيًا بعد الانتهاء...",
                                color = TextMuted,
                                fontSize = 12.sp,
                                textAlign = TextAlign.Center
                            )

                            Spacer(modifier = Modifier.height(16.dp))

                            // Skip / Instant Enter Button
                            Text(
                                text = "دخول التطبيق الآن ⚡",
                                color = NeonCyan,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier
                                    .clickable {
                                        AminoApplication.instance.preferencesManager.isActivated = true
                                        AminoApplication.instance.preferencesManager.activationDate = System.currentTimeMillis()
                                        onActivated()
                                    }
                                    .padding(8.dp)
                                    .testTag("skip_wait_button")
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = "جميع الحقوق محفوظة للمطور AMINO © 2026",
                color = TextDim,
                fontSize = 11.sp,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun DeveloperTelegramButton(
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .height(50.dp)
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .testTag("developer_telegram_button"),
        color = TelegramBlue,
        shape = RoundedCornerShape(12.dp)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = Icons.Default.Send,
                contentDescription = "Telegram",
                tint = Color.White,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                text = "المطور (Telegram)",
                color = Color.White,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

private fun verifyCode(
    code: String,
    onValid: () -> Unit,
    onError: (String) -> Unit
) {
    if (code.trim() == "1493") {
        onValid()
    } else {
        onError("كود التفعيل غير صحيح! تأكد من إدخال 1493")
    }
}

private fun openUrl(context: Context, url: String) {
    try {
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url)).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK
        }
        context.startActivity(intent)
    } catch (e: Exception) {
        Toast.makeText(context, "تعذر فتح الرابط: $url", Toast.LENGTH_SHORT).show()
    }
}
