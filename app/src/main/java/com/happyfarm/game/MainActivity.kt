package com.happyfarm.game

import android.app.Activity
import android.graphics.Color
import android.graphics.Typeface
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast

class MainActivity : Activity() {
    private lateinit var farm: FarmGame
    private lateinit var farmView: FarmGLView
    private lateinit var coins: TextView
    private lateinit var level: TextView
    private lateinit var inventory: TextView
    private lateinit var progress: TextView
    private lateinit var message: TextView
    private lateinit var cropButtons: LinearLayout
    private var selectedCrop = "wheat"
    private val handler = Handler(Looper.getMainLooper())
    private val ticker = object : Runnable {
        override fun run() {
            farm.advance(System.currentTimeMillis())
            refresh()
            handler.postDelayed(this, 1000L)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.decorView.systemUiVisibility = (View.SYSTEM_UI_FLAG_FULLSCREEN or View.SYSTEM_UI_FLAG_HIDE_NAVIGATION or View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY or View.SYSTEM_UI_FLAG_LAYOUT_STABLE or View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN or View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION)
        farm = FarmGame(this)
        farmView = FarmGLView(this)

        val root = FrameLayout(this)
        root.setBackgroundColor(Color.rgb(173, 216, 230))
        root.addView(farmView, FrameLayout.LayoutParams(-1, -1))

        val top = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(18, 12, 18, 12)
            background = rounded(Color.argb(238, 35, 83, 68), 22)
        }
        val head = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL }
        val logo = TextView(this).apply {
            text = "HAPPY FARM"
            textSize = 21f
            typeface = Typeface.create("sans-serif-rounded", Typeface.BOLD)
            setTextColor(Color.WHITE)
        }
        coins = stat("🪙 0", Color.rgb(255, 226, 130))
        level = stat("УРОВЕНЬ 1", Color.WHITE)
        head.addView(logo, LinearLayout.LayoutParams(0, -2, 1f))
        head.addView(coins)
        head.addView(level)
        inventory = stat("", Color.WHITE)
        top.addView(head)
        top.addView(inventory)
        root.addView(top, FrameLayout.LayoutParams(-1, -2, Gravity.TOP).apply { setMargins(10, 10, 10, 0) })

