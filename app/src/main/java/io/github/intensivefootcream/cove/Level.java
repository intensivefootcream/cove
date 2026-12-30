package io.github.intensivefootcream.cove;

import android.content.Context;
import android.graphics.*;
import android.widget.SeekBar;

/** Wave-shaped volume track. The native SeekBar handles touch, keyboard and accessibility. */
final class Level extends SeekBar {
    final Paint ink=new Paint(Paint.ANTI_ALIAS_FLAG);
    final int tint,empty,handle,track;
    final float d;
    boolean silent;
    Level(Context context,int id,int color,int dim,int fg){
        super(context);
        d=getResources().getDisplayMetrics().density;
        track=id;tint=color;empty=dim;handle=fg;
        setMax(100);setKeyProgressIncrement(2);setThumb(null);setProgressDrawable(null);
        int p=Math.round(8*d);setPadding(p,0,p,0);setLayoutDirection(LAYOUT_DIRECTION_LTR);
        ink.setStrokeCap(Paint.Cap.ROUND);
    }
    protected synchronized void onDraw(Canvas c){
        float a=getPaddingLeft(),w=getWidth()-2*a,h=getHeight()/2f,x=a+w*getProgress()/100;
        int n=Math.max(2,Math.round(w/(4.8f*d)));
        if(isFocused()){ink.setColor(handle);ink.setStrokeWidth(d);c.drawLine(a,h+20*d,a+w,h+20*d,ink);}
        ink.setStrokeWidth(2.6f*d);
        for(int i=0;i<=n;i++){
            float u=i/(float)n,b=a+u*w;
            double beat=Math.sin(u*(17+track*6)+track*4)+.48*Math.sin(u*48+track);
            double grain=.5+.5*Math.cos(i*2.35+Math.sin(i*.62));
            float size=(float)(2+Math.abs(beat)*(3+4*grain)+3*grain)*d;
            ink.setColor(b<=x&&!silent?tint:empty);
            c.drawLine(b,h-size,b,h+size,ink);
        }
        ink.setColor(0x6009101a);ink.setStrokeWidth(11*d);c.drawLine(x,h-12*d,x,h+12*d,ink);
        ink.setColor(silent?handle:tint);ink.setStrokeWidth(7*d);c.drawLine(x,h-12*d,x,h+12*d,ink);
    }
}
