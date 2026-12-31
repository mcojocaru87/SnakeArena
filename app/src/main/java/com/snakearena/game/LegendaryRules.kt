package com.snakearena.game
import kotlin.math.*
internal object LegendaryRules {
    val bosses=arrayOf("Neon Warden","Sugar Titan","Abyss Leviathan","Void Serpent","Forest Guardian","Popcorn Colossus","Jurassic Rex","Frost Wyrm","Inferno Dragon","Dragon Emperor","Astral King")
    fun skinUnlocked(id:Int,s:ProgressState):Boolean=when(id){0->true;1->s.bosses>=5;2->s.chapter>=12;3->s.bestStage>=8;else->false}
    fun rank(level:Int)=when{level>=50->"Legendary";level>=30->"Diamond";level>=15->"Gold";level>=5->"Silver";else->"Bronze"}
    fun comboMultiplier(combo:Int)=1+(combo-1).coerceIn(0,4)
    fun masteryLevel(xp:Int)=1+xp.coerceAtLeast(0)/250
    fun season(day:Int)=day.coerceAtLeast(0)/28
    fun week(day:Int)=day.coerceAtLeast(0)/7
    fun eventName(id:Int,ro:Boolean)=(if(ro)arrayOf("Ploaie de comori","Mâncare gigantică","Cometă rătăcitoare","Febra hrănirii")else arrayOf("Treasure shower","Giant food","Wandering comet","Feeding frenzy"))[id.coerceIn(0,3)]
}
internal data class Portal(val x:Float,val y:Float,val destination:Int)
