package com.beforeafterreport.core.common.ui

import android.view.MotionEvent
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInteropFilter

/**
 * Drops multi-touch / extra pointer events that can trigger accidental double
 * navigation on outdoor job-site devices with wet or gloved input.
 */
object TouchEventGuard {
    fun shouldConsume(event: MotionEvent): Boolean {
        return event.pointerCount > 1 && event.actionMasked != MotionEvent.ACTION_UP
    }
}

@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun Modifier.touchEventGuard(): Modifier {
    val guard = remember { TouchEventGuard }
    return pointerInteropFilter { event ->
        guard.shouldConsume(event)
    }
}
