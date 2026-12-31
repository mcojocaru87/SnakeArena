package com.snakearena.game
import kotlin.math.*
internal data class Region(val theme:Int,val left:Float,val top:Float,val right:Float,val bottom:Float)
internal data class Hybrid(val name:String,val parents:Int,val color:Int)
internal object Domination {
    val hybrids=listOf(
        Hybrid("Frostfire",3,0xFF76DFFF.toInt()),Hybrid("Phantom Storm",12,0xFFAD8CFF.toInt()),
        Hybrid("Supernova",33,0xFFFFAA65.toInt()),Hybrid("Crystal",18,0xFF8AFFF0.toInt()),
        Hybrid("Black Hole",40,0xFF8579DC.toInt()),Hybrid("Chimera",0,0xFFF9D77A.toInt()))
    fun breedEligible(i:Int,dragons:Int,mastery:List<Int>):Boolean {
        val h=hybrids.getOrNull(i)?:return false
        return if(i==5)mastery.getOrElse(7){0}>=250 && mastery.getOrElse(8){0}>=250 else dragons and h.parents==h.parents
    }
    fun regions(size:Float,theme:Int,unlocked:Int,connected:Boolean):List<Region> {
        if(!connected)return listOf(Region(theme,0f,0f,size,size))
        val themes=(listOf(theme)+(0..10).filter{it!=theme && unlocked and (1 shl it)!=0}).take(4)
        val half=size/2
        return List(4){i->val x=(i%2)*half;val y=(i/2)*half;Region(themes[i%themes.size],x,y,x+half,y+half)}
    }
    fun regionIndex(x:Float,y:Float,size:Float)= (if(x>=size/2)1 else 0)+(if(y>=size/2)2 else 0)
    fun night(time:Float)=time%120f>=60f
    fun aiStage(score:Int)=when{score>=1800->8;score>=1000->7;score>=600->6;score>=350->5;score>=220->4;score>=120->2;else->0}
    fun clan(id:Int)=id%3
}
internal data class Territory(val x:Float,val y:Float,var owner:Int=-1,var progress:Float=0f,var challenger:Int=-1)
internal data class Crystal(val x:Float,val y:Float,var hp:Int=3,var ready:Float=0f)
internal data class Raid(val x:Float,val y:Float,var hp:Float=100f,var active:Boolean=false,var next:Float=75f,var contribution:Float=0f,var victories:Int=0)
