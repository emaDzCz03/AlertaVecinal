package com.example.alertavecinal.presentation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.example.alertavecinal.presentation.auth.LoginScreen
import com.example.alertavecinal.presentation.auth.LoginUiEvent
import com.example.alertavecinal.presentation.auth.LoginViewModel
import com.example.alertavecinal.presentation.home.HomeScreen

// Decide qué pantalla mostrar según la sesión. Por ahora solo hay dos: acceso y prueba.
@Composable
fun AppRoot(loginViewModel: LoginViewModel = hiltViewModel()) {
    val loginState by loginViewModel.state.collectAsState()

    if (loginState.signedInUserId == null) {
        LoginScreen(state = loginState, onEvent = loginViewModel::onEvent)
    } else {
        HomeScreen(onSignOut = { loginViewModel.onEvent(LoginUiEvent.SignOutClicked) })
    }
}
