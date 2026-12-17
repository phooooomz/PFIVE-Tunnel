package com.example

import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.TunnelDestination
import com.example.data.TunnelRepository
import com.example.ui.TunnelViewModel
import com.example.ui.components.FloatingPillNavBar
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.RulesScreen
import com.example.ui.screens.ServersScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.theme.LocalTunnelColors
import com.example.ui.theme.PfiveTunnelTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            PfiveTunnelApp()
        }
    }
}

@Composable
fun PfiveTunnelApp() {
    val context = LocalContext.current
    val appContext = context.applicationContext
    val viewModel: TunnelViewModel = viewModel(
        factory = remember(appContext) {
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return TunnelViewModel(TunnelRepository(appContext)) as T
                }
            }
        },
    )
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val systemReduceMotion = remember(context) {
        runCatching {
            Settings.Global.getFloat(
                context.contentResolver,
                Settings.Global.ANIMATOR_DURATION_SCALE,
                1f,
            ) == 0f
        }.getOrDefault(false)
    }
    val reduceMotion = systemReduceMotion || uiState.settings.reduceMotion

    BackHandler(enabled = uiState.currentTab != TunnelDestination.HOME) {
        viewModel.navigateTo(TunnelDestination.HOME)
    }

    PfiveTunnelTheme(
        themePreference = uiState.settings.themePreference,
        reduceMotion = reduceMotion,
    ) {
        val colors = LocalTunnelColors.current
        val navBarBottomPadding = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
        val contentBottomPadding = 104.dp + navBarBottomPadding

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = colors.bg,
            contentWindowInsets = WindowInsets.statusBars,
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(colors.bg)
                    .padding(top = innerPadding.calculateTopPadding()),
                contentAlignment = Alignment.TopCenter,
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 560.dp),
                ) {
                    Crossfade(
                        targetState = uiState.currentTab,
                        animationSpec = if (reduceMotion) snap() else tween(durationMillis = 160),
                        label = "tabTransition",
                    ) { tab ->
                        when (tab) {
                            TunnelDestination.HOME -> HomeScreen(
                                uiState = uiState,
                                bottomInsetPadding = contentBottomPadding,
                                onToggleConnection = viewModel::toggleConnection,
                                onCycleMode = viewModel::cycleSelectionMode,
                                onSelectServer = viewModel::selectServer,
                                onTestAllPings = viewModel::testAllPings,
                            )

                            TunnelDestination.SERVERS -> ServersScreen(
                                uiState = uiState,
                                bottomInsetPadding = contentBottomPadding,
                                onBack = { viewModel.navigateTo(TunnelDestination.HOME) },
                                onSearchChange = viewModel::setSearchQuery,
                                onFilterChange = viewModel::setServerFilter,
                                onSelectServer = viewModel::selectServer,
                                onTestAllPings = viewModel::testAllPings,
                                onAddServer = viewModel::addServer,
                                onDeleteServer = viewModel::deleteServer,
                            )

                            TunnelDestination.RULES -> RulesScreen(
                                uiState = uiState,
                                bottomInsetPadding = contentBottomPadding,
                                onBack = { viewModel.navigateTo(TunnelDestination.HOME) },
                                onRoutingModeChange = viewModel::setRoutingMode,
                                onToggleRule = viewModel::toggleRule,
                                onAddCustomRule = viewModel::addCustomRule,
                                onDeleteRule = viewModel::deleteRule,
                            )

                            TunnelDestination.SETTINGS -> SettingsScreen(
                                uiState = uiState,
                                bottomInsetPadding = contentBottomPadding,
                                onBack = { viewModel.navigateTo(TunnelDestination.HOME) },
                                onUpdateSettings = viewModel::updateSettings,
                                onThemeChange = viewModel::setThemePreference,
                                onDnsChange = viewModel::setDnsPreset,
                                onResetDefaults = viewModel::resetDefaults,
                            )
                        }
                    }

                    FloatingPillNavBar(
                        currentTab = uiState.currentTab,
                        onSelectTab = viewModel::navigateTo,
                        modifier = Modifier.align(Alignment.BottomCenter),
                    )
                }
            }
        }
    }
}
