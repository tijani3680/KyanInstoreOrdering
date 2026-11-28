package com.kyansoftco.instore.ordering.core.navigation

/**
 * Marker for destinations that are presented as overlays (such as a Dialog or
 * ModalBottomSheet) on top of the underlying screen (typically entries with
 * `metadata = DialogSceneStrategy.dialog()`).
 *
 * These destinations should not be treated as a "primary screen" change. For
 * example, when deciding whether to show the TopAppBar or BottomBar, they should
 * be skipped so the decision is based on the actual underlying screen instead.
 */
interface OverlayNavKey
