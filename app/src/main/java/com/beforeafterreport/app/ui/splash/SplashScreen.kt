package com.beforeafterreport.app.ui.splash

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.beforeafterreport.core.designsystem.theme.BeforeAfterTheme

@Composable
fun SplashScreen() {
    BrandMotionSplash()
}

@Preview
@Composable
private fun SplashPreview() {
    BeforeAfterTheme { SplashScreen() }
}
