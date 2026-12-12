package com.aperture.imeswitcher

import android.content.ComponentName
import android.content.Context
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.inputmethod.InputMethodManager
import android.widget.Toast
import androidx.activity.ComponentActivity

class IMESwitchActivity : ComponentActivity() {

    private val handler = Handler(Looper.getMainLooper())
    private var imeManager: InputMethodManager? = null
    private var activityHadFocus = false
    private var pickerWasShown = false
    private var pickerRequested = false

    private val launchPicker = Runnable {
        if (!isFinishing && !isDestroyed && !pickerRequested && activityHadFocus) {
            pickerRequested = true
            try {
                val manager = imeManager
                if (manager == null) {
                    showPickerError()
                    finishPicker()
                } else {
                    manager.showInputMethodPicker()
                }
            } catch (_: Exception) {
                showPickerError()
                finishPicker()
            }
        }
    }

    private val pickerTimeout = Runnable {
        if (!isFinishing && !isDestroyed) {
            if (!pickerWasShown) {
                showPickerError()
            }
            finishPicker()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        imeManager = getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
        handler.postDelayed(pickerTimeout, PICKER_TIMEOUT_MS)
    }

    override fun onNewIntent(intent: android.content.Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)

        if (hasFocus) {
            if (activityHadFocus && pickerWasShown) {
                pickerWasShown = false
                finishPicker()
                return
            }

            activityHadFocus = true
            if (!pickerRequested) {
                handler.removeCallbacks(launchPicker)
                handler.postDelayed(launchPicker, PICKER_LAUNCH_DELAY_MS)
            }
            return
        }

        if (activityHadFocus && pickerRequested) {
            pickerWasShown = true
        }
    }

    private fun showPickerError() {
        Toast.makeText(
            this,
            "Couldn't open keyboard picker",
            Toast.LENGTH_SHORT
        ).show()
    }

    private fun finishPicker() {
        if (isFinishing || isDestroyed) return
        handler.removeCallbacks(launchPicker)
        handler.removeCallbacks(pickerTimeout)
        TileServiceRefresh.request(this)
        finish()
    }

    override fun onDestroy() {
        handler.removeCallbacksAndMessages(null)
        imeManager = null
        super.onDestroy()
    }

    companion object {
        private const val PICKER_LAUNCH_DELAY_MS = 200L
        private const val PICKER_TIMEOUT_MS = 60_000L
    }
}

private object TileServiceRefresh {
    fun request(context: Context) {
        try {
            android.service.quicksettings.TileService.requestListeningState(
                context,
                ComponentName(context, IMESwitchTileService::class.java)
            )
        } catch (_: Exception) {
        }
    }
}
