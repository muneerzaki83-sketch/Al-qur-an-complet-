package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.data.local.ReaderThemeMode
import com.example.ui.components.MiniAudioPlayerBar
import com.example.ui.i18n.AppLanguage
import com.example.ui.i18n.AppStrings
import com.example.ui.i18n.AppStringsCatalog
import com.example.ui.i18n.LocalAppLanguage
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.screens.BookmarksScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.ReaderScreen
import com.example.ui.screens.SearchScreen
import com.example.ui.screens.ToolsScreen
import com.example.ui.theme.AlQuranTheme
import com.example.ui.viewmodel.QuranViewModel

private sealed class NavDestination(
    val route: String,
    val labelSelector: (AppStrings) -> String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
) {
    data object Home : NavDestination("home", { it.navQuran }, Icons.Filled.MenuBook, Icons.Outlined.MenuBook, "nav_quran")
    data object Search : NavDestination("search", { it.navSearch }, Icons.Filled.Search, Icons.Outlined.Search, "nav_search")
    data object Bookmarks : NavDestination("bookmarks", { it.navBookmarks }, Icons.Filled.Bookmark, Icons.Outlined.BookmarkBorder, "nav_bookmarks")
    data object Tools : NavDestination("tools", { it.navTools }, Icons.Filled.Explore, Icons.Outlined.Explore, "nav_tools")
}

private const val READER_ROUTE = "reader/{surahNumber}?ayah={ayahNumber}"
private fun readerRoute(surahNumber: Int, ayahNumber: Int = 1) = "reader/$surahNumber?ayah=$ayahNumber"

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val viewModel: QuranViewModel = viewModel()
            val preferences by viewModel.preferences.collectAsStateWithLifecycle()

            val useDarkTheme = when (preferences.readerThemeMode) {
                ReaderThemeMode.NIGHT -> true
                ReaderThemeMode.PARCHMENT, ReaderThemeMode.SEPIA -> false
                ReaderThemeMode.SYSTEM -> isSystemInDarkTheme()
            }

            val appLang = AppLanguage.fromCode(preferences.appLanguage)
            val appStrings = AppStringsCatalog.forLanguage(appLang)
            val layoutDirection = if (appLang.isRtl) LayoutDirection.Rtl else LayoutDirection.Ltr

            AlQuranTheme(darkTheme = useDarkTheme) {
                CompositionLocalProvider(
                    LocalAppLanguage provides appLang,
                    LocalAppStrings provides appStrings,
                    LocalLayoutDirection provides layoutDirection
                ) {
                    AlQuranApp(viewModel = viewModel)
                }
            }
        }
    }
}

