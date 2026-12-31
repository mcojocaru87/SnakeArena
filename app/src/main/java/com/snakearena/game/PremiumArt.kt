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
    private val scales=HashMap<Int,Bitmap>()
    private val dst=RectF()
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
            val bitmap=Bitmap.createBitmap(256,256,Bitmap.Config.ARGB_8888)
            val c=Canvas(bitmap);c.scale(2f,2f);c.translate(64f,64f)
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
    fun head(c:Canvas,x:Float,y:Float,r:Float,angle:Float,color:Int,stage:Int,lineage:Int=0,time:Float=0f,bite:Float=0f) {
        val b=headBitmap(color,stage)
        c.save();c.translate(x,y);c.rotate(angle*180f/PI.toFloat())
        paint.shader=null;paint.style=Paint.Style.FILL;paint.color=Color.WHITE
        if(stage>=5 && lineage!=1){
            val flap=.78f+sin(time*7f)*.22f
            for(sign in -1..1 step 2){
                val d=sign.toFloat();val tip=r*(if(lineage==2)2.9f else 2.2f)*flap
                poly(c,shade(color,-.55f),-r*.4f,d*r*.5f,-r*1.6f,d*tip,-r*2.7f,d*tip*.46f,-r*1.2f,d*r*.36f)
                poly(c,shade(color,.24f),-r*.4f,d*r*.5f,-r*1.6f,d*tip,-r*1.8f,d*tip*.42f)
                paint.style=Paint.Style.STROKE;paint.color=shade(color,.6f);paint.strokeWidth=r*.08f
                c.drawLine(-r*.4f,d*r*.5f,-r*2.7f,d*tip*.46f,paint)
            }
        }
        if(stage>=4 && lineage==1)for(sign in -1..1 step 2){
            val d=sign.toFloat();c.save();c.translate(-r*.8f,d*r*1.25f);c.rotate(d*(24f+sin(time*4f)*8f));paint.style=Paint.Style.FILL;paint.color=Color.WHITE
            dst.set(-r*1.8f,-r*1.8f,r*1.8f,r*1.8f);c.drawBitmap(b,null,dst,paint);c.restore()
        }
        paint.style=Paint.Style.FILL;paint.color=Color.WHITE;dst.set(-r*2.7f,-r*2.7f,r*2.7f,r*2.7f)
        c.drawBitmap(b,null,dst,paint)
        if(stage>=5){val blink=(time+color.and(15)*.13f)%5.2f;if(blink in 4.95f..5.10f){for(d in -1..1 step 2){oval(c,r*.12f,d*r*.55f-r*.13f,r*.71f,d*r*.55f+r*.13f,shade(color,-.27f))}}}
        if(stage>=7){for(d in -1..1 step 2){val k=d.toFloat();poly(c,shade(color,-.4f),-r*.3f,k*r*.65f,-r*1.25f,k*r*1.32f,-r*.80f,k*r*.48f);poly(c,0xFFF9E6B1.toInt(),-r*.35f,k*r*.64f,-r*1.2f,k*r*1.30f,-r*.65f,k*r*.54f)};if(stage==8){paint.style=Paint.Style.STROKE;paint.color=0x88F3D8FF.toInt();paint.strokeWidth=r*.11f;c.drawArc(-r*1.28f,-r*1.28f,r*1.28f,r*1.28f,time*36f,180f,false,paint)}}
        if(bite>0f)mouthLocal(c,r,color,bite)
        c.restore()
    }
    fun mouth(c:Canvas,x:Float,y:Float,r:Float,angle:Float,color:Int,bite:Float){if(bite<=0f)return;c.save();c.translate(x,y);c.rotate(angle*180f/PI.toFloat());mouthLocal(c,r,color,bite);c.restore()}
    private fun mouthLocal(c:Canvas,r:Float,color:Int,bite:Float){
        val q=bite.coerceIn(0f,1f);val gap=r*(.08f+.55f*q);val tip=r*(1.02f+.30f*q);val base=r*.32f
        poly(c,0xFF291A30.toInt(),base,0f,r*.68f,-gap,tip,-gap*.73f,tip,gap*.73f,r*.68f,gap)
        for(d in -1..1 step 2){
            val k=d.toFloat()
            poly(c,shade(color,-.35f),base,k*.08f*r,r*.55f,k*(gap+r*.16f),tip,k*(gap*.80f+r*.18f),tip,k*gap*.62f,r*.72f,k*gap*.56f)
            poly(c,shade(color,.40f),r*.62f,k*(gap+r*.12f),tip,k*(gap*.8f+r*.12f),tip,k*gap*.72f,r*.75f,k*gap*.73f)
            if(q>.24f)poly(c,0xFFFFF0D8.toInt(),r*.81f,k*gap*.63f,r*.98f,k*gap*.63f,r*.89f,k*gap*.13f)
        }
        if(q>.45f)oval(c,r*.68f,-gap*.18f,r*.98f,gap*.18f,0xFFB45D76.toInt())
    }
    private fun foodBitmap(theme:Int,color:Int):Bitmap {
        val b=Bitmap.createBitmap(96,96,Bitmap.Config.ARGB_8888);val c=Canvas(b);c.scale(2f,2f)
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
        dst.set(x-7f,y-7f,x+7f,y+7f);c.drawBitmap(b,null,dst,paint)
    }
    fun scaleMark(c:Canvas,x:Float,y:Float,r:Float,color:Int) {
        val b=scales.getOrPut(color){
            val bmp=Bitmap.createBitmap(64,64,Bitmap.Config.ARGB_8888);val cv=Canvas(bmp)
            paint.style=Paint.Style.FILL;paint.color=Color.WHITE;paint.shader=RadialGradient(24f,18f,46f,intArrayOf(shade(color,.6f),color,shade(color,-.4f)),null,Shader.TileMode.CLAMP)
            cv.drawOval(5f,7f,59f,57f,paint);paint.shader=null
            paint.style=Paint.Style.STROKE;paint.color=shade(color,-.35f);paint.strokeWidth=2.5f;cv.drawArc(6f,8f,58f,57f,10f,160f,false,paint)
            bmp
        }
        paint.shader=null;paint.style=Paint.Style.FILL;paint.color=Color.WHITE;dst.set(x-r,y-r,x+r,y+r);c.drawBitmap(b,null,dst,paint)
    }
    fun zone(c:Canvas,x:Float,y:Float,r:Float,theme:Int,time:Float,active:Boolean,detail:Boolean){
        val col=when(theme){1->0xFFB36C46.toInt();2->0xFF70DDF4.toInt();3->0xFFA889FF.toInt();4->0xFF78DA8C.toInt();5->0xFFFFD075.toInt();6->0xFFA5A07C.toInt();7->0xFFB1F4FF.toInt();8->if(active)0xFFFF6544.toInt()else 0xFF9A5941.toInt();9->0xFFD49DFF.toInt();else->0xFFFFE097.toInt()}
        fill(c,(col and 0x00FFFFFF) or 0x28000000,x,y,r)
        paint.style=Paint.Style.STROKE;paint.color=(col and 0x00FFFFFF) or 0xA0000000.toInt();paint.strokeWidth=2f;c.drawCircle(x,y,r,paint)
        if(detail){
            for(i in 0..5){val ang=i*PI.toFloat()/3+time*(if(theme==3)1.2f else .24f);val rr=r*(.55f+.12f*sin(time*2+i));val px=x+cos(ang)*rr;val py=y+sin(ang)*rr
                when(theme){
                    1->oval(c,px-8,py-4,px+8,py+4,col)
                    2,3->{paint.style=Paint.Style.STROKE;paint.strokeWidth=2f;paint.color=col;c.drawArc(px-10,py-10,px+10,py+10,ang*57.3f,125f,false,paint)}
                    5->fill(c,col,px,py,4f+sin(time*4+i)*1.5f)
                    7->poly(c,col,px,py-7,px+4,py,px,py+7,px-4,py)
                    8->fill(c,col,px,py,if(active)6f else 2f)
                    9->oval(c,px-4,py-7,px+4,py+7,col)
                    else->fill(c,col,px,py,3f)
                }
            }
        }
        paint.style=Paint.Style.FILL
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
    fun release(){heads.values.forEach{it.recycle()};foods.values.forEach{it.recycle()};scales.values.forEach{it.recycle()};heads.clear();foods.clear();scales.clear();floors.clear()}
}
