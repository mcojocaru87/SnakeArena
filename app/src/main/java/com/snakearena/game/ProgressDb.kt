package com.snakearena.game

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import java.time.LocalDate

internal object Evolution {
    val thresholds = intArrayOf(0,100,250,500,1000,2000,3500,5000,10000)
    val names = arrayOf("Baby Snake","Adult Snake","King Cobra","Giant Python","Hydra","Baby Dragon","Fire Dragon","Legendary Dragon","Cosmic Dragon")
    val namesRo = arrayOf("Pui de șarpe","Șarpe adult","Cobră regală","Piton uriaș","Hidră","Pui de dragon","Dragon de foc","Dragon legendar","Dragon cosmic")
    fun stage(food:Int) = thresholds.indexOfLast { food >= it }.coerceAtLeast(0)
    val arenas = arrayOf("Neon","Candy Kingdom","Underwater World","Cosmic Universe","Magic Forest","Popcorn Land","Jurassic World","Frozen Kingdom","Volcano Island","Dragon Kingdom","Legendary Arena")
    val arenasRo = arrayOf("Neon","Regatul dulciurilor","Lumea subacvatică","Univers cosmic","Pădure magică","Țara popcornului","Lumea jurasică","Regatul înghețat","Insula vulcanică","Regatul dragonilor","Arena legendară")
    val dragonNames = arrayOf("Fire","Ice","Lightning","Shadow","Rainbow","Cosmic")
    val dragonNamesRo = arrayOf("Foc","Gheață","Fulger","Umbră","Curcubeu","Cosmic")
    val arenaPrices = intArrayOf(0,500,0,0,0,1000,0,0,0,0,0)
    val arenaLevels = intArrayOf(1,1,5,40,3,1,10,15,20,1,50)
    fun eligible(i:Int,s:ProgressState,level:Int):Boolean = i in arenas.indices && (s.arenas and (1 shl i)!=0 || (level>=arenaLevels[i] && (i!=9 || s.bestStage>=5) && (i!=10 || s.bosses>=1) && s.coins>=arenaPrices[i]))
    fun prestige(level:Int) = ((level-1)/50).coerceAtLeast(0)
    fun reward(food:Int,kills:Int,seconds:Int,won:Boolean,bosses:Int,treasures:Int,stage:Int,previous:Int):Int =
        (food.toLong()/2 + kills.toLong()*15 + seconds.toLong()/10 + (if(won) 150 else 0) + bosses.toLong()*100 + treasures.toLong()*25 + (stage-previous).coerceAtLeast(0)*50L).coerceIn(0,100000).toInt()
}

internal data class ProgressState(
    val coins:Int=0,val gems:Int=0,val trophies:Int=0,val eggs:Int=0,
    val arenas:Int=1,val dragons:Int=0,val activeDragon:Int=-1,val bestStage:Int=0,
    val food:Int=0,val bosses:Int=0,val matches:Int=0,
    val day:Int=0,val dailyFood:Int=0,val dailyKills:Int=0,val dailySeconds:Int=0,val dailyMask:Int=0,
    val lastGift:Int=0,val streak:Int=0,val cosmetics:Int=0,val accessory:Int=0,val chapter:Int=0,val challengeWins:Int=0
) {
    fun map():Map<String,Int> = linkedMapOf("coins" to coins,"gems" to gems,"trophies" to trophies,"eggs" to eggs,"arenas" to arenas,"dragons" to dragons,"activeDragon" to activeDragon,"bestStage" to bestStage,"food" to food,"bosses" to bosses,"matches" to matches,"day" to day,"dailyFood" to dailyFood,"dailyKills" to dailyKills,"dailySeconds" to dailySeconds,"dailyMask" to dailyMask,"lastGift" to lastGift,"streak" to streak,"cosmetics" to cosmetics,"accessory" to accessory,"chapter" to chapter,"challengeWins" to challengeWins)
    companion object {
        val bounds = ProgressState().map().keys.associateWith { key -> when(key) {
            "arenas" -> 1..2047; "dragons" -> 0..63; "activeDragon" -> -1..5; "bestStage" -> 0..8; "dailyMask" -> 0..7; "cosmetics" -> 0..14; "accessory" -> 0..3; "chapter" -> 0..NextLevel.chapters
            else -> 0..Int.MAX_VALUE
        } }
        fun from(m:Map<String,Int>):ProgressState {
            val d=ProgressState().map()
            fun n(k:String)=(m[k]?:d.getValue(k)).coerceIn(bounds.getValue(k))
            val dragons=n("dragons");val selected=n("activeDragon")
            return ProgressState(n("coins"),n("gems"),n("trophies"),n("eggs"),n("arenas") or 1,dragons,if(selected>=0 && dragons and (1 shl selected)!=0) selected else -1,n("bestStage"),n("food"),n("bosses"),n("matches"),n("day"),n("dailyFood"),n("dailyKills"),n("dailySeconds"),n("dailyMask"),n("lastGift"),n("streak"),n("cosmetics") and 14,n("accessory").let{if(it==0 || n("cosmetics") and (1 shl it)!=0)it else 0},n("chapter"),n("challengeWins"))
        }
    }
}

