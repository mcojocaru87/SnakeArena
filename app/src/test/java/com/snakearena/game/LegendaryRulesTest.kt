package com.snakearena.game
import org.junit.Assert.*
import org.junit.Test
class LegendaryRulesTest {
    @Test fun rankAndCombo(){assertEquals("Legendary",LegendaryRules.rank(50));assertEquals(5,LegendaryRules.comboMultiplier(99))}
    @Test fun portalPairsAndPractice(){val a=Arena(1,"test",0,kotlin.random.Random(3),participantCount=2,legendary=true);assertEquals(4,a.portals.size);for(i in a.portals.indices)assertEquals(i,a.portals[a.portals[i].destination].destination);assertTrue(Arena(0,"test",0,participantCount=2,practice=true,legendary=true).portals.isEmpty())}
    @Test fun restoreMasteryAndSkills(){val p=ProgressState.from(mapOf("mastery0" to 250,"habitat" to 99,"skill" to 3));assertEquals(5,p.habitat);assertEquals(2,LegendaryRules.masteryLevel(p.mastery[0]));assertEquals(0,p.skill)}
    @Test fun giantFoodCountsItsValue(){val a=Arena(0,"test",0,kotlin.random.Random(6),participantCount=2,practice=true);a.food.clear();a.food.add(Orb(a.player.x,a.player.y,1,value=8));val score=a.player.score;a.step();assertEquals(8,a.collectedFood);assertEquals(score+16,a.player.score)}
}
