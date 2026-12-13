package com.alad.app.core.service

import android.content.Intent
import android.os.Build
import android.service.quicksettings.Tile
import android.service.quicksettings.TileService
import com.alad.app.TransparentCaptureActivity
import com.alad.app.data.repository.DubbingSessionRepository

class AladQuickTileService : TileService() {

    override fun onStartListening() {
        super.onStartListening()
        syncTileState()
    }

    override fun onClick() {
        super.onClick()
        val isRunning = DubbingSessionRepository.isDubbingRunning.value
        if (isRunning) {
            val stopIntent = Intent(this, AudioDubbingForegroundService::class.java).apply {
                action = AudioDubbingForegroundService.ACTION_STOP
            }
            startService(stopIntent)
        } else {
            val startIntent = Intent(this, TransparentCaptureActivity::class.java).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
                val pending = android.app.PendingIntent.getActivity(
                    this,
                    0,
                    startIntent,
                    android.app.PendingIntent.FLAG_IMMUTABLE or android.app.PendingIntent.FLAG_UPDATE_CURRENT
                )
                startActivityAndCollapse(pending)
            } else {
                @Suppress("DEPRECATION")
                startActivityAndCollapse(startIntent)
            }
        }
        syncTileState()
    }

    private fun syncTileState() {
        val tile = qsTile ?: return
        val running = DubbingSessionRepository.isDubbingRunning.value
        tile.state = if (running) Tile.STATE_ACTIVE else Tile.STATE_INACTIVE
        tile.label = "مترجم"
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            tile.subtitle = if (running) "نشط" else "متوقف"
        }
        tile.updateTile()
    }
}
