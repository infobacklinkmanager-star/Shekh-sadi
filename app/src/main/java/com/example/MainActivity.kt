package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.*
import com.example.ui.theme.MyApplicationTheme

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    setContent {
      MyApplicationTheme {
        val viewModel: VisaViewModel = viewModel()
        val currentScreen by viewModel.currentScreen.collectAsState()
        val currentUser by viewModel.currentUser.collectAsState()

        // Hide bottom bar on login and registration/addition screens
        val showBottomBar = currentUser != null &&
            currentScreen != "login" &&
            currentScreen != "register" &&
            currentScreen != "add_visa"

        Scaffold(
          modifier = Modifier.fillMaxSize(),
          bottomBar = {
            if (showBottomBar) {
              AppBottomNavigation(
                currentScreen = currentScreen,
                isAdmin = currentUser?.isAdmin == true,
                onTabSelected = { screen ->
                  viewModel.navigateTo(screen)
                }
              )
            }
          }
        ) { innerPadding ->
          AnimatedContent(
            targetState = currentScreen,
            modifier = Modifier.padding(innerPadding),
            transitionSpec = {
              fadeIn().togetherWith(fadeOut())
            },
            label = "ScreenTransition"
          ) { screen ->
            when (screen) {
              "login" -> {
                LoginScreen(
                  viewModel = viewModel,
                  onNavigateToRegister = { viewModel.navigateTo("register") }
                )
              }
              "register" -> {
                RegisterScreen(
                  viewModel = viewModel,
                  onNavigateToLogin = { viewModel.navigateTo("login") }
                )
              }
              "dashboard" -> {
                currentUser?.let { user ->
                  DashboardScreen(
                    viewModel = viewModel,
                    user = user,
                    onNavigateToAddVisa = { viewModel.navigateTo("add_visa") }
                  )
                }
              }
              "add_visa" -> {
                AddVisaApplicationScreen(
                  viewModel = viewModel,
                  onBack = { viewModel.navigateTo("dashboard") }
                )
              }
              "detail" -> {
                ApplicationDetailScreen(
                  viewModel = viewModel,
                  onBack = { viewModel.navigateTo("dashboard") }
                )
              }
              "guides" -> {
                EmbassyGuidesScreen(viewModel = viewModel)
              }
              "agency" -> {
                AgenciesScreen(viewModel = viewModel)
              }
              "admin" -> {
                AdminConsularPanelScreen(viewModel = viewModel)
              }
            }
          }
        }
      }
    }
  }
}
