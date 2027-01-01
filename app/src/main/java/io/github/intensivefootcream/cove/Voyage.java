package io.github.intensivefootcream.cove;
import android.graphics.*;
import android.view.View;
import android.os.SystemClock;

/** Small transparent layer over Coast. Only the moving view needs to be redrawn. */
final class Voyage extends View {
    final Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);
    final Path path=new Path();
    final boolean motion,quiet,wide,rail;
    boolean moving,returning;
    float progress=-1;
    static long last;
    static double phase;
    float target;
    Voyage(Home h){
        super(h);rail=h.m.scene==17;motion=h.prefs.getBoolean("motion",true)&&android.animation.ValueAnimator.areAnimatorsEnabled();
        wide=h.wide;quiet=h.quiet;p.setStrokeCap(Paint.Cap.ROUND);
    }
    void update(boolean active,float amount,boolean rest){
        boolean animate=active&&motion&&getWindowVisibility()==VISIBLE;
        if(animate!=moving||target!=amount||progress<0||returning!=rest){
            if(animate!=moving)last=0;
            target=amount;
            if(progress<0||!animate||Math.abs(progress-amount)>.4f)progress=amount;
            moving=animate;returning=rest;invalidate();
        }
    }
    static float sin(double n){return (float)Math.sin(n);}
    void line(Canvas c,int color,float w,float x,float y,float end,float y2){
        p.setColor(color);p.setStrokeWidth(w);c.drawLine(x,y,end,y2,p);
    }
    void triangle(Canvas c,int color,float ax,float ay,float bx,float by,float cx,float cy){
        p.setColor(color);path.rewind();path.moveTo(ax,ay);path.lineTo(bx,by);path.lineTo(cx,cy);path.close();c.drawPath(path,p);
    }
    public void onWindowFocusChanged(boolean focus){super.onWindowFocusChanged(focus);if(focus)invalidate();}
    protected void onDraw(Canvas c){
        if(moving&&isShown()&&hasWindowFocus()&&getWindowVisibility()==VISIBLE){
            long now=SystemClock.uptimeMillis();
            long dt=last==0?0:Math.min(50,now-last);
            phase+=dt*.001;
            progress+=(target-progress)*(1-(float)Math.exp(-dt*.007));
            last=now;
            if(isHardwareAccelerated())postInvalidateOnAnimation();else postInvalidateDelayed(32);
        }else last=0;
        float t=motion?(float)phase:0,w=getWidth()/420f,h=getHeight()/250f;
        if(rail){Rail.draw(c,p,path,getWidth(),getHeight(),t,quiet?.42f:Math.max(0,progress),false);return;}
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
            float x=210+105*Math.max(0,progress),y=(wide?176:165)+1.4f*sin(t*1.56)+.65f*sin(t*.89);
            // The changing waterline and tapered wake connect the hull to the bay.
            for(int i=1;i<12;i++){
                p.setColor(i/12f<=progress?0xd4b2f6de:0x80fff6df);
                c.drawCircle(210+i*8.75f,y+4+.48f*sin(i+t),.95f,p);
            }
            c.translate(x+1.35f*sin(.81*t),y);c.scale(Math.min(w,h)/w,Math.min(w,h)/h);
            boat(c,p,path,t,returning);
        }
        c.restore();
    }
    static void boat(Canvas c,Paint p,Path path,float t,boolean returning){
        c.save();p.setShader(null);p.setStyle(Paint.Style.FILL);p.setStrokeCap(Paint.Cap.ROUND);
        if(returning)c.scale(-1,1);
        p.setColor(0x7513304b);c.drawOval(-17,0,15,4,p);
        for(int i=0;i<5;i++){
            float drift=sin(i*1.35+t*1.65),x=-13-i*4+drift*2;
            p.setColor(0xbbffeed1-i*0x20000000);p.setStrokeWidth(.95f);
            c.drawLine(x-6,1+i*.7f,x+4+drift*2,1+i*.7f,p);
        }
        c.rotate(2.5f*sin(t*1.56-.55)+.85f*sin(.8*t));
        p.setColor(0xff162a43);p.setStrokeWidth(1.45f);c.drawLine(-1,-3,-1,-31,p);
        path.rewind();path.moveTo(-1,-31);path.lineTo(-11,-29+sin(t*3));path.lineTo(-1,-26);
        p.setColor(0xfffa7767);c.drawPath(path,p);
        float wind=sin(t*1.65);
        path.rewind();path.moveTo(-2.2f,-25);path.quadTo(-12+wind,-20,-15,-6);
        path.quadTo(-10,-5,-2.2f,-6);p.setColor(0xfffff5df);c.drawPath(path,p);
        path.rewind();path.moveTo(0,-23);path.quadTo(4+wind,-14,14,-6);
        path.lineTo(0,-6);p.setColor(0xffffc793);c.drawPath(path,p);
        path.rewind();path.moveTo(-17,-4);path.quadTo(0,-2,18,-5);
        path.lineTo(10,1.6f);path.lineTo(-12,1.6f);p.setColor(0xff14263f);c.drawPath(path,p);
        path.rewind();path.moveTo(-16,-4);path.quadTo(0,-2.2f,17,-5);
        p.setColor(0xffff8866);p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(1.6f);c.drawPath(path,p);
        p.setStyle(Paint.Style.FILL);c.restore();
    }
}
