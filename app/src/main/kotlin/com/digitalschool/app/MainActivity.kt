package com.digitalschool.app

import android.content.pm.ActivityInfo
import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import com.digitalschool.app.data.AppStore
import com.digitalschool.app.ui.DsApp
import com.digitalschool.app.ui.theme.DsTheme

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Phase P0: the whole app is a landscape experience; the manifest already locks it, and
        // this keeps the same promise if the activity is ever started programmatically.
        requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
        enableEdgeToEdge()
        AppStore.init(applicationContext)
        setContent {
            DsTheme {
                DsApp()
            }
        }
    }

    override fun onResume() {
        super.onResume()
        AppStore.resumeSession()
    }

    override fun onPause() {
        super.onPause()
        // Nothing may keep playing (or hold audio focus) while the app is in the background.
        com.digitalschool.app.audio.NarrationPlayer.stopAll()
        AppStore.pauseSession()
    }
}
