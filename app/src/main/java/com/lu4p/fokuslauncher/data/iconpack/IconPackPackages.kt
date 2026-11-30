package com.lu4p.fokuslauncher.data.iconpack

import android.content.Intent
import android.content.pm.PackageManager

/**
 * Icon pack discovery.
 *
 * A package advertises itself as an icon pack by publishing an activity/service intent filter
 * for one of the community-standard actions. Delta, Arcticons, Whicons, and most other packs
 * ship one or both of these. FokusLauncher loads any discovered pack through its
 * `appfilter.xml`; nothing is hardcoded per pack.
 */
data class IconPackInfo(
        val packageName: String,
        val label: String,
)

object IconPackPackages {
    /**
     * Standard icon-pack discovery actions, as declared by packs themselves.
     * Case matters: the ADW convention is "org.adw.launcher.THEMES" (uppercase).
     */
    const val ACTION_ADW_THEMES = "org.adw.launcher.THEMES"
    const val ACTION_APEX_THEME = "com.anddoes.launcher.THEME"
    const val ACTION_GO_THEME = "com.gau.go.launcherex.theme"

    val DISCOVERY_ACTIONS: List<String> =
            listOf(
                    ACTION_ADW_THEMES,
                    ACTION_APEX_THEME,
                    ACTION_GO_THEME,
            )

    /**
     * Returns every installed icon pack: packages advertising a discovery action.
     * The standard actions cover all mainstream packs, including every Arcticons variant.
     */
    fun findInstalledIconPacks(packageManager: PackageManager): List<IconPackInfo> {
        val seen = LinkedHashSet<String>()
        for (action in DISCOVERY_ACTIONS) {
            // No CATEGORY_DEFAULT: icon packs commonly declare the action bare.
            val intent = Intent(action)
            val resolved = try {
                packageManager.queryIntentActivities(intent, 0)
            } catch (_: Exception) {
                emptyList()
            }
            for (info in resolved) {
                val pkg = info.activityInfo?.applicationInfo?.packageName ?: continue
                seen.add(pkg)
            }
        }
        return seen.mapNotNull { pkg -> infoFor(packageManager, pkg) }
    }

    /**
     * Automatic pack selection: the first discovered pack alphabetically,
     * for determinism. All packs are equal; no pack is privileged.
     */
    fun findPreferredInstalledPackage(packageManager: PackageManager): String? {
        return findInstalledIconPacks(packageManager)
                .minByOrNull { it.packageName }
                ?.packageName
    }

    private fun infoFor(packageManager: PackageManager, packageName: String): IconPackInfo? {
        return try {
            val appInfo = packageManager.getApplicationInfo(packageName, 0)
            IconPackInfo(
                    packageName = packageName,
                    label = packageManager.getApplicationLabel(appInfo).toString(),
            )
        } catch (_: PackageManager.NameNotFoundException) {
            null
        }
    }
}
