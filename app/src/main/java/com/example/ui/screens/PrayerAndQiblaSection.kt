package com.example.ui.screens

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Alarm
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.data.local.ReaderPreferences
import com.example.prayer.CalculationMethod
import com.example.prayer.CityPreset
import com.example.prayer.CompassReading
import com.example.prayer.DailyPrayerSchedule
import com.example.prayer.PrayerAlarmScheduler
import com.example.prayer.PrayerTimesCalculator
import com.example.prayer.PrayerType
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.DisplaySerifFontFamily
import kotlin.math.abs
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PrayerTimesTab(
    preferences: ReaderPreferences,
    schedule: DailyPrayerSchedule,
    isFetchingLocation: Boolean,
    locationStatusMessage: String?,
    onDetectGpsLocation: () -> Unit,
    onSelectCity: (CityPreset) -> Unit,
    onSelectCalculationMethod: (CalculationMethod) -> Unit,
    onToggleHanafiAsr: (Boolean) -> Unit,
    onTogglePrayerAlarm: (PrayerType, Boolean) -> Unit,
    onSelectAlarmOffset: (Int) -> Unit,
    onTriggerTestAlarm: () -> Unit,
    onClearStatusMessage: () -> Unit
) {
    val strings = LocalAppStrings.current
    val context = LocalContext.current
    var showCitySheet by remember { mutableStateOf(false) }
    var pendingAlarmToggle by remember { mutableStateOf<PrayerType?>(null) }

    val locationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            onDetectGpsLocation()
        }
    }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        val pending = pendingAlarmToggle
        pendingAlarmToggle = null
        if (granted && pending != null) {
            onTogglePrayerAlarm(pending, true)
        }
    }

    val requestLocationAction = {
        val hasPermission = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        if (hasPermission) {
            onDetectGpsLocation()
        } else {
            locationPermissionLauncher.launch(Manifest.permission.ACCESS_COARSE_LOCATION)
        }
    }

    val handleAlarmToggle: (PrayerType, Boolean) -> Unit = { type, enabled ->
        if (!enabled) {
            onTogglePrayerAlarm(type, false)
        } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val hasNotifPerm = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (hasNotifPerm) {
                onTogglePrayerAlarm(type, true)
            } else {
                pendingAlarmToggle = type
                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        } else {
            onTogglePrayerAlarm(type, true)
        }
    }

    val alarmEnabledMap = mapOf(
        PrayerType.FAJR to preferences.alarmFajr,
        PrayerType.DHUHR to preferences.alarmDhuhr,
        PrayerType.ASR to preferences.alarmAsr,
        PrayerType.MAGHRIB to preferences.alarmMaghrib,
        PrayerType.ISHA to preferences.alarmIsha
    )

    val countdownText = remember(schedule.nextPrayerMillis) {
        val diffMs = (schedule.nextPrayerMillis - System.currentTimeMillis()).coerceAtLeast(0L)
        val totalMins = (diffMs / 60_000L).toInt()
        val hrs = totalMins / 60
        val mins = totalMins % 60
        if (hrs > 0) "in ${hrs}h ${mins}m" else "in ${mins}m"
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
    ) {
        // Hero Next Prayer & Location Card
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(22.dp))
                .background(
                    Brush.linearGradient(
                        colors = listOf(
                            MaterialTheme.colorScheme.primary,
                            MaterialTheme.colorScheme.tertiary
                        )
                    )
                )
                .padding(18.dp)
                .testTag("prayer_hero_card")
        ) {
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.LocationOn,
                            contentDescription = null,
                            tint = Color(0xFFF6D897),
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = preferences.prayerCityName,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = Color.White
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = Color.White.copy(alpha = 0.16f),
                            modifier = Modifier
                                .clickable { showCitySheet = true }
                                .testTag("pick_city_button")
                        ) {
                            Text(
                                text = strings.cityLabel,
                                style = MaterialTheme.typography.labelMedium,
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = Color(0xFFE5BA6F),
                            modifier = Modifier
                                .clickable(enabled = !isFetchingLocation) { requestLocationAction() }
                                .testTag("gps_location_button")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                if (isFetchingLocation) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(14.dp),
                                        strokeWidth = 2.dp,
                                        color = Color(0xFF1A1407)
                                    )
                                } else {
                                    Icon(
                                        imageVector = Icons.Filled.MyLocation,
                                        contentDescription = strings.gpsLabel,
                                        tint = Color(0xFF1A1407),
                                        modifier = Modifier.size(14.dp)
                                    )
                                }
                                Text(
                                    text = strings.gpsLabel,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF1A1407)
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))
                Text(
                    text = strings.nextPrayerLabel,
                    style = MaterialTheme.typography.labelSmall,
                    letterSpacing = 1.4.sp,
                    color = Color(0xFFF6D897)
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Bottom
                ) {
                    Text(
                        text = strings.prayerNames[schedule.nextPrayerName] ?: schedule.nextPrayerName,
                        fontFamily = DisplaySerifFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 30.sp,
                        color = Color.White
                    )
                    Text(
                        text = countdownText,
                        style = MaterialTheme.typography.titleMedium,
                        color = Color(0xFFFBE5BD)
                    )
                }

                if (locationStatusMessage != null) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = locationStatusMessage,
                        style = MaterialTheme.typography.labelSmall,
                        color = Color(0xFFFBE5BD),
                        modifier = Modifier.clickable { onClearStatusMessage() }
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Daily Prayer Slots with Alarm Switches
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceContainerLow
            )
        ) {
            Column(modifier = Modifier.padding(vertical = 8.dp)) {
                schedule.slots.forEachIndexed { idx, slot ->
                    val isAlarmEnabled = slot.type?.let { alarmEnabledMap[it] } ?: false
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                if (slot.isNext) {
                                    MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
                                } else Color.Transparent
                            )
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = if (slot.type != null && isAlarmEnabled) {
                                    Icons.Filled.NotificationsActive
                                } else {
                                    Icons.Filled.Schedule
                                },
                                contentDescription = null,
                                tint = if (slot.isNext || isAlarmEnabled) {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                },
                                modifier = Modifier.size(20.dp)
                            )
                            Column {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = strings.prayerNames[slot.name] ?: slot.name,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = if (slot.isNext) FontWeight.Bold else FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = slot.arabicName,
                                        fontFamily = AmiriFontFamily,
                                        fontSize = 16.sp,
                                        color = MaterialTheme.colorScheme.secondary
                                    )
                                }
                                if (slot.isNext) {
                                    Text(
                                        text = strings.upcomingLabel,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = slot.formatted12h(),
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = if (slot.isNext) {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    MaterialTheme.colorScheme.onSurface
                                }
                            )
                            if (slot.type != null) {
                                Switch(
                                    checked = isAlarmEnabled,
                                    onCheckedChange = { checked -> handleAlarmToggle(slot.type, checked) },
                                    modifier = Modifier.testTag("alarm_switch_${slot.type.name.lowercase()}")
                                )
                            } else {
                                Spacer(modifier = Modifier.width(52.dp))
                            }
                        }
                    }
                    if (idx < schedule.slots.lastIndex) {
                        HorizontalDivider(
                            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f),
                            modifier = Modifier.padding(horizontal = 16.dp)
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Alarm Offset & Method Settings Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceContainerLow
            )
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Alarm,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = strings.alarmReminderTiming,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    OutlinedButton(
                        onClick = {
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                                ContextCompat.checkSelfPermission(
                                    context,
                                    Manifest.permission.POST_NOTIFICATIONS
                                ) != PackageManager.PERMISSION_GRANTED
                            ) {
                                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                            } else {
                                onTriggerTestAlarm()
                            }
                        },
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                        modifier = Modifier.testTag("test_alarm_button")
                    ) {
                        Text(strings.testAlarm, style = MaterialTheme.typography.labelMedium)
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(
                        0 to strings.atAdhan,
                        5 to strings.minutesBefore(5),
                        10 to strings.minutesBefore(10),
                        15 to strings.minutesBefore(15)
                    ).forEach { (mins, label) ->
                        FilterChip(
                            selected = preferences.alarmOffsetMinutes == mins,
                            onClick = { onSelectAlarmOffset(mins) },
                            label = { Text(label) }
                        )
                    }
                }

                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && !PrayerAlarmScheduler.canScheduleExactAlarms(context)) {
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedButton(
                        onClick = {
                            val intent = Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM).apply {
                                data = Uri.parse("package:${context.packageName}")
                            }
                            runCatching { context.startActivity(intent) }
                        }
                    ) {
                        Text(strings.enableExactAlarm, style = MaterialTheme.typography.labelMedium)
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
                HorizontalDivider()
                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = strings.calculationMethodLabel,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    CalculationMethod.entries.forEach { method ->
                        FilterChip(
                            selected = preferences.calculationMethod == method.name,
                            onClick = { onSelectCalculationMethod(method) },
                            label = { Text(method.title) }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = strings.hanafiAsrTitle,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Medium
                        )
                        Text(
                            text = strings.hanafiAsrSubtitle,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = preferences.hanafiAsr,
                        onCheckedChange = onToggleHanafiAsr
                    )
                }
            }
        }
    }

    if (showCitySheet) {
        ModalBottomSheet(onDismissRequest = { showCitySheet = false }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .navigationBarsPadding()
            ) {
                Text(
                    text = strings.selectCityTitle,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(12.dp))
                LazyColumn(
                    modifier = Modifier.height(340.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    items(PrayerTimesCalculator.presetCities) { city ->
                        val label = "${city.name}, ${city.country}"
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .clickable {
                                    onSelectCity(city)
                                    showCitySheet = false
                                },
                            color = if (preferences.prayerCityName == label) {
                                MaterialTheme.colorScheme.primaryContainer
                            } else {
                                MaterialTheme.colorScheme.surfaceContainerLow
                            }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.bodyLarge,
                                    fontWeight = FontWeight.Medium
                                )
                                if (preferences.prayerCityName == label) {
                                    Icon(
                                        imageVector = Icons.Filled.CheckCircle,
                                        contentDescription = "Selected",
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}

@Composable
fun QiblaCompassTab(
    preferences: ReaderPreferences,
    schedule: DailyPrayerSchedule,
    compassReading: CompassReading,
    isFetchingLocation: Boolean,
    onDetectGpsLocation: () -> Unit
) {
    val strings = LocalAppStrings.current
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val qiblaBearing = schedule.qiblaBearingDegrees.toFloat()

    val locationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) onDetectGpsLocation()
    }

    // Relative angle to rotate the Ka'bah pointer relative to phone's top edge
    val rawDiff = ((qiblaBearing - compassReading.azimuthDegrees + 540f) % 360f) - 180f
    val isAligned = compassReading.hasSensor && abs(rawDiff) <= 5f

    val animatedDialRotation by animateFloatAsState(
        targetValue = -compassReading.azimuthDegrees,
        animationSpec = spring(stiffness = 220f),
        label = "compass_dial_rot"
    )
    val animatedQiblaRotation by animateFloatAsState(
        targetValue = qiblaBearing - compassReading.azimuthDegrees,
        animationSpec = spring(stiffness = 220f),
        label = "qibla_needle_rot"
    )

    var wasAligned by remember { mutableStateOf(false) }
    LaunchedEffect(isAligned) {
        if (isAligned && !wasAligned) {
            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
        }
        wasAligned = isAligned
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("qibla_compass_card"),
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
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = strings.qiblaDirectionTitle,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = preferences.prayerCityName,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    OutlinedButton(
                        onClick = {
                            val hasPerm = ContextCompat.checkSelfPermission(
                                context,
                                Manifest.permission.ACCESS_COARSE_LOCATION
                            ) == PackageManager.PERMISSION_GRANTED
                            if (hasPerm) {
                                onDetectGpsLocation()
                            } else {
                                locationPermissionLauncher.launch(Manifest.permission.ACCESS_COARSE_LOCATION)
                            }
                        },
                        enabled = !isFetchingLocation
                    ) {
                        Icon(Icons.Filled.MyLocation, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(strings.gpsLabel, style = MaterialTheme.typography.labelMedium)
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Alignment status pill
                Surface(
                    shape = RoundedCornerShape(50),
                    color = if (isAligned) {
                        MaterialTheme.colorScheme.primaryContainer
                    } else {
                        MaterialTheme.colorScheme.surfaceVariant
                    }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = if (isAligned) Icons.Filled.CheckCircle else Icons.Filled.Explore,
                            contentDescription = null,
                            tint = if (isAligned) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = when {
                                !compassReading.hasSensor -> strings.compassUnavailable
                                isAligned -> strings.facingQibla
                                rawDiff > 0 -> strings.turnRightDegrees(rawDiff.roundToInt())
                                else -> strings.turnLeftDegrees(abs(rawDiff).roundToInt())
                            },
                            style = MaterialTheme.typography.labelLarge,
                            color = if (isAligned) {
                                MaterialTheme.colorScheme.onPrimaryContainer
                            } else {
                                MaterialTheme.colorScheme.onSurface
                            }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(22.dp))

                // Custom Canvas Compass Rose + Qibla Needle
                val ringColor = if (isAligned) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
                val goldColor = MaterialTheme.colorScheme.secondary
                val emeraldColor = MaterialTheme.colorScheme.primary
                val bgCircle = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)

                Box(
                    modifier = Modifier
                        .size(256.dp)
                        .border(
                            width = if (isAligned) 3.dp else 1.5.dp,
                            color = ringColor,
                            shape = CircleShape
                        )
                        .clip(CircleShape)
                        .background(bgCircle),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.fillMaxSize().padding(14.dp)) {
                        val radius = size.minDimension / 2f
                        val center = Offset(size.width / 2f, size.height / 2f)

                        // Rotating compass ticks
                        rotate(degrees = animatedDialRotation, pivot = center) {
                            for (deg in 0 until 360 step 15) {
                                val isMajor = deg % 90 == 0
                                val tickLen = if (isMajor) 16.dp.toPx() else 8.dp.toPx()
                                val tickColor = if (deg == 0) Color(0xFFD32F2F) else ringColor.copy(alpha = 0.65f)
                                rotate(degrees = deg.toFloat(), pivot = center) {
                                    drawLine(
                                        color = tickColor,
                                        start = Offset(center.x, center.y - radius + 4.dp.toPx()),
                                        end = Offset(center.x, center.y - radius + 4.dp.toPx() + tickLen),
                                        strokeWidth = if (isMajor) 2.5.dp.toPx() else 1.3.dp.toPx(),
                                        cap = StrokeCap.Round
                                    )
                                }
                            }
                        }

                        // Inner decorative ring
                        drawCircle(
                            color = goldColor.copy(alpha = 0.35f),
                            radius = radius * 0.68f,
                            center = center,
                            style = Stroke(width = 1.5.dp.toPx())
                        )

                        // Rotating Qibla Pointer Arrow
                        rotate(degrees = animatedQiblaRotation, pivot = center) {
                            val arrowPath = Path().apply {
                                moveTo(center.x, center.y - radius * 0.82f)
                                lineTo(center.x - 13.dp.toPx(), center.y - 12.dp.toPx())
                                lineTo(center.x, center.y - 24.dp.toPx())
                                lineTo(center.x + 13.dp.toPx(), center.y - 12.dp.toPx())
                                close()
                            }
                            drawPath(
                                path = arrowPath,
                                color = if (isAligned) emeraldColor else goldColor
                            )
                            drawLine(
                                color = if (isAligned) emeraldColor else goldColor,
                                start = center,
                                end = Offset(center.x, center.y - radius * 0.72f),
                                strokeWidth = 4.dp.toPx(),
                                cap = StrokeCap.Round
                            )
                        }

                        // Center Ka'bah emblem
                        drawCircle(
                            color = emeraldColor,
                            radius = 20.dp.toPx(),
                            center = center
                        )
                        drawCircle(
                            color = goldColor,
                            radius = 20.dp.toPx(),
                            center = center,
                            style = Stroke(width = 2.dp.toPx())
                        )
                        val kaabaSize = 16.dp.toPx()
                        drawRect(
                            color = Color(0xFF141414),
                            topLeft = Offset(center.x - kaabaSize / 2f, center.y - kaabaSize / 2f),
                            size = androidx.compose.ui.geometry.Size(kaabaSize, kaabaSize)
                        )
                        drawLine(
                            color = goldColor,
                            start = Offset(center.x - kaabaSize / 2f, center.y - kaabaSize * 0.16f),
                            end = Offset(center.x + kaabaSize / 2f, center.y - kaabaSize * 0.16f),
                            strokeWidth = 2.2.dp.toPx()
                        )
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    QiblaStatPill(
                        label = strings.qiblaBearing,
                        value = "${qiblaBearing.roundToInt()}°"
                    )
                    QiblaStatPill(
                        label = strings.headingLabel,
                        value = if (compassReading.hasSensor) "${compassReading.azimuthDegrees.roundToInt()}°" else "—"
                    )
                    QiblaStatPill(
                        label = strings.toMakkah,
                        value = "${schedule.distanceToKaabaKm} km"
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = strings.compassCalibrationTip,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

@Composable
private fun QiblaStatPill(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
