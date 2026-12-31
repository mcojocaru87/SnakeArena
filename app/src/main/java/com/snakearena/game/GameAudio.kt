package com.snakearena.game

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlin.math.*

/** Small original synthesized cues. No network, asset dependencies or background service. */
internal class GameAudio {
    private val rate=16000
    private var music:AudioTrack?=null
    private val cues=HashMap<Int,AudioTrack>()
    private var activeCue:AudioTrack?=null
    private val tracks=HashMap<Int,ShortArray>()
    private fun track(data:ShortArray):AudioTrack? {
        var result:AudioTrack?=null
        return try {
            result=AudioTrack.Builder()
                .setAudioAttributes(AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_GAME).setContentType(AudioAttributes.CONTENT_TYPE_MUSIC).build())
                .setAudioFormat(AudioFormat.Builder().setEncoding(AudioFormat.ENCODING_PCM_16BIT).setSampleRate(rate).setChannelMask(AudioFormat.CHANNEL_OUT_MONO).build())
                .setTransferMode(AudioTrack.MODE_STATIC).setBufferSizeInBytes(data.size*2).build()
            if(result.state==AudioTrack.STATE_UNINITIALIZED || result.write(data,0,data.size)!=data.size || result.state!=AudioTrack.STATE_INITIALIZED){result.release();null}else result
        } catch(_:Exception){result?.release();null}
    }
    private fun notes(pitches:IntArray,seconds:Double,volume:Double):ShortArray {
        val n=(rate*seconds).toInt()
        return ShortArray(n*pitches.size){i->
            val local=(i%n).toDouble()/rate
            val f=440.0*2.0.pow((pitches[i/n]-69)/12.0)
            val attack=(local/.025).coerceIn(0.0,1.0)
            val decay=((seconds-local)/(.18*seconds)).coerceIn(0.0,1.0)
            val wave=sin(2*PI*f*local)*.78+sin(2*PI*f*2*local)*.17
            (wave*attack*decay*volume*Short.MAX_VALUE).toInt().toShort()
        }
    }
    private fun arrangement(pitches:IntArray):ShortArray {
        val beat=(rate*.48).toInt();val total=beat*pitches.size
        val leadFreq=DoubleArray(pitches.size){440.0*2.0.pow((pitches[it]-69)/12.0)}
        return ShortArray(total){i->
            val step=i/beat;val t=(i%beat).toDouble()/rate;val f=leadFreq[step]
            val env=min(1.0,t/.035)*min(1.0,(.48-t)/.10)
            val bass=leadFreq[(step/4)*4]/4
            val chord=f*1.5
            val melody=(sin(2*PI*f*t)+.18*sin(2*PI*f*2*t))*.035*env
            val pad=(sin(2*PI*bass*t)+.28*sin(2*PI*chord*t))*.028*env
            val kick=if(step%4==0)sin(2*PI*(65*t+40*t*exp(-t*18)))*exp(-t*15)*.042 else 0.0
            ((melody+pad+kick)*Short.MAX_VALUE).toInt().coerceIn(-32768,32767).toShort()
        }
    }
    fun effect(kind:Int) {
        try {
            activeCue?.let { it.pause();it.reloadStaticData() }
            activeCue=null
            val next=cues[kind] ?: track(
                when(kind){
                    1->notes(intArrayOf(72,79),.075,.23)
                    2->notes(intArrayOf(72,76,81),.075,.22)
                    3->notes(intArrayOf(67,64),.14,.18)
                    4->notes(intArrayOf(84),.045,.10)
                    5->notes(intArrayOf(55,67),.06,.18)
                    6->notes(intArrayOf(72,76,79,84),.12,.22)
                    7->notes(intArrayOf(60,67,72,76,79,84,88),.09,.24)
                    8->notes(intArrayOf(79,83,86,91),.10,.18)
                    9->notes(intArrayOf(65,57,72),.055,.15)
                    else->notes(intArrayOf(76),.05,.16)
                }
            )?.also{cues[kind]=it}
            activeCue=next
            next?.play()
        }catch(_:Exception){activeCue=null}
    }
    fun startMusic(theme:Int) {
        stopMusic()
        try {
            val data=tracks.getOrPut(theme) {
                val tune=when(theme) {
                    1->intArrayOf(72,76,79,76,74,77,81,77,72,76,79,84,81,79,76,74)
                    2->intArrayOf(60,67,69,67,62,69,71,69,64,71,72,71,62,67,69,67)
                    3->intArrayOf(57,64,69,72,60,67,72,76,55,62,67,71,57,64,69,64)
                    4->intArrayOf(60,64,67,69,65,69,72,69,62,65,69,74,67,64,62,64)
                    5->intArrayOf(67,72,76,79,76,72,74,77,79,77,74,72,67,72,76,72)
                    6->intArrayOf(48,55,60,55,50,57,62,57,48,55,60,63,55,60,55,50)
                    7->intArrayOf(76,84,81,79,74,81,79,76,72,79,76,74,76,81,84,81)
                    8->intArrayOf(48,55,51,58,50,57,53,60,48,55,51,58,46,53,50,55)
                    9->intArrayOf(57,64,69,72,67,74,76,72,60,67,72,76,64,69,72,69)
                    10->intArrayOf(60,64,67,72,76,72,67,64,62,65,69,74,77,74,69,65)
                    else->intArrayOf(60,67,72,67,57,64,69,64,65,72,77,72,67,74,79,74)
                }
                arrangement(tune)
            }
            music=track(data)
            music?.setLoopPoints(0,data.size,-1)
            music?.play()
        }catch(_:Exception){stopMusic()}
    }
    fun stopMusic(){music?.release();music=null}
    fun silence(){stopMusic();try{activeCue?.let{it.pause();it.reloadStaticData()}}catch(_:Exception){};activeCue=null}
    fun release(){silence();cues.values.forEach{it.release()};cues.clear();tracks.clear()}
}
