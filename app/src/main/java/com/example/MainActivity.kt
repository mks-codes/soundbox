package com.example

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.db.AppDatabase
import com.example.data.repository.PaymentRepository
import com.example.ui.PaymentViewModel
import com.example.ui.PaymentViewModelFactory
import com.example.ui.components.PaymentPopupOverlay
import com.example.ui.components.SubscriptionDialog
import com.example.ui.screens.HistoryScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.theme.SoundboxTheme
import com.razorpay.Checkout
import com.razorpay.PaymentData
import com.razorpay.PaymentResultWithDataListener

enum class Screen {
    HOME,
    HISTORY,
    SETTINGS
}

class MainActivity : ComponentActivity(), PaymentResultWithDataListener {

    private val viewModel: PaymentViewModel by viewModels {
        val db = AppDatabase.getDatabase(applicationContext)
        val repo = PaymentRepository(db.paymentDao(), applicationContext)
        PaymentViewModelFactory(repo, applicationContext)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            SoundboxTheme {
                SoundboxApp(viewModel = viewModel)
            }
        }
    }

    override fun onResume() {
        super.onResume()
        viewModel.refreshPermissionState()
    }

    override fun onPaymentSuccess(razorpayPaymentId: String?, paymentData: PaymentData?) {
        viewModel.activateSubscription()
        Toast.makeText(
            this,
            "🎉 Razorpay Payment Successful! Txn ID: ${razorpayPaymentId ?: ""}",
            Toast.LENGTH_LONG
        ).show()
    }

    override fun onPaymentError(code: Int, response: String?, paymentData: PaymentData?) {
        Toast.makeText(
            this,
            "Razorpay Payment: ${response ?: "Payment cancelled or stopped"}",
            Toast.LENGTH_SHORT
        ).show()
    }
}

