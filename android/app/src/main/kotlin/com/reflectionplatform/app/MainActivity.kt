package com.reflectionplatform.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.reflectionplatform.app.navigation.ReflectionNavHost
import com.reflectionplatform.app.ui.theme.ReflectionPlatformTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            ReflectionPlatformTheme {
                ReflectionNavHost()
            }
        }
    }
}
