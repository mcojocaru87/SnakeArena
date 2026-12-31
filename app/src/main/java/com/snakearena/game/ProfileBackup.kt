package com.snakearena.game

import org.json.JSONArray
import org.json.JSONObject

internal object ProfileBackup {
    data class Data(val active:Int,val profiles:List<Map<String,Any>>)
    private val ints=mapOf("legendarySkin" to 0..3,"mode" to 0..8,"lineage" to 0..2,"skin" to 0..15,"difficulty" to 0..2,"size" to 0..2,"count" to 0..2,"theme" to 0..10,"customColor" to 0..7,"customAccent" to 0..7,"customEyes" to 0..2,"customHat" to 0..2,"sensitivity" to 0..2,"xp" to 0..(Int.MAX_VALUE-250),"record" to 0..Int.MAX_VALUE,"games" to 0..Int.MAX_VALUE,"kills" to 0..Int.MAX_VALUE,"wins" to 0..Int.MAX_VALUE,"bestKills" to 0..Int.MAX_VALUE,"bestTime" to 0..Int.MAX_VALUE,"bestPlace" to 1..101,"podiums" to 0..Int.MAX_VALUE)+ProgressState.bounds.mapKeys { "evo_"+it.key }
    private val bools=setOf("royale","sound","haptics","quality","fps","romanian","practice","adaptive","specials","camera","music","battery","rightBoost")
    private fun clean(key:String,value:Any?):Any?=when {
        key=="name" && value is String -> value.take(14)
        key in bools && value is Boolean -> value
        key in ints && value is Int && value in ints.getValue(key) -> value
        else -> null
    }
    fun encode(profiles:List<Map<String,*>>,active:Int):String {
        require(profiles.size==3 && active in 0..2)
        val arr=JSONArray()
        for(profile in profiles) {
            val obj=JSONObject()
            for((k,v) in profile)clean(k,v)?.let{obj.put(k,it)}
            arr.put(obj)
        }
        return JSONObject().put("format","SnakeArena").put("version",1).put("active",active).put("profiles",arr).toString(2)
    }
    fun decode(raw:String):Data {
        require(raw.length<=65536)
        val obj=JSONObject(raw)
        require(obj.getString("format")=="SnakeArena" && obj.getInt("version")==1)
        val active=obj.getInt("active");require(active in 0..2)
        val arr=obj.getJSONArray("profiles");require(arr.length()==3)
        val profiles=List(3){i->
            val p=arr.getJSONObject(i);val map=mutableMapOf<String,Any>()
            val keys=p.keys()
            while(keys.hasNext()){
                val k=keys.next()
                if(k=="name" || k in ints || k in bools) map[k]=clean(k,p.get(k))?:error("Invalid profile value: "+k)
            }
            map.toMap()
        }
        return Data(active,profiles)
    }
}