@Composable
fun AlQuranApp(viewModel: QuranViewModel) {
    val strings = LocalAppStrings.current
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    val preferences by viewModel.preferences.collectAsStateWithLifecycle()
    val cachedSurahNumbers by viewModel.cachedSurahNumbers.collectAsStateWithLifecycle()
    val bookmarks by viewModel.bookmarks.collectAsStateWithLifecycle()
    val surahProgress by viewModel.surahProgress.collectAsStateWithLifecycle()
    val offlineDownloadState by viewModel.offlineDownloadState.collectAsStateWithLifecycle()
    val audioState by viewModel.audioState.collectAsStateWithLifecycle()
    val activeSurahAyahs by viewModel.activeSurahAyahs.collectAsStateWithLifecycle()
    val loadingAndError by viewModel.readerLoadingState.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val verseSearchResults by viewModel.verseSearchResults.collectAsStateWithLifecycle()
    val isSearchingVerses by viewModel.isSearchingVerses.collectAsStateWithLifecycle()
    val prayerSchedule by viewModel.prayerSchedule.collectAsStateWithLifecycle()
    val compassReading by viewModel.compassReading.collectAsStateWithLifecycle()
    val isFetchingLocation by viewModel.isFetchingLocation.collectAsStateWithLifecycle()
    val locationStatusMessage by viewModel.locationStatusMessage.collectAsStateWithLifecycle()

    val topLevelTabs = listOf(
        NavDestination.Home,
        NavDestination.Search,
        NavDestination.Bookmarks,
        NavDestination.Tools
    )

    val isTopLevelRoute = topLevelTabs.any { it.route == currentRoute }

    val navigateToReader: (Int, Int) -> Unit = { surahNum, ayahNum ->
        navController.navigate(readerRoute(surahNum, ayahNum)) {
            launchSingleTop = true
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useNavigationRail = maxWidth >= 600.dp

        Scaffold(
            containerColor = MaterialTheme.colorScheme.background,
            contentWindowInsets = WindowInsets.statusBars,
            bottomBar = {
                if (isTopLevelRoute && !useNavigationRail) {
                    Column {
                        MiniAudioPlayerBar(
                            audioState = audioState,
                            onTogglePlayPause = viewModel::toggleAudioPlayPause,
                            onPreviousAyah = viewModel::previousAudioAyah,
                            onNextAyah = viewModel::nextAudioAyah,
                            onToggleRepeat = viewModel::toggleRepeatAyah,
                            onClose = viewModel::stopAudio,
                            onOpenCurrentSurah = navigateToReader
                        )
                        NavigationBar(
                            containerColor = MaterialTheme.colorScheme.surfaceContainerLow
                        ) {
                            topLevelTabs.forEach { tab ->
                                val selected = currentRoute == tab.route
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = {
                                        navController.navigate(tab.route) {
                                            popUpTo(NavDestination.Home.route) { saveState = true }
                                            launchSingleTop = true
                                            restoreState = true
                                        }
                                    },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                            contentDescription = tab.labelSelector(strings)
                                        )
                                    },
                                    label = { Text(tab.labelSelector(strings)) },
                                    modifier = Modifier.testTag(tab.testTag)
                                )
                            }
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (isTopLevelRoute && useNavigationRail) {
                    NavigationRail(
                        modifier = Modifier
                            .fillMaxHeight()
                            .windowInsetsPadding(WindowInsets(0, 0, 0, 0)),
                        containerColor = MaterialTheme.colorScheme.surfaceContainerLow
                    ) {
                        topLevelTabs.forEach { tab ->
                            val selected = currentRoute == tab.route
                            NavigationRailItem(
                                selected = selected,
                                onClick = {
                                    navController.navigate(tab.route) {
                                        popUpTo(NavDestination.Home.route) { saveState = true }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = tab.labelSelector(strings)
                                    )
                                },
                                label = { Text(tab.labelSelector(strings)) },
                                modifier = Modifier.testTag(tab.testTag)
                            )
                        }
                    }
                }

                Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
                    NavHost(
                        navController = navController,
                        startDestination = NavDestination.Home.route
                    ) {
                        composable(NavDestination.Home.route) {
                            HomeScreen(
                                preferences = preferences,
                                cachedSurahNumbers = cachedSurahNumbers,
                                surahProgressList = surahProgress,
                                offlineDownloadState = offlineDownloadState,
                                onOpenSurah = navigateToReader,
                                onDownloadFullQuran = viewModel::downloadFullQuranOffline,
                                onSelectAppLanguage = { lang -> viewModel.setAppLanguage(lang) }
                            )
                        }

                        composable(NavDestination.Search.route) {
                            SearchScreen(
                                query = searchQuery,
                                verseResults = verseSearchResults,
                                isSearchingVerses = isSearchingVerses,
                                onQueryChange = viewModel::updateSearchQuery,
                                onOpenSurah = navigateToReader
                            )
                        }

                        composable(NavDestination.Bookmarks.route) {
                            BookmarksScreen(
                                bookmarks = bookmarks,
                                surahProgressList = surahProgress,
                                onOpenSurah = navigateToReader,
                                onRemoveBookmark = viewModel::removeBookmark
                            )
                        }

                        composable(NavDestination.Tools.route) {
                            ToolsScreen(
                                preferences = preferences,
                                cachedSurahCount = cachedSurahNumbers.size,
                                offlineDownloadState = offlineDownloadState,
                                prayerSchedule = prayerSchedule,
                                compassReading = compassReading,
                                isFetchingLocation = isFetchingLocation,
                                locationStatusMessage = locationStatusMessage,
                                onIncrementTasbih = viewModel::incrementTasbih,
                                onDecrementTasbih = viewModel::decrementTasbih,
                                onResetTasbih = viewModel::resetTasbih,
                                onSelectTasbihPhrase = viewModel::selectTasbihPhrase,
                                onSetCustomTasbihPhrase = viewModel::setCustomTasbihPhrase,
                                onSetTasbihTarget = viewModel::setTasbihTarget,
                                onDetectGpsLocation = viewModel::detectDeviceLocation,
                                onSelectCity = viewModel::selectCity,
                                onSelectCalculationMethod = viewModel::setCalculationMethod,
                                onToggleHanafiAsr = viewModel::setHanafiAsr,
                                onTogglePrayerAlarm = viewModel::togglePrayerAlarm,
                                onSelectAlarmOffset = viewModel::setAlarmOffsetMinutes,
                                onTriggerTestAlarm = viewModel::triggerTestAlarm,
                                onClearLocationStatus = viewModel::clearLocationStatusMessage,
                                onTranslationEditionChange = viewModel::setTranslationEdition,
                                onAppLanguageChange = { lang -> viewModel.setAppLanguage(lang) },
                                onReciterChange = viewModel::setReciter,
                                onDownloadFullQuran = viewModel::downloadFullQuranOffline
                            )
                        }

                        composable(
                            route = READER_ROUTE,
                            arguments = listOf(
                                navArgument("surahNumber") { type = NavType.IntType },
                                navArgument("ayahNumber") {
                                    type = NavType.IntType
                                    defaultValue = 1
                                }
                            )
                        ) { entry ->
                            val surahNum = entry.arguments?.getInt("surahNumber") ?: 1
                            val targetAyah = entry.arguments?.getInt("ayahNumber") ?: 1

                            LaunchedEffect(surahNum) {
                                viewModel.openSurah(surahNum)
                            }

                            ReaderScreen(
                                surahNumber = surahNum,
                                targetAyah = targetAyah,
                                ayahs = activeSurahAyahs,
                                isLoading = loadingAndError.first,
                                errorMessage = loadingAndError.second,
                                preferences = preferences,
                                audioState = audioState,
                                onBack = { navController.popBackStack() },
                                onNavigateSurah = { nextSurah ->
                                    navController.navigate(readerRoute(nextSurah, 1)) {
                                        popUpTo(READER_ROUTE) { inclusive = true }
                                        launchSingleTop = true
                                    }
                                },
                                onRetry = viewModel::refreshActiveSurah,
                                onRecordPosition = viewModel::recordReadingPosition,
                                onToggleBookmark = viewModel::toggleBookmark,
                                onPlayAyah = viewModel::playAyah,
                                onTogglePlayPause = viewModel::toggleAudioPlayPause,
                                onPreviousAudioAyah = viewModel::previousAudioAyah,
                                onNextAudioAyah = viewModel::nextAudioAyah,
                                onToggleRepeatAyah = viewModel::toggleRepeatAyah,
                                onCloseAudio = viewModel::stopAudio,
                                onArabicFontSizeChange = viewModel::setArabicFontSize,
                                onTranslationFontSizeChange = viewModel::setTranslationFontSize,
                                onArabicFontStyleChange = viewModel::setArabicFontStyle,
                                onThemeModeChange = viewModel::setReaderThemeMode,
                                onShowTranslationChange = viewModel::setShowTranslation,
                                onShowTransliterationChange = viewModel::setShowTransliteration,
                                onMushafModeChange = viewModel::setMushafMode,
                                onTranslationEditionChange = viewModel::setTranslationEdition,
                                onReciterChange = viewModel::setReciter,
                                onPlaybackSpeedChange = viewModel::setPlaybackSpeed
                            )
                        }
                    }
                }
            }
        }
    }
}