internal class ProgressDb(context:Context):SQLiteOpenHelper(context,"snake_evolution.db",null,3) {
    override fun onCreate(db:SQLiteDatabase) {
        val columns=ProgressState().map().map { (k,v)->"$k INTEGER NOT NULL DEFAULT $v" }.joinToString(",")
        db.execSQL("CREATE TABLE progress(profile INTEGER PRIMARY KEY CHECK(profile BETWEEN 0 AND 2), $columns)")
        db.execSQL("CREATE TABLE matches(id TEXT PRIMARY KEY, profile INTEGER NOT NULL, arena INTEGER NOT NULL, food INTEGER NOT NULL, kills INTEGER NOT NULL, seconds INTEGER NOT NULL, score INTEGER NOT NULL, won INTEGER NOT NULL, coins INTEGER NOT NULL, stage INTEGER NOT NULL, played INTEGER NOT NULL, mode INTEGER NOT NULL DEFAULT 0)")
        db.execSQL("CREATE TABLE ledger(id INTEGER PRIMARY KEY AUTOINCREMENT, profile INTEGER NOT NULL, reason TEXT NOT NULL, coins INTEGER NOT NULL, gems INTEGER NOT NULL, created INTEGER NOT NULL)")
    }
    override fun onUpgrade(db:SQLiteDatabase,oldVersion:Int,newVersion:Int) {
        if(oldVersion<2){db.execSQL("ALTER TABLE progress ADD COLUMN cosmetics INTEGER NOT NULL DEFAULT 0");db.execSQL("ALTER TABLE progress ADD COLUMN accessory INTEGER NOT NULL DEFAULT 0")}
        if(oldVersion<3){db.execSQL("ALTER TABLE progress ADD COLUMN chapter INTEGER NOT NULL DEFAULT 0");db.execSQL("ALTER TABLE progress ADD COLUMN challengeWins INTEGER NOT NULL DEFAULT 0");db.execSQL("ALTER TABLE matches ADD COLUMN mode INTEGER NOT NULL DEFAULT 0")}
        require(oldVersion in 1..2 && newVersion==3)
    }
    private fun today()=LocalDate.now().toEpochDay().toInt().coerceAtLeast(1)
    private fun add(a:Int,b:Int)=(a.toLong()+b).coerceIn(0,Int.MAX_VALUE.toLong()).toInt()
    private fun read(db:SQLiteDatabase,p:Int):ProgressState? =
        db.query("progress",null,"profile=?",arrayOf(p.toString()),null,null,null).use { c ->
            if(!c.moveToFirst()) null else ProgressState.from(ProgressState.bounds.keys.associateWith { c.getInt(c.getColumnIndexOrThrow(it)) })
        }
    private fun write(db:SQLiteDatabase,p:Int,s:ProgressState) {
        val v=ContentValues().apply { put("profile",p);s.map().forEach{(k,n)->put(k,n)} }
        check(db.insertWithOnConflict("progress",null,v,SQLiteDatabase.CONFLICT_REPLACE)>=0)
    }
    private fun ledger(db:SQLiteDatabase,p:Int,reason:String,coins:Int,gems:Int) {
        db.insertOrThrow("ledger",null,ContentValues().apply { put("profile",p);put("reason",reason);put("coins",coins);put("gems",gems);put("created",System.currentTimeMillis()) })
    }
    private fun rolled(s:ProgressState):ProgressState {
        val day=today()
        return if(day>s.day) s.copy(day=day,dailyFood=0,dailyKills=0,dailySeconds=0,dailyMask=0) else s
    }
    private fun <T> tx(block:(SQLiteDatabase)->T):T {
        val db=writableDatabase;db.beginTransaction()
        try { val result=block(db);db.setTransactionSuccessful();return result } finally { db.endTransaction() }
    }
    fun load(p:Int,legacyXp:Int=0,legacyArena:Int=0):ProgressState=tx { db ->
        val s=rolled(read(db,p)?:ProgressState(coins=(legacyXp/2).coerceIn(0,10000),arenas=1 or (1 shl legacyArena.coerceIn(0,4))))
        write(db,p,s);s
    }
    fun finish(p:Int,id:String,arena:Int,food:Int,kills:Int,seconds:Int,score:Int,won:Boolean,bosses:Int,treasures:Int,mode:RunMode=RunMode.ENDLESS,chapter:Int=0):Pair<ProgressState,Int> = tx { db ->
        val old=rolled(read(db,p)?:ProgressState())
        val exists=db.rawQuery("SELECT 1 FROM matches WHERE id=?",arrayOf(id)).use{it.moveToFirst()}
        if(exists) return@tx old to 0
        val stage=Evolution.stage(food)
        val clear=won && mode==RunMode.ADVENTURE && chapter==old.chapter && chapter<NextLevel.chapters
        val reward=Evolution.reward(food,kills,seconds,won,bosses,treasures,stage,old.bestStage)+(if(clear)100+chapter*25 else 0)
        val newStage=(stage-old.bestStage).coerceAtLeast(0)
        val gems=newStage*3+(if(won) 5 else 0)+bosses*2
        val s=old.copy(coins=add(old.coins,reward),gems=add(old.gems,gems),trophies=add(old.trophies,if(won) 10 else 0),
            eggs=add(old.eggs,(if(stage>=5 && old.bestStage<5) 1 else 0)+bosses+food/1000),
            bestStage=maxOf(old.bestStage,stage),food=add(old.food,food),bosses=add(old.bosses,bosses),matches=add(old.matches,1),
            dailyFood=add(old.dailyFood,food),dailyKills=add(old.dailyKills,kills),dailySeconds=add(old.dailySeconds,seconds),chapter=if(clear)old.chapter+1 else old.chapter,challengeWins=add(old.challengeWins,if(won && mode.ordinal>=3)1 else 0))
        db.insertOrThrow("matches",null,ContentValues().apply { put("id",id);put("profile",p);put("arena",arena);put("food",food);put("kills",kills);put("seconds",seconds);put("score",score);put("won",if(won)1 else 0);put("coins",reward);put("stage",stage);put("played",System.currentTimeMillis());put("mode",mode.ordinal) })
        write(db,p,s);ledger(db,p,"match",reward,gems);s to reward
    }
    fun unlock(p:Int,i:Int,level:Int):ProgressState=tx { db ->
        val s=rolled(read(db,p)?:ProgressState())
        val next=if(i in Evolution.arenas.indices && s.arenas and (1 shl i)==0 && Evolution.eligible(i,s,level)) {
            val cost=Evolution.arenaPrices[i];ledger(db,p,"arena:$i",-cost,0)
            s.copy(arenas=s.arenas or (1 shl i),coins=s.coins-cost)
        } else s
        write(db,p,next);next
    }
    fun gift(p:Int):ProgressState=tx { db ->
        val s=rolled(read(db,p)?:ProgressState());val day=today()
        val next=if(day>s.lastGift && day>=s.day) {
            val streak=if(s.lastGift==day-1) add(s.streak,1) else 1
            val reward=75+minOf(streak,7)*15
            ledger(db,p,"daily gift",reward,0);s.copy(coins=add(s.coins,reward),streak=streak,lastGift=day)
        } else s
        write(db,p,next);next
    }
    fun mission(p:Int,i:Int):ProgressState=tx { db ->
        val s=rolled(read(db,p)?:ProgressState())
        val ready=when(i){0->s.dailyFood>=500;1->s.dailyKills>=5;2->s.dailySeconds>=600;else->false}
        val next=if(ready && s.dailyMask and (1 shl i)==0) {
            ledger(db,p,"mission:$i",150,2);s.copy(coins=add(s.coins,150),gems=add(s.gems,2),dailyMask=s.dailyMask or (1 shl i))
        }else s
        write(db,p,next);next
    }
    fun hatch(p:Int):ProgressState=tx { db ->
        val s=read(db,p)?:ProgressState();val i=(0..5).firstOrNull { s.dragons and (1 shl it)==0 }
        val next=if(i!=null && s.eggs>0) s.copy(eggs=s.eggs-1,dragons=s.dragons or (1 shl i),activeDragon=i) else s
        write(db,p,next);next
    }
    fun selectDragon(p:Int,i:Int):ProgressState=tx { db ->
        val s=read(db,p)?:ProgressState()
        val next=if(i==-1 || i in 0..5 && s.dragons and (1 shl i)!=0)s.copy(activeDragon=i)else s
        write(db,p,next);next
    }
    fun buyEgg(p:Int):ProgressState=tx { db ->
        val s=read(db,p)?:ProgressState()
        val next=if(s.gems>=15 && s.dragons!=63){ledger(db,p,"dragon egg",0,-15);s.copy(gems=s.gems-15,eggs=add(s.eggs,1))}else s
        write(db,p,next);next
    }
    fun equip(p:Int,i:Int):ProgressState=tx { db ->
        val s=read(db,p)?:ProgressState();val next=if(i in 0..3 && (i==0 || s.cosmetics and (1 shl i)!=0))s.copy(accessory=i)else s;write(db,p,next);next
    }
    fun cosmetic(p:Int,i:Int):ProgressState=tx { db ->
        val s=read(db,p)?:ProgressState();val next=when {
            i !in 1..3->s
            s.cosmetics and (1 shl i)!=0->s.copy(accessory=i)
            i==1 && s.coins>=500->{ledger(db,p,"halo",-500,0);s.copy(coins=s.coins-500,cosmetics=s.cosmetics or (1 shl i),accessory=i)}
            i==2 && s.gems>=20->{ledger(db,p,"crown",0,-20);s.copy(gems=s.gems-20,cosmetics=s.cosmetics or (1 shl i),accessory=i)}
            i==3 && s.trophies>=10->s.copy(trophies=s.trophies-10,cosmetics=s.cosmetics or (1 shl i),accessory=i)
            else->s
        };write(db,p,next);next
    }
    fun restore(profiles:List<Map<String,Any>>) = tx { db ->
        for(i in 0..2) {
            val m=profiles[i];val fields=ProgressState.bounds.keys.mapNotNull { k -> (m["evo_"+k] as? Int)?.let { k to it } }.toMap()
            val oldArena=(m["theme"] as? Int?:0).coerceIn(0,4)
            val s=if(fields.isEmpty())ProgressState(coins=((m["xp"] as? Int?:0)/2).coerceIn(0,10000),arenas=1 or (1 shl oldArena))else ProgressState.from(fields)
            db.delete("matches","profile=?",arrayOf(i.toString()));db.delete("ledger","profile=?",arrayOf(i.toString()));write(db,i,rolled(s))
        }
    }
    fun history(p:Int):List<String> = readableDatabase.query("matches",arrayOf("arena","food","score","coins","mode"),"profile=?",arrayOf(p.toString()),null,null,"played DESC","10").use { c ->
        buildList { while(c.moveToNext()) add(Evolution.arenas[c.getInt(0).coerceIn(0,Evolution.arenas.lastIndex)]+" • "+c.getInt(1)+" food • "+c.getInt(2)+" score • +"+c.getInt(3)+" coins • "+RunMode.from(c.getInt(4)).en) }
    }
}
