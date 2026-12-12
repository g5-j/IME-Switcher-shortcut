package com.aperture.imeswitcher

import android.app.PendingIntent
import android.content.ComponentName
import android.content.Intent
import android.graphics.drawable.Icon
import android.os.Build
import android.os.SystemClock
import android.os.VibrationEffect
import android.os.Vibrator
import android.service.quicksettings.Tile
import android.service.quicksettings.TileService
import android.view.HapticFeedbackConstants
import android.view.inputmethod.InputMethodManager

class IMESwitchTileService : TileService() {

    override fun onStartListening() {
        super.onStartListening()
        updateTileState()
    }

    override fun onClick() {
        super.onClick()

        val now = SystemClock.elapsedRealtime()
        if (now - lastClickTime < CLICK_DEBOUNCE_MS) return
        lastClickTime = now

        performTileHaptic()

        val intent = Intent(this, IMESwitchActivity::class.java).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
        }

        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
                val pendingIntent = PendingIntent.getActivity(
                    this,
                    0,
                    intent,
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )
                startActivityAndCollapse(pendingIntent)
            } else {
                startActivityAndCollapse(intent)
            }
        } catch (_: Exception) {
            updateTileState()
        }
    }

    private fun performTileHaptic() {
        try {
            val vibrator = getSystemService(Vibrator::class.java) ?: return
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                vibrator.vibrate(VibrationEffect.createOneShot(25L, 45))
            } else {
                @Suppress("DEPRECATION")
                vibrator.vibrate(25L)
            }
        } catch (_: Exception) {
        }
    }

    private fun updateTileState() {
        qsTile?.let { tile ->
            val currentName = getCurrentImeName()
            tile.state = Tile.STATE_INACTIVE
            tile.label = currentName?.let(::shortTileName)
                ?: getString(R.string.tile_ime_switch)
            tile.contentDescription = currentName
                ?: getString(R.string.tile_ime_switch_description)
            tile.icon = Icon.createWithResource(this, R.drawable.ic_qs_ime)
            tile.updateTile()
        }
    }

    private fun getCurrentImeName(): String? {
        return try {
            val manager = getSystemService(INPUT_METHOD_SERVICE) as InputMethodManager
            manager.currentInputMethodInfo
                ?.loadLabel(packageManager)
                ?.toString()
                ?.trim()
                ?.takeIf { it.isNotEmpty() }
        } catch (_: Exception) {
            null
        }
    }

    private fun shortTileName(name: String): String {
        return name.split(Regex("\\s+"))
            .filter { it.isNotBlank() }
            .take(MAX_LABEL_WORDS)
            .joinToString(" ")
    }

    companion object {
        private const val CLICK_DEBOUNCE_MS = 800L
        private const val MAX_LABEL_WORDS = 3
        @Volatile private var lastClickTime = 0L
    }
}
