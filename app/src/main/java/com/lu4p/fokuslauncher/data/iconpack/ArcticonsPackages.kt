package com.lu4p.fokuslauncher.data.iconpack

import android.content.pm.PackageManager

/**
 * Known monochrome line-icon packs whose glyphs expect launcher tinting.
 * Render-hint only: this list decides tinting, nothing else. Every pack -
 * listed or not - is discovered, selectable, and rendered identically.
 */
object ArcticonsPackages {
    const val NORMAL = "com.donnnno.arcticons"
    const val BLACK = "com.donnnno.arcticons.light"
    const val YOU = "com.donnnno.arcticons.you"
    const val YOU_PLAY = "com.donnnno.arcticons.you.play"
    const val DAY_NIGHT = "com.donnnno.arcticons.daynight"

    /**
     * Variants whose drawables are plain vector glyphs (no background layer),
     * safe to tint with the launcher color. Adaptive-background variants such
     * as the Material You packs wrap every glyph in an adaptive icon with a
     * filled accent background and render untinted.
     */
    val MONOCHROME_VARIANTS: Set<String> = setOf(NORMAL, BLACK, DAY_NIGHT)

    fun isMonochromeVariant(packageName: String): Boolean = packageName in MONOCHROME_VARIANTS

    fun isPackageInstalled(packageManager: PackageManager, packageName: String): Boolean {
        return try {
            packageManager.getPackageInfo(packageName, 0)
            true
        } catch (_: PackageManager.NameNotFoundException) {
            false
        }
    }
}
