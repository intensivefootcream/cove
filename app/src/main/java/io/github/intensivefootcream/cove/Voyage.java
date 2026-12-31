package io.github.intensivefootcream.cove;
import android.graphics.*;
import android.view.View;
import android.os.SystemClock;

/** Small transparent layer over Coast. Only the moving view needs to be redrawn. */
final class Voyage extends View {
    final Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);
    final Path path=new Path();
    final boolean motion,quiet,wide;
    boolean moving;
    float progress=-1,seconds;
    long last;
    boolean returning;
    Voyage(Home h){
        super(h);motion=h.prefs.getBoolean("motion",true)&&android.animation.ValueAnimator.areAnimatorsEnabled();
        wide=h.wide;quiet=h.quiet;p.setStrokeCap(Paint.Cap.ROUND);
    }
    void update(boolean active,float amount,boolean rest){
        boolean animate=active&&motion&&getWindowVisibility()==VISIBLE;
        if(animate!=moving||progress!=amount||returning!=rest){
            if(animate!=moving)last=0;
            moving=animate;progress=amount;returning=rest;invalidate();
        }
    }
    static float sin(double n){return (float)Math.sin(n);}
    void line(Canvas c,int color,float w,float x,float y,float end,float y2){
        p.setColor(color);p.setStrokeWidth(w);c.drawLine(x,y,end,y2,p);
    }
    void triangle(Canvas c,int color,float ax,float ay,float bx,float by,float cx,float cy){
        p.setColor(color);path.rewind();path.moveTo(ax,ay);path.lineTo(bx,by);path.lineTo(cx,cy);path.close();c.drawPath(path,p);
    }
    protected void onDraw(Canvas c){
        if(moving&&isShown()&&getWindowVisibility()==VISIBLE){
            long now=SystemClock.uptimeMillis();
            if(last!=0)seconds+=Math.min(now-last,160)*.001f;
            last=now;postInvalidateDelayed(75);
        }else last=0;
        float t=seconds,w=getWidth()/420f,h=getHeight()/250f;
        c.save();c.scale(w,h);
        p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(1.6f);p.setColor(0xe519263e);
        for(int i=0;i<4;i++){
            float x=294+i*18+22*sin(t*.18+i*.06),y=73-i*6+5*sin(.41*t+i);
            float wing=2+2.6f*sin(2.46*t+i*1.67);
            path.rewind();path.moveTo(x-6,y-wing);path.quadTo(x-3,y-2,x,y+1);
            path.quadTo(x+2,y-2,x+6,y-wing-1);c.drawPath(path,p);
        }
        p.setStyle(Paint.Style.FILL);p.setColor(0x20ffe59c);
        c.drawCircle(343,107,12+4*sin(1.4*t),p);
        for(int i=0;i<36;i++){
            float x=202+(i*79)%140+6*sin(.62*t+i),y=157+(i*23)%58+sin(t*.72+i);
            float v=sin(i*3+.97*t);
            line(c,Color.argb((int)(76+65*v),255,236,190),1,x,y,x+8+6*v,y);
        }
        if(!quiet){
            float a=191,b=310,y=wide?176:165;
            for(int i=0;i<=12;i++){
                p.setColor(i/12f<=progress?0xffacf4e0:0xaaffecd1);
                c.drawCircle(a+(b-a)*i/12,y+4,1.3f,p);
            }
            float x=a+(b-a)*Math.max(0,progress);
            c.translate(x,y+1.25f*sin(1.62*t));c.scale(Math.min(w,h)/w,Math.min(w,h)/h);
            c.rotate(2.4f*sin(t*1.6));
            if(returning)c.scale(-1,1);
            line(c,0xdbeffff7,1.25f,-22,2,-5,2);
            line(c,0x88fff5e3,1,-17,5,3,5);
            line(c,0xff142439,1.9f,-1,0,-1,-30);
            triangle(c,0xfffa7663,-1,-30,-11,-28,-1,-25);
            triangle(c,0xfffff6db,-3,-24,-3,-5,-16,-5);
            triangle(c,0xffffc98a,1,-20,1,-5,12,-5);
            p.setColor(0xff192a41);path.rewind();path.moveTo(-17,-3);path.lineTo(17,-3);
            path.lineTo(10,3);path.lineTo(-12,3);path.close();c.drawPath(path,p);
            line(c,0xffff8777,2,-16,-3,16,-3);
        }
        c.restore();
    }
}
