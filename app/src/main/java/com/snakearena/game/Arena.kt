package com.snakearena.game

import kotlin.math.*
import kotlin.random.Random

internal data class Point(val x: Float, val y: Float)
internal data class Orb(val x: Float, val y: Float, val color: Int, val magnet: Boolean = false, var eaten: Boolean = false)
internal class Snake(val id: Int, val name: String, val skin: Int, var x: Float, var y: Float, var angle: Float, var score: Int) {
    var desired = angle
    var kills = 0
    var alive = true
    var boosting = false
    var magnet = 0f
    var aiClock = 0f
    var boostCost = 0f
    var shield = 2.5f
    val personality = id % 4
    val body = ArrayDeque<Point>()
    val radius: Float get() = 8f + min(12f, sqrt(score.toFloat()) * .35f)
    val length: Int get() = (10 + score / 5).coerceIn(10, 180)
    fun seedBody() {
        body.clear()
        for (i in 1..length) body.addLast(Point(x - cos(angle) * i * 7f, y - sin(angle) * i * 7f))
    }
}
internal class Arena(val difficulty: Int, playerName: String, skin: Int, private val rng: Random = Random.Default, val royale: Boolean = false) {
    companion object {
        const val SIZE = 4200f
        const val COUNT = 100
        const val CELL = 90f
        const val GRID = 47
        const val STEP = 1f / 60f
        val names = listOf("Nova", "Viper", "Blaze", "Orbit", "Echo", "Frost", "Ninja", "Pixel", "Rex", "Shadow", "Luna", "Titan", "Ziggy", "Bolt", "Onyx", "Jade")
    }
    private class Segment(var owner: Snake, var x: Float, var y: Float)
    private val segmentPool = ArrayList<Segment>()
    private var segmentUsed = 0
    private val offsets = floatArrayOf(0f, .55f, -.55f, 1.1f, -1.1f, 1.7f, -1.7f, 2.7f, -2.7f)
    private val deaths = LinkedHashMap<Snake, Snake?>()
    private val segments = Array(GRID * GRID) { ArrayList<Segment>() }
    private val foodGrid = Array(GRID * GRID) { ArrayList<Orb>() }
    val snakes = ArrayList<Snake>()
    val food = ArrayList<Orb>()
    val player: Snake
    val aliveCount: Int get() = snakes.count { it.alive }
    val won: Boolean get() = royale && player.alive && aliveCount == 1
    val safeInset: Float get() = if (royale) ((elapsed-35f)*8.5f).coerceIn(0f,1960f) else 0f
    val zoneStartsIn: Int get() = if(royale) ceil((35f-elapsed).coerceAtLeast(0f)).toInt() else 0
    var lastDeathCause = ""
        private set
    var elapsed = 0f
        private set
    private var respawnClock = 0f
    init {
        player = Snake(0, playerName, skin, SIZE / 2, SIZE / 2, -1.57f, 12)
        player.seedBody()
        snakes.add(player)
        for (i in 1 until COUNT) snakes.add(spawn(i))
        repeat(2100) { food.add(randomOrb()) }
    }
    private fun randomPos() = 260f + rng.nextFloat() * (SIZE - 520f)
    private fun spawn(id: Int): Snake {
        var x = randomPos()
        var y = randomPos()
        var best = -1f
        repeat(32) {
            val cx = randomPos(); val cy = randomPos()
            var clearance = Float.MAX_VALUE
            for (other in snakes) if (other.alive) {
                clearance = min(clearance, distance2(cx, cy, other.x, other.y))
                for (p in other.body) clearance = min(clearance, distance2(cx, cy, p.x, p.y))
            }
            if (clearance > best) { best = clearance; x = cx; y = cy }
        }
        val s = Snake(id, names[(id - 1) % names.size] + if (id > names.size) " " + ((id - 1) / names.size + 1) else "",
            1 + id % 7, x, y, rng.nextFloat() * 6.283185f, rng.nextInt(16, 150))
        s.seedBody()
        return s
    }
    private fun randomOrb() = Orb(30f + rng.nextFloat() * (SIZE - 60f), 30f + rng.nextFloat() * (SIZE - 60f), rng.nextInt(8), rng.nextInt(160) == 0)
    private fun distance2(x: Float, y: Float, a: Float, b: Float): Float { val dx = x - a; val dy = y - b; return dx * dx + dy * dy }
    private fun index(v: Float) = (v / CELL).toInt().coerceIn(0, GRID - 1)
    private fun bucket(x: Float, y: Float) = index(y) * GRID + index(x)
    private inline fun nearby(x: Float, y: Float, range: Int = 1, action: (Int) -> Unit) {
        val cx = index(x); val cy = index(y)
        for (j in max(0, cy - range)..min(GRID - 1, cy + range))
            for (i in max(0, cx - range)..min(GRID - 1, cx + range)) action(j * GRID + i)
    }
    private fun rebuild() {
        segments.forEach { it.clear() }
        foodGrid.forEach { it.clear() }
        segmentUsed = 0
        for (s in snakes) if (s.alive && s.shield <= 0f) {
            for ((i,p) in s.body.withIndex()) {
                // Heads are resolved separately; skip the front of the neck.
                if (i < 3) continue
                val seg = if (segmentUsed < segmentPool.size) segmentPool[segmentUsed] else Segment(s,p.x,p.y).also { segmentPool.add(it) }
                seg.owner = s; seg.x = p.x; seg.y = p.y; segmentUsed++
                segments[bucket(p.x,p.y)].add(seg)
            }
        }
        for (o in food) if (!o.eaten) foodGrid[bucket(o.x, o.y)].add(o)
    }
    private fun ai(s: Snake, dt: Float) {
        s.aiClock -= dt
        if (s.aiClock > 0) return
        s.aiClock = .09f + rng.nextFloat() * .15f
        var nearest: Orb? = null
        var best = Float.MAX_VALUE
        nearby(s.x, s.y, 3) { k ->
            for (o in foodGrid[k]) if (!o.eaten) {
                val d = distance2(s.x, s.y, o.x, o.y) * if (o.magnet) .4f else 1f
                if (d < best) { best = d; nearest = o }
            }
        }
        val target = nearest
        var aim = if (target != null) atan2(target.y - s.y, target.x - s.x) else s.desired + (rng.nextFloat() - .5f) * .9f
        // Four personalities: forager, hunter, opportunist and survivor.
        if (difficulty > 0 && (s.personality == 1 || s.personality == 2)) {
            var targetSnake: Snake? = null
            var bestTarget = 440f * 440f
            for (other in snakes) if (other !== s && other.alive && other.shield <= 0f) {
                val d = distance2(s.x,s.y,other.x,other.y)
                if (d < bestTarget && (s.personality == 1 || other.score < s.score)) {
                    bestTarget = d; targetSnake = other
                }
            }
            val enemy = targetSnake
            if (enemy != null) {
                val lead = if (difficulty == 2) 125f else 70f
                val interceptX = enemy.x + cos(enemy.angle) * lead
                val interceptY = enemy.y + sin(enemy.angle) * lead
                aim = atan2(interceptY-s.y,interceptX-s.x)
            }
        }
        val border = safeInset
        if (s.x < border + 180 || s.y < border + 180 || s.x > SIZE - border - 180 || s.y > SIZE - border - 180)
            aim = atan2(SIZE / 2 - s.y, SIZE / 2 - s.x)
        val probe = if (difficulty == 0) 48f else if (difficulty == 1) 90f else 135f
        var bestAngle = aim
        var bestCost = Float.MAX_VALUE
        for (offset in offsets) {
            val a = aim + offset
            val px = s.x + cos(a) * probe
            val py = s.y + sin(a) * probe
            var cost = abs(offset) * 30f + abs(wrap(a - s.angle)) * 12f
            if (px < border+65 || py < border+65 || px > SIZE-border-65 || py > SIZE-border-65) cost += 2000f
            nearby(px, py) { k ->
                for (p in segments[k]) if (p.owner !== s && p.owner.alive) {
                    val d = distance2(px, py, p.x, p.y)
                    if (d < 65f * 65f) cost += (65f - sqrt(d)) * (if (s.personality == 3) 4f else 2f)
                }
            }
            if (cost < bestCost) { bestCost = cost; bestAngle = a }
        }
        s.desired = bestAngle
        s.boosting = difficulty > 0 && s.score > 45 && bestCost < 20f && rng.nextFloat() < (if (s.personality == 1) .38f else if (difficulty == 2) .24f else .10f)
    }
    private fun wrap(a: Float): Float {
        var v = a
        while (v > PI.toFloat()) v -= 2f * PI.toFloat()
        while (v < -PI.toFloat()) v += 2f * PI.toFloat()
        return v
    }
    fun step(dt: Float = STEP) {
        if (!player.alive || won) return
        elapsed += dt
        rebuild()
        for (s in snakes) if (s.alive) {
            s.shield = (s.shield - dt).coerceAtLeast(0f)
            if (s !== player) ai(s, dt)
            val turn = if (s === player) 5.3f else 3.2f + difficulty * .6f
            s.angle += wrap(s.desired - s.angle).coerceIn(-turn * dt, turn * dt)
            val boost = s.boosting && s.score > 12
            val speed = if (boost) 300f else if (s === player) 172f else 148f + 11f * difficulty
            s.x += cos(s.angle) * speed * dt
            s.y += sin(s.angle) * speed * dt
            val first = s.body.firstOrNull()
            if (first == null || distance2(s.x, s.y, first.x, first.y) >= 49f) s.body.addFirst(Point(s.x, s.y))
            while (s.body.size > s.length) s.body.removeLast()
            s.magnet = (s.magnet - dt).coerceAtLeast(0f)
            if (boost) {
                s.boostCost += dt * 5f
                if (s.boostCost >= 1f) {
                    s.score--; s.boostCost -= 1f
                    val tail = s.body.lastOrNull()
                    if (tail != null && rng.nextBoolean()) food.add(Orb(tail.x, tail.y, s.skin))
                }
            }
            val reach = if (s.magnet > 0f) 125f else s.radius + 9f
            nearby(s.x, s.y, if (s.magnet > 0) 2 else 1) { k ->
                for (o in foodGrid[k]) if (!o.eaten && distance2(s.x, s.y, o.x, o.y) <= reach * reach) {
                    o.eaten = true
                    if (o.magnet) s.magnet = 8f else s.score += 2
                }
            }
        }
        // Resolve against one pre-movement body snapshot so iteration order does not decide deaths.
        deaths.clear()
        for (s in snakes) if (s.alive) {
            val limit = safeInset + s.radius
            if (s.x < limit || s.y < limit || s.x > SIZE - limit || s.y > SIZE - limit) {
                deaths[s] = null; continue
            }
            if (s.shield > 0f) continue
            var killer: Snake? = null
            nearby(s.x, s.y) { k ->
                for (p in segments[k]) if (p.owner !== s && p.owner.alive && p.owner.shield <= 0f) {
                    val r = (s.radius + p.owner.radius) * .84f
                    if (distance2(s.x, s.y, p.x, p.y) < r * r) { killer = p.owner; break }
                }
            }
            if (killer != null) deaths[s] = killer
        }
        for (i in snakes.indices) {
            val a = snakes[i]
            if (!a.alive || a.shield > 0f) continue
            for (j in i + 1 until snakes.size) {
                val b = snakes[j]
                if (!b.alive || b.shield > 0f) continue
                val r = (a.radius + b.radius) * .75f
                if (distance2(a.x, a.y, b.x, b.y) < r * r) {
                    if (a.score > b.score) deaths.putIfAbsent(b, a)
                    else if (b.score > a.score) deaths.putIfAbsent(a, b)
                    else { deaths.putIfAbsent(a, b); deaths.putIfAbsent(b, a) }
                }
            }
        }
        for ((s, killer) in deaths) {
            s.alive = false
            if (s === player) lastDeathCause = if (killer != null) "Eliminated by "+killer.name else if(royale && safeInset > 0) "Outside the safe zone" else "Hit the arena border"
            if (killer != null) killer.kills++
            food.add(Orb(s.x, s.y, s.skin))
            for ((i, p) in s.body.withIndex()) if (i % 2 == 0) food.add(Orb(p.x, p.y, s.skin))
        }
        food.removeAll { it.eaten }
        while (food.size < 2100) food.add(randomOrb())
        // Cap food even after chains of large deaths.
        if (food.size > 4200) food.subList(0, food.size - 4200).clear()
        respawnClock += dt
        if (respawnClock >= 1f) {
            respawnClock = 0f
            if (!royale) for (i in 1 until snakes.size) if (!snakes[i].alive) snakes[i] = spawn(i)
        }
    }
    fun leaderboard(): List<Snake> = snakes.filter { it.alive }.sortedByDescending { it.score }
}
