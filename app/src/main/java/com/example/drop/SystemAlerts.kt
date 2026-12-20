package com.example.drop

import android.Manifest
import android.annotation.SuppressLint
import android.app.NotificationManager
import android.bluetooth.BluetoothDevice
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.database.ContentObserver
import android.hardware.camera2.CameraManager
import android.hardware.usb.UsbDevice
import android.hardware.usb.UsbManager
import android.media.AudioManager
import android.media.AudioRecordingConfiguration
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.net.NetworkRequest
import android.net.Uri
import android.os.BatteryManager
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.os.PowerManager
import android.provider.Settings
import android.telephony.ServiceState
import android.telephony.TelephonyCallback
import android.telephony.TelephonyManager
import android.util.Log
import androidx.core.content.ContextCompat
import androidx.core.content.IntentCompat

// ---- TUNING KNOBS ----
private const val QUIET_START_MS = 3000L   // ignore everything for this long after starting.
// Android reports how things are right now when we
// start listening, and those aren't changes.
private const val REPEAT_GAP_MS = 1500L    // the same alert won't drop twice within this time
// (except volume and brightness, which update in place)

private const val ALERT_TAG = "DropTest"

class SystemAlerts(private val context: Context) {
    private val handler = Handler(Looper.getMainLooper())
    private var startedAt = 0L
    private val lastShown = mutableMapOf<String, Long>()
    private val lastValue = mutableMapOf<String, String>()   // STEP 26n: what each alert last said

    // Everything we listen with, so stop() can hang up on all of it.
    private val receivers = mutableListOf<BroadcastReceiver>()
    private val observers = mutableListOf<ContentObserver>()
    private val networkCallbacks = mutableListOf<ConnectivityManager.NetworkCallback>()
    private var torchCallback: CameraManager.TorchCallback? = null
    private var cameraCallback: CameraManager.AvailabilityCallback? = null
    private var recordingCallback: AudioManager.AudioRecordingCallback? = null
    private var telephonyCallback: TelephonyCallback? = null

    // What we remember between messages, to tell real changes apart.
    private var batteryPercent = -1
    private var lowWarned = false
    private var fullShown = false
    private var usbConnected: Boolean? = null
    private var usbMode: String? = null
    private var inService: Boolean? = null
    private val camerasInUse = mutableSetOf<String>()
    private var micInUse = false

    private val audio get() = context.getSystemService(AudioManager::class.java)

    fun start() {
        startedAt = System.currentTimeMillis()
        watchBattery()
        watchNetwork()
        watchBluetoothAndUsb()
        watchSoundAndDisplay()
        watchPrivacy()
        watchApps()
        Log.i(ALERT_TAG, "ALERTS: watching the phone for system alerts")
    }

