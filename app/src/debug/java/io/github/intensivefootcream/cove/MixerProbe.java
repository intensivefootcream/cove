package io.github.intensivefootcream.cove;

import android.app.*;
import android.content.Intent;
import android.graphics.*;
import android.os.*;
import android.view.*;
import android.view.accessibility.AccessibilityNodeInfo;
import java.io.*;

/** Debug only. Run on a disposable emulator via tests/device.sh. */
public class MixerProbe extends Instrumentation {
    Home home;
    UiAutomation ui;

    public void onCreate(Bundle b){super.onCreate(b);start();}
    public void onStart(){
        Bundle result=new Bundle();
        try {
            home=(Home)startActivitySync(new Intent(getTargetContext(),Home.class).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
            ui=getUiAutomation();
            tap("Mixes");
            tap("First five");
            tap("Play");
            waitForIdleSync();
            SystemClock.sleep(900);
            verify(0,47,-1);
            tap("Mute Brown noise");
            Rect bar=bounds("Pine wind level");
            int x=bar.centerX(),y=bar.centerY();
            long t=SystemClock.uptimeMillis();
            touch(t,MotionEvent.ACTION_DOWN,x,y);
            for(int i=1;i<=12;i++){
                x=bar.centerX()+i*bar.width()/40;
                touch(t,MotionEvent.ACTION_MOVE,x,y);
                SystemClock.sleep(24);
            }
            touch(t,MotionEvent.ACTION_UP,x,y);
            verify(0,0,-1);
            if(Player.live.mix.nature<=70)throw new AssertionError("Wind level did not rise");
            try(FileOutputStream file=home.openFileOutput("muted.png",0)){
                ui.takeScreenshot().compress(Bitmap.CompressFormat.PNG,100,file);
            }
            tap("Brown noise");
            tap("White");
            verify(2,0,-1);
            tap("Solo White noise");
            verify(2,0,0);
            tap("Exit solo");
            verify(2,0,-1);
            tap("Unmute White noise");
            verify(2,47,-1);
            tap("Solo White noise");
            verify(2,47,0);
            tap("White noise");
            tap("Brown");
            verify(0,47,0);
            tap("Exit solo");
            verify(0,47,-1);
            tap("Pause");
            result.putString("result","MIXER PASSED");
            finish(Activity.RESULT_OK,result);
        }catch(Throwable failure){
            result.putString("error",android.util.Log.getStackTraceString(failure));
            finish(Activity.RESULT_CANCELED,result);
        }
    }
    void verify(int color,int base,int solo){
        waitForIdleSync();SystemClock.sleep(400);
        Mix m=Player.active()?Player.live.mix:null;
        if(m==null)throw new AssertionError("No active player");
        if(m.scene!=2||m.color!=color||m.base!=base||m.solo!=solo||
            m.output(0)!=(solo==0?47:base)||m.output(1)!=(solo==0?0:m.nature)||
            !m.toString().equals(Mix.load(home).toString()))throw new AssertionError(m.toString());
        Bundle info=new Bundle();info.putString("signal",m.summary()+" "+m.output(0)+" / "+m.output(1));sendStatus(1,info);
    }
    void touch(long down,int action,int x,int y){
        MotionEvent e=MotionEvent.obtain(down,SystemClock.uptimeMillis(),action,x,y,0);
        e.setSource(InputDevice.SOURCE_TOUCHSCREEN);sendPointerSync(e);e.recycle();
    }
    void tap(String name){
        Rect r=bounds(name);
        long now=SystemClock.uptimeMillis();
        touch(now,MotionEvent.ACTION_DOWN,r.centerX(),r.centerY());
        touch(now,MotionEvent.ACTION_UP,r.centerX(),r.centerY());
    }
    Rect bounds(String name){
        for(int i=0;i<16;i++){
            SystemClock.sleep(i==0?650:250);
            Rect r=locate(ui.getRootInActiveWindow(),name);
            if(r!=null&&!r.isEmpty())return r;
        }
        throw new AssertionError("Missing "+name);
    }
    Rect locate(AccessibilityNodeInfo node,String name){
        if(node==null)return null;
        if(name.contentEquals(String.valueOf(node.getText()))||name.contentEquals(String.valueOf(node.getContentDescription()))){
            Rect r=new Rect();node.getBoundsInScreen(r);return r;
        }
        for(int n=0;n<node.getChildCount();n++){
            Rect r=locate(node.getChild(n),name);if(r!=null)return r;
        }
        return null;
    }
}
