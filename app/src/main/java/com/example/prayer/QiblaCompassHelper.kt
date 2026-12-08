package com.example.prayer

import android.annotation.SuppressLint
import android.content.Context
import android.hardware.GeomagneticField
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.location.Geocoder
import android.location.Location
import android.location.LocationManager
import android.os.Build
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import java.util.Locale
import kotlin.coroutines.resume
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin

data class CompassReading(
    val azimuthDegrees: Float = 0f,
    val hasSensor: Boolean = true,
    val accuracy: Int = SensorManager.SENSOR_STATUS_ACCURACY_MEDIUM
)

object QiblaSensorHelper {

    fun observeCompassAzimuth(
        context: Context,
        latitude: Double,
        longitude: Double
    ): Flow<CompassReading> = callbackFlow {
        val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
        val rotationVector = sensorManager.getDefaultSensor(Sensor.TYPE_ROTATION_VECTOR)
        val accelerometer = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
        val magnetometer = sensorManager.getDefaultSensor(Sensor.TYPE_MAGNETIC_FIELD)

        if (rotationVector == null && (accelerometer == null || magnetometer == null)) {
            trySend(CompassReading(azimuthDegrees = 0f, hasSensor = false))
            awaitClose { }
            return@callbackFlow
        }

        val declination = runCatching {
            GeomagneticField(
                latitude.toFloat(),
                longitude.toFloat(),
                0f,
                System.currentTimeMillis()
            ).declination
        }.getOrDefault(0f)

        val rotationMatrix = FloatArray(9)
        val orientation = FloatArray(3)
        val gravity = FloatArray(3)
        val geomagnetic = FloatArray(3)
        var hasGravity = false
        var hasMagnetic = false
        var smoothedRadX = 0.0
        var smoothedRadY = 0.0
        var initialized = false
        var currentAccuracy = SensorManager.SENSOR_STATUS_ACCURACY_MEDIUM

        fun emitSmoothedAzimuth(rawDegrees: Float) {
            val trueNorthDeg = (rawDegrees + declination + 360f) % 360f
            val rad = Math.toRadians(trueNorthDeg.toDouble())
            val alpha = 0.16
            if (!initialized) {
                smoothedRadX = cos(rad)
                smoothedRadY = sin(rad)
                initialized = true
            } else {
                smoothedRadX = smoothedRadX * (1.0 - alpha) + cos(rad) * alpha
                smoothedRadY = smoothedRadY * (1.0 - alpha) + sin(rad) * alpha
            }
            val smoothedDeg = ((Math.toDegrees(atan2(smoothedRadY, smoothedRadX)) + 360.0) % 360.0).toFloat()
            trySend(CompassReading(azimuthDegrees = smoothedDeg, hasSensor = true, accuracy = currentAccuracy))
        }

        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent) {
                when (event.sensor.type) {
                    Sensor.TYPE_ROTATION_VECTOR -> {
                        SensorManager.getRotationMatrixFromVector(rotationMatrix, event.values)
                        SensorManager.getOrientation(rotationMatrix, orientation)
                        val deg = Math.toDegrees(orientation[0].toDouble()).toFloat()
                        emitSmoothedAzimuth(deg)
                    }
                    Sensor.TYPE_ACCELEROMETER -> {
                        System.arraycopy(event.values, 0, gravity, 0, 3)
                        hasGravity = true
                        if (hasMagnetic && SensorManager.getRotationMatrix(rotationMatrix, null, gravity, geomagnetic)) {
                            SensorManager.getOrientation(rotationMatrix, orientation)
                            val deg = Math.toDegrees(orientation[0].toDouble()).toFloat()
                            emitSmoothedAzimuth(deg)
                        }
                    }
                    Sensor.TYPE_MAGNETIC_FIELD -> {
                        System.arraycopy(event.values, 0, geomagnetic, 0, 3)
                        hasMagnetic = true
                        if (hasGravity && SensorManager.getRotationMatrix(rotationMatrix, null, gravity, geomagnetic)) {
                            SensorManager.getOrientation(rotationMatrix, orientation)
                            val deg = Math.toDegrees(orientation[0].toDouble()).toFloat()
                            emitSmoothedAzimuth(deg)
                        }
                    }
                }
            }

            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {
                currentAccuracy = accuracy
            }
        }

        if (rotationVector != null) {
            sensorManager.registerListener(listener, rotationVector, SensorManager.SENSOR_DELAY_UI)
        } else {
            sensorManager.registerListener(listener, accelerometer, SensorManager.SENSOR_DELAY_UI)
            sensorManager.registerListener(listener, magnetometer, SensorManager.SENSOR_DELAY_UI)
        }

        awaitClose {
            sensorManager.unregisterListener(listener)
        }
    }
}

