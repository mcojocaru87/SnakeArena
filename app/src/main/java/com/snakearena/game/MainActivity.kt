package com.snakearena.game

import android.app.Activity
import android.app.AlertDialog
import android.content.Context
import android.graphics.*
import android.os.Bundle
import android.content.Intent
import android.net.Uri
import kotlin.random.Random
import android.view.*
import android.widget.EditText
import kotlin.math.*

class MainActivity : Activity() {
    private lateinit var game: GameView
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        window.decorView.systemUiVisibility = 5894
        game = GameView(this)
        setContentView(game)
    }
    @Deprecated("Legacy navigation") override fun onBackPressed() { game.back() }
    override fun onPause() { super.onPause(); game.suspendGame() }
    override fun onDestroy() { game.dispose(); super.onDestroy() }
    @Deprecated("Legacy document picker") override fun onActivityResult(requestCode:Int,resultCode:Int,data:Intent?) {
        super.onActivityResult(requestCode,resultCode,data)
        if(resultCode==RESULT_OK) data?.data?.let { game.backupResult(requestCode,it) }
    }
    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus) window.decorView.systemUiVisibility = 5894
    }
}

private class GameView(private val host: Activity) : View(host) {
    private val profilePrefs=host.getSharedPreferences("arena_profiles",Context.MODE_PRIVATE)
    private var profile=profilePrefs.getInt("active",0).coerceIn(0,2)
    private fun profileFile(i:Int)=host.getSharedPreferences(if(i==0) "arena" else "arena_profile_"+i,Context.MODE_PRIVATE)
    private var prefs=profileFile(profile)
    private val progressDb=ProgressDb(host)
    private var progress=progressDb.load(profile,prefs.getInt("xp",0),prefs.getInt("theme",0))
    private var legendarySkin=prefs.getInt("legendarySkin",0).let{if(LegendaryRules.skinUnlocked(it,progress))it else 0}
    private var matchId=java.util.UUID.randomUUID().toString()
    private var runCoins=0
    private var lastStage=0
    private var adaptive=prefs.getBoolean("adaptive",false)
    private var specials=prefs.getBoolean("specials",false)
    private var smartCamera=prefs.getBoolean("camera",false)
    private var customColor=prefs.getInt("customColor",3).coerceIn(0,7)
    private var customAccent=prefs.getInt("customAccent",1).coerceIn(0,7)
    private var customEyes=prefs.getInt("customEyes",0).coerceIn(0,2)
    private var customHat=prefs.getInt("customHat",0).coerceIn(0,2)
    private var polishOpen=false
    private var musicEnabled=prefs.getBoolean("music",false)
    private var batterySaver=prefs.getBoolean("battery",false)
    private var rightBoost=prefs.getBoolean("rightBoost",false)
    private var sensitivity=prefs.getInt("sensitivity",1).coerceIn(0,2)
    private val audio=GameAudio()
    private var recordAtStart=0
    private var recordCelebrated=false
    private var lastFood=0
    private var lastFoodSound=0f
    private var lastBoostSound=false
    private val boostX:Float get()=if(rightBoost)w-58f else 58f
    private var extrasOpen=false
    private var designerOpen=false
    private var camX=0f
    private var camY=0f
    private val fxPath=Path()
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val art=PremiumArt()
    private val ultimateScene=UltimateScene()
    private var renderTier=2
    private var nextQualityCheck=0f
    private var shownPage=-1
    private var pageChangedAt=0L
    private val polishArt=VisualPolish()
    private var premiumPage=0
    private var galleryIndex=0
    private var galleryReturn=0
    private var evolutionFxUntil=0f
    private var lobbyStart=System.nanoTime()
    private val path = Path()
    private val skins = intArrayOf(0xFFFFC64D.toInt(), 0xFF52D8F4.toInt(), 0xFF9EEB59.toInt(), 0xFFF86FAD.toInt(), 0xFFA890FF.toInt(), 0xFFFF7755.toInt(), 0xFF76F5C6.toInt(), 0xFFDCE4FF.toInt(),0xFFFF4E78.toInt(),0xFF49A5FF.toInt(),0xFFFFE870.toInt(),0xFFCE8BFF.toInt(),0xFFFF8EC7.toInt(),0xFFEACDFF.toInt(),0xFFFFE6A1.toInt(),0xFFFA80B0.toInt())
    private val dark = 0xFF141522.toInt()
    private val panel = 0xFF22263B.toInt()
    private val white = 0xFFF4F4FF.toInt()
    private val muted = 0xFFADB3D0.toInt()
    private var name = prefs.getString("name", "YOU") ?: "YOU"
    private var xp = prefs.getInt("xp",0).coerceAtLeast(0)
    private val level: Int get() = 1+xp/250
    private val classicUnlocked: Int get() = (8+(level-1)/2).coerceAtMost(12)
    private fun skinAvailable(i:Int)=i in skins.indices && (i<classicUnlocked || i>=12)
    private val unlocked: Int get() = classicUnlocked+4
    private var skin = prefs.getInt("skin",0).let { if(skinAvailable(it)) it else 0 }
    private var themeIndex=prefs.getInt("theme",0).coerceIn(0,Evolution.arenas.lastIndex).let { if(progress.arenas and (1 shl it)!=0) it else 0 }
    private var romanian=prefs.getBoolean("romanian",true)
    private var practice=prefs.getBoolean("practice",false)
    private var runMode=RunMode.from(prefs.getInt("mode",RunMode.legacy(prefs.getBoolean("royale",false),practice).ordinal))
    private var lineage=Lineage.from(prefs.getInt("lineage",0))
    private var modeReturn=0
    private var hatchFxStart=0L
    private var giftFxStart=0L
    private var giftAmount=0
    private var resultFxStart=0L
    private var lastEventCount=0
    private var lastInvasionCount=0
    private var lastPortalCount=0
    private var lastSwallowSound=-100f
    private val themeNames get()=if(romanian) Evolution.arenasRo else Evolution.arenas
    private val themeBg=intArrayOf(0xFF141522.toInt(),0xFF40243F.toInt(),0xFF0B3044.toInt(),0xFF101127.toInt(),0xFF17362E.toInt(),0xFF45321E.toInt(),0xFF263B20.toInt(),0xFF183D58.toInt(),0xFF421C20.toInt(),0xFF302247.toInt(),0xFF3B3018.toInt())
    private val themeGrid=intArrayOf(0xFF242638.toInt(),0xFF5F365A.toInt(),0xFF15516A.toInt(),0xFF282C4E.toInt(),0xFF285344.toInt(),0xFF725335.toInt(),0xFF46613D.toInt(),0xFF366781.toInt(),0xFF773A28.toInt(),0xFF68467D.toInt(),0xFF796334.toInt())
    private val rainbow=floatArrayOf(0f,0f,0f)
    private val pastel=intArrayOf(0xFFFF8DBD.toInt(),0xFFBBA3FF.toInt(),0xFF92E8FF.toInt(),0xFFFFE5A0.toInt())
    private var sizeIndex = prefs.getInt("size",1).coerceIn(0,2)
    private var countIndex = prefs.getInt("count",2).coerceIn(0,2)
    private var quality = prefs.getBoolean("quality",true)
    private var fpsDisplay = prefs.getBoolean("fps",false)
    private var customOpen = false
    private var skinsOpen = false
    private var showHelp = false
    private var achievementsOpen = false
    private var podiums = prefs.getInt("podiums",0)
    private var bestPlace = prefs.getInt("bestPlace",101)
    private var runBestPlace = 101
    private val badgeTitles=arrayOf("LITTLE EXPLORER","GROWING FAST","GIANT SNAKE","SURVIVOR","TOP OF THE ARENA","ROYAL CHAMPION")
    private val badgeHints=arrayOf("Survive 30 seconds","Reach 250 score","Reach 500 score","Survive 120 seconds","Reach rank 1","Win a Battle Royale")
    private fun badges()=booleanArrayOf(bestTime>=30,record>=250,record>=500,bestTime>=120,bestPlace==1,wins>=1)
    fun back() {
        when {
            premiumPage==13 -> premiumPage=12
            premiumPage==12 -> premiumPage=10
            premiumPage==11 -> premiumPage=10
            premiumPage==10 -> premiumPage=0
            premiumPage==9 -> premiumPage=1
            premiumPage in 7..8 -> premiumPage=modeReturn
            premiumPage in 5..6 -> premiumPage=galleryReturn
            premiumPage!=0 -> premiumPage=0
            polishOpen -> polishOpen=false
            designerOpen -> designerOpen=false
            extrasOpen -> extrasOpen=false
            achievementsOpen -> achievementsOpen=false
            statsOpen -> statsOpen=false
            customOpen -> customOpen=false
            skinsOpen -> skinsOpen=false
            showHelp -> showHelp=false
            game==null -> { host.finish();return }
            paused || game?.player?.alive==false || game?.finished==true -> home()
            else -> suspendGame()
        }
        invalidate()
    }
    private var runXp = 0
    private var previousPickups=0
    private var previousRescues=0
    private var flashMessage=""
    private var cameraZoom=.82f
    private var fps=60f
    private val sizes=floatArrayOf(2800f,4200f,5600f)
    private val counts=intArrayOf(25,50,100)
    private val skinNames=arrayOf("Gold","Ice","Lime","Candy","Amethyst","Flame","Mint","Pearl","Ruby","Ocean","Solar","Galaxy","Rainbow","Unicorn","Glitter","Custom")
    private var difficulty = prefs.getInt("difficulty", 0).coerceIn(0, 2)
    private var record = prefs.getInt("record", 0)
    private var royale = runMode==RunMode.ROYALE
    private var sound = prefs.getBoolean("sound", true)
    init { practice=runMode==RunMode.PRACTICE }
    private var haptics = prefs.getBoolean("haptics", true)
    private var gamesPlayed = prefs.getInt("games", 0)
    private var totalKills = prefs.getInt("kills", 0)
    private var wins = prefs.getInt("wins", 0)
    private var bestKills = prefs.getInt("bestKills", 0)
    private var bestTime = prefs.getInt("bestTime", 0)
    private var finalized = false
    private var previousKills = 0
    private var previousMagnet = 0f
    private var flashUntil = 0f
    private var statsOpen = false
    private var lastScore = 0
    private val fxRandom = Random(197)
    private data class Spark(var x:Float,var y:Float,var vx:Float,var vy:Float,var life:Float,val color:Int)
    private val sparks = ArrayList<Spark>()
    private val heavy = Typeface.create("sans-serif", Typeface.BOLD)
    private val regular = Typeface.create("sans-serif", Typeface.NORMAL)
    private val eyeSides = floatArrayOf(-1f,1f)
    fun dispose() { audio.release();progressDb.close();art.release();polishArt.release();ultimateScene.release() }
    private var game: Arena? = null
    private var paused = false
    private var lastTime = 0L
    private var accumulator = 0f
    private var steerId = -1
    private var boostId = -1
    private var originX = 0f
    private var originY = 0f
    private var pointerX = 0f
    private var pointerY = 0f
    private var rank = emptyList<Snake>()
    private var nextRank = 0f
    private var s = 1f
    private var w = 360f
    private var h = 720f
    private val modes = arrayOf("EASY", "MEDIUM", "HARD")
    init { isFocusable = true; isClickable = true }
    fun suspendGame() {
        if (game?.finished == false) paused = true
        persistRecord()
        audio.silence()
        releaseControls(); lastTime = 0L; invalidate()
    }
    private fun releaseControls() { steerId = -1; boostId = -1; game?.player?.boosting = false }
    private fun saveOptions() { prefs.edit().putString("name", name).putInt("skin", skin).putInt("difficulty", difficulty).putBoolean("royale", royale).putBoolean("sound", sound).putBoolean("haptics", haptics).putInt("size",sizeIndex).putInt("count",countIndex).putBoolean("quality",quality).putBoolean("fps",fpsDisplay).putInt("theme",themeIndex).putBoolean("romanian",romanian).putBoolean("practice",practice).putInt("mode",runMode.ordinal).putInt("lineage",lineage.ordinal).putInt("legendarySkin",legendarySkin).putBoolean("adaptive",adaptive).putBoolean("specials",specials).putBoolean("camera",smartCamera).putInt("customColor",customColor).putInt("customAccent",customAccent).putInt("customEyes",customEyes).putInt("customHat",customHat).putBoolean("music",musicEnabled).putBoolean("battery",batterySaver).putBoolean("rightBoost",rightBoost).putInt("sensitivity",sensitivity).apply() }
    private fun chooseProfile() {
        saveOptions();persistRecord()
        val labels=Array(3){ i -> profileFile(i).getString("name",if(i==0) "Player 1" else "Player "+(i+1)) ?: "Player "+(i+1) }
        AlertDialog.Builder(host).setTitle(if(romanian) "Profil local" else "Local profile")
            .setSingleChoiceItems(labels,profile){ dialog,which ->
                switchProfile(which);dialog.dismiss()
            }.setNegativeButton(if(romanian) "Anulează" else "Cancel",null).show()
    }
    private fun switchProfile(index:Int,force:Boolean=false) {
        if(index==profile && !force)return
        profile=index.coerceIn(0,2);profilePrefs.edit().putInt("active",profile).apply()
        prefs=profileFile(profile)
        progress=progressDb.load(profile,prefs.getInt("xp",0),prefs.getInt("theme",0))
        legendarySkin=prefs.getInt("legendarySkin",0).let{if(LegendaryRules.skinUnlocked(it,progress))it else 0}
        name=prefs.getString("name","Player "+(profile+1)) ?: "YOU"
        xp=prefs.getInt("xp",0).coerceAtLeast(0)
        skin=prefs.getInt("skin",0).let{if(skinAvailable(it))it else 0}
        themeIndex=prefs.getInt("theme",0).coerceIn(0,Evolution.arenas.lastIndex).let { if(progress.arenas and (1 shl it)!=0) it else 0 }
        romanian=prefs.getBoolean("romanian",true)
        practice=prefs.getBoolean("practice",false)
        runMode=RunMode.from(prefs.getInt("mode",RunMode.legacy(prefs.getBoolean("royale",false),practice).ordinal));lineage=Lineage.from(prefs.getInt("lineage",0));practice=runMode==RunMode.PRACTICE;royale=runMode==RunMode.ROYALE
        difficulty=prefs.getInt("difficulty",0).coerceIn(0,2)
        sizeIndex=prefs.getInt("size",1).coerceIn(0,2)
        countIndex=prefs.getInt("count",2).coerceIn(0,2)
        quality=prefs.getBoolean("quality",true);fpsDisplay=prefs.getBoolean("fps",false)
        sound=prefs.getBoolean("sound",true);haptics=prefs.getBoolean("haptics",true)
        adaptive=prefs.getBoolean("adaptive",false);specials=prefs.getBoolean("specials",false);smartCamera=prefs.getBoolean("camera",false)
        customColor=prefs.getInt("customColor",3).coerceIn(0,7);customAccent=prefs.getInt("customAccent",1).coerceIn(0,7)
        customEyes=prefs.getInt("customEyes",0).coerceIn(0,2);customHat=prefs.getInt("customHat",0).coerceIn(0,2)
        musicEnabled=prefs.getBoolean("music",false);batterySaver=prefs.getBoolean("battery",false);rightBoost=prefs.getBoolean("rightBoost",false);sensitivity=prefs.getInt("sensitivity",1).coerceIn(0,2)
        record=prefs.getInt("record",0);gamesPlayed=prefs.getInt("games",0);totalKills=prefs.getInt("kills",0)
        wins=prefs.getInt("wins",0);bestKills=prefs.getInt("bestKills",0);bestTime=prefs.getInt("bestTime",0)
        podiums=prefs.getInt("podiums",0);bestPlace=prefs.getInt("bestPlace",101)
        invalidate()
    }
    private fun start() {
        if(runMode==RunMode.DRAGON_WARS && progress.bestStage<5){runMode=RunMode.ENDLESS;practice=false;royale=false}
        audio.silence();saveOptions(); releaseControls()
        matchId=java.util.UUID.randomUUID().toString();runCoins=0;lastStage=0;evolutionFxUntil=0f;lastEventCount=0;lastInvasionCount=0;lastPortalCount=0;resultFxStart=0L;lastSwallowSound=-100f
        game = Arena(if(practice) 0 else if(runMode==RunMode.BOSS_RUSH)max(1,difficulty) else difficulty, name, skin, royale = royale && !practice, worldSize=sizes[sizeIndex], participantCount=if(practice)25 else if(runMode==RunMode.BOSS_RUSH)25 else counts[countIndex], friendly=difficulty==0 && runMode==RunMode.ENDLESS, practice=practice, adaptive=adaptive, specials=specials || themeIndex>=8, theme=themeIndex, dragon=progress.activeDragon,mode=runMode,lineage=lineage,chapter=NextLevel.chapterIndex(progress.chapter),legendary=true,rivalId=progress.rival,skill=progress.skill,domination=true,connected=progress.connected==1,unlockedWorlds=progress.arenas,companion=progress.companion,hybrid=progress.hybrid,rivalStrength=progress.rivalStrength,clansEnabled=progress.connected!=0)
        lastStage=game!!.evolutionStage
        camX=game!!.player.x;camY=game!!.player.y
        runXp=0;previousPickups=0;previousRescues=0;cameraZoom=.82f;fps=60f;runBestPlace=101;renderTier=UltimateQuality.tier(quality,batterySaver,60f,0f);nextQualityCheck=4f
        finalized = false; previousKills = 0; previousMagnet = 0f; flashUntil = 0f; lastScore = game!!.player.score; sparks.clear()
        rank = game!!.leaderboard(); nextRank = 0f
        recordAtStart=record;recordCelebrated=false;lastFood=0;lastFoodSound=-1f;lastBoostSound=false
        paused = false; accumulator = 0f; lastTime = 0L; if(musicEnabled)audio.startMusic(themeIndex);invalidate()
    }
    private fun persistRecord() { prefs.edit().putInt("record",record).apply() }
    private fun cue(kind:Int=0) {
        if(sound) audio.effect(kind)

        if (haptics) performHapticFeedback(HapticFeedbackConstants.CONTEXT_CLICK)
    }
    private fun burst(p:Snake,count:Int) {
        repeat(count) {
            if(sparks.size>=100) return
            val angle=fxRandom.nextFloat()*6.283185f
            val speed=30f+fxRandom.nextFloat()*90f
            sparks.add(Spark(p.x,p.y,cos(angle)*speed,sin(angle)*speed,.3f+fxRandom.nextFloat()*.4f,skins[p.skin]))
        }
    }
    private fun updateSparks(dt:Float) {
        for(i in sparks.lastIndex downTo 0) {
            val p=sparks[i];p.x+=p.vx*dt;p.y+=p.vy*dt;p.life-=dt
            if(p.life<=0f) sparks.removeAt(i)
        }
    }
    private fun finish(a: Arena) {
        if (finalized) return
        finalized = true
        resultFxStart=System.nanoTime()
        if(a.practice) { audio.stopMusic();releaseControls();return }
        val earned=progressDb.finish(profile,matchId,themeIndex,a.collectedFood,a.player.kills,a.elapsed.toInt(),a.player.score,a.won,a.bossKills,a.treasures,a.mode,a.chapter,a.lastRival,lineage,a.captured,a.raid.victories,a.destroyed)
        progress=earned.first;runCoins=earned.second
        gamesPlayed=(gamesPlayed.toLong()+1).coerceAtMost(Int.MAX_VALUE.toLong()).toInt()
        totalKills=(totalKills.toLong()+a.player.kills).coerceAtMost(Int.MAX_VALUE.toLong()).toInt()
        bestKills = max(bestKills,a.player.kills); bestTime = max(bestTime,a.elapsed.toInt())
        if (a.won && a.royale && wins<Int.MAX_VALUE) wins++
        if(runBestPlace<=3 && podiums<Int.MAX_VALUE)podiums++
        bestPlace=min(bestPlace,runBestPlace)
        runXp=(a.player.score/4+a.player.kills*20+a.elapsed.toInt()/5+if(a.won) 150 else 0).coerceIn(0,5000)
        xp=(xp.toLong()+runXp).coerceAtMost(Int.MAX_VALUE.toLong()-250L).toInt()
        prefs.edit().putInt("record",record).putInt("games",gamesPlayed).putInt("kills",totalKills)
            .putInt("wins",wins).putInt("bestKills",bestKills).putInt("bestTime",bestTime).putInt("xp",xp).putInt("bestPlace",bestPlace).putInt("podiums",podiums).apply()
        audio.stopMusic();releaseControls(); cue(if(a.won) 6 else 3)
    }
    private fun home() { audio.silence();persistRecord(); releaseControls(); game = null; paused = false; invalidate() }
    override fun onSizeChanged(width: Int, height: Int, oldw: Int, oldh: Int) {
        s = min(width / 360f, height / 560f).coerceAtLeast(.1f)
        w = width / s; h = height / s
    }
    private fun text(c: Canvas, value: String, x: Float, y: Float, size: Float, color: Int = white, center: Boolean = false, bold: Boolean = true, translate:Boolean=true) {
        paint.style = Paint.Style.FILL; paint.color = color; paint.textSize = size
        paint.textAlign = if (center) Paint.Align.CENTER else Paint.Align.LEFT
        paint.typeface = if (bold) heavy else regular
        val label=if(romanian && translate) Romanian.label(value) else value
        c.drawText(label, x, y, paint)
    }
    private fun box(c: Canvas, l: Float, t: Float, r: Float, b: Float, color: Int, radius: Float = 16f) {
        paint.color = color; paint.style = Paint.Style.FILL; c.drawRoundRect(l,t,r,b,radius,radius,paint)
    }
    private fun circle(c: Canvas, x: Float, y: Float, r: Float, color: Int) {
        paint.color = color; paint.style = Paint.Style.FILL; c.drawCircle(x,y,r,paint)
    }
    private fun button(c: Canvas, label: String, y: Float, color: Int = skins[0]) {
        box(c, w/2-132,y,w/2+132,y+56,color,19f)
        text(c,label,w/2,y+36,21f,if (color == skins[0]) dark else white,true)
    }
    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        canvas.drawColor(if(game!=null) themeBg[themeIndex] else dark)
        canvas.save(); canvas.scale(s,s)
        val a = game
        val page=if(a!=null)-2 else if(premiumPage!=0)premiumPage else when{polishOpen->20;designerOpen->21;extrasOpen->22;achievementsOpen->23;statsOpen->24;customOpen->25;skinsOpen->26;showHelp->27;else->0}
        if(page!=shownPage){shownPage=page;pageChangedAt=System.nanoTime()}
        if (a == null) { if(premiumPage==0)drawMenu(canvas) else canvas.drawColor(dark); if(premiumPage!=0) drawPremiumPage(canvas) else if(polishOpen) drawPolish(canvas) else if(designerOpen) drawDesigner(canvas) else if(extrasOpen) drawExtras(canvas) else if(achievementsOpen) drawAchievements(canvas) else if(statsOpen) drawStats(canvas) else if(customOpen) drawCustom(canvas) else if(skinsOpen) drawSkins(canvas) else if(showHelp) drawHelp(canvas); if(!batterySaver && hasWindowFocus() && premiumPage==0 && !polishOpen && !designerOpen && !extrasOpen && !achievementsOpen && !statsOpen && !customOpen && !skinsOpen && !showHelp) postInvalidateDelayed(50L) } else {
            if (!paused && !a.finished) {
                val now = System.nanoTime()
                if(lastTime!=0L) {
                    val delta=((now-lastTime)/1e9).toFloat().coerceAtLeast(.001f)
                    fps=fps*.94f+min(120f,1f/delta)*.06f
                    accumulator=(accumulator+delta.coerceAtMost(.066f)).coerceAtMost(.067f)
                }
                lastTime = now
                var steps = 0
                while (accumulator >= Arena.STEP && steps < 4) {
                    a.step(); updateSparks(Arena.STEP); accumulator -= Arena.STEP; steps++
                }
                if(a.elapsed>=nextQualityCheck){nextQualityCheck=a.elapsed+3f;renderTier=if(!quality || batterySaver)0 else if(renderTier==1 && fps<53f)1 else UltimateQuality.tier(quality,batterySaver,fps,a.elapsed)}
                if (a.elapsed >= nextRank) { rank = a.leaderboard(); nextRank = a.elapsed + .25f; val position=rank.indexOf(a.player)+1;if(position>0)runBestPlace=min(runBestPlace,position) }
                if (!a.practice && a.player.score > record) record = a.player.score
                if(!a.practice && !recordCelebrated && recordAtStart>0 && a.player.score>recordAtStart) {
                    recordCelebrated=true;flashMessage="NEW PERSONAL BEST!";flashUntil=a.elapsed+1.6f
                    persistRecord();if(sound)audio.effect(6)
                }
                if(a.collectedFood>lastFood && a.elapsed-lastFoodSound>=.45f && a.elapsed>=flashUntil) {
                    lastFoodSound=a.elapsed;if(sound)audio.effect(4)
                }
                if(a.player.swallowAt>lastSwallowSound && a.elapsed-lastSwallowSound>.30f){lastSwallowSound=a.player.swallowAt;if(sound)audio.effect(9)}
                lastFood=a.collectedFood
                val stage=a.evolutionStage
                if(stage>lastStage){lastStage=stage;evolutionFxUntil=a.elapsed+1.7f;flashUntil=a.elapsed+2f;flashMessage=NextLevel.stageName(stage,lineage,romanian)+"!";if(renderTier>0)burst(a.player,if(renderTier==2)65 else 28);cue(7)}
                if(a.eventCount>lastEventCount){lastEventCount=a.eventCount;flashMessage=LegendaryRules.eventName(a.eventKind,romanian)+"!";flashUntil=a.elapsed+2f;cue(8)}
                if(a.invasionCount>lastInvasionCount){lastInvasionCount=a.invasionCount;flashMessage=tr("INVAZIE LEGENDARĂ!","LEGENDARY INVASION!");flashUntil=a.elapsed+2.5f;cue(8)}
                if(a.portalCount!=lastPortalCount){lastPortalCount=a.portalCount;camX=a.player.x;camY=a.player.y}
                val boosting=a.player.boosting && a.player.score>12
                if(boosting && !lastBoostSound && sound)audio.effect(5)
                lastBoostSound=boosting
                if(renderTier==2 && a.player.score > lastScore) burst(a.player, min(5,a.player.score-lastScore))
                lastScore=a.player.score
                if(a.player.kills>previousKills || a.player.pickups>previousPickups) {
                    flashUntil=a.elapsed+1.15f
                    flashMessage=if(a.player.kills>previousKills) (if(a.combo>1) "COMBO ×"+a.combo else "NICE MOVE!") else a.player.lastPower.name+"!"
                    if(quality) burst(a.player,24)
                    cue(if(a.player.kills>previousKills) 1 else 2)
                }
                if(a.rescueCount>previousRescues) {
                    flashUntil=a.elapsed+1.6f
                    flashMessage=if(a.practice) "KEEP GOING!" else "SECOND CHANCE!"
                    if(quality)burst(a.player,24)
                    releaseControls();cue(2)
                }
                previousRescues=a.rescueCount
                previousPickups=a.player.pickups
                previousKills = a.player.kills; previousMagnet = a.player.magnet
                if (a.finished) { rank = a.leaderboard(); if(a.won && a.royale)runBestPlace=1;finish(a) }
                else if(batterySaver)postInvalidateDelayed(32L) else postInvalidateOnAnimation()
            } else lastTime = 0L
            drawArena(canvas,a)
            if (paused || a.finished) {drawOverlay(canvas,a);if(!paused && !batterySaver && resultFxStart>0L && System.nanoTime()-resultFxStart<1_500_000_000L)postInvalidateDelayed(33L)}
        }
        if(a==null && !batterySaver && hasWindowFocus()){val q=((System.nanoTime()-pageChangedAt)/.22e9).toFloat().coerceIn(0f,1f);if(q<1f){box(canvas,0f,0f,w,h,(((1-q)*(1-q)*150).toInt() shl 24) or 0x00080E1D,0f);postInvalidateOnAnimation()}}
        canvas.restore()
    }
    private fun menuBase() = (h - 550f) / 2f

    private fun gradient(c:Canvas,l:Float,t:Float,r:Float,b:Float,top:Int,bottom:Int,radius:Float=16f) {
        paint.style=Paint.Style.FILL;paint.color=Color.WHITE
        paint.shader=LinearGradient(l,t,r,b,top,bottom,Shader.TileMode.CLAMP)
        c.drawRoundRect(l,t,r,b,radius,radius,paint);paint.shader=null
    }
    private fun card(c:Canvas,l:Float,t:Float,r:Float,b:Float,selected:Boolean=false) {
        box(c,l+2,t+4,r+2,b+4,0x55000000,16f)
        gradient(c,l,t,r,b,if(selected)0xFF344C54.toInt()else 0xFF232F48.toInt(),0xFF121A2E.toInt())
        paint.style=Paint.Style.STROKE;paint.color=if(selected)0xFF73E6D0.toInt()else 0xFF38455F.toInt();paint.strokeWidth=1.2f;c.drawRoundRect(l,t,r,b,16f,16f,paint);paint.style=Paint.Style.FILL
    }
    private fun drawMenu(c:Canvas) {
        val y=menuBase();val time=if(batterySaver)0f else ((System.nanoTime()-lobbyStart)/1e9).toFloat()
        polishArt.space(c,0f,0f,w,h,0f,0f,time,!batterySaver)
        val center=w/2
        paint.color=Color.WHITE;paint.shader=RadialGradient(center,y+170,155f,intArrayOf(0x6646C8CE,0x002C5266),null,Shader.TileMode.CLAMP);c.drawCircle(center,y+170,155f,paint);paint.shader=null
        for(i in 0..27){val x=(i*83%347)/347f*w;val yy=y+36+(i*53%260);circle(c,x,yy+sin(time*.8f+i)*4f,if(i%5==0)2f else 1f,0x6683D8FF)}
        paint.style=Paint.Style.FILL;paint.typeface=heavy;paint.textSize=30f;paint.textAlign=Paint.Align.CENTER;paint.color=Color.WHITE;paint.shader=LinearGradient(0f,y+10,0f,y+36,0xFFFFF1D1.toInt(),0xFFDAAF72.toInt(),Shader.TileMode.CLAMP);c.drawText("SNAKE ARENA",center,y+34,paint);paint.shader=null
        text(c,"U L T I M A T E  E D I T I O N  •  7.0",center,y+54,10f,skins[1],true,translate=false)
        card(c,14f,y+65,w*.49f,y+104);card(c,w*.51f,y+65,w-14,y+104)
        text(c,"LV "+level+"  "+LegendaryRules.rank(level)+"  • "+name.take(6),w*.25f,y+89,12f,white,true,translate=false)
        text(c,"◉ "+progress.coins+"   ◆ "+progress.gems,w*.75f,y+89,13f,skins[0],true,translate=false)
        val heroStage=progress.bestStage
        val col=legendaryColor(if(heroStage>=5 && progress.hybrid>=0)Domination.hybrids[progress.hybrid].color else if(heroStage>=5)lineageColor()else if(skin==15)skins[customColor]else skins[skin])
        val hx=center+55f;val hy=y+162+sin(time*1.8f)*4f
        for(i in 16 downTo 0){val k=i/16f;val px=hx-145*k;val py=hy+sin(k*5.2f+time*.9f)*27f*k+30f*k;val rr=17f-9f*k
            circle(c,px,py+5f,rr+2,0x55000000);art.bodySegment(c,px,py,rr,col,-.2f)
        }
        art.head(c,hx,hy,24f,-.2f,col,heroStage,if(progress.hybrid==5)1 else lineage.ordinal,time)
        text(c,NextLevel.stageName(heroStage,lineage,romanian),center,y+226,14f,white,true,translate=false)
        text(c,tr("CEL MAI BUN: ","BEST: ")+record+"  •  "+themeNames[themeIndex],center,y+243,10f,muted,true,translate=false)
        card(c,16f,y+254,w-16,y+302,true)
        text(c,tr("LUME • ","WORLD • ")+themeNames[themeIndex],center,y+275,14f,white,true,translate=false)
        text(c,tr("SCHIMBĂ ARENA ›","CHANGE ARENA ›"),center,y+291,9f,skins[1],true,translate=false)
        val labels=arrayOf(tr("RECOMPENSE","REWARDS"),tr("COLECȚIE","COLLECTION"),tr("SANCTUAR","SANCTUARY"),tr("MAGAZIN","SHOP"))
        for(i in 0..3){val left=12f+i*(w-24)/4;val right=12f+(i+1)*(w-24)/4-4
            card(c,left,y+312,right,y+370);ultimateScene.nav(c,i,(left+right)/2,y+335,17f);text(c,labels[i],(left+right)/2,y+354,9.5f,white,true,translate=false)}
        card(c,16f,y+380,w*.61f,y+418,true);card(c,w*.63f,y+380,w-16,y+418)
        text(c,(if(romanian)runMode.ro else runMode.en)+"  ›",w*.31f,y+404,12f,white,true,translate=false)
        text(c,(if(romanian)lineage.ro else lineage.en)+"  ›",w*.79f,y+404,11f,skins[1],true,translate=false)
        card(c,16f,y+427,w*.49f,y+464);card(c,w*.51f,y+427,w-16,y+464)
        text(c,tr("DIFICULTATE: ","DIFFICULTY: ")+if(romanian)Romanian.label(modes[difficulty])else modes[difficulty],w*.25f,y+450,10f,white,true,translate=false)
        text(c,tr("SETĂRI  ⚙","SETTINGS  ⚙"),w*.75f,y+450,12f,white,true,translate=false)
        box(c,14f,y+478,w-14,y+535,0x553C2113,18f);gradient(c,16f,y+474,w-16,y+530,0xFFFFEDBF.toInt(),0xFFD58D3B.toInt(),18f);paint.style=Paint.Style.STROKE;paint.color=0xBFFFF1D2.toInt();paint.strokeWidth=1.5f;c.drawRoundRect(17f,y+475,w-17,y+529,17f,17f,paint);paint.style=Paint.Style.FILL
        text(c,tr("JOACĂ ACUM  ▶","PLAY NOW  ▶"),center,y+508,23f,0xFF211A22.toInt(),true,translate=false)
        text(c,tr("OFFLINE • FĂRĂ RECLAME","OFFLINE • NO ADS"),center,y+545,9f,muted,true,translate=false)
    }
    private fun lineageColor():Int=when(lineage){Lineage.HYDRA->0xFF72DCA0.toInt();Lineage.WYVERN->0xFF83C6FF.toInt();else->dragonColor()}
    private fun dragonColor():Int {
        val colors=intArrayOf(0xFFFF7444.toInt(),0xFF7BE8FF.toInt(),0xFFFFDB65.toInt(),0xFFA48AFF.toInt(),0xFFFF8ED0.toInt(),0xFF728FFF.toInt())
        return colors[if(progress.activeDragon>=0)progress.activeDragon else 0]
    }
    private fun drawPremiumPage(c:Canvas) {
        if(premiumPage==5 || premiumPage==6){drawGallery(c);return}
        if(premiumPage==7 || premiumPage==8){drawNextLevelPicker(c);return}
        if(premiumPage==9){drawGift(c);return}
        if(premiumPage in 10..11){drawSanctuary(c);return}
        if(premiumPage==12){drawDomination(c);return}
        if(premiumPage==13){drawWorldAtlas(c);return}
        box(c,0f,0f,w,h,0xEC080E1D.toInt(),0f)
        val y=menuBase()
        text(c,when(premiumPage){1->tr("RECOMPENSE","REWARDS");2->tr("COLECȚIE","COLLECTION");3->tr("MAGAZIN","SHOP");else->tr("SETĂRI","SETTINGS")},w/2,y+35,25f,white,true,translate=false)
        text(c,"◉ "+progress.coins+"   ◆ "+progress.gems+"   🏆 "+progress.trophies,w/2,y+60,14f,skins[0],true,translate=false)
        val rows=when(premiumPage){
            1->listOf(tr("Cadou zilnic","Daily gift"),tr("Misiuni zilnice","Daily missions"),tr("Evoluții & prestigiu","Evolutions & prestige"),tr("Istoric meciuri","Match history"),tr("Statistici & realizări","Stats & achievements"))
            2->listOf(tr("Dragonii mei","My dragons"),tr("Skin-uri","Skins"),tr("Designer","Designer"),tr("Accesorii echipate","Equipped accessories"),tr("Arbore evoluție","Evolution tree"))
            3->listOf(tr("Ou de dragon • 15 ◆","Dragon egg • 15 ◆"),tr("Aureolă aurie • 500 ◉","Golden halo • 500 ◉"),tr("Coroană de cristal • 20 ◆","Crystal crown • 20 ◆"),tr("Urme stelare • 10 🏆","Star trail • 10 🏆"),tr("Arene & teme","Arenas & themes"))
            else->listOf(tr("Profil & nume","Profile & name"),tr("Setări arenă","Arena settings"),tr("Extra & confort","Extras & comfort"),tr("Sunet: ","Sound: ")+if(sound) "ON" else "OFF",tr("Cum se joacă","How to play"))
        }
        for((i,row) in rows.withIndex()){
            val top=y+84+i*76
            card(c,18f,top,w-18,top+66)
            if(premiumPage==3 && i in 1..3) drawAccessory(c,w*.16f,top+32,15f,i)
            else if(premiumPage==2 && i==0) art.head(c,w*.16f,top+33,12f,0f,dragonColor(),5)
            else text(c,if(premiumPage==1)"✦" else "◇",w*.16f,top+40,22f,skins[0],true,translate=false)
            text(c,row,w*.55f,top+38,12f,white,true,translate=false)
            text(c,"›",w-36,top+40,22f,skins[1],true,translate=false)
        }
        button(c,"BACK",y+480,0xFF30445C.toInt())
    }
    private fun drawSanctuary(c:Canvas) {
        val y=menuBase();val cx=w/2
        polishArt.space(c,0f,0f,w,h,0f,0f,0f,false)
        text(c,if(premiumPage==10)tr("SANCTUARUL DRAGONILOR","DRAGON SANCTUARY")else tr("PROGRES LEGENDAR","LEGENDARY PROGRESS"),cx,y+36,21f,white,true,translate=false)
        text(c,"◉ "+progress.coins+"   ◆ "+progress.gems+"  •  "+LegendaryRules.rank(level),cx,y+59,13f,skins[0],true,translate=false)
        if(premiumPage==10){
            card(c,16f,y+74,w-16,y+228,true)
            val col=dragonColor();val dragon=progress.activeDragon
            if(dragon>=0){art.head(c,cx,y+133,27f,-.2f,col,5,0,0f);text(c,(if(romanian)Evolution.dragonNamesRo else Evolution.dragonNames)[dragon]+" • "+tr("Nivel ","Level ")+LegendaryRules.masteryLevel(progress.mastery[dragon]),cx,y+196,15f,white,true,translate=false)}
            else text(c,tr("Eclozează primul ou în colecție","Hatch your first egg in collection"),cx,y+154,12f,white,true,translate=false)
            text(c,tr("Habitat ","Habitat ")+progress.habitat+"/5",cx,y+216,11f,skins[1],true,translate=false)
            card(c,16f,y+226,w-16,y+254,true);text(c,tr("GENETICĂ & LUMI ›","GENETICS & WORLDS ›"),cx,y+244,11f,skins[0],true,translate=false)
            val labels=arrayOf(tr("Hrănește • 100 ◉","Feed • 100 ◉"),tr("Upgrade habitat • ","Upgrade habitat • ")+(if(progress.habitat>=5)"MAX" else (progress.habitat*250).toString()+" ◉"),tr("Expediție • 60 min","Expedition • 60 min"),tr("Progres & abilități","Progress & skills"))
            for(i in 0..3){val top=y+260+i*51;card(c,16f,top,w-16,top+49);text(c,labels[i],cx,top+30,13f,white,true,translate=false)}
        }else{
            val rows=arrayOf(tr("Mastery & enciclopedie","Mastery & collection book"),tr("Abilități permanente","Permanent skills"),tr("Misiuni săptămânale","Weekly challenges"),tr("Pass gratuit • ","Free pass • ")+progress.seasonPoints,tr("Realizări & skin-uri","Achievements & skins"))
            for(i in rows.indices){val top=y+82+i*73;card(c,16f,top,w-16,top+65);text(c,rows[i],cx,top+37,14f,white,true,translate=false)}
        }
        button(c,"BACK",y+480,0xFF30445C.toInt())
    }
    private fun sanctuaryTap(x:Float,y:Float){
        val base=menuBase()
        if(y in base+480..base+536){premiumPage=if(premiumPage==11)10 else 0;invalidate();return}
        if(premiumPage==10){
            if(y in base+226..base+254){premiumPage=12;invalidate();return}
            if(y in base+74..base+225){showDragons();return}
            if(y !in base+260..base+463)return
            val row=((y-base-260)/51).toInt()
            when(row){
                0,1->{val old=progress;progress=progressDb.sanctuary(profile,row);if(old==progress)message(tr("Sanctuar","Sanctuary"),tr("Dragon necesar, fonduri insuficiente sau nivel maxim.","Dragon required, insufficient funds or maximum level."))else cue(8)}
                2->{if(progress.expeditionDragon<0){val old=progress;progress=progressDb.sanctuary(profile,2);message(tr("Expediție","Expedition"),if(old==progress)tr("Echipează un dragon.","Equip a dragon.")else tr("Expediție începută • 60 min.","Expedition started • 60 min."))}
                    else {val old=progress;progress=progressDb.sanctuary(profile,3);val remain=(60-(System.currentTimeMillis()/60000L-progress.expeditionStart)).coerceAtLeast(0)
                        message(tr("Expediție","Expedition"),if(old==progress)tr("Minute rămase: ","Minutes remaining: ")+remain else tr("Recompensă salvată!","Reward saved!"))}}
                3->premiumPage=11
            }
        }else{
            if(y !in base+82..base+439)return
            when(((y-base-82)/73).toInt()){
                0->{val names=(if(romanian)Evolution.dragonNamesRo else Evolution.dragonNames).toList()+Lineage.values().map{if(romanian)it.ro else it.en};message(tr("Enciclopedie","Collection book"),names.mapIndexed{i,n->(if(i<6 && progress.dragons and (1 shl i)==0)"🔒 " else "✓ ")+n+" • LV "+LegendaryRules.masteryLevel(progress.mastery[i])}.joinToString("\n"))}
                1->{val names=arrayOf(tr("Fără bonus","No bonus"),tr("Magnet la start","Starting magnet"),tr("Scut la start","Starting shield"),tr("Viteză la start","Starting speed"));AlertDialog.Builder(host).setTitle(tr("Abilități • 10 ◆ / nivel evoluție 3","Skills • 10 ◆ / evolution stage 3")).setItems(names.mapIndexed{i,n->n+(if(progress.skill==i)" ★" else if(progress.skills and (1 shl i)!=0)" ✓" else " 🔒")}.toTypedArray()){_,i->val old=progress;progress=progressDb.skill(profile,i);if(old==progress && progress.skill!=i)message(tr("Abilități","Skills"),tr("Cerințe neîndeplinite.","Requirements not met."));invalidate()}.show()}
                2,3->{val season=((y-base-82)/73).toInt()==3;val goals=if(season)intArrayOf(100,300,700)else intArrayOf(2500,3)
                    val vals=if(season)IntArray(3){progress.seasonPoints}else intArrayOf(progress.weeklyFood,progress.weeklyWins)
                    val mask=if(season)progress.seasonMask else progress.weeklyMask
                    val labels=goals.mapIndexed{i,n->(if(season)"Tier "+(i+1) else if(i==0)tr("Alimente","Food")else tr("Victorii","Wins"))+" • "+min(vals[i],n)+"/"+n+if(mask and (1 shl i)!=0)" ✓" else " ›"}
                    AlertDialog.Builder(host).setTitle(tr("Recompense gratuite","Free rewards")).setItems(labels.toTypedArray()){_,i->val old=progress;progress=progressDb.longReward(profile,i,season);message(tr("Recompensă","Reward"),if(old==progress)tr("Incompletă sau revendicată.","Incomplete or claimed.")else tr("Recompensă salvată!","Reward saved!"))}.show()}
                4->showLegendarySkins()
            }
        }
        invalidate()
    }
    private fun drawDomination(c:Canvas){
        val y=menuBase();val cx=w/2;polishArt.space(c,0f,0f,w,h,0f,0f,0f,false)
        text(c,tr("DOMINAȚIE MONDIALĂ","WORLD DOMINATION"),cx,y+38,22f,white,true,translate=false)
        text(c,"◆ "+progress.gems+"  •  "+progress.eggs+" "+tr("ouă","eggs"),cx,y+60,12f,skins[0],true,translate=false)
        val rows=arrayOf(
            tr("Mod Endless: ","Endless mode: ")+when(progress.connected){1->tr("Lumi conectate","Connected worlds");2->tr("Dominație","Domination");else->tr("Clasic","Classic")},
            tr("Companion: ","Companion: ")+(if(progress.companion<0)tr("Niciunul","None")else Evolution.dragonNames[progress.companion]),
            tr("Hibrid: ","Hybrid: ")+(if(progress.hybrid<0)tr("Niciunul","None")else Domination.hybrids[progress.hybrid].name),
            tr("Hartă & teritorii","World map & territories"),
            tr("Statistici de raid","Raid statistics"))
        for(i in rows.indices){val top=y+82+i*73;card(c,16f,top,w-16,top+65,i<3);text(c,rows[i],cx,top+37,13f,white,true,translate=false)}
        button(c,"BACK",y+480,0xFF30445C.toInt())
    }
    private fun drawWorldAtlas(c:Canvas){
        val y=menuBase();val cx=w/2;box(c,0f,0f,w,h,0xF5080E1D.toInt(),0f)
        text(c,tr("ATLAS MONDIAL","WORLD ATLAS"),cx,y+40,24f,white,true,translate=false)
        val regions=Domination.regions(sizes[sizeIndex],themeIndex,progress.arenas,progress.connected==1)
        val size=min(w-40f,300f);val left=cx-size/2;val top=y+76;val scale=size/sizes[sizeIndex]
        for(r in regions){
            val l=left+r.left*scale;val t=top+r.top*scale;val right=left+r.right*scale;val b=top+r.bottom*scale
            box(c,l+2,t+2,right-2,b-2,themeBg[r.theme],8f);paint.style=Paint.Style.STROKE;paint.strokeWidth=1.5f;paint.color=themeGrid[r.theme];c.drawRoundRect(l+2,t+2,right-2,b-2,8f,8f,paint)
            text(c,themeNames[r.theme],(l+right)/2,(t+b)/2,11f,white,true,translate=false)
        }
        if(progress.connected!=0){
            for(i in 0..3){val px=left+size*(.28f+i%2*.44f);val py=top+size*(.28f+i/2*.44f);circle(c,px,py,6f,skins[1])}
            circle(c,cx,top+size/2,8f,0xFFDC83FF.toInt())
        }
        text(c,tr("Portaluri • teritorii • raiduri • invazii","Portals • territories • raids • invasions"),cx,y+407,10f,skins[1],true,translate=false)
        text(c,tr("Activează Dominație sau Lumi conectate în Endless.","Enable Domination or Connected worlds in Endless."),cx,y+435,10f,muted,true,translate=false)
        button(c,"BACK",y+480,0xFF30445C.toInt())
    }
    private fun dominationTap(y:Float){
        val base=menuBase()
        if(y in base+480..base+536){premiumPage=10;invalidate();return}
        if(y !in base+82..base+439)return
        when(((y-base-82)/73).toInt()){
            0->{progress=progressDb.domination(profile,2);cue()}
            1->{val labels=(listOf(tr("Niciunul","None"))+Evolution.dragonNames.mapIndexed{i,n->n+if(progress.dragons and (1 shl i)!=0)" ✓" else " 🔒"}).toTypedArray()
                AlertDialog.Builder(host).setTitle(tr("Companion","Companion")).setItems(labels){_,i->val old=progress;progress=progressDb.domination(profile,0,i-1);if(old==progress && progress.companion!=i-1)message(tr("Blocat","Locked"),tr("Eclozează dragonul mai întâi.","Hatch this dragon first."));invalidate()}.show()}
            2->{val labels=(listOf(tr("Fără hibrid","No hybrid"))+Domination.hybrids.mapIndexed{i,h->h.name+if(progress.hybrids and (1 shl i)!=0)" ✓" else if(Domination.breedEligible(i,progress.dragons,progress.mastery))" • 20 ◆ + 1 egg" else " 🔒"}).toTypedArray()
                AlertDialog.Builder(host).setTitle(tr("Combină dragonii","Dragon breeding")).setItems(labels){_,i->val old=progress;progress=progressDb.domination(profile,1,i-1);if(old==progress && progress.hybrid!=i-1)message(tr("Cerințe","Requirements"),tr("Părinții necesari sau mastery 250 pentru Hydra și Wyvern; 20 diamante + 1 ou.","Required parents or 250 mastery each for Hydra and Wyvern; 20 gems + 1 egg."));invalidate()}.show()}
            3->premiumPage=13
            4->message(tr("Statistici","Statistics"),tr("Teritorii: ","Territories: ")+progress.territories+"\n"+tr("Raiduri: ","Raids: ")+progress.raids+"\n"+tr("Cristale: ","Crystals: ")+progress.crystals+"\n"+tr("Puterea rivalului: ","Rival strength: ")+progress.rivalStrength)
        }
        invalidate()
    }
    private fun showLegendarySkins() {
        val names=arrayOf(tr("Standard","Standard"),tr("Inferno • 5 boss-i","Inferno • 5 bosses"),tr("Royal • 12 capitole","Royal • 12 chapters"),tr("Cosmic • evoluție finală","Cosmic • final evolution"))
        AlertDialog.Builder(host).setTitle(tr("Skin-uri legendare","Legendary skins")).setItems(names.mapIndexed{i,n->n+if(legendarySkin==i)" ★" else if(LegendaryRules.skinUnlocked(i,progress))" ✓" else " 🔒"}.toTypedArray()){_,i->if(LegendaryRules.skinUnlocked(i,progress)){legendarySkin=i;saveOptions();invalidate()}else message(tr("Skin blocat","Locked skin"),names[i])}.setNeutralButton(tr("Realizări","Achievements")){_,_->val hidden=listOf((progress.bosses>=5) to "Boss Hunter",(progress.bestStage>=8) to "Cosmic Ascendant",(progress.chapter>=12) to "World Explorer",(progress.challengeWins>=20) to "Arena Legend");message(tr("Realizări","Achievements"),hidden.joinToString("\n"){if(it.first)"✓ "+it.second else "🔒 ???"})}.setNegativeButton(tr("Închide","Close"),null).show()
    }
    private fun legendaryColor(base:Int):Int=when(legendarySkin){1->0xFFFF8656.toInt();2->0xFFFFDB7A.toInt();3->0xFFBD8DFF.toInt();else->base}
    private fun drawGift(c:Canvas) {
        box(c,0f,0f,w,h,0xF5080E1D.toInt(),0f);val y=menuBase()
        val q=if(batterySaver)1f else ((System.nanoTime()-giftFxStart)/1.2e9).toFloat().coerceIn(0f,1f)
        text(c,tr("CADOU ZILNIC","DAILY GIFT"),w/2,y+50,27f,white,true,translate=false)
        card(c,20f,y+84,w-20,y+420,true)
        val cx=w/2;val cy=y+218
        for(i in 0..15){val angle=i*PI.toFloat()/8;val rr=45f+q*85f;circle(c,cx+cos(angle)*rr,cy+sin(angle)*rr,2f+sin(i.toFloat())*.6f,(((1-q)*200).toInt() shl 24) or 0x00FFE6A1)}
        gradient(c,cx-62,cy-5,cx+62,cy+52,0xFFB36C36.toInt(),0xFF63391D.toInt(),9f)
        gradient(c,cx-66,cy-38-q*28,cx+66,cy-q*28,0xFFFFD978.toInt(),0xFFB2782D.toInt(),8f)
        box(c,cx-8,cy-4,cx+8,cy+20,0xFFFFDA74.toInt(),3f)
        text(c,"+"+giftAmount+" ◉",cx,y+340,30f,skins[0],true,translate=false)
        text(c,tr("Recompensă salvată • seria ","Reward saved • streak ")+progress.streak,cx,y+369,12f,white,true,translate=false)
        button(c,"BACK",y+480,0xFF30445C.toInt())
        if(q<1f)postInvalidateDelayed(33L)
    }
    private fun drawNextLevelPicker(c:Canvas) {
        box(c,0f,0f,w,h,0xF5080E1D.toInt(),0f);val y=menuBase()
        text(c,if(premiumPage==7)tr("MODURI DE JOC","GAME MODES")else tr("ARBORE EVOLUȚIE","EVOLUTION TREE"),w/2,y+36,23f,white,true,translate=false)
        if(premiumPage==7) {
            text(c,tr("Capitol ","Chapter ")+min(progress.chapter+1,NextLevel.chapters)+"/"+NextLevel.chapters+"  •  "+progress.challengeWins+" "+tr("victorii","wins"),w/2,y+58,11f,skins[0],true,translate=false)
            for(m in RunMode.values()) {
                val i=m.ordinal;val col=i%3;val row=i/3;val l=12f+col*(w-24)/3;val r=12f+(col+1)*(w-24)/3-4;val t=y+76+row*118
                card(c,l,t,r,t+108,m==runMode)
                val symbols=arrayOf("∞","♜","✦","⚔","◆","◷","✧","♞","▲")
                text(c,symbols[i],(l+r)/2,t+34,25f,skins[0],true,translate=false)
                text(c,if(romanian)m.ro else m.en,(l+r)/2,t+56,9f,white,true,translate=false)
                val short=when(m){RunMode.BOSS_RUSH->"3 BOSS";RunMode.TREASURE->"5 ◆";RunMode.TIME_ATTACK->"600 • 2m";RunMode.ADVENTURE->tr("12 capitole","12 chapters");RunMode.DRAGON_WARS->if(progress.bestStage>=5)"5 KO" else "🔒";RunMode.SURVIVAL->"6 "+tr("valuri","waves");else->""}
                text(c,short,(l+r)/2,t+83,9f,skins[1],true,translate=false)
            }
            text(c,NextLevel.objective(runMode,progress.chapter,romanian),w/2,y+453,11f,muted,true,translate=false)
        } else {
            text(c,tr("Alege înainte de meci • ramura se activează la 1.000","Choose before a run • branch starts at 1,000"),w/2,y+58,9f,muted,true,translate=false)
            for(b in Lineage.values()){val i=b.ordinal;val top=y+80+i*120;card(c,14f,top,w-14,top+110,b==lineage)
                val col=when(b){Lineage.HYDRA->0xFF72DCA0.toInt();Lineage.WYVERN->0xFF83C6FF.toInt();else->0xFFFF9E5B.toInt()}
                art.head(c,65f,top+51,19f,0f,col,5,i,0f)
                text(c,if(romanian)b.ro else b.en,w*.60f,top+32,15f,white,true,translate=false)
                text(c,NextLevel.stageName(7,b,romanian),w*.60f,top+54,12f,skins[0],true,translate=false)
                text(c,when(b){Lineage.HYDRA->tr("Scut + magnet • lentă","Shield + magnet • slower");Lineage.WYVERN->tr("Avânt • consum mai mare","Dash • higher boost cost");else->tr("Puterea dragonului ales","Equipped dragon ability")},w*.60f,top+80,9f,muted,true,translate=false)
            }
            text(c,tr("La 2.000: putere specială","At 2,000: special ability"),w/2,y+453,11f,skins[1],true,translate=false)
        }
        button(c,"BACK",y+480,0xFF30445C.toInt())
    }
    private fun nextLevelTap(x:Float,y:Float) {
        val base=menuBase()
        if(y in base+480..base+536){premiumPage=modeReturn;return}
        if(premiumPage==7){
            if(x !in 12f..w-12 || y !in base+76..base+420)return
            val col=((x-12)/((w-24)/3)).toInt().coerceIn(0,2);val row=((y-base-76)/118).toInt().coerceIn(0,2)
            val chosen=RunMode.from(row*3+col)
            if(chosen==RunMode.DRAGON_WARS && progress.bestStage<5){message(tr("Războiul dragonilor","Dragon Wars"),tr("Deblochează prima evoluție în dragon.","Discover your first dragon evolution."));return}
            runMode=chosen;royale=chosen==RunMode.ROYALE;practice=chosen==RunMode.PRACTICE;saveOptions();premiumPage=modeReturn
        }else if(y in base+80..base+430){lineage=Lineage.from(((y-base-80)/120).toInt());saveOptions();premiumPage=modeReturn}
        invalidate()
    }
    private fun drawGallery(c:Canvas) {
        box(c,0f,0f,w,h,0xF5080E1D.toInt(),0f)
        val y=menuBase();val world=premiumPage==5;val i=galleryIndex
        val title=if(world)themeNames[i]else (if(romanian)Evolution.dragonNamesRo else Evolution.dragonNames)[i]
        text(c,if(world)tr("LUMI","WORLDS")else tr("DRAGONI","DRAGONS"),w/2,y+34,25f,white,true,translate=false)
        text(c,"◉ "+progress.coins+"   ◆ "+progress.gems+"   🥚 "+progress.eggs,w/2,y+58,13f,skins[0],true,translate=false)
        card(c,16f,y+74,w-16,y+346,true)
        c.save();val clip=RectF(22f,y+80,w-22,y+280);fxPath.reset();fxPath.addRoundRect(clip,12f,12f,Path.Direction.CW);c.clipPath(fxPath)
        if(world) {
            if(i==0 || i==3 || i==10)polishArt.space(c,clip.left,clip.top,clip.right,clip.bottom,0f,0f,0f,false) else {art.floor(c,clip.left,clip.top,clip.right,clip.bottom,i,themeBg[i],themeGrid[i]);if(i==9)polishArt.moon(c,clip.right-45f,clip.top+42f,43f)}
            ultimateScene.scenery(c,Region(i,clip.left,clip.top,clip.right,clip.bottom),clip.left,clip.top,clip.right,clip.bottom,2)
            for(j in 0..24){val px=32f+(j*73%291)/291f*(w-64);val py=y+93+(j*47%174);art.food(c,px,py,i,skins[j%12])}
            val col=skins[skin];for(j in 12 downTo 0){val k=j/12f;val px=w/2+45-100*k;val py=y+178+sin(k*5f)*21f;circle(c,px,py,12f-k*5,art.shade(col,-.3f));circle(c,px,py-2,10f-k*5,col)}
            art.head(c,w/2+45,y+178,16f,0f,col,0)
        } else {
            gradient(c,clip.left,clip.top,clip.right,clip.bottom,0xFF293C5B.toInt(),0xFF111827.toInt(),0f)
            val colors=intArrayOf(0xFFFF7444.toInt(),0xFF7BE8FF.toInt(),0xFFFFDB65.toInt(),0xFFA48AFF.toInt(),0xFFFF8ED0.toInt(),0xFF728FFF.toInt())
            val col=colors[i]
            paint.color=Color.WHITE;paint.shader=RadialGradient(w/2,y+175,100f,intArrayOf((col and 0x00FFFFFF) or 0x66000000,0x00111B2F),null,Shader.TileMode.CLAMP);c.drawCircle(w/2,y+175,100f,paint);paint.shader=null
            for(j in 18 downTo 0){val k=j/18f;val px=w/2+30-115*k;val py=y+166+sin(k*5.2f)*30f;circle(c,px,py,16f-8*k,art.shade(col,-.45f));circle(c,px,py-2,14f-8*k,col)}
            art.head(c,w/2+30,y+166,28f,0f,col,5,0,if(hatchFxStart>0L)((System.nanoTime()-hatchFxStart)/1e9).toFloat() else 0f)
        }
        c.restore()
        if(!world && hatchFxStart>0L){val q=((System.nanoTime()-hatchFxStart)/1.4e9).toFloat();if(q<1f){paint.style=Paint.Style.STROKE;paint.strokeWidth=3f;paint.color=(((1f-q)*220).toInt() shl 24) or 0x00FFE6A1;c.drawCircle(w/2,y+177,24f+q*115f,paint);text(c,tr("DRAGON NOU!","NEW DRAGON!"),w/2,y+270,17f,skins[0],true,translate=false);postInvalidateDelayed(33L)}else hatchFxStart=0L}
        text(c,title,w/2,y+307,19f,white,true,translate=false)
        val info=if(world) {
            when {
                progress.arenas and (1 shl i)!=0 -> tr("DEBLOCATĂ","UNLOCKED")
                i==9 -> tr("Prima evoluție în dragon","First dragon evolution")
                i==10 -> tr("Nivel 50 + un boss învins","Level 50 + one boss defeated")
                Evolution.arenaPrices[i]>0 -> Evolution.arenaPrices[i].toString()+" ◉"
                else -> tr("Nivel ","Level ")+Evolution.arenaLevels[i]
            }
        } else {
            val powers=if(romanian)arrayOf("Avânt de foc • 8 sec","Scut de gheață • 6 sec","Viteză fulger • 12 sec","Scut de umbră • 9 sec","Puncte duble • 14 sec","Mega magnet • 8 sec")else arrayOf("Fire dash • 8 sec","Ice shield • 6 sec","Lightning speed • 12 sec","Shadow shield • 9 sec","Double points • 14 sec","Mega magnet • 8 sec")
            powers[i]
        }
        text(c,info,w/2,y+330,12f,skins[1],true,translate=false)
        if(world)text(c,NextLevel.terrainName(i,romanian),w/2,y+355,9f,muted,true,translate=false)
        card(c,16f,y+360,90f,y+409);card(c,w-90,y+360,w-16,y+409)
        text(c,"‹",53f,y+392,26f,white,true,translate=false);text(c,"›",w-53,y+392,26f,white,true,translate=false)
        text(c,(i+1).toString()+"/"+(if(world)themeNames.size else 6),w/2,y+392,14f,muted,true,translate=false)
        val action=if(world) {
            if(progress.arenas and (1 shl i)!=0)tr("SELECTEAZĂ","SELECT") else tr("DEBLOCHEAZĂ","UNLOCK")
        }else if(progress.dragons and (1 shl i)!=0)tr("ECHIPEAZĂ","EQUIP")else tr("ECLOZEAZĂ URMĂTORUL OU","HATCH NEXT EGG")
        gradient(c,16f,y+419,w-16,y+467,0xFFFFE5A1.toInt(),0xFFE89C39.toInt())
        text(c,action,w/2,y+449,14f,dark,true,translate=false)
        button(c,"BACK",y+480,0xFF30445C.toInt())
    }
    private fun galleryTap(x:Float,y:Float) {
        val base=menuBase();val world=premiumPage==5;val i=galleryIndex;val count=if(world)themeNames.size else 6
        when {
            y in base+480..base+536 -> premiumPage=galleryReturn
            y in base+360..base+409 && x<90 -> galleryIndex=(i+count-1)%count
            y in base+360..base+409 && x>w-90 -> galleryIndex=(i+1)%count
            y in base+419..base+467 -> {
                if(world) {
                    if(progress.arenas and (1 shl i)!=0){themeIndex=i;saveOptions();premiumPage=galleryReturn}
                    else if(Evolution.eligible(i,progress,level)) {
                        AlertDialog.Builder(host).setTitle(themeNames[i]).setMessage(tr("Deblochezi arena?","Unlock arena?")+" "+Evolution.arenaPrices[i]+" ◉")
                        .setPositiveButton("OK"){_,_->progress=progressDb.unlock(profile,i,level);if(progress.arenas and (1 shl i)!=0){themeIndex=i;saveOptions()};invalidate()}.setNegativeButton(tr("Anulează","Cancel"),null).show()
                    }else message(themeNames[i],tr("Condiții neîndeplinite.","Requirements not met."))
                }else if(progress.dragons and (1 shl i)!=0) {
                    progress=progressDb.selectDragon(profile,i)
                }else {val old=progress.dragons;progress=progressDb.hatch(profile)
                    if(old!=progress.dragons){galleryIndex=progress.activeDragon;hatchFxStart=System.nanoTime();cue(8)}
                    else message(tr("Ou de dragon","Dragon egg"),tr("Ai nevoie de un ou.","You need an egg."))
                }
            }
        }
        invalidate()
    }
    private fun drawAccessory(c:Canvas,x:Float,y:Float,r:Float,id:Int) {
        when(id){
            1->{paint.style=Paint.Style.STROKE;paint.color=skins[0];paint.strokeWidth=2f;c.drawOval(x-r,y-r*.65f,x+r,y+r*.65f,paint);paint.style=Paint.Style.FILL}
            2->crown(c,x,y,r)
            3->{for(i in 0..3)circle(c,x+(i-1.5f)*r*.55f,y+sin(i*1.6f)*r*.45f,2f+i*.65f,skins[1])}
        }
    }
    private fun premiumTap(x:Float,y:Float) {
        if(premiumPage in 5..6){galleryTap(x,y);return}
        if(premiumPage in 7..8){nextLevelTap(x,y);return}
        if(premiumPage==9){if(y in menuBase()+480..menuBase()+536){premiumPage=1;giftFxStart=0L};return}
        if(premiumPage in 10..11){sanctuaryTap(x,y);return}
        if(premiumPage==12){dominationTap(y);return}
        if(premiumPage==13){if(y in menuBase()+480..menuBase()+536){premiumPage=12;invalidate()};return}
        val base=menuBase();if(y in base+480..base+536){premiumPage=0;return}
        val row=((y-base-84)/76).toInt()
        if(y<base+84 || row !in 0..4 || y>base+84+row*76+66)return
        when(premiumPage){
            1->when(row){
                0->{val before=progress.coins;progress=progressDb.gift(profile);if(progress.coins>before){giftAmount=progress.coins-before;giftFxStart=System.nanoTime();premiumPage=9;cue(8)}else message(tr("Cadou zilnic","Daily gift"),tr("Deja revendicat.","Already claimed."))}
                1->showMissions()
                2->message(tr("Evoluții","Evolutions"),(if(romanian)Evolution.namesRo else Evolution.names).mapIndexed{i,n->(if(i<=progress.bestStage)"✓ " else "🔒 ")+n+" — "+Evolution.thresholds[i]}.joinToString("\n")+"\nPrestige: "+Evolution.prestige(level))
                3->message(tr("Istoric","History"),progressDb.history(profile).joinToString("\n").ifBlank{tr("Niciun meci.","No matches.")})
                4->{premiumPage=0;statsOpen=true}
            }
            2->when(row){0->showDragons();1->{premiumPage=0;skinsOpen=true};2->{premiumPage=0;designerOpen=true};3->showAccessories();4->{modeReturn=2;premiumPage=8}}
            3->when(row){0->{val before=progress.eggs;progress=progressDb.buyEgg(profile);message(tr("Magazin","Shop"),if(progress.eggs>before)tr("Ou cumpărat!","Egg purchased!")else tr("Diamante insuficiente sau colecție completă.","Not enough gems or collection complete."))}
                in 1..3-> { val item=row;AlertDialog.Builder(host).setTitle(tr("Accesoriu","Accessory")).setMessage(tr("Cumperi și echipezi?","Purchase and equip?")).setPositiveButton("OK"){_,_->val old=progress;progress=progressDb.cosmetic(profile,item);if(progress==old && progress.accessory!=item)message(tr("Magazin","Shop"),tr("Fonduri insuficiente.","Insufficient funds."));invalidate()}.setNegativeButton(tr("Anulează","Cancel"),null).show() }
                4->showArenas()
            }
            4->when(row){
                0->{val choices=arrayOf(tr("Schimbă profilul","Switch profile"),tr("Editează numele","Edit name"));AlertDialog.Builder(host).setItems(choices){_,i->if(i==0)chooseProfile()else {val edit=EditText(host);edit.setSingleLine(true);edit.setText(name);AlertDialog.Builder(host).setTitle(tr("Nume","Name")).setView(edit).setPositiveButton("OK"){_,_->name=edit.text.toString().trim().take(14).ifBlank{"YOU"};saveOptions();invalidate()}.setNegativeButton(tr("Anulează","Cancel"),null).show()}}.show()}
                1->{premiumPage=0;customOpen=true}
                2->{premiumPage=0;extrasOpen=true}
                3->{sound=!sound;saveOptions()}
                4->{premiumPage=0;showHelp=true}
            }
        }
    }
    private fun showAccessories() {
        val labels=arrayOf(tr("Fără accesoriu","No accessory"),tr("Aureolă aurie","Golden halo"),tr("Coroană de cristal","Crystal crown"),tr("Urme stelare","Star trail"))
        AlertDialog.Builder(host).setTitle(tr("Echipează","Equip")).setItems(labels.mapIndexed{i,n->n+if(i==0 || progress.cosmetics and (1 shl i)!=0) " ✓" else " 🔒"}.toTypedArray()){_,i->progress=progressDb.equip(profile,i);invalidate()}.setNegativeButton(tr("Închide","Close"),null).show()
    }
    private fun modal(c:Canvas,title:String,height:Float):Float {
        box(c,0f,0f,w,h,0xDD10111B.toInt(),0f)
        val y=h/2-height/2
        box(c,18f,y,w-18,y+height,panel,24f)
        text(c,title,w/2,y+40,24f,white,true)
        return y
    }
    private fun drawExtras(c:Canvas) {
        val y=modal(c,"EXTRAS",440f)
        text(c,"ADAPTIVE EASY: "+if(adaptive) "ON" else "OFF",w/2,y+90,14f,skins[1],true)
        text(c,"SMART CAMERA: "+if(smartCamera) "ON" else "OFF",w/2,y+140,14f,skins[1],true)
        text(c,"SPECIAL ARENA: "+if(specials) "ON" else "OFF",w/2,y+190,14f,skins[1],true)
        text(c,"LOCAL PROFILE: "+(profile+1)+" ›",w/2,y+240,14f,skins[1],true)
        text(c,"DESIGN YOUR SNAKE ›",w/2,y+285,14f,skins[1],true)
        text(c,"COMFORT & BACKUP ›",w/2,y+330,14f,skins[1],true)
        button(c,"DONE",y+372)
    }
    private fun drawPolish(c:Canvas) {
        val y=modal(c,"COMFORT & BACKUP",440f)
        text(c,"MUSIC: "+if(musicEnabled) "ON" else "OFF",w/2,y+83,14f,skins[1],true)
        text(c,"BATTERY SAVER: "+if(batterySaver) "ON" else "OFF",w/2,y+133,14f,skins[1],true)
        text(c,"BOOST SIDE: "+if(rightBoost) "RIGHT" else "LEFT",w/2,y+183,14f,skins[1],true)
        text(c,"SENSITIVITY: "+arrayOf("HIGH","NORMAL","LOW")[sensitivity],w/2,y+233,14f,skins[1],true)
        text(c,"EXPORT BACKUP ›",w/2,y+283,14f,skins[1],true)
        text(c,"IMPORT BACKUP ›",w/2,y+333,14f,skins[1],true)
        button(c,"DONE",y+372)
    }
    private fun backupPicker(export:Boolean) {
        saveOptions();persistRecord()
        val intent=Intent(if(export) Intent.ACTION_CREATE_DOCUMENT else Intent.ACTION_OPEN_DOCUMENT)
        intent.addCategory(Intent.CATEGORY_OPENABLE);intent.type="application/json"
        if(export)intent.putExtra(Intent.EXTRA_TITLE,"SnakeArena-backup.json")
        try { host.startActivityForResult(intent,if(export) 81 else 82) }
        catch(_:Exception){backupMessage(false)}
    }
    private fun backupMessage(ok:Boolean) {
        AlertDialog.Builder(host).setMessage(if(ok) { if(romanian) "Operațiune reușită." else "Backup operation successful." } else { if(romanian) "Fișierul nu a putut fi procesat." else "Could not process backup." })
            .setPositiveButton("OK",null).show()
    }
    fun backupResult(code:Int,uri:Uri) {
        if(game!=null || code !in 81..82)return
        try {
            if(code==81) {
                val json=ProfileBackup.encode(List(3){ i -> profileFile(i).all + progressDb.load(i,profileFile(i).getInt("xp",0),profileFile(i).getInt("theme",0)).map().mapKeys { "evo_"+it.key } },profile)
                host.contentResolver.openOutputStream(uri,"wt")?.use { it.write(json.toByteArray(Charsets.UTF_8)) } ?: error("No stream")
                backupMessage(true)
            } else {
                val data=host.contentResolver.openInputStream(uri)?.use { input ->
                    val output=java.io.ByteArrayOutputStream();val buffer=ByteArray(4096)
                    while(true){val n=input.read(buffer);if(n<0)break;if(output.size()+n>65536)error("Too large");output.write(buffer,0,n)}
                    output.toString("UTF-8")
                } ?: error("No stream")
                val restored=ProfileBackup.decode(data)
                AlertDialog.Builder(host).setTitle(if(romanian) "Importă backup?" else "Import backup?")
                    .setMessage(if(romanian) "Acest fișier înlocuiește toate cele 3 profiluri locale." else "This file replaces all three local profiles.")
                    .setNegativeButton(if(romanian) "Anulează" else "Cancel",null)
                    .setPositiveButton(if(romanian) "Importă" else "Import"){_,_->
                        try {
                            for(i in 0..2) {
                                val edit=profileFile(i).edit().clear()
                                for((key,value) in restored.profiles[i]) if(!key.startsWith("evo_")) when(value) { is Int->edit.putInt(key,value);is Boolean->edit.putBoolean(key,value);is String->edit.putString(key,value) }
                                check(edit.commit())
                            }
                            progressDb.restore(restored.profiles);switchProfile(restored.active,true);backupMessage(true)
                        }catch(_:Exception){backupMessage(false)}
                    }.show()
            }
        }catch(_:Exception){backupMessage(false)}
    }

    private fun tr(ro:String,en:String)=if(romanian)ro else en
    private fun showProgress() {
        progress=progressDb.load(profile)
        val options=arrayOf(tr("Arene & teme","Arenas & themes"),tr("Cadou zilnic","Daily gift"),tr("Misiuni zilnice","Daily missions"),tr("Colecția dragonilor","Dragon collection"),tr("Magazin: ou de dragon (15 diamante)","Shop: dragon egg (15 gems)"),tr("Evoluții & prestigiu","Evolutions & prestige"),tr("Istoric meciuri","Match history"),tr("Statistici & realizări","Stats & achievements"))
        AlertDialog.Builder(host).setTitle(tr("Recompense","Rewards")+" • "+progress.coins+" ◉  "+progress.gems+" ◆  "+progress.trophies+" 🏆").setItems(options){_,i->
            when(i){
                0->showArenas()
                1->{val before=progress.coins;progress=progressDb.gift(profile);message(tr("Cadou zilnic","Daily gift"),if(progress.coins>before) "+"+(progress.coins-before)+" ◉ • "+tr("Serie: ","Streak: ")+progress.streak else tr("Deja revendicat sau data dispozitivului a fost modificată.","Already claimed or device date changed."))}
                2->showMissions()
                3->showDragons()
                4->{val before=progress.eggs;progress=progressDb.buyEgg(profile);message(tr("Magazin","Shop"),if(progress.eggs>before)tr("Ou cumpărat!","Egg purchased!")else tr("Diamante insuficiente sau colecție completă.","Not enough gems or collection complete."))}
                5->message(tr("Evoluții","Evolutions"),(if(romanian) Evolution.namesRo else Evolution.names).mapIndexed{n,title->(if(n<=progress.bestStage)"✓ " else "🔒 ")+title+" — "+Evolution.thresholds[n]}.joinToString("\n")+"\n\nPrestige: "+Evolution.prestige(level))
                6->message(tr("Istoric meciuri","Match history"),progressDb.history(profile).joinToString("\n").ifBlank{tr("Niciun meci nou.","No new matches.")})
                7->{statsOpen=true;invalidate()}
            }
            invalidate()
        }.setNegativeButton(tr("Închide","Close"),null).show()
    }
    private fun message(title:String,body:String) {
        AlertDialog.Builder(host).setTitle(title).setMessage(body).setPositiveButton("OK",null).show();invalidate()
    }
    private fun showArenas() {
        progress=progressDb.load(profile);galleryReturn=premiumPage;galleryIndex=themeIndex;premiumPage=5;invalidate()
    }
    private fun legacyArenaDialog() {
        val labels=themeNames.mapIndexed{i,title->
            val owned=progress.arenas and (1 shl i)!=0
            val requirement=when(i){9->tr("Prima evoluție în dragon","First dragon evolution");10->tr("Nivel 50 + un boss învins","Level 50 + one boss defeated");else->if(Evolution.arenaPrices[i]>0)Evolution.arenaPrices[i].toString()+" ◉" else tr("Nivel ","Level ")+Evolution.arenaLevels[i]}
            (if(owned) "✓ " else "🔒 ")+title+(if(owned) "" else " — "+requirement)+(if(i==themeIndex) " ★" else "")
        }.toTypedArray()
        AlertDialog.Builder(host).setTitle(tr("Arene","Arenas")+" • "+progress.coins+" ◉").setItems(labels){_,i->
            if(progress.arenas and (1 shl i)!=0){themeIndex=i;saveOptions();invalidate()}
            else if(Evolution.eligible(i,progress,level)) {
                AlertDialog.Builder(host).setTitle(themeNames[i]).setMessage(tr("Deblochezi arena?","Unlock arena?")+" "+Evolution.arenaPrices[i]+" ◉")
                    .setPositiveButton(tr("Deblochează","Unlock")){_,_->progress=progressDb.unlock(profile,i,level);if(progress.arenas and (1 shl i)!=0){themeIndex=i;saveOptions()};invalidate()}.setNegativeButton(tr("Anulează","Cancel"),null).show()
            } else message(themeNames[i],tr("Condiții neîndeplinite.","Requirements not met."))
        }.setNegativeButton(tr("Închide","Close"),null).show()
    }
    private fun showMissions() {
        progress=progressDb.load(profile)
        val goals=arrayOf(tr("Adună 500 alimente","Collect 500 food"),tr("Elimină 5 adversari","Defeat 5 opponents"),tr("Joacă 600 secunde","Play 600 seconds"))
        val values=intArrayOf(progress.dailyFood,progress.dailyKills,progress.dailySeconds)
        val targets=intArrayOf(500,5,600)
        val labels=goals.mapIndexed{i,g->g+" • "+min(values[i],targets[i])+"/"+targets[i]+if(progress.dailyMask and (1 shl i)!=0) " ✓" else " • 150 ◉ + 2 ◆"}.toTypedArray()
        AlertDialog.Builder(host).setTitle(tr("Misiuni — atinge pentru recompensă","Missions — tap to claim")).setItems(labels){_,i->
            val before=progress.dailyMask;progress=progressDb.mission(profile,i)
            message(goals[i],if(progress.dailyMask!=before)tr("Recompensă obținută!","Reward claimed!")else tr("Incompletă sau deja revendicată.","Incomplete or already claimed."))
        }.setNegativeButton(tr("Închide","Close"),null).show()
    }
    private fun showDragons() {
        progress=progressDb.load(profile);galleryReturn=premiumPage;galleryIndex=progress.activeDragon.coerceAtLeast(0);premiumPage=6;invalidate()
    }
    private fun legacyDragonDialog() {
        val names=if(romanian)Evolution.dragonNamesRo else Evolution.dragonNames
        val labels=listOf(tr("Eclozează următorul ou","Hatch next egg")+" ("+progress.eggs+")",tr("Aspect standard","Default appearance"))+names.mapIndexed{i,n->(if(progress.dragons and (1 shl i)!=0)"✓ " else "🔒 ")+n+(if(progress.activeDragon==i)" ★" else "")}
        AlertDialog.Builder(host).setTitle(tr("Colecția dragonilor","Dragon collection")).setItems(labels.toTypedArray()){_,i->
            if(i==0){val old=progress.dragons;progress=progressDb.hatch(profile);message(tr("Ou de dragon","Dragon egg"),if(old!=progress.dragons)tr("Dragon nou deblocat!","New dragon unlocked!")else tr("Ai nevoie de un ou sau ai colecția completă.","Need an egg or collection is complete."))}
            else {progress=progressDb.selectDragon(profile,i-2);invalidate()}
        }.setNegativeButton(tr("Închide","Close"),null).show()
    }
    private fun drawEvolution(c:Canvas,v:Snake,stage:Int,time:Float) {
        val r=v.radius
        c.save();c.translate(v.x,v.y);c.rotate(v.angle*180f/PI.toFloat())
        paint.style=Paint.Style.FILL
        val dragonColors=intArrayOf(0xFFFF7744.toInt(),0xFF79DEFF.toInt(),0xFFFFE66D.toInt(),0xFFB88CFF.toInt(),0xFFF9A8DD.toInt(),0xFF7E9EFF.toInt())
        val col=if(stage>=5)dragonColors[if(progress.activeDragon>=0)progress.activeDragon else (stage-5).coerceIn(0,5)] else skins[10]
        if(stage>=5) {
            val flap=sin(time*7f)*r*.35f
            for(side in eyeSides) {
                val d=side.toFloat()
                fxPath.reset();fxPath.moveTo(-r*.6f,d*r*.5f);fxPath.lineTo(-r*1.7f,d*(r*2.7f+flap));fxPath.lineTo(-r*2.5f,d*r*1.6f);fxPath.lineTo(-r*1.3f,d*r*.65f);fxPath.close()
                paint.color=col;c.drawPath(fxPath,paint)
                paint.color=0x44FFFFFF;c.drawPath(fxPath,paint)
            }
            if(v.boosting && quality){circle(c,-r*2.7f,0f,r*.5f,col);circle(c,-r*3.3f,0f,r*.3f,skins[0])}
        }
        for(side in eyeSides) {
            val d=side.toFloat()
            fxPath.reset();fxPath.moveTo(-r*.2f,d*r*.7f);fxPath.lineTo(-r*.8f,d*r*(if(stage>=5)1.65f else 1.3f));fxPath.lineTo(r*.4f,d*r*.8f);fxPath.close();paint.color=col;c.drawPath(fxPath,paint)
        }
        if(stage>=7) circle(c,0f,0f,r*.28f,col)
        c.restore()
    }

    private fun drawDesigner(c:Canvas) {
        val y=modal(c,"CUSTOM SNAKE",390f)
        box(c,w/2-55,y+61,w/2+55,y+119,skins[customColor],25f)
        circle(c,w/2-26,y+90,9f,skins[customAccent])
        circle(c,w/2-4,y+90,9f,skins[customAccent])
        circle(c,w/2+28,y+84,5f,white);circle(c,w/2+36,y+96,5f,white)
        text(c,"BODY COLOR",w*.25f,y+163,12f,white,true)
        circle(c,w*.70f,y+157,14f,skins[customColor])
        text(c,"ACCENT COLOR",w*.25f,y+208,12f,white,true)
        circle(c,w*.70f,y+202,14f,skins[customAccent])
        text(c,"EYES: "+(customEyes+1),w/2,y+253,13f,skins[1],true)
        text(c,"ACCESSORY: "+(customHat+1),w/2,y+296,13f,skins[1],true)
        button(c,"USE SKIN",y+322)
    }
    private fun drawCustom(c:Canvas) {
        val y=modal(c,"ARENA SETUP",500f)
        text(c,"ARENA SIZE",w/2,y+77,12f,muted,true)
        text(c,"PARTICIPANTS",w/2,y+166,12f,muted,true)
        val labels=arrayOf("SMALL","CLASSIC","LARGE")
        for(i in 0..2) {
            val l=30f+i*(w-60)/3;val r=30f+(i+1)*(w-60)/3-4f
            box(c,l,y+88,r,y+133,if(i==sizeIndex) skins[0] else dark,10f)
            text(c,labels[i],(l+r)/2,y+116,12f,if(i==sizeIndex) dark else white,true)
            box(c,l,y+177,r,y+222,if(i==countIndex) skins[0] else dark,10f)
            text(c,counts[i].toString(),(l+r)/2,y+205,14f,if(i==countIndex) dark else white,true)
        }
        text(c,"EFFECTS: "+if(quality) "HIGH" else "LOW",w/2,y+260,14f,skins[1],true)
        text(c,"FPS COUNTER: "+if(fpsDisplay) "ON" else "OFF",w/2,y+296,14f,skins[1],true)
        text(c,"THEME: "+themeNames[themeIndex]+" ›",w/2,y+332,14f,skins[1],true)
        text(c,"LANGUAGE: "+if(romanian) "ROMÂNĂ" else "ENGLISH",w/2,y+373,14f,skins[1],true)
        button(c,"DONE",y+423)
    }
    private fun drawSkins(c:Canvas) {
        val y=modal(c,"SKIN COLLECTION",510f)
        text(c,"LEVEL "+level+"  •  "+unlocked+"/"+skins.size+" UNLOCKED",w/2,y+67,12f,muted,true)
        for(i in skins.indices) {
            val x=w/2+(i%4-1.5f)*72f
            val yy=y+109+(i/4)*75f
            if(skin==i)circle(c,x,yy,24f,white)
            circle(c,x,yy,20f,if(i==15) skins[customColor] else skins[i])
            circle(c,x-5,yy-5,7f,0x55FFFFFF)
            if(!skinAvailable(i))circle(c,x,yy,20f,0xBB141522.toInt())
            text(c,if(skinAvailable(i)) skinNames[i] else "LV "+(3+(i-8)*2),x,yy+32,11f,muted,true)
        }
        button(c,"DONE",y+440)
    }
    private fun drawHelp(c:Canvas) {
        val y=modal(c,"HOW TO PLAY",400f)
        val lines=listOf("Drag anywhere to steer your snake.","Hold BOOST to speed up (costs score).","Eat orbs to grow. Avoid bodies and borders.","Magnet / Mega: pull nearby food.","Shield: temporary collision protection.","Speed: faster movement. 2X: double food.","Royale: stay inside the shrinking zone.","Easy Endless: 3 rescues, slower pace.","Practice: no elimination, no records.")
        for((i,line) in lines.withIndex())text(c,line,w/2,y+78+i*25f,12f,white,true)
        button(c,"GOT IT",y+326)
    }
    private fun drawAchievements(c:Canvas) {
        val y=modal(c,"ACHIEVEMENTS",490f)
        val achieved=badges()
        text(c,achieved.count{it}.toString()+"/"+achieved.size+" UNLOCKED",w/2,y+65,12f,muted,true)
        for(i in badgeTitles.indices) {
            val yy=y+83+i*54
            box(c,32f,yy,w-32,yy+48,dark,12f)
            circle(c,54f,yy+24,14f,if(achieved[i]) skins[0] else panel)
            text(c,if(achieved[i]) "✓" else "·",54f,yy+29,16f,if(achieved[i]) dark else muted,true)
            text(c,badgeTitles[i],77f,yy+20,12f,if(achieved[i]) skins[0] else white)
            text(c,badgeHints[i],77f,yy+36,11f,muted,false,false)
        }
        button(c,"BACK",y+418)
    }
    private fun drawStats(c:Canvas) {
        box(c,0f,0f,w,h,0xCC10111B.toInt(),0f)
        val y=h/2-235
        box(c,20f,y,w-20,y+470,panel,24f)
        text(c,"CAREER STATS",w/2,y+42,25f,white,true)
        val rows=listOf("Completed games" to gamesPlayed,"Best score" to record,"Total kills" to totalKills,"Best kills" to bestKills,"Royale wins" to wins,"Longest run (s)" to bestTime,"Level" to level,"XP" to xp,"Top 3 runs" to podiums)
        for((i,row) in rows.withIndex()) {
            val yy=y+81+i*30f
            text(c,row.first,43f,yy,15f,muted)
            text(c,row.second.toString(),w-70,yy,15f,white,true)
        }
        button(c,"ACHIEVEMENTS ›",y+342,0xFF3B4260.toInt())
        button(c,"CLOSE",y+405)
    }
    private fun drawArena(c: Canvas, a: Arena) {
        val p = a.player
        val detail=renderTier>0
        val ultra=renderTier==2
        val baseZoom=if(smartCamera) (.86f-min(.30f,p.score/4000f)-if(p.boosting) .07f else 0f).coerceAtLeast(.48f) else .82f-min(.22f,p.score/5000f)
        val desiredZoom=baseZoom+(if(detail && a.elapsed<evolutionFxUntil) .10f*sin(((evolutionFxUntil-a.elapsed)/1.7f).coerceIn(0f,1f)*PI.toFloat()) else 0f)
        if(!paused && !a.finished) {
            cameraZoom+=(desiredZoom-cameraZoom)*.12f
            val look=if(smartCamera) 45f else 0f
            camX+=(p.x+cos(p.angle)*look-camX)*.20f
            camY+=(p.y+sin(p.angle)*look-camY)*.20f
        }
        val zoom=cameraZoom
        val cx = w/2; val cy = h/2
        val focusX=if(smartCamera)camX else p.x
        val focusY=if(smartCamera)camY else p.y
        val l = focusX-cx/zoom; val r = focusX+cx/zoom
        val t = focusY-cy/zoom; val b = focusY+cy/zoom
        c.save(); c.translate(cx,cy); c.scale(zoom,zoom); c.translate(-focusX,-focusY)
        // Draw world-fixed regions in the same camera transform; no scenery follows the player.
        box(c,l,t,r,b,0xFF080E20.toInt(),0f)
        for(region in a.regions){
            val rl=max(l,region.left);val rt=max(t,region.top);val rr=min(r,region.right);val rb=min(b,region.bottom)
            if(rr<=rl || rb<=rt)continue
            val th=region.theme
            c.save();c.clipRect(rl,rt,rr,rb)
            if(th==0 || th==3 || th==10){
                c.translate(region.left,region.top)
                polishArt.worldSpace(c,rl-region.left,rt-region.top,rr-region.left,rb-region.top,region.right-region.left,th,a.elapsed,detail)
            }else{
                art.floor(c,rl,rt,rr,rb,th,themeBg[th],themeGrid[th])
                if(th==9){c.translate(region.left,region.top);polishArt.worldPlanets(c,rl-region.left,rt-region.top,rr-region.left,rb-region.top,region.right-region.left,th)}
            }
            c.restore()
            c.save();c.clipRect(rl,rt,rr,rb);ultimateScene.scenery(c,region,rl,rt,rr,rb,renderTier);c.restore()
        }
        if(a.connectedRun){paint.style=Paint.Style.STROKE;paint.strokeWidth=2f;paint.color=0x4478D9FF;c.drawLine(a.worldSize/2,0f,a.worldSize/2,a.worldSize,paint);c.drawLine(0f,a.worldSize/2,a.worldSize,a.worldSize/2,paint)}
        for(zone in a.hazards) if(zone.x in l-zone.radius..r+zone.radius && zone.y in t-zone.radius..b+zone.radius){
            art.zone(c,zone.x,zone.y,zone.radius,zone.theme,a.elapsed,zone.theme!=8 || a.elapsed%8f>=3f,detail)
        }
        paint.style=Paint.Style.STROKE
        paint.color = 0xFFFF657A.toInt(); paint.strokeWidth = 6f
        c.drawRect(0f,0f,a.worldSize,a.worldSize,paint)
        paint.style = Paint.Style.FILL
        if(a.safeInset>0f) {
            val z=a.safeInset;val edge=a.worldSize-z
            paint.color=0x44FF405A
            c.drawRect(0f,0f,a.worldSize,z,paint)
            c.drawRect(0f,edge,a.worldSize,a.worldSize,paint)
            c.drawRect(0f,z,z,edge,paint)
            c.drawRect(edge,z,a.worldSize,edge,paint)
            paint.style=Paint.Style.STROKE;paint.color=0xFFFF657A.toInt();paint.strokeWidth=5f
            c.drawRect(z,z,edge,edge,paint);paint.style=Paint.Style.FILL
        }
        for(territory in a.territories)if(territory.x in l-110..r+110 && territory.y in t-110..b+110)polishArt.territory(c,territory,a.elapsed)
        for(crystal in a.crystals)if(crystal.hp>0 && crystal.x in l-30..r+30 && crystal.y in t-30..b+30)polishArt.crystal(c,crystal.x,crystal.y,crystal.hp)
        if(a.raid.active && a.raid.x in l-180..r+180 && a.raid.y in t-180..b+180){
            polishArt.raid(c,a.raid,a.elapsed,detail)
            art.head(c,a.raid.x,a.raid.y,43f,a.elapsed*.4f,0xFFCB75FF.toInt(),8,0,a.elapsed)
            text(c,tr("BOSS MONDIAL","WORLD BOSS"),a.raid.x,a.raid.y-80,17f,white,true,translate=false)
        }
        for(portal in a.portals)if(portal.x in l-60..r+60 && portal.y in t-60..b+60)polishArt.portal(c,portal.x,portal.y,a.elapsed,detail)
        if(!a.practice && !a.royale && !a.vaultFound && a.vault.x in l..r && a.vault.y in t..b)polishArt.portal(c,a.vault.x,a.vault.y,a.elapsed,false)
        for (o in a.food) if (!o.eaten && o.x in l..r && o.y in t..b) {
            if(o.power!=Power.FOOD) {
                polishArt.pickup(c,o.x,o.y,19f,o.power,o.treasure,o.cache,a.elapsed,detail)
            } else {
                if(o.value>1)polishArt.giantFood(c,o.x,o.y,skins[o.color],o.value,o.drift!=0f,a.elapsed,detail)
                else if(o.remains && detail)polishArt.remains(c,o.x,o.y,skins[o.color],a.elapsed)
                else if(detail) art.food(c,o.x,o.y,a.themeAt(o.x,o.y),skins[o.color]) else circle(c,o.x,o.y,4.7f,skins[o.color])
            }
        }
        if(detail)for(fx in a.defeatFx)if(fx.x in l..r && fx.y in t..b){
            val q=((a.elapsed-fx.born)/.48f).coerceIn(0f,1f);val col=skins[fx.color]
            paint.style=Paint.Style.STROKE;paint.strokeWidth=2f;paint.color=(col and 0x00FFFFFF) or (((1-q)*170).toInt() shl 24);c.drawCircle(fx.x,fx.y,12f+q*42f,paint)
            for(j in 0..7){val angle=j*PI.toFloat()/4;circle(c,fx.x+cos(angle)*q*43f,fx.y+sin(angle)*q*43f,3f*(1-q),(col and 0x00FFFFFF) or (((1-q)*220).toInt() shl 24))}
        }
        for(fx in sparks) if(fx.x in l..r && fx.y in t..b) {
            val alpha=(fx.life*310).toInt().coerceIn(0,200)
            circle(c,fx.x,fx.y,2f+fx.life*5f,(fx.color and 0x00FFFFFF) or (alpha shl 24))
        }
        for (v in a.snakes) if (v.alive || v===p) {
            if(v.x !in l-140..r+140 || v.y !in t-140..b+140) {
                if(v.body.none { it.x in l..r && it.y in t..b }) continue
            }
            val baseColor = if(v===p && lastStage>=5 && a.hybrid in 0..5)Domination.hybrids[a.hybrid].color else if(v===p && lastStage>=5)lineageColor() else if(v.skin==15) skins[customColor] else skins[v.skin]
            val color=if(v===p)legendaryColor(baseColor)else baseColor
            path.reset(); path.moveTo(v.x,v.y)
            if(detail){var px=v.x;var py=v.y;for(pt in v.body){path.quadTo(px,py,(px+pt.x)/2,(py+pt.y)/2);px=pt.x;py=pt.y};path.lineTo(px,py)}else for(pt in v.body) path.lineTo(pt.x,pt.y)
            paint.style = Paint.Style.STROKE; paint.strokeJoin=Paint.Join.ROUND; paint.strokeCap=Paint.Cap.ROUND
            if(detail) {c.save();c.translate(4f,6f);paint.strokeWidth=v.radius*2+5;paint.color=0x66070A12;c.drawPath(path,paint);c.restore();paint.strokeWidth=v.radius*2+10; paint.color=(color and 0x00FFFFFF) or (if(v===p && legendarySkin>0)0x55000000 else 0x22000000); c.drawPath(path,paint) }
            paint.strokeWidth=v.radius*2+4; paint.color=0xFF10101C.toInt(); c.drawPath(path,paint)
            paint.strokeWidth=v.radius*2; paint.color=art.shade(color,-.30f); c.drawPath(path,paint)
            paint.strokeWidth=v.radius*1.65f; paint.color=color; c.drawPath(path,paint)
            paint.strokeWidth=v.radius*.7f; paint.color=art.shade(color,.32f); c.drawPath(path,paint)
            if(detail && (v.skin>=8 || v===p || v.boss || Domination.aiStage(v.score)>=5)) {
                var idx=0
                val stride=UltimateQuality.detailStride(renderTier,zoom)
                for(pt in v.body) {
                    if(idx%stride==0 && pt.x in l..r && pt.y in t..b) {
                        val shimmer=(85+sin(a.elapsed*5f-idx*.25f)*55).toInt().coerceIn(0,255)
                        if(ultra && (v===p || v.boss)){val prev=if(idx==0)null else v.body[idx-1];val angle=if(prev==null)v.angle else atan2(prev.y-pt.y,prev.x-pt.x);art.bodySegment(c,pt.x,pt.y,v.radius*(.75f+.20f*UltimateQuality.taper(idx.toFloat()/max(1,v.body.size-1))),color,angle)}else if(v===p || v.boss)art.scaleMark(c,pt.x,pt.y,v.radius*.86f,color)else circle(c,pt.x,pt.y,v.radius*.56f,(shimmer shl 24) or 0x00FFFFFF)
                    }
                    idx++
                }
            }
            if(v.skin>=12 && !(v===p && lastStage>=5)) {
                var ix=v.body.size-1
                while(ix>=0) {
                    val pt=v.body[ix]
                    if(pt.x in l-25..r+25 && pt.y in t-25..b+25) {
                        val special=when(v.skin) {
                            12 -> { rainbow[0]=(ix*19f+a.elapsed*65f)%360f;rainbow[1]=.72f;rainbow[2]=1f;Color.HSVToColor(rainbow) }
                            13 -> pastel[(ix/3)%pastel.size]
                            15 -> if((ix/3)%2==0) skins[customColor] else skins[customAccent]
                            else -> if((ix+a.elapsed.toInt())%5==0) white else color
                        }
                        circle(c,pt.x,pt.y,v.radius*.87f,special)
                        if(v.skin==14 && quality && ix%4==0) circle(c,pt.x+v.radius*.3f,pt.y-v.radius*.3f,2.2f,white)
                    }
                    ix--
                }
            }
            val bite=BiteMotion.openness(a.elapsed-v.biteAt,v.biteDuration)
            if(detail || v===p && quality && !batterySaver) art.head(c,v.x,v.y,v.radius,v.angle,color,if(v===p)lastStage else if(v.invader)7 else if(v.boss || a.mode==RunMode.DRAGON_WARS)5 else if(a.domination)Domination.aiStage(v.score)else 0,if(v===p && a.hybrid==5)1 else if(v===p)lineage.ordinal else if(a.domination)v.id%3 else 0,a.elapsed,bite)
            else {circle(c,v.x,v.y,v.radius,color)
                for(side in eyeSides){val ex=v.x+cos(v.angle)*v.radius*.48f+cos(v.angle+1.57f)*v.radius*.52f*side;val ey=v.y+sin(v.angle)*v.radius*.48f+sin(v.angle+1.57f)*v.radius*.52f*side;circle(c,ex,ey,v.radius*.36f,white);circle(c,ex+cos(v.angle)*2,ey+sin(v.angle)*2,v.radius*.17f,dark)}
                if(v===p && lastStage>=2)drawEvolution(c,v,lastStage,a.elapsed)
                art.mouth(c,v.x,v.y,v.radius,v.angle,color,bite)
            }
            val age=a.elapsed-v.swallowAt
            if(age in .10f..(.10f+BiteMotion.SWALLOW) && v.body.isNotEmpty() && (quality || v===p)){
                val q=BiteMotion.swallow(age);val idx=(q*min(24,v.body.lastIndex)).toInt();val pt=v.body[idx];val radius=v.radius*(1f+.22f*sin(q*PI.toFloat()));circle(c,pt.x,pt.y,radius,(skins[v.swallowColor] and 0x00FFFFFF) or (((1f-q)*145).toInt() shl 24));paint.style=Paint.Style.STROKE;paint.strokeWidth=1.5f;paint.color=0x99FFFFFF.toInt();c.drawCircle(pt.x,pt.y,radius,paint)
            }
            if(v===p && progress.accessory==3){var j=0;for(pt in v.body){if(j++%8==0 && pt.x in l..r && pt.y in t..b)circle(c,pt.x,pt.y+v.radius,2.4f,skins[1])}}
            else if(v===p && progress.accessory!=0)drawAccessory(c,v.x,v.y-v.radius-8,v.radius*.8f,progress.accessory)
            if(v.skin==15 && customHat==1) crown(c,v.x,v.y-v.radius-8f,9f)
            if(v.skin==15 && customHat==2) {circle(c,v.x-5,v.y-v.radius-2,5f,skins[customAccent]);circle(c,v.x+5,v.y-v.radius-2,5f,skins[customAccent])}
            if(v===p && lastStage>=5 && detail){val wingPulse=(sin(a.elapsed*7f)+1f)*.5f;paint.style=Paint.Style.STROKE;paint.color=((60+wingPulse*80).toInt() shl 24) or (color and 0x00FFFFFF);paint.strokeWidth=1.6f;c.drawCircle(v.x,v.y,v.radius*(1.9f+wingPulse*.2f),paint)}
            if(v===p && a.elapsed<evolutionFxUntil && quality) {
                val remaining=(evolutionFxUntil-a.elapsed)/1.7f
                paint.style=Paint.Style.STROKE;paint.strokeWidth=3f
                for(i in 0..2){paint.color=((remaining*160).toInt().coerceIn(0,255) shl 24) or 0x00FFE6A1;c.drawCircle(v.x,v.y,v.radius+12f+(1-remaining)*65f+i*9f,paint)}
            }
            if(v===p && a.elapsed<a.flightUntil){paint.style=Paint.Style.STROKE;paint.strokeWidth=2.5f;paint.color=0xAAE7FAFF.toInt();c.drawOval(v.x-v.radius*2,v.y-v.radius,v.x+v.radius*2,v.y+v.radius,paint)}
            if(a.clanRun && !v.boss && !v.invader){val cc=polishArt.clanColor(Domination.clan(v.id));circle(c,v.x,v.y-v.radius-24f,3.8f,cc)}
            if(v.boss && v.bossPhase==1 && quality){paint.style=Paint.Style.STROKE;paint.strokeWidth=3f;paint.color=0x99FFCF70.toInt();c.drawLine(v.x,v.y,v.x+cos(v.bossAim)*250f,v.y+sin(v.bossAim)*250f,paint)}
            if(v.boss) { paint.style=Paint.Style.STROKE;paint.color=if(v.bossPhase==1)0xFFFFE192.toInt()else if(v.bossPhase==2)0xFFFF4E68.toInt()else 0xFFFF8B4F.toInt();paint.strokeWidth=3f;c.drawCircle(v.x,v.y,v.radius+12f+sin(a.elapsed*6f)*3f,paint) }
            if(v.shield>0f) {
                paint.style=Paint.Style.STROKE; paint.color=0x886FFFE8.toInt(); paint.strokeWidth=2f
                c.drawCircle(v.x,v.y,v.radius+6f+sin(a.elapsed*7f)*2f,paint)
            }
            if(v.boosting && v.score>12) {
                val tx=v.x-cos(v.angle)*v.radius*1.5f
                val ty=v.y-sin(v.angle)*v.radius*1.5f
                circle(c,tx,ty,v.radius*.65f,0x55FFFFFF)
                if(detail) for(i in 1..4) { val d=v.radius*(1.5f+i*.65f);circle(c,v.x-cos(v.angle)*d,v.y-sin(v.angle)*d,v.radius*(.65f-i*.10f),((75-i*14) shl 24) or (color and 0x00FFFFFF)) }
            }
            if(v.magnet>0 || v.mega>0) { paint.style=Paint.Style.STROKE;paint.color=0x6675DDFF;paint.strokeWidth=2f;c.drawCircle(v.x,v.y,v.reach,paint) }
            if(!a.practice && rank.firstOrNull()===v) {
                paint.style=Paint.Style.STROKE;paint.strokeWidth=2f;paint.color=skins[0]
                c.drawCircle(v.x,v.y,v.radius+9f,paint)
                crown(c,v.x,v.y-v.radius-27f+sin(a.elapsed*5f)*3f,12f)
            }
            text(c,if(v.boss) (if(v.bossPhase==1)tr("ATENȚIE","WARNING") else if(v.bossPhase==2)tr("ATAC","CHARGE") else if(v.bossPhase==3)tr("REPAUS","RECOVERY") else "BOSS")+" • "+LegendaryRules.bosses[a.themeAt(v.x,v.y)] else if(v.invader) "INVADER • "+v.name else if(v.id==a.rivalId) "RIVAL • "+v.name else v.name,v.x,v.y-v.radius-9,15f,if(v===p) skins[0] else white,true,translate=false)
        }
        if(a.clanRun && a.companion>=0 && p.alive){val col=intArrayOf(0xFFFF7444.toInt(),0xFF7BE8FF.toInt(),0xFFFFDB65.toInt(),0xFFA48AFF.toInt(),0xFFFF8ED0.toInt(),0xFF728FFF.toInt())[a.companion];circle(c,a.petX,a.petY+6f,11f,0x55000000);art.head(c,a.petX,a.petY,10f,p.angle,col,5,0,a.elapsed)}
        if(p.alive && detail)for(fx in a.consumeFx){
            val q=((a.elapsed-fx.born)/.24f).coerceIn(0f,1f)
            if(q<1f){if(fx.power!=Power.FOOD){paint.style=Paint.Style.STROKE;paint.strokeWidth=2f;paint.color=(polishArt.color(fx.power,fx.treasure) and 0x00FFFFFF) or (((1f-q)*180).toInt() shl 24);c.drawCircle(fx.x,fx.y,12f+q*30f,paint)};val mx=p.x+cos(p.angle)*p.radius;val my=p.y+sin(p.angle)*p.radius;val col=if(fx.power==Power.FOOD)skins[fx.color]else polishArt.color(fx.power,fx.treasure);val px=fx.x+(mx-fx.x)*q;val py=fx.y+(my-fx.y)*q;circle(c,px,py,(if(fx.remains)5f else 3.2f)*(1f-q*.7f),(col and 0x00FFFFFF) or (((1f-q)*230).toInt() shl 24))}
        }
        c.restore()
        if(a.clanRun && Domination.night(a.elapsed))box(c,0f,0f,w,h,0x33081532,0f)
        if(detail)polishArt.weather(c,w,h,a.themeAt(p.x,p.y),a.elapsed)
        box(c,w/2-91,12f,w/2+91,94f,0xE622263B.toInt())
        text(c,if(romanian)a.mode.ro else a.mode.en,w/2,30f,11f,muted,true,translate=false)
        text(c,p.score.toString(),w/2,58f,29f,white,true)
        val place=rank.indexOf(p)+1
        text(c,if(a.practice) "NO ELIMINATION" else "#"+(if(place==0) "–" else place.toString())+"/"+rank.size+"   •   "+p.kills+" KILLS",w/2,78f,12f,skins[0],true)
        box(c,w-49,13f,w-10,52f,panel,12f);text(c,"Ⅱ",w-29.5f,39f,20f,white,true)
        drawMap(c,a)
        if(a.clanRun){text(c,themeNames[a.themeAt(p.x,p.y)]+" • "+if(Domination.night(a.elapsed))tr("NOAPTE","NIGHT")else tr("ZI","DAY"),w/2,82f,9f,white,true,translate=false);text(c,tr("Teritorii ","Flags ")+a.territories.count{it.owner==0}+"/4 • "+tr("Raid ","Raid ")+(if(a.raid.active)ceil(a.raid.hp).toInt().toString()+"%"else (a.raid.next-a.elapsed).toInt().coerceAtLeast(0).toString()+"s"),w/2,96f,9f,skins[0],true,translate=false)}
        if(a.mode.ordinal>=3){val goal=a.objectiveProgress();val remain=(a.mode.seconds-a.elapsed.toInt()).coerceAtLeast(0);text(c,goal.first.coerceAtMost(goal.second).toString()+"/"+goal.second+" • "+remain+"s"+if(a.mode==RunMode.SURVIVAL)" • W"+a.wave else "",w/2,96f,10f,skins[1],true,translate=false)}
        if(!a.practice) {
        box(c,w-135,104f,w-8,231f,0xE622263B.toInt(),12f)
        text(c,"LEADERBOARD",w-71,121f,10f,muted,true)
        for((i,v) in rank.take(5).withIndex()){
            text(c,(i+1).toString(),w-127,139f+i*16,11f,skins[v.skin])
            text(c,v.name.take(9),w-111,139f+i*16,11f,white,translate=false)
            text(c,v.score.toString(),w-37,139f+i*16,11f,skins[v.skin])
        }
        text(c,"YOU "+p.score,w-71,220f,12f,skins[0],true)
        if (rank.isNotEmpty() && rank[0]!==p) {
            val lead=rank[0]
            val ang=atan2(lead.y-p.y,lead.x-p.x)
            val x=w/2+cos(ang)*min(w*.39f,h*.31f)
            val y=h/2+sin(ang)*min(w*.39f,h*.31f)
            c.save();c.rotate(ang*180f/PI.toFloat(),x,y)
            text(c,"➤",x,y,20f,skins[0],true);c.restore()
        }
        }
        circle(c,boostX,h-91,43f,if(boostId!=-1) 0xFFBE8727.toInt() else 0xAA394057.toInt())
        text(c,"»",boostX,h-91,33f,white,true);text(c,"BOOST",boostX,h-73,12f,white,true)
        if(lastStage>=5){val ax=if(rightBoost)58f else w-58f;circle(c,ax,h-155,29f,if(a.abilityCooldown<=0f)0xFF6D54B9.toInt()else 0xAA394057.toInt());text(c,if(a.abilityCooldown<=0f)"✦" else ceil(a.abilityCooldown).toInt().toString(),ax,h-151,19f,white,true,translate=false);text(c,tr("PUTERE","POWER"),ax,h-133,8f,white,true,translate=false)}
        if (steerId!=-1) {
            circle(c,originX,originY,30f,0x334DDBFF)
            val dx=pointerX-originX;val dy=pointerY-originY;val d=hypot(dx,dy).coerceAtLeast(1f)
            circle(c,originX+dx*min(1f,24f/d),originY+dy*min(1f,24f/d),12f,0xAAFFFFFF.toInt())
        } else text(c,"DRAG TO STEER",if(rightBoost)75f else w-75,h-73,11f,muted,true)
        if(a.combo>1 || a.elapsed<a.frenzyUntil)text(c,(if(a.combo>1)"COMBO ×"+a.combo+"  " else "")+(if(a.elapsed<a.frenzyUntil)"FRENZY ×2" else ""),w/2,h-117,12f,skins[0],true,translate=false)
        if(a.elapsed-a.abilityAt in 0f..1.1f && detail)polishArt.ability(c,w/2+(p.x-focusX)*zoom,h/2+(p.y-focusY)*zoom,p.angle,p.radius*zoom,a.elapsed-a.abilityAt,lineage.ordinal,a.dragon,a.hybrid,if(a.hybrid>=0)Domination.hybrids[a.hybrid].color else lineageColor())
        val activeCount=(if(p.mega>0f || p.magnet>0f)1 else 0)+(if(p.shield>0f && !a.practice)1 else 0)+(if(p.speedPower>0f)1 else 0)+(if(p.doublePoints>0f)1 else 0)
        var iconX=w/2-(activeCount-1)*24f
        val powerY=if(a.mode.ordinal>=3)115f else 108f
        if(p.mega>0f || p.magnet>0f){
            val power=if(p.mega>0f)Power.MEGA else Power.MAGNET
            polishArt.hudIcon(c,iconX-10f,powerY-3f,9f,power);text(c,ceil(max(p.mega,p.magnet)).toInt().toString()+"s",iconX+5f,powerY,9f,white,true,translate=false);iconX+=48f
        }
        if(p.shield>0f && !a.practice){polishArt.hudIcon(c,iconX-10f,powerY-3f,9f,Power.SHIELD);text(c,ceil(p.shield).toInt().toString()+"s",iconX+5f,powerY,9f,white,true,translate=false);iconX+=48f}
        if(p.speedPower>0f){polishArt.hudIcon(c,iconX-10f,powerY-3f,9f,Power.SPEED);text(c,ceil(p.speedPower).toInt().toString()+"s",iconX+5f,powerY,9f,white,true,translate=false);iconX+=48f}
        if(p.doublePoints>0f){polishArt.hudIcon(c,iconX-10f,powerY-3f,9f,Power.DOUBLE);text(c,ceil(p.doublePoints).toInt().toString()+"s",iconX+5f,powerY,9f,white,true,translate=false)}
        val fraction=if(lastStage==8)1f else ((a.evolutionFood-Evolution.thresholds[lastStage]).toFloat()/(Evolution.thresholds[lastStage+1]-Evolution.thresholds[lastStage])).coerceIn(0f,1f)
        box(c,w/2-85,h-52,w/2+85,h-47,0xAA24314A.toInt(),3f);box(c,w/2-85,h-52,w/2-85+170*fraction,h-47,skins[0],3f)
        text(c,NextLevel.stageName(lastStage,lineage,romanian)+" • "+a.evolutionFood+(if(lastStage<8) "/"+Evolution.thresholds[lastStage+1] else ""),w/2,h-34,11f,skins[0],true,translate=false)
        if(fpsDisplay)text(c,fps.toInt().toString()+" FPS • "+when(renderTier){2->"HD";1->"AUTO";else->"LOW"},10f,28f,10f,skins[2])
        if(a.assisted) {
            text(c,"CHANCES "+a.rescuesLeft+"/3",w/2,126f,11f,skins[6],true)
            if(a.relief>0f)text(c,"ASSIST ACTIVE",w/2,140f,9f,skins[6],true)
            if(a.nearWall)text(c,"TURN AWAY FROM THE EDGE",w/2,h-135,13f,skins[0],true)
        }
        val sec=a.elapsed.toInt()
        val time=(sec/60).toString()+":"+(sec%60).toString().padStart(2,'0')
        text(c,time+" • "+a.aliveCount+" ALIVE",w/2,h-15,11f,muted,true)
        if(royale) text(c,if(a.zoneStartsIn>0) "ZONE CLOSES IN "+a.zoneStartsIn+"s" else "ZONE SHRINKING",w/2,126f,10f,0xFFFF879B.toInt(),true)
        if(a.elapsed<evolutionFxUntil && detail){val q=((evolutionFxUntil-a.elapsed)/1.7f).coerceIn(0f,1f);paint.style=Paint.Style.STROKE;paint.strokeWidth=2f;paint.color=((q*140).toInt() shl 24) or 0x00FFE6A1;c.drawCircle(w/2,h/2,(1f-q)*min(w,h)*.6f+12f,paint)}
        if(a.elapsed < flashUntil) text(c,flashMessage,w/2,h*.33f,22f,skins[0],true)
    }
    private fun crown(c:Canvas,x:Float,y:Float,r:Float) {
        path.reset();path.moveTo(x-r,y-5);path.lineTo(x-r*.5f,y);path.lineTo(x,y-10)
        path.lineTo(x+r*.5f,y);path.lineTo(x+r,y-5);path.lineTo(x+r*.7f,y+7);path.lineTo(x-r*.7f,y+7);path.close()
        paint.style=Paint.Style.FILL;paint.color=skins[0];c.drawPath(path,paint)
        circle(c,x,y+3,2f,white)
    }
    private fun drawMap(c:Canvas,a:Arena) {
        val x=49f;val y=151f;val rr=37f
        circle(c,x,y,rr,0xE622263B.toInt())
        val scale=rr*1.35f/a.worldSize
        paint.style=Paint.Style.STROKE;paint.strokeWidth=1f;paint.color=muted
        c.drawRect(x-rr*.675f,y-rr*.675f,x+rr*.675f,y+rr*.675f,paint)
        if(a.connectedRun){paint.style=Paint.Style.STROKE;paint.strokeWidth=1f;paint.color=muted;c.drawLine(x-rr*.675f,y,x+rr*.675f,y,paint);c.drawLine(x,y-rr*.675f,x,y+rr*.675f,paint)}
        for(t in a.territories)circle(c,x+(t.x-a.worldSize/2)*scale,y+(t.y-a.worldSize/2)*scale,3f,polishArt.clanColor(t.owner))
        if(a.raid.active)circle(c,x+(a.raid.x-a.worldSize/2)*scale,y+(a.raid.y-a.worldSize/2)*scale,5f,0xFFDB8CFF.toInt())
        if(!a.practice) for(o in a.food) if(!o.eaten && o.power!=Power.FOOD) {
            circle(c,x+(o.x-a.worldSize/2)*scale,y+(o.y-a.worldSize/2)*scale,if(o.treasure)2.5f else 1.3f,polishArt.color(o.power,o.treasure))
        }
        for(v in a.snakes) if(v.alive) {
            val dx=(v.x/a.worldSize-.5f)*rr*1.35f
            val dy=(v.y/a.worldSize-.5f)*rr*1.35f
            circle(c,x+dx,y+dy,if(v===a.player) 3.5f else if(v.boss) 4f else if(!a.practice && rank.firstOrNull()===v) 3f else 1.5f,if(v===a.player) white else if(v.boss) 0xFFFF6555.toInt() else if(!a.practice && rank.firstOrNull()===v)skins[0] else skins[v.skin])
        }
        paint.style=Paint.Style.STROKE;paint.strokeWidth=1.5f;paint.color=muted
        c.drawCircle(x,y,rr,paint)
        if(a.royale) {
            val half=(.5f-a.safeInset/a.worldSize)*rr*1.35f
            paint.color=0xFFFF657A.toInt(); c.drawRect(x-half,y-half,x+half,y+half,paint)
        }
    }
    private fun drawOverlay(c:Canvas,a:Arena) {
        box(c,0f,0f,w,h,0xBB10111B.toInt(),0f)
        val y=h/2-140
        card(c,20f,y,w-20,y+285,true)
        text(c,if(paused) "PAUSED" else if(a.won) "VICTORY!" else if(a.assisted) "WELL PLAYED!" else "GAME OVER",w/2,y+50,30f,white,true)
        if(!paused && resultFxStart>0L && quality){val q=((System.nanoTime()-resultFxStart)/1.5e9).toFloat().coerceIn(0f,1f);for(j in 0..17){val ang=j*PI.toFloat()/9;val rr=25f+q*88f;circle(c,w/2+cos(ang)*rr,y+35+sin(ang)*rr*.3f,2f+(1-q)*2f,(((1-q)*210).toInt() shl 24) or 0x00FFE6A1)}}
        if(!paused){ultimateScene.nav(c,if(a.won)1 else 0,w/2,y+71,13f);text(c,"SCORE "+a.player.score+"   •   KILLS "+a.player.kills,w/2,y+94,13f,white,true)}else text(c,"SCORE "+a.player.score+"   •   KILLS "+a.player.kills,w/2,y+82,15f,muted,true)
        if(!paused) text(c,"+"+runCoins+" "+(if(romanian) "monede" else "coins")+" • "+a.collectedFood+" "+(if(romanian) "mâncare" else "food"),w/2,y+124,10f,skins[1],true,translate=false)
        text(c,if(!paused) (if(a.won) "VICTORY" else if(a.timedOut)tr("TIMP EXPIRAT","TIME UP") else a.lastDeathCause)+"  •  +"+runXp+" XP" else "BEST "+record,w/2,y+107,12f,skins[0],true)
        button(c,if(paused) "RESUME" else "PLAY AGAIN",y+130)
        button(c,"MAIN MENU",y+200,0xFF3B4260.toInt())
    }
    private fun steer(x:Float,y:Float) {
        pointerX=x;pointerY=y
        val dx=x-originX;val dy=y-originY
        val deadzone=when(sensitivity){0->2.5f;2->8f;else->4f}
        if(dx*dx+dy*dy>deadzone*deadzone) game?.player?.desired=atan2(dy,dx)
    }
    override fun onTouchEvent(event: MotionEvent): Boolean {
        val i=event.actionIndex
        val x=event.getX(i)/s;val y=event.getY(i)/s
        val a=game
        when(event.actionMasked) {
            MotionEvent.ACTION_DOWN, MotionEvent.ACTION_POINTER_DOWN -> {
                if(a==null){
                    if(premiumPage!=0){premiumTap(x,y);invalidate();return true}
                    if(polishOpen) {
                        val top=h/2-220f
                        when {
                            y in top+62..top+103 -> musicEnabled=!musicEnabled
                            y in top+112..top+153 -> batterySaver=!batterySaver
                            y in top+162..top+203 -> rightBoost=!rightBoost
                            y in top+212..top+253 -> sensitivity=(sensitivity+1)%3
                            y in top+262..top+303 -> backupPicker(true)
                            y in top+312..top+353 -> backupPicker(false)
                            y in top+372..top+428 -> polishOpen=false
                        }
                        saveOptions();invalidate();return true
                    }
                    if(designerOpen) {
                        val top=h/2-195f
                        when {
                            y in top+140..top+180 -> customColor=(customColor+1)%8
                            y in top+185..top+225 -> customAccent=(customAccent+1)%8
                            y in top+232..top+270 -> customEyes=(customEyes+1)%3
                            y in top+274..top+311 -> customHat=(customHat+1)%3
                            y in top+322..top+378 -> {skin=15;designerOpen=false}
                        }
                        saveOptions();invalidate();return true
                    }
                    if(extrasOpen) {
                        val top=h/2-220f
                        when {
                            y in top+65..top+110 -> adaptive=!adaptive
                            y in top+115..top+160 -> smartCamera=!smartCamera
                            y in top+165..top+210 -> specials=!specials
                            y in top+215..top+260 -> chooseProfile()
                            y in top+265..top+302 -> designerOpen=true
                            y in top+310..top+350 -> polishOpen=true
                            y in top+372..top+428 -> extrasOpen=false
                        }
                        saveOptions();invalidate();return true
                    }
                    if(achievementsOpen) {
                        val top=h/2-245
                        if(y in top+418..top+474){achievementsOpen=false;invalidate()}
                        return true
                    }
                    if(statsOpen) {
                        val top=h/2-235
                        if(y in top+342..top+398) achievementsOpen=true
                        if(y in top+405..top+461) statsOpen=false
                        invalidate();return true
                    }
                    if(customOpen) {
                        val top=h/2-250
                        val choice=((x-30)/((w-60)/3)).toInt().coerceIn(0,2)
                        when {
                            y in top+88..top+133 && x in 30f..w-30 -> sizeIndex=choice
                            y in top+177..top+222 && x in 30f..w-30 -> countIndex=choice
                            y in top+238..top+273 -> quality=!quality
                            y in top+275..top+310 -> fpsDisplay=!fpsDisplay
                            y in top+315..top+350 -> showArenas()
                            y in top+355..top+395 -> romanian=!romanian
                            y in top+423..top+479 -> customOpen=false
                        }
                        saveOptions();invalidate();return true
                    }
                    if(skinsOpen) {
                        val top=h/2-255
                        if(y in top+440..top+496) skinsOpen=false
                        else for(j in skins.indices) {
                            val sx=w/2+(j%4-1.5f)*72f;val sy=top+109+(j/4)*75f
                            if(hypot(x-sx,y-sy)<32f && skinAvailable(j)) { if(j==15){skinsOpen=false;designerOpen=true}else skin=j }
                        }
                        saveOptions();invalidate();return true
                    }
                    if(showHelp) {
                        val top=h/2-200f
                        if(y in top+326..top+382)showHelp=false
                        invalidate();return true
                    }
                    val base=menuBase()
                    when{
                        y in base+254..base+302 -> showArenas()
                        y in base+312..base+370 -> {val choice=((x-12)/((w-24)/4)).toInt().coerceIn(0,3);premiumPage=intArrayOf(1,2,10,3)[choice];progress=progressDb.load(profile)}
                        y in base+380..base+418 -> {modeReturn=0;premiumPage=if(x<w*.62f)7 else 8}
                        y in base+427..base+464 -> {if(x<w/2)difficulty=(difficulty+1)%3 else premiumPage=4}
                        y in base+474..base+530 -> { cue(); start() }
                    }
                    saveOptions();invalidate()
                } else if(paused || a.finished) {
                    val base=h/2-140
                    if(y in base+130..base+186) {
                        if(paused){paused=false;lastTime=0L;if(musicEnabled)audio.startMusic(themeIndex);invalidate()}else start()
                    } else if(y in base+200..base+256) home()
                } else if(x>w-55 && y<70) { suspendGame() }
                else if(lastStage>=5 && hypot(x-(if(rightBoost)58f else w-58f),y-(h-155))<32){if(a.activateAbility()){cue(6);flashMessage=tr("PUTERE ACTIVATĂ!","POWER ACTIVATED!");flashUntil=a.elapsed+1.4f}}
                else if(hypot(x-boostX,y-(h-91))<55 && boostId==-1) {
                    boostId=event.getPointerId(i);a.player.boosting=true
                } else if(steerId==-1) {
                    steerId=event.getPointerId(i);originX=x;originY=y;pointerX=x;pointerY=y
                }
            }
            MotionEvent.ACTION_MOVE -> if(steerId!=-1) {
                val idx=event.findPointerIndex(steerId)
                if(idx>=0) steer(event.getX(idx)/s,event.getY(idx)/s)
            }
            MotionEvent.ACTION_UP,MotionEvent.ACTION_POINTER_UP -> {
                if(event.getPointerId(i)==steerId) steerId=-1
                if(event.getPointerId(i)==boostId){boostId=-1;a?.player?.boosting=false}
                if(event.actionMasked==MotionEvent.ACTION_UP) { releaseControls();performClick() }
            }
            MotionEvent.ACTION_CANCEL -> releaseControls()
        }
        return true
    }
    override fun performClick():Boolean {super.performClick();return true}
}
