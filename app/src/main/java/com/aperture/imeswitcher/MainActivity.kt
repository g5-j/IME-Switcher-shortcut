package com.aperture.imeswitcher

import android.content.ComponentName
import android.graphics.drawable.Icon
import android.os.Build
import android.os.Bundle
import android.service.quicksettings.TileService
import android.widget.Toast
import androidx.activity.ComponentActivity

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            TileService.requestAddTileService(
                this,
                ComponentName(this, IMESwitchTileService::class.java),
                getString(R.string.tile_ime_switch),
                Icon.createWithResource(this, R.drawable.ic_qs_ime),
                mainExecutor
            ) { result ->
                val message = when (result) {
                    TileService.TILE_ADD_REQUEST_RESULT_TILE_ADDED ->
                        getString(R.string.tile_added)
                    TileService.TILE_ADD_REQUEST_RESULT_TILE_ALREADY_ADDED ->
                        getString(R.string.tile_already_added)
                    else -> getString(R.string.tile_add_manual)
                }
                Toast.makeText(this, message, Toast.LENGTH_LONG).show()
                finish()
            }
        } else {
            Toast.makeText(this, R.string.tile_add_manual, Toast.LENGTH_LONG).show()
            finish()
        }
    }
}
