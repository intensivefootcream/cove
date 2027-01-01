package io.github.intensivefootcream.cove;
import android.graphics.*;

/** Blue hour in the mountains. All dimensions in a 420 x 250 viewport. */
final class Rail {
    static final Shader sky=new LinearGradient(0,0,0,234,new int[]{0xff070e26,0xff293260,0xffb98095,0xff354467,0xff081629},
        new float[]{0,.35f,.61f,.72f,1},Shader.TileMode.CLAMP);
    static final Shader shade=new LinearGradient(0,0,260,0,0xb0091429,0x00071425,Shader.TileMode.CLAMP);
    static void draw(Canvas c,Paint p,Path path,float w,float h,float t,float progress,boolean square){
        c.save();c.scale(w/420,h/250);p.setStyle(Paint.Style.FILL);p.setShader(sky);p.setColor(Color.WHITE);
        c.drawRect(0,0,420,250,p);p.setShader(null);
        for(int i=1;i<=53;i++){
            int x=i*157%420,y=9+i*i*41%104;
            p.setColor(0xfffef3cb);p.setAlpha(149+(int)(85*Voyage.sin(t*.85+i)));
            c.drawCircle(x,y,i%6==0?1.35f:.68f,p);
        }
        float mx=square?265:330;
        c.save();c.translate(mx,74);c.scale(420*h/(250*w),1);
        for(int i=1;i<5;i++){p.setColor(0x0fffdc9a);c.drawCircle(0,0,27+i*7,p);}
        p.setColor(0xffffebbd);c.drawCircle(0,0,square?35:27,p);c.restore();
        for(int k=0;k<3;k++){
            p.setColor(k==0?0xff575884:k==1?0xff303e66:0xff162940);
            path.rewind();path.moveTo(0,250);
            for(int i=0;i<=420;i+=3){
                float y=117+18*k+18*Voyage.sin(.019*i-2*k)+9*Voyage.sin(.057*i+k)+2*Voyage.sin(.29*i);
                path.lineTo(i,y);
            }
            path.lineTo(420,250);c.drawPath(path,p);
        }
        if(!square){p.setShader(shade);c.drawRect(0,0,420,250,p);p.setShader(null);}
        p.setColor(0xff0a162b);c.drawRect(0,156,420,162,p);
        for(int i=-24;i<455;i+=44){
            path.rewind();path.moveTo(i-24,162);path.quadTo(i-4,164,i-4,187);
            path.lineTo(i-4,223);path.lineTo(i+4,223);path.lineTo(i+4,187);path.quadTo(i+4,164,i+24,162);c.drawPath(path,p);
        }
        p.setColor(0xff9aa9bd);c.drawRect(0,155,420,156,p);
        float x=(square?311:201+171*progress)+2*Voyage.sin(t*.36);
        c.save();c.translate(x,154+.38f*Voyage.sin(t*5));
        if(square)c.scale(1.48f,1.22f);
        for(int j=0;j<4;j++){
            float a=-42*(j+1);
            p.setColor(0xff101a31);c.drawRoundRect(a,-16,a+41,1,3,3,p);
            p.setColor(0xff77aea9);c.drawRoundRect(a,-16,a+40,-14,2,2,p);
            p.setColor(0xffc46050);c.drawRect(a,-5,a+41,-2,p);
            for(int i=0;i<5;i++){
                p.setColor((j*5+i)%4==1?0xff466179:0xffffcf86);
                c.drawRoundRect(a+3+7*i,-12,a+8+7*i,-7,1,1,p);
            }
        }
        p.setColor(0xffe68263);path.rewind();path.moveTo(-2,-16);path.cubicTo(10,-16,13,-11,19,-3);
        path.lineTo(18,0);path.lineTo(-2,0);c.drawPath(path,p);p.setColor(0xff16283c);c.drawRoundRect(2,-13,11,-7,2,2,p);
        p.setColor(0xffffefb8);c.drawCircle(16,-4,2,p);
        p.setColor(0x45ffdf9a);path.rewind();path.moveTo(16,-4);path.lineTo(55,-11);path.lineTo(55,1);c.drawPath(path,p);c.restore();
        p.setColor(0xff08162b);c.drawOval(-95,196,517,301,p);
        for(int i=-1;i<36;i++){
            float a=i*13-((t*3)%13),y=188+9*Voyage.sin(a*.053),height=15+66*(float)Math.pow(Math.abs(210-a)/230,4);
            for(int b=0;b<3;b++){
                float d=height*(.13f+b*.06f),top=y-height*(.85f-b*.24f);
                path.rewind();path.moveTo(a,top);path.lineTo(a+d,top+height*.59f);path.lineTo(a-d,top+height*.59f);c.drawPath(path,p);
            }
        }
        c.restore();
    }
}
