package com.happyfarm.game

import android.app.Activity
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.graphics.Color
import android.graphics.Typeface
import android.view.Gravity
import android.widget.Button
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast

class MainActivity : Activity() {
    private lateinit var farmView: FarmGLView
    private lateinit var game: FarmGame
    private lateinit var coinsLabel: TextView
    private lateinit var stockLabel: TextView
    private lateinit var levelLabel: TextView
    private lateinit var statusLabel: TextView
    private var selectedCrop = "wheat"
    private val handler = Handler(Looper.getMainLooper())
    private val refreshTask = object : Runnable {
        override fun run() {
            game.advance(System.currentTimeMillis())
            refreshHud()
            handler.postDelayed(this, 1000L)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        game = FarmGame(this)
        farmView = FarmGLView(this)

        val root = FrameLayout(this)
        root.addView(farmView, FrameLayout.LayoutParams(-1, -1))

        val top = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(16, 10, 16, 10)
            setBackgroundColor(Color.argb(225, 35, 83, 68))
        }
        val header = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL }
        val title = TextView(this).apply {
            text = "HAPPY FARM"
            textSize = 19f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(Color.WHITE)
        }
        coinsLabel = metric("🪙 0", Color.rgb(255, 225, 130))
        levelLabel = metric("Ур. 1", Color.WHITE)
        header.addView(title, LinearLayout.LayoutParams(0, -2, 1f))
        header.addView(coinsLabel)
        header.addView(levelLabel)
        stockLabel = metric("", Color.WHITE)
        top.addView(header)
        top.addView(stockLabel)
        root.addView(top, FrameLayout.LayoutParams(-1, -2, Gravity.TOP))

        val panel = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(10, 8, 10, 8)
            setBackgroundColor(Color.argb(235, 250, 247, 235))
        }
        statusLabel = TextView(this).apply {
            textSize = 12f
            setTextColor(Color.rgb(54, 75, 55))
            gravity = Gravity.CENTER
            setPadding(4, 0, 4, 5)
        }
        panel.addView(statusLabel)

        val cropRow = row()
        cropRow.addView(actionButton("🌾 Пшеница") { selectedCrop = "wheat"; toast("Выбрана пшеница") }, weighted())
        cropRow.addView(actionButton("🥕 Морковь") { selectedCrop = "carrot"; toast("Выбрана морковь") }, weighted())
        cropRow.addView(actionButton("🌽 Кукуруза") { selectedCrop = "corn"; toast("Выбрана кукуруза") }, weighted())
        panel.addView(cropRow)

        val mainRow = row()
        mainRow.addView(actionButton("ПОСАДИТЬ") { toast(game.plantNext(selectedCrop)); refreshHud() }, weighted())
        mainRow.addView(actionButton("СОБРАТЬ ВСЁ") { toast(game.harvestAll()); refreshHud(); farmView.harvestPulse() }, weighted())
        mainRow.addView(actionButton("ПРОДУКТЫ") { toast(game.collectAnimalProducts()); refreshHud() }, weighted())
        panel.addView(mainRow)

        val growthRow = row()
        growthRow.addView(actionButton("УЧАСТОК") { toast(game.unlockNextPlot()); refreshHud() }, weighted())
        growthRow.addView(actionButton("УЛУЧШИТЬ") { toast(game.upgradeProduction()); refreshHud() }, weighted())
        growthRow.addView(actionButton("КОРОВНИК • 650") { toast(game.buyPen("cow")); refreshHud() }, weighted())
        growthRow.addView(actionButton("ОВЧАРНЯ • 1400") { toast(game.buyPen("sheep")); refreshHud() }, weighted())
        panel.addView(growthRow)

        val scroll = ScrollView(this).apply { isFillViewport = false; addView(panel) }
        root.addView(scroll, FrameLayout.LayoutParams(-1, -2, Gravity.BOTTOM))
        setContentView(root)
        refreshHud()
    }

    private fun metric(value: String, color: Int) = TextView(this).apply {
        text = value
        textSize = 15f
        typeface = Typeface.DEFAULT_BOLD
        setTextColor(color)
        setPadding(8, 2, 8, 2)
    }

    private fun row() = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER; setPadding(0, 2, 0, 2) }
    private fun weighted() = LinearLayout.LayoutParams(0, 46, 1f).apply { setMargins(2, 1, 2, 1) }

    private fun actionButton(label: String, action: () -> Unit) = Button(this).apply {
        text = label
        textSize = 10f
        isAllCaps = false
        setTextColor(Color.rgb(44, 66, 48))
        setOnClickListener { action() }
    }

    private fun toast(message: String) = Toast.makeText(this, message, Toast.LENGTH_SHORT).show()

    private fun refreshHud() {
        coinsLabel.text = "🪙 ${game.coins}"
        levelLabel.text = "Ур. ${game.level}"
        stockLabel.text = "🌾 ${game.wheat}   🥕 ${game.carrots}   🌽 ${game.corn}   🥚 ${game.eggs}   🥛 ${game.milk}   🧶 ${game.wool}"
        val ready = game.readyCount()
        statusLabel.text = "Опыт: ${game.xp}/${game.xpToNextLevel()}   •   Готово грядок: $ready   •   Продукция животных: ${game.animalReadyTotal()}   •   Урожайность: x${game.productionLevel}"
    }

    override fun onResume() {
        super.onResume()
        if (::farmView.isInitialized) farmView.onResume()
        if (::game.isInitialized) handler.post(refreshTask)
    }

    override fun onPause() {
        handler.removeCallbacks(refreshTask)
        if (::game.isInitialized) game.save()
        if (::farmView.isInitialized) farmView.onPause()
        super.onPause()
    }
}
