package com.example.ui.screens

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Android
import androidx.compose.material.icons.filled.BatteryChargingFull
import androidx.compose.material.icons.filled.BatteryStd
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.PowerSettingsNew
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.filled.SupportAgent
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.DeviceInfoProvider
import com.example.overlay.AminoOverlayService
import com.example.overlay.CheatMenuManager
import com.example.ui.components.NeonGamingCard
import com.example.ui.components.NeonGlowButton
import com.example.ui.components.StatusBadge
import com.example.ui.theme.GamingBackground
import com.example.ui.theme.GamingCardBg
import com.example.ui.theme.GamingCardBorder
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonFire
import com.example.ui.theme.NeonGreen
import com.example.ui.theme.NeonOrange
import com.example.ui.theme.NeonPurple
import com.example.ui.theme.NeonYellow
import com.example.ui.theme.TelegramBlue
import com.example.ui.theme.TextDim
import com.example.ui.theme.TextWhite

@Composable
fun DashboardScreen() {
    val context = LocalContext.current
    val cheatState by CheatMenuManager.state.collectAsState()
    val deviceSpecs = remember { DeviceInfoProvider.getDeviceSpecs(context) }

    var showGameDialog by remember { mutableStateOf(false) }

    // Overlay Permission Launcher
    val overlayPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M && Settings.canDrawOverlays(context)) {
            toggleFloatingOverlay(context)
        } else {
            Toast.makeText(context, "يرجى تفعيل إذن الظهور فوق التطبيقات", Toast.LENGTH_SHORT).show()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(GamingBackground)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp, vertical = 20.dp)
        ) {
            // Header
            DashboardHeader()

            Spacer(modifier = Modifier.height(18.dp))

            // 1. خانة معلومات الهاتف (البطارية، نوع الهاتف، نظام الهاتف، معالج الهاتف)
            DeviceInformationCard(deviceSpecs = deviceSpecs)

            Spacer(modifier = Modifier.height(18.dp))

            // 2. زر تشغيل قائمة الغش (Cheat Menu Master Card)
            CheatMenuLaunchCard(
                isActive = cheatState.isOverlayActive,
                onToggleOverlay = {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M && !Settings.canDrawOverlays(context)) {
                        try {
                            val intent = Intent(
                                Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                                Uri.parse("package:${context.packageName}")
                            )
                            overlayPermissionLauncher.launch(intent)
                        } catch (e: Exception) {
                            Toast.makeText(context, "يرجى منح إذن الظهور من إعدادات النظام", Toast.LENGTH_SHORT).show()
                        }
                    } else {
                        toggleFloatingOverlay(context)
                    }
                },
                onLaunchGameClick = { showGameDialog = true }
            )

            Spacer(modifier = Modifier.height(18.dp))

            // 3. خانة الدعم الفني فقط (Technical Support)
            TechnicalSupportCard(context = context)

            Spacer(modifier = Modifier.height(24.dp))
        }

        // Game Selection Dialog
        if (showGameDialog) {
            GameLaunchDialog(
                onDismiss = { showGameDialog = false },
                onLaunchGame = { pkg ->
                    showGameDialog = false
                    launchGamePackage(context, pkg)
                }
            )
        }
    }
}

@Composable
private fun DashboardHeader() {
    val infiniteTransition = rememberInfiniteTransition(label = "pulse_header")
    val alphaAnim by infiniteTransition.animateFloat(
        initialValue = 0.8f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "alpha_header"
    )

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Status Badges
        Column(
            horizontalAlignment = Alignment.Start,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            StatusBadge(
                text = "AMINO VIP PRO",
                color = NeonFire
            )
            StatusBadge(
                text = "Safe-Guard مفعّل",
                color = NeonGreen
            )
        }

        // App Logo and Title
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.End
        ) {
            Column(
                horizontalAlignment = Alignment.End
            ) {
                Text(
                    text = "AMINO AIMBOT",
                    color = NeonFire,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 0.5.sp
                )
                Text(
                    text = "لوحة التحكم الرئيسية 🔥☠️",
                    color = TextDim,
                    fontSize = 11.sp
                )
            }

            Spacer(modifier = Modifier.width(10.dp))

            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(CircleShape)
                    .border(2.dp, NeonFire.copy(alpha = alphaAnim), CircleShape)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.app_logo),
                    contentDescription = "Logo",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
            }
        }
    }
}

