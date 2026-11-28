package com.kyansoftco.instore.ordering.core.ui.permissions

data class PermissionGroup(
    val required: List<String>,
    val optional: List<String> = emptyList(),
) {
    val allPermissions: List<String> get() = required + optional
}
