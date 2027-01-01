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
            if(bounds("Country rain").width()<home.dp(52)||bounds("Field recording").width()<home.dp(70))
                throw new AssertionError("Nature caption collapsed");
        try(FileInputStream in=home.openFileInput("fields.zip")){
            if(Field.unpack(home,in,v->{})!=3)throw new AssertionError("Package count");
        }
            tap("Mixes");bounds("First five");capture("mixes");
            tap("First five");
            tap("Play");
            runOnMainSync(()->{});
            SystemClock.sleep(900);
            verify(0,30,-1);
            tap("Mute Brown noise");
            Rect bar=bounds("High pines level");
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
            capture("colors");tap("White");
            verify(2,0,-1);
            tap("Solo White noise");
            verify(2,0,0);
            tap("Exit solo");
            verify(2,0,-1);
            tap("Unmute White noise");
            verify(2,30,-1);
            tap("Solo White noise");
            verify(2,30,0);
            tap("White noise");
            tap("Brown");
            verify(0,30,0);
            tap("Exit solo");
            verify(0,30,-1);
            tap("Pause");
            recordings();
            widgets();
            themes();
            runOnMainSync(()->home.startActivity(new Intent(home,Shortcut.class).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)));
            SystemClock.sleep(2000);
            if(!Player.active()||Player.clock.round()!=2)throw new AssertionError("Shortcut resume");
            runOnMainSync(()->Player.send(home,"stop"));
            sleeper();
            result.putString("result","MIXER PASSED");
            finish(Activity.RESULT_OK,result);
        }catch(Throwable failure){
            try{capture("failure");}catch(Throwable ignored){}
            result.putString("error",android.util.Log.getStackTraceString(failure));
            finish(Activity.RESULT_CANCELED,result);
        }
    }
    void capture(String name)throws Exception{
        SystemClock.sleep(450);
        try(FileOutputStream file=home.openFileOutput(name+".png",0)){
            ui.takeScreenshot().compress(Bitmap.CompressFormat.PNG,100,file);
        }
    }
    void sleeper()throws Exception{
        runOnMainSync(()->{
            home.prefs.edit().putBoolean("hidden",false).putInt("look",0).putInt("bell",1).apply();
            home.redraw();
        });
        tap("Mixes");tap("Night train");tap("Play");SystemClock.sleep(1600);
        Mix a=Mix.load(home);
        if(!a.sleep||a.scene!=17||a.output(2)!=0||a.minutes!=45||!Player.clock.sleep||Player.live.fadeMs!=120000
            ||!Player.live.fieldReady||!Player.live.fieldPlayer.isPlaying())throw new AssertionError("Sleep train "+a);
        capture("train");
        if(a.solo!=-1||a.output(0)!=3||a.output(1)!=70||Player.live.fieldGain<.64f)throw new AssertionError("Train balance "+a);
        for(android.service.notification.StatusBarNotification n:home.getSystemService(NotificationManager.class).getActiveNotifications())
            if(n.getId()!=61)throw new AssertionError("Unexpected second notification");
        if(!Player.live.session.isActive())throw new AssertionError("No media session");
        runOnMainSync(()->{
            Player.clock.anchor=SystemClock.elapsedRealtime()-Player.clock.span+60000;
            Player.live.syncClock();
            if(Math.abs(Player.live.gain()-.5f)>.01f)throw new AssertionError("Sleep fade");
            Player.clock.anchor-=60001;Player.live.syncClock();
        });
        SystemClock.sleep(800);
        if(Player.active()||Chime.player!=null)throw new AssertionError("Sleep end");
        runOnMainSync(()->{
            Mix old=new Mix(a);old.base=14;old.nature=44;old.minutes=90;
            home.prefs.edit().remove("train16").putString("mix",old.toString()).apply();
            Mix upgraded=Mix.load(home);
            if(upgraded.base!=3||upgraded.nature!=70||upgraded.minutes!=90)throw new AssertionError("Train upgrade");
            old.nature=33;
            home.prefs.edit().remove("train16").putString("mix",old.toString()).apply();
            if(Mix.load(home).nature!=33)throw new AssertionError("Changed user mix");
            a.save(home);
        });
    }
    void widgets()throws Exception{
        long left=Player.rest;
        if(left<=0||!Mix.prefs(home).contains("held")||Player.live==null||!Player.live.session.isActive())throw new AssertionError("Missing paused media session");
        if(Player.live.session.getController().getPlaybackState().getState()!=android.media.session.PlaybackState.STATE_PAUSED)
            throw new AssertionError("Missing paused media state");
        tap("Settings");bounds("Widgets");capture("settings");tap("Widgets");
        bounds("Add Mini");capture("widgets");
        tap("Add five minutes");SystemClock.sleep(900);
        if(Player.rest!=left+300000)throw new AssertionError("Widget extend "+Player.rest+" vs "+left);
        tap("Resume");SystemClock.sleep(1300);
        if(!Player.active()||Player.clock.round()!=2)throw new AssertionError("Widget play");
        capture("live");
        String before=Player.live.mix.title;
        long deadline=Player.live.until;
        tap("Next mix");SystemClock.sleep(900);
        if(Player.live.mix.title.equals(before)||deadline!=Player.live.until)throw new AssertionError("Widget cycle");
        tap("Hide mix names on widgets and media controls");SystemClock.sleep(800);
        if(!"Cove".equals(Player.live.session.getController().getMetadata().getString(android.media.MediaMetadata.METADATA_KEY_TITLE).split("  ")[0]))
            throw new AssertionError("Privacy");
        tap("Pause");SystemClock.sleep(750);
        if(Player.active())throw new AssertionError("Widget pause");
        tap("Close");SystemClock.sleep(650);
        tap("Settings");tap("Timer chime");bounds("Whisper");capture("chime");
        tap("Off");SystemClock.sleep(700);
        if(Mix.prefs(home).getInt("bell",1)!=0)throw new AssertionError("Silent setting");
        runOnMainSync(()->{
            Player.rest=-1;Player.clock.phase=0;Player.recall(home);
        });
        if(Player.rest<=0||Player.clock.round()!=2)throw new AssertionError("Paused state restore");
    }
    void themes()throws Exception{
        for(int look:new int[]{2,1}){
            runOnMainSync(()->{home.prefs.edit().putInt("look",look).apply();home.redraw();});
            capture(look==2?"light":"amoled");
        }
        // Verify all five synthetic scene IDs from previous releases migrate.
        int[] mapped={8,10,6,11,9};
        for(int i=0;i<5;i++){
            Mix old=new Mix();old.scene=i;
            if(new Mix(old.toString()).scene!=mapped[i])throw new AssertionError("Migration "+i);
        }
    }
    void recordings() throws Exception {
        SystemClock.sleep(650);
        // A bad download must not clobber a known good file.
        try{
            Field.items[0].store(home,new ByteArrayInputStream(new byte[8]),v->{});
            throw new AssertionError("Short file accepted");
        }catch(IOException expected){}
        if(!Field.items[0].ready(home))throw new AssertionError("Lost recording");
        tap("High pines");
        bounds("High pines");
        try(FileOutputStream file=home.openFileOutput("library.png",0)){
            ui.takeScreenshot().compress(Bitmap.CompressFormat.PNG,100,file);
        }
        tap("Loop crossfade  ·  6 s");
        tap("12 seconds");
        // sendPointerSync ends before View.performClick runs on some emulators.
        runOnMainSync(()->{});
        for(int i=0;i<30&&Player.cross(home)!=12;i++)SystemClock.sleep(100);
        if(Player.cross(home)!=12)throw new AssertionError("Crossfade setting "+Player.cross(home));
        SystemClock.sleep(450);
        tap("High pines");
        tap("High pines");
        SystemClock.sleep(450);
        if(Mix.load(home).scene!=6)throw new AssertionError("Recording selection was lost");
        // A second CC0 recording stands in for a user-selected file in the song decoder.
        runOnMainSync(()->{
            home.m.uri=android.net.Uri.fromFile(Field.items[1].file(home)).toString();
            home.m.song="Island wind";home.apply(false);
        });
        tap("Resume");
        SystemClock.sleep(2100);
        verifyPlayers(true);
        // Seek to the real end so the two decoders overlap and swap roles.
        runOnMainSync(()->{
            Player p=Player.live;
            p.fieldPlayer.seekTo(p.fieldPlayer.getDuration()-4800,android.media.MediaPlayer.SEEK_CLOSEST);
        });
        boolean[] joined={false,false};
        for(int i=0;i<65&&!joined[1];i++){
            SystemClock.sleep(165);
            runOnMainSync(()->{
                Player p=Player.live;
                if(p.overlap&&p.standby.isPlaying()&&p.fieldPlayer.isPlaying()&&p.blend>0)joined[0]=true;
                if(p.loops>0&&p.fieldPlayer.isPlaying())joined[1]=true;
            });
        }
        if(!joined[0]||!joined[1])throw new AssertionError("Loop overlap "+joined[0]+" swap "+joined[1]);
        verifyPlayers(true);
        tap("Mute High pines");
        verifyPlayers(false);
        tap("Unmute High pines");
        verifyPlayers(true);
        tap("Solo High pines");SystemClock.sleep(450);
        if(Player.live.mix.output(0)!=0||Player.live.mix.output(2)!=0||Player.live.mix.output(1)==0)
            throw new AssertionError("Solo routing");
        tap("Exit solo");
        verifyPlayers(true);
        tap("Session timer");bounds("Pomodoro");capture("timers");tap("Pomodoro");
        SystemClock.sleep(850);
        runOnMainSync(()->{
            if(!Player.clock.isPomodoro())throw new AssertionError("Timer");
            Player.clock.anchor=SystemClock.elapsedRealtime()-Player.clock.span;Player.live.syncClock();
        });
        SystemClock.sleep(1200);
        if(Chime.player==null)throw new AssertionError("No chime at phase change");
        if(!Player.clock.onBreak()||Player.live.phaseLevel!=.25f)throw new AssertionError("Auto break");
        SystemClock.sleep(1600);capture("break");
        tap("Session timer");tap("Start next round");SystemClock.sleep(450);
        if(Player.clock.round()!=2||Player.clock.onBreak())throw new AssertionError("Skip");
        tap("Pause");
        SystemClock.sleep(600);
        if(Player.active())throw new AssertionError("Players still running");
    }
    void verifyPlayers(boolean audible){
        runOnMainSync(()->{});SystemClock.sleep(450);
        final boolean[] ok={false};
        runOnMainSync(()->{
            Player p=Player.live;
            ok[0]=p!=null&&p.ready&&p.fieldReady&&p.mp.isPlaying()&&p.fieldPlayer.isPlaying()&&
                p.mix.output(0)==30&&p.mix.output(2)>0&&p.mix.recording()==Field.items[0]&&
                (p.fieldGain>0)==audible&&p.mix.output(1)==(audible?p.mix.nature:0);
        });
        if(!ok[0])throw new AssertionError("Independent playback failed "+audible);
        Bundle info=new Bundle();info.putString("layers","Noise + file and field gain "+Player.live.fieldGain);sendStatus(1,info);
    }
    void verify(int color,int base,int solo){
        runOnMainSync(()->{});SystemClock.sleep(400);
        Mix m=Player.active()?Player.live.mix:null;
        if(m==null)throw new AssertionError("No active player");
        if(m.scene!=6||m.color!=color||m.base!=base||m.solo!=solo||
            m.output(0)!=(solo==0?30:base)||m.output(1)!=(solo==0?0:m.nature)||
            !m.toString().equals(Mix.load(home).toString()))throw new AssertionError(m.toString());
        Bundle info=new Bundle();info.putString("signal",m.summary()+" "+m.output(0)+" / "+m.output(1));sendStatus(1,info);
    }
    void touch(long down,int action,int x,int y){
        MotionEvent e=MotionEvent.obtain(down,SystemClock.uptimeMillis(),action,x,y,0);
        e.setSource(InputDevice.SOURCE_TOUCHSCREEN);sendPointerSync(e);e.recycle();
    }
    void tap(String name){
        Bundle mark=new Bundle();mark.putString("tap",name);sendStatus(1,mark);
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
        if(String.valueOf(node.getContentDescription()).startsWith(name+", ")||name.contentEquals(String.valueOf(node.getText()))||name.contentEquals(String.valueOf(node.getContentDescription()))){
            Rect r=new Rect();node.getBoundsInScreen(r);return r;
        }
        for(int n=0;n<node.getChildCount();n++){
            Rect r=locate(node.getChild(n),name);if(r!=null)return r;
        }
        return null;
    }
}
