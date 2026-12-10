package com.happyfarm.game

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import kotlin.math.min

data class CropInfo(val id: String, val title: String, val seedCost: Int, val growMs: Long, val yield: Int, val xp: Int, val unlockLevel: Int)
data class FarmPlot(var cropId: String = "", var plantedAt: Long = 0L, var unlocked: Boolean = false)
data class AnimalPen(val id: String, val title: String, val price: Int, val cycleMs: Long, val product: String, val unlockLevel: Int)

class FarmGame(context: Context) {
    private val prefs = context.getSharedPreferences("happy_farm_save_v2", Context.MODE_PRIVATE)
    private val crops = listOf(
        CropInfo("wheat", "Пшеница", 8, 45_000L, 3, 5, 1),
        CropInfo("carrot", "Морковь", 18, 90_000L, 5, 9, 2),
        CropInfo("corn", "Кукуруза", 35, 180_000L, 8, 15, 4)
    )
    private val pens = listOf(
        AnimalPen("chicken", "Куры", 180, 120_000L, "Яйца", 1),
        AnimalPen("cow", "Коровы", 650, 300_000L, "Молоко", 3),
        AnimalPen("sheep", "Овцы", 1_400, 480_000L, "Шерсть", 5)
    )
    var coins = 356
        private set
    var xp = 0
        private set
    var level = 1
        private set
    var wheat = 21
        private set
    var carrots = 0
        private set
    var corn = 0
        private set
    var eggs = 0
        private set
    var milk = 0
        private set
    var wool = 0
        private set
    var productionLevel = 1
        private set
    var plots = MutableList(6) { FarmPlot(unlocked = it < 3) }
        private set
    private val penLastCollected = mutableMapOf<String, Long>()
    private val penReady = mutableMapOf<String, Int>()
    private val ownedPens = mutableSetOf("chicken")

    init {
        load()
        advance(System.currentTimeMillis())
        save()
    }

    fun cropInfo(id: String) = crops.first { it.id == id }
    fun cropOptions() = crops.filter { level >= it.unlockLevel }
    fun penOptions() = pens
    fun isPenOwned(id: String) = ownedPens.contains(id)
    fun animalReadyTotal() = penReady.values.sum()
    fun readyCount(now: Long = System.currentTimeMillis()) = plots.count { isReady(it, now) }
    fun growthProgress(plot: FarmPlot, now: Long = System.currentTimeMillis()): Float {
        if (plot.cropId.isEmpty()) return 0f
        return ((now - plot.plantedAt).toFloat() / cropInfo(plot.cropId).growMs).coerceIn(0f, 1f)
    }
    fun isReady(plot: FarmPlot, now: Long) = plot.cropId.isNotEmpty() && now - plot.plantedAt >= cropInfo(plot.cropId).growMs

    fun plant(plotIndex: Int, cropId: String): String {
        val now = System.currentTimeMillis()
        advance(now)
        if (plotIndex !in plots.indices || !plots[plotIndex].unlocked) return "Участок закрыт"
        val plot = plots[plotIndex]
        if (plot.cropId.isNotEmpty()) return "Сначала соберите урожай"
        val crop = crops.firstOrNull { it.id == cropId } ?: return "Неизвестная культура"
        if (level < crop.unlockLevel) return "Откроется на ${crop.unlockLevel} уровне"
        if (coins < crop.seedCost) return "Не хватает монет"
        coins -= crop.seedCost
        plot.cropId = crop.id
        plot.plantedAt = now
        save()
        return "${crop.title} посажена"
    }

    fun plantNext(cropId: String): String {
        val index = plots.indexOfFirst { it.unlocked && it.cropId.isEmpty() }
        return if (index < 0) "Нет свободных грядок" else plant(index, cropId)
    }

    fun harvest(plotIndex: Int): String {
        val now = System.currentTimeMillis()
        advance(now)
        if (plotIndex !in plots.indices) return "Грядка не найдена"
        val plot = plots[plotIndex]
        if (plot.cropId.isEmpty()) return "Здесь пока ничего не растёт"
        if (!isReady(plot, now)) return "Урожай ещё растёт"
        val crop = cropInfo(plot.cropId)
        val amount = crop.yield * productionLevel
        when (crop.id) {
            "wheat" -> wheat += amount
            "carrot" -> carrots += amount
            "corn" -> corn += amount
        }
        coins += amount * 2
        addXp(crop.xp)
        plot.cropId = ""
        plot.plantedAt = 0L
        save()
        return "+$amount урожая • +${amount * 2} монет"
    }

    fun harvestAll(): String {
        var count = 0
        plots.indices.forEach { if (isReady(plots[it], System.currentTimeMillis())) { harvest(it); count++ } }
        return if (count == 0) "Пока нет созревшего урожая" else "Собрано грядок: $count"
    }

    fun unlockNextPlot(): String {
        val index = plots.indexOfFirst { !it.unlocked }
        if (index < 0) return "Все участки открыты"
        val price = 120 * (index - 1)
        if (level < index) return "Нужен $index уровень"
        if (coins < price) return "Нужно ещё ${price - coins} монет"
        coins -= price
        plots[index].unlocked = true
        save()
        return "Новый участок открыт!"
    }

    fun upgradeProduction(): String {
        val price = 100 * productionLevel * productionLevel
        if (coins < price) return "Нужно ещё ${price - coins} монет"
        coins -= price
        productionLevel++
        addXp(15)
        save()
        return "Урожайность повышена до x$productionLevel"
    }

