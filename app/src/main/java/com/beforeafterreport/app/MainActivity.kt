package com.beforeafterreport.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import com.beforeafterreport.app.navigation.AppNavHost
import com.beforeafterreport.core.common.ui.touchEventGuard
import com.beforeafterreport.core.designsystem.theme.BeforeAfterTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            BeforeAfterTheme {
                Surface(modifier = Modifier.fillMaxSize().touchEventGuard()) {
                    AppNavHost()
                }
            }
        }
    }
}