    fun stop() {
        for (r in receivers) {
            try {
                context.unregisterReceiver(r)
            } catch (e: Exception) {
                // Already gone.
            }
        }
        receivers.clear()
        for (o in observers) context.contentResolver.unregisterContentObserver(o)
        observers.clear()
        val cm = context.getSystemService(ConnectivityManager::class.java)
        for (cb in networkCallbacks) {
            try {
                cm?.unregisterNetworkCallback(cb)
            } catch (e: Exception) {
                // Already gone.
            }
        }
        networkCallbacks.clear()
        val cam = context.getSystemService(CameraManager::class.java)
        torchCallback?.let { cam?.unregisterTorchCallback(it) }
        cameraCallback?.let { cam?.unregisterAvailabilityCallback(it) }
        recordingCallback?.let { audio?.unregisterAudioRecordingCallback(it) }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            telephonyCallback?.let {
                context.getSystemService(TelephonyManager::class.java)?.unregisterTelephonyCallback(it)
            }
        }
        torchCallback = null
        cameraCallback = null
        recordingCallback = null
        telephonyCallback = null
    }

    // ---------------------------------------------------------------------------------------
    // Sending an alert to the drop
    // ---------------------------------------------------------------------------------------

    // id: the alert's id in Alerts.kt. value: the live value for the pill. line: the card's text.
    // key: alerts with the same key replace each other on the drop instead of stacking
    // (so "Wi-Fi disconnected" replaces "Wi-Fi connected"). repeatOk: allow quick repeats.
    private fun drop(id: String, value: String, line: String, key: String = id, repeatOk: Boolean = false) {
        val def = Alerts.def(id) ?: return
        val now = System.currentTimeMillis()
        if (now - startedAt < QUIET_START_MS) return
        if (!DropSettings.enabled.value) return
        if (!Alerts.style(def).on) {
            Log.i(ALERT_TAG, "ALERT $id skipped: switched off on Drop's Home tab")
            return
        }
        val gapKey = "$id/$key"
        // STEP 26n: only a REPEAT of the same thing is held back. A real change (Vibrate ->
        // Silent, DND on -> off) always shows straight away, even right after the last one.
        val sameAsLast = lastValue[gapKey] == value
        if (!repeatOk && sameAsLast && now - (lastShown[gapKey] ?: 0L) < REPEAT_GAP_MS) return
        lastShown[gapKey] = now
        lastValue[gapKey] = value
        Log.i(ALERT_TAG, "ALERT $id | $value | $line")
        DropFeed.events.tryEmit(
            DropEvent.Posted(Note("sys-$key", "", def.title, line, alertId = id, value = value))
        )
    }

    // Takes an alert off the drop (when the thing it was about has ended).
    private fun clear(key: String) {
        DropFeed.events.tryEmit(DropEvent.Removed("sys-$key"))
    }

    // Listens for a broadcast. Mistakes inside are logged instead of crashing Drop.
    private fun listen(filter: IntentFilter, handle: (Intent) -> Unit) {
        val receiver = object : BroadcastReceiver() {
            override fun onReceive(c: Context, intent: Intent) {
                try {
                    handle(intent)
                } catch (e: Exception) {
                    Log.i(ALERT_TAG, "ALERTS: problem handling ${intent.action}: $e")
                }
            }
        }
        try {
            ContextCompat.registerReceiver(context, receiver, filter, ContextCompat.RECEIVER_EXPORTED)
            receivers.add(receiver)
        } catch (e: Exception) {
            Log.i(ALERT_TAG, "ALERTS: can't listen for ${filter.getAction(0)}: $e")
        }
    }

    private fun listen(action: String, handle: (Intent) -> Unit) = listen(IntentFilter(action), handle)

    // Watches one phone setting (like screen brightness).
    private fun observe(uri: Uri, handle: () -> Unit) {
        val observer = object : ContentObserver(handler) {
            override fun onChange(selfChange: Boolean) {
                try {
                    handle()
                } catch (e: Exception) {
                    Log.i(ALERT_TAG, "ALERTS: problem reading $uri: $e")
                }
            }
        }
        context.contentResolver.registerContentObserver(uri, false, observer)
        observers.add(observer)
    }

    // ---------------------------------------------------------------------------------------
    // Battery & power
    // ---------------------------------------------------------------------------------------

    private fun percentText(): String {
        if (batteryPercent >= 0) return "$batteryPercent%"
        val p = context.getSystemService(BatteryManager::class.java)
            ?.getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY) ?: -1
        return if (p >= 0) "$p%" else ""
    }

    private fun watchBattery() {
        listen(Intent.ACTION_POWER_CONNECTED) {
            drop("charging_started", percentText(), "Charging · ${percentText()}", key = "power")
        }
        listen(Intent.ACTION_POWER_DISCONNECTED) {
            drop("charging_stopped", percentText(), "Unplugged at ${percentText()}", key = "power")
        }
        // Sent every time the battery changes (often). We only act when a line is crossed.
        listen(Intent.ACTION_BATTERY_CHANGED) { onBattery(it) }

        listen(PowerManager.ACTION_POWER_SAVE_MODE_CHANGED) {
            val on = context.getSystemService(PowerManager::class.java)?.isPowerSaveMode == true
            drop(
                "battery_saver", if (on) "On" else "Off",
                if (on) "Battery saver turned on" else "Battery saver turned off"
            )
        }
    }

    private fun onBattery(intent: Intent) {
        val level = intent.getIntExtra(BatteryManager.EXTRA_LEVEL, -1)
        val scale = intent.getIntExtra(BatteryManager.EXTRA_SCALE, 100).coerceAtLeast(1)
        if (level < 0) return
        val percent = level * 100 / scale
        val status = intent.getIntExtra(BatteryManager.EXTRA_STATUS, -1)
        val plugged = intent.getIntExtra(BatteryManager.EXTRA_PLUGGED, 0) != 0
        val first = batteryPercent < 0
        batteryPercent = percent

        // Low battery: once each time it drops under your line. Resets when charging or
        // when it's back a little above the line.
        val lowDef = Alerts.def("low_battery")
        val line = lowDef?.let { Alerts.style(it).extra } ?: 20
        if (plugged || percent >= line + 2) lowWarned = false
        if (!plugged && percent < line && !lowWarned) {
            lowWarned = true
            if (!first) drop("low_battery", "$percent%", "Battery low · $percent%")
        }

        // Battery full: once per charge.
        val full = status == BatteryManager.BATTERY_STATUS_FULL || (plugged && percent >= 100)
        if (!plugged) fullShown = false
        if (full && !fullShown) {
            fullShown = true
            if (!first) drop("battery_full", "100%", "Battery full, you can unplug", key = "power")
        }
    }

    // ---------------------------------------------------------------------------------------
    // Network & signal
    // ---------------------------------------------------------------------------------------

    private fun watchNetwork() {
        val cm = context.getSystemService(ConnectivityManager::class.java)
        if (cm != null) {
            watchNetworkType(
                cm,
                NetworkRequest.Builder().addTransportType(NetworkCapabilities.TRANSPORT_WIFI).build(),
                onUp = { drop("wifi_connected", "On", "Connected to Wi-Fi", key = "wifi") },
                onDown = { drop("wifi_disconnected", "Off", "Wi-Fi disconnected", key = "wifi") }
            )
            watchNetworkType(
                cm,
                NetworkRequest.Builder()
                    .addTransportType(NetworkCapabilities.TRANSPORT_VPN)
                    .removeCapability(NetworkCapabilities.NET_CAPABILITY_NOT_VPN)
                    .build(),
                onUp = { drop("vpn_on", "On", "VPN connected", key = "vpn") },
                onDown = { drop("vpn_off", "Off", "VPN disconnected", key = "vpn") }
            )
        }

        listen(Intent.ACTION_AIRPLANE_MODE_CHANGED) {
            if (it.getBooleanExtra("state", false)) {
                drop("airplane_on", "On", "Airplane mode on", key = "airplane")
            } else {
                drop("airplane_off", "Off", "Airplane mode off", key = "airplane")
            }
        }

        // Hotspot: Android doesn't officially tell apps, but most phones still send this.
        listen("android.net.wifi.WIFI_AP_STATE_CHANGED") {
            when (it.getIntExtra("wifi_state", -1)) {
                13 -> drop("hotspot_on", "On", "Hotspot turned on", key = "hotspot")    // 13 = on
                11 -> drop("hotspot_off", "Off", "Hotspot turned off", key = "hotspot") // 11 = off
            }
        }

        // No signal: Android 12 and newer.
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val tm = context.getSystemService(TelephonyManager::class.java) ?: return
            val callback = object : TelephonyCallback(), TelephonyCallback.ServiceStateListener {
                override fun onServiceStateChanged(serviceState: ServiceState) {
                    handler.post { onService(serviceState.state) }
                }
            }
            try {
                tm.registerTelephonyCallback(context.mainExecutor, callback)
                telephonyCallback = callback
            } catch (e: Exception) {
                Log.i(ALERT_TAG, "ALERTS: can't watch mobile signal: $e")
            }
        }
    }

    // Calls onUp when a network of this kind appears and onDown when it goes.
    private fun watchNetworkType(
        cm: ConnectivityManager,
        request: NetworkRequest,
        onUp: () -> Unit,
        onDown: () -> Unit
    ) {
        val callback = object : ConnectivityManager.NetworkCallback() {
            override fun onAvailable(network: Network) = onUp()
            override fun onLost(network: Network) = onDown()
        }
        try {
            cm.registerNetworkCallback(request, callback, handler)
            networkCallbacks.add(callback)
        } catch (e: Exception) {
            Log.i(ALERT_TAG, "ALERTS: can't watch the network: $e")
        }
    }

    private fun onService(state: Int) {
        // Airplane mode switches the radio off on purpose. That's not "no signal".
        if (state == ServiceState.STATE_POWER_OFF) {
            inService = null
            clear("no_signal")
            return
        }
        val ok = state == ServiceState.STATE_IN_SERVICE
        if (inService == true && !ok) drop("no_signal", "No service", "No mobile signal")
        if (ok && inService == false) clear("no_signal")
        inService = ok
    }

    // ---------------------------------------------------------------------------------------
    // Bluetooth & USB
    // ---------------------------------------------------------------------------------------

    private fun hasBluetoothPermission(): Boolean =
        Build.VERSION.SDK_INT < Build.VERSION_CODES.S ||
                ContextCompat.checkSelfPermission(context, Manifest.permission.BLUETOOTH_CONNECT) ==
                PackageManager.PERMISSION_GRANTED

    private fun watchBluetoothAndUsb() {
        // Bluetooth: needs the "Nearby devices" permission (Drop's Home tab asks for it).
        val bt = IntentFilter().apply {
            addAction(BluetoothDevice.ACTION_ACL_CONNECTED)
            addAction(BluetoothDevice.ACTION_ACL_DISCONNECTED)
        }
        listen(bt) { onBluetooth(it) }

        // USB devices plugged into the phone (keyboards, drives, ...).
        val usbDevices = IntentFilter().apply {
            addAction(UsbManager.ACTION_USB_DEVICE_ATTACHED)
            addAction(UsbManager.ACTION_USB_DEVICE_DETACHED)
        }
        listen(usbDevices) { intent ->
            val device = IntentCompat.getParcelableExtra(intent, UsbManager.EXTRA_DEVICE, UsbDevice::class.java)
            val name = try {
                device?.productName
            } catch (e: Exception) {
                null
            } ?: "USB device"
            if (intent.action == UsbManager.ACTION_USB_DEVICE_ATTACHED) {
                drop("usb_connected", name, "$name connected", key = "usb")
            } else {
                drop("usb_disconnected", name, "$name disconnected", key = "usb")
            }
        }

        // The phone plugged into a computer, and its USB mode (not official, but widely sent).
        listen("android.hardware.usb.action.USB_STATE") { onUsbState(it) }
    }

    @SuppressLint("MissingPermission")
    private fun onBluetooth(intent: Intent) {
        if (!hasBluetoothPermission()) return
        val device = IntentCompat.getParcelableExtra(intent, BluetoothDevice.EXTRA_DEVICE, BluetoothDevice::class.java)
            ?: return
        // Only your paired devices (earbuds, watch, car), not every gadget nearby.
        if (device.bondState != BluetoothDevice.BOND_BONDED) return
        val name = device.name ?: "Bluetooth device"
        if (intent.action == BluetoothDevice.ACTION_ACL_CONNECTED) {
            drop("bt_connected", name, "$name connected", key = "bt-${device.address}")
        } else {
            drop("bt_disconnected", name, "$name disconnected", key = "bt-${device.address}")
        }
    }

    private fun onUsbState(intent: Intent) {
        val connected = intent.getBooleanExtra("connected", false)
        val mode = when {
            intent.getBooleanExtra("mtp", false) -> "File transfer"
            intent.getBooleanExtra("ptp", false) -> "Photos"
            intent.getBooleanExtra("rndis", false) -> "USB tethering"
            intent.getBooleanExtra("midi", false) -> "MIDI"
            else -> "Charging only"
        }
        val was = usbConnected
        usbConnected = connected
        when {
            was == null -> usbMode = if (connected) mode else null   // the first message: just remember
            connected && !was -> {
                usbMode = mode
                drop("usb_connected", "Computer", "Connected to a computer · $mode", key = "usb")
            }
            !connected && was -> {
                usbMode = null
                drop("usb_disconnected", "Computer", "Disconnected from the computer", key = "usb")
            }
            connected && mode != usbMode -> {
                usbMode = mode
                drop("usb_mode", mode, "USB mode: $mode", key = "usb")
            }
        }
    }

    // ---------------------------------------------------------------------------------------
    // Sound & display
    // ---------------------------------------------------------------------------------------

    private fun watchSoundAndDisplay() {
        // Media volume (music, videos). Not official, but every phone sends it.
        listen("android.media.VOLUME_CHANGED_ACTION") {
            val stream = it.getIntExtra("android.media.EXTRA_VOLUME_STREAM_TYPE", -1)
            if (stream != AudioManager.STREAM_MUSIC) return@listen
            val v = it.getIntExtra("android.media.EXTRA_VOLUME_STREAM_VALUE", -1)
            val before = it.getIntExtra("android.media.EXTRA_PREV_VOLUME_STREAM_VALUE", -1)
            if (v < 0 || v == before) return@listen
            val max = (audio?.getStreamMaxVolume(AudioManager.STREAM_MUSIC) ?: 15).coerceAtLeast(1)
            val percent = v * 100 / max
            drop("volume", "$percent%", "Media volume $percent%", repeatOk = true)
        }

        listen(AudioManager.RINGER_MODE_CHANGED_ACTION) {
            val name = when (audio?.ringerMode) {
                AudioManager.RINGER_MODE_SILENT -> "Silent"
                AudioManager.RINGER_MODE_VIBRATE -> "Vibrate"
                else -> "Ring"
            }
            drop("ring_mode", name, "Ring mode: $name")
        }

        listen(NotificationManager.ACTION_INTERRUPTION_FILTER_CHANGED) {
            val filter = context.getSystemService(NotificationManager::class.java)?.currentInterruptionFilter
                ?: NotificationManager.INTERRUPTION_FILTER_ALL
            val on = filter > NotificationManager.INTERRUPTION_FILTER_ALL
            drop("dnd", if (on) "On" else "Off", if (on) "Do Not Disturb is on" else "Do Not Disturb is off")
        }

        // Flashlight: drops when it turns on, goes away when it turns off.
        val cam = context.getSystemService(CameraManager::class.java)
        if (cam != null) {
            val torch = object : CameraManager.TorchCallback() {
                override fun onTorchModeChanged(cameraId: String, enabled: Boolean) {
                    if (enabled) drop("flashlight", "On", "Flashlight on") else clear("flashlight")
                }
            }
            try {
                cam.registerTorchCallback(torch, handler)
                torchCallback = torch
            } catch (e: Exception) {
                Log.i(ALERT_TAG, "ALERTS: can't watch the flashlight: $e")
            }
        }

        // Brightness: only when you set it yourself (auto-brightness changes it all the time).
        observe(Settings.System.getUriFor(Settings.System.SCREEN_BRIGHTNESS)) {
            val cr = context.contentResolver
            val auto = Settings.System.getInt(cr, Settings.System.SCREEN_BRIGHTNESS_MODE, 0) ==
                    Settings.System.SCREEN_BRIGHTNESS_MODE_AUTOMATIC
            if (!auto) {
                val b = Settings.System.getInt(cr, Settings.System.SCREEN_BRIGHTNESS, 0)
                val percent = (b * 100 / 255).coerceIn(0, 100)
                drop("brightness", "$percent%", "Brightness $percent%", repeatOk = true)
            }
        }

        // Rotation lock: the Auto rotate switch in quick settings.
        observe(Settings.System.getUriFor(Settings.System.ACCELEROMETER_ROTATION)) {
            val autoRotate = Settings.System.getInt(context.contentResolver, Settings.System.ACCELEROMETER_ROTATION, 0) == 1
            drop(
                "rotation_lock", if (autoRotate) "Auto" else "Locked",
                if (autoRotate) "Auto-rotate on" else "Rotation locked"
            )
        }
    }

    // ---------------------------------------------------------------------------------------
    // Privacy: camera and microphone in use (by any app)
    // ---------------------------------------------------------------------------------------

    private fun watchPrivacy() {
        val cam = context.getSystemService(CameraManager::class.java)
        if (cam != null) {
            val callback = object : CameraManager.AvailabilityCallback() {
                override fun onCameraUnavailable(cameraId: String) {
                    if (camerasInUse.add(cameraId) && camerasInUse.size == 1) {
                        drop("camera_in_use", "In use", "An app is using the camera")
                    }
                }

                override fun onCameraAvailable(cameraId: String) {
                    if (camerasInUse.remove(cameraId) && camerasInUse.isEmpty()) clear("camera_in_use")
                }
            }
            try {
                cam.registerAvailabilityCallback(callback, handler)
                cameraCallback = callback
            } catch (e: Exception) {
                Log.i(ALERT_TAG, "ALERTS: can't watch the camera: $e")
            }
        }

        val am = audio
        if (am != null) {
            val callback = object : AudioManager.AudioRecordingCallback() {
                override fun onRecordingConfigChanged(configs: List<AudioRecordingConfiguration>?) {
                    val now = !configs.isNullOrEmpty()
                    if (now && !micInUse) drop("mic_in_use", "In use", "An app is using the microphone")
                    if (!now && micInUse) clear("mic_in_use")
                    micInUse = now
                }
            }
            try {
                am.registerAudioRecordingCallback(callback, handler)
                recordingCallback = callback
            } catch (e: Exception) {
                Log.i(ALERT_TAG, "ALERTS: can't watch the microphone: $e")
            }
        }
    }

    // ---------------------------------------------------------------------------------------
    // Apps installed, updated, removed
    // ---------------------------------------------------------------------------------------

    private fun watchApps() {
        val filter = IntentFilter().apply {
            addAction(Intent.ACTION_PACKAGE_ADDED)
            addAction(Intent.ACTION_PACKAGE_FULLY_REMOVED)
            addDataScheme("package")
        }
        listen(filter) { intent ->
            val pkg = intent.data?.schemeSpecificPart ?: return@listen
            if (pkg == context.packageName) return@listen
            if (intent.action == Intent.ACTION_PACKAGE_ADDED) {
                val name = appName(pkg)
                if (intent.getBooleanExtra(Intent.EXTRA_REPLACING, false)) {
                    drop("app_updated", name, "Updated: $name", key = "app-$pkg")
                } else {
                    drop("app_installed", name, "Installed: $name", key = "app-$pkg")
                }
            } else {
                // It's gone, so its real name can't be looked up any more.
                val name = pkg.substringAfterLast('.').replaceFirstChar { it.uppercase() }
                drop("app_removed", name, "Removed: $name", key = "app-$pkg")
            }
        }
    }

    private fun appName(pkg: String): String = try {
        val pm = context.packageManager
        pm.getApplicationLabel(pm.getApplicationInfo(pkg, 0)).toString()
    } catch (e: Exception) {
        pkg.substringAfterLast('.').replaceFirstChar { it.uppercase() }
    }
}
