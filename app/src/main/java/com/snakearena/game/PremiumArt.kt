package com.snakearena.game

import android.graphics.*
import kotlin.math.*

/** Original procedural 2D assets, cached once per variant. No per-food shader allocations. */
internal class PremiumArt {
    private val paint=Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
    private val path=Path()
    private val heads=HashMap<Long,Bitmap>()
    private val foods=HashMap<Long,Bitmap>()
    private val floors=HashMap<Int,BitmapShader>()
    fun shade(c:Int,amount:Float):Int {
        fun channel(x:Int)=if(amount>=0) (x+(255-x)*amount).toInt() else (x*(1+amount)).toInt()
        return Color.rgb(channel(Color.red(c)).coerceIn(0,255),channel(Color.green(c)).coerceIn(0,255),channel(Color.blue(c)).coerceIn(0,255))
    }
    private fun fill(c:Canvas,color:Int,x:Float,y:Float,r:Float) {
        paint.shader=null;paint.style=Paint.Style.FILL;paint.color=color;c.drawCircle(x,y,r,paint)
    }
    private fun oval(c:Canvas,l:Float,t:Float,r:Float,b:Float,color:Int) {
        paint.shader=null;paint.style=Paint.Style.FILL;paint.color=color;c.drawOval(l,t,r,b,paint)
    }
    private fun poly(c:Canvas,color:Int,vararg xy:Float) {
        path.reset();path.moveTo(xy[0],xy[1]);for(i in 2 until xy.size step 2)path.lineTo(xy[i],xy[i+1]);path.close()
        paint.shader=null;paint.style=Paint.Style.FILL;paint.color=color;c.drawPath(path,paint)
    }
    private fun headBitmap(color:Int,stage:Int):Bitmap {
        val key=(color.toLong() shl 4) xor stage.toLong()
        return heads.getOrPut(key) {
            val bitmap=Bitmap.createBitmap(128,128,Bitmap.Config.ARGB_8888)
            val c=Canvas(bitmap);c.translate(64f,64f)
            if(stage>=5) {
                for(sign in intArrayOf(-1,1)) {
                    val d=sign.toFloat()
                    poly(c,shade(color,-.55f),-5f,10*d,-46f,48*d,-53f,17*d,-24f,6*d)
                    poly(c,shade(color,.15f),-9f,12*d,-43f,43*d,-31f,16*d)
                    poly(c,shade(color,-.25f),-9f,12*d,-31f,16*d,-50f,17*d)
                    paint.color=shade(color,.55f);paint.style=Paint.Style.STROKE;paint.strokeWidth=1.5f
                    c.drawLine(-9f,12*d,-43f,43*d,paint);c.drawLine(-9f,12*d,-50f,17*d,paint)
                }
            }
            if(stage>=2) for(d in floatArrayOf(-1f,1f)) {
                if(stage==2) oval(c,-24f,-28f,8f,28f,shade(color,-.35f))
                poly(c,0xFF3A2633.toInt(),-9f,d*13f,-24f,d*27f,4f,d*16f)
                poly(c,0xFFFFDEAC.toInt(),-10f,d*14f,-23f,d*25f,0f,d*15f)
                if(stage>=4)poly(c,shade(color,.55f),-20f,d*5f,-33f,d*12f,-25f,0f)
            }
            paint.style=Paint.Style.FILL;paint.color=Color.WHITE
            paint.shader=RadialGradient(-7f,-10f,40f,intArrayOf(shade(color,.72f),color,shade(color,-.52f)),floatArrayOf(0f,.52f,1f),Shader.TileMode.CLAMP)
            c.drawOval(-25f,-22f,if(stage>=5)31f else 24f,22f,paint);paint.shader=null
            oval(c,7f,-9f,if(stage>=5)32f else 24f,9f,shade(color,.18f))
            for(d in floatArrayOf(-1f,1f)) {
                oval(c,1f,d*13f-6f,17f,d*13f+6f,0xFF241E2F.toInt())
                oval(c,3f,d*13f-4.5f,16f,d*13f+4.5f,0xFFFFF3CF.toInt())
                oval(c,10f,d*13f-3.5f,14f,d*13f+3.5f,0xFF161A2A.toInt())
                fill(c,Color.WHITE,11f,d*13f-2f,1.3f)
                fill(c,shade(color,-.55f),21f,d*4f,1.5f)
            }
            if(stage>=5) {
                poly(c,shade(color,.55f),-19f,0f,-10f,-6f,-1f,0f,-10f,6f)
                if(stage>=7)poly(c,0xFFFFE6A1.toInt(),-10f,0f,0f,-5f,9f,0f,0f,5f)
            }
            bitmap
        }
    }
    fun head(c:Canvas,x:Float,y:Float,r:Float,angle:Float,color:Int,stage:Int) {
        val b=headBitmap(color,stage)
        c.save();c.translate(x,y);c.rotate(angle*180f/PI.toFloat())
        paint.shader=null;paint.style=Paint.Style.FILL;paint.color=Color.WHITE
        c.drawBitmap(b,null,RectF(-r*2.7f,-r*2.7f,r*2.7f,r*2.7f),paint);c.restore()
    }
    private fun foodBitmap(theme:Int,color:Int):Bitmap {
        val b=Bitmap.createBitmap(48,48,Bitmap.Config.ARGB_8888);val c=Canvas(b)
        fun gem() {
            poly(c,shade(color,-.45f),24f,3f,40f,20f,24f,44f,8f,20f)
            poly(c,shade(color,.6f),24f,3f,24f,22f,8f,20f)
            poly(c,color,24f,3f,40f,20f,24f,22f)
            poly(c,shade(color,.2f),8f,20f,24f,22f,24f,44f)
        }
        fun ball(x:Float,y:Float,r:Float,col:Int){
            paint.style=Paint.Style.FILL;paint.color=Color.WHITE;paint.shader=RadialGradient(x-r*.35f,y-r*.4f,r*1.5f,intArrayOf(shade(col,.7f),col,shade(col,-.55f)),null,Shader.TileMode.CLAMP)
            c.drawCircle(x,y,r,paint);paint.shader=null
        }
        when(theme) {
            1->{poly(c,shade(color,.55f),0f,11f,14f,16f,14f,32f,0f,37f);poly(c,shade(color,.55f),48f,11f,34f,16f,34f,32f,48f,37f);ball(24f,24f,15f,color)}
            2->{ball(24f,24f,17f,0xFFD8F6FF.toInt());fill(c,Color.WHITE,18f,16f,4f)}
            3->{val pts=FloatArray(20);for(i in 0..9){val a=i*PI/5-PI/2;val r=if(i%2==0)21f else 9f;pts[2*i]=24f+cos(a).toFloat()*r;pts[2*i+1]=24f+sin(a).toFloat()*r};poly(c,color,*pts)}
            5->{ball(16f,28f,12f,0xFFFFD473.toInt());ball(28f,29f,13f,0xFFFFE9A5.toInt());ball(22f,16f,13f,0xFFFFF7D9.toInt())}
            6,9->{oval(c,10f,4f,38f,43f,shade(color,-.4f));oval(c,11f,3f,35f,37f,shade(color,.45f));fill(c,shade(color,-.2f),19f,19f,3f);fill(c,shade(color,-.2f),28f,28f,4f)}
            7,8,10->gem()
            4->{ball(24f,27f,15f,color);oval(c,22f,3f,36f,16f,0xFF8EEAA0.toInt())}
            else->{ball(24f,26f,16f,color);poly(c,0xFF75CD84.toInt(),24f,11f,21f,4f,34f,3f,31f,10f)}
        }
        return b
    }
    fun food(c:Canvas,x:Float,y:Float,theme:Int,color:Int) {
        val key=(color.toLong() shl 4) xor theme.toLong()
        val b=foods.getOrPut(key){foodBitmap(theme,color)}
        paint.shader=null;paint.style=Paint.Style.FILL;paint.color=Color.WHITE
        c.drawBitmap(b,null,RectF(x-7f,y-7f,x+7f,y+7f),paint)
    }
    fun floor(c:Canvas,l:Float,t:Float,r:Float,b:Float,theme:Int,bg:Int,accent:Int) {
        val shader=floors.getOrPut(theme) {
            val bmp=Bitmap.createBitmap(256,256,Bitmap.Config.ARGB_8888);val canvas=Canvas(bmp)
            canvas.drawColor(bg)
            paint.color=Color.WHITE;paint.style=Paint.Style.FILL
            paint.shader=RadialGradient(128f,128f,180f,intArrayOf(shade(bg,.07f),bg,shade(bg,-.12f)),null,Shader.TileMode.CLAMP)
            canvas.drawRect(0f,0f,256f,256f,paint);paint.shader=null
            val rand=kotlin.random.Random(theme+42)
            repeat(32) {
                val x=rand.nextFloat()*256;val y=rand.nextFloat()*256;val rr=2f+rand.nextFloat()*5f
                val col=shade(accent,-.28f)
                when(theme) {
                    1,5->{fill(canvas,col,x,y,rr);fill(canvas,shade(col,.3f),x-1f,y-1f,1.4f)}
                    2->{paint.style=Paint.Style.STROKE;paint.color=col;paint.strokeWidth=1f;canvas.drawCircle(x,y,rr+2,paint)}
                    3,10->{fill(canvas,shade(accent,.24f),x,y,1.3f)}
                    4,6->{oval(canvas,x-rr,y-rr*2,x+rr,y+rr*2,col)}
                    7,8,9->{poly(canvas,col,x,y-rr*2,x+rr,y,x,y+rr*2,x-rr,y)}
                    else->{fill(canvas,col,x,y,1.6f)}
                }
            }
            BitmapShader(bmp,Shader.TileMode.REPEAT,Shader.TileMode.REPEAT)
        }
        paint.style=Paint.Style.FILL;paint.color=Color.WHITE;paint.shader=shader;c.drawRect(l,t,r,b,paint);paint.shader=null
    }
    fun release(){heads.values.forEach{it.recycle()};foods.values.forEach{it.recycle()};heads.clear();foods.clear();floors.clear()}
}
