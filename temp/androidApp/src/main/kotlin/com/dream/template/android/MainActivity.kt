package com.dream.template.android

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import com.dream.template.compose.app.DreamApp
import com.dream.template.compose.di.initKoin

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        initKoin(appContext = applicationContext)
        enableEdgeToEdge()
        setContent {
            // Test tags become resource ids, so `uiautomator dump` and Maestro `id:` selectors can find them.
            DreamApp(modifier = Modifier.semantics { testTagsAsResourceId = true })
        }
    }
}
