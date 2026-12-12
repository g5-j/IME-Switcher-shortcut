package com.aperture.imeswitcher

import android.content.Context
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.inputmethod.InputMethodManager
import android.widget.Toast
import androidx.activity.ComponentActivity

class IMESwitchActivity : ComponentActivity() {

    private var imeManager: InputMethodManager? = null
    private var activityHadFocus = false
    private var pickerWasShown = false
    private var pickerRequested = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        imeManager = getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager

        window.decorView.post {
            Handler(Looper.getMainLooper()).postDelayed({
                if (!isFinishing && !isDestroyed) {
                    pickerRequested = true
                    imeManager?.showInputMethodPicker()
                }
            }, 300)
        }
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)

        if (hasFocus) {
            if (activityHadFocus && pickerWasShown) {
                pickerWasShown = false
                pickerRequested = false
                onInputMethodPicked()
            }

            activityHadFocus = true
            return
        }

        if (activityHadFocus && pickerRequested) {
            pickerWasShown = true
        }
    }

    private fun onInputMethodPicked() {
        val currentIME = imeManager
            ?.currentInputMethodInfo
            ?.loadLabel(packageManager)
            ?.toString()
            ?: "Unknown"

        Toast.makeText(this, "Selected IME is $currentIME", Toast.LENGTH_SHORT).show()
        finish()
    }

    override fun onDestroy() {
        imeManager = null
        super.onDestroy()
    }
}
