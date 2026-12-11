package org.example.bravetoolbar

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.view.Gravity
import android.view.ViewGroup
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView

class MainActivity : Activity() {
    private val prefs by lazy { getSharedPreferences("toolbar", MODE_PRIVATE) }
    private val all = listOf("Back", "Forward", "Home", "Bookmarks", "Search", "New tab", "Tabs", "Menu")
    private lateinit var list: LinearLayout

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val page = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(32, 32, 32, 32)
        }
        page.addView(TextView(this).apply {
            text = "Brave Toolbar Companion (prototype)"
            textSize = 22f
        })
        page.addView(TextView(this).apply {
            text = "Enable the accessibility service, then choose which buttons appear. Use Up/Down to change their order."
            textSize = 15f
            setPadding(0, 16, 0, 16)
        })
        page.addView(Button(this).apply {
            text = "Open Accessibility settings"
            setOnClickListener { startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)) }
        })
        page.addView(Button(this).apply {
            text = "Restore default buttons"
            setOnClickListener {
                prefs.edit().putString("items", "Home,Bookmarks,Search,Tabs,Menu").apply()
                render()
            }
        })
        list = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        page.addView(list)
        setContentView(page)
        if (!prefs.contains("items")) {
            prefs.edit().putString("items", "Home,Bookmarks,Search,Tabs,Menu").apply()
        }
        render()
    }

    private fun current(): MutableList<String> =
        prefs.getString("items", "Home,Bookmarks,Search,Tabs,Menu")!!
            .split(",").filter { it in all }.toMutableList()

    private fun save(items: List<String>) {
        prefs.edit().putString("items", items.joinToString(",")).apply()
        render()
    }

    private fun render() {
        if (!::list.isInitialized) return
        list.removeAllViews()
        val items = current()
        val displayOrder = items + all.filterNot { it in items }
        displayOrder.forEach { name ->
            val row = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
                setPadding(0, 8, 0, 8)
            }
            val toggle = Button(this).apply {
                text = if (name in items) "✓ $name" else "+ $name"
                setOnClickListener {
                    val next = current()
                    if (name in next) next.remove(name) else next.add(name)
                    save(next)
                }
            }
            row.addView(toggle, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))
            val up = Button(this).apply {
                text = "↑"
                isEnabled = items.indexOf(name) > 0
                setOnClickListener {
                    val next = current()
                    val i = next.indexOf(name)
                    if (i > 0) { java.util.Collections.swap(next, i, i - 1); save(next) }
                }
            }
            val down = Button(this).apply {
                text = "↓"
                isEnabled = items.indexOf(name) in 0 until items.size - 1
                setOnClickListener {
                    val next = current()
                    val i = next.indexOf(name)
                    if (i >= 0 && i < next.lastIndex) { java.util.Collections.swap(next, i, i + 1); save(next) }
                }
            }
            row.addView(up); row.addView(down)
            list.addView(row)
        }
    }
}
