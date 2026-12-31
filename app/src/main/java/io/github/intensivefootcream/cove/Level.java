package io.github.intensivefootcream.cove;
import android.content.Context;
import android.graphics.*;
import android.widget.SeekBar;

/** Layer fader. The native SeekBar retains touch, keyboard and accessibility. */
final class Level extends SeekBar {
    final Paint ink=new Paint(Paint.ANTI_ALIAS_FLAG);
    final Path path=new Path();
    final int tint,empty,handle,track;
    final float d;
    boolean silent;
    Shader gradient;
    static int[] dark={0xffe6ae83,0xffffaaca,0xfff5f8ff,0xff9dda91,0xffbdcad8,0xff89bdff,0xffc7a6ff,0xffef92ab,0xffc1c3d6};
    static int[] day={0xff874821,0xffa22a63,0xff35485a,0xff23643b,0xff505c6c,0xff165da4,0xff6c40a4,0xff992849,0xff11151b};
    static int colour(boolean light,int id){return (light?day:dark)[id];}
    Level(Context context,int id,int color,int dim,int fg){
        super(context);
        d=getResources().getDisplayMetrics().density;
        track=id;tint=color;empty=dim;handle=fg;
        setMax(100);setKeyProgressIncrement(2);setThumb(null);setProgressDrawable(null);
        int p=Math.round(13*d);setPadding(p,0,p,0);setLayoutDirection(LAYOUT_DIRECTION_LTR);
        ink.setStrokeCap(Paint.Cap.ROUND);
    }
    protected void onSizeChanged(int w,int h,int oldW,int oldH){
        super.onSizeChanged(w,h,oldW,oldH);
        if(w>0)gradient=new LinearGradient(0,0,w,0,(tint&0xffffff)|0x8c000000,tint,Shader.TileMode.CLAMP);
    }
    protected synchronized void onDraw(Canvas c){
        float a=getPaddingLeft(),w=getWidth()-2*a,h=getHeight()/2f,x=a+w*getProgress()/100;
        if(w<=0)return;
        float r=13*d;
        ink.setShader(null);ink.setStyle(Paint.Style.FILL);ink.setColor(empty);ink.setAlpha(96);
        c.drawRoundRect(0,h-r,getWidth(),h+r,r,r,ink);
        ink.setColor(0xffffffff);
        if(!silent&&getProgress()>0){
            ink.setShader(gradient);c.drawRoundRect(0,h-r,x+r,h+r,r,r,ink);ink.setShader(null);
        }
        // Three different ribbons. The fill encodes gain, never an audio measurement.
        for(int j=0;j<2;j++){
            path.rewind();ink.setStrokeWidth((j==0?1.45f:1)*d);ink.setStyle(Paint.Style.STROKE);
            int steps=Math.max(24,(int)(w/(1.9f*d)));
            for(int i=0;i<=steps;i++){
                float u=i/(float)steps;
                double z=u*(track==0?36:track==1?18:27)+j*.88;
                float y=h+(float)((Math.sin(z)*4.3+Math.sin(z*1.62)*2.1)*Math.sin(u*Math.PI))*d;
                if(i==0)path.moveTo(a,y);else path.lineTo(a+w*u,y);
            }
            ink.setColor(empty);ink.setAlpha(j==0?210:128);c.drawPath(path,ink);
            if(!silent){
                c.save();c.clipRect(0,0,x,getHeight());
                ink.setColor(Color.red(handle)>160?0xff152338:0xffffffff);ink.setAlpha(j==0?185:95);
                c.drawPath(path,ink);c.restore();
            }
        }
        ink.setStyle(Paint.Style.FILL);
        int knob=Color.red(handle)>160?0xff112132:0xffffffff;
        ink.setColor(knob);c.drawCircle(x,h,(isPressed()?12.3f:10.8f)*d,ink);
        ink.setStyle(Paint.Style.STROKE);ink.setColor(silent?handle:tint);ink.setStrokeWidth(2*d);
        c.drawCircle(x,h,10.6f*d,ink);
        ink.setStrokeWidth(1.65f*d);for(int i=-1;i<=1;i+=2)c.drawLine(x+i*1.85f*d,h-3*d,x+i*1.85f*d,h+3*d,ink);
        if(isFocused()){ink.setColor(handle);c.drawRoundRect(d,h-r-4*d,getWidth()-d,h+r+4*d,r,r,ink);}
    }
}
