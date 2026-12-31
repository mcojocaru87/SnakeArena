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
    private val floorBitmaps=HashMap<Int,Bitmap>()
    private val wings=HashMap<Long,Bitmap>()
    private val bodySprites=HashMap<Int,Bitmap>()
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
    private fun shape(c:Canvas,col:Int,highlight:Int,vararg coords:Float){
        path.reset();path.moveTo(coords[0],coords[1])
        var i=2
        while(i+5<coords.size){path.cubicTo(coords[i],coords[i+1],coords[i+2],coords[i+3],coords[i+4],coords[i+5]);i+=6}
        path.close();paint.style=Paint.Style.FILL;paint.color=Color.WHITE
        paint.shader=LinearGradient(-24f,-28f,28f,28f,highlight,col,Shader.TileMode.CLAMP)
        c.drawPath(path,paint);paint.shader=null
        paint.style=Paint.Style.STROKE;paint.color=shade(col,-.55f);paint.strokeWidth=1.3f;c.drawPath(path,paint);paint.style=Paint.Style.FILL
    }
    private fun headBitmap(color:Int,stage:Int,lineage:Int):Bitmap {
        val species=UltimateQuality.species(stage,lineage)
        val key=(color.toLong() shl 4) or (if(stage>=7)8L else 0L) or species.toLong()
        return heads.getOrPut(key) {
            val bitmap=Bitmap.createBitmap(256,256,Bitmap.Config.ARGB_8888)
            val c=Canvas(bitmap);c.scale(2f,2f);c.translate(64f,64f)
            val dark=shade(color,-.55f);val bright=shade(color,.62f)
            // Six distinct silhouettes: round snake, cobra hood, broad python, hydra, wyvern, dragon.
            if(species==1){
                shape(c,dark,bright,-15f,-8f,-35f,-19f,-32f,-39f,-8f,-37f,15f,-33f,22f,-15f,12f,0f,22f,15f,15f,33f,-8f,37f,-32f,39f,-35f,19f,-15f,8f,-24f,0f,-24f,0f,-15f,-8f)
                for(d in -1..1 step 2){oval(c,-19f,d*26f-5f,-3f,d*26f+5f,dark);oval(c,-16f,d*26f-2f,-6f,d*26f+2f,bright)}
            }
            if(species>=3){
                for(d in -1..1 step 2){val k=d.toFloat()
                    shape(c,0xFF907044.toInt(),0xFFFFE6B1.toInt(),-12f,k*11f,-23f,k*14f,-32f,k*25f,-36f,k*37f,-18f,k*33f,-7f,k*24f,-4f,k*13f,-6f,k*11f,-10f,k*10f,-12f,k*11f)
                    if(species==4)poly(c,bright,-15f,k*8f,-38f,k*16f,-26f,k*4f)
                    if(species==3)poly(c,shade(color,.25f),-12f,k*8f,-29f,k*22f,-25f,k*5f)
                }
            }
            val nose=when(species){0->25f;1->26f;2->29f;3->30f;4->39f;else->34f}
            val width=when(species){0->21f;1->21f;2->27f;3->23f;4->18f;else->24f}
            shape(c,dark,bright,-26f,0f,-28f,-width,-8f,-width-2f,7f,-width*.88f,19f,-width*.70f,nose,-12f,nose,0f,nose,12f,19f,width*.70f,7f,width*.88f,-8f,width+2f,-28f,width,-26f,0f)
            // Raised muzzle with a soft specular ridge and visible nostrils.
            shape(c,shade(color,-.25f),shade(color,.5f),1f,0f,7f,-10f,nose-4f,-12f,nose-1f,0f,nose-4f,12f,7f,10f,1f,0f)
            for(d in -1..1 step 2){
                val k=d.toFloat();val ey=k*width*.60f
                oval(c,-3f,ey-7f,16f,ey+7f,0xFF151827.toInt())
                oval(c,-1f,ey-5.5f,14.5f,ey+5.5f,if(species>=3)0xFFFFD477.toInt()else 0xFFFFF8E2.toInt())
                oval(c,8f,ey-4.4f,if(species>=3)10.8f else 13f,ey+4.4f,0xFF121425.toInt())
                fill(c,Color.WHITE,8f,ey-2.2f,1.5f)
                fill(c,dark,nose-8f,k*4.5f,1.8f)
                if(species>=3)poly(c,dark,-2f,ey-k*6f,12f,ey-k*7f,16f,ey-k*3f,2f,ey-k*3f)
            }
            // Small overlapping scale plates, forehead crest and metallic edge accents.
            for(i in 0..5){val x=-20f+i*5f;val y=if(i%2==0)-3f else 3f
                oval(c,x-3f,y-2.4f,x+3f,y+2.4f,shade(color,if(i%2==0).27f else -.12f))}
            if(species>=3){poly(c,dark,-25f,0f,-13f,-6f,2f,0f,-13f,6f);poly(c,bright,-22f,0f,-13f,-3f,-3f,0f,-13f,3f)}
            if(stage>=7)poly(c,0xFFFFE5AA.toInt(),-8f,0f,1f,-4f,12f,0f,1f,4f)
            paint.style=Paint.Style.STROKE;paint.color=0x44FFFFFF;paint.strokeWidth=1.5f;c.drawArc(-23f,-width+2f,20f,width-2f,205f,70f,false,paint);paint.style=Paint.Style.FILL
            bitmap
        }
    }
    private fun wing(color:Int,lineage:Int):Bitmap{
        val key=(color.toLong() shl 2) or lineage.toLong()
        return wings.getOrPut(key){
            val b=Bitmap.createBitmap(192,192,Bitmap.Config.ARGB_8888);val c=Canvas(b);c.scale(1.5f,1.5f)
            shape(c,shade(color,-.6f),shade(color,.28f),112f,10f,82f,15f,42f,40f,16f,112f,36f,92f,48f,93f,57f,108f,63f,78f,78f,73f,90f,87f,89f,54f,101f,28f,112f,10f)
            for(i in 0..2){paint.style=Paint.Style.STROKE;paint.color=shade(color,.42f);paint.strokeWidth=2f
                path.reset();path.moveTo(112f,10f);path.quadTo(84f-i*16f,37f,90f-i*36f,87f+i*12f);c.drawPath(path,paint)}
            paint.style=Paint.Style.FILL;b
        }
    }
    fun head(c:Canvas,x:Float,y:Float,r:Float,angle:Float,color:Int,stage:Int,lineage:Int=0,time:Float=0f,bite:Float=0f) {
        val species=UltimateQuality.species(stage,lineage)
        val b=headBitmap(color,stage,lineage)
        c.save();c.translate(x,y);c.rotate(angle*180f/PI.toFloat())
        if(stage>=5 && species!=3){
            val wing=wing(color,lineage)
            val flap=.83f+sin(time*7f)*.17f
            for(sign in -1..1 step 2){
                c.save();c.scale(1f,sign.toFloat()*flap)
                paint.shader=null;paint.style=Paint.Style.FILL;paint.color=Color.WHITE
                val span=if(species==4)3.5f else 2.8f
                dst.set(-r*span,-r*.15f,r*.2f,r*span);c.drawBitmap(wing,null,dst,paint);c.restore()
            }
        }
        if(stage>=4 && species==3)for(sign in -1..1 step 2){
            val d=sign.toFloat();c.save();c.translate(-r*.83f,d*r*1.25f);c.rotate(d*(27f+sin(time*4f)*8f))
            paint.style=Paint.Style.FILL;paint.color=Color.WHITE
            dst.set(-r*1.85f,-r*1.85f,r*1.85f,r*1.85f);c.drawBitmap(b,null,dst,paint);c.restore()
        }
        paint.shader=null;paint.style=Paint.Style.FILL;paint.color=Color.WHITE
        val breath=1f+sin(time*2.7f)*.022f
        dst.set(-r*2.7f,-r*2.7f*breath,r*2.7f,r*2.7f*breath)
        c.drawBitmap(b,null,dst,paint)
        val blink=UltimateQuality.blink(time,color)
        if(blink>.08f)for(d in -1..1 step 2){val yy=d*r*(if(species==2).68f else if(species==4).46f else .56f);oval(c,-r*.12f,yy-r*.23f*blink,r*.64f,yy+r*.23f*blink,shade(color,-.25f))}
        if(stage==8){paint.style=Paint.Style.STROKE;paint.color=0x88F3D8FF.toInt();paint.strokeWidth=r*.11f;c.drawArc(-r*1.5f,-r*1.5f,r*1.5f,r*1.5f,time*36f,180f,false,paint)}
        if(bite>0f)mouthLocal(c,r,color,bite)
        c.restore()
    }
    fun bodySegment(c:Canvas,x:Float,y:Float,r:Float,color:Int,angle:Float){
        val b=bodySprites.getOrPut(color){
            val bmp=Bitmap.createBitmap(80,80,Bitmap.Config.ARGB_8888);val cv=Canvas(bmp)
            paint.style=Paint.Style.FILL;paint.color=Color.WHITE
            paint.shader=RadialGradient(29f,25f,58f,intArrayOf(shade(color,.66f),color,shade(color,-.60f)),floatArrayOf(0f,.45f,1f),Shader.TileMode.CLAMP)
            cv.drawOval(1f,4f,79f,76f,paint);paint.shader=null
            for(d in -1..1 step 2){paint.style=Paint.Style.STROKE;paint.color=shade(color,-.29f);paint.strokeWidth=1.7f;cv.drawArc(12f,25f+d*13f,68f,55f+d*13f,20f,145f,false,paint)}
            paint.style=Paint.Style.FILL;bmp
        }
        c.save();c.translate(x,y);c.rotate(angle*180f/PI.toFloat());paint.shader=null;paint.style=Paint.Style.FILL;paint.color=Color.WHITE
        dst.set(-r,-r,r,r);c.drawBitmap(b,null,dst,paint);c.restore()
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
            val bmp=Bitmap.createBitmap(512,512,Bitmap.Config.ARGB_8888);floorBitmaps[theme]=bmp;val canvas=Canvas(bmp);canvas.scale(2f,2f)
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
            BitmapShader(bmp,Shader.TileMode.REPEAT,Shader.TileMode.REPEAT).apply{val matrix=Matrix();matrix.setScale(.5f,.5f);setLocalMatrix(matrix)}
        }
        paint.style=Paint.Style.FILL;paint.color=Color.WHITE;paint.shader=shader;c.drawRect(l,t,r,b,paint);paint.shader=null
    }
    fun release(){heads.values.forEach{it.recycle()};foods.values.forEach{it.recycle()};scales.values.forEach{it.recycle()};wings.values.forEach{it.recycle()};bodySprites.values.forEach{it.recycle()};floorBitmaps.values.forEach{it.recycle()};heads.clear();foods.clear();scales.clear();wings.clear();bodySprites.clear();floorBitmaps.clear();floors.clear()}
}
