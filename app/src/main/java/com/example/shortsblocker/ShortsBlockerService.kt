package com.example.shortsblocker

import android.accessibilityservice.AccessibilityService
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo

class ShortsBlockerService : AccessibilityService() {

    private var lastBlock = 0L

    // YouTube আপডেটে এই ID বদলাতে পারে। Layout Inspector দিয়ে নতুন ID খুঁজে এখানে যোগ করুন।
    private val shortsIds = listOf(
        "com.google.android.youtube:id/reel_recycler",
        "com.google.android.youtube:id/reel_player_page_container",
        "com.google.android.youtube:id/shorts_container",
        "com.google.android.youtube:id/reel_watch_fragment_root"
    )

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        val prefs = getSharedPreferences(Prefs.NAME, MODE_PRIVATE)
        if (!prefs.getBoolean(Prefs.ENABLED, true)) return
        if (event?.packageName?.toString() != "com.google.android.youtube") return

        val root = rootInActiveWindow ?: return
        try {
            if (isShortsScreen(root)) {
                val now = System.currentTimeMillis()
                if (now - lastBlock > 1000) {
                    lastBlock = now
                    performGlobalAction(GLOBAL_ACTION_BACK)
                    prefs.edit().putInt(Prefs.COUNT, prefs.getInt(Prefs.COUNT, 0) + 1).apply()
                }
            }
        } finally {
            @Suppress("DEPRECATION")
            root.recycle()
        }
    }

    private fun isShortsScreen(root: AccessibilityNodeInfo): Boolean =
        shortsIds.any { root.findAccessibilityNodeInfosByViewId(it).isNotEmpty() }

    override fun onInterrupt() {}
}
