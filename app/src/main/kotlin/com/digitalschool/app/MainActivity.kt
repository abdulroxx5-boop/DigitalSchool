package com.digitalschool.app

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
        AppStore.pauseSession()
    }
}
