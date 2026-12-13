package com.lu4p.fokuslauncher.ui.theme

import androidx.compose.runtime.compositionLocalOf
import com.lu4p.fokuslauncher.data.model.IconShape

/**
 * Shape applied to rendered app icons (drawer, home, pickers).
 * [LauncherIcon] clips the final icon bitmap when this is not [IconShape.AS_SHIPPED].
 * Provided by [FokusLauncherTheme] from the persisted icon shape preference.
 */
val LocalIconShape = compositionLocalOf { IconShape.DEFAULT }
