package com.snakearena.game
import org.junit.Assert.*
import org.junit.Test
import kotlin.random.Random
class PremiumTest {
    @Test fun zonesAreRestrictedToAdvancedArenasAndNotPractice() {
        assertTrue(Arena(0,"test",0,Random(1),participantCount=2,theme=0).hazards.isEmpty())
        assertEquals(6,Arena(1,"test",0,Random(1),participantCount=2,theme=8).hazards.size)
        assertTrue(Arena(0,"test",0,Random(1),participantCount=2,theme=8,practice=true).hazards.isEmpty())
    }
    @Test fun abilityRequiresEvolution() {
        val a=Arena(1,"test",0,Random(1),participantCount=2,dragon=3)
        assertFalse(a.activateAbility())
        assertEquals(0f,a.abilityCooldown,0f)
    }
    @Test fun cosmeticsRestoreOnlyOwnedItems() {
        assertEquals(0,ProgressState.from(mapOf("accessory" to 3)).accessory)
        assertEquals(3,ProgressState.from(mapOf("accessory" to 3,"cosmetics" to 8)).accessory)
    }
}
