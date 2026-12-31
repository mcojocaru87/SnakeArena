package com.snakearena.game
import org.junit.Assert.*
import org.junit.Test
class EvolutionTest {
    @Test fun thresholds() {
        assertEquals(0,Evolution.stage(99))
        assertEquals(1,Evolution.stage(100))
        assertEquals(5,Evolution.stage(2000))
        assertEquals(8,Evolution.stage(10000))
    }
    @Test fun arenaRules() {
        assertFalse(Evolution.eligible(1,ProgressState(coins=499),1))
        assertTrue(Evolution.eligible(1,ProgressState(coins=500),1))
        assertFalse(Evolution.eligible(9,ProgressState(bestStage=4),50))
        assertTrue(Evolution.eligible(9,ProgressState(bestStage=5),1))
        assertFalse(Evolution.eligible(10,ProgressState(),50))
        assertTrue(Evolution.eligible(10,ProgressState(bosses=1),50))
    }
    @Test fun firstStageBonusDoesNotRepeat() {
        assertEquals(100,Evolution.reward(100,0,0,false,0,0,1,0))
        assertEquals(50,Evolution.reward(100,0,0,false,0,0,1,1))
    }
    @Test fun restoreRejectsUnownedDragon() {
        assertEquals(-1,ProgressState.from(mapOf("activeDragon" to 5)).activeDragon)
        assertEquals(5,ProgressState.from(mapOf("activeDragon" to 5,"dragons" to 32)).activeDragon)
    }
}
