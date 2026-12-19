package com.beforeafterreport.app.ui.splash

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.beforeafterreport.core.designsystem.theme.BeforeAfterTheme
import com.beforeafterreport.core.designsystem.theme.ElectricLime
import com.beforeafterreport.core.designsystem.theme.KickerStyle
import com.beforeafterreport.core.designsystem.theme.workColors

@Composable
fun SplashScreen() {
    val colors = workColors()
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.bg),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text("FIELD LOG", style = KickerStyle, color = colors.mut)
        Text("PDF Work Report", style = MaterialTheme.typography.headlineMedium, color = colors.ink)
        CircularProgressIndicator(color = ElectricLime)
    }
}

@Preview
@Composable
private fun SplashPreview() {
    BeforeAfterTheme { SplashScreen() }
}
