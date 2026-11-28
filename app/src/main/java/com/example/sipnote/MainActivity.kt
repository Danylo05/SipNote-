package com.example.sipnote

import android.os.Bundle
import androidx.fragment.app.FragmentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricPrompt
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.sipnote.data.local.AppDatabase
import com.example.sipnote.data.repository.TastingRepository
import com.example.sipnote.screens.HomeScreen
import com.example.sipnote.screens.InputScreen
import com.example.sipnote.screens.StatsScreen
import com.example.sipnote.ui.theme.SipNoteTheme
import com.example.sipnote.viewmodel.TastingViewModel
import com.example.sipnote.viewmodel.TastingViewModel.TastingViewModelFactory

class MainActivity : FragmentActivity() {

    // State to track if the user is authenticated
    private var isAuthenticated by mutableStateOf(false)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Check if device supports biometrics, then show prompt
        checkBiometricsAndAuthenticate()

        setContent {
            SipNoteTheme {
                val database = AppDatabase.getDatabase(applicationContext)
                val repository = TastingRepository(database.tastingDao())
                val viewModel: TastingViewModel = viewModel(
                    factory = TastingViewModelFactory(repository)
                )

                if (isAuthenticated) {
                    SipNoteApp(viewModel)
                } else {
                    LockedScreen(onUnlockClick = { checkBiometricsAndAuthenticate() })
                }
            }
        }
    }

    private fun checkBiometricsAndAuthenticate() {
        val biometricManager = BiometricManager.from(this)
        val authenticators = BiometricManager.Authenticators.BIOMETRIC_STRONG or
                BiometricManager.Authenticators.DEVICE_CREDENTIAL

        val result = biometricManager.canAuthenticate(authenticators)

        when (result) {
            BiometricManager.BIOMETRIC_SUCCESS -> {
                android.widget.Toast.makeText(this, "Biometrics supported! Showing prompt...", android.widget.Toast.LENGTH_SHORT).show()
                showBiometricPrompt()
            }
            BiometricManager.BIOMETRIC_ERROR_NO_HARDWARE -> {
                android.widget.Toast.makeText(this, "Error: No hardware", android.widget.Toast.LENGTH_LONG).show()
                isAuthenticated = true
            }
            BiometricManager.BIOMETRIC_ERROR_HW_UNAVAILABLE -> {
                android.widget.Toast.makeText(this, "Error: Hardware unavailable", android.widget.Toast.LENGTH_LONG).show()
                isAuthenticated = true
            }
            BiometricManager.BIOMETRIC_ERROR_NONE_ENROLLED -> {
                android.widget.Toast.makeText(this, "Error: No fingerprint enrolled", android.widget.Toast.LENGTH_LONG).show()
                isAuthenticated = true
            }
            else -> {
                android.widget.Toast.makeText(this, "Error: Unknown", android.widget.Toast.LENGTH_LONG).show()
                isAuthenticated = true
            }
        }
    }

    private fun showBiometricPrompt() {
        val executor = ContextCompat.getMainExecutor(this)
        val biometricPrompt = BiometricPrompt(this, executor,
            object : BiometricPrompt.AuthenticationCallback() {
                override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                    super.onAuthenticationSucceeded(result)
                    isAuthenticated = true
                }

                override fun onAuthenticationError(errorCode: Int, errString: CharSequence) {
                    super.onAuthenticationError(errorCode, errString)
                    // Do nothing, user can try again via the button
                }

                override fun onAuthenticationFailed() {
                    super.onAuthenticationFailed()
                    // Fingerprint not recognized, system handles the "try again" message
                }
            })

        val promptInfo = BiometricPrompt.PromptInfo.Builder()
            .setTitle("Unlock SipNote")
            .setSubtitle("Please authenticate to access your journal")
            .setAllowedAuthenticators(
                BiometricManager.Authenticators.BIOMETRIC_STRONG or
                        BiometricManager.Authenticators.DEVICE_CREDENTIAL
            )
            .build()

        biometricPrompt.authenticate(promptInfo)
    }
}

// A simple screen to show behind the biometric prompt
@Composable
fun LockedScreen(onUnlockClick: () -> Unit) {
    Scaffold { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("SipNote is Locked", style = androidx.compose.material3.MaterialTheme.typography.headlineMedium)
            Button(
                onClick = onUnlockClick,
                modifier = Modifier.padding(top = 16.dp)
            ) {
                Text("Unlock")
            }
        }
    }
}

@Composable
fun SipNoteApp(viewModel: TastingViewModel) {
    val navController = rememberNavController()

    Scaffold { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = "home",
            modifier = Modifier.padding(innerPadding)
        ) {
            composable("home") {
                HomeScreen(
                    viewModel = viewModel,
                    onAddClick = { navController.navigate("input") },
                    onStatsClick = { navController.navigate("stats") },
                    onItemClick = { entryId ->
                        navController.navigate("input?entryId=$entryId")
                    }
                )
            }
            composable("input?entryId={entryId}") { backStackEntry ->
                val entryId = backStackEntry.arguments?.getString("entryId")?.toIntOrNull()
                InputScreen(
                    viewModel = viewModel,
                    entryId = entryId,
                    onNavigateBack = { navController.popBackStack() }
                )
            }
            composable("stats") {
                StatsScreen(
                    viewModel = viewModel,
                    onNavigateBack = { navController.popBackStack() }
                )
            }
        }
    }
}