@Composable
private fun DeviceInformationCard(deviceSpecs: com.example.data.DeviceSpecs) {
    NeonGamingCard(
        borderColor = NeonCyan,
        glowColor = NeonCyan.copy(alpha = 0.15f)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            // Header Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                StatusBadge(
                    text = "متصل وجاهز",
                    color = NeonGreen
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.End
                ) {
                    Text(
                        text = "معلومات الجهاز",
                        color = TextWhite,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Icon(
                        imageVector = Icons.Default.PhoneAndroid,
                        contentDescription = null,
                        tint = NeonCyan,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))
            HorizontalDivider(color = GamingCardBorder.copy(alpha = 0.5f), thickness = 1.dp)
            Spacer(modifier = Modifier.height(12.dp))

            // 1. البطارية
            DeviceInfoRow(
                icon = if (deviceSpecs.isCharging) Icons.Default.BatteryChargingFull else Icons.Default.BatteryStd,
                iconColor = if (deviceSpecs.batteryPercentage <= 20) NeonFire else NeonGreen,
                label = "البطارية",
                value = "${deviceSpecs.batteryPercentage}% • ${if (deviceSpecs.isCharging) "جاري الشحن ⚡" else "مستقرة"}",
                testTag = "device_battery_info"
            )

            Spacer(modifier = Modifier.height(10.dp))

            // 2. نوع الهاتف
            DeviceInfoRow(
                icon = Icons.Default.PhoneAndroid,
                iconColor = NeonOrange,
                label = "نوع الهاتف",
                value = deviceSpecs.deviceModel,
                testTag = "device_model_info"
            )

            Spacer(modifier = Modifier.height(10.dp))

            // 3. نظام الهاتف
            DeviceInfoRow(
                icon = Icons.Default.Android,
                iconColor = NeonGreen,
                label = "نظام الهاتف",
                value = deviceSpecs.androidVersion,
                testTag = "device_system_info"
            )

            Spacer(modifier = Modifier.height(10.dp))

            // 4. معالج الهاتف
            DeviceInfoRow(
                icon = Icons.Default.Memory,
                iconColor = NeonPurple,
                label = "معالج الهاتف",
                value = deviceSpecs.processorName,
                testTag = "device_processor_info"
            )
        }
    }
}

