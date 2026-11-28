package com.kyansoftco.instore.ordering.core.navigation

/**
 * Marker for destinations that are always presented full screen, outside the tab
 * world (no bottom bar), regardless of who navigates to them.
 *
 * [Navigator.navigate] pushes these onto the root stack automatically, so callers
 * don't need to pass `isFullScreen = true`.
 */
interface FullScreenNavKey
