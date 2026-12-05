package com.mobixicons.app

import android.content.Context
import android.content.Intent
import android.content.pm.ShortcutInfo
import android.content.pm.ShortcutManager
import android.graphics.Bitmap
import android.graphics.drawable.Icon
import android.os.Build

class ShortcutManagerHelper(private val context: Context) {

    private val manager: ShortcutManager?
        get() {
            if (Build.VERSION.SDK_INT < 26) return null
            return context.getSystemService(ShortcutManager::class.java)
        }

    fun isSupported(): Boolean {
        return manager?.isRequestPinShortcutSupported == true
    }

    fun createShortcut(
        app: InstalledApp,
        label: String,
        bitmap: Bitmap?
    ): Boolean {
        val shortcutManager = manager ?: return false
        if (!shortcutManager.isRequestPinShortcutSupported) return false

        val launchIntent =
            context.packageManager.getLaunchIntentForPackage(app.packageName)
                ?: return false

        val icon = if (bitmap != null) {
            Icon.createWithBitmap(bitmap)
        } else {
            Icon.createWithDrawable(app.icon)
        }

        val shortcut = ShortcutInfo.Builder(
            context,
            "mobix_${app.packageName}_${System.currentTimeMillis()}"
        )
            .setShortLabel(label.take(40))
            .setIcon(icon)
            .setIntent(launchIntent)
            .build()

        return shortcutManager.requestPinShortcut(shortcut, null)
    }

    fun deleteShortcut(id: String): Boolean {
        val shortcutManager = manager ?: return false
        return try {
            shortcutManager.disableShortcuts(
                listOf(id),
                "این میانبر حذف شده است"
            )
            true
        } catch (e: Exception) {
            false
        }
    }

    fun restoreOriginalIcon(): String {
        return "برای بازگشت به آیکون اصلی، میانبر سفارشی را از صفحه اصلی حذف کن و از آیکون اصلی برنامه استفاده کن."
    }
}