data class DetectedLocation(
    val cityName: String,
    val latitude: Double,
    val longitude: Double
)

object DeviceLocationHelper {

    @SuppressLint("MissingPermission")
    suspend fun fetchCurrentLocation(context: Context): Result<DetectedLocation> {
        val fused = getFusedLocation(context)
        val location = fused ?: getLastKnownFrameworkLocation(context)
            ?: return Result.failure(IllegalStateException("Unable to detect device location. Ensure GPS/Location is turned on."))

        val city = resolveCityName(context, location.latitude, location.longitude)
        return Result.success(
            DetectedLocation(
                cityName = city,
                latitude = location.latitude,
                longitude = location.longitude
            )
        )
    }

    @SuppressLint("MissingPermission")
    private suspend fun getFusedLocation(context: Context): Location? =
        suspendCancellableCoroutine { cont ->
            val client = LocationServices.getFusedLocationProviderClient(context)
            val cts = CancellationTokenSource()
            cont.invokeOnCancellation { cts.cancel() }

            runCatching {
                client.getCurrentLocation(Priority.PRIORITY_BALANCED_POWER_ACCURACY, cts.token)
                    .addOnSuccessListener { loc ->
                        if (loc != null) {
                            if (cont.isActive) cont.resume(loc)
                        } else {
                            client.lastLocation
                                .addOnSuccessListener { last -> if (cont.isActive) cont.resume(last) }
                                .addOnFailureListener { if (cont.isActive) cont.resume(null) }
                        }
                    }
                    .addOnFailureListener {
                        if (cont.isActive) cont.resume(null)
                    }
            }.onFailure {
                if (cont.isActive) cont.resume(null)
            }
        }

    @SuppressLint("MissingPermission")
    private fun getLastKnownFrameworkLocation(context: Context): Location? {
        val lm = context.getSystemService(Context.LOCATION_SERVICE) as LocationManager
        val providers = listOf(LocationManager.NETWORK_PROVIDER, LocationManager.GPS_PROVIDER, LocationManager.PASSIVE_PROVIDER)
        for (provider in providers) {
            val loc = runCatching { lm.getLastKnownLocation(provider) }.getOrNull()
            if (loc != null) return loc
        }
        return null
    }

    @Suppress("DEPRECATION")
    private suspend fun resolveCityName(context: Context, lat: Double, lon: Double): String =
        withContext(Dispatchers.IO) {
            runCatching {
                val geocoder = Geocoder(context, Locale.getDefault())
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    suspendCancellableCoroutine { cont ->
                        geocoder.getFromLocation(lat, lon, 1) { addresses ->
                            val first = addresses.firstOrNull()
                            val label = listOfNotNull(
                                first?.locality ?: first?.subAdminArea ?: first?.adminArea,
                                first?.countryName
                            ).joinToString(", ")
                            if (cont.isActive) {
                                cont.resume(label.ifBlank { "Current Location" })
                            }
                        }
                    }
                } else {
                    val addresses = geocoder.getFromLocation(lat, lon, 1)
                    val first = addresses?.firstOrNull()
                    val label = listOfNotNull(
                        first?.locality ?: first?.subAdminArea ?: first?.adminArea,
                        first?.countryName
                    ).joinToString(", ")
                    label.ifBlank { "Current Location" }
                }
            }.getOrDefault("Current Location")
        }
}
