package com.kyansoftco.instore.ordering.core.designsystem.modifier

import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput

/**
 * Reports any pointer press anywhere within this composable's bounds, without
 * consuming the event — normal click/drag handling on children keeps working
 * exactly as before. Meant for screen-level "any touch counts as activity"
 * listeners, e.g. resetting a kiosk idle timeout.
 *
 * Uses [PointerEventPass.Initial] so it sees presses before any child gets a
 * chance to consume them, which matters for widgets (like scroll containers)
 * that do consume pointer events.
 *
 * @param onInteraction Called on every pointer-down. Keep this cheap/idempotent —
 * it can fire repeatedly during a drag as new pointers go down.
 */
fun Modifier.detectAnyPointerPress(onInteraction: () -> Unit): Modifier =
    pointerInput(onInteraction) {
        awaitPointerEventScope {
            while (true) {
                val event = awaitPointerEvent(PointerEventPass.Initial)
                if (event.changes.any { it.pressed }) {
                    onInteraction()
                }
            }
        }
    }
