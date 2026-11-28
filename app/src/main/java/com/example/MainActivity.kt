package com.example

import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import com.example.ui.LifeOSApp
import com.example.ui.LifeOSViewModel
import com.example.ui.theme.MyApplicationTheme

class MainActivity : ComponentActivity() {
  
  private val viewModel: LifeOSViewModel by viewModels()

  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableHighRefreshRate()
    enableEdgeToEdge()
    setContent {
      MyApplicationTheme(darkTheme = false, dynamicColor = false) {
        Surface(
          modifier = Modifier.fillMaxSize(),
          color = MaterialTheme.colorScheme.background
        ) {
          LifeOSApp(viewModel)
        }
      }
    }
  }

  override fun onResume() {
    super.onResume()
    enableHighRefreshRate()
  }

  override fun onWindowFocusChanged(hasFocus: Boolean) {
    super.onWindowFocusChanged(hasFocus)
    if (hasFocus) {
      enableHighRefreshRate()
    }
  }

  private fun enableHighRefreshRate() {
    try {
      @Suppress("DEPRECATION")
      val activeDisplay = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
        this.display ?: window.windowManager.defaultDisplay
      } else {
        window.windowManager.defaultDisplay
      } ?: return
      val currentMode = activeDisplay.mode
      val modes = activeDisplay.supportedModes
      val sameResolutionModes = modes.filter {
        it.physicalWidth == currentMode.physicalWidth && it.physicalHeight == currentMode.physicalHeight
      }
      val maxMode = (sameResolutionModes.ifEmpty { modes.toList() }).maxByOrNull { it.refreshRate }
      if (maxMode != null) {
        val params = window.attributes
        if (params.preferredDisplayModeId != maxMode.modeId || params.preferredRefreshRate != maxMode.refreshRate) {
          params.preferredDisplayModeId = maxMode.modeId
          params.preferredRefreshRate = maxMode.refreshRate
          window.attributes = params
        }
      }
      if (Build.VERSION.SDK_INT >= 35) {
        runCatching {
          window.isFrameRatePowerSavingsBalanced = false
        }
      }
    } catch (e: Exception) {
      e.printStackTrace()
    }
  }
}
