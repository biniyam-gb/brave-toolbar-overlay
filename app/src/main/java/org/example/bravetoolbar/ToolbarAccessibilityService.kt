package org.example.bravetoolbar

import android.accessibilityservice.AccessibilityService
import android.graphics.PixelFormat
import android.view.Gravity
import android.view.View
import android.view.WindowManager
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo
import android.widget.Button
import android.widget.LinearLayout

/**
 * Experimental overlay. It does not remove Brave's native toolbar; it covers it.
 * Accessibility labels vary by Brave version, locale and feature configuration.
 */
class ToolbarAccessibilityService : AccessibilityService() {
    private var windowManager: WindowManager? = null
    private var bar: View? = null
    private var lastItems: List<String> = emptyList()

    override fun onServiceConnected() {
        windowManager = getSystemService(WINDOW_SERVICE) as WindowManager
        if (isBraveForeground()) showOrRefreshBar()
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        val packageName = event?.packageName?.toString()
        val braveIsForeground = packageName == BRAVE_PACKAGE ||
            (packageName == null && isBraveForeground())

        if (braveIsForeground) {
            showOrRefreshBar()
        } else if (packageName != null) {
            hideBar()
        }
    }

    override fun onInterrupt() = hideBar()

    override fun onDestroy() {
        hideBar()
        super.onDestroy()
    }

    private fun isBraveForeground(): Boolean =
        rootInActiveWindow?.packageName?.toString() == BRAVE_PACKAGE

    private fun selectedItems(): List<String> =
        getSharedPreferences(PREFS_NAME, MODE_PRIVATE)
            .getString(PREFS_ITEMS, DEFAULT_ITEMS)
            .orEmpty()
            .split(",")
            .map { it.trim() }
            .filter { it in ALLOWED_ITEMS }

    private fun showOrRefreshBar() {
        val items = selectedItems()
        if (bar != null && items == lastItems) return
        hideBar()

        val wm = windowManager ?: return
        if (items.isEmpty()) return

        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
            setBackgroundColor(0xFF202124.toInt())
            alpha = 0.98f
            contentDescription = "Custom Brave toolbar"
        }

        items.forEach { item ->
            val button = Button(this).apply {
                text = ICONS[item] ?: item.take(1)
                contentDescription = item
                isAllCaps = false
                setTextColor(0xFFFFFFFF.toInt())
                setBackgroundColor(0xFF303134.toInt())
                setOnClickListener { activate(item) }
            }
            row.addView(button, LinearLayout.LayoutParams(0, dp(52), 1f))
        }

        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.MATCH_PARENT,
            dp(58),
            WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.BOTTOM
        }

        try {
            wm.addView(row, params)
            bar = row
            lastItems = items
        } catch (_: RuntimeException) {
            bar = null
            lastItems = emptyList()
        }
    }

    private fun hideBar() {
        val oldBar = bar ?: return
        try {
            windowManager?.removeView(oldBar)
        } catch (_: IllegalArgumentException) {
            // The view was already detached.
        } catch (_: RuntimeException) {
            // The system may have removed the accessibility overlay.
        } finally {
            bar = null
            lastItems = emptyList()
        }
    }

    private fun activate(action: String) {
        if (action == "Back") {
            performGlobalAction(GLOBAL_ACTION_BACK)
            return
        }

        val root = rootInActiveWindow ?: return
        val terms = ALIASES[action].orEmpty()
        if (terms.isEmpty()) return

        val node = findBestClickableNode(root, terms) ?: return
        node.performAction(AccessibilityNodeInfo.ACTION_CLICK)
    }

    private fun findBestClickableNode(
        node: AccessibilityNodeInfo,
        terms: List<String>
    ): AccessibilityNodeInfo? {
        val label = listOfNotNull(
            node.contentDescription?.toString(),
            node.text?.toString()
        ).joinToString(" ").trim().lowercase()

        if (node.isClickable && terms.any { term ->
                label == term || label.contains(term)
            }) return node

        for (index in 0 until node.childCount) {
            val child = node.getChild(index) ?: continue
            val match = findBestClickableNode(child, terms)
            if (match != null) return match
        }
        return null
    }

    private fun dp(value: Int): Int =
        (value * resources.displayMetrics.density).toInt()

    companion object {
        private const val BRAVE_PACKAGE = "com.brave.browser"
        private const val PREFS_NAME = "toolbar"
        private const val PREFS_ITEMS = "items"
        private const val DEFAULT_ITEMS = "Home,Bookmarks,Search,Tabs,Menu"

        private val ALLOWED_ITEMS = setOf(
            "Back", "Forward", "Home", "Bookmarks",
            "Search", "New tab", "Tabs", "Menu"
        )

        private val ICONS = mapOf(
            "Back" to "‹",
            "Forward" to "›",
            "Home" to "⌂",
            "Bookmarks" to "★",
            "Search" to "⌕",
            "New tab" to "+",
            "Tabs" to "▢",
            "Menu" to "⋮"
        )

        private val ALIASES = mapOf(
            "Forward" to listOf("forward"),
            "Home" to listOf("home"),
            "Bookmarks" to listOf("bookmark", "bookmarks"),
            "Search" to listOf("search"),
            "New tab" to listOf("new tab", "add tab"),
            "Tabs" to listOf("tab switcher", "switch tabs", "tabs"),
            "Menu" to listOf("more options", "menu")
        )
    }
}
