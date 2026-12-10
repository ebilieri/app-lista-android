package com.listaapp.ui.components

import androidx.compose.foundation.gestures.scrollBy
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.hapticfeedback.HapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.unit.dp

class ReorderableDragState<T>(
    private val listState: LazyListState,
    private val keySelector: (T) -> Long,
    private val hapticFeedback: HapticFeedback,
    private val itemsProvider: () -> List<T>,
    private val onCommit: (List<T>) -> Unit
) {
    var draggingItemId by mutableStateOf<Long?>(null)
        private set

    var draggingItemOffsetY by mutableFloatStateOf(0f)
        private set

    var draggingItems by mutableStateOf<List<T>?>(null)
        private set

    private var initialKeys: List<Long> = emptyList()

    fun onDragStart(itemId: Long) {
        val source = itemsProvider()
        if (source.size < 2) return
        if (source.none { keySelector(it) == itemId }) return
        draggingItems = source
        draggingItemId = itemId
        draggingItemOffsetY = 0f
        initialKeys = source.map(keySelector)
        hapticFeedback.performHapticFeedback(HapticFeedbackType.LongPress)
    }

    fun onDrag(deltaY: Float) {
        if (draggingItemId == null) return
        draggingItemOffsetY += deltaY
        checkForSwap()
    }

    fun onDragEnd() {
        val currentId = draggingItemId ?: return
        val finalItems = draggingItems ?: return
        val changed = finalItems.map(keySelector) != initialKeys
        draggingItemId = null
        draggingItemOffsetY = 0f
        draggingItems = null
        initialKeys = emptyList()
        if (changed && finalItems.any { keySelector(it) == currentId }) {
            onCommit(finalItems)
        }
    }

    fun onDragCancel() {
        draggingItemId = null
        draggingItemOffsetY = 0f
        draggingItems = null
        initialKeys = emptyList()
    }

    fun computeOverscroll(thresholdPx: Float, maxSpeedPx: Float): Float {
        val draggedId = draggingItemId ?: return 0f
        val activeItems = draggingItems ?: return 0f
        val currentIndex = activeItems.indexOfFirst { keySelector(it) == draggedId }
        if (currentIndex == -1) return 0f

        val layoutInfo = listState.layoutInfo
        val itemInfo = layoutInfo.visibleItemsInfo.firstOrNull { it.key == draggedId } ?: return 0f

        val topEdge = itemInfo.offset + draggingItemOffsetY
        val bottomEdge = topEdge + itemInfo.size
        val viewportStart = layoutInfo.viewportStartOffset.toFloat()
        val viewportEnd = layoutInfo.viewportEndOffset.toFloat()

        return when {
            topEdge < viewportStart + thresholdPx && currentIndex > 0 -> {
                val factor = ((viewportStart + thresholdPx - topEdge) / thresholdPx).coerceIn(0f, 1f)
                -maxSpeedPx * factor
            }
            bottomEdge > viewportEnd - thresholdPx && currentIndex < activeItems.lastIndex -> {
                val factor = ((bottomEdge - (viewportEnd - thresholdPx)) / thresholdPx).coerceIn(0f, 1f)
                maxSpeedPx * factor
            }
            else -> 0f
        }
    }

    fun onScrollConsumed(consumed: Float) {
        if (draggingItemId == null) return
        draggingItemOffsetY += consumed
        checkForSwap()
    }

    private fun checkForSwap() {
        val draggedId = draggingItemId ?: return
        val activeItems = draggingItems ?: return
        val currentIndex = activeItems.indexOfFirst { keySelector(it) == draggedId }
        if (currentIndex == -1) return

        val visibleItems = listState.layoutInfo.visibleItemsInfo
        val itemInfo = visibleItems.firstOrNull { it.key == draggedId } ?: return
        val draggedCenter = itemInfo.offset + draggingItemOffsetY + itemInfo.size / 2f

        if (draggingItemOffsetY > 0f && currentIndex < activeItems.lastIndex) {
            val nextId = keySelector(activeItems[currentIndex + 1])
            val nextInfo = visibleItems.firstOrNull { it.key == nextId }
            if (nextInfo != null &&
                nextInfo.offset > itemInfo.offset &&
                draggedCenter > nextInfo.offset + nextInfo.size / 2f
            ) {
                val mutable = activeItems.toMutableList()
                val moved = mutable.removeAt(currentIndex)
                mutable.add(currentIndex + 1, moved)
                draggingItems = mutable
                val delta = (nextInfo.offset + nextInfo.size) - (itemInfo.offset + itemInfo.size)
                draggingItemOffsetY -= delta
                hapticFeedback.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            }
        } else if (draggingItemOffsetY < 0f && currentIndex > 0) {
            val prevId = keySelector(activeItems[currentIndex - 1])
            val prevInfo = visibleItems.firstOrNull { it.key == prevId }
            if (prevInfo != null &&
                prevInfo.offset < itemInfo.offset &&
                draggedCenter < prevInfo.offset + prevInfo.size / 2f
            ) {
                val mutable = activeItems.toMutableList()
                val moved = mutable.removeAt(currentIndex)
                mutable.add(currentIndex - 1, moved)
                draggingItems = mutable
                val delta = itemInfo.offset - prevInfo.offset
                draggingItemOffsetY += delta
                hapticFeedback.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            }
        }
    }
}

@Composable
fun <T> rememberReorderableDragState(
    items: List<T>,
    listState: LazyListState,
    keySelector: (T) -> Long,
    onCommit: (List<T>) -> Unit
): ReorderableDragState<T> {
    val haptic = LocalHapticFeedback.current
    val currentItems by rememberUpdatedState(items)
    val currentOnCommit by rememberUpdatedState(onCommit)
    val dragState = remember(listState, haptic) {
        ReorderableDragState(
            listState = listState,
            keySelector = keySelector,
            hapticFeedback = haptic,
            itemsProvider = { currentItems },
            onCommit = { currentOnCommit(it) }
        )
    }

    val density = LocalDensity.current
    LaunchedEffect(dragState.draggingItemId) {
        if (dragState.draggingItemId == null) return@LaunchedEffect
        val thresholdPx = with(density) { 72.dp.toPx() }
        val maxSpeedPx = with(density) { 14.dp.toPx() }
        while (dragState.draggingItemId != null) {
            val scroll = dragState.computeOverscroll(thresholdPx, maxSpeedPx)
            if (scroll != 0f) {
                val consumed = listState.scrollBy(scroll)
                if (consumed != 0f) {
                    dragState.onScrollConsumed(consumed)
                }
            }
            withFrameNanos { }
        }
    }

    return dragState
}
