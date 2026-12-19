package com.beforeafterreport.app.ui.splash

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

@Composable
fun SplashScreen() {
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text("Before & After Report Pro", style = MaterialTheme.typography.headlineMedium)
        CircularProgressIndicator()
    }
}

@Preview
@Composable
private fun SplashPreview() {
    BeforeAfterTheme { SplashScreen() }
}
