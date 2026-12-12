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
    private var finishedByTimeout = false

    private val launchPicker = Runnable {
        if (!isFinishing && !isDestroyed && !pickerRequested) {
            pickerRequested = true
            try {
                imeManager?.showInputMethodPicker()
            } catch (_: Exception) {
                showPickerError()
                finishPicker()
            }
        }
    }

    private val pickerTimeout = Runnable {
        if (!isFinishing && !isDestroyed) {
            finishedByTimeout = true
            if (!pickerWasShown) {
                Toast.makeText(
                    this,
                    "Couldn't open keyboard picker",
                    Toast.LENGTH_SHORT
                ).show()
            }
            finishPicker()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        imeManager = getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager

        handler.postDelayed(launchPicker, 300)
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
