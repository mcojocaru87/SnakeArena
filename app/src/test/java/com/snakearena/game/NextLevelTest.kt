package com.snakearena.game
import org.junit.Assert.*
import org.junit.Test
import kotlin.random.Random
class NextLevelTest {
    @Test fun legacyModes(){assertEquals(RunMode.PRACTICE,RunMode.legacy(true,true));assertEquals(RunMode.ROYALE,RunMode.legacy(true,false))}
    @Test fun timeAttackNeedsTimeAndScore(){
        assertFalse(NextLevel.goal(RunMode.TIME_ATTACK,0,0,0,0,0,600,119f))
        assertFalse(NextLevel.goal(RunMode.TIME_ATTACK,0,0,0,0,0,599,120f))
        assertTrue(NextLevel.goal(RunMode.TIME_ATTACK,0,0,0,0,0,600,120f))
    }
    @Test fun chapterObjectives(){
        assertEquals(160,NextLevel.chapterGoal(0))
        assertTrue(NextLevel.goal(RunMode.ADVENTURE,1,0,1,0,0,0,2f))
        assertFalse(NextLevel.goal(RunMode.ADVENTURE,1,999,0,0,0,0,2f))
        assertTrue(NextLevel.goal(RunMode.ADVENTURE,2,0,0,0,0,0,76f))
    }
    @Test fun branchNames(){assertNotEquals(NextLevel.stageName(6,Lineage.HYDRA,false),NextLevel.stageName(6,Lineage.WYVERN,false))}
    @Test fun dragonWarsNoFreeFood(){
        val a=Arena(1,"test",0,Random(2),participantCount=2,mode=RunMode.DRAGON_WARS,lineage=Lineage.HYDRA)
        assertEquals(0,a.collectedFood);assertEquals(5,a.evolutionStage);assertTrue(a.activateAbility());assertFalse(a.activateAbility())
    }
    @Test fun chapterBounds(){assertEquals(12,ProgressState.from(mapOf("chapter" to 99)).chapter)}
    @Test fun livingWorlds(){assertEquals(6,Arena(1,"test",0,Random(3),participantCount=2,theme=1).hazards.size);assertTrue(Arena(0,"test",0,Random(3),participantCount=2,theme=1,practice=true).hazards.isEmpty())}
    @Test fun rushBoss(){assertEquals(1,Arena(0,"test",0,Random(4),participantCount=2,mode=RunMode.BOSS_RUSH).snakes.count{it.boss})}
}
