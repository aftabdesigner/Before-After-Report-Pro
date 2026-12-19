package com.beforeafterreport.core.designsystem.component

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.runtime.Composable

/**
 * Content insets for a standalone screen whose [androidx.compose.material3.TopAppBar]
 * already consumes the status bar. Prevents a second top inset under the title.
 */
@Composable
fun standaloneContentInsets(): WindowInsets =
    WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal + WindowInsetsSides.Bottom)
