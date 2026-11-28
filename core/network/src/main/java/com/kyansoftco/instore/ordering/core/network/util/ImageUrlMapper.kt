package com.kyansoftco.instore.ordering.core.network.util

import coil.map.Mapper
import coil.request.Options
import com.kyansoftco.instore.ordering.core.network.NetworkConfigHolder
import javax.inject.Inject

internal class ImageUrlMapper @Inject constructor(
    private val networkConfigHolder: NetworkConfigHolder,
) : Mapper<String, String> {

    override fun map(data: String, options: Options): String {
        if (data.isBlank() || data.startsWith("http://", ignoreCase = true) || data.startsWith("https://", ignoreCase = true)) {
            return data
        }

        val baseUrl = networkConfigHolder.baseUrl ?: return data

        val cleanPath = if (data.startsWith("/")) data.substring(1) else data

        return "$baseUrl$cleanPath"
    }
}
