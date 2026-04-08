package com.istre3.app.service

import android.Manifest
import android.app.*
import android.content.Intent
import android.content.pm.PackageManager
import android.os.IBinder
import android.os.Looper
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import com.google.android.gms.location.*
import com.istre3.app.data.remote.ApiService
import com.istre3.app.data.remote.SocketManager
import com.istre3.app.data.remote.dto.LocationBatchRequest
import com.istre3.app.data.remote.dto.LocationPoint
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.*
import java.time.Instant
import javax.inject.Inject

@AndroidEntryPoint
class LocationService : Service() {

    @Inject lateinit var api: ApiService
    @Inject lateinit var socketManager: SocketManager

    private lateinit var fusedClient: FusedLocationProviderClient
    private val scope = CoroutineScope(Dispatchers.IO + SupervisorJob())
    private val locationBuffer = mutableListOf<LocationPoint>()

    private val locationCallback = object : LocationCallback() {
        override fun onLocationResult(result: LocationResult) {
            result.lastLocation?.let { loc ->
                synchronized(locationBuffer) {
                    locationBuffer.add(
                        LocationPoint(
                            lat = loc.latitude,
                            lng = loc.longitude,
                            accuracy = loc.accuracy,
                            speed = loc.speed,
                            heading = loc.bearing,
                            timestamp = Instant.now().toString(),
                        ),
                    )
                }
                // Also emit via socket for real-time
                socketManager.emitLocation(loc.latitude, loc.longitude, loc.accuracy, loc.speed, loc.bearing)
            }
        }
    }

    override fun onCreate() {
        super.onCreate()
        fusedClient = LocationServices.getFusedLocationProviderClient(this)
        createNotificationChannel()
        startForeground(NOTIFICATION_ID, buildNotification())
        startLocationUpdates()
        startBatchSender()
    }

    private fun startLocationUpdates() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) return

        val request = LocationRequest.Builder(Priority.PRIORITY_HIGH_ACCURACY, 15_000L)
            .setMinUpdateIntervalMillis(10_000L)
            .build()
        fusedClient.requestLocationUpdates(request, locationCallback, Looper.getMainLooper())
    }

    /** Batch send every 60 seconds */
    private fun startBatchSender() {
        scope.launch {
            while (isActive) {
                delay(60_000L)
                val batch: List<LocationPoint>
                synchronized(locationBuffer) {
                    batch = locationBuffer.toList()
                    locationBuffer.clear()
                }
                if (batch.isNotEmpty()) {
                    try {
                        api.sendLocation(LocationBatchRequest(batch))
                    } catch (_: Exception) {
                        // Re-add failed batch
                        synchronized(locationBuffer) { locationBuffer.addAll(0, batch) }
                    }
                }
            }
        }
    }

    override fun onDestroy() {
        fusedClient.removeLocationUpdates(locationCallback)
        scope.cancel()
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    private fun createNotificationChannel() {
        val channel = NotificationChannel(CHANNEL_ID, "Location Tracking", NotificationManager.IMPORTANCE_LOW)
        getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
    }

    private fun buildNotification(): Notification =
        NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle("istrE3")
            .setContentText("Location tracking active")
            .setSmallIcon(android.R.drawable.ic_menu_mylocation)
            .setOngoing(true)
            .build()

    companion object {
        private const val CHANNEL_ID = "location_tracking"
        private const val NOTIFICATION_ID = 1001
    }
}
