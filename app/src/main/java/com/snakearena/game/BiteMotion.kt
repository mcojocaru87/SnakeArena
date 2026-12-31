package com.snakearena.game
internal object BiteMotion {
    const val NORMAL=.20f
    const val REMAINS=.38f
    const val SWALLOW=.60f
    fun openness(age:Float,duration:Float):Float {
        if(age<0f || age>=duration || duration<=0f)return 0f
        val t=age/duration
        return if(t<.32f)t/.32f else ((1f-t)/.68f).coerceIn(0f,1f)
    }
    fun swallow(age:Float)=((age-.10f)/SWALLOW).coerceIn(0f,1f)
}
internal data class ConsumeFx(val x:Float,val y:Float,val color:Int,val born:Float,val remains:Boolean,val power:Power,val treasure:Boolean)
internal data class DefeatFx(val x:Float,val y:Float,val color:Int,val born:Float)
