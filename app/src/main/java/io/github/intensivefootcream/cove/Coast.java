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
    protected void onDraw(Canvas canvas){
        c=canvas;rng.setSeed(79);c.save();c.scale(getWidth()/420f,getHeight()/250f);
        int[] sky=variant==1?new int[]{0xff111930,0xff43537c,0xff97aace,0xffefb8af}:
            variant==2?new int[]{0xff102f39,0xff40727a,0xffa1bbae,0xffffda99}:
            new int[]{0xff182842,0xff62608a,0xffd88380,0xffffbb84};
        p.setShader(new LinearGradient(0,0,0,152,sky,new float[]{0,.4f,.78f,1},Shader.TileMode.CLAMP));
        c.drawPaint(p);
        for(int i=0;i<88;i++){color(Color.argb(55+rng.nextInt(135),255,243,216));c.drawCircle(rand()*420,rand()*93,.25f+rand()*.75f,p);}
        p.setShader(new RadialGradient(293,109,99,new int[]{0x88ffecb3,0x55ffb07a,0x00ffac6c},null,Shader.TileMode.CLAMP));
        c.drawCircle(293,109,100,p);
        color(variant==1?0xfff8f3dc:0xffffe7ae);
        c.save();c.scale(420f*getHeight()/getWidth()/250f,1,293,109);c.drawCircle(293,109,29,p);c.restore();
        color(0x33ffdbaf);
        for(int i=0;i<19;i++){float x=rand()*420,y=78+rand()*53;c.drawOval(x,y,x+12+rand()*68,y+rand()*2,p);}
        hill(0xff796185,138,52,36,0);hill(0xff444d70,149,67,48,0);hill(0xff293951,157,49,39,13);
        p.setShader(new LinearGradient(0,154,0,250,new int[]{0xffeea48b,0xff8e7890,0xff395776,0xff14263f},new float[]{0,.21f,.56f,1},Shader.TileMode.CLAMP));
        c.drawRect(0,154,420,250,p);
        for(int i=0;i<450;i++){
            float t=rand(),x=rand()*420,y=154+t*96;
            color(Math.abs(x-293)<rand()*39+7?Color.argb((int)(210*(1-t)),255,225,164):0x306399aa);
            c.drawRoundRect(x-4,y,x+rand()*(7+17*t),y+.38f+rand()*1.1f,1,1,p);
        }
        color(0xff162b40);
        path.reset();path.moveTo(420,125);path.lineTo(334,165);path.lineTo(420,168);c.drawPath(path,p);
        for(int i=0;i<56;i++){float x=336+rand()*90;pine(x,165-(x-336)*.33f,3+(x-336)*rand()*.59f);}
        color(0xff111f31);
        for(int i=0;i<62;i++){float x=rand()*182;pine(x,191-x*.04f,(183-x)*(.16f+rand()*.4f));}
        path.reset();path.moveTo(0,127);path.lineTo(206,187);path.lineTo(0,201);c.drawPath(path,p);
        color(0xff0b1929);
        for(int i=0;i<24;i++){float x=375+rand()*56;pine(x,262,rand()*(x-372)*2+19);}
        p.setShader(new LinearGradient(0,0,285,0,new int[]{0xdf091524,0x96101d32,0},null,Shader.TileMode.CLAMP));c.drawPaint(p);
        p.setShader(new LinearGradient(0,150,0,250,0x00102031,0xb40a1729,Shader.TileMode.CLAMP));c.drawPaint(p);
        c.restore();
    }
}
