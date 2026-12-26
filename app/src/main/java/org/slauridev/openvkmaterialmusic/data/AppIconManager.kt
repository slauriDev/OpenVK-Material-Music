package org.slauridev.openvkmaterialmusic.data

import android.content.ComponentName
import android.content.Context
import android.content.pm.PackageManager

object AppIconManager {
    const val DEFAULT_ICON = "yellow"

    private val aliases = listOf(
        "yellow" to "LauncherYellow",
        "orange" to "LauncherOrange",
        "winter" to "LauncherWinter",
        "green" to "LauncherGreen",
        "blue" to "LauncherBlue",
        "red" to "LauncherRed",
        "cyan" to "LauncherCyan",
        "winter_monochrome" to "LauncherWinterMonochrome"
    )

    fun getSelectedIcon(context: Context): String =
        context.getSharedPreferences("app_icon", Context.MODE_PRIVATE)
            .getString("selected_icon", DEFAULT_ICON)
            ?: DEFAULT_ICON

    fun selectIcon(context: Context, iconId: String) {
        require(aliases.any { it.first == iconId }) { "Unknown app icon: $iconId" }

        val packageManager = context.packageManager
        aliases.forEach { (id, className) ->
            val component = ComponentName(context, "${context.packageName}.$className")
            packageManager.setComponentEnabledSetting(
                component,
                if (id == iconId) {
                    PackageManager.COMPONENT_ENABLED_STATE_ENABLED
                } else {
                    PackageManager.COMPONENT_ENABLED_STATE_DISABLED
                },
                PackageManager.DONT_KILL_APP
            )
        }

        context.getSharedPreferences("app_icon", Context.MODE_PRIVATE)
            .edit()
            .putString("selected_icon", iconId)
            .commit()
    }
}
