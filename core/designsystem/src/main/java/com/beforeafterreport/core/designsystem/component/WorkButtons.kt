package com.beforeafterreport.core.designsystem.component

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import com.beforeafterreport.core.designsystem.theme.DeepBrand
import com.beforeafterreport.core.designsystem.theme.ElectricLime
import com.beforeafterreport.core.designsystem.theme.WorkDimens
import com.beforeafterreport.core.designsystem.theme.workColors

@Composable
fun WorkPrimaryButton(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    val colors = workColors()
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = WorkDimens.PrimaryCta)
            .defaultMinSize(minHeight = WorkDimens.PrimaryCta),
        shape = RoundedCornerShape(14.dpSafe()),
        colors = ButtonDefaults.buttonColors(
            containerColor = if (colors.isDark) ElectricLime else DeepBrand,
            contentColor = if (colors.isDark) DeepBrand else Color.White,
        ),
        contentPadding = PaddingValues(horizontal = 18.dpSafe(), vertical = 12.dpSafe()),
    ) {
        Text(label)
    }
}

@Composable
fun WorkSecondaryButton(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    OutlinedButton(
        onClick = onClick,
        modifier = modifier
            .heightIn(min = WorkDimens.MinTouch)
            .defaultMinSize(minHeight = WorkDimens.MinTouch),
        shape = RoundedCornerShape(14.dpSafe()),
    ) {
        Text(label)
    }
}

private fun Int.dpSafe() = androidx.compose.ui.unit.Dp(this.toFloat())
