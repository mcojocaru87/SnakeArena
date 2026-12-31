package com.snakearena.game
import org.junit.Assert.*
import org.junit.Test
class DominationTest {
    @Test fun regionCoordinatesDoNotFollowCamera(){
        val r=Domination.regions(4200f,0,9,true)
        assertEquals(4,r.size);assertEquals(0,r[0].theme);assertEquals(3,r[1].theme)
        assertEquals(0,Domination.regionIndex(100f,100f,4200f));assertEquals(3,Domination.regionIndex(4000f,4000f,4200f))
    }
    @Test fun breedingNeedsBothParents(){
        assertFalse(Domination.breedEligible(0,1,List(9){0}))
        assertTrue(Domination.breedEligible(0,3,List(9){0}))
        assertTrue(Domination.breedEligible(5,0,List(9){if(it>=7)250 else 0}))
    }
    @Test fun restoreRejectsUnownedCompanionAndHybrid(){
        val s=ProgressState.from(mapOf("companion" to 3,"hybrid" to 1))
        assertEquals(-1,s.companion);assertEquals(-1,s.hybrid)
    }
    @Test fun practiceHasNoClansOrTerritories(){
        val a=Arena(0,"test",0,participantCount=4,practice=true,domination=true,connected=true)
        assertFalse(a.connectedRun);assertTrue(a.territories.isEmpty());assertFalse(a.team(a.player,a.snakes[3]))
    }
    @Test fun clansAreFriendlyOnlyInDominationEndless(){
        val a=Arena(1,"test",0,participantCount=5,domination=true)
        assertTrue(a.team(a.player,a.snakes[3]));assertFalse(a.team(a.player,a.snakes[1]));assertEquals(4,a.territories.size)
    }
    @Test fun classicEndlessKeepsOldCollisionRules(){val a=Arena(1,"test",0,participantCount=5,domination=true,clansEnabled=false);assertFalse(a.clanRun);assertTrue(a.territories.isEmpty());assertFalse(a.team(a.player,a.snakes[3]))}
    @Test fun nightAndAiEvolution(){
        assertFalse(Domination.night(59f));assertTrue(Domination.night(60f));assertFalse(Domination.night(120f))
        assertEquals(8,Domination.aiStage(1800))
    }
}
