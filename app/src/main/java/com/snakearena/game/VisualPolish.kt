package com.snakearena.game

import android.graphics.*
import kotlin.math.*

/** Cached original vector-inspired icons and celestial sprites. */
internal class VisualPolish {
    private val p=Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
    private val path=Path()
    private val dst=RectF()
    private val icons=HashMap<Int,Bitmap>()
    private val planets=HashMap<Int,Bitmap>()
    private var nebula:Bitmap?=null
    private val starX=FloatArray(75)
    private val starY=FloatArray(75)
    init {val rng=kotlin.random.Random(410);for(i in starX.indices){starX[i]=rng.nextFloat();starY[i]=rng.nextFloat()}}
    private fun fill(color:Int){p.shader=null;p.style=Paint.Style.FILL;p.color=color}
    private fun circle(c:Canvas,x:Float,y:Float,r:Float,col:Int){fill(col);c.drawCircle(x,y,r,p)}
    private fun rect(c:Canvas,l:Float,t:Float,r:Float,b:Float,rad:Float,col:Int){fill(col);c.drawRoundRect(l,t,r,b,rad,rad,p)}
    private fun polygon(c:Canvas,color:Int,vararg xy:Float){
        path.reset();path.moveTo(xy[0],xy[1]);for(i in 2 until xy.size step 2)path.lineTo(xy[i],xy[i+1]);path.close();fill(color);c.drawPath(path,p)
    }
    private fun stroke(col:Int,width:Float){fill(col);p.style=Paint.Style.STROKE;p.strokeWidth=width;p.strokeCap=Paint.Cap.ROUND;p.strokeJoin=Paint.Join.ROUND}
    private fun tint(col:Int,a:Int)=((a.coerceIn(0,255) shl 24) or (col and 0x00FFFFFF))
    fun color(power:Power,treasure:Boolean=false):Int=if(treasure)0xFFFFCF68.toInt()else when(power){
        Power.SPEED->0xFFFFD35C.toInt();Power.MAGNET->0xFF76E8FF.toInt();Power.SHIELD->0xFF71F0C1.toInt()
        Power.DOUBLE->0xFFFF88D9.toInt();Power.MEGA->0xFFC5A1FF.toInt();else->0xFFFFFFFF.toInt()
    }
    private fun bitmap(power:Power,treasure:Boolean):Bitmap {
        val key=if(treasure)100 else power.ordinal
        return icons.getOrPut(key){
            val b=Bitmap.createBitmap(128,128,Bitmap.Config.ARGB_8888);val c=Canvas(b);c.scale(2f,2f)
            val col=color(power,treasure)
            circle(c,32f,34f,29f,0x77070B18)
            fill(Color.WHITE);p.shader=RadialGradient(25f,22f,37f,intArrayOf(0xFF52617E.toInt(),0xFF19263D.toInt(),0xFF080D1C.toInt()),null,Shader.TileMode.CLAMP)
            c.drawCircle(32f,31f,27f,p);p.shader=null
            stroke(col,2.4f);c.drawCircle(32f,31f,26f,p)
            stroke(0x77FFFFFF,1.3f);c.drawArc(9f,8f,55f,54f,198f,114f,false,p)
            if(treasure){
                rect(c,14f,27f,50f,46f,4f,0xFF77401F.toInt())
                rect(c,14f,22f,50f,35f,4f,0xFFFFC45B.toInt())
                rect(c,18f,25f,46f,30f,2f,0xFFFFE7A8.toInt())
                rect(c,17f,32f,22f,46f,1f,0xFFE7A347.toInt());rect(c,42f,32f,47f,46f,1f,0xFFE7A347.toInt())
                rect(c,28f,31f,36f,40f,2f,0xFFFFE6A4.toInt());circle(c,32f,35f,1.8f,0xFF63391D.toInt())
            }else when(power){
                Power.SPEED->{
                    polygon(c,0xFFB36B25.toInt(),34f,10f,16f,34f,30f,34f,25f,54f,49f,26f,35f,26f)
                    polygon(c,0xFFFFF1A2.toInt(),35f,9f,17f,32f,31f,32f,26f,50f,47f,25f,34f,25f)
                }
                Power.MAGNET->{
                    stroke(0xFF121D31.toInt(),13f);c.drawArc(19f,14f,45f,43f,0f,180f,false,p)
                    stroke(0xFFBFCDE2.toInt(),9f);c.drawArc(19f,14f,45f,43f,0f,180f,false,p)
                    rect(c,14f,16f,24f,31f,2f,0xFFFF657B.toInt());rect(c,40f,16f,50f,31f,2f,0xFF54C9FF.toInt())
                    rect(c,14f,15f,24f,20f,1f,0xFFF9F7FF.toInt());rect(c,40f,15f,50f,20f,1f,0xFFF9F7FF.toInt())
                }
                Power.SHIELD->{
                    polygon(c,0xFFB0FFE4.toInt(),32f,12f,49f,19f,46f,39f,32f,51f,18f,39f,15f,19f)
                    polygon(c,0xFF208B91.toInt(),32f,16f,44f,22f,41f,37f,32f,46f,23f,37f,20f,22f)
                    polygon(c,0xFF5FEFC9.toInt(),32f,16f,32f,46f,23f,37f,20f,22f)
                    stroke(0xFFF2FFFD.toInt(),3f);path.reset();path.moveTo(25f,31f);path.lineTo(30f,36f);path.lineTo(39f,26f);c.drawPath(path,p)
                }
                Power.DOUBLE->{
                    polygon(c,0xFF70285E.toInt(),16f,17f,48f,17f,53f,31f,48f,45f,16f,45f,11f,31f)
                    stroke(0xFFFFB8ED.toInt(),1.7f);c.drawRoundRect(14f,19f,50f,44f,6f,6f,p)
                    fill(0xFFFFF2CA.toInt());p.textSize=21f;p.typeface=Typeface.create("sans-serif-black",Typeface.BOLD);p.textAlign=Paint.Align.CENTER;c.drawText("2×",32f,38f,p)
                }
                Power.MEGA->{
                    polygon(c,0xFF7556D0.toInt(),32f,9f,49f,29f,32f,53f,15f,29f)
                    polygon(c,0xFFF2D8FF.toInt(),32f,9f,32f,29f,15f,29f)
                    polygon(c,0xFFB78DFF.toInt(),32f,9f,49f,29f,32f,29f)
                    polygon(c,0xFF9163F4.toInt(),15f,29f,32f,29f,32f,53f)
                    polygon(c,0xFFF8EDFF.toInt(),32f,16f,35f,26f,44f,29f,35f,32f,32f,42f,29f,32f,20f,29f,29f,26f)
                }
                else->circle(c,32f,31f,9f,col)
            }
            b
        }
    }
    fun pickup(c:Canvas,x:Float,y:Float,r:Float,power:Power,treasure:Boolean,cache:Boolean,time:Float,detail:Boolean){
        val col=color(power,treasure);val phase=time*4f+x*.018f+y*.009f
        val lift=if(detail)sin(phase)*2f else 0f;val cy=y+lift
        circle(c,x,y+5f,r*.82f,0x44050A15)
        if(detail){val wave=(sin(phase)+1f)*.5f;circle(c,x,cy,r*(1.15f+wave*.18f),tint(col,32));stroke(tint(col,100),1.4f);c.drawArc(x-r*1.25f,cy-r*1.25f,x+r*1.25f,cy+r*1.25f,time*70f+x,105f,false,p)
            for(i in 0..2){val a=phase*.6f+i*2.0944f;circle(c,x+cos(a)*r*1.23f,cy+sin(a)*r*1.23f,1.2f,tint(col,210))}
        }
        val b=bitmap(power,treasure);fill(Color.WHITE);dst.set(x-r,cy-r,x+r,cy+r);c.drawBitmap(b,null,dst,p)
        if(cache && !treasure){circle(c,x+r*.65f,cy-r*.62f,4.2f,0xFFFFD16A.toInt());circle(c,x+r*.65f,cy-r*.62f,1.6f,0xFF603B25.toInt())}
    }
    fun weather(c:Canvas,w:Float,h:Float,theme:Int,time:Float){
        if(theme !in intArrayOf(2,4,7,8,3))return
        for(i in 0 until 24){
            val x=wrap((i*71f)%w+time*(if(theme==8)8f else 4f),w)
            val direction=if(theme==2 || theme==8)-1f else 1f
            val y=wrap((i*113f)%h+time*(12f+i%4*4f)*direction,h)
            when(theme){
                2->{stroke(0x4470DDF4,1f);c.drawCircle(x,y,2f+i%4,p)}
                4->circle(c,x,y,1.2f,0x6683ECA8)
                7->circle(c,x,y,1.3f+i%3*.55f,0x88DAF4FF.toInt())
                8->circle(c,x,y,1.2f+i%2,0x88FF985B.toInt())
                3->{stroke(0x4467C8FF,1f);c.drawLine(x,y,x-5,y+3,p)}
            }
        }
    }
    fun clanColor(id:Int)=when(id){0->0xFF75E9B8.toInt();1->0xFFFF8B79.toInt();2->0xFF8BAEFF.toInt();else->0xFF9CA8B7.toInt()}
    fun territory(c:Canvas,t:Territory,time:Float){
        val col=clanColor(t.owner)
        circle(c,t.x,t.y,105f,tint(col,28));stroke(tint(col,165),3f);c.drawCircle(t.x,t.y,105f,p)
        if(t.progress>0f){stroke(clanColor(t.challenger),6f);c.drawArc(t.x-100,t.y-100,t.x+100,t.y+100,-90f,t.progress/3f*360f,false,p)}
        stroke(0xFFDCE7FF.toInt(),3f);c.drawLine(t.x,t.y-45f,t.x,t.y+30f,p)
        polygon(c,col,t.x,t.y-45f,t.x+37f,t.y-36f+sin(time*4f)*3f,t.x,t.y-14f)
    }
    fun crystal(c:Canvas,x:Float,y:Float,hp:Int){
        circle(c,x,y,27f,0x3369B9FF)
        polygon(c,0xFF4589CD.toInt(),x,y-26f,x+20f,y-2f,x,y+26f,x-20f,y-2f)
        polygon(c,0xFFBDEFFF.toInt(),x,y-26f,x,y+26f,x-20f,y-2f)
        polygon(c,0xFF70D6FD.toInt(),x,y-26f,x+20f,y-2f,x,y)
        for(i in 0 until hp)rect(c,x-14f+i*10f,y+31f,x-6f+i*10f,y+34f,1f,0xFFBDEFFF.toInt())
    }
    fun raid(c:Canvas,raid:Raid,time:Float,detail:Boolean){
        val x=raid.x;val y=raid.y;val col=0xFFDC83FF.toInt()
        circle(c,x,y,165f,0x225C247D);stroke(tint(col,155),4f);c.drawCircle(x,y,165f,p)
        if(detail){stroke(tint(col,220),3f);c.drawArc(x-153,y-153,x+153,y+153,time*55f,135f,false,p)}
        rect(c,x-78,y-67,x+78,y-57,4f,0xFF222338.toInt());rect(c,x-76,y-65,x-76+152*raid.hp/100f,y-59,3f,col)
    }
    fun portal(c:Canvas,x:Float,y:Float,time:Float,detail:Boolean){
        circle(c,x,y,39f,0x444A2C91)
        stroke(0xAA9375FF.toInt(),3f);c.drawCircle(x,y,36f,p)
        stroke(0xBBD8C6FF.toInt(),2f);c.drawArc(x-29,y-29,x+29,y+29,if(detail)time*100f else 0f,125f,false,p)
        circle(c,x,y,22f,0x664A2D8F)
        if(detail)for(i in 0..5){val ang=time*2f+i*PI.toFloat()/3;circle(c,x+cos(ang)*30f,y+sin(ang)*30f,2.4f,0xBBE2B8FF.toInt())}
    }
    fun giantFood(c:Canvas,x:Float,y:Float,color:Int,value:Int,moving:Boolean,time:Float,detail:Boolean){
        val r=if(value>=8)13f else 9f
        circle(c,x,y,r+3f,tint(color,65));circle(c,x,y,r,color);circle(c,x-r*.28f,y-r*.35f,r*.35f,0xBFFFFFFF.toInt())
        if(moving){stroke(0xAACEEFFF.toInt(),2f);val a=if(detail)time*120f else 0f;c.drawArc(x-r-4,y-r-4,x+r+4,y+r+4,a,150f,false,p)}
        fill(0xFF151728.toInt());p.textSize=if(value>=8)10f else 8f;p.textAlign=Paint.Align.CENTER;c.drawText("×"+value,x,y+3f,p)
    }
    fun breath(c:Canvas,x:Float,y:Float,angle:Float,r:Float,age:Float,color:Int){
        val q=(age/1.1f).coerceIn(0f,1f)
        for(i in 0..12){val spread=(i-6)*.08f;val d=r*(1.3f+q*7f+i*.22f);circle(c,x+cos(angle+spread)*d,y+sin(angle+spread)*d,r*(.24f+(1-q)*.25f),tint(color,((1-q)*170).toInt()))}
    }
    fun ability(c:Canvas,x:Float,y:Float,angle:Float,r:Float,age:Float,lineage:Int,dragon:Int,hybrid:Int,color:Int){
        val q=(age/1.1f).coerceIn(0f,1f);val alpha=((1f-q)*220).toInt()
        val kind=if(hybrid>=0)hybrid%3 else if(lineage==1)1 else if(lineage==2)2 else when(dragon){1,3->1;2->2;4,5->3;else->0}
        when(kind){
            0->{for(i in 0..15){val spread=(i-7.5f)*.075f;val d=r*(1.15f+q*7f+i*.17f);val px=x+cos(angle+spread)*d;val py=y+sin(angle+spread)*d;circle(c,px,py,r*(.3f+(1-q)*.28f),tint(0xFFFF8548.toInt(),alpha/2));circle(c,px,py,r*.20f,tint(0xFFFFE2A0.toInt(),alpha))}}
            1->{for(i in 0..2){val rr=r*(1.4f+q*5f+i*.65f);stroke(tint(color,alpha),2f);c.drawArc(x-rr,y-rr,x+rr,y+rr,i*120f+q*80f,95f,false,p)}}
            2->{for(i in 0..2){stroke(tint(color,alpha),2.6f);path.reset();path.moveTo(x,y);for(j in 1..6){val d=r*(j*(.7f+q*.5f));val a=angle+(i-1)*.26f;path.lineTo(x+cos(a)*d+sin(a)*(if(j%2==0)1f else -1f)*r*.6f,y+sin(a)*d-cos(a)*(if(j%2==0)1f else -1f)*r*.6f)};c.drawPath(path,p)}}
            else->{for(i in 0..8){val a=i*PI.toFloat()/4+q*2f;val rr=r*(1.5f+q*5f);circle(c,x+cos(a)*rr,y+sin(a)*rr,r*.27f,tint(color,alpha))}}
        }
    }
    fun hudIcon(c:Canvas,x:Float,y:Float,r:Float,power:Power){
        val b=bitmap(power,false);fill(Color.WHITE);dst.set(x-r,y-r,x+r,y+r);c.drawBitmap(b,null,dst,p)
    }
    fun remains(c:Canvas,x:Float,y:Float,col:Int,time:Float){
        val q=(sin(time*5f+x*.04f)+1f)*.5f
        circle(c,x,y,7f,tint(col,40+(q*30).toInt()))
        polygon(c,tint(col,255),x,y-6f,x+4f,y-1f,x+2f,y+5f,x-3f,y+3f,x-4f,y-1f)
        polygon(c,0xCCFFFFFF.toInt(),x,y-6f,x,y,x-4f,y-1f)
        circle(c,x+3f,y-3f,1.3f,0xCCFFFFFF.toInt())
    }
    fun moon(c:Canvas,x:Float,y:Float,r:Float){
        val b=planet(0);fill(Color.WHITE);p.alpha=95;dst.set(x-r,y-r,x+r,y+r);c.drawBitmap(b,null,dst,p);p.alpha=255
    }
    private fun planet(kind:Int):Bitmap=planets.getOrPut(kind){
        val b=Bitmap.createBitmap(256,256,Bitmap.Config.ARGB_8888);val c=Canvas(b)
        val r=if(kind==2)76f else 91f
        val col=when(kind){0->0xFFB2BBCB.toInt();1->0xFF4C8DC7.toInt();2->0xFFD8A66C.toInt();else->0xFF856FBA.toInt()}
        if(kind==2){c.save();c.rotate(-24f,128f,128f);stroke(0x889DD6EC.toInt(),12f);c.drawOval(8f,94f,248f,162f,p);stroke(0x77EBD2AD,4f);c.drawOval(4f,89f,252f,167f,p);c.restore()}
        fill(Color.WHITE);p.shader=RadialGradient(94f,88f,r*1.8f,intArrayOf(0xFFEBEEF8.toInt(),col,0xFF17223D.toInt()),floatArrayOf(0f,.45f,1f),Shader.TileMode.CLAMP);c.drawCircle(128f,128f,r,p);p.shader=null
        c.save();path.reset();path.addCircle(128f,128f,r,Path.Direction.CW);c.clipPath(path)
        val rng=kotlin.random.Random(700+kind)
        if(kind==0){repeat(27){val x=45+rng.nextFloat()*166;val y=45+rng.nextFloat()*166;val rr=4+rng.nextFloat()*15;circle(c,x,y,rr,0x33404A63);stroke(0x447F899D,1.8f);c.drawArc(x-rr,y-rr,x+rr,y+rr,195f,155f,false,p)}}
        else {for(i in 0..7){val y=55f+i*21f;stroke(if(i%2==0)0x335CE3DF else 0x33491F54,6f+i%3*3f);path.reset();path.moveTo(35f,y);path.cubicTo(95f,y-13f,154f,y+14f,222f,y-4f);c.drawPath(path,p)}}
        c.restore()
        stroke(tint(col,100),2.4f);c.drawCircle(128f,128f,r,p)
        if(kind==2){c.save();c.rotate(-24f,128f,128f);stroke(0xBBE5CAA3.toInt(),10f);c.drawArc(8f,94f,248f,162f,0f,180f,false,p);stroke(0x88F8E1B7.toInt(),3f);c.drawArc(4f,89f,252f,167f,0f,180f,false,p);c.restore()}
        b
    }
    private fun nebulaBitmap():Bitmap {
        nebula?.let{return it}
        val b=Bitmap.createBitmap(512,512,Bitmap.Config.ARGB_8888);val c=Canvas(b);c.drawColor(0xFF080E20.toInt())
        for(i in 0..5){val x=50f+(i*137%415);val y=65f+(i*173%400);val col=if(i%2==0)0x55452A85 else 0x44306E9B
            fill(Color.WHITE);p.shader=RadialGradient(x,y,180f,intArrayOf(col,0x00142040),null,Shader.TileMode.CLAMP);c.drawCircle(x,y,180f,p);p.shader=null}
        nebula=b;return b
    }
    private var skyTheme=-1
    private var skySize=0f
    private var skyObjects=emptyList<Celestial>()
    fun worldSpace(c:Canvas,l:Float,t:Float,r:Float,b:Float,size:Float,theme:Int,time:Float,detail:Boolean){
        if(r<=l || b<=t)return
        c.save();c.clipRect(l,t,r,b)
        val sky=nebulaBitmap()
        fill(0xFF080E20.toInt());c.drawRect(l,t,r,b,p)
        fill(Color.WHITE);dst.set(0f,0f,size,size);c.drawBitmap(sky,null,dst,p)
        // Each star belongs to a world tile, not a viewport. Camera movement never wraps a planet.
        val tile=512f
        val ix0=floor(l/tile).toInt().coerceAtLeast(0);val ix1=floor(r/tile).toInt().coerceAtMost(ceil(size/tile).toInt()-1)
        val iy0=floor(t/tile).toInt().coerceAtLeast(0);val iy1=floor(b/tile).toInt().coerceAtMost(ceil(size/tile).toInt()-1)
        for(iy in iy0..iy1)for(ix in ix0..ix1)for(i in 0 until 34){
            val j=(i+ix*13+iy*7)%starX.size
            val x=(ix+starX[j])*tile;val y=(iy+starY[j])*tile
            if(x in l..r && y in t..b && x<=size && y<=size){
                val alpha=if(detail)(95f+sin(time*1.5f+j)*36f).toInt() else 92
                circle(c,x,y,if(i%9==0)1.55f else .8f,tint(0xFFBBD7FF.toInt(),alpha))
            }
        }
        worldPlanets(c,l,t,r,b,size,theme)
        c.restore()
    }
    fun worldPlanets(c:Canvas,l:Float,t:Float,r:Float,b:Float,size:Float,theme:Int){
        if(skyTheme!=theme || skySize!=size){skyTheme=theme;skySize=size;skyObjects=WorldSky.objects(theme,size)}
        for(obj in skyObjects)if(obj.visible(l,t,r,b)){
            val sprite=planet(obj.kind);fill(Color.WHITE);p.alpha=if(theme==9)95 else 155
            dst.set(obj.x-obj.radius,obj.y-obj.radius,obj.x+obj.radius,obj.y+obj.radius)
            c.drawBitmap(sprite,null,dst,p);p.alpha=255
        }
    }
    private fun wrap(value:Float,span:Float):Float=((value%span)+span)%span
    /** Screen-space parallax behind gameplay. Planets are decorative and never collide. */
    fun space(c:Canvas,l:Float,t:Float,r:Float,b:Float,camX:Float,camY:Float,time:Float,detail:Boolean){
        val w=r-l;val h=b-t;if(w<=0f || h<=0f)return
        c.save();c.clipRect(l,t,r,b)
        val sky=nebulaBitmap();fill(Color.WHITE);dst.set(l,t,r,b);c.drawBitmap(sky,null,dst,p)
        for(i in starX.indices){val layer=if(i%3==0).055f else .025f;val x=l+wrap(starX[i]*w-camX*layer,w);val y=t+wrap(starY[i]*h-camY*layer,h)
            val a=if(detail)(95f+sin(time*1.5f+i)*36f).toInt() else 92
            circle(c,x,y,if(i%9==0)1.55f else .7f,tint(0xFFBBD7FF.toInt(),a))}
        val size=min(w,h);val margin=size*.40f
        for(i in 0..3){val rr=size*(if(i==2).21f else if(i==0).13f else .10f)
            val x=l+wrap(w*(.12f+i*.29f)-camX*(.045f+i*.008f)+margin,w+2*margin)-margin
            val y=t+wrap(h*(.16f+i*.26f)-camY*(.04f+i*.007f)+margin,h+2*margin)-margin
            val sprite=planet(i);fill(Color.WHITE);p.alpha=if(i==2)155 else 128;dst.set(x-rr,y-rr,x+rr,y+rr);c.drawBitmap(sprite,null,dst,p);p.alpha=255
        }
        if(detail){val q=time%18f;if(q<1.6f){val x=l+w*(1.1f-q*.7f);val y=t+h*(.12f+q*.17f);stroke(0x6678D9FF,1.8f);c.drawLine(x,y,x+size*.12f,y-size*.07f,p);circle(c,x,y,2f,0xCCDBF7FF.toInt())}}
        c.restore()
    }
    fun release(){icons.values.forEach{it.recycle()};planets.values.forEach{it.recycle()};nebula?.recycle();nebula=null;icons.clear();planets.clear()}
}
