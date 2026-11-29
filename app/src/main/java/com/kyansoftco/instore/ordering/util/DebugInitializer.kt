package com.kyansoftco.instore.ordering.util

import com.kyansoftco.instore.ordering.KyanApplication
import com.pluto.Pluto
import com.pluto.plugins.exceptions.PlutoExceptionsPlugin
import com.pluto.plugins.network.PlutoNetworkPlugin
import com.pluto.plugins.rooms.db.PlutoRoomsDatabasePlugin

object DebugInitializer {
    fun init(application: KyanApplication) {
        Pluto.Installer(application)
            .addPlugin(PlutoNetworkPlugin())
            .addPlugin(PlutoRoomsDatabasePlugin())
            .addPlugin(PlutoExceptionsPlugin())
            .install()
    }
}
