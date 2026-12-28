package com.snakearena.game

import org.junit.Assert.*
import org.junit.Test
import kotlin.random.Random

class ArenaTest {
    @Test fun startsWithExactly100Snakes() {
        val a = Arena(1,"Test",0,Random(42))
        assertEquals(100,a.snakes.size)
        assertEquals(100,a.aliveCount)
        assertTrue(a.player.alive)
        assertEquals(100,a.leaderboard().size)
    }
    @Test fun wallCollisionEndsRunEvenWithShield() {
        val a = Arena(0,"Test",0,Random(12))
        a.player.x = 1f
        a.player.angle = 3.1415927f
        a.player.desired = a.player.angle
        a.step()
        assertFalse(a.player.alive)
        val time = a.elapsed
        a.step()
        assertEquals(time,a.elapsed,0f)
    }
    @Test fun boostConsumesScore() {
        val a = Arena(0,"Test",0,Random(33))
        a.food.clear()
        a.player.score = 80
        a.player.boosting = true
        a.step(.25f)
        assertTrue(a.player.score < 80)
    }
    @Test fun magnetCollectsNearbyFood() {
        val a = Arena(0,"Test",0,Random(7))
        a.food.clear()
        a.food.add(Orb(a.player.x,a.player.y,0,true))
        a.step()
        assertTrue(a.player.magnet > 0f)
    }
    @Test fun royaleEndsWhenLastAlive() {
        val a = Arena(1,"Test",0,Random(24),royale=true)
        a.snakes.drop(1).forEach { it.alive=false }
        assertTrue(a.won)
        a.step()
        assertEquals(0f,a.elapsed,0f)
    }
    @Test fun endlessDoesNotEndWhenLastAlive() {
        val a = Arena(1,"Test",0,Random(24))
        a.snakes.drop(1).forEach { it.alive=false }
        assertFalse(a.won)
        a.step(1f)
        assertEquals(100,a.aliveCount)
    }
    @Test fun safeZoneShrinksOnlyInRoyale() {
        val a = Arena(0,"Test",0,Random(24),royale=true)
        a.snakes.drop(2).forEach { it.alive=false }
        a.player.x = Arena.SIZE/2
        a.player.y = Arena.SIZE/2
        a.step(36f)
        // The timer is updated before collision resolution; this test uses a large step only to inspect zone math.
        assertEquals(8.5f,a.safeInset,.001f)
        assertEquals(0f,Arena(0,"Test",0,Random(24)).safeInset,0f)
    }
    @Test fun leaderboardIsSorted() {
        val a = Arena(2,"Test",0,Random(25))
        assertTrue(a.leaderboard().zipWithNext().all { (x,y) -> x.score >= y.score })
    }
}