        val panel = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(12, 10, 12, 10)
            background = rounded(Color.argb(246, 250, 248, 239), 24)
        }
        val panelHeader = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL }
        val farmTitle = TextView(this).apply {
            text = "ТВОЯ ФЕРМА"
            textSize = 15f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(Color.rgb(55, 80, 57))
        }
        progress = TextView(this).apply { textSize = 11f; setTextColor(Color.rgb(83, 103, 78)); gravity = Gravity.END }
        panelHeader.addView(farmTitle, LinearLayout.LayoutParams(0, -2, 1f))
        panelHeader.addView(progress)
        panel.addView(panelHeader)

        cropButtons = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER }
        panel.addView(cropButtons)

        val actions1 = row()
        actions1.addView(action("🌱 ПОСАДИТЬ", true) { toast(farm.plantNext(selectedCrop)); refresh(); farmView.plantCrop() }, weight())
        actions1.addView(action("🌾 СОБРАТЬ", true) { toast(farm.harvestAll()); refresh(); farmView.harvestPulse() }, weight())
        panel.addView(actions1)

        val actions2 = row()
        actions2.addView(action("🛒 МАГАЗИН", false) { showShop() }, weight())
        actions2.addView(action("🐔 ЖИВОТНЫЕ", false) { showAnimals() }, weight())
        actions2.addView(action("📦 ЗАКАЗЫ", false) { showOrders() }, weight())
        panel.addView(actions2)

        val actions3 = row()
        actions3.addView(action("⬆ УЛУЧШИТЬ", false) { toast(farm.upgradeProduction()); refresh() }, weight())
        actions3.addView(action("🧺 ПРОДУКТЫ", false) { toast(farm.collectAnimalProducts()); refresh() }, weight())
        panel.addView(actions3)

        message = TextView(this).apply {
            text = "Посади семена, дождись урожая и развивай ферму!"
            textSize = 11f
            gravity = Gravity.CENTER
            setTextColor(Color.rgb(92, 102, 79))
            setPadding(3, 5, 3, 0)
        }
        panel.addView(message)

        val scroll = ScrollView(this).apply {
            isFillViewport = false
            clipToPadding = false
            setPadding(8, 0, 8, 8)
            addView(panel)
        }
        root.addView(scroll, FrameLayout.LayoutParams(-1, -2, Gravity.BOTTOM))
        setContentView(root)
        rebuildCropButtons()
        refresh()
    }

    private fun rounded(color: Int, radius: Int): android.graphics.drawable.GradientDrawable =
        android.graphics.drawable.GradientDrawable().apply {
            setColor(color)
            cornerRadius = radius.toFloat()
            setStroke(1, Color.argb(35, 40, 60, 40))
        }

    private fun stat(textValue: String, color: Int) = TextView(this).apply {
        text = textValue
        textSize = 14f
        typeface = Typeface.DEFAULT_BOLD
        setTextColor(color)
        setPadding(7, 3, 7, 3)
    }

    private fun row() = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER; setPadding(0, 2, 0, 2) }
    private fun weight() = LinearLayout.LayoutParams(0, 43, 1f).apply { setMargins(3, 2, 3, 2) }

    private fun action(label: String, primary: Boolean, click: () -> Unit) = Button(this).apply {
        text = label
        textSize = 10.5f
        isAllCaps = false
        typeface = Typeface.DEFAULT_BOLD
        setTextColor(if (primary) Color.WHITE else Color.rgb(54, 79, 56))
        background = rounded(if (primary) Color.rgb(76, 151, 83) else Color.rgb(231, 238, 220), 14)
        setOnClickListener { click() }
    }

    private fun rebuildCropButtons() {
        cropButtons.removeAllViews()
        val options = farm.cropOptions()
        options.forEach { crop ->
            val selected = selectedCrop == crop.id
            val label = when(crop.id) { "wheat" -> "🌾"; "carrot" -> "🥕"; else -> "🌽" }
            val b = action("$label ${crop.title}\n${crop.seedCost}🪙", selected) {
                selectedCrop = crop.id
                rebuildCropButtons()
            }
            cropButtons.addView(b, LinearLayout.LayoutParams(0, 49, 1f).apply { setMargins(3, 3, 3, 3) })
        }
    }

    private fun refresh() {
        coins.text = "🪙 ${farm.coins}"
        level.text = "УР. ${farm.level}"
        inventory.text = "🌾 ${farm.wheat}   🥕 ${farm.carrots}   🌽 ${farm.corn}   🥚 ${farm.eggs}   🥛 ${farm.milk}   🧶 ${farm.wool}"
        progress.text = "⭐ ${farm.xp}/${farm.xpToNextLevel()} XP"
        val ready = farm.readyCount()
        message.text = if (ready > 0) "Урожай созрел! Можно собирать: $ready гряд." else "Растёт: ${farm.plots.count { it.cropId.isNotEmpty() }} • Урожайность x${farm.productionLevel} • Продукция животных: ${farm.animalReadyTotal()}"
        val planted = farm.plots.count { it.cropId.isNotEmpty() }
        val animals = listOf("chicken","cow","sheep").count { farm.isPenOwned(it) }
        farmView.setFarmState(planted, ready, animals)
        if (cropButtons.childCount != farm.cropOptions().size) rebuildCropButtons()
    }

    private fun showShop() {
        val options = farm.penOptions()
        val lines = options.map { pen ->
            val status = if (farm.isPenOwned(pen.id)) "УЖЕ ЕСТЬ" else "${pen.price} монет • уровень ${pen.unlockLevel}"
            "${pen.title}: $status"
        }.joinToString("\n")
        android.app.AlertDialog.Builder(this)
            .setTitle("Магазин фермы")
            .setItems(arrayOf("Открыть новый участок","Купить курятник","Купить коровник","Купить овчарню","Улучшить производство")) { _, which ->
                val result = when(which) {
                    0 -> farm.unlockNextPlot()
                    1 -> farm.buyPen("chicken")
                    2 -> farm.buyPen("cow")
                    3 -> farm.buyPen("sheep")
                    else -> farm.upgradeProduction()
                }
                toast(result); refresh()
            }
            .setMessage(lines)
            .setNegativeButton("Закрыть", null)
            .show()
    }

    private fun showAnimals() {
        androidx.appcompat.app.AlertDialog.Builder(this)
            .setTitle("Животные и производство")
            .setMessage("Куры производят яйца каждые 2 минуты.\nКоровы дают молоко каждые 5 минут.\nОвцы дают шерсть каждые 8 минут.\n\nГотово продукции: ${farm.animalReadyTotal()}")
            .setPositiveButton("Собрать") { _, _ -> toast(farm.collectAnimalProducts()); refresh() }
            .setNegativeButton("Закрыть", null)
            .show()
    }

    private fun showOrders() {
        val choices = arrayOf("Продать 10 пшеницы • 60 монет","Продать 5 моркови • 55 монет","Продать 5 кукурузы • 75 монет","Продать 3 яйца • 45 монет")
        androidx.appcompat.app.AlertDialog.Builder(this)
            .setTitle("Заказы покупателей")
            .setItems(choices) { _, which ->
                val result = when(which) {
                    0 -> if(farm.wheat>=10) { farm.sell("wheat",10,60) } else "Не хватает пшеницы"
                    1 -> if(farm.carrots>=5) { farm.sell("carrot",5,55) } else "Не хватает моркови"
                    2 -> if(farm.corn>=5) { farm.sell("corn",5,75) } else "Не хватает кукурузы"
                    else -> if(farm.eggs>=3) { farm.sell("eggs",3,45) } else "Не хватает яиц"
                }
                toast(result); refresh()
            }
            .setNegativeButton("Закрыть", null)
            .show()
    }

    private fun toast(value: String) = Toast.makeText(this, value, Toast.LENGTH_SHORT).show()

    override fun onResume() {
        super.onResume()
        if (::farmView.isInitialized) farmView.onResume()
        if (::farm.isInitialized) handler.post(ticker)
    }
    override fun onPause() {
        handler.removeCallbacks(ticker)
        if (::farm.isInitialized) farm.save()
        if (::farmView.isInitialized) farmView.onPause()
        super.onPause()
    }
}
