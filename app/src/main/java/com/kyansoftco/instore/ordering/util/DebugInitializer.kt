package com.kyansoftco.instore.ordering.util

import com.pluto.Pluto
import com.pluto.plugins.exceptions.PlutoExceptionsPlugin
import com.pluto.plugins.network.PlutoNetworkPlugin
import com.pluto.plugins.rooms.db.PlutoRoomsDatabasePlugin
import com.kyansoftco.instore.ordering.TijaniApplication

object DebugInitializer {
    fun init(application: TijaniApplication) {
        Pluto.Installer(application)
            .addPlugin(PlutoNetworkPlugin())
            .addPlugin(PlutoRoomsDatabasePlugin())
            .addPlugin(PlutoExceptionsPlugin())
            .install()
    }
}
