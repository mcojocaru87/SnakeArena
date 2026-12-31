package com.snakearena.game
import android.graphics.*
import kotlin.math.*

/** World-space hand-shaped procedural scenery, cached in eleven small transparent atlases. */
internal class UltimateScene {
    private val p=Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
    private val path=Path()
    private val dst=RectF()
    private val tiles=HashMap<Int,Bitmap>()
    private val icons=HashMap<Int,Bitmap>()
    private fun fill(col:Int){p.shader=null;p.style=Paint.Style.FILL;p.color=col}
    private fun oval(c:Canvas,l:Float,t:Float,r:Float,b:Float,col:Int){fill(col);c.drawOval(l,t,r,b,p)}
    private fun circle(c:Canvas,x:Float,y:Float,r:Float,col:Int){fill(col);c.drawCircle(x,y,r,p)}
    private fun poly(c:Canvas,col:Int,vararg xy:Float){path.reset();path.moveTo(xy[0],xy[1]);for(i in 2 until xy.size step 2)path.lineTo(xy[i],xy[i+1]);path.close();fill(col);c.drawPath(path,p)}
    private fun line(c:Canvas,x:Float,y:Float,x2:Float,y2:Float,col:Int,width:Float){fill(col);p.style=Paint.Style.STROKE;p.strokeCap=Paint.Cap.ROUND;p.strokeWidth=width;c.drawLine(x,y,x2,y2,p);p.style=Paint.Style.FILL}
    private fun crystal(c:Canvas,x:Float,y:Float,r:Float,base:Int,light:Int){poly(c,base,x,y-r,x+r*.50f,y-r*.12f,x+r*.27f,y+r*.70f,x-r*.4f,y+r*.49f);poly(c,light,x,y-r,x,y+r*.45f,x-r*.4f,y+r*.49f)}
    private fun decor(theme:Int):Bitmap=tiles.getOrPut(theme){
        val b=Bitmap.createBitmap(256,256,Bitmap.Config.ARGB_8888);val c=Canvas(b)
        val seed=kotlin.random.Random(theme+7001)
        for(i in 0..3){
            val x=40f+seed.nextFloat()*175f;val y=42f+seed.nextFloat()*170f;val r=13f+seed.nextFloat()*12f
            oval(c,x-r*1.25f,y+r*.2f,x+r*1.25f,y+r*.85f,0x35050810)
            when(theme){
                0,3,10->{for(j in 0..4){val a=j*1.26f;val rr=r*(.7f+seed.nextFloat()*.4f);poly(c,0x66747C9E,x+cos(a)*rr,y+sin(a)*rr,x+cos(a+1.1f)*rr,y+sin(a+1.1f)*rr,x,y)};oval(c,x-r*.55f,y-r*.45f,x+r*.15f,y+r*.05f,0x557A8DB6)}
                1->{line(c,x,y,x,y+r,0x99E7D5B6.toInt(),3f);circle(c,x,y-r*.3f,r*.62f,0xAA9D4F75.toInt());circle(c,x-r*.13f,y-r*.45f,r*.39f,0xAADF8AB2.toInt());line(c,x-r*.3f,y-r*.25f,x+r*.3f,y-r*.6f,0x99FFE0D9.toInt(),2f)}
                2->{for(j in -2..2){val ex=x+j*r*.40f;line(c,x,y+r*.50f,ex,y-r*.65f-abs(j)*2f,0x8870B3B7.toInt(),4f);circle(c,ex,y-r*.65f-abs(j)*2f,3.8f,0xAA92CDD4.toInt())}}
                4,6->{line(c,x,y+r*.45f,x,y-r*.2f,0x886E4D46.toInt(),6f);oval(c,x-r,y-r,x+r,y+r*.15f,0xAA376859.toInt());oval(c,x-r*.7f,y-r*1.1f,x+r*.38f,y+r*.02f,0x997AA36B.toInt())}
                5->{for(j in 0..5){val ang=j*1.0472f;circle(c,x+cos(ang)*r*.45f,y+sin(ang)*r*.35f,r*.36f,0x99E7C483.toInt());circle(c,x+cos(ang)*r*.45f-2f,y+sin(ang)*r*.35f-2f,r*.17f,0xAADFCFA3.toInt())}}
                7->{crystal(c,x,y,r,0xAA5B91A9.toInt(),0x99D4F2FF.toInt());crystal(c,x-r*.55f,y+r*.1f,r*.58f,0x886EACC8.toInt(),0x99CEF6FF.toInt())}
                8->{poly(c,0xAA4B3943.toInt(),x-r,y+r*.5f,x-r*.4f,y-r,x+r*.5f,y-r*.6f,x+r,y+r*.55f);line(c,x-r*.15f,y-r*.5f,x+r*.25f,y+r*.34f,0xBBD57B48.toInt(),3f)}
                9->{oval(c,x-r,y-r*.7f,x+r,y+r*.5f,0xAA63556C.toInt());oval(c,x-r*.73f,y-r*.45f,x+r*.73f,y+r*.25f,0xAA362E49.toInt());oval(c,x-r*.31f,y-r*.51f,x+r*.24f,y+r*.18f,0xAAD9B29D.toInt())}
            }
        }
        b
    }
    fun scenery(c:Canvas,region:Region,l:Float,t:Float,r:Float,b:Float,tier:Int){
        if(tier<=0 || r<=l || b<=t)return
        val tile=640f;val bmp=decor(region.theme)
        val ix0=floor((l-region.left)/tile).toInt().coerceAtLeast(0)
        val ix1=floor((r-region.left)/tile).toInt()
        val iy0=floor((t-region.top)/tile).toInt().coerceAtLeast(0)
        val iy1=floor((b-region.top)/tile).toInt()
        fill(Color.WHITE);p.alpha=if(tier==2)140 else 100
        for(iy in iy0..iy1)for(ix in ix0..ix1){
            val x=region.left+ix*tile;val y=region.top+iy*tile
            dst.set(x,y,x+tile,y+tile);c.drawBitmap(bmp,null,dst,p)
        }
        p.alpha=255
    }
    private fun navBitmap(id:Int):Bitmap=icons.getOrPut(id){
        val b=Bitmap.createBitmap(96,96,Bitmap.Config.ARGB_8888);val c=Canvas(b);c.scale(1.5f,1.5f)
        val gold=0xFFFFDB93.toInt();val dark=0xFF956A37.toInt();val mint=0xFF82E0D3.toInt()
        circle(c,32f,32f,26f,0x332D6681)
        when(id){
            0->{fill(dark);c.drawRoundRect(11f,27f,53f,50f,5f,5f,p);fill(gold);c.drawRoundRect(10f,21f,54f,33f,5f,5f,p);line(c,19f,34f,19f,47f,gold,3f);line(c,45f,34f,45f,47f,gold,3f);circle(c,32f,36f,4f,mint)}
            1->{poly(c,dark,15f,48f,11f,19f,24f,31f,32f,11f,40f,31f,53f,19f,49f,48f);poly(c,gold,17f,43f,15f,24f,24f,34f,32f,17f,40f,34f,49f,24f,47f,43f);circle(c,32f,39f,4f,mint)}
            2->{poly(c,dark,10f,29f,32f,9f,54f,29f,48f,29f,48f,52f,16f,52f,16f,29f);poly(c,gold,14f,29f,32f,13f,50f,29f);oval(c,23f,28f,41f,49f,mint)}
            else->{crystal(c,32f,30f,25f,0xFF4285A4.toInt(),0xFFB4FFF0.toInt());line(c,32f,6f,32f,48f,gold,1.6f)}
        };b
    }
    fun nav(c:Canvas,id:Int,x:Float,y:Float,r:Float){val b=navBitmap(id);fill(Color.WHITE);dst.set(x-r,y-r,x+r,y+r);c.drawBitmap(b,null,dst,p)}
    fun release(){tiles.values.forEach{it.recycle()};icons.values.forEach{it.recycle()};tiles.clear();icons.clear()}
}
