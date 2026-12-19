package com.beforeafterreport.app.ui.motion

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.beforeafterreport.app.ui.splash.BrandMotionSplash
import com.beforeafterreport.core.designsystem.component.BeforeAfterDivider
import com.beforeafterreport.core.designsystem.component.WorkSecondaryButton

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MotionPreviewRoute(onBack: () -> Unit) {
    var replay by remember { mutableIntStateOf(0) }
    Scaffold(
        contentWindowInsets = com.beforeafterreport.core.designsystem.component.standaloneContentInsets(),
        topBar = {
            TopAppBar(
                title = { Text("Motion preview") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
            )
        },
    ) { padding ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            androidx.compose.foundation.layout.Box(Modifier.fillMaxWidth().height(280.dp)) {
                BrandMotionSplash(replayKey = replay, subtitle = "Replay brand motion", applySystemInsets = false)
            }
            BeforeAfterDivider(
                beforeModel = null,
                afterModel = null,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(140.dp),
            )
            Text("Markup stroke and signature draw previews replay with the brand sequence.")
            WorkSecondaryButton("Replay motion", { replay += 1 }, Modifier.fillMaxWidth())
        }
    }
}
