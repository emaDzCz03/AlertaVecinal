package com.example.alertavecinal.presentation

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.example.alertavecinal.presentation.auth.LoginScreen
import com.example.alertavecinal.presentation.auth.LoginUiEvent
import com.example.alertavecinal.presentation.auth.LoginViewModel
import com.example.alertavecinal.presentation.home.HomeScreen
import com.example.alertavecinal.presentation.map.MapScreen
import com.example.alertavecinal.presentation.report.ReportScreen
import com.example.alertavecinal.presentation.settings.SettingsScreen
import com.example.alertavecinal.presentation.settings.SettingsViewModel
import com.example.alertavecinal.ui.theme.AlertavecinalTheme

// Raíz de la app: tema según ajustes, luego login o navegación por pestañas.
@Composable
fun AppRoot(
    loginViewModel: LoginViewModel = hiltViewModel(),
    settingsViewModel: SettingsViewModel = hiltViewModel()
) {
    val loginState by loginViewModel.state.collectAsState()
    val settings by settingsViewModel.state.collectAsState()

    AlertavecinalTheme(darkTheme = settings.darkTheme) {
        Surface {
            if (loginState.signedInUserId == null) {
                LoginScreen(state = loginState, onEvent = loginViewModel::onEvent)
            } else {
                MainTabs(onSignOut = { loginViewModel.onEvent(LoginUiEvent.SignOutClicked) })
            }
        }
    }
}

private enum class MainTab(val label: String, val icon: String) {
    MAPA("Mapa", "M"),
    REPORTAR("Reportar", "R"),
    PRUEBA("Prueba", "P"),
    AJUSTES("Ajustes", "A")
}

@Composable
private fun MainTabs(onSignOut: () -> Unit) {
    var selected by rememberSaveable { mutableStateOf(MainTab.MAPA) }

    Scaffold(
        bottomBar = {
            NavigationBar {
                MainTab.entries.forEach { tab ->
                    NavigationBarItem(
                        selected = selected == tab,
                        onClick = { selected = tab },
                        icon = { Text(tab.icon) },
                        label = { Text(tab.label) }
                    )
                }
            }
        }
    ) { innerPadding ->
        val modifier = Modifier.padding(innerPadding)
        when (selected) {
            MainTab.MAPA -> MapScreen(modifier = modifier)
            MainTab.REPORTAR -> ReportScreen(modifier = modifier)
            MainTab.PRUEBA -> HomeScreen(onSignOut = onSignOut, modifier = modifier)
            MainTab.AJUSTES -> SettingsScreen(onSignOut = onSignOut, modifier = modifier)
        }
    }
}
