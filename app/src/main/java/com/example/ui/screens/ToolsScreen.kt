package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.local.ReaderPreferences
import com.example.data.model.OfflineDownloadState
import com.example.data.model.QuranCatalog
import com.example.prayer.CalculationMethod
import com.example.prayer.CityPreset
import com.example.prayer.CompassReading
import com.example.prayer.DailyPrayerSchedule
import com.example.prayer.PrayerType
import com.example.ui.i18n.AppLanguage
import com.example.ui.i18n.LocalAppLanguage
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.DisplaySerifFontFamily
import com.example.ui.viewmodel.dhikrPresets
import java.text.NumberFormat

@Composable
fun ToolsScreen(
    preferences: ReaderPreferences,
    cachedSurahCount: Int,
    offlineDownloadState: OfflineDownloadState,
    prayerSchedule: DailyPrayerSchedule,
    compassReading: CompassReading,
    isFetchingLocation: Boolean,
    locationStatusMessage: String?,
    onIncrementTasbih: () -> Unit,
    onDecrementTasbih: () -> Unit,
    onResetTasbih: () -> Unit,
    onSelectTasbihPhrase: (Int) -> Unit,
    onSetCustomTasbihPhrase: (String) -> Unit,
    onSetTasbihTarget: (Int) -> Unit,
    onDetectGpsLocation: () -> Unit,
    onSelectCity: (CityPreset) -> Unit,
    onSelectCalculationMethod: (CalculationMethod) -> Unit,
    onToggleHanafiAsr: (Boolean) -> Unit,
    onTogglePrayerAlarm: (PrayerType, Boolean) -> Unit,
    onSelectAlarmOffset: (Int) -> Unit,
    onTriggerTestAlarm: () -> Unit,
    onClearLocationStatus: () -> Unit,
    onTranslationEditionChange: (String) -> Unit,
    onAppLanguageChange: (AppLanguage) -> Unit,
    onReciterChange: (String) -> Unit,
    onDownloadFullQuran: () -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalAppStrings.current
    var selectedTab by remember { mutableIntStateOf(0) }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 680.dp)
                .fillMaxSize(),
            contentPadding = PaddingValues(bottom = 96.dp)
        ) {
            item {
                Column(modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp)) {
                    Text(
                        text = strings.toolsTitle,
                        fontFamily = DisplaySerifFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 28.sp,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = strings.toolsSubtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            item {
                TabRow(
                    selectedTabIndex = selectedTab,
                    containerColor = MaterialTheme.colorScheme.background,
                    contentColor = MaterialTheme.colorScheme.primary
                ) {
                    Tab(
                        selected = selectedTab == 0,
                        onClick = { selectedTab = 0 },
                        modifier = Modifier.testTag("tools_tab_wuridi"),
                        text = { Text(strings.tabWuridi, fontWeight = FontWeight.SemiBold) }
                    )
                    Tab(
                        selected = selectedTab == 1,
                        onClick = { selectedTab = 1 },
                        modifier = Modifier.testTag("tools_tab_prayer"),
                        text = { Text(strings.tabPrayer, fontWeight = FontWeight.SemiBold) }
                    )
                    Tab(
                        selected = selectedTab == 2,
                        onClick = { selectedTab = 2 },
                        modifier = Modifier.testTag("tools_tab_qibla"),
                        text = { Text(strings.tabQibla, fontWeight = FontWeight.SemiBold) }
                    )
                    Tab(
                        selected = selectedTab == 3,
                        onClick = { selectedTab = 3 },
                        modifier = Modifier.testTag("tools_tab_settings"),
                        text = { Text(strings.tabSettings, fontWeight = FontWeight.SemiBold) }
                    )
                }
                Spacer(modifier = Modifier.height(12.dp))
            }

            when (selectedTab) {
                0 -> item {
                    WuridiCounterSection(
                        preferences = preferences,
                        onIncrementTasbih = onIncrementTasbih,
                        onDecrementTasbih = onDecrementTasbih,
                        onResetTasbih = onResetTasbih,
                        onSelectTasbihPhrase = onSelectTasbihPhrase,
                        onSetCustomTasbihPhrase = onSetCustomTasbihPhrase,
                        onSetTasbihTarget = onSetTasbihTarget
                    )
                }

                1 -> item {
                    PrayerTimesTab(
                        preferences = preferences,
                        schedule = prayerSchedule,
                        isFetchingLocation = isFetchingLocation,
                        locationStatusMessage = locationStatusMessage,
                        onDetectGpsLocation = onDetectGpsLocation,
                        onSelectCity = onSelectCity,
                        onSelectCalculationMethod = onSelectCalculationMethod,
                        onToggleHanafiAsr = onToggleHanafiAsr,
                        onTogglePrayerAlarm = onTogglePrayerAlarm,
                        onSelectAlarmOffset = onSelectAlarmOffset,
                        onTriggerTestAlarm = onTriggerTestAlarm,
                        onClearStatusMessage = onClearLocationStatus
                    )
                }

                2 -> item {
                    QiblaCompassTab(
                        preferences = preferences,
                        schedule = prayerSchedule,
                        compassReading = compassReading,
                        isFetchingLocation = isFetchingLocation,
                        onDetectGpsLocation = onDetectGpsLocation
                    )
                }

                3 -> item {
                    SettingsAndDeveloperSection(
                        preferences = preferences,
                        cachedSurahCount = cachedSurahCount,
                        offlineDownloadState = offlineDownloadState,
                        onAppLanguageChange = onAppLanguageChange,
                        onTranslationEditionChange = onTranslationEditionChange,
                        onReciterChange = onReciterChange,
                        onDownloadFullQuran = onDownloadFullQuran
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun WuridiCounterSection(
    preferences: ReaderPreferences,
    onIncrementTasbih: () -> Unit,
    onDecrementTasbih: () -> Unit,
    onResetTasbih: () -> Unit,
    onSelectTasbihPhrase: (Int) -> Unit,
    onSetCustomTasbihPhrase: (String) -> Unit,
    onSetTasbihTarget: (Int) -> Unit
) {
    val strings = LocalAppStrings.current
    val haptic = LocalHapticFeedback.current
    val numberFmt = remember { NumberFormat.getIntegerInstance() }
    var showCustomTargetDialog by remember { mutableStateOf(false) }
    var showCustomPhraseDialog by remember { mutableStateOf(false) }

    val isCustomPhrase = preferences.tasbihPhraseIndex < 0 && preferences.customTasbihPhrase.isNotBlank()
    val activePreset = if (isCustomPhrase) null else {
        dhikrPresets.getOrElse(preferences.tasbihPhraseIndex) { dhikrPresets.first() }
    }

    val rawProgress = if (preferences.tasbihTarget > 0) {
        preferences.tasbihCount.toFloat() / preferences.tasbihTarget.toFloat()
    } else 0f
    val animatedProgress by animateFloatAsState(
        targetValue = rawProgress.coerceIn(0f, 1f),
        animationSpec = spring(),
        label = "wuridi_ring"
    )

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = isCustomPhrase,
                    onClick = { showCustomPhraseDialog = true },
                    leadingIcon = {
                        Icon(Icons.Filled.Edit, contentDescription = null, modifier = Modifier.size(15.dp))
                    },
                    label = { Text(strings.customWuridiChip) }
                )
                dhikrPresets.forEachIndexed { index, phrase ->
                    FilterChip(
                        selected = !isCustomPhrase && preferences.tasbihPhraseIndex == index,
                        onClick = { onSelectTasbihPhrase(index) },
                        label = { Text(phrase.transliteration) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            if (isCustomPhrase) {
                Text(
                    text = preferences.customTasbihPhrase,
                    fontFamily = DisplaySerifFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 26.sp,
                    color = MaterialTheme.colorScheme.primary,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = strings.customWuridiSubtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else if (activePreset != null) {
                Text(
                    text = activePreset.arabic,
                    fontFamily = AmiriFontFamily,
                    fontSize = 30.sp,
                    color = MaterialTheme.colorScheme.primary,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = "${activePreset.transliteration} — ${activePreset.meaning}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            val ringBg = MaterialTheme.colorScheme.surfaceVariant
            val ringFg = MaterialTheme.colorScheme.secondary
            val btnBg = MaterialTheme.colorScheme.primary
            val btnFg = MaterialTheme.colorScheme.onPrimary

            Box(
                modifier = Modifier
                    .size(210.dp)
                    .clip(CircleShape)
                    .clickable {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        onIncrementTasbih()
                    }
                    .testTag("tasbih_tap_circle"),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize().padding(8.dp)) {
                    val strokeWidth = 11.dp.toPx()
                    drawArc(
                        color = ringBg,
                        startAngle = -90f,
                        sweepAngle = 360f,
                        useCenter = false,
                        style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                    )
                    drawArc(
                        color = ringFg,
                        startAngle = -90f,
                        sweepAngle = 360f * animatedProgress,
                        useCenter = false,
                        style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                    )
                }
                Box(
                    modifier = Modifier
                        .size(162.dp)
                        .clip(CircleShape)
                        .background(btnBg),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        val countStr = numberFmt.format(preferences.tasbihCount)
                        Text(
                            text = countStr,
                            fontFamily = DisplaySerifFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = if (countStr.length >= 5) 36.sp else 44.sp,
                            color = btnFg
                        )
                        Text(
                            text = strings.ofTarget(numberFmt.format(preferences.tasbihTarget)),
                            style = MaterialTheme.typography.labelMedium,
                            color = btnFg.copy(alpha = 0.85f)
                        )
                        val pct = (rawProgress * 100f).coerceIn(0f, 100f)
                        Text(
                            text = "%.1f%%".format(pct),
                            style = MaterialTheme.typography.labelSmall,
                            color = btnFg.copy(alpha = 0.72f)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            Text(
                text = strings.wuridiTargetTitle,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(8.dp))

            val presetTargets = listOf(33, 99, 100, 1000, 5000, 10_000)
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                presetTargets.forEach { target ->
                    FilterChip(
                        selected = preferences.tasbihTarget == target,
                        onClick = { onSetTasbihTarget(target) },
                        label = { Text(numberFmt.format(target)) },
                        modifier = Modifier.testTag("wuridi_target_$target")
                    )
                }
                FilterChip(
                    selected = preferences.tasbihTarget !in presetTargets,
                    onClick = { showCustomTargetDialog = true },
                    label = {
                        Text(
                            if (preferences.tasbihTarget !in presetTargets) {
                                strings.customTargetPrefix(numberFmt.format(preferences.tasbihTarget))
                            } else {
                                strings.customDot
                            }
                        )
                    },
                    modifier = Modifier.testTag("wuridi_custom_target_chip")
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = onDecrementTasbih,
                    enabled = preferences.tasbihCount > 0,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("tasbih_undo_button")
                ) {
                    Icon(Icons.Filled.Remove, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(strings.undoOne)
                }
                OutlinedButton(
                    onClick = onResetTasbih,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("tasbih_reset_button")
                ) {
                    Icon(Icons.Filled.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(strings.reset)
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = strings.lifetimeWuridi(numberFmt.format(preferences.totalTasbihLifetime)),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.secondary
            )
        }
    }

    if (showCustomTargetDialog) {
        var input by remember { mutableStateOf(preferences.tasbihTarget.toString()) }
        AlertDialog(
            onDismissRequest = { showCustomTargetDialog = false },
            title = { Text(strings.setWuridiTargetTitle) },
            text = {
                Column {
                    Text(
                        text = strings.setWuridiTargetDesc,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedTextField(
                        value = input,
                        onValueChange = { ch -> input = ch.filter { it.isDigit() }.take(6) },
                        label = { Text(strings.targetCountLabel) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val parsed = input.toIntOrNull()
                        if (parsed != null && parsed >= 1) {
                            onSetTasbihTarget(parsed)
                        }
                        showCustomTargetDialog = false
                    }
                ) {
                    Text(strings.save)
                }
            },
            dismissButton = {
                TextButton(onClick = { showCustomTargetDialog = false }) {
                    Text(strings.cancel)
                }
            }
        )
    }

    if (showCustomPhraseDialog) {
        var phraseInput by remember { mutableStateOf(preferences.customTasbihPhrase) }
        AlertDialog(
            onDismissRequest = { showCustomPhraseDialog = false },
            title = { Text(strings.customWuridiDialogTitle) },
            text = {
                OutlinedTextField(
                    value = phraseInput,
                    onValueChange = { phraseInput = it },
                    label = { Text(strings.customWuridiInputLabel) },
                    placeholder = { Text("Astaghfirullah al-Azim") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (phraseInput.isNotBlank()) {
                            onSetCustomTasbihPhrase(phraseInput)
                        }
                        showCustomTargetDialog = false
                        showCustomPhraseDialog = false
                    }
                ) {
                    Text(strings.usePhrase)
                }
            },
            dismissButton = {
                TextButton(onClick = { showCustomPhraseDialog = false }) {
                    Text(strings.cancel)
                }
            }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SettingsAndDeveloperSection(
    preferences: ReaderPreferences,
    cachedSurahCount: Int,
    offlineDownloadState: OfflineDownloadState,
    onAppLanguageChange: (AppLanguage) -> Unit,
    onTranslationEditionChange: (String) -> Unit,
    onReciterChange: (String) -> Unit,
    onDownloadFullQuran: () -> Unit
) {
    val context = LocalContext.current
    val strings = LocalAppStrings.current
    val currentLang = LocalAppLanguage.current

    Column(modifier = Modifier.fillMaxWidth()) {
        // App Language Selector Card
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 4.dp)
                .testTag("settings_language_card"),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceContainerLow
            )
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Text(
                    text = strings.appLanguageLabel,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = strings.appLanguageSubtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(10.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    AppLanguage.entries.forEach { lang ->
                        FilterChip(
                            selected = currentLang == lang,
                            onClick = { onAppLanguageChange(lang) },
                            label = {
                                Text(
                                    text = if (lang.nativeName == lang.englishName) {
                                        lang.nativeName
                                    } else {
                                        "${lang.nativeName} (${lang.englishName})"
                                    }
                                )
                            },
                            modifier = Modifier.testTag("settings_lang_chip_${lang.code}")
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Translation & Reciter Preferences Card
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 4.dp),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceContainerLow
            )
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Text(
                    text = strings.defaultTranslationLabel,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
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
                HorizontalDivider()
                Spacer(modifier = Modifier.height(14.dp))

                Text(
                    text = strings.defaultReciterLabel,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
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
                HorizontalDivider()
                Spacer(modifier = Modifier.height(14.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = strings.offlineLibraryTitle,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = if (cachedSurahCount >= 114) {
                                strings.offlineAllDownloaded
                            } else {
                                strings.offlinePartialCount(cachedSurahCount)
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    if (cachedSurahCount >= 114) {
                        Icon(
                            imageVector = Icons.Filled.CloudDone,
                            contentDescription = "Offline ready",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    } else if (!offlineDownloadState.isDownloading) {
                        Button(onClick = onDownloadFullQuran) {
                            Icon(Icons.Filled.CloudDownload, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(strings.syncAll)
                        }
                    }
                }

                if (offlineDownloadState.isDownloading) {
                    Spacer(modifier = Modifier.height(10.dp))
                    LinearProgressIndicator(
                        progress = { offlineDownloadState.completedSurahs / 114f },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(50))
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = offlineDownloadState.currentSurahName,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // About Developer Card
        val devName = stringResource(R.string.developer_name)
        val devPhone = stringResource(R.string.developer_phone)
        val devEmail = stringResource(R.string.developer_email)

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp)
                .testTag("developer_info_card"),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceContainerLow
            )
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Text(
                    text = strings.aboutDeveloper,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primaryContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Person,
                            contentDescription = "Developer",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                    Column {
                        Text(
                            text = devName,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = strings.developerRole,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
                HorizontalDivider()
                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .clickable {
                            val dialIntent = Intent(Intent.ACTION_DIAL).apply {
                                data = Uri.parse("tel:$devPhone")
                            }
                            runCatching { context.startActivity(dialIntent) }
                        }
                        .padding(vertical = 8.dp, horizontal = 4.dp)
                        .testTag("developer_phone_row"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Phone,
                        contentDescription = "Developer phone",
                        tint = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = devPhone,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .clickable {
                            val emailIntent = Intent(Intent.ACTION_SENDTO).apply {
                                data = Uri.parse("mailto:$devEmail")
                            }
                            runCatching { context.startActivity(emailIntent) }
                        }
                        .padding(vertical = 8.dp, horizontal = 4.dp)
                        .testTag("developer_email_row"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Email,
                        contentDescription = "Developer email",
                        tint = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = devEmail,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                val waNumber = stringResource(R.string.developer_whatsapp_number)
                val waMessage = Uri.encode("Assalamu Alaikum $devName, I am contacting you from the Al-Quran app.")
                Button(
                    onClick = {
                        val waIntent = Intent(
                            Intent.ACTION_VIEW,
                            Uri.parse("https://wa.me/$waNumber?text=$waMessage")
                        )
                        runCatching { context.startActivity(waIntent) }
                    },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("developer_whatsapp_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Chat,
                        contentDescription = strings.chatOnWhatsApp,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "${strings.chatOnWhatsApp} ($devPhone)",
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }
        }
    }
}
