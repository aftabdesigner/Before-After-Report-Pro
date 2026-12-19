package com.beforeafterreport.feature.annotate.model

class AnnotationHistory(
    initial: List<AnnotationShape> = emptyList(),
) {
    private val undoStack = mutableListOf<List<AnnotationShape>>()
    private val redoStack = mutableListOf<List<AnnotationShape>>()
    var current: List<AnnotationShape> = initial
        private set

    fun push(next: List<AnnotationShape>) {
        undoStack += current
        current = next
        redoStack.clear()
    }

    fun undo(): List<AnnotationShape> {
        if (undoStack.isEmpty()) return current
        redoStack += current
        current = undoStack.removeAt(undoStack.lastIndex)
        return current
    }

    fun redo(): List<AnnotationShape> {
        if (redoStack.isEmpty()) return current
        undoStack += current
        current = redoStack.removeAt(redoStack.lastIndex)
        return current
    }

    fun canUndo(): Boolean = undoStack.isNotEmpty()
    fun canRedo(): Boolean = redoStack.isNotEmpty()
}
