package com.example.drop

import android.accessibilityservice.AccessibilityService
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.res.Configuration
import android.provider.Settings
import android.util.Log
import android.view.accessibility.AccessibilityEvent
import kotlinx.coroutines.flow.MutableStateFlow

class DropAccessibility : AccessibilityService() {

    override fun onServiceConnected() {
        super.onServiceConnected()
        Log.i("DropTest", "ACCESSIBILITY: on, the drop can sit above the status bar")
        current.value = this
        // The camera gestures.
        DropSettings.load(this)
        Gestures.load(this)
        spot?.stop()
        spot = GestureSpot(this).also { it.start() }
    }

    private var spot: GestureSpot? = null

    // Folding, unfolding or turning the phone: move the gesture spot onto the camera again.
    override fun onConfigurationChanged(newConfig: Configuration) {
        super.onConfigurationChanged(newConfig)
        spot?.place()
    }

    // Drop doesn't look at what happens on screen.
    override fun onAccessibilityEvent(event: AccessibilityEvent?) {}

    override fun onInterrupt() {}

    override fun onUnbind(intent: Intent?): Boolean {
        Log.i("DropTest", "ACCESSIBILITY: off, the drop goes back under the status bar")
        spot?.stop()
        spot = null
        current.value = null
        return super.onUnbind(intent)
    }

    override fun onDestroy() {
        spot?.stop()
        spot = null
        current.value = null
        super.onDestroy()
    }

    companion object {
        // The running service, or null while it's switched off.
        val current = MutableStateFlow<DropAccessibility?>(null)

        // Is Drop switched on in Settings > Accessibility? (true even before it has started)
        fun isOn(context: Context): Boolean {
            val me = ComponentName(context, DropAccessibility::class.java).flattenToString()
            val list = Settings.Secure.getString(
                context.contentResolver, Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES
            ) ?: return false
            return list.split(':').any { it.equals(me, ignoreCase = true) }
        }
    }
}
