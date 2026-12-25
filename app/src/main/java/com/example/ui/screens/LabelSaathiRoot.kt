package com.example.ui.screens

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material.icons.outlined.CameraAlt
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Translate
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.domain.model.ModelPackState
import com.example.domain.model.SupportedLanguage
import com.example.ui.localization.UiStrings
import com.example.ui.viewmodel.LabelSaathiViewModel

object Routes {
    const val ROUTE_SCAN = "scan"
    const val ROUTE_HISTORY = "history"
    const val ROUTE_MODELS = "models"
    const val ROUTE_RESULT = "result"
}

private data class NavTab(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String,
)

@Composable
fun LabelSaathiRoot(
    viewModel: LabelSaathiViewModel,
) {
    val context = LocalContext.current
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route ?: Routes.ROUTE_SCAN

    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val preferences by viewModel.preferences.collectAsStateWithLifecycle()
    val historyScans by viewModel.historyScans.collectAsStateWithLifecycle()
    val modelPacks by viewModel.modelPacks.collectAsStateWithLifecycle()
    val ttsStatuses by viewModel.ttsStatuses.collectAsStateWithLifecycle()
    val isSpeaking by viewModel.isSpeaking.collectAsStateWithLifecycle()
    val isOnline by viewModel.isOnline.collectAsStateWithLifecycle()

    val strings = remember(preferences.uiLanguage) {
        UiStrings.forLanguage(preferences.uiLanguage)
    }

    val isOfflinePackReady = remember(modelPacks, preferences.targetLanguage) {
        val ready = modelPacks.filter { it.state == ModelPackState.READY }.map { it.language }.toSet()
        ready.contains(SupportedLanguage.ENGLISH) && ready.contains(preferences.targetLanguage.language)
    }

    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(uiState.snackbarMessage) {
        val msg = uiState.snackbarMessage ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(msg)
        viewModel.clearSnackbar()
    }

    val tabs = remember(strings) {
        listOf(
            NavTab(
                route = Routes.ROUTE_SCAN,
                label = strings.tabScan,
                selectedIcon = Icons.Filled.CameraAlt,
                unselectedIcon = Icons.Outlined.CameraAlt,
                testTag = "nav_tab_scan",
            ),
            NavTab(
                route = Routes.ROUTE_HISTORY,
                label = strings.tabHistory,
                selectedIcon = Icons.Filled.History,
                unselectedIcon = Icons.Outlined.History,
                testTag = "nav_tab_history",
            ),
            NavTab(
                route = Routes.ROUTE_MODELS,
                label = strings.tabModels,
                selectedIcon = Icons.Filled.Translate,
                unselectedIcon = Icons.Outlined.Translate,
                testTag = "nav_tab_models",
            ),
        )
    }

    val showTopLevelNav = currentRoute != Routes.ROUTE_RESULT

    val navigateToTab: (String) -> Unit = { route ->
        viewModel.stopSpeaking()
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useNavigationRail = maxWidth >= 600.dp

        Scaffold(
            snackbarHost = { SnackbarHost(snackbarHostState) },
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            bottomBar = {
                if (showTopLevelNav && !useNavigationRail) {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surface,
                        windowInsets = WindowInsets.navigationBars,
                    ) {
                        tabs.forEach { tab ->
                            val selected = currentRoute == tab.route
                            NavigationBarItem(
                                selected = selected,
                                onClick = { navigateToTab(tab.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = tab.label,
                                    )
                                },
                                label = {
                                    Text(
                                        text = tab.label,
                                        maxLines = 1,
                                    )
                                },
                                modifier = Modifier.testTag(tab.testTag),
                            )
                        }
                    }
                }
            },
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
            ) {
                if (showTopLevelNav && useNavigationRail) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surface,
                        modifier = Modifier.fillMaxHeight(),
                    ) {
                        Spacer(Modifier.weight(1f))
                        tabs.forEach { tab ->
                            val selected = currentRoute == tab.route
                            NavigationRailItem(
                                selected = selected,
                                onClick = { navigateToTab(tab.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = tab.label,
                                    )
                                },
                                label = { Text(tab.label, maxLines = 1) },
                                modifier = Modifier.testTag(tab.testTag),
                            )
                        }
                        Spacer(Modifier.weight(1f))
                    }
                }

                Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
                    NavHost(
                        navController = navController,
                        startDestination = Routes.ROUTE_SCAN,
                    ) {
                        composable(Routes.ROUTE_SCAN) {
                            ScanScreen(
                                preferences = preferences,
                                strings = strings,
                                pipelinePhase = uiState.pipelinePhase,
                                scanError = uiState.scanError,
                                isOnline = isOnline,
                                isOfflinePackReady = isOfflinePackReady,
                                onSelectTargetLanguage = viewModel::setTargetLanguage,
                                onToggleOcrScript = viewModel::setOcrScript,
                                onToggleContrastBoost = viewModel::setEnhanceContrastBeforeOcr,
                                onCaptureBitmap = { bitmap ->
                                    viewModel.processBitmap(bitmap) {
                                        navController.navigate(Routes.ROUTE_RESULT)
                                    }
                                },
                                onPickPhotoUri = { uri ->
                                    viewModel.processImageUri(context, uri) {
                                        navController.navigate(Routes.ROUTE_RESULT)
                                    }
                                },
                                onDismissError = viewModel::clearScanError,
                                onOpenModels = { navigateToTab(Routes.ROUTE_MODELS) },
                            )
                        }

                        composable(Routes.ROUTE_HISTORY) {
                            HistoryScreen(
                                scans = historyScans,
                                query = uiState.historyQuery,
                                filter = uiState.historyFilter,
                                strings = strings,
                                onQueryChange = viewModel::updateHistoryQuery,
                                onFilterChange = viewModel::updateHistoryFilter,
                                onOpenScan = { record ->
                                    viewModel.openHistoryRecord(record)
                                    navController.navigate(Routes.ROUTE_RESULT)
                                },
                                onToggleBookmark = viewModel::toggleBookmarkHistory,
                                onDeleteScan = viewModel::deleteHistoryScan,
                                onClearAll = viewModel::clearAllHistory,
                                onStartScanning = { navigateToTab(Routes.ROUTE_SCAN) },
                            )
                        }

                        composable(Routes.ROUTE_MODELS) {
                            ModelsSettingsScreen(
                                preferences = preferences,
                                strings = strings,
                                modelPacks = modelPacks,
                                ttsStatuses = ttsStatuses,
                                isOnline = isOnline,
                                isOfflinePackReady = isOfflinePackReady,
                                onRefresh = viewModel::refreshModelsAndVoices,
                                onDownloadPack = viewModel::downloadLanguagePack,
                                onDeletePack = viewModel::deleteLanguagePack,
                                onInstallTtsVoice = viewModel::openTtsVoiceInstaller,
                                onSelectUiLanguage = viewModel::setUiLanguage,
                                onSelectSpeechRate = viewModel::setSpeechRate,
                                onToggleAutoSpeak = viewModel::setAutoSpeakAfterScan,
                                onToggleWifiOnly = viewModel::setWifiOnlyDownloads,
                                onToggleLargeText = viewModel::setLargeTextEnabled,
                                onToggleContrastBoost = viewModel::setEnhanceContrastBeforeOcr,
                                onToggleSpeakDisclaimer = viewModel::setSpeakSafetyDisclaimer,
                            )
                        }

                        composable(Routes.ROUTE_RESULT) {
                            val active = uiState.activeResult
                            if (active != null) {
                                ResultScreen(
                                    resultState = active,
                                    strings = strings,
                                    speechRate = preferences.speechRate,
                                    isSpeaking = isSpeaking,
                                    isTranslating = uiState.isTranslatingExisting,
                                    modelPacks = modelPacks,
                                    onBack = {
                                        viewModel.stopSpeaking()
                                        navController.popBackStack()
                                    },
                                    onScanAnother = {
                                        viewModel.stopSpeaking()
                                        navController.popBackStack(Routes.ROUTE_SCAN, false)
                                    },
                                    onRetranslate = viewModel::retranslateActiveResult,
                                    onToggleSpeakAll = {
                                        if (isSpeaking) viewModel.stopSpeaking() else viewModel.speakActiveResult()
                                    },
                                    onSpeakSection = viewModel::speakSection,
                                    onChangeSpeechRate = viewModel::setSpeechRate,
                                    onToggleBookmark = viewModel::toggleBookmarkActive,
                                    onUpdateCategory = viewModel::updateActiveCategory,
                                    onDownloadMissingModels = viewModel::downloadMissingModelsAndRetry,
                                    onInstallTtsVoice = viewModel::openTtsVoiceInstaller,
                                )
                            } else {
                                LaunchedEffect(Unit) {
                                    navController.popBackStack()
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
