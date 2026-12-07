package com.arpanz.realwifitile

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.net.wifi.WifiManager
import android.os.Build
import android.service.quicksettings.Tile
import android.service.quicksettings.TileService

class WifiTileService : TileService() {

    private val wifiManager: WifiManager by lazy {
        applicationContext.getSystemService(Context.WIFI_SERVICE) as WifiManager
    }

    private var isReceiverRegistered = false

    private val wifiStateReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            if (intent?.action == WifiManager.WIFI_STATE_CHANGED_ACTION) {
                updateTileState()
            }
        }
    }

    override fun onStartListening() {
        super.onStartListening()
        if (!isReceiverRegistered) {
            val filter = IntentFilter(WifiManager.WIFI_STATE_CHANGED_ACTION)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                registerReceiver(wifiStateReceiver, filter, RECEIVER_NOT_EXPORTED)
            } else {
                @Suppress("UnspecifiedRegisterReceiverFlag")
                registerReceiver(wifiStateReceiver, filter)
            }
            isReceiverRegistered = true
        }
        updateTileState()
    }

    override fun onStopListening() {
        super.onStopListening()
        if (isReceiverRegistered) {
            unregisterReceiver(wifiStateReceiver)
            isReceiverRegistered = false
        }
    }

    override fun onClick() {
        super.onClick()
        val state = wifiManager.wifiState
        if (state == WifiManager.WIFI_STATE_ENABLING || state == WifiManager.WIFI_STATE_DISABLING) {
            return
        }

        val shouldEnable = state != WifiManager.WIFI_STATE_ENABLED
        @Suppress("DEPRECATION")
        wifiManager.setWifiEnabled(shouldEnable)
        updateTileState()
    }

    private fun updateTileState() {
        val tile = qsTile ?: return
        when (wifiManager.wifiState) {
            WifiManager.WIFI_STATE_ENABLED -> {
                tile.state = Tile.STATE_ACTIVE
                setSubtitle(tile, "On")
            }
            WifiManager.WIFI_STATE_ENABLING -> {
                tile.state = Tile.STATE_ACTIVE
                setSubtitle(tile, "Turning on...")
            }
            WifiManager.WIFI_STATE_DISABLING -> {
                tile.state = Tile.STATE_INACTIVE
                setSubtitle(tile, "Turning off...")
            }
            else -> {
                tile.state = Tile.STATE_INACTIVE
                setSubtitle(tile, "Off")
            }
        }
        tile.updateTile()
    }

    private fun setSubtitle(tile: Tile, text: String) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            tile.subtitle = text
        }
    }
}