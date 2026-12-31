package com.snakearena.game

/** Positions are in arena coordinates, never relative to camera or screen dimensions. */
internal data class Celestial(val kind:Int,val x:Float,val y:Float,val radius:Float) {
    fun visible(l:Float,t:Float,r:Float,b:Float)=x+radius>=l && x-radius<=r && y+radius>=t && y-radius<=b
}
internal object WorldSky {
    fun objects(theme:Int,size:Float):List<Celestial> = when(theme){
        9->listOf(Celestial(0,size*.76f,size*.20f,size*.065f))
        0,3,10->listOf(
            Celestial(0,size*.49f,size*.40f,size*.050f),
            Celestial(1,size*.21f,size*.26f,size*.060f),
            Celestial(2,size*.76f,size*.30f,size*.085f),
            Celestial(3,size*.69f,size*.73f,size*.060f),
            Celestial(0,size*.24f,size*.76f,size*.038f))
        else->emptyList()
    }
}