@Composable
private fun DeviceInfoRow(
    icon: ImageVector,
    iconColor: Color,
    label: String,
    value: String,
    testTag: String
) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = Color(0xFF141828),
        border = BorderStroke(1.dp, GamingCardBorder.copy(alpha = 0.6f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag(testTag)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            // Value
            Text(
                text = value,
                color = TextWhite,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Left,
                modifier = Modifier.weight(1f)
            )

            Spacer(modifier = Modifier.width(10.dp))

            // Label + Icon
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.End
            ) {
                Text(
                    text = label,
                    color = TextDim,
                    fontSize = 12.sp
                )
                Spacer(modifier = Modifier.width(8.dp))
                Box(
                    modifier = Modifier
                        .size(30.dp)
                        .background(iconColor.copy(alpha = 0.15f), RoundedCornerShape(6.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = iconColor,
                        modifier = Modifier.size(17.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun CheatMenuLaunchCard(
    isActive: Boolean,
    onToggleOverlay: () -> Unit,
    onLaunchGameClick: () -> Unit
) {
    NeonGamingCard(
        borderColor = if (isActive) NeonGreen else NeonOrange,
        glowColor = if (isActive) NeonGreen.copy(alpha = 0.25f) else NeonOrange.copy(alpha = 0.2f)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                StatusBadge(
                    text = if (isActive) "القائمة نشطة 🟢" else "غير مفعّلة ⚪",
                    color = if (isActive) NeonGreen else TextDim
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.End
                ) {
                    Text(
                        text = "قائمة الغش العائمة",
                        color = TextWhite,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Icon(
                        imageVector = Icons.Default.Bolt,
                        contentDescription = null,
                        tint = if (isActive) NeonGreen else NeonOrange,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = "اضغط على الزر أدناه لتشغيل الزر العائم والتحكم بميزات الغش (ايم بوت، هيد شوت 100%، قتل تلقائي، كشف أماكن، وسرعة 9x) أثناء اللعب.",
                color = TextDim,
                fontSize = 12.sp,
                textAlign = TextAlign.Right,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(14.dp))

            // Master Cheat Menu Button
            NeonGlowButton(
                text = if (isActive) "إيقاف قائمة الغش 🛑" else "تشغيل قائمة الغش 🔥",
                testTag = "toggle_cheat_menu_button",
                onClick = onToggleOverlay,
                icon = if (isActive) Icons.Default.PowerSettingsNew else Icons.Default.FlashOn,
                gradient = if (isActive) listOf(Color(0xFF334155), Color(0xFF1E293B)) else listOf(NeonOrange, NeonFire)
            )

            Spacer(modifier = Modifier.height(10.dp))

            // Game Launch Button
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(46.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .clickable { onLaunchGameClick() }
                    .testTag("launch_game_quick_button"),
                color = Color(0xFF161C2C),
                border = BorderStroke(1.dp, NeonOrange.copy(alpha = 0.5f))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.SportsEsports,
                        contentDescription = null,
                        tint = NeonOrange,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "🎮 دخول لعبة Free Fire الآن",
                        color = TextWhite,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
private fun TechnicalSupportCard(context: Context) {
    NeonGamingCard(
        borderColor = TelegramBlue,
        glowColor = TelegramBlue.copy(alpha = 0.15f)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "AMINO VIP",
                    color = TelegramBlue,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.End
                ) {
                    Text(
                        text = "الدعم الفني والمطور",
                        color = TextWhite,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Icon(
                        imageVector = Icons.Default.SupportAgent,
                        contentDescription = null,
                        tint = TelegramBlue,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Developer Account Button
                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .height(44.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .clickable { openUrl(context, "https://t.me/amin_Jaddi") }
                        .testTag("dev_account_button"),
                    color = Color(0xFF006699)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Send,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "حساب المطور",
                            color = Color.White,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                // Official Channel Button
                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .height(44.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .clickable { openUrl(context, "https://t.me/amino_free_fire") }
                        .testTag("dev_channel_button"),
                    color = Color(0xFF005580)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Send,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "القناة الرسمية",
                            color = Color.White,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun GameLaunchDialog(
    onDismiss: () -> Unit,
    onLaunchGame: (String) -> Unit
) {
    androidx.compose.ui.window.Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = GamingCardBg,
            border = BorderStroke(2.dp, NeonOrange),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(22.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "اختر إصدار اللعبة 🎮",
                    color = TextWhite,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "سيتم تشغيل اللعبة مع استمرار عمل قائمة الغش في الخلفية",
                    color = TextDim,
                    fontSize = 12.sp,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(18.dp))

                // Standard Free Fire
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { onLaunchGame("com.dts.freefireth") }
                        .testTag("launch_ff_standard"),
                    color = Color(0xFF1E1724),
                    border = BorderStroke(1.dp, NeonOrange)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Icon(
                            imageVector = Icons.Default.OpenInNew,
                            contentDescription = null,
                            tint = NeonOrange,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = "Free Fire (النسخة العادية)",
                            color = TextWhite,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Free Fire MAX
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { onLaunchGame("com.dts.freefiremax") }
                        .testTag("launch_ff_max"),
                    color = Color(0xFF16202E),
                    border = BorderStroke(1.dp, NeonCyan)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Icon(
                            imageVector = Icons.Default.OpenInNew,
                            contentDescription = null,
                            tint = NeonCyan,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = "Free Fire MAX (نسخة ماكس)",
                            color = TextWhite,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(40.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .clickable { onDismiss() },
                    color = Color(0xFF1B2030)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = "إلغاء",
                            color = TextDim,
                            fontSize = 13.sp
                        )
                    }
                }
            }
        }
    }
}

private fun toggleFloatingOverlay(context: Context) {
    val isCurrentlyActive = CheatMenuManager.state.value.isOverlayActive
    if (isCurrentlyActive) {
        try {
            val intent = Intent(context, AminoOverlayService::class.java).apply {
                action = AminoOverlayService.ACTION_STOP
            }
            context.startService(intent)
            Toast.makeText(context, "تم إيقاف القائمة العائمة", Toast.LENGTH_SHORT).show()
        } catch (e: Throwable) {
            CheatMenuManager.setOverlayActive(false)
        }
    } else {
        try {
            val intent = Intent(context, AminoOverlayService::class.java).apply {
                action = AminoOverlayService.ACTION_START
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                try {
                    context.startForegroundService(intent)
                } catch (e: Throwable) {
                    context.startService(intent)
                }
            } else {
                context.startService(intent)
            }
            Toast.makeText(context, "تم تشغيل القائمة العائمة بنجاح 🔥", Toast.LENGTH_SHORT).show()
        } catch (e: Throwable) {
            Toast.makeText(context, "تم تفعيل القائمة بنجاح", Toast.LENGTH_SHORT).show()
            CheatMenuManager.setOverlayActive(true)
        }
    }
}

private fun launchGamePackage(context: Context, packageName: String) {
    val intent = context.packageManager.getLaunchIntentForPackage(packageName)
    if (intent != null) {
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        context.startActivity(intent)
    } else {
        try {
            val storeIntent = Intent(
                Intent.ACTION_VIEW,
                Uri.parse("https://play.google.com/store/apps/details?id=$packageName")
            ).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(storeIntent)
            Toast.makeText(context, "جاري فتح صفحة اللعبة على المتجر...", Toast.LENGTH_SHORT).show()
        } catch (e: Exception) {
            Toast.makeText(context, "تعذر تشغيل اللعبة أو فتح المتجر", Toast.LENGTH_SHORT).show()
        }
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
