package com.beforeafterreport.core.designsystem.component

import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.semantics.Role
import com.beforeafterreport.core.common.ui.ClickGuard

fun Modifier.safeClickable(
    enabled: Boolean = true,
    intervalMs: Long = ClickGuard.DEFAULT_INTERVAL_MS,
    role: Role? = Role.Button,
    onClick: () -> Unit,
): Modifier = composed {
    val guard = remember { ClickGuard(intervalMs = intervalMs) }
    val interaction = remember { MutableInteractionSource() }
    clickable(
        enabled = enabled,
        role = role,
        interactionSource = interaction,
        indication = null,
        onClick = {
            if (guard.tryAcquire()) onClick()
        },
    )
}
