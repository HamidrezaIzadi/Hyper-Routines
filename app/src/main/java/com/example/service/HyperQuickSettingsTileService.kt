package com.example.service

import android.os.Build
import android.service.quicksettings.Tile
import android.service.quicksettings.TileService
import androidx.annotation.RequiresApi
import com.example.R
import com.example.data.HyperRoutinesDatabase
import com.example.data.VariableEntity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

@RequiresApi(Build.VERSION_CODES.N)
class HyperQuickSettingsTileService : TileService() {

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onStartListening() {
        super.onStartListening()
        syncTileState()
    }

    override fun onClick() {
        super.onClick()
        serviceScope.launch {
            val db = HyperRoutinesDatabase.getInstance(applicationContext)
            val current = db.variableDao().getVariable("automation_engine_active")?.value != "false"
            val next = !current
            db.variableDao().setVariable(VariableEntity("automation_engine_active", next.toString()))
            updateTileUi(next)
            HyperRoutineWidgetProvider.refreshAllWidgets(applicationContext)
        }
    }

    private fun syncTileState() {
        serviceScope.launch {
            val db = HyperRoutinesDatabase.getInstance(applicationContext)
            val active = db.variableDao().getVariable("automation_engine_active")?.value != "false"
            updateTileUi(active)
        }
    }

    private fun updateTileUi(active: Boolean) {
        val tile = qsTile ?: return
        tile.state = if (active) Tile.STATE_ACTIVE else Tile.STATE_INACTIVE
        tile.label = getString(R.string.tile_label)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            tile.subtitle = if (active) {
                getString(R.string.tile_subtitle_active)
            } else {
                getString(R.string.tile_subtitle_paused)
            }
        }
        tile.updateTile()
    }
}
