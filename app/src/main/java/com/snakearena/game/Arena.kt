package com.snakearena.game

import kotlin.math.*
import kotlin.random.Random

internal data class Point(val x: Float, val y: Float)
internal enum class Power { FOOD, MAGNET, SHIELD, SPEED, DOUBLE, MEGA }
internal data class Orb(var x: Float, var y: Float, val color: Int, val magnet: Boolean = false, var eaten: Boolean = false, val power: Power = if(magnet) Power.MAGNET else Power.FOOD, val cache:Boolean=false, val treasure:Boolean=false, val remains:Boolean=false, val value:Int=1, val drift:Float=0f)
internal class Snake(val id: Int, val name: String, val skin: Int, var x: Float, var y: Float, var angle: Float, var score: Int) {
    var boss=false
    var bossPhase=0
    var bossAge=0f
    var bossAim=0f
    var portalReady=0f
    var invader=false
    var biteAt=-100f
        private set
    var biteDuration=BiteMotion.NORMAL
        private set
    var swallowAt=-100f
        private set
    var swallowColor=0
        private set
    fun consumeVisual(time:Float,orb:Orb) {
        val strong=orb.remains
        if(time-biteAt>=biteDuration || strong && biteDuration!=BiteMotion.REMAINS){biteAt=time;biteDuration=if(strong)BiteMotion.REMAINS else BiteMotion.NORMAL}
        if(strong && time-swallowAt>=.35f){swallowAt=time;swallowColor=orb.color}
    }
    var desired = angle
    var kills = 0
    var alive = true
    var boosting = false
    var magnet = 0f
    var mega = 0f
    var speedPower = 0f
    var doublePoints = 0f
    var lastPower = Power.FOOD
    var pickups = 0
    var orbitDirection = if(id % 2 == 0) 1f else -1f
    val reach: Float get() = if(mega>0f) 200f else if(magnet>0f) 125f else radius+9f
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
internal class Arena(val difficulty: Int, playerName: String, skin: Int, private val rng: Random = Random.Default, val royale: Boolean = false, val worldSize: Float = SIZE, val participantCount: Int = COUNT, friendly: Boolean = false, val practice: Boolean = false, adaptive:Boolean=false, specials:Boolean=false, val theme:Int=0, val dragon:Int=-1, val mode:RunMode=RunMode.legacy(royale,practice), val lineage:Lineage=Lineage.DRAGON, val chapter:Int=0, val legendary:Boolean=false, val rivalId:Int=-1, val skill:Int=0, val domination:Boolean=false,val connected:Boolean=false,val unlockedWorlds:Int=1,val companion:Int=-1,val hybrid:Int=-1,val rivalStrength:Int=0,val clansEnabled:Boolean=true) {
    companion object {
        const val SIZE = 4200f
        const val COUNT = 100
        const val CELL = 90f
        const val GRID = 47
        const val STEP = 1f / 60f
        val names = listOf("Nova", "Viper", "Blaze", "Orbit", "Echo", "Frost", "Ninja", "Pixel", "Rex", "Shadow", "Luna", "Titan", "Ziggy", "Bolt", "Onyx", "Jade")
    }
    data class Hazard(val x:Float,val y:Float,val radius:Float,val theme:Int=0)
    val connectedRun=domination && connected && mode==RunMode.ENDLESS && !practice && !royale
    val regions=Domination.regions(worldSize,theme,unlockedWorlds,connectedRun)
    fun themeAt(x:Float,y:Float)=regions[if(connectedRun)Domination.regionIndex(x,y,worldSize)else 0].theme
    val hazards:List<Hazard> = if(practice)emptyList()else regions.flatMap{r->
        if(r.theme==0)emptyList()else List(if(connectedRun)2 else 6){i->val angle=i*PI.toFloat()/(if(connectedRun)1 else 3);val size=r.right-r.left
            Hazard(r.left+size*.5f+cos(angle)*size*.29f,r.top+size*.5f+sin(angle)*size*.29f,size*.025f,r.theme)}
    }
    val clanRun=domination && clansEnabled && mode==RunMode.ENDLESS && !practice && !royale
    val territories=if(clanRun)List(4){i->Territory(worldSize*(.28f+(i%2)*.44f),worldSize*(.28f+(i/2)*.44f))}else emptyList()
    val crystals=if(clanRun)List(8){i->val angle=i*PI.toFloat()/4;Crystal(worldSize*.5f+cos(angle)*worldSize*.34f,worldSize*.5f+sin(angle)*worldSize*.34f)}else emptyList()
    val raid=Raid(worldSize*.5f,worldSize*.5f)
    var captured=0
        private set
    var destroyed=0
        private set
    var companionFood=0
        private set
    var petX=0f
        private set
    var petY=0f
        private set
    private var petClock=0f
    private var worldClock=0f
    private var nextInvasion=110f
    var invasionCount=0
        private set
    var flightUntil=0f
        private set
    fun team(a:Snake,b:Snake)=clanRun && !a.boss && !b.boss && !a.invader && !b.invader && Domination.clan(a.id)==Domination.clan(b.id)
    private fun worldSystems(dt:Float){
        if(!clanRun)return
        worldClock+=dt
        if(elapsed>=nextInvasion){
            nextInvasion=elapsed+120f
            val candidates=snakes.filter{it!==player && it.alive && !it.boss && !it.invader}.sortedBy{distance2(it.x,it.y,player.x,player.y)}.take(3)
            if(candidates.isNotEmpty()){
                invasionCount++
                for(s in candidates){s.invader=true;s.score=max(s.score,360+min(5,invasionCount)*40);s.speedPower=max(s.speedPower,3f)}
            }
        }
        if(raid.active){
            var damage=0f
            for(s in snakes)if(s.alive && distance2(s.x,s.y,raid.x,raid.y)<165f*165f){
                val hit=dt*(if(s.boosting)9f else 4f)
                damage+=hit;if(s===player)raid.contribution+=hit
            }
            raid.hp=(raid.hp-damage).coerceAtLeast(0f)
            if(raid.hp<=0f){raid.active=false;raid.next=elapsed+90f
                if(raid.contribution>=5f){raid.victories++;food.add(Orb(raid.x,raid.y,10,power=Power.MEGA,treasure=true));repeat(12){i->val angle=i*PI.toFloat()/6;food.add(Orb(raid.x+cos(angle)*65f,raid.y+sin(angle)*65f,i,value=8))}}
            }
        }else if(elapsed>=raid.next){raid.active=true;raid.hp=100f;raid.contribution=0f}
        if(worldClock>=.25f){
            val tick=worldClock.coerceAtMost(.5f);worldClock=0f
            for(t in territories){
                val counts=IntArray(3)
                for(s in snakes)if(s.alive && !s.boss && !s.invader && distance2(s.x,s.y,t.x,t.y)<105f*105f)counts[Domination.clan(s.id)]++
                val winner=counts.indices.maxByOrNull{counts[it]}?:0
                if(counts[winner]>0 && counts.count{it==counts[winner]}==1 && t.owner!=winner){
                    if(t.challenger!=winner){t.challenger=winner;t.progress=0f}
                    t.progress+=tick
                    if(t.progress>=3f){t.owner=winner;t.progress=0f;t.challenger=-1;if(winner==0 && distance2(player.x,player.y,t.x,t.y)<105f*105f){captured++;player.score+=40}}
                }else{t.progress=(t.progress-tick).coerceAtLeast(0f)}
            }
            for(c in crystals){
                if(c.hp==0){if(elapsed>=c.ready)c.hp=3;continue}
                if(player.boosting && distance2(player.x,player.y,c.x,c.y)<70f*70f){c.hp--;if(c.hp==0){destroyed++;c.ready=elapsed+40f;repeat(5){i->food.add(Orb(c.x+i*8,c.y,i,value=4))}}}
            }
        }
        if(companion>=0){
            val tx=player.x-cos(player.angle)*42f;val ty=player.y-sin(player.angle)*42f
            val k=(dt*7f).coerceAtMost(1f)
            if(distance2(petX,petY,tx,ty)>400f*400f){petX=tx;petY=ty}else{petX+=(tx-petX)*k;petY+=(ty-petY)*k}
            petClock+=dt
            if(petClock>=.30f){petClock=0f
                val o=food.firstOrNull{!it.eaten && it.power==Power.FOOD && distance2(petX,petY,it.x,it.y)<42f*42f}
                if(o!=null){o.eaten=true;player.score+=2*o.value;collectedFood+=o.value;companionFood+=o.value;player.consumeVisual(elapsed,o);val stage=evolutionStage;if(stage>evolvedStage){evolvedStage=stage;if(stage>=5)player.magnet=max(player.magnet,8f);if(stage>=7)player.shield=max(player.shield,5f);if(stage>=8)player.mega=max(player.mega,6f)}}
            }
        }
    }
    val evolutionFood:Int get()=collectedFood+if(mode==RunMode.DRAGON_WARS)2000 else 0
    val evolutionStage:Int get()=Evolution.stage(evolutionFood)
    val wave:Int get()=if(mode==RunMode.SURVIVAL)(1+elapsed.toInt()/30).coerceAtMost(6) else 1
    val consumeFx=ArrayList<ConsumeFx>(32)
    val defeatFx=ArrayList<DefeatFx>(16)
    val portals:List<Portal> = if(legendary && !practice && !royale)listOf(Portal(worldSize*.23f,worldSize*.38f,1),Portal(worldSize*.77f,worldSize*.62f,0),Portal(worldSize*.28f,worldSize*.77f,3),Portal(worldSize*.72f,worldSize*.23f,2))else emptyList()
    val vault=Point(worldSize*.83f,worldSize*.83f)
    var vaultFound=false
        private set
    var combo=0
        private set
    private var lastKill=-100f
    private var feedStart=-100f
    private var feedCount=0
    var frenzyUntil=0f
        private set
    var lastRival=-1
        private set
    var eventKind=0
        private set
    var portalCount=0
        private set
    var abilityAt=-100f
        private set
    private val drifting=ArrayList<Orb>(12)
    var eventCount=0
        private set
    private var nextEvent=18f
    var abilityCooldown=0f
        private set
    fun activateAbility():Boolean {
        if(finished || evolutionStage<5 || abilityCooldown>0f)return false
        abilityAt=elapsed
        if(domination && hybrid in 0..5){when(hybrid){0->{player.shield=max(player.shield,4f);player.speedPower=max(player.speedPower,6f)};1->{player.speedPower=max(player.speedPower,8f);player.magnet=max(player.magnet,5f)};2->{player.mega=max(player.mega,5f);player.doublePoints=max(player.doublePoints,6f)};3->{player.shield=max(player.shield,7f);player.magnet=max(player.magnet,5f)};4->{player.mega=max(player.mega,7f);player.shield=max(player.shield,3f)};5->{player.speedPower=max(player.speedPower,7f);player.shield=max(player.shield,4f)}};flightUntil=elapsed+2f;abilityCooldown=32f;return true}
        if(domination && lineage==Lineage.WYVERN)flightUntil=elapsed+2f
        if(lineage==Lineage.HYDRA){player.shield=max(player.shield,6f);player.magnet=max(player.magnet,10f);abilityCooldown=32f;return true}
        if(lineage==Lineage.WYVERN){player.speedPower=max(player.speedPower,10f);player.mega=max(player.mega,3f);abilityCooldown=24f;return true}
        when(dragon){0->player.speedPower=max(player.speedPower,8f);1->player.shield=max(player.shield,6f);2->player.speedPower=max(player.speedPower,12f);3->player.shield=max(player.shield,9f);4->player.doublePoints=max(player.doublePoints,14f);5->player.mega=max(player.mega,8f);else->player.magnet=max(player.magnet,10f)}
        abilityCooldown=30f;return true
    }
    private class Segment(var owner: Snake, var x: Float, var y: Float)
    private val segmentPool = ArrayList<Segment>()
    private var segmentUsed = 0
    private val offsets = floatArrayOf(0f, .55f, -.55f, 1.1f, -1.1f, 1.7f, -1.7f, 2.7f, -2.7f)
    private val deaths = LinkedHashMap<Snake, Snake?>()
    init { require(worldSize in 2800f..5600f && participantCount in 2..100) }
    private val gridSize = ceil(worldSize/CELL).toInt()
    private val targetFood = (2100f * worldSize * worldSize / (SIZE*SIZE)).toInt()
    private val segments = Array(gridSize * gridSize) { ArrayList<Segment>() }
    private val foodGrid = Array(gridSize * gridSize) { ArrayList<Orb>() }
    val snakes = ArrayList<Snake>()
    val food = ArrayList<Orb>()
    val player: Snake
    val assisted = friendly && difficulty == 0 && !royale && !practice
    val adaptiveEnabled=adaptive && assisted
    val specialsEnabled=specials && !practice
    // Assistance is explicit and bounded; it never raises difficulty over Easy.
    val relief:Float get()=if(adaptiveEnabled) (rescueCount*.25f).coerceIn(0f,.75f) else 0f
    var rescuesLeft = if(assisted) 3 else 0
        private set
    var rescueCount = 0
        private set
    val nearWall: Boolean get() = min(min(player.x,player.y),min(worldSize-player.x,worldSize-player.y)) < 125f
    val aliveCount: Int get() = snakes.count { it.alive }
    var bossKills=0
        private set
    var treasures=0
        private set
    var collectedFood=0
        private set
    private var evolvedStage=0
    val won: Boolean get() {
        if(practice || !player.alive)return false
        if(royale)return aliveCount==1
        if(mode==RunMode.ENDLESS)return false
        return NextLevel.goal(mode,chapter,collectedFood,player.kills,bossKills,treasures,player.score,elapsed)
    }
    val timedOut:Boolean get()=mode.seconds>0 && elapsed>=mode.seconds && !won
    val finished:Boolean get()=!player.alive || won || timedOut
    fun objectiveProgress()=NextLevel.progress(mode,chapter,collectedFood,player.kills,bossKills,treasures,player.score,elapsed)
    fun zoneActive()=theme!=8 || elapsed%8f>=3f
    private fun zoneAt(x:Float,y:Float)=hazards.firstOrNull{distance2(x,y,it.x,it.y)<it.radius*it.radius}
    private fun event() {
        if(practice || (!legendary && theme==0 && mode!=RunMode.TREASURE) || elapsed<nextEvent)return
        nextEvent+=if(mode==RunMode.TREASURE)10f else 22f
        val edge=safeInset+110f;val limit=worldSize-edge
        val angle=rng.nextFloat()*2f*PI.toFloat()
        val x=(player.x+cos(angle)*330f).coerceIn(edge,limit)
        val y=(player.y+sin(angle)*330f).coerceIn(edge,limit)
        eventKind=if(legendary)eventCount%4 else 0
        if(eventKind==0 || mode==RunMode.TREASURE)food.add(Orb(x,y,10,power=Power.MEGA,treasure=true))
        if(eventKind==1)repeat(5){i->food.add(Orb((x+i*16f).coerceIn(edge,limit),y,i+4,value=8))}
        if(eventKind==2){val orb=Orb(x,y,10,value=5,drift=1f);food.add(orb);if(drifting.size<12)drifting.add(orb)}
        if(eventKind==3)frenzyUntil=elapsed+8f
        repeat(24){i->val a=i*PI.toFloat()/12;val r=32f+(i%3)*16f;food.add(Orb((x+cos(a)*r).coerceIn(edge,limit),(y+sin(a)*r).coerceIn(edge,limit),i%12))}
        eventCount++
    }
    val safeInset: Float get() = if (royale) ((elapsed-35f)*(worldSize/SIZE)*8.5f).coerceIn(0f,worldSize/2-140f) else 0f
    val zoneStartsIn: Int get() = if(royale) ceil((35f-elapsed).coerceAtLeast(0f)).toInt() else 0
    var lastDeathCause = ""
        private set
    var elapsed = 0f
        private set
    private var respawnClock = 0f
    init {
        player = Snake(0, playerName, skin, worldSize / 2, worldSize / 2, -1.57f, if(assisted) 24 else 12)
        if(assisted) { player.shield=12f; player.magnet=6f }
        if(legendary && !practice && skill==1)player.magnet=max(player.magnet,8f)
        if(legendary && !practice && skill==2)player.shield=max(player.shield,5f)
        if(legendary && !practice && skill==3)player.speedPower=5f
        if(practice) player.shield=Float.POSITIVE_INFINITY
        if(mode==RunMode.DRAGON_WARS){player.score=220;player.shield=max(player.shield,8f);evolvedStage=5}
        if(connectedRun){player.x=worldSize*.25f;player.y=worldSize*.25f}
        petX=player.x;petY=player.y
        player.seedBody()
        snakes.add(player)
        for (i in 1 until participantCount) snakes.add(spawn(i))
        repeat(targetFood) { food.add(randomOrb()) }
        if(specialsEnabled) {
            val powers=listOf(Power.MAGNET,Power.SHIELD,Power.SPEED,Power.DOUBLE,Power.MEGA)
            for(i in powers.indices) {
                val angle=i*2f*PI.toFloat()/powers.size
                val radius=worldSize*.24f
                food.add(Orb(worldSize/2+cos(angle)*radius,worldSize/2+sin(angle)*radius,i,power=powers[i],cache=true))
            }
        }
    }
    private fun randomPos() = 260f + rng.nextFloat() * (worldSize - 520f)
    private fun spawn(id: Int): Snake {
        var x = randomPos()
        var y = randomPos()
        var best = -1f
        repeat(32) {
            val cx = randomPos(); val cy = randomPos()
            var clearance = Float.MAX_VALUE
            for (other in snakes) if (other.alive) {
                val headDistance=distance2(cx,cy,other.x,other.y)
                clearance = min(clearance,headDistance)
                val possibleReach=other.body.size*7f+sqrt(clearance)
                if(headDistance <= possibleReach*possibleReach) {
                    var i=0
                    for(p in other.body) { if(i++ % 3 == 0) clearance=min(clearance,distance2(cx,cy,p.x,p.y)) }
                }
            }
            if (clearance > best) { best = clearance; x = cx; y = cy }
        }
        val s = Snake(id, names[(id - 1) % names.size] + if (id > names.size) " " + ((id - 1) / names.size + 1) else "",
            1 + id % 11, x, y, rng.nextFloat() * 6.283185f, if(assisted) rng.nextInt(12,85) else rng.nextInt(16,150))
        if((specialsEnabled && difficulty>0 || mode==RunMode.BOSS_RUSH) && id==participantCount-1) { s.boss=true;s.score=if(mode==RunMode.BOSS_RUSH)240+bossKills*70 else if(legendary)420+theme*22 else 550 }
        if(mode==RunMode.DRAGON_WARS)s.score=220+rng.nextInt(140)
        if(domination && !practice && difficulty>0 && id==rivalId)s.score+=rivalStrength.coerceIn(0,200)
        if(s.boss && mode==RunMode.BOSS_RUSH){s.x=(player.x+360f).coerceIn(180f,worldSize-180f);s.y=(player.y+160f).coerceIn(180f,worldSize-180f);s.angle=atan2(player.y-s.y,player.x-s.x);s.desired=s.angle}
        s.seedBody()
        return s
    }
    private fun randomOrb(): Orb {
        val margin=safeInset+30f
        val span=(worldSize-2*margin).coerceAtLeast(1f)
        val power=when(rng.nextInt(320)){0,1->Power.MAGNET;2->Power.SHIELD;3->Power.SPEED;4->Power.DOUBLE;5->Power.MEGA;else->Power.FOOD}
        return Orb(margin+rng.nextFloat()*span,margin+rng.nextFloat()*span,rng.nextInt(12),power==Power.MAGNET,power=power,treasure=power==Power.MEGA)
    }
    private fun distance2(x: Float, y: Float, a: Float, b: Float): Float { val dx = x - a; val dy = y - b; return dx * dx + dy * dy }
    private fun index(v: Float) = (v / CELL).toInt().coerceIn(0, gridSize - 1)
    private fun bucket(x: Float, y: Float) = index(y) * gridSize + index(x)
    private inline fun nearby(x: Float, y: Float, range: Int = 1, action: (Int) -> Unit) {
        val cx = index(x); val cy = index(y)
        for (j in max(0, cy - range)..min(gridSize - 1, cy + range))
            for (i in max(0, cx - range)..min(gridSize - 1, cx + range)) action(j * gridSize + i)
    }
    private fun rebuild() {
        segments.forEach { it.clear() }
        foodGrid.forEach { it.clear() }
        segmentUsed = 0
        for (s in snakes) if (s.alive && s.shield <= 0f) {
            var bodyIndex=0
            for (p in s.body) {
                // Heads are resolved separately; skip the front of the neck.
                if (bodyIndex++ < 3) continue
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
                val d = distance2(s.x, s.y, o.x, o.y) * if (o.power!=Power.FOOD) .4f else if(legendary && o.value>1).32f else 1f
                if (d < best) { best = d; nearest = o }
            }
        }
        val target = nearest
        var aim = if (target != null) atan2(target.y - s.y, target.x - s.x) else s.desired + (rng.nextFloat() - .5f) * .9f
        // Four personalities: forager, hunter, opportunist and survivor.
        if (difficulty > 0 && (s.personality == 1 || s.personality == 2)) {
            var targetSnake: Snake? = null
            var bestTarget = 440f * 440f
            for (other in snakes) if (other !== s && other.alive && other.shield <= 0f && !team(s,other)) {
                val d = distance2(s.x,s.y,other.x,other.y)
                if (d < bestTarget && (s.personality == 1 || other.score < s.score)) {
                    bestTarget = d; targetSnake = other
                }
            }
            val enemy = targetSnake
            if (enemy != null) {
                val lead = if (difficulty == 2) 125f else 70f
                val distance=sqrt(bestTarget)
                if(difficulty==2 && s.score>enemy.score*1.35f && distance<260f && s.length>=24) {
                    // Orbit around smaller opponents; tangent plus radial correction.
                    val radial=atan2(s.y-enemy.y,s.x-enemy.x)
                    val targetRadius=(85f+enemy.radius*2).coerceAtMost(160f)
                    aim=radial+s.orbitDirection*PI.toFloat()/2f+s.orbitDirection*((distance-targetRadius)/targetRadius).coerceIn(-.8f,.8f)
                } else {
                    val interceptX=enemy.x+cos(enemy.angle)*lead
                    val interceptY=enemy.y+sin(enemy.angle)*lead
                    aim=atan2(interceptY-s.y,interceptX-s.x)
                }
            }
        }
        if(legendary && difficulty>0 && s.id==rivalId && player.alive && player.shield<=0f && distance2(s.x,s.y,player.x,player.y)<550f*550f)aim=atan2(player.y+sin(player.angle)*70f-s.y,player.x+cos(player.angle)*70f-s.x)
        if(legendary && difficulty>0 && s.personality==3 && player.score>s.score*1.6f && distance2(s.x,s.y,player.x,player.y)<210f*210f)aim=atan2(s.y-player.y,s.x-player.x)
        if(clanRun && s.invader && player.alive && distance2(s.x,s.y,player.x,player.y)<650f*650f)aim=atan2(player.y+sin(player.angle)*45f-s.y,player.x+cos(player.angle)*45f-s.x)
        else if(clanRun && raid.active && distance2(s.x,s.y,raid.x,raid.y)<650f*650f){val dist=sqrt(distance2(s.x,s.y,raid.x,raid.y));aim=if(dist<125f)atan2(s.y-raid.y,s.x-raid.x)+s.orbitDirection*PI.toFloat()/2f else atan2(raid.y-s.y,raid.x-s.x)}
        else if(clanRun && s.personality==1 && territories.isNotEmpty()){val t=territories.minByOrNull{distance2(s.x,s.y,it.x,it.y)};if(t!=null && t.owner!=Domination.clan(s.id) && distance2(s.x,s.y,t.x,t.y)<400f*400f)aim=atan2(t.y-s.y,t.x-s.x)}
        // Relaxed competitors still race for food, but avoid crowding a young player.
        if(assisted && distance2(s.x,s.y,player.x,player.y)<(110f+relief*140f).pow(2)) {
            aim=atan2(s.y-player.y,s.x-player.x)
        }
        val border = safeInset
        if (s.x < border + 180 || s.y < border + 180 || s.x > worldSize - border - 180 || s.y > worldSize - border - 180)
            aim = atan2(worldSize / 2 - s.y, worldSize / 2 - s.x)
        val probe = if (difficulty == 0) 48f else if (difficulty == 1) 90f else 135f
        var bestAngle = aim
        var bestCost = Float.MAX_VALUE
        for (offset in offsets) {
            val a = aim + offset
            val px = s.x + cos(a) * probe
            val py = s.y + sin(a) * probe
            var cost = abs(offset) * 30f + abs(wrap(a - s.angle)) * 12f
            if (px < border+65 || py < border+65 || px > worldSize-border-65 || py > worldSize-border-65) cost += 2000f
            nearby(px, py) { k ->
                for (p in segments[k]) if (p.owner !== s && p.owner.alive) {
                    val d = distance2(px, py, p.x, p.y)
                    if (d < 65f * 65f) cost += (65f - sqrt(d)) * (if (s.personality == 3) 4f else 2f)
                }
            }
            // Check the near part of the predicted path as well as its end.
            val nx=s.x+cos(a)*probe*.5f;val ny=s.y+sin(a)*probe*.5f
            nearby(nx,ny) { k ->
                for(p in segments[k]) if(p.owner!==s && p.owner.alive) {
                    val d=distance2(nx,ny,p.x,p.y)
                    if(d<40f*40f) cost+=(40f-sqrt(d))*5f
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
        if (finished) return
        elapsed += dt
        consumeFx.removeAll { elapsed-it.born>.45f }
        defeatFx.removeAll { elapsed-it.born>.48f }
        event()
        if(legendary){
            if(clanRun && elapsed>=120f && eventCount%5==4 && !raid.active && raid.next>elapsed+20f)raid.next=elapsed+20f
            if(elapsed-lastKill>8f)combo=0
            drifting.removeAll{it.eaten}
            val lo=safeInset+30f;val hi=worldSize-lo
            for(o in drifting){o.x=(o.x+cos(elapsed*1.4f+o.color)*38f*dt).coerceIn(lo,hi);o.y=(o.y+sin(elapsed*1.4f+o.color)*38f*dt).coerceIn(lo,hi)}
            if(!practice && !royale && !vaultFound && distance2(player.x,player.y,vault.x,vault.y)<90f*90f){
                vaultFound=true;food.add(Orb(vault.x,vault.y,10,power=Power.MEGA,treasure=true))
                repeat(12){i->val angle=i*PI.toFloat()/6;food.add(Orb(vault.x+cos(angle)*55f,vault.y+sin(angle)*55f,i,value=4))}
            }
        }
        worldSystems(dt)
        abilityCooldown=(abilityCooldown-dt).coerceAtLeast(0f)
        if(practice) player.shield=Float.POSITIVE_INFINITY
        rebuild()
        for (s in snakes) if (s.alive) {
            s.shield = (s.shield - dt).coerceAtLeast(0f)
            if (s !== player) ai(s, dt)
            if(s.boss){
                val old=s.bossPhase;s.bossAge+=dt;val cycle=(s.bossAge*(if(legendary)1f+theme%4*.08f else 1f))%14f
                s.bossPhase=if(cycle<7f)0 else if(cycle<9f)1 else if(cycle<12f)2 else 3
                if(s.bossPhase==1){if(old!=1)s.bossAim=atan2(player.y-s.y,player.x-s.x);s.desired=s.bossAim;s.boosting=false}
                if(s.bossPhase==2){s.desired=s.bossAim;s.boosting=s.score>12;if(legendary && old!=2){when(theme%4){0->s.speedPower=max(s.speedPower,2f);1->s.magnet=max(s.magnet,3f);2->s.doublePoints=max(s.doublePoints,3f);else->s.speedPower=max(s.speedPower,1f)}}}
                if(s.bossPhase==3){s.boosting=false;if(legendary && old!=3 && theme%4==3)s.shield=max(s.shield,.6f)}
            }
            val zone=zoneAt(s.x,s.y)
            val terrainTheme=zone?.theme?:themeAt(s.x,s.y)
            val turn = (if (s === player) 5.3f else 3.2f + difficulty * .6f)*(if(s===player && evolutionStage>=5 && lineage==Lineage.WYVERN)1.22f else 1f)*(if(terrainTheme==7 && zone!=null).48f else 1f)
            s.angle += wrap(s.desired - s.angle).coerceIn(-turn * dt, turn * dt)
            val boost = s.boosting && s.score > 12
            val speed = (if (boost) { if((assisted || practice) && s===player) 245f else 300f } else if (s === player) { if(assisted || practice) 154f else 172f } else if(assisted) 138f-relief*24f else 148f + 11f * difficulty) * if(s.speedPower>0f) 1.30f else 1f
            val terrain=if(zone==null)1f else when(terrainTheme){1->.64f;5->1.12f;6->.72f;7->1.18f;8->if(elapsed%8f>=3f).58f else 1f;10->1.15f;else->1f}
            val branchSpeed=if(s===player && evolutionStage>=5)when(lineage){Lineage.HYDRA->.91f;Lineage.WYVERN->1.08f;else->1f}else 1f
            val waveSpeed=if(s!==player && mode==RunMode.SURVIVAL)1f+(wave-1)*.075f else 1f
            val bossSpeed=if(s.boss)when(s.bossPhase){1->.45f;2->if(legendary)1.12f+theme%4*.08f else 1.12f;3->.65f;else->1f}else 1f
            val velocity=speed*terrain*branchSpeed*waveSpeed*bossSpeed*(if(clanRun && Domination.night(elapsed) && s.boosting)1.06f else 1f)
            s.x += cos(s.angle)*velocity*dt;s.y+=sin(s.angle)*velocity*dt
            if(zone!=null){
                if(terrainTheme==2){s.x+=cos(zone.x*.001f)*65f*dt;s.y+=sin(zone.y*.001f)*65f*dt}
                if(terrainTheme==3){val dx=zone.x-s.x;val dy=zone.y-s.y;val d=hypot(dx,dy).coerceAtLeast(1f);s.x+=dx/d*75f*dt;s.y+=dy/d*75f*dt}
                if(terrainTheme==4 && s.shield<.12f)s.shield=.12f
                if(terrainTheme==9)s.magnet=max(s.magnet,.25f)
                if(terrainTheme==10)s.doublePoints=max(s.doublePoints,.25f)
            }
            if(portals.isNotEmpty() && elapsed>=s.portalReady){
                val entrance=portals.firstOrNull{distance2(s.x,s.y,it.x,it.y)<36f*36f}
                if(entrance!=null){val exit=portals[entrance.destination];s.x=exit.x;s.y=exit.y;s.portalReady=elapsed+6f;s.shield=max(s.shield,1.25f);s.seedBody();if(s===player)portalCount++}
            }
            val first = s.body.firstOrNull()
            if (first == null || distance2(s.x, s.y, first.x, first.y) >= 49f) s.body.addFirst(Point(s.x, s.y))
            while (s.body.size > s.length) s.body.removeLast()
            s.magnet = (s.magnet - dt).coerceAtLeast(0f)
            s.mega=(s.mega-dt).coerceAtLeast(0f)
            s.speedPower=(s.speedPower-dt).coerceAtLeast(0f)
            s.doublePoints=(s.doublePoints-dt).coerceAtLeast(0f)
            if (boost) {
                s.boostCost += dt * (if((assisted || practice) && s===player) 2.5f else 5f)*(if(s===player && evolutionStage>=5 && lineage==Lineage.WYVERN)1.35f else 1f)
                if (s.boostCost >= 1f) {
                    s.score--; s.boostCost -= 1f
                    val tail = s.body.lastOrNull()
                    if (tail != null && rng.nextBoolean()) food.add(Orb(tail.x, tail.y, s.skin))
                }
            }
            val reach=if(s===player && evolutionStage>=5 && lineage==Lineage.HYDRA)max(s.reach,42f) else s.reach
            nearby(s.x,s.y,ceil(reach/CELL).toInt()) { k ->
                for(o in foodGrid[k]) if(!o.eaten) {
                    val d2=distance2(s.x,s.y,o.x,o.y)
                    if(d2>reach*reach) continue
                    val bite=s.radius+9f
                    if(o.power==Power.FOOD && d2>bite*bite && dt<=.1f) {
                        val d=sqrt(d2).coerceAtLeast(.01f)
                        val pull=min(d,dt*(if(s.mega>0f) 650f else 420f))
                        o.x+=(s.x-o.x)*pull/d;o.y+=(s.y-o.y)*pull/d
                        continue
                    }
                    o.eaten=true
                    s.consumeVisual(elapsed,o)
                    if(s===player){if(consumeFx.size>=32)consumeFx.removeAt(0);consumeFx.add(ConsumeFx(o.x,o.y,o.color,elapsed,o.remains,o.power,o.treasure))}
                    when(o.power) {
                        Power.FOOD -> { s.score+=o.value*(if(s.doublePoints>0f || legendary && s===player && elapsed<frenzyUntil) 4 else 2); if(s===player){collectedFood+=o.value;if(legendary && !practice){if(elapsed-feedStart>3f){feedStart=elapsed;feedCount=0};feedCount+=o.value;if(feedCount>=18){frenzyUntil=max(frenzyUntil,elapsed+5f);feedCount=0;feedStart=elapsed}};val stage=evolutionStage;if(stage>evolvedStage){evolvedStage=stage;if(stage>=5)s.magnet=max(s.magnet,8f);if(stage==7)s.shield=max(s.shield,5f);if(stage==8)s.mega=max(s.mega,6f)}} }
                        Power.MAGNET -> s.magnet=8f
                        Power.MEGA -> s.mega=6f
                        Power.SPEED -> s.speedPower=8f
                        Power.SHIELD -> s.shield=max(s.shield,5f)
                        Power.DOUBLE -> s.doublePoints=12f
                    }
                    if(o.power!=Power.FOOD) { s.lastPower=o.power;s.pickups++;if(s===player && o.treasure) treasures++ }
                }
            }
        }
        // Resolve against one pre-movement body snapshot so iteration order does not decide deaths.
        deaths.clear()
        for (s in snakes) if (s.alive) {
            val limit = safeInset + s.radius
            if (s.x < limit || s.y < limit || s.x > worldSize - limit || s.y > worldSize - limit) {
                deaths[s] = null; continue
            }
            if (s.shield > 0f || s===player && elapsed<flightUntil) continue
            var killer: Snake? = null
            nearby(s.x, s.y) { k ->
                for (p in segments[k]) if (p.owner !== s && p.owner.alive && p.owner.shield <= 0f && !team(s,p.owner) && !(p.owner===player && elapsed<flightUntil)) {
                    val r = (s.radius + p.owner.radius) * .84f
                    if (distance2(s.x, s.y, p.x, p.y) < r * r) { killer = p.owner; break }
                }
            }
            if (killer != null) deaths[s] = killer
        }
        for (i in snakes.indices) {
            val a = snakes[i]
            if (!a.alive || a.shield > 0f || a===player && elapsed<flightUntil) continue
            for (j in i + 1 until snakes.size) {
                val b = snakes[j]
                if (!b.alive || b.shield > 0f || team(a,b) || b===player && elapsed<flightUntil) continue
                val r = (a.radius + b.radius) * .75f
                if (distance2(a.x, a.y, b.x, b.y) < r * r) {
                    if (a.score > b.score) deaths.putIfAbsent(b, a)
                    else if (b.score > a.score) deaths.putIfAbsent(a, b)
                    else { deaths.putIfAbsent(a, b); deaths.putIfAbsent(b, a) }
                }
            }
        }
        if((practice || (assisted && rescuesLeft>0)) && deaths.containsKey(player)) {
            deaths.remove(player)
            if(!practice) rescuesLeft--
            rescueCount++
            // Keep score and length; move back inside the border and face the centre.
            val margin=player.radius+60f
            player.x=player.x.coerceIn(margin,worldSize-margin)
            player.y=player.y.coerceIn(margin,worldSize-margin)
            val dx=worldSize/2-player.x;val dy=worldSize/2-player.y
            player.angle=if(abs(dx)+abs(dy)>1f) atan2(dy,dx) else player.angle+PI.toFloat()/2f
            player.desired=player.angle
            player.shield=if(practice) Float.POSITIVE_INFINITY else 6f+relief*4f
            player.boosting=false
            // Preserve the existing trail; remove only points outside the arena.
            player.body.removeAll { it.x<0f || it.y<0f || it.x>worldSize || it.y>worldSize }
        }
        for ((s, killer) in deaths) {
            s.alive = false
            if (s === player) lastDeathCause = if (killer != null) "Eliminated by "+killer.name else if(royale && safeInset > 0) "Outside the safe zone" else "Hit the arena border"
            if (killer != null) killer.kills++
            if(legendary && killer===player){combo=if(elapsed-lastKill<=8f)combo+1 else 1;lastKill=elapsed;if(combo>1)player.score+=10*(LegendaryRules.comboMultiplier(combo)-1);if(s.id==rivalId)player.score+=50}
            if(legendary && s===player && killer!=null)lastRival=killer.id
            if(s.invader && killer===player)food.add(Orb(s.x,s.y,10,power=Power.MEGA,treasure=true))
            if(s.boss && killer===player){bossKills++;food.add(Orb(s.x,s.y,10,power=Power.MEGA,treasure=true))}
            if(defeatFx.size>=16)defeatFx.removeAt(0)
            defeatFx.add(DefeatFx(s.x,s.y,s.skin,elapsed))
            food.add(Orb(s.x, s.y, s.skin, remains=true))
            for ((i, p) in s.body.withIndex()) if (i % 2 == 0) food.add(Orb(p.x, p.y, s.skin, remains=true))
        }
        food.removeAll { it.eaten }
        if(royale && safeInset>0f) { val z=safeInset;food.removeAll { it.x<z || it.y<z || it.x>worldSize-z || it.y>worldSize-z };drifting.removeAll{it.x<z || it.y<z || it.x>worldSize-z || it.y>worldSize-z} }
        val safeFood=if(royale) max(120,(targetFood*(1f-2f*safeInset/worldSize).pow(2)).toInt()) else targetFood
        while (food.size < safeFood) food.add(randomOrb())
        // Cap food even after chains of large deaths.
        if (food.size > targetFood*2) {val cut=food.size-targetFood*2;for(i in 0 until cut)if(food[i].drift!=0f)drifting.remove(food[i]);food.subList(0,cut).clear()}
        respawnClock += dt
        if (respawnClock >= 1f) {
            respawnClock = 0f
            if (!royale) {
                var count=0
                for(i in 1 until snakes.size) if(!snakes[i].alive) { snakes[i]=spawn(i);if(++count>=8)break }
            }
        }
    }
    fun leaderboard(): List<Snake> = snakes.filter { it.alive }.sortedByDescending { it.score }
}
