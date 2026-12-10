package com.happyfarm.game

import android.app.Activity
import android.os.Bundle
import android.graphics.Color
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast

class MainActivity : Activity() {
    private lateinit var farmView: FarmGLView
    private lateinit var coinsLabel: TextView
    private lateinit var wheatLabel: TextView
    private var coins = 120
    private var wheat = 0
    private var upgradeLevel = 1
    private var lastSave = 0L

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val prefs = getSharedPreferences("farm_save", MODE_PRIVATE)
        val now = System.currentTimeMillis()
        coins = prefs.getInt("coins", 120)
        wheat = prefs.getInt("wheat", 0)
        upgradeLevel = prefs.getInt("level", 1)
        val last = prefs.getLong("last_time", now)
        val offlineSeconds = ((now - last).coerceAtLeast(0L) / 1000L).coerceAtMost(8 * 60 * 60)
        coins += (offlineSeconds * upgradeLevel / 12).toInt()

        farmView = FarmGLView(this)
        val root = FrameLayout(this)
        root.addView(farmView, FrameLayout.LayoutParams(-1, -1))

        val top = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            setPadding(18, 12, 18, 12)
            setBackgroundColor(Color.argb(190, 37, 67, 52))
            gravity = Gravity.CENTER_VERTICAL
        }
        val title = TextView(this).apply {
            text = "  HAPPY FARM  "
            textSize = 19f
            setTextColor(Color.WHITE)
        }
        coinsLabel = TextView(this).apply { textSize = 17f; setTextColor(Color.rgb(255, 226, 130)) }
        wheatLabel = TextView(this).apply { textSize = 16f; setTextColor(Color.WHITE) }
        top.addView(title)
        top.addView(coinsLabel)
        top.addView(wheatLabel)
        val topParams = FrameLayout.LayoutParams(-1, -2, Gravity.TOP)
        root.addView(top, topParams)

        val actions = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
            setPadding(8, 8, 8, 12)
        }
        val harvest = makeButton("СОБРАТЬ") {
            wheat += 1
            coins += 8 * upgradeLevel
            farmView.harvestPulse()
            refreshHud()
            save()
        }
        val plant = makeButton("ПОСАДИТЬ") {
            if (coins >= 10) {
                coins -= 10
                farmView.plantCrop()
                Toast.makeText(this, "Пшеница посажена!", Toast.LENGTH_SHORT).show()
            } else Toast.makeText(this, "Не хватает монет", Toast.LENGTH_SHORT).show()
            refreshHud()
            save()
        }
        val upgrade = makeButton("УЛУЧШИТЬ  •  80") {
            if (coins >= 80 * upgradeLevel) {
                coins -= 80 * upgradeLevel
                upgradeLevel++
                Toast.makeText(this, "Производство улучшено до уровня $upgradeLevel", Toast.LENGTH_SHORT).show()
            } else Toast.makeText(this, "Нужно больше монет", Toast.LENGTH_SHORT).show()
            refreshHud()
            save()
        }
        actions.addView(harvest)
        actions.addView(plant)
        actions.addView(upgrade)
        val bottomParams = FrameLayout.LayoutParams(-1, -2, Gravity.BOTTOM)
        root.addView(actions, bottomParams)

        setContentView(root)
        refreshHud()
    }

    private fun makeButton(label: String, action: () -> Unit): Button =
        Button(this).apply {
            text = label
            textSize = 12f
            isAllCaps = false
            setOnClickListener { action() }
        }

    private fun refreshHud() {
        coinsLabel.text = "   🪙 $coins   "
        wheatLabel.text = "   🌾 $wheat   "
    }

    private fun save() {
        getSharedPreferences("farm_save", MODE_PRIVATE).edit()
            .putInt("coins", coins).putInt("wheat", wheat)
            .putInt("level", upgradeLevel).putLong("last_time", System.currentTimeMillis())
            .apply()
    }

    override fun onPause() {
        super.onPause()
        if (::farmView.isInitialized) farmView.onPause()
        if (::farmView.isInitialized) save()
    }

    override fun onResume() {
        super.onResume()
        if (::farmView.isInitialized) farmView.onResume()
    }
}
