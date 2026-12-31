package com.snakearena.game
import org.junit.Assert.*
import org.junit.Test
class WorldSkyTest {
    @Test fun planetLeavesViewportAndReturnsToSameCoordinates(){
        val planet=WorldSky.objects(3,4200f).first()
        assertTrue(planet.visible(1800f,1450f,2300f,1900f))
        assertFalse(planet.visible(0f,0f,500f,500f))
        assertEquals(planet,WorldSky.objects(3,4200f).first())
        assertTrue(planet.visible(1800f,1450f,2300f,1900f))
    }
    @Test fun nonCosmicWorldsKeepTheirTheme(){assertTrue(WorldSky.objects(1,4200f).isEmpty());assertEquals(1,WorldSky.objects(9,4200f).size)}
}
