package io.github.intensivefootcream.cove;
import android.content.Context;
import android.graphics.*;
import android.view.View;
import java.util.Random;

/** Dusk over a sheltered bay, drawn at the window's native resolution. */
final class Coast extends View {
    final Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);
    final Random rng=new Random(79);
    final Path path=new Path();
    Canvas c;
    int variant;
    Coast(Context context,int v){super(context);variant=v;}
    void color(int argb){p.setShader(null);p.setColor(argb);}
    float rand(){return rng.nextFloat();}
    void hill(int shade,float base,float left,float right,int trees){
        color(shade);
        path.reset();path.moveTo(0,250);
        float y=0;
        for(int x=0;x<=420;x+=2){
            float a=x/420f;
            y=base-left*(float)Math.pow(1-a,3)-right*(float)Math.pow(a,4)
                +(float)(5*Math.sin(a*16+base)+3*Math.sin(a*29+left)+2*Math.cos(a*46))+rand()*2;
            path.lineTo(x,y);
            if(trees>0){
                float h=trees*(.12f+rand()*.86f)*(float)Math.pow(Math.abs(a-.65f)*1.6f,2);
                pine(x,y+3,h+3);
            }
        }
        path.lineTo(420,250);path.close();c.drawPath(path,p);
    }
    void pine(float x,float y,float h){
        c.drawRect(x-h*.018f,y-h,x+h*.018f,y,p);
        Path tree=new Path();
        for(int i=0;i<6;i++){
            float w=h*(.042f+.019f*i),b=y-h*(.72f-i*.126f);
            tree.moveTo(x,b-h*.29f);tree.lineTo(x-w,b);tree.lineTo(x+w,b);tree.close();
        }
        c.drawPath(tree,p);
    }
    void polygon(int tint,float...points){
        color(tint);path.reset();path.moveTo(points[0],points[1]);
        for(int i=2;i<points.length;i+=2)path.lineTo(points[i],points[i+1]);
        path.close();c.drawPath(path,p);
    }
    void beacon(){
        c.save();c.translate(343,152);c.scale(420f*getHeight()/getWidth()/250f,1);
        // Lamp, gallery, tower and the keeper’s cottage on the headland.
        p.setAlpha(255);
        p.setShader(new LinearGradient(-104,0,0,0,0x00ffdf94,0x68fff4b7,Shader.TileMode.CLAMP));
        path.reset();path.moveTo(0,-45);path.lineTo(-115,-69);path.lineTo(-115,-39);path.close();c.drawPath(path,p);
        polygon(0xffddd0bd,-5,-38,5,-38,9,3,-9,3);
        polygon(0xff6e6480,0,-38,5,-38,9,3,1,3);
        polygon(0xffb95650,-6,-29,6,-29,7,-21,-7,-21);
        polygon(0xff633850,0,-29,6,-29,7,-21,0,-21);
        color(0xff1a2539);c.drawRect(-7,-41,7,-38,p);c.drawRect(-5,-49,5,-41,p);
        c.drawRect(-1,-58,1,-50,p);c.drawRect(-3,-8,0,1,p);
        polygon(0xff342641,-8,-49,0,-55,8,-49);
        color(0xffffea9d);c.drawRect(-4,-48,4,-42,p);c.drawRect(-3,-16,-1,-12,p);
        p.setShader(new RadialGradient(0,-45,17,0xc0fff0a5,0x00ffe587,Shader.TileMode.CLAMP));c.drawCircle(0,-45,17,p);
        color(0xffb89797);c.drawRect(10,-11,28,0,p);
        polygon(0xff352e45,7,-10,13,-17,24,-17,30,-10);
        color(0xffffd190);c.drawRect(13,-8,16,-4,p);c.drawRect(20,-8,23,-4,p);
        c.restore();
    }
    protected void onDraw(Canvas canvas){
        c=canvas;rng.setSeed(79);c.save();c.scale(getWidth()/420f,getHeight()/250f);
        int[] sky=variant==1?new int[]{0xff111930,0xff43537c,0xff97aace,0xffefb8af}:
            variant==2?new int[]{0xff0a2639,0xff267079,0xff96cbb1,0xffffdf9f}:
            new int[]{0xff152746,0xff625d92,0xffed9087,0xffffc891};
        p.setShader(new LinearGradient(0,0,0,152,sky,new float[]{0,.4f,.78f,1},Shader.TileMode.CLAMP));
        c.drawPaint(p);
        for(int i=0;i<88;i++){color(Color.argb(55+rng.nextInt(135),255,243,216));c.drawCircle(rand()*420,rand()*93,.25f+rand()*.75f,p);}
        p.setAlpha(255);p.setShader(new RadialGradient(272,104,99,new int[]{0x88ffecb3,0x55ffb07a,0x00ffac6c},null,Shader.TileMode.CLAMP));
        c.drawCircle(272,104,100,p);
        color(variant==1?0xfff8f3dc:0xffffe7ae);
        c.save();c.scale(420f*getHeight()/getWidth()/250f,1,272,104);c.drawCircle(272,104,25,p);c.restore();
        color(0x33ffdbaf);
        for(int i=0;i<19;i++){float x=rand()*420,y=78+rand()*53;c.drawOval(x,y,x+12+rand()*68,y+rand()*2,p);}
        color(0xff29334b);p.setStrokeWidth(1.2f);
        for(int i=0;i<4;i++){
            float x=210+rand()*36,y=78+rand()*19;
            path.reset();path.moveTo(x-5,y-2);path.quadTo(x-2,y-2,x,y+1);
            path.quadTo(x+2,y-3,x+5,y-3);path.quadTo(x+2,y-2,x,y+2);path.close();c.drawPath(path,p);
        }
        hill(variant==2?0xff609996:0xff966884,135,54,30,0);
        hill(variant==2?0xff306070:0xff555078,147,65,58,0);
        hill(0xff283a54,157,44,37,14);
        p.setShader(new LinearGradient(0,154,0,250,new int[]{variant==2?0xffadd3c2:0xffeea48b,variant==2?0xff59999a:0xff8e7890,0xff395776,0xff14263f},new float[]{0,.21f,.56f,1},Shader.TileMode.CLAMP));
        c.drawRect(0,154,420,250,p);
        for(int i=0;i<450;i++){
            float t=rand(),x=rand()*420,y=154+t*96;
            color(Math.abs(x-272)<rand()*39+7?Color.argb((int)(210*(1-t)),255,225,164):0x306399aa);
            c.drawRoundRect(x-4,y,x+rand()*(7+17*t),y+.38f+rand()*1.1f,1,1,p);
        }
        beacon();
        polygon(0xff1e2d46,306,166,320,156,334,149,360,148,376,143,420,121,420,169);
        color(0xff162b40);
        path.reset();path.moveTo(420,125);path.lineTo(334,165);path.lineTo(420,168);c.drawPath(path,p);
        for(int i=0;i<56;i++){float x=371+rand()*54;pine(x,151-(x-371)*.42f,5+(x-361)*rand()*.85f);}
        color(0xff111f31);
        for(int i=0;i<62;i++){float x=rand()*182;pine(x,191-x*.04f,(183-x)*(.16f+rand()*.4f));}
        path.reset();path.moveTo(0,127);path.lineTo(206,187);path.lineTo(0,201);c.drawPath(path,p);
        color(0xff0b1929);
        for(int i=0;i<24;i++){float x=375+rand()*56;pine(x,262,rand()*(x-372)*2+19);}
        p.setShader(new LinearGradient(0,0,285,0,new int[]{0xed091524,0x8c101d32,0},null,Shader.TileMode.CLAMP));c.drawPaint(p);
        p.setShader(new LinearGradient(0,150,0,250,0x00102031,0x990a1729,Shader.TileMode.CLAMP));c.drawPaint(p);
        c.restore();
    }
}
