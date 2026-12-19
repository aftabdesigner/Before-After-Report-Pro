package com.beforeafterreport.feature.annotate

import com.beforeafterreport.feature.annotate.model.AnnotationHistory
import com.beforeafterreport.feature.annotate.model.AnnotationShape
import com.beforeafterreport.feature.annotate.model.AnnotationType
import com.beforeafterreport.feature.annotate.model.NormPoint
import com.google.common.truth.Truth.assertThat
import org.junit.Test

class AnnotationHistoryTest {
    private fun shape(x: Float) = AnnotationShape(AnnotationType.ARROW, listOf(NormPoint(x, 0.1f), NormPoint(0.8f, 0.8f)))

    @Test
    fun undoRedo_restoresPreviousStacks() {
        val history = AnnotationHistory()
        history.push(listOf(shape(0.1f)))
        history.push(listOf(shape(0.1f), shape(0.2f)))
        assertThat(history.undo()).hasSize(1)
        assertThat(history.redo()).hasSize(2)
        history.undo()
        history.push(listOf(shape(0.3f)))
        assertThat(history.canRedo()).isFalse()
        assertThat(history.current).hasSize(1)
    }
}
