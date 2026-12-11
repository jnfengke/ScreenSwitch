package com.foldscreen.toggle

import android.os.Handler
import android.os.Looper
import android.service.quicksettings.Tile
import android.service.quicksettings.TileService
import android.util.Log
import android.widget.Toast
import kotlin.concurrent.thread

/** Quick Settings tile: tap to swap between the inner and outer screen. */
class ScreenTileService : TileService() {
    private val main = Handler(Looper.getMainLooper())

    override fun onStartListening() {
        super.onStartListening()
        thread {
            val outer = runCatching { DeviceStates.isOuterScreen() }.getOrNull()
            main.post { show(outer) }
        }
    }

    override fun onClick() {
        super.onClick()
        qsTile?.let {
            it.state = Tile.STATE_UNAVAILABLE
            it.updateTile()
        }
        thread {
            val outer = try {
                DeviceStates.toggle()
            } catch (e: Exception) {
                Log.e(TAG, "Switch failed", e)
                main.post {
                    Toast.makeText(this, getString(R.string.switch_failed, e.message), Toast.LENGTH_LONG).show()
                }
                runCatching { DeviceStates.isOuterScreen() }.getOrNull()
            }
            main.post { show(outer) }
        }
    }

    // Tile is highlighted while the outer screen is on; null = state unknown
    private fun show(outer: Boolean?) {
        val tile = qsTile ?: return
        tile.label = getString(R.string.tile_label)
        when (outer) {
            null -> {
                tile.state = Tile.STATE_INACTIVE
                tile.subtitle = null
            }
            true -> {
                tile.state = Tile.STATE_ACTIVE
                tile.subtitle = getString(R.string.tile_outer)
            }
            false -> {
                tile.state = Tile.STATE_INACTIVE
                tile.subtitle = getString(R.string.tile_inner)
            }
        }
        tile.updateTile()
    }

    private companion object {
        const val TAG = "ScreenSwitch"
    }
}
