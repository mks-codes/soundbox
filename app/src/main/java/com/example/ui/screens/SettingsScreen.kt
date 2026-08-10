package com.example.ui.screens

import android.content.Intent
import android.provider.Settings
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.ui.graphics.Color
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.PaymentAppConfig
import com.example.ui.theme.SoundboxErrorRed
import com.example.ui.theme.SoundboxGreenLight
import com.example.ui.theme.SoundboxGreenPrimary
import com.example.ui.theme.SoundboxSuccessCheck

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    isPermissionGranted: Boolean,
    enabledPackages: Set<String>,
    customApps: List<PaymentAppConfig>,
    voiceEnabled: Boolean,
    chimeEnabled: Boolean,
    speechRate: Float,
    speechVolume: Float,
    soundLanguage: String = "hi",
    isSubscribed: Boolean = false,
    razorpayKeyId: String = "rzp_test_SoundboxSub69",
    razorpayPaymentLink: String = "https://razorpay.me/@soundbox",
    onBack: () -> Unit,
    onToggleAppEnabled: (packageName: String, enabled: Boolean) -> Unit,
    onSetVoiceEnabled: (Boolean) -> Unit,
    onSetChimeEnabled: (Boolean) -> Unit,
    onSetSpeechRate: (Float) -> Unit,
    onSetSpeechVolume: (Float) -> Unit,
    onSetSoundLanguage: (String) -> Unit = {},
    onSetRazorpayKeyId: (String) -> Unit = {},
    onSetRazorpayPaymentLink: (String) -> Unit = {},
    onOpenSubscription: () -> Unit = {},
    onAddCustomApp: (appName: String, packageName: String) -> Unit,
    onPlayTestSound: () -> Unit,
    onRefreshPermission: () -> Unit
) {

    val context = LocalContext.current

    var newAppName by remember { mutableStateOf("") }
    var newPackageName by remember { mutableStateOf("") }
    var showAddCustomApp by remember { mutableStateOf(false) }

    val allSupportedApps = remember(enabledPackages, customApps) {
        val list = PaymentAppConfig.DEFAULT_APPS.toMutableList()
        list.addAll(customApps)
        list.distinctBy { it.packageName }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Soundbox Settings",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                },
                navigationIcon = {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("settings_back_button")
                    ) {
                        Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 16.dp)
                .testTag("settings_screen"),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Text(
                    text = "MEMBERSHIP & SUBSCRIPTION",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    letterSpacing = 1.2.sp
                )

                Spacer(modifier = Modifier.height(6.dp))

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (isSubscribed)
                            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f)
                        else MaterialTheme.colorScheme.surface
                    ),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = if (isSubscribed) "Monthly Plan Active" else "Monthly Subscription",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "₹69 / month • Unlimited Payment Sound Alerts",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }

                            Button(
                                onClick = onOpenSubscription,
                                shape = RoundedCornerShape(10.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (isSubscribed) MaterialTheme.colorScheme.primary else com.example.ui.theme.PolishBluePrimary
                                )
                            ) {
                                Text(
                                    text = if (isSubscribed) "Manage" else "Subscribe",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp
                                )
                            }
                        }
                    }
                }
            }
            item {
                Text(
                    text = "REAL DEVICE BACKGROUND SETUP",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    letterSpacing = 1.2.sp
                )

                Spacer(modifier = Modifier.height(6.dp))

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "Ensure 24/7 Background Payment Voice Announcements",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )

                        Text(
                            text = "Android OS may pause background listeners when the screen turns off or the phone enters power saving mode. Follow these steps for 100% reliability on real phones:",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        HorizontalDivider(color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f))

                        // Step 1: Battery saver exemption
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "1. Disable Battery Optimization",
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "Allow app to run unrestricted in background",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    fontSize = 11.sp
                                )
                            }

                            Button(
                                onClick = {
                                    try {
                                        val intent = Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS).apply {
                                            data = android.net.Uri.parse("package:${context.packageName}")
                                        }
                                        context.startActivity(intent)
                                    } catch (e: Exception) {
                                        try {
                                            val intent = Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS)
                                            context.startActivity(intent)
                                        } catch (ex: Exception) {
                                            // Fallback
                                        }
                                    }
                                },
                                shape = RoundedCornerShape(10.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = com.example.ui.theme.PolishBluePrimary)
                            ) {
                                Text("Configure", fontSize = 11.sp)
                            }
                        }

                        // Step 2: Show sensitive notification content on lock screen
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "2. Enable Lock Screen Previews",
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "Allow payment details to show on lock screen so listener can read amounts",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    fontSize = 11.sp
                                )
                            }

                            Button(
                                onClick = {
                                    try {
                                        val intent = Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).apply {
                                            putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
                                        }
                                        context.startActivity(intent)
                                    } catch (e: Exception) {
                                        try {
                                            val intent = Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS)
                                            context.startActivity(intent)
                                        } catch (ex: Exception) {
                                            // Fallback
                                        }
                                    }
                                },
                                shape = RoundedCornerShape(10.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.surfaceVariant,
                                    contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            ) {
                                Text("Open", fontSize = 11.sp)
                            }

                        }

                        // Step 3: Autostart tip for Xiaomi/Realme/Oppo/Vivo
                        Text(
                            text = "💡 For Xiaomi / Realme / Oppo / Vivo devices: Open system App Info for VoicePay Box -> enable 'Autostart' and set 'Battery Saver' to 'No Restrictions'.",
                            style = MaterialTheme.typography.bodySmall,
                            color = com.example.ui.theme.PolishSlate500,
                            fontSize = 11.sp
                        )
                    }
                }
            }

            item {
                Text(
                    text = "NOTIFICATION ACCESS",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    letterSpacing = 1.2.sp
                )


                Spacer(modifier = Modifier.height(6.dp))

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (isPermissionGranted) SoundboxSuccessCheck.copy(alpha = 0.1f)
                        else SoundboxErrorRed.copy(alpha = 0.1f)
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            modifier = Modifier.weight(1f),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = if (isPermissionGranted) Icons.Default.CheckCircle else Icons.Default.Warning,
                                contentDescription = null,
                                tint = if (isPermissionGranted) SoundboxSuccessCheck else SoundboxErrorRed,
                                modifier = Modifier.width(28.dp)
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = if (isPermissionGranted) "Connected ✓" else "Permission Required",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isPermissionGranted) SoundboxSuccessCheck else SoundboxErrorRed
                                )
                                Text(
                                    text = if (isPermissionGranted) "Soundbox service is active and listening"
                                    else "Tap button below to enable Notification Access in System Settings",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        Button(
                            onClick = {
                                val intent = Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS)
                                context.startActivity(intent)
                                onRefreshPermission()
                            },
                            modifier = Modifier.testTag("open_notification_settings_button"),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isPermissionGranted) SoundboxGreenPrimary else SoundboxErrorRed
                            ),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text(if (isPermissionGranted) "Settings" else "Enable", fontSize = 12.sp)
                        }
                    }
                }
            }

            item {
                Text(
                    text = "SUPPORTED PAYMENT APPS",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    letterSpacing = 1.2.sp
                )
            }

            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp)
                    ) {
                        allSupportedApps.forEachIndexed { index, app ->
                            val isChecked = enabledPackages.contains(app.packageName)

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 8.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = app.appName,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = app.packageName,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                                        fontSize = 11.sp
                                    )
                                }

                                Switch(
                                    checked = isChecked,
                                    onCheckedChange = { onToggleAppEnabled(app.packageName, it) },
                                    modifier = Modifier.testTag("app_toggle_${app.id}"),
                                    colors = SwitchDefaults.colors(
                                        checkedTrackColor = SoundboxGreenLight
                                    )
                                )
                            }

                            if (index < allSupportedApps.size - 1) {
                                HorizontalDivider(
                                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f),
                                    thickness = 1.dp
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        if (!showAddCustomApp) {
                            Button(
                                onClick = { showAddCustomApp = true },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("add_custom_app_button"),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.surfaceVariant,
                                    contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                                ),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Icon(imageVector = Icons.Default.Add, contentDescription = null)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Add Custom Payment App Package")
                            }
                        } else {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 8.dp)
                            ) {
                                OutlinedTextField(
                                    value = newAppName,
                                    onValueChange = { newAppName = it },
                                    label = { Text("App Name (e.g. My Bank UPI)") },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("custom_app_name_input"),
                                    shape = RoundedCornerShape(10.dp)
                                )

                                Spacer(modifier = Modifier.height(8.dp))

                                OutlinedTextField(
                                    value = newPackageName,
                                    onValueChange = { newPackageName = it },
                                    label = { Text("Package Name (e.g. com.mybank.upi)") },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("custom_app_package_input"),
                                    shape = RoundedCornerShape(10.dp)
                                )

                                Spacer(modifier = Modifier.height(10.dp))

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.End
                                ) {
                                    Button(
                                        onClick = { showAddCustomApp = false },
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = MaterialTheme.colorScheme.surfaceVariant,
                                            contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    ) {
                                        Text("Cancel")
                                    }

                                    Spacer(modifier = Modifier.width(8.dp))

                                    Button(
                                        onClick = {
                                            if (newAppName.isNotBlank() && newPackageName.isNotBlank()) {
                                                onAddCustomApp(newAppName, newPackageName)
                                                newAppName = ""
                                                newPackageName = ""
                                                showAddCustomApp = false
                                            }
                                        },
                                        colors = ButtonDefaults.buttonColors(containerColor = SoundboxGreenPrimary),
                                        modifier = Modifier.testTag("save_custom_app_button")
                                    ) {
                                        Text("Save App")
                                    }
                                }
                            }
                        }
                    }
                }
            }

            item {
                Text(
                    text = "VOICE ANNOUNCEMENT LANGUAGE",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    letterSpacing = 1.2.sp
                )

                Spacer(modifier = Modifier.height(6.dp))

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "Select Preferred Sound Language",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )

                        Text(
                            text = "Incoming payment notifications will be spoken out loud in your selected language:",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        val languages = listOf(
                            Triple("hi", "हिंदी (Hindi)", "Default • पाँच सौ रुपये प्राप्त हुए"),
                            Triple("mr", "मराठी (Marathi)", "पाचशे रुपये मिळाले"),
                            Triple("en", "English", "Payment received of five hundred rupees")
                        )

                        languages.forEach { (code, name, sampleText) ->
                            val isSelected = soundLanguage.equals(code, ignoreCase = true)
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("lang_option_$code")
                                    .clickable {
                                        onSetSoundLanguage(code)
                                    },
                                shape = RoundedCornerShape(12.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = if (isSelected)
                                        com.example.ui.theme.PolishBluePrimary.copy(alpha = 0.12f)
                                    else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
                                ),
                                border = if (isSelected)
                                    BorderStroke(1.5.dp, com.example.ui.theme.PolishBluePrimary)
                                else null
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Text(
                                                text = name,
                                                style = MaterialTheme.typography.bodyMedium,
                                                fontWeight = FontWeight.Bold,
                                                color = if (isSelected) com.example.ui.theme.PolishBluePrimary else MaterialTheme.colorScheme.onSurface
                                            )
                                            if (code == "hi") {
                                                Spacer(modifier = Modifier.width(8.dp))
                                                Surface(
                                                    shape = RoundedCornerShape(4.dp),
                                                    color = com.example.ui.theme.PolishBluePrimary
                                                ) {
                                                    Text(
                                                        text = "DEFAULT",
                                                        fontSize = 9.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        color = Color.White,
                                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                                    )
                                                }
                                            }
                                        }
                                        Spacer(modifier = Modifier.height(2.dp))
                                        Text(
                                            text = "🔊 $sampleText",
                                            style = MaterialTheme.typography.bodySmall,
                                            fontSize = 11.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }

                                    RadioButton(
                                        selected = isSelected,
                                        onClick = { onSetSoundLanguage(code) },
                                        colors = RadioButtonDefaults.colors(selectedColor = com.example.ui.theme.PolishBluePrimary)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            item {
                Text(
                    text = "SOUND & ANNOUNCEMENT OPTIONS",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    letterSpacing = 1.2.sp
                )
            }


            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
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
                            Column {
                                Text(
                                    text = "Payment Chime Sound",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "Play pleasant chime before announcing amount",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }

                            Switch(
                                checked = chimeEnabled,
                                onCheckedChange = onSetChimeEnabled,
                                modifier = Modifier.testTag("chime_toggle_switch"),
                                colors = SwitchDefaults.colors(checkedTrackColor = SoundboxGreenLight)
                            )
                        }

                        HorizontalDivider(
                            modifier = Modifier.padding(vertical = 12.dp),
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f)
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = "Voice Announcement (TTS)",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "Speak received amount in Indian Rupees",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }

                            Switch(
                                checked = voiceEnabled,
                                onCheckedChange = onSetVoiceEnabled,
                                modifier = Modifier.testTag("voice_toggle_switch"),
                                colors = SwitchDefaults.colors(checkedTrackColor = SoundboxGreenLight)
                            )
                        }

                        HorizontalDivider(
                            modifier = Modifier.padding(vertical = 12.dp),
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f)
                        )

                        Text(
                            text = "Speech Rate (${String.format("%.1f", speechRate)}x)",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )

                        Slider(
                            value = speechRate,
                            onValueChange = onSetSpeechRate,
                            valueRange = 0.5f..1.5f,
                            steps = 9,
                            modifier = Modifier.testTag("speech_rate_slider")
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        Button(
                            onClick = onPlayTestSound,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("test_sound_settings_button"),
                            colors = ButtonDefaults.buttonColors(containerColor = SoundboxGreenPrimary),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(imageVector = Icons.Default.VolumeUp, contentDescription = null)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Test Voice & Chime Sound")
                        }
                    }
                }
            }

            item {
                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}
