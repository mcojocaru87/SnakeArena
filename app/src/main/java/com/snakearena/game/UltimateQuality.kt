package com.snakearena.game

import kotlin.math.*

/** Render-only policy; simulation timestep and collision radii are unaffected. */
internal object UltimateQuality {
    fun tier(quality:Boolean,battery:Boolean,fps:Float,elapsed:Float):Int =
        if(!quality || battery)0 else if(elapsed>3f && fps<43f)1 else 2
    fun detailStride(tier:Int,zoom:Float)=if(tier==2 && zoom>=.62f)2 else if(tier>0)4 else 8
    fun taper(fraction:Float)=1f-.62f*fraction.coerceIn(0f,1f).pow(2.4f)
    fun jaw(age:Float,duration:Float)=BiteMotion.openness(age,duration)
    fun species(stage:Int,lineage:Int):Int=when {
        stage<=1->0
        stage==2->1
        stage==3->2
        stage>=4 && lineage==1->3
        stage>=4 && lineage==2->4
        stage==4->3
        else->5
    }
    fun blink(time:Float,seed:Int):Float {
        val phase=((time+((seed and 15)*.27f))%5.8f+5.8f)%5.8f
        return (1f-abs(phase-5.62f)/.12f).coerceIn(0f,1f)
    }
}
