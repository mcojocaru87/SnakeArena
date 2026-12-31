package com.snakearena.game
import org.junit.Assert.*
import org.junit.Test
class BiteMotionTest {
    @Test fun jawOpensAndCloses(){
        assertEquals(0f,BiteMotion.openness(0f,.2f),.001f)
        assertTrue(BiteMotion.openness(.064f,.2f)>.95f)
        assertEquals(0f,BiteMotion.openness(.2f,.2f),.001f)
    }
    @Test fun remainsBiteOverridesNormalButDoesNotChangeScore(){
        val s=Snake(0,"test",0,100f,100f,0f,12)
        s.consumeVisual(1f,Orb(100f,100f,1))
        s.consumeVisual(1.05f,Orb(100f,100f,2,remains=true))
        assertEquals(BiteMotion.REMAINS,s.biteDuration,0f)
        assertEquals(1.05f,s.swallowAt,0f)
        s.consumeVisual(1.06f,Orb(100f,100f,3))
        assertEquals(1.05f,s.biteAt,0f)
        assertEquals(12,s.score)
    }
    @Test fun swallowBounded(){assertEquals(0f,BiteMotion.swallow(0f),0f);assertEquals(1f,BiteMotion.swallow(3f),0f)}
}