@Composable
fun SoundboxApp(viewModel: PaymentViewModel) {
    var currentScreen by remember { mutableStateOf(Screen.HOME) }
    val snackbarHostState = remember { SnackbarHostState() }

    val isPermissionGranted by viewModel.isPermissionGranted.collectAsStateWithLifecycle()
    val isSoundboxActive by viewModel.isSoundboxActive.collectAsStateWithLifecycle()
    val todayCount by viewModel.todayCount.collectAsStateWithLifecycle()
    val todayTotal by viewModel.todayTotal.collectAsStateWithLifecycle()
    val latestPayment by viewModel.latestPayment.collectAsStateWithLifecycle()
    val allPayments by viewModel.allPayments.collectAsStateWithLifecycle()
    val enabledPackages by viewModel.enabledPackages.collectAsStateWithLifecycle()
    val customApps by viewModel.customApps.collectAsStateWithLifecycle()
    val voiceEnabled by viewModel.voiceEnabled.collectAsStateWithLifecycle()
    val chimeEnabled by viewModel.chimeEnabled.collectAsStateWithLifecycle()
    val speechRate by viewModel.speechRate.collectAsStateWithLifecycle()
    val speechVolume by viewModel.speechVolume.collectAsStateWithLifecycle()
    val soundLanguage by viewModel.soundLanguage.collectAsStateWithLifecycle()
    val isSubscribed by viewModel.isSubscribed.collectAsStateWithLifecycle()
    val announcedCount by viewModel.announcedCount.collectAsStateWithLifecycle()
    val razorpayKeyId by viewModel.razorpayKeyId.collectAsStateWithLifecycle()
    val razorpayPaymentLink by viewModel.razorpayPaymentLink.collectAsStateWithLifecycle()
    val currentOverlayRecord by viewModel.currentPaymentOverlay.collectAsStateWithLifecycle()

    var showSubscriptionDialog by remember { mutableStateOf(false) }


    LaunchedEffect(Unit) {
        viewModel.simulationMessage.collect { msg ->
            snackbarHostState.showSnackbar(msg)
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(snackbarHostState) },
            bottomBar = {
                NavigationBar(
                    containerColor = androidx.compose.material3.MaterialTheme.colorScheme.surface,
                    tonalElevation = 3.dp
                ) {
                    NavigationBarItem(
                        selected = currentScreen == Screen.HOME,
                        onClick = { currentScreen = Screen.HOME },
                        icon = { Icon(Icons.Default.Home, contentDescription = "Home") },
                        label = { Text("Home") },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = androidx.compose.ui.graphics.Color.White,
                            indicatorColor = com.example.ui.theme.PolishBluePrimary
                        )
                    )
                    NavigationBarItem(
                        selected = currentScreen == Screen.HISTORY,
                        onClick = { currentScreen = Screen.HISTORY },
                        icon = { Icon(Icons.Default.History, contentDescription = "History") },
                        label = { Text("History") },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = androidx.compose.ui.graphics.Color.White,
                            indicatorColor = com.example.ui.theme.PolishBluePrimary
                        )
                    )
                    NavigationBarItem(
                        selected = currentScreen == Screen.SETTINGS,
                        onClick = { currentScreen = Screen.SETTINGS },
                        icon = { Icon(Icons.Default.Settings, contentDescription = "Settings") },
                        label = { Text("Settings") },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = androidx.compose.ui.graphics.Color.White,
                            indicatorColor = com.example.ui.theme.PolishBluePrimary
                        )
                    )
                }
            }
        ) { paddingValues ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
            ) {
                AnimatedContent(
                    targetState = currentScreen,
                    transitionSpec = { fadeIn() togetherWith fadeOut() },
                    label = "screen_transition"
                ) { screen ->
                    when (screen) {
                        Screen.HOME -> HomeScreen(
                            isPermissionGranted = isPermissionGranted,
                            isSoundboxActive = isSoundboxActive,
                            todayCount = todayCount,
                            todayTotal = todayTotal,
                            latestPayment = latestPayment,
                            recentPayments = allPayments,
                            soundLanguage = soundLanguage,
                            isSubscribed = isSubscribed,
                            announcedCount = announcedCount,
                            onActiveToggle = { viewModel.setSoundboxActive(it) },
                            onRefreshPermission = { viewModel.refreshPermissionState() },
                            onSetSoundLanguage = { viewModel.setSoundLanguage(it) },
                            onPlayTestSound = { viewModel.showTestOverlay() },
                            onOpenSubscription = { showSubscriptionDialog = true },
                            onNavigateToHistory = { currentScreen = Screen.HISTORY },
                            onNavigateToSettings = { currentScreen = Screen.SETTINGS }
                        )

                        Screen.HISTORY -> HistoryScreen(
                            payments = allPayments,
                            onBack = { currentScreen = Screen.HOME },
                            onClearHistory = { viewModel.clearHistory() }
                        )

                        Screen.SETTINGS -> SettingsScreen(
                            isPermissionGranted = isPermissionGranted,
                            enabledPackages = enabledPackages,
                            customApps = customApps,
                            voiceEnabled = voiceEnabled,
                            chimeEnabled = chimeEnabled,
                            speechRate = speechRate,
                            speechVolume = speechVolume,
                            soundLanguage = soundLanguage,
                            isSubscribed = isSubscribed,
                            razorpayKeyId = razorpayKeyId,
                            razorpayPaymentLink = razorpayPaymentLink,
                            onBack = { currentScreen = Screen.HOME },
                            onToggleAppEnabled = { pkg, enabled -> viewModel.toggleAppEnabled(pkg, enabled) },
                            onSetVoiceEnabled = { viewModel.setVoiceEnabled(it) },
                            onSetChimeEnabled = { viewModel.setChimeEnabled(it) },
                            onSetSpeechRate = { viewModel.setSpeechRate(it) },
                            onSetSpeechVolume = { viewModel.setSpeechVolume(it) },
                            onSetSoundLanguage = { viewModel.setSoundLanguage(it) },
                            onSetRazorpayKeyId = { viewModel.setRazorpayKeyId(it) },
                            onSetRazorpayPaymentLink = { viewModel.setRazorpayPaymentLink(it) },
                            onOpenSubscription = { showSubscriptionDialog = true },
                            onAddCustomApp = { name, pkg -> viewModel.addCustomApp(name, pkg) },
                            onPlayTestSound = { viewModel.playTestSound() },
                            onRefreshPermission = { viewModel.refreshPermissionState() }
                        )
                    }

                }
            }
        }

        // Pop-up overlay when a payment is received or tested
        PaymentPopupOverlay(
            paymentRecord = currentOverlayRecord,
            onDismiss = { viewModel.dismissOverlay() }
        )

        if (showSubscriptionDialog) {
            SubscriptionDialog(
                isSubscribed = isSubscribed,
                razorpayKeyId = razorpayKeyId,
                razorpayPaymentLink = razorpayPaymentLink,
                onDismiss = { showSubscriptionDialog = false },
                onSubscribe = { viewModel.activateSubscription() },
                onSetRazorpayLink = { viewModel.setRazorpayPaymentLink(it) }
            )
        }
    }
}
