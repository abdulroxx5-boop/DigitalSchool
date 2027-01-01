package com.digitalschool.app

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.ProcessLifecycleOwner
import com.digitalschool.app.data.AppStore
import com.digitalschool.app.ui.DsApp
import com.digitalschool.app.ui.theme.DsTheme

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        AppStore.init(applicationContext)
        // Track screen time: app foreground/background drives child session start/stop.
        ProcessLifecycleOwner.get().lifecycle.addObserver(object : LifecycleEventObserver {
            override fun onStateChanged(source: androidx.lifecycle.LifecycleOwner, event: androidx.lifecycle.Lifecycle.Event) {
                when (event) {
                    androidx.lifecycle.Lifecycle.Event.ON_RESUME -> AppStore.resumeSession()
                    androidx.lifecycle.Lifecycle.Event.ON_PAUSE -> AppStore.pauseSession()
                    else -> {}
                }
            }
        })
        setContent {
            DsTheme {
                DsApp()
            }
        }
    }
}
