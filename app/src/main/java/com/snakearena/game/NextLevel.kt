package com.snakearena.game
internal enum class RunMode(val en:String,val ro:String,val seconds:Int=0) {
    ENDLESS("Endless","Infinit"), ROYALE("Battle Royale","Battle Royale"), PRACTICE("Practice","Antrenament"),
    BOSS_RUSH("Boss Rush","Boss Rush",300), TREASURE("Treasure Hunt","Comori",180),
    TIME_ATTACK("Time Attack","Contra cronometru",120), ADVENTURE("Adventure","Aventură",180),
    DRAGON_WARS("Dragon Wars","Războiul dragonilor",240), SURVIVAL("Survival","Supraviețuire",180);
    companion object {
        fun from(value:Int)=values().getOrElse(value){ENDLESS}
        fun legacy(royale:Boolean,practice:Boolean)=if(practice)PRACTICE else if(royale)ROYALE else ENDLESS
    }
}
internal enum class Lineage(val en:String,val ro:String) {
    DRAGON("Dragon","Dragon"), HYDRA("Hydra","Hidră"), WYVERN("Wyvern","Wyvern");
    companion object { fun from(value:Int)=values().getOrElse(value){DRAGON} }
}
internal object NextLevel {
    const val chapters=12
    fun chapterIndex(chapter:Int)=chapter.coerceIn(0,chapters-1)
    fun chapterGoal(chapter:Int):Int = when(chapterIndex(chapter)%3) {
        0->160+chapterIndex(chapter)*20
        1->1+chapterIndex(chapter)/3
        else->60+chapterIndex(chapter)*8
    }
    fun progress(mode:RunMode,chapter:Int,food:Int,kills:Int,bosses:Int,treasures:Int,score:Int,elapsed:Float):Pair<Int,Int> = when(mode) {
        RunMode.BOSS_RUSH->bosses to 3
        RunMode.TREASURE->treasures to 5
        RunMode.TIME_ATTACK->score to 600
        RunMode.ADVENTURE->(when(chapterIndex(chapter)%3){0->food;1->kills;else->elapsed.toInt()}) to chapterGoal(chapter)
        RunMode.DRAGON_WARS->kills to 5
        RunMode.SURVIVAL->elapsed.toInt() to mode.seconds
        else->0 to 0
    }
    fun goal(mode:RunMode,chapter:Int,food:Int,kills:Int,bosses:Int,treasures:Int,score:Int,elapsed:Float):Boolean {
        val (done,target)=progress(mode,chapter,food,kills,bosses,treasures,score,elapsed)
        return target>0 && done>=target && (mode!=RunMode.TIME_ATTACK || elapsed>=mode.seconds)
    }
    fun objective(mode:RunMode,chapter:Int,ro:Boolean):String {
        val n=chapterGoal(chapter)
        return when(mode){
            RunMode.ENDLESS->if(ro)"Crește și supraviețuiește" else "Grow and survive"
            RunMode.ROYALE->if(ro)"Ultimul supraviețuitor" else "Last snake standing"
            RunMode.PRACTICE->if(ro)"Fără recompense" else "No rewards"
            RunMode.BOSS_RUSH->if(ro)"3 boss-i • 5 minute" else "3 bosses • 5 minutes"
            RunMode.TREASURE->if(ro)"5 comori • 3 minute" else "5 treasures • 3 minutes"
            RunMode.TIME_ATTACK->if(ro)"600 puncte • 2 minute" else "600 score • 2 minutes"
            RunMode.ADVENTURE->when(chapterIndex(chapter)%3){0->if(ro)"Adună $n alimente" else "Collect $n food";1->if(ro)"Elimină $n rivali" else "Defeat $n rivals";else->if(ro)"Rezistă $n secunde" else "Survive $n seconds"}
            RunMode.DRAGON_WARS->if(ro)"5 rivali • 4 minute" else "5 rivals • 4 minutes"
            RunMode.SURVIVAL->if(ro)"3 minute • 6 valuri" else "3 minutes • 6 waves"
        }
    }
    fun stageName(stage:Int,lineage:Lineage,ro:Boolean):String {
        if(stage<4 || lineage==Lineage.DRAGON)return (if(ro)Evolution.namesRo else Evolution.names)[stage.coerceIn(0,8)]
        val n=if(lineage==Lineage.HYDRA) (if(ro)arrayOf("Hidră","Hidră toxică","Hidră regală","Hidră întunecată","Hidră cosmică")else arrayOf("Hydra","Toxic Hydra","Royal Hydra","Dark Hydra","Cosmic Hydra")) else (if(ro)arrayOf("Pui de wyvern","Wyvern","Wyvern de fulger","Wyvern legendar","Wyvern cosmic")else arrayOf("Wyvern Hatchling","Wyvern","Thunder Wyvern","Legendary Wyvern","Cosmic Wyvern"))
        return n[(stage-4).coerceIn(0,4)]
    }
    fun terrainName(theme:Int,ro:Boolean):String=(if(ro)arrayOf("Clasic","Ciocolată lipicioasă","Curenți subacvatici","Vortex gravitațional","Polen protector","Gheizere de popcorn","Teren stâncos","Gheață alunecoasă","Lavă pulsatorie","Cuiburi de dragon","Energie cosmică")else arrayOf("Classic","Sticky chocolate","Ocean currents","Gravity vortex","Protective pollen","Popcorn geysers","Rocky ground","Slippery ice","Pulsing lava","Dragon nests","Cosmic energy"))[theme.coerceIn(0,10)]
}
