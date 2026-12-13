package com.lu4p.fokuslauncher.data.model

import com.lu4p.fokuslauncher.R

/**
 * Shape applied to rendered app icons (drawer, home, pickers).
 *
 * - [AS_SHIPPED]: keep each icon's own shape as the pack draws it (square packs
 *   like Arcticons Material You stay square).
 * - [CIRCLE]: clip the icon to a full circle.
 * - [SQUIRCLE]: clip the icon to a rounded square matching the system squircle look.
 */
enum class IconShape(val storageName: String, val labelRes: Int) {
    AS_SHIPPED("as_shipped", R.string.settings_icon_shape_as_shipped),
    CIRCLE("circle", R.string.settings_icon_shape_circle),
    SQUIRCLE("squircle", R.string.settings_icon_shape_squircle);

    companion object {
        val DEFAULT = AS_SHIPPED

        /** Parses a stored preference value; unknown values fall back to [DEFAULT]. */
        fun fromStorage(raw: String?): IconShape =
            entries.firstOrNull { it.storageName == raw?.trim()?.lowercase() } ?: DEFAULT
    }
}
