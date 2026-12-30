package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.outlined.Map
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.Storefront
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.ActiveOverlay
import com.example.data.model.AppTab
import com.example.ui.GameViewModel
import com.example.ui.components.EyeBreakOverlay
import com.example.ui.screens.DictionaryScreen
import com.example.ui.screens.LessonIntroDialog
import com.example.ui.screens.MapScreen
import com.example.ui.screens.QuizScreen
import com.example.ui.screens.ResultScreen
import com.example.ui.screens.SettingsDialog
import com.example.ui.screens.SupermarketScreen
import com.example.ui.theme.CoralAccent
import com.example.ui.theme.MintSuccess
import com.example.ui.theme.Toan1SieuThiTheme

class MainActivity : ComponentActivity() {
    private val viewModel: GameViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()
            val lifecycleOwner = LocalLifecycleOwner.current
            DisposableEffect(lifecycleOwner) {
                val observer = LifecycleEventObserver { _, event ->
                    when (event) {
                        Lifecycle.Event.ON_START -> viewModel.setAppForeground(true)
                        Lifecycle.Event.ON_STOP -> viewModel.setAppForeground(false)
                        else -> Unit
                    }
                }
                lifecycleOwner.lifecycle.addObserver(observer)
                onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
            }
            val baseDensity = LocalDensity.current
            val scaleFactor = uiState.settings.fontScalePercent / 100f
            CompositionLocalProvider(
                LocalDensity provides Density(
                    density = baseDensity.density,
                    fontScale = baseDensity.fontScale * scaleFactor,
                ),
            ) {
                Toan1SieuThiTheme(themeMode = uiState.settings.themeMode) {
                    Toan1App(viewModel = viewModel)
                }
            }
        }
    }
}

