package com.foldscreen.toggle

import android.app.Activity
import android.app.StatusBarManager
import android.content.ComponentName
import android.graphics.drawable.Icon
import android.os.Bundle
import android.widget.Toast

/**
 * Has no screen of its own. Tapping the app icon shows the system's
 * "Add tile to Quick Settings?" prompt, then the activity closes.
 */
class AddTileActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        getSystemService(StatusBarManager::class.java).requestAddTileService(
            ComponentName(this, ScreenTileService::class.java),
            getString(R.string.tile_label),
            Icon.createWithResource(this, R.drawable.ic_screen_switch),
            mainExecutor,
        ) { result ->
            if (result == StatusBarManager.TILE_ADD_REQUEST_RESULT_TILE_ALREADY_ADDED) {
                Toast.makeText(this, R.string.tile_already_added, Toast.LENGTH_SHORT).show()
            }
            finish()
        }
    }
}
