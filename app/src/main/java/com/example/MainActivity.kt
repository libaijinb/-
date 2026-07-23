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

  private fun enableHighRefreshRate() {
    try {
      @Suppress("DEPRECATION")
      val display = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
        this.display ?: window.windowManager.defaultDisplay
      } else {
        window.windowManager.defaultDisplay
      }
      val modes = display?.supportedModes
      val maxMode = modes?.maxByOrNull { it.refreshRate }
      if (maxMode != null) {
        val params = window.attributes
        params.preferredDisplayModeId = maxMode.modeId
        window.attributes = params
      }
    } catch (e: Exception) {
      e.printStackTrace()
    }
  }
}
