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
        repeat(61) { a.step() }
        assertEquals(100,a.snakes.size)
        assertTrue(a.aliveCount>1)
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
    @Test fun configurableArena() {
        val a=Arena(1,"Test",0,Random(19),worldSize=2800f,participantCount=25)
        assertEquals(25,a.aliveCount)
        assertEquals(1400f,a.player.x,0f)
        assertTrue(a.food.all { it.x in 0f..2800f && it.y in 0f..2800f })
    }
    @Test fun doublePowerDoublesFoodScore() {
        val a=Arena(0,"Test",0,Random(19),participantCount=2)
        a.food.clear()
        a.food.add(Orb(a.player.x,a.player.y,0,power=Power.DOUBLE))
        a.step()
        assertTrue(a.player.doublePoints>0)
        a.food.clear()
        a.food.add(Orb(a.player.x,a.player.y,0))
        val before=a.player.score
        a.step()
        assertEquals(before+4,a.player.score)
    }
    @Test fun megaPowerExtendsReach() {
        val a=Arena(0,"Test",0,Random(19),participantCount=2)
        a.food.clear()
        a.food.add(Orb(a.player.x,a.player.y,0,power=Power.MEGA))
        a.step()
        assertEquals(200f,a.player.reach,0f)
    }
    @Test fun shieldPickupProtectsPlayer() {
        val a=Arena(0,"Test",0,Random(19),participantCount=2)
        a.player.shield=0f
        a.food.clear()
        a.food.add(Orb(a.player.x,a.player.y,0,power=Power.SHIELD))
        a.step()
        assertEquals(5f,a.player.shield,0f)
    }
    @Test fun easyEndlessGivesThreeRescuesAndKeepsScore() {
        val a=Arena(0,"Test",0,Random(9),participantCount=2,friendly=true)
        assertTrue(a.assisted)
        assertEquals(3,a.rescuesLeft)
        assertEquals(12f,a.player.shield,0f)
        assertEquals(6f,a.player.magnet,0f)
        repeat(3) { i ->
            a.food.clear()
            a.player.score=80
            a.player.x=1f
            a.player.angle=PI_F
            a.player.desired=PI_F
            a.step()
            assertTrue(a.player.alive)
            assertEquals(2-i,a.rescuesLeft)
            assertEquals(80,a.player.score)
            assertEquals(6f,a.player.shield,0f)
            assertTrue(a.player.x>50f)
        }
        a.player.x=1f
        a.player.angle=PI_F
        a.player.desired=PI_F
        a.step()
        assertFalse(a.player.alive)
    }
    @Test fun assistsNeverChangeMediumOrRoyale() {
        assertFalse(Arena(1,"Test",0,Random(9),participantCount=2,friendly=true).assisted)
        assertFalse(Arena(0,"Test",0,Random(9),royale=true,participantCount=2,friendly=true).assisted)
    }
    @Test fun easyModeCanRescueSnakeCollision() {
        val a=Arena(0,"Test",0,Random(9),participantCount=2,friendly=true)
        a.food.clear()
        a.player.shield=0f
        a.player.score=24
        val rival=a.snakes[1]
        rival.shield=0f;rival.score=100
        rival.x=a.player.x;rival.y=a.player.y
        rival.angle=a.player.angle;rival.desired=rival.angle
        rival.aiClock=1f
        rival.seedBody()
        a.step()
        assertTrue(a.player.alive)
        assertEquals(2,a.rescuesLeft)
    }
    private val PI_F=3.1415927f
    @Test fun practiceNeverEliminatesAtTheEdge() {
        val a=Arena(0,"Test",12,Random(9),participantCount=2,practice=true)
        repeat(8) {
            a.player.x=1f
            a.player.angle=PI_F
            a.player.desired=PI_F
            a.step()
            assertTrue(a.player.alive)
            assertTrue(a.player.x>50f)
        }
        assertEquals(0,a.rescuesLeft)
        assertFalse(a.won)
    }
    @Test fun practiceShieldCannotBeShortenedByPickup() {
        val a=Arena(0,"Test",13,Random(9),participantCount=2,practice=true)
        a.food.clear()
        a.food.add(Orb(a.player.x,a.player.y,0,power=Power.SHIELD))
        a.step()
        assertTrue(a.player.shield.isInfinite())
    }
    @Test fun romanianMenuLabelsTranslate() {
        assertEquals("JOACĂ",Romanian.label("PLAY"))
        assertEquals("ȘANSE 3/3",Romanian.label("CHANCES 3/3"))
    }
    @Test fun adaptiveReliefIsOptionalAndBounded() {
        val a=Arena(0,"Test",0,Random(9),participantCount=2,friendly=true,adaptive=true)
        assertEquals(0f,a.relief,0f)
        repeat(3) {
            a.player.x=1f;a.player.angle=PI_F;a.player.desired=PI_F;a.step()
            assertTrue(a.player.alive)
        }
        assertEquals(.75f,a.relief,0f)
        assertEquals(9f,a.player.shield,0f)
        assertFalse(Arena(1,"Test",0,Random(9),participantCount=2,friendly=true,adaptive=true).adaptiveEnabled)
    }
    @Test fun visibleCachesAndBossAreOptIn() {
        val a=Arena(1,"Test",0,Random(9),participantCount=5,specials=true)
        assertEquals(5,a.food.count{it.cache})
        assertEquals(1,a.snakes.count{it.boss})
        val easy=Arena(0,"Test",0,Random(9),participantCount=5,friendly=true,specials=true)
        assertEquals(0,easy.snakes.count{it.boss})
        assertEquals(0,Arena(0,"Test",0,Random(9),participantCount=5).food.count{it.cache})
    }
    @Test fun practiceExcludesSpecialsAndAdaptive() {
        val a=Arena(0,"Test",0,Random(9),participantCount=5,practice=true,friendly=true,adaptive=true,specials=true)
        assertFalse(a.specialsEnabled)
        assertFalse(a.adaptiveEnabled)
    }
    @Test fun countsPlayerFoodSeparatelyFromPowerups() {
        val a=Arena(0,"Test",0,Random(9),participantCount=2)
        a.food.clear()
        a.food.add(Orb(a.player.x,a.player.y,0))
        a.step()
        assertEquals(1,a.collectedFood)
        a.food.clear()
        a.food.add(Orb(a.player.x,a.player.y,0,power=Power.MAGNET))
        a.step()
        assertEquals(1,a.collectedFood)
    }
    @Test fun leaderboardIsSorted() {
        val a = Arena(2,"Test",0,Random(25))
        assertTrue(a.leaderboard().zipWithNext().all { (x,y) -> x.score >= y.score })
    }
}
