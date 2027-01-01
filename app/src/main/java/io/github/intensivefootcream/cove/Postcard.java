package io.github.intensivefootcream.cove;
import android.graphics.*;
import android.view.View;
import java.util.Random;

/** A pocket-sized landscape for every recording. */
final class Postcard extends View {
    final int id; final boolean rail;
    final Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);
    final Path path=new Path();
    Canvas c;
    static final int[][] palette={
        {0xff565385,0xffffba85,0xff3d375b},{0xff266179,0xffffcb91,0xff163949},
        {0xff518a99,0xfffff09a,0xff144159},{0xff515887,0xffffaf94,0xff243557},
        {0xff408777,0xffffda8b,0xff164450},{0xff505eaf,0xffffb1a1,0xff35487d},
        {0xff412650,0xffdc6556,0xff211d38},{0xff735481,0xffe6aca4,0xff3b3453},
        {0xff315f63,0xffd9e3aa,0xff163844},{0xff10234c,0xff6474b3,0xff162442},
        {0xff242545,0xffb392b0,0xff262641},{0xff5ebec3,0xff1a5270,0xff173550},
        {0xff176576,0xffbee5b2,0xff163d53}};
    Postcard(android.content.Context h,Mix a){
        super(h);rail=a.scene==17;id=a.scene==8&&a.color==3?12:a.scene-5;android.graphics.drawable.GradientDrawable bg=new android.graphics.drawable.GradientDrawable();bg.setColor(0xff162432);bg.setCornerRadius(15*h.getResources().getDisplayMetrics().density);setBackground(bg);setClipToOutline(true);
    }
    void tri(int col,float x,float y,float a,float b,float q,float r){
        p.setColor(col);path.rewind();path.moveTo(x,y);path.lineTo(a,b);path.lineTo(q,r);path.close();c.drawPath(path,p);
    }
    void pine(int color,float x,float y,float h){
        for(int i=0;i<4;i++){float d=h*(.08f+.043f*i),b=y-h*(.5f-i*.18f);tri(color,x-d,b,x,b-h*.5f,x+d,b);}
    }
    protected void onDraw(Canvas canvas){
        if(rail){Rail.draw(canvas,p,path,getWidth(),getHeight(),0,.55f,true);return;}
        c=canvas;c.save();c.scale(getWidth()/100f,getHeight()/100f);
        int[] cols=palette[id];int ink=cols[2];Random r=new Random(47+id);
        p.setShader(new LinearGradient(0,0,0,72,cols[0],cols[1],Shader.TileMode.CLAMP));c.drawPaint(p);p.setShader(null);
        p.setColor(0x99fff4cb);
        for(int i=0;i<34;i++)c.drawCircle(r.nextInt(100),r.nextInt(55),.45f+r.nextFloat()*.52f,p);
        p.setColor(0xffffe6af);float sx=id%2==0?39:64;
        if(id!=10&&id!=11&&id!=6)c.drawCircle(sx,35,id==9?12:15,p);
        if(id==9){p.setColor(0xff3b4881);c.drawCircle(sx+5,31,11,p);}
        for(int k=0;k<3;k++){
            p.setColor(ink);p.setAlpha(90+k*63);path.rewind();path.moveTo(0,100);
            for(int x=0;x<=100;x+=2)path.lineTo(x,49+k*12+10*(float)Math.sin(.07*x+k+id)+r.nextFloat()*2);
            path.lineTo(100,100);c.drawPath(path,p);
        }
        if(id==5||id==0||id==2||id==11){
            for(int n=0;n<6;n++){
                path.rewind();path.moveTo(0,100);
                for(int i=0;i<=100;i++)path.lineTo(i,59+8*n+3*(float)Math.sin(.09*i+1.6*n));
                path.lineTo(100,100);p.setColor(n%2==0?ink:0xff9edbce);p.setAlpha(128+n*22);c.drawPath(path,p);
            }
            if(id==11){
                p.setStyle(Paint.Style.STROKE);p.setColor(0xccbef5f0);p.setStrokeWidth(1.3f);
                for(int i=0;i<13;i++)c.drawCircle(30+r.nextInt(40),10+r.nextInt(80),1+r.nextInt(5),p);
            }else{
                tri(0xfffff3d9,52,45,52,65,39,65);tri(0xffffbd91,55,50,55,65,65,65);
                tri(ink,34,67,69,67,52,74);
            }
        }else{
            for(int i=0;i<18;i++){
                float x=r.nextInt(106)-3;pine(ink,x,85,11+Math.abs(50-x)*(.4f+r.nextFloat()));
            }
            p.setColor(ink);c.drawOval(-20,79,120,125,p);
            if(id==4){
                path.rewind();path.moveTo(50,62);path.cubicTo(98,80,40,80,11,101);path.lineTo(75,101);
                path.cubicTo(40,84,108,76,50,62);p.setColor(0xffa7dcd3);c.drawPath(path,p);
            }
            if(id==6){
                p.setColor(0x53ff8032);c.drawCircle(49,67,27,p);
                tri(0xffff7730,33,81,54,33,63,81);tri(0xffffb43a,44,80,68,51,60,80);
                tri(0xffffeda4,44,80,50,57,58,80);p.setColor(0xffffbd68);c.drawRoundRect(30,82,69,86,2,2,p);
            }
            if(id==10){tri(0xffffeecc,56,16,36,47,51,46);tri(0xffffeecc,44,41,60,40,39,72);}
            if(id==3||id==7||id==10||id==12){
                p.setColor(0x88def4ff);p.setStrokeWidth(1.25f);for(int i=0;i<52;i++){
                    int x=r.nextInt(110),y=r.nextInt(100);c.drawLine(x,y,x-3,y+8,p);
                }
                if(id==12){
                    p.setColor(0xffb65549);c.drawRect(25,62,69,83,p);
                    tri(0xff622f39,19,64,47,45,75,64);
                    p.setColor(0xffffe39b);c.drawRect(34,68,42,76,p);c.drawRect(53,68,61,76,p);
                    pine(ink,78,87,46);
                }
                if(id==7){p.setColor(ink);c.drawRect(47,0,51,100,p);c.drawRect(0,42,100,46,p);}
            }
        }
        c.restore();
    }
}
