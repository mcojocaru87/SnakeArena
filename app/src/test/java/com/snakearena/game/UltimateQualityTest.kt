package com.snakearena.game
import org.junit.Assert.*
import org.junit.Test
class UltimateQualityTest {
    @Test fun batteryAndLowQualityOverrideFps(){assertEquals(0,UltimateQuality.tier(true,true,60f,10f));assertEquals(0,UltimateQuality.tier(false,false,60f,10f))}
    @Test fun adaptiveQualityProtectsStartup(){assertEquals(2,UltimateQuality.tier(true,false,30f,1f));assertEquals(1,UltimateQuality.tier(true,false,30f,5f));assertEquals(2,UltimateQuality.tier(true,false,60f,5f))}
    @Test fun creatureSilhouettesDiffer(){assertEquals(0,UltimateQuality.species(0,0));assertEquals(1,UltimateQuality.species(2,0));assertEquals(2,UltimateQuality.species(3,0));assertEquals(3,UltimateQuality.species(5,1));assertEquals(4,UltimateQuality.species(5,2));assertEquals(5,UltimateQuality.species(5,0))}
    @Test fun tailAndBlinkAreBounded(){assertEquals(1f,UltimateQuality.taper(-1f),.001f);assertEquals(.38f,UltimateQuality.taper(2f),.001f);assertTrue(UltimateQuality.blink(5.62f,0)>.9f);assertEquals(0f,UltimateQuality.blink(0f,0),.001f)}
}
