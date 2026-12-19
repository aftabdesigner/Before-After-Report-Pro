package com.beforeafterreport.core.designsystem.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.beforeafterreport.core.designsystem.R
import com.beforeafterreport.core.designsystem.theme.DeepBrand
import com.beforeafterreport.core.designsystem.theme.ElectricLime
import com.beforeafterreport.core.designsystem.theme.KickerStyle
import com.beforeafterreport.core.designsystem.theme.WorkDimens

@Composable
fun FlowProgressBanner(
    stateLabel: String,
    progress: Float,
    samplePrefix: Boolean,
    modifier: Modifier = Modifier,
) {
    val sample = stringResource(R.string.sample_job)
    val label = if (samplePrefix) "$sample · $stateLabel" else stateLabel
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(WorkDimens.CardRadius))
            .background(DeepBrand)
            .padding(16.dp),
    ) {
        Text(label, color = Color.White, style = KickerStyle)
        Spacer(Modifier.height(10.dp))
        LinearProgressIndicator(
            progress = { progress.coerceIn(0f, 1f) },
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(50)),
            color = ElectricLime,
            trackColor = Color(0xFF1C4A46),
        )
    }
}
