package com.kyansoftco.instore.ordering.core.ui.util

import androidx.compose.ui.tooling.preview.Devices
import androidx.compose.ui.tooling.preview.Preview

/**
 * Multi preview annotation that represents various device sizes. Add this annotation to a composable
 * to render various devices.
 */
@Preview(name = "pos_pda_compact", device = "spec:width=320dp,height=480dp,dpi=160", showBackground = true)
@Preview(name = "storefront_pos_landscape", widthDp = 800, heightDp = 480, showBackground = true)
@Preview(name = "phone", device = Devices.PHONE, showBackground = true)
@Preview(name = "phone_in_landscape", widthDp = 891, heightDp = 411, showBackground = true)
// @Preview(name = "foldable", device = Devices.FOLDABLE, showBackground = true)
@Preview(name = "tablet", device = Devices.TABLET, showBackground = true)
@Preview(name = "desktop", device = Devices.DESKTOP, showBackground = true)
annotation class DevicePreviews
