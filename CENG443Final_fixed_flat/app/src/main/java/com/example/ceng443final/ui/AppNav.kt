@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)

package com.example.ceng443final.ui

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.ceng443final.ui.registration.RegistrationScreen
import com.example.ceng443final.ui.verification.VerificationScreen

private object Routes {
    const val REGISTER = "register"
    const val VERIFY = "verify"
}

@Composable
fun AppNav() {
    val nav = rememberNavController()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Conference Check-in") },
                actions = {
                    TextButton(onClick = { nav.navigate(Routes.REGISTER) }) { Text("Register") }
                    TextButton(onClick = { nav.navigate(Routes.VERIFY) }) { Text("Verify") }
                }
            )
        }
    ) { padding ->
        NavHost(
            navController = nav,
            startDestination = Routes.REGISTER,
            modifier = Modifier.fillMaxSize()
        ) {
            composable(Routes.REGISTER) { RegistrationScreen(contentPadding = padding) }
            composable(Routes.VERIFY) { VerificationScreen(contentPadding = padding) }
        }
    }
}