@Composable
fun Toan1App(viewModel: GameViewModel) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val showBottomBar = uiState.overlay is ActiveOverlay.None || uiState.overlay is ActiveOverlay.LessonIntro
    var showResetDialog by remember { mutableStateOf(false) }
    val colors = MaterialTheme.colorScheme

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = colors.background,
        contentWindowInsets = WindowInsets.safeDrawing,
        bottomBar = {
            if (showBottomBar) {
                NavigationBar(
                    containerColor = colors.surface,
                    tonalElevation = 4.dp,
                    windowInsets = WindowInsets.navigationBars,
                ) {
                    NavigationBarItem(
                        selected = uiState.currentTab == AppTab.MAP,
                        onClick = { viewModel.selectTab(AppTab.MAP) },
                        icon = {
                            Icon(
                                imageVector = if (uiState.currentTab == AppTab.MAP) Icons.Filled.Map else Icons.Outlined.Map,
                                contentDescription = stringResource(R.string.tab_map),
                            )
                        },
                        label = { Text(stringResource(R.string.tab_map)) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = colors.primary,
                            selectedTextColor = colors.primary,
                            indicatorColor = colors.primaryContainer,
                            unselectedIconColor = colors.onSurfaceVariant,
                            unselectedTextColor = colors.onSurfaceVariant,
                        ),
                        modifier = Modifier.testTag("nav_tab_map"),
                    )
                    NavigationBarItem(
                        selected = uiState.currentTab == AppTab.SUPERMARKET,
                        onClick = { viewModel.selectTab(AppTab.SUPERMARKET) },
                        icon = {
                            BadgedBox(
                                badge = {
                                    if (uiState.supermarketUnlocked) {
                                        Badge(containerColor = MintSuccess)
                                    }
                                },
                            ) {
                                Icon(
                                    imageVector = if (uiState.currentTab == AppTab.SUPERMARKET) Icons.Filled.Storefront else Icons.Outlined.Storefront,
                                    contentDescription = stringResource(R.string.tab_supermarket),
                                )
                            }
                        },
                        label = { Text(stringResource(R.string.tab_supermarket)) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = colors.primary,
                            selectedTextColor = colors.primary,
                            indicatorColor = colors.primaryContainer,
                            unselectedIconColor = colors.onSurfaceVariant,
                            unselectedTextColor = colors.onSurfaceVariant,
                        ),
                        modifier = Modifier.testTag("nav_tab_supermarket"),
                    )
                    NavigationBarItem(
                        selected = uiState.currentTab == AppTab.DICTIONARY,
                        onClick = { viewModel.selectTab(AppTab.DICTIONARY) },
                        icon = {
                            Icon(
                                imageVector = if (uiState.currentTab == AppTab.DICTIONARY) Icons.Filled.MenuBook else Icons.Outlined.MenuBook,
                                contentDescription = stringResource(R.string.tab_dictionary),
                            )
                        },
                        label = { Text(stringResource(R.string.tab_dictionary)) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = colors.primary,
                            selectedTextColor = colors.primary,
                            indicatorColor = colors.primaryContainer,
                            unselectedIconColor = colors.onSurfaceVariant,
                            unselectedTextColor = colors.onSurfaceVariant,
                        ),
                        modifier = Modifier.testTag("nav_tab_dictionary"),
                    )
                }
            }
        },
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
        ) {
            when (val overlay = uiState.overlay) {
                is ActiveOverlay.Quiz -> {
                    QuizScreen(
                        session = uiState.quizSession,
                        testModeEnabled = uiState.settings.testModeEnabled,
                        onBack = { viewModel.closeOverlay() },
                        onOpenSettings = { viewModel.openSettings() },
                        onSkipTestQuestion = { viewModel.skipQuestionInTestMode() },
                        onSpeak = { viewModel.speakText(it) },
                        onSelectOption = { viewModel.selectMultipleChoice(it) },
                        onConnectMatch = { leftId, rightText -> viewModel.updateMatchConnection(leftId, rightText) },
                        onClearMatch = { viewModel.clearMatchConnections() },
                        onCheckMatch = { viewModel.checkMatchAnswer() },
                        onNext = { viewModel.nextQuestion() },
                    )
                }

                is ActiveOverlay.Result -> {
                    ResultScreen(
                        result = overlay,
                        totalDiamonds = uiState.diamondCount,
                        supermarketUnlocked = uiState.supermarketUnlocked,
                        onReplay = { viewModel.startLesson(overlay.lessonNumber) },
                        onBackHome = { viewModel.closeOverlay() },
                        onOpenSupermarket = { viewModel.selectTab(AppTab.SUPERMARKET) },
                    )
                }

                else -> {
                    when (uiState.currentTab) {
                        AppTab.MAP -> MapScreen(
                            uiState = uiState,
                            onSelectRegionFilter = { viewModel.selectRegionFilter(it) },
                            onLessonClick = { viewModel.openLessonIntro(it) },
                            onOpenSupermarket = { viewModel.selectTab(AppTab.SUPERMARKET) },
                            onToggleSound = { viewModel.toggleSound() },
                            onOpenSettings = { viewModel.openSettings() },
                            onDismissToast = { viewModel.clearMapToast() },
                        )

                        AppTab.SUPERMARKET -> SupermarketScreen(
                            uiState = uiState,
                            onAddToCart = { viewModel.addToCart(it) },
                            onRemoveFromCart = { viewModel.removeFromCart(it) },
                            onCheckout = { viewModel.checkout() },
                            onBackToMap = { viewModel.selectTab(AppTab.MAP) },
                        )

                        AppTab.DICTIONARY -> DictionaryScreen(
                            onSpeak = { viewModel.speakText(it) },
                        )
                    }
                }
            }

            if (uiState.overlay is ActiveOverlay.LessonIntro) {
                val intro = uiState.overlay as ActiveOverlay.LessonIntro
                val prog = uiState.progressByLesson[intro.lessonNumber]
                LessonIntroDialog(
                    lessonNumber = intro.lessonNumber,
                    bestScore = prog?.bestScore ?: 0,
                    hasDiamond = prog?.hasDiamond == true,
                    onStart = { viewModel.startLesson(intro.lessonNumber) },
                    onDismiss = { viewModel.closeOverlay() },
                )
            }

            if (uiState.showSettingsDialog) {
                SettingsDialog(
                    settings = uiState.settings,
                    hasVietnameseVoice = uiState.hasVietnameseVoice,
                    onToggleSoundEffects = { viewModel.setSoundEffectsEnabled(it) },
                    onToggleVoice = { viewModel.setVoiceEnabled(it) },
                    onToggleAutoReadQuestion = { viewModel.setAutoReadQuestion(it) },
                    onTestVoice = { viewModel.testVoiceSample() },
                    onToggleBgm = { viewModel.setBgmEnabled(it) },
                    onSelectBgmTrack = { viewModel.selectBgmTrack(it) },
                    onBgmVolumeChange = { viewModel.setBgmVolumePercent(it) },
                    onThemeModeChange = { viewModel.setThemeMode(it) },
                    onAutoNextModeChange = { viewModel.setAutoNextMode(it) },
                    onAutoNextSecondsChange = { viewModel.setAutoNextSeconds(it) },
                    onTouchGuardMsChange = { viewModel.setTouchGuardMs(it) },
                    onEyeBreakMinutesChange = { viewModel.setEyeBreakMinutes(it) },
                    onTestEyeBreakNow = { viewModel.triggerEyeBreakNowForTest() },
                    onIncreaseFontSize = { viewModel.increaseFontSize() },
                    onDecreaseFontSize = { viewModel.decreaseFontSize() },
                    onResetFontSize = { viewModel.resetFontSize() },
                    onToggleTestMode = { viewModel.setTestModeEnabled(it) },
                    onRequestReset = { showResetDialog = true },
                    onDismiss = { viewModel.closeSettings() },
                )
            }
        }
    }

    val breakRemaining = uiState.eyeBreakRemainingSec
    if (breakRemaining != null) {
        EyeBreakOverlay(
            remainingSeconds = breakRemaining,
            onParentUnlock = { viewModel.unlockEyeBreakEarly() },
        )
    }

    if (showResetDialog) {
        AlertDialog(
            onDismissRequest = { showResetDialog = false },
            title = { Text(stringResource(R.string.app_name)) },
            text = { Text(stringResource(R.string.reset_progress_confirm)) },
            confirmButton = {
                TextButton(
                    onClick = {
                        showResetDialog = false
                        viewModel.resetAllProgress()
                    },
                ) {
                    Text(stringResource(R.string.btn_confirm), color = CoralAccent)
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetDialog = false }) {
                    Text(stringResource(R.string.btn_cancel))
                }
            },
        )
    }
}