    fun buyPen(id: String): String {
        val pen = pens.firstOrNull { it.id == id } ?: return "Неизвестное животное"
        if (ownedPens.contains(id)) return "Уже куплено"
        if (level < pen.unlockLevel) return "Откроется на ${pen.unlockLevel} уровне"
        if (coins < pen.price) return "Нужно ещё ${pen.price - coins} монет"
        coins -= pen.price
        ownedPens.add(id)
        penLastCollected[id] = System.currentTimeMillis()
        penReady[id] = 0
        save()
        return "${pen.title}: загон построен!"
    }

    fun collectAnimalProducts(): String {
        advance(System.currentTimeMillis())
        val total = penReady.values.sum()
        if (total == 0) return "Продукты ещё производятся"
        pens.filter { ownedPens.contains(it.id) }.forEach { pen ->
            val amount = penReady[pen.id] ?: 0
            when (pen.id) {
                "chicken" -> eggs += amount
                "cow" -> milk += amount
                "sheep" -> wool += amount
            }
            if (amount > 0) addXp(amount * 2)
            penReady[pen.id] = 0
            penLastCollected[pen.id] = System.currentTimeMillis()
        }
        save()
        return "Получено продукции: $total"
    }

    fun sell(resource: String, amount: Int, reward: Int): String {
        if (amount <= 0 || reward <= 0) return "Некорректный заказ"
        val available = when(resource) {
            "wheat" -> wheat
            "carrot" -> carrots
            "corn" -> corn
            "eggs" -> eggs
            else -> 0
        }
        if (available < amount) return "Недостаточно ресурсов"
        when(resource) {
            "wheat" -> wheat -= amount
            "carrot" -> carrots -= amount
            "corn" -> corn -= amount
            "eggs" -> eggs -= amount
        }
        coins += reward
        xp += 8
        while (xp >= xpToNextLevel()) {
            xp -= xpToNextLevel()
            level++
            coins += level * 35
        }
        save()
        return "Заказ выполнен! +$reward монет"
    }

    fun advance(now: Long) {
        pens.filter { ownedPens.contains(it.id) }.forEach { pen ->
            val last = penLastCollected[pen.id] ?: now
            val elapsed = (now - last).coerceAtLeast(0L).coerceAtMost(8L * 60L * 60L * 1000L)
            val cycles = (elapsed / pen.cycleMs).toInt()
            if (cycles > 0) penReady[pen.id] = (penReady[pen.id] ?: 0) + cycles
            penLastCollected[pen.id] = now - (elapsed % pen.cycleMs)
        }
    }

    private fun addXp(amount: Int) {
        xp += amount
        while (xp >= xpToNextLevel()) {
            xp -= xpToNextLevel()
            level++
            coins += level * 35
        }
    }
    fun xpToNextLevel() = 50 + (level - 1) * 35

    fun save() {
        val root = JSONObject()
        root.put("coins", coins); root.put("xp", xp); root.put("level", level)
        root.put("wheat", wheat); root.put("carrots", carrots); root.put("corn", corn)
        root.put("eggs", eggs); root.put("milk", milk); root.put("wool", wool)
        root.put("production", productionLevel)
        val plotArray = JSONArray()
        plots.forEach { p -> plotArray.put(JSONObject().put("crop", p.cropId).put("planted", p.plantedAt).put("unlocked", p.unlocked)) }
        root.put("plots", plotArray)
        root.put("pens", JSONArray(ownedPens))
        val penTimes = JSONObject()
        pens.forEach { pen -> penTimes.put(pen.id, penLastCollected[pen.id] ?: System.currentTimeMillis()) }
        root.put("penTimes", penTimes)
        val ready = JSONObject()
        pens.forEach { pen -> ready.put(pen.id, penReady[pen.id] ?: 0) }
        root.put("penReady", ready)
        prefs.edit().putString("state", root.toString()).apply()
    }

    private fun load() {
        val raw = prefs.getString("state", null) ?: return
        runCatching {
            val root = JSONObject(raw)
            coins = root.optInt("coins", coins).coerceAtLeast(0)
            xp = root.optInt("xp", 0).coerceAtLeast(0)
            level = root.optInt("level", 1).coerceAtLeast(1)
            wheat = root.optInt("wheat", wheat).coerceAtLeast(0)
            carrots = root.optInt("carrots", 0).coerceAtLeast(0)
            corn = root.optInt("corn", 0).coerceAtLeast(0)
            eggs = root.optInt("eggs", 0).coerceAtLeast(0)
            milk = root.optInt("milk", 0).coerceAtLeast(0)
            wool = root.optInt("wool", 0).coerceAtLeast(0)
            productionLevel = root.optInt("production", 1).coerceAtLeast(1)
            val arr = root.optJSONArray("plots")
            if (arr != null) for (i in 0 until min(arr.length(), plots.size)) {
                val p = arr.getJSONObject(i)
                val crop = p.optString("crop")
                plots[i] = FarmPlot(if (crops.any { it.id == crop }) crop else "", p.optLong("planted").coerceAtLeast(0L), p.optBoolean("unlocked"))
            }
            val savedPens = root.optJSONArray("pens")
            if (savedPens != null) { ownedPens.clear(); for (i in 0 until savedPens.length()) ownedPens.add(savedPens.getString(i)) }
            val times = root.optJSONObject("penTimes")
            val ready = root.optJSONObject("penReady")
            pens.forEach { pen ->
                if (times != null) penLastCollected[pen.id] = times.optLong(pen.id, 0L)
                if (ready != null) penReady[pen.id] = ready.optInt(pen.id, 0).coerceAtLeast(0)
            }
        }
    }
}
