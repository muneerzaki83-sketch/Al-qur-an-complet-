package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.audio.AudioPlayerState
import com.example.data.local.ArabicFontStyle
import com.example.data.local.ReaderPreferences
import com.example.data.local.ReaderThemeMode
import com.example.data.model.AyahItem
import com.example.data.model.QuranCatalog
import com.example.ui.components.MiniAudioPlayerBar
import com.example.ui.components.RubElHizbBadge
import com.example.ui.components.SurahIlluminatedHeader
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.DarkMidnightBackground
import com.example.ui.theme.DarkMidnightOnBackground
import com.example.ui.theme.DarkMidnightOnSurfaceVariant
import com.example.ui.theme.DarkMidnightSurfaceVariant
import com.example.ui.theme.ParchmentBackground
import com.example.ui.theme.ParchmentOnBackground
import com.example.ui.theme.ParchmentOnSurfaceVariant
import com.example.ui.theme.ParchmentSurfaceElevated
import com.example.ui.theme.ScheherazadeFontFamily
import com.example.ui.theme.SepiaAccent
import com.example.ui.theme.SepiaBackground
import com.example.ui.theme.SepiaInk
import com.example.ui.theme.SepiaSurface
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ReaderScreen(
    surahNumber: Int,
    targetAyah: Int,
    ayahs: List<AyahItem>,
    isLoading: Boolean,
    errorMessage: String?,
    preferences: ReaderPreferences,
    audioState: AudioPlayerState,
    onBack: () -> Unit,
    onNavigateSurah: (Int) -> Unit,
    onRetry: () -> Unit,
    onRecordPosition: (Int, Int) -> Unit,
    onToggleBookmark: (AyahItem) -> Unit,
    onPlayAyah: (Int, Int) -> Unit,
    onTogglePlayPause: () -> Unit,
    onPreviousAudioAyah: () -> Unit,
    onNextAudioAyah: () -> Unit,
    onToggleRepeatAyah: () -> Unit,
    onCloseAudio: () -> Unit,
    onArabicFontSizeChange: (Float) -> Unit,
    onTranslationFontSizeChange: (Float) -> Unit,
    onArabicFontStyleChange: (ArabicFontStyle) -> Unit,
    onThemeModeChange: (ReaderThemeMode) -> Unit,
    onShowTranslationChange: (Boolean) -> Unit,
    onShowTransliterationChange: (Boolean) -> Unit,
    onMushafModeChange: (Boolean) -> Unit,
    onTranslationEditionChange: (String) -> Unit,
    onReciterChange: (String) -> Unit,
    onPlaybackSpeedChange: (Float) -> Unit
) {
    val strings = LocalAppStrings.current
    val surah = QuranCatalog.getSurah(surahNumber)
    val listState = rememberLazyListState()
    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()
    val context = LocalContext.current

    var showSettingsSheet by remember { mutableStateOf(false) }
    var inspectedAyah by remember { mutableStateOf<AyahItem?>(null) }

    val (surfaceBg, cardBg, inkColor, mutedInk, accentColor) = when (preferences.readerThemeMode) {
        ReaderThemeMode.SYSTEM -> ReaderColors(
            bg = MaterialTheme.colorScheme.background,
            card = MaterialTheme.colorScheme.surfaceContainerLow,
            ink = MaterialTheme.colorScheme.onBackground,
            muted = MaterialTheme.colorScheme.onSurfaceVariant,
            accent = MaterialTheme.colorScheme.primary
        )
        ReaderThemeMode.PARCHMENT -> ReaderColors(
            bg = ParchmentBackground,
            card = ParchmentSurfaceElevated,
            ink = ParchmentOnBackground,
            muted = ParchmentOnSurfaceVariant,
            accent = MaterialTheme.colorScheme.primary
        )
        ReaderThemeMode.SEPIA -> ReaderColors(
            bg = SepiaBackground,
            card = SepiaSurface,
            ink = SepiaInk,
            muted = SepiaInk.copy(alpha = 0.72f),
            accent = SepiaAccent
        )
        ReaderThemeMode.NIGHT -> ReaderColors(
            bg = DarkMidnightBackground,
            card = DarkMidnightSurfaceVariant,
            ink = DarkMidnightOnBackground,
            muted = DarkMidnightOnSurfaceVariant,
            accent = Color(0xFF6ED4B1)
        )
    }

    val arabicFont = if (preferences.arabicFontStyle == ArabicFontStyle.AMIRI) {
        AmiriFontFamily
    } else {
        ScheherazadeFontFamily
    }

    // Scroll to target Ayah when data loads
    var didInitialScroll by remember(surahNumber, targetAyah) { mutableStateOf(false) }
    LaunchedEffect(ayahs.size, surahNumber, targetAyah) {
        if (!didInitialScroll && ayahs.isNotEmpty()) {
            didInitialScroll = true
            if (targetAyah > 1 && !preferences.mushafMode) {
                val idx = ayahs.indexOfFirst { it.numberInSurah == targetAyah }
                if (idx >= 0) {
                    listState.scrollToItem(idx + 1) // +1 because item 0 is header
                }
            }
            onRecordPosition(surahNumber, targetAyah.coerceIn(1, surah.ayahCount))
        }
    }

    // Track visible Ayah as user scrolls
    LaunchedEffect(listState, ayahs) {
        snapshotFlow { listState.firstVisibleItemIndex }
            .distinctUntilChanged()
            .collect { firstIdx ->
                if (!preferences.mushafMode && ayahs.isNotEmpty()) {
                    val ayahIdx = (firstIdx - 1).coerceIn(0, ayahs.lastIndex)
                    val visibleAyah = ayahs[ayahIdx].numberInSurah
                    onRecordPosition(surahNumber, visibleAyah)
                }
            }
    }

    // Auto-scroll to currently playing Ayah
    LaunchedEffect(audioState.currentAyahInSurah, audioState.surahNumber, audioState.isPlaying) {
        if (audioState.isActive && audioState.isPlaying && audioState.surahNumber == surahNumber && !preferences.mushafMode) {
            val idx = ayahs.indexOfFirst { it.numberInSurah == audioState.currentAyahInSurah }
            if (idx >= 0) {
                listState.animateScrollToItem(idx + 1)
            }
        }
    }

    Scaffold(
        containerColor = surfaceBg,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = surfaceBg,
                    titleContentColor = inkColor,
                    navigationIconContentColor = inkColor,
                    actionIconContentColor = inkColor
                ),
                navigationIcon = {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("reader_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back to Quran list"
                        )
                    }
                },
                title = {
                    Column {
                        Text(
                            text = "${surah.number}. ${surah.englishName}",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = inkColor
                        )
                        Text(
                            text = "${surah.englishMeaning} • ${surah.ayahCount} Ayahs",
                            style = MaterialTheme.typography.labelSmall,
                            color = mutedInk
                        )
                    }
                },
                actions = {
                    IconButton(
                        onClick = {
                            if (audioState.isActive && audioState.surahNumber == surahNumber) {
                                onTogglePlayPause()
                            } else {
                                onPlayAyah(surahNumber, 1)
                            }
                        },
                        modifier = Modifier.testTag("reader_play_surah_button")
                    ) {
                        Icon(
                            imageVector = if (audioState.isActive && audioState.surahNumber == surahNumber && audioState.isPlaying) {
                                Icons.Filled.Pause
                            } else {
                                Icons.Filled.PlayArrow
                            },
                            contentDescription = "Play Surah recitation",
                            tint = accentColor
                        )
                    }

                    IconButton(
                        onClick = { onMushafModeChange(!preferences.mushafMode) },
                        modifier = Modifier.testTag("reader_mushaf_toggle")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.MenuBook,
                            contentDescription = "Toggle Mushaf reading mode",
                            tint = if (preferences.mushafMode) accentColor else mutedInk
                        )
                    }

                    IconButton(
                        onClick = { showSettingsSheet = true },
                        modifier = Modifier.testTag("reader_settings_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Tune,
                            contentDescription = "Reading appearance and edition settings",
                            tint = inkColor
                        )
                    }
                }
            )
        },
        bottomBar = {
            Box(modifier = Modifier.navigationBarsPadding()) {
                MiniAudioPlayerBar(
                    audioState = audioState,
                    onTogglePlayPause = onTogglePlayPause,
                    onPreviousAyah = onPreviousAudioAyah,
                    onNextAyah = onNextAudioAyah,
                    onToggleRepeat = onToggleRepeatAyah,
                    onClose = onCloseAudio,
                    onOpenCurrentSurah = { s, _ ->
                        if (s != surahNumber) onNavigateSurah(s)
                    }
                )
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter
        ) {
            when {
                isLoading && ayahs.isEmpty() -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        CircularProgressIndicator(color = accentColor)
                        Spacer(modifier = Modifier.height(14.dp))
                        Text(
                            text = strings.loadingSurah(surah.englishName),
                            style = MaterialTheme.typography.bodyMedium,
                            color = mutedInk
                        )
                    }
                }

                errorMessage != null && ayahs.isEmpty() -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = errorMessage,
                            style = MaterialTheme.typography.bodyLarge,
                            color = inkColor,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Button(onClick = onRetry) {
                            Text(strings.retry)
                        }
                    }
                }

                else -> {
                    LazyColumn(
                        state = listState,
                        modifier = Modifier
                            .widthIn(max = 720.dp)
                            .fillMaxSize(),
                        contentPadding = PaddingValues(
                            bottom = if (audioState.isActive) 110.dp else 32.dp
                        )
                    ) {
                        item {
                            SurahIlluminatedHeader(
                                surah = surah,
                                showBismillah = surahNumber != 1 && surahNumber != 9,
                                bismillahArabic = stringResource(R.string.bismillah_arabic),
                                bismillahTranslation = strings.bismillahTranslation,
                                showTranslation = preferences.showTranslation
                            )
                        }

                        if (preferences.mushafMode) {
                            // Continuous Arabic Mushaf view grouped by Mushaf Page
                            val groupedByPage = ayahs.groupBy { it.page }
                            groupedByPage.forEach { (pageNum, pageAyahs) ->
                                item(key = "page_$pageNum") {
                                    MushafPageBlock(
                                        pageNumber = pageNum,
                                        ayahs = pageAyahs,
                                        arabicFontSize = preferences.arabicFontSize,
                                        arabicFont = arabicFont,
                                        cardBg = cardBg,
                                        inkColor = inkColor,
                                        mutedInk = mutedInk,
                                        accentColor = accentColor,
                                        playingAyah = if (audioState.isActive && audioState.surahNumber == surahNumber) {
                                            audioState.currentAyahInSurah
                                        } else null,
                                        onSelectAyah = { inspectedAyah = it }
                                    )
                                }
                            }
                        } else {
                            itemsIndexed(
                                items = ayahs,
                                key = { _, ayah -> "${ayah.surahNumber}_${ayah.numberInSurah}" }
                            ) { _, ayah ->
                                val isCurrentlyPlaying = audioState.isActive &&
                                    audioState.surahNumber == surahNumber &&
                                    audioState.currentAyahInSurah == ayah.numberInSurah

                                AyahCardItem(
                                    ayah = ayah,
                                    surahName = surah.englishName,
                                    preferences = preferences,
                                    arabicFont = arabicFont,
                                    cardBg = cardBg,
                                    inkColor = inkColor,
                                    mutedInk = mutedInk,
                                    accentColor = accentColor,
                                    isCurrentlyPlaying = isCurrentlyPlaying,
                                    isAudioPlaying = audioState.isPlaying,
                                    onPlayClick = {
                                        if (isCurrentlyPlaying) {
                                            onTogglePlayPause()
                                        } else {
                                            onPlayAyah(surahNumber, ayah.numberInSurah)
                                        }
                                    },
                                    onBookmarkClick = { onToggleBookmark(ayah) },
                                    onCopyClick = {
                                        copyAyahToClipboard(context, surah.englishName, ayah)
                                        coroutineScope.launch {
                                            snackbarHostState.showSnackbar(strings.verseCopied(surahNumber, ayah.numberInSurah))
                                        }
                                    },
                                    onShareClick = {
                                        shareAyah(context, surah.englishName, ayah)
                                    }
                                )
                            }
                        }

                        // Previous / Next Surah Footer Navigation
                        item {
                            SurahFooterNavigation(
                                surahNumber = surahNumber,
                                inkColor = inkColor,
                                onPreviousSurah = {
                                    if (surahNumber > 1) onNavigateSurah(surahNumber - 1)
                                },
                                onNextSurah = {
                                    if (surahNumber < 114) onNavigateSurah(surahNumber + 1)
                                }
                            )
                        }
                    }
                }
            }
        }
    }

    // Verse Inspector Modal for Mushaf Mode taps
    if (inspectedAyah != null) {
        val ayah = inspectedAyah!!
        ModalBottomSheet(
            onDismissRequest = { inspectedAyah = null }
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 12.dp)
                    .navigationBarsPadding()
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${surah.englishName} ${ayah.surahNumber}:${ayah.numberInSurah}",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Juz ${ayah.juz} • Page ${ayah.page}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = ayah.arabicText,
                    fontFamily = arabicFont,
                    fontSize = 26.sp,
                    lineHeight = 46.sp,
                    textAlign = TextAlign.End,
                    modifier = Modifier.fillMaxWidth()
                )
                if (ayah.translationText.isNotBlank()) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = ayah.translationText,
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Spacer(modifier = Modifier.height(16.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = {
                            onPlayAyah(ayah.surahNumber, ayah.numberInSurah)
                            inspectedAyah = null
                        },
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(strings.recite)
                    }
                    OutlinedButton(
                        onClick = {
                            onToggleBookmark(ayah)
                            inspectedAyah = null
                        },
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            if (ayah.isBookmarked) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(if (ayah.isBookmarked) strings.bookmarked else strings.bookmark)
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }

    // Reader Settings Bottom Sheet
    if (showSettingsSheet) {
        ModalBottomSheet(
            onDismissRequest = { showSettingsSheet = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 8.dp)
                    .navigationBarsPadding()
            ) {
                Text(
                    text = strings.readerSettingsTitle,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(16.dp))

                // Reading Surface Theme
                Text(strings.readingSurface, style = MaterialTheme.typography.labelLarge)
                Spacer(modifier = Modifier.height(8.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    ReaderThemeMode.entries.forEach { mode ->
                        FilterChip(
                            selected = preferences.readerThemeMode == mode,
                            onClick = { onThemeModeChange(mode) },
                            label = {
                                Text(
                                    when (mode) {
                                        ReaderThemeMode.SYSTEM -> strings.themeSystem
                                        ReaderThemeMode.PARCHMENT -> strings.themeParchment
                                        ReaderThemeMode.SEPIA -> strings.themeSepia
                                        ReaderThemeMode.NIGHT -> strings.themeNight
                                    }
                                )
                            }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Font Sizes
                Text(
                    text = strings.arabicScriptSize(preferences.arabicFontSize.toInt()),
                    style = MaterialTheme.typography.labelLarge
                )
                Slider(
                    value = preferences.arabicFontSize,
                    onValueChange = onArabicFontSizeChange,
                    valueRange = 20f..42f
                )

                Text(
                    text = strings.translationSize(preferences.translationFontSize.toInt()),
                    style = MaterialTheme.typography.labelLarge
                )
                Slider(
                    value = preferences.translationFontSize,
                    onValueChange = onTranslationFontSizeChange,
                    valueRange = 13f..22f
                )

                // Arabic Font Style
                Text(strings.arabicCalligraphyFont, style = MaterialTheme.typography.labelLarge)
                Spacer(modifier = Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = preferences.arabicFontStyle == ArabicFontStyle.AMIRI,
                        onClick = { onArabicFontStyleChange(ArabicFontStyle.AMIRI) },
                        label = { Text("Amiri Naskh") }
                    )
                    FilterChip(
                        selected = preferences.arabicFontStyle == ArabicFontStyle.SCHEHERAZADE,
                        onClick = { onArabicFontStyleChange(ArabicFontStyle.SCHEHERAZADE) },
                        label = { Text("Scheherazade Mushaf") }
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))
                HorizontalDivider()
                Spacer(modifier = Modifier.height(10.dp))

                // Toggles
                SettingSwitchRow(
                    title = strings.mushafReadingFlow,
                    subtitle = strings.mushafReadingSubtitle,
                    checked = preferences.mushafMode,
                    onCheckedChange = onMushafModeChange
                )
                SettingSwitchRow(
                    title = strings.showTranslation,
                    subtitle = strings.showTranslationSubtitle,
                    checked = preferences.showTranslation,
                    onCheckedChange = onShowTranslationChange
                )
                SettingSwitchRow(
                    title = strings.showTransliteration,
                    subtitle = strings.showTransliterationSubtitle,
                    checked = preferences.showTransliteration,
                    onCheckedChange = onShowTransliterationChange
                )

                Spacer(modifier = Modifier.height(12.dp))
                HorizontalDivider()
                Spacer(modifier = Modifier.height(12.dp))

                // Translation Edition Picker
                Text(strings.translationEditionLabel, style = MaterialTheme.typography.labelLarge)
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    QuranCatalog.translationEditions.forEach { edition ->
                        FilterChip(
                            selected = preferences.translationEdition == edition.id,
                            onClick = { onTranslationEditionChange(edition.id) },
                            label = { Text("${edition.language}: ${edition.name}") }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Reciter Picker
                Text(strings.reciterLabel, style = MaterialTheme.typography.labelLarge)
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    QuranCatalog.reciters.forEach { reciter ->
                        FilterChip(
                            selected = preferences.reciterId == reciter.id,
                            onClick = { onReciterChange(reciter.id) },
                            label = { Text(reciter.name) }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Playback Speed
                Text(strings.recitationSpeedLabel, style = MaterialTheme.typography.labelLarge)
                Spacer(modifier = Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(0.75f, 1.0f, 1.25f, 1.5f).forEach { speed ->
                        FilterChip(
                            selected = preferences.playbackSpeed == speed,
                            onClick = { onPlaybackSpeedChange(speed) },
                            label = { Text("${speed}x") }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}

private data class ReaderColors(
    val bg: Color,
    val card: Color,
    val ink: Color,
    val muted: Color,
    val accent: Color
)

@Composable
private fun AyahCardItem(
    ayah: AyahItem,
    surahName: String,
    preferences: ReaderPreferences,
    arabicFont: androidx.compose.ui.text.font.FontFamily,
    cardBg: Color,
    inkColor: Color,
    mutedInk: Color,
    accentColor: Color,
    isCurrentlyPlaying: Boolean,
    isAudioPlaying: Boolean,
    onPlayClick: () -> Unit,
    onBookmarkClick: () -> Unit,
    onCopyClick: () -> Unit,
    onShareClick: () -> Unit
) {
    val strings = LocalAppStrings.current
    val highlightColor = if (isCurrentlyPlaying) {
        MaterialTheme.colorScheme.secondary.copy(alpha = 0.12f)
    } else {
        cardBg
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp)
            .then(
                if (isCurrentlyPlaying) {
                    Modifier.border(
                        width = 1.5.dp,
                        color = MaterialTheme.colorScheme.secondary,
                        shape = RoundedCornerShape(18.dp)
                    )
                } else Modifier
            )
            .testTag("ayah_card_${ayah.numberInSurah}"),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = highlightColor),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Action header row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    RubElHizbBadge(
                        numberText = ayah.numberInSurah.toString(),
                        size = 34.dp,
                        textColor = inkColor
                    )
                    Text(
                        text = "${ayah.surahNumber}:${ayah.numberInSurah} • P.${ayah.page}",
                        style = MaterialTheme.typography.labelSmall,
                        color = mutedInk
                    )
                    if (ayah.isSajda) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .background(MaterialTheme.colorScheme.secondaryContainer)
                                .padding(horizontal = 8.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = strings.sajdahBadge,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                        }
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onPlayClick,
                        modifier = Modifier
                            .size(40.dp)
                            .testTag("play_ayah_${ayah.numberInSurah}")
                    ) {
                        Icon(
                            imageVector = if (isCurrentlyPlaying && isAudioPlaying) {
                                Icons.Filled.Pause
                            } else {
                                Icons.Filled.PlayArrow
                            },
                            contentDescription = "Recite verse ${ayah.numberInSurah}",
                            tint = accentColor,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    IconButton(
                        onClick = onBookmarkClick,
                        modifier = Modifier
                            .size(40.dp)
                            .testTag("bookmark_ayah_${ayah.numberInSurah}")
                    ) {
                        Icon(
                            imageVector = if (ayah.isBookmarked) {
                                Icons.Filled.Bookmark
                            } else {
                                Icons.Outlined.BookmarkBorder
                            },
                            contentDescription = if (ayah.isBookmarked) "Remove bookmark" else "Bookmark verse",
                            tint = if (ayah.isBookmarked) MaterialTheme.colorScheme.secondary else mutedInk,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    IconButton(
                        onClick = onCopyClick,
                        modifier = Modifier.size(40.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.ContentCopy,
                            contentDescription = "Copy verse $surahName ${ayah.numberInSurah}",
                            tint = mutedInk,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    IconButton(
                        onClick = onShareClick,
                        modifier = Modifier.size(40.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Share,
                            contentDescription = "Share verse",
                            tint = mutedInk,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // RTL Arabic Text with ornamental verse ending mark
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                Text(
                    text = "${ayah.arabicText}  ﴿${QuranCatalog.toArabicDigits(ayah.numberInSurah)}﴾",
                    fontFamily = arabicFont,
                    fontSize = preferences.arabicFontSize.sp,
                    lineHeight = (preferences.arabicFontSize * 1.85f).sp,
                    color = inkColor,
                    textAlign = TextAlign.Start,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            if (preferences.showTransliteration && ayah.transliterationText.isNotBlank()) {
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = ayah.transliterationText,
                    style = MaterialTheme.typography.bodyMedium.copy(fontStyle = FontStyle.Italic),
                    color = accentColor
                )
            }

            if (preferences.showTranslation && ayah.translationText.isNotBlank()) {
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = ayah.translationText,
                    style = MaterialTheme.typography.bodyLarge.copy(
                        fontSize = preferences.translationFontSize.sp,
                        lineHeight = (preferences.translationFontSize * 1.52f).sp
                    ),
                    color = mutedInk
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun MushafPageBlock(
    pageNumber: Int,
    ayahs: List<AyahItem>,
    arabicFontSize: Float,
    arabicFont: androidx.compose.ui.text.font.FontFamily,
    cardBg: Color,
    inkColor: Color,
    mutedInk: Color,
    accentColor: Color,
    playingAyah: Int?,
    onSelectAyah: (AyahItem) -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp)
            .border(
                width = 1.dp,
                color = MaterialTheme.colorScheme.secondary.copy(alpha = 0.35f),
                shape = RoundedCornerShape(20.dp)
            ),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = cardBg)
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                val annotated = buildAnnotatedString {
                    ayahs.forEach { ayah ->
                        val isPlaying = playingAyah == ayah.numberInSurah
                        if (isPlaying) {
                            withStyle(SpanStyle(color = accentColor, fontWeight = FontWeight.Bold)) {
                                append(ayah.arabicText)
                            }
                        } else {
                            append(ayah.arabicText)
                        }
                        withStyle(SpanStyle(color = MaterialTheme.colorScheme.secondary)) {
                            append(" ﴿${QuranCatalog.toArabicDigits(ayah.numberInSurah)}﴾ ")
                        }
                    }
                }
                Text(
                    text = annotated,
                    fontFamily = arabicFont,
                    fontSize = arabicFontSize.sp,
                    lineHeight = (arabicFontSize * 1.9f).sp,
                    color = inkColor,
                    textAlign = TextAlign.Justify,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            Spacer(modifier = Modifier.height(12.dp))
            HorizontalDivider(color = mutedInk.copy(alpha = 0.2f))
            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = LocalAppStrings.current.mushafPageHint(pageNumber),
                    style = MaterialTheme.typography.labelSmall,
                    color = mutedInk
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                ayahs.forEach { ayah ->
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f))
                            .clickable { onSelectAyah(ayah) }
                            .padding(horizontal = 10.dp, vertical = 5.dp)
                    ) {
                        Text(
                            text = "${ayah.numberInSurah}",
                            style = MaterialTheme.typography.labelSmall,
                            color = inkColor
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SurahFooterNavigation(
    surahNumber: Int,
    inkColor: Color,
    onPreviousSurah: () -> Unit,
    onNextSurah: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 18.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        if (surahNumber > 1) {
            val prev = QuranCatalog.getSurah(surahNumber - 1)
            OutlinedButton(
                onClick = onPreviousSurah,
                modifier = Modifier.testTag("previous_surah_button")
            ) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text(prev.englishName, color = inkColor)
            }
        } else {
            Spacer(Modifier.width(1.dp))
        }

        if (surahNumber < 114) {
            val next = QuranCatalog.getSurah(surahNumber + 1)
            Button(
                onClick = onNextSurah,
                modifier = Modifier.testTag("next_surah_button")
            ) {
                Text(next.englishName)
                Spacer(Modifier.width(6.dp))
                Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, modifier = Modifier.size(16.dp))
            }
        }
    }
}

@Composable
private fun SettingSwitchRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Medium)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

private fun copyAyahToClipboard(context: Context, surahName: String, ayah: AyahItem) {
    val text = buildString {
        appendLine(ayah.arabicText)
        if (ayah.translationText.isNotBlank()) {
            appendLine(ayah.translationText)
        }
        append("— Quran $surahName (${ayah.surahNumber}:${ayah.numberInSurah})")
    }
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    clipboard.setPrimaryClip(ClipData.newPlainText("Quran Verse", text))
}

private fun shareAyah(context: Context, surahName: String, ayah: AyahItem) {
    val text = buildString {
        appendLine(ayah.arabicText)
        if (ayah.translationText.isNotBlank()) {
            appendLine("\"${ayah.translationText}\"")
        }
        append("— Surah $surahName (${ayah.surahNumber}:${ayah.numberInSurah})")
    }
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, text)
    }
    context.startActivity(Intent.createChooser(intent, "Share Verse"))
}
