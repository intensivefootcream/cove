package io.github.intensivefootcream.cove;
import android.content.Context;
import android.graphics.*;
import android.view.View;

/** All control artwork uses a shared 24-unit grid. */
final class Glyph extends View {
    final Paint p=new Paint(3);
    String kind;int ink;
    Glyph(Context c,String kind,int ink){super(c);this.kind=kind;this.ink=ink;}
    void line(Canvas c,float...xy){for(int i=2;i<xy.length;i+=2)c.drawLine(xy[i-2],xy[i-1],xy[i],xy[i+1],p);}
    protected void onDraw(Canvas c){
        float s=Math.min(getWidth(),getHeight())/48f;
        c.translate(getWidth()/2f-12*s,getHeight()/2f-12*s);c.scale(s,s);
        p.setStrokeWidth(1.7f);p.setStrokeCap(Paint.Cap.ROUND);p.setStrokeJoin(Paint.Join.ROUND);
        p.setColor(ink);p.setStyle(Paint.Style.STROKE);
        switch(kind){
            case "play":p.setStyle(Paint.Style.FILL_AND_STROKE);Path a=new Path();a.moveTo(7,4);a.lineTo(20,12);a.lineTo(7,20);a.close();c.drawPath(a,p);break;
            case "pause":p.setStrokeWidth(4);line(c,8,5,8,19);line(c,16,5,16,19);break;
            case "sound":case "mute":
                line(c,3,9,7,9,12,5,12,19,7,15,3,15,3,9);
                if(kind.equals("sound")){c.drawArc(8,7,17,17,-52,104,false,p);c.drawArc(4,3,21,21,-49,98,false,p);}
                else{line(c,16,10,21,15);line(c,16,15,21,10);}break;
            case "down":line(c,7,10,12,15,17,10);break;
            case "pine":line(c,12,2,5,12,8,12,3,18,21,18,16,12,19,12,12,2);line(c,12,18,12,22);break;
            case "water":for(int y=7;y<=18;y+=5){Path w=new Path();w.moveTo(2,y);w.rCubicTo(5,-6,9,6,20,0);c.drawPath(w,p);}break;
            case "fire":Path f=new Path();f.moveTo(11,2);f.cubicTo(12,9,3,10,5,17);f.cubicTo(8,24,20,22,19,13);f.lineTo(17,9);f.lineTo(15,12);f.quadTo(16,6,11,2);c.drawPath(f,p);break;
            case "save":line(c,5,21,5,4,19,4,19,21,12,16,5,21);break;
            case "settings":for(int i=0;i<3;i++){int x=i==1?15:8,y=5+7*i;line(c,3,y,x-3,y);c.drawCircle(x,y,2.4f,p);line(c,x+3,y,21,y);}break;
            case "noise":for(int i=0;i<5;i++){int h=new int[]{3,7,10,5,2}[i];line(c,4+4*i,12-h,4+4*i,12+h);}break;
            case "moon":Path moon=new Path();moon.moveTo(13,3);moon.cubicTo(0,3,0,21,13,21);moon.quadTo(19,21,21,15);moon.cubicTo(13,17,9,10,13,3);c.drawPath(moon,p);line(c,18,4,18,9);line(c,15.5f,6.5f,20.5f,6.5f);break;
            case "train":c.drawRoundRect(5,2,19,18,4,4,p);line(c,5,11,19,11);line(c,8,18,5,22);line(c,16,18,19,22);line(c,8,5,16,5);c.drawPoint(9,14.5f,p);c.drawPoint(15,14.5f,p);break;
            case "nature":c.drawArc(6,3,18,16,180,180,false,p);c.drawArc(2,8,10,16,90,183,false,p);c.drawArc(14,8,22,16,-90,180,false,p);line(c,6,16,18,16);for(int i=0;i<3;i++)line(c,8+4*i,19,7+4*i,21);break;
            case "music":line(c,9,17,9,6,20,3,20,15);c.drawOval(3,14,9,20,p);c.drawOval(14,12,20,18,p);break;
            case "plus":line(c,12,5,12,19);line(c,5,12,19,12);break;
            case "focus":for(int i=0;i<4;i++){line(c,4,9,4,4,9,4);c.rotate(90,12,12);}c.drawCircle(12,12,2,p);break;
            case "arrow":line(c,10,7,15,12,10,17);break;
            case "info":c.drawCircle(12,12,9,p);line(c,12,11,12,16);c.drawPoint(12,7,p);break;
            case "task":c.drawCircle(12,12,9,p);line(c,8,12,11,15,16,9);break;
        }
    }
}
