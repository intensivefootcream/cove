package io.github.intensivefootcream.cove;

import android.app.*;
import android.content.*;
import android.media.*;
import android.media.session.*;
import android.net.Uri;
import android.os.*;
import android.widget.Toast;
import java.util.Objects;

/** Main thread owns transport and MediaPlayer. The audio writer only reads snapshots. */
public final class Player extends Service {
    static Player live;
    static final Session clock=new Session();
    static boolean finished;
    volatile float phaseLevel=1;
    volatile long fadeMs=12000;
    static long rest=-1;
    static int position;
    static boolean active(){return live!=null&&live.running;}
    static long remaining(){
        return active()?(live.until==0?0:Math.max(1,live.until-SystemClock.elapsedRealtime())):rest;
    }
    static void recall(Context c){
        if(active()||rest>=0)return;
        SharedPreferences p=Mix.prefs(c);
        if(!p.contains("held"))return;
        Mix a=Mix.load(c);
        clock.start(a.minutes,a.restMinutes,a.rounds,SystemClock.elapsedRealtime());
        clock.sleep=a.sleep;clock.held=p.getLong("held",0);
        clock.phase=p.getInt("phase",0);
        clock.span=p.getLong("span",clock.length());clock.paused=true;
        rest=clock.left(0);
        position=p.getInt("songAt",0);fieldPosition=p.getInt("fieldAt",0);
        pausedField=Field.from(p.getInt("heldScene",5));
    }
    static void checkpoint(Context c){
        Mix.prefs(c).edit().putLong("held",clock.held).putInt("phase",clock.phase)
            .putLong("span",clock.span).putInt("songAt",position).putInt("fieldAt",fieldPosition)
            .putInt("heldScene",pausedField==null?5:6+java.util.Arrays.asList(Field.items).indexOf(pausedField)).apply();
    }
    static void forget(Context c){
        Mix.prefs(c).edit().remove("held").remove("phase").remove("span").remove("songAt")
            .remove("fieldAt").remove("heldScene").apply();
    }
    static void send(Context c,String action){
        recall(c);
        if(active()){live.command(action);return;}
        if("stop".equals(action)){
            finished=false;rest=-1;position=0;pausedField=null;forget(c);
            if(live!=null)live.dismiss();
            else {c.getSystemService(NotificationManager.class).cancel(61);Card.clear(c);}
            Panel.refresh();Harbor.refresh(c);return;
        }
        if("extend".equals(action)&&rest>0){
            clock.extend();rest=clock.left(0);checkpoint(c);
            if(live!=null)live.publish();else Harbor.refresh(c);return;
        }
        if(!"toggle".equals(action)&&!"play".equals(action))return;
        if(!Mix.load(c).audible()){say(c,"Turn up a sound or choose a song in Cove");return;}
        try{c.startForegroundService(new Intent(c,Player.class).setAction("play"));}
        catch(RuntimeException e){say(c,"Open Cove to start playback");}
    }
    static void say(Context c,String text){Toast.makeText(c,text,Toast.LENGTH_SHORT).show();}
    static void edit(Context c,Mix m,boolean reset){
        if(reset)forget(c);
        if(reset){rest=-1;finished=false;}
        if(reset||m.recording()!=pausedField)pausedField=null;
        if(active()){
            boolean changed=live.mix.alongside!=m.alongside;
            live.setMix(m);
            if(reset)live.resetClock();
            if(changed&&!live.focus())return;
            live.nature();if(live.running)live.music();live.publish();
        }else{
            if(rest>=0)checkpoint(c);
            if(live!=null){
                if(reset)live.dismiss();
                else if(rest>=0){live.mix=new Mix(m);live.publish();}
            }
            Harbor.refresh(c);
        }
    }
    void setMix(Mix m){
        mix=new Mix(m);
        volumes();
    }
    static void adjust(Context c,Mix m){
        if(!active()){
            if(live!=null&&rest>=0&&!live.mix.summary().equals(m.summary())){
                live.mix=new Mix(m);live.publish();
            }
            Harbor.refresh(c);return;
        }
        boolean refresh=!live.mix.title.equals(m.title)||!live.mix.summary().equals(m.summary());
        live.setMix(m);
        if(live.current==null&&m.output(1)>0)live.nature();
        if(refresh)live.publish();
    }
    final Handler h=new Handler(Looper.getMainLooper());
    final AudioAttributes attrs=new AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_MEDIA).setContentType(AudioAttributes.CONTENT_TYPE_MUSIC).build();
    AudioFocusRequest focus;
    MediaSession session;
    PowerManager.WakeLock wake;
    MediaPlayer mp;
    String loaded="";
    boolean ready;
    volatile Mix mix;
    volatile boolean running;
    volatile long until;
    long started;
    volatile int generation;
    final BroadcastReceiver unplug=new BroadcastReceiver(){
        public void onReceive(Context c,Intent i){if(AudioManager.ACTION_AUDIO_BECOMING_NOISY.equals(i.getAction()))end(true);}
    };
    public void onCreate(){
        super.onCreate();live=this;Card.channel(this);
        getSystemService(NotificationManager.class).createNotificationChannel(new NotificationChannel("audio","Playback",NotificationManager.IMPORTANCE_LOW));
        wake=getSystemService(PowerManager.class).newWakeLock(PowerManager.PARTIAL_WAKE_LOCK,"Cove:Audio");
        session=new MediaSession(this,"Cove");
        session.setCallback(new MediaSession.Callback(){
            public void onPause(){end(true);}
            public void onPlay(){send(Player.this,"play");}
            public void onStop(){send(Player.this,"stop");}
            public void onSkipToNext(){Harbor.cycle(Player.this);}
            public void onCustomAction(String action,Bundle extra){send(Player.this,action);}
        });
        IntentFilter filter=new IntentFilter(AudioManager.ACTION_AUDIO_BECOMING_NOISY);
        if(Build.VERSION.SDK_INT>=33)registerReceiver(unplug,filter,RECEIVER_EXPORTED);else registerReceiver(unplug,filter);
    }
    public IBinder onBind(Intent intent){return null;}
    void resetClock(){
        clock.start(mix.minutes,mix.restMinutes,mix.rounds,SystemClock.elapsedRealtime());
        clock.sleep=mix.sleep;syncClock();
    }
    void syncClock(){
        phaseLevel=clock.onBreak()?.25f:1;
        fadeMs=clock.sleep?Math.min(clock.span/2,120000):clock.cycles()?3000:12000;
        until=clock.span>0?clock.anchor+clock.span:0;
    }
    void phaseChanged(){
        started=SystemClock.elapsedRealtime();syncClock();volumes();publish();say(this,clock.label());
    }
    public int onStartCommand(Intent intent,int flags,int id){
        String action=intent==null?"stop":intent.getAction();
        if(running){command(action);return START_NOT_STICKY;}
        if(!"play".equals(action)){send(this,action);if(rest<0)stopSelf();return START_NOT_STICKY;}
        recall(this);h.removeCallbacks(expire);forget(this);
        mix=Mix.load(this);running=true;started=SystemClock.elapsedRealtime();
        finished=false;
        if(rest<0)resetClock();else{clock.resume(started);syncClock();}
        rest=-1;
        publish();
        if(!focus())return START_NOT_STICKY;
        if(!wake.isHeld())wake.acquire();
        nature();if(running)music();
        if(!running)return START_NOT_STICKY;
        int token=++generation;
        new Thread(()->render(token),"Cove stereo").start();
        h.post(tick);
        return START_NOT_STICKY;
    }
    void command(String action){
        if("pause".equals(action)||"toggle".equals(action))end(true);
        else if("stop".equals(action)){finished=false;end(false);}
        else if("extend".equals(action)&&until!=0){clock.extend();syncClock();publish();}
        else if("next".equals(action)&&clock.next(SystemClock.elapsedRealtime()))phaseChanged();
    }
    boolean focus(){
        AudioManager am=getSystemService(AudioManager.class);
        if(focus!=null){am.abandonAudioFocusRequest(focus);focus=null;}
        if(mix.alongside)return true;
        focus=new AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN).setAudioAttributes(attrs)
            .setOnAudioFocusChangeListener(change->{if(change<0)end(true);},h).build();
        if(am.requestAudioFocus(focus)==AudioManager.AUDIOFOCUS_REQUEST_GRANTED)return true;
        say(this,"Audio is busy. Try again after the interruption.");end(true);return false;
    }
    final Runnable expire=()->{if(!running)dismiss();};
    int artKey=-1;
    android.graphics.Bitmap artwork;
    void publish(){
        if(!running&&rest<0)return;
        String title=Harbor.privateNames(this)?"Cove":mix.title;
        String heading=clock.cycles()||clock.sleep?title+"  ·  "+clock.label():title;
        String detail=Harbor.privateNames(this)?"Focus audio":mix.summary();
        int key=mix.scene*10+mix.color;
        if(artKey!=key){artKey=key;artwork=Harbor.cover(this,mix);}
        long actions=(running?PlaybackState.ACTION_PAUSE:PlaybackState.ACTION_PLAY)|PlaybackState.ACTION_PLAY_PAUSE|
            PlaybackState.ACTION_STOP|PlaybackState.ACTION_SKIP_TO_NEXT;
        MediaMetadata.Builder metadata=new MediaMetadata.Builder().putString(MediaMetadata.METADATA_KEY_TITLE,heading)
            .putString(MediaMetadata.METADATA_KEY_ARTIST,detail).putBitmap(MediaMetadata.METADATA_KEY_ALBUM_ART,artwork);
        if(clock.span>0)metadata.putLong(MediaMetadata.METADATA_KEY_DURATION,clock.span);
        session.setMetadata(metadata.build());
        PlaybackState.Builder state=new PlaybackState.Builder().setState(running?PlaybackState.STATE_PLAYING:PlaybackState.STATE_PAUSED,
            clock.elapsed(SystemClock.elapsedRealtime()),running?1:0).setActions(actions);
        if(clock.span>0)state.addCustomAction("extend","Add five minutes",R.drawable.more);
        state.addCustomAction("stop","End session",R.drawable.end);
        session.setPlaybackState(state.build());session.setActive(true);
        PendingIntent open=PendingIntent.getActivity(this,0,new Intent(this,Home.class),PendingIntent.FLAG_IMMUTABLE);
        session.setSessionActivity(open);
        Notification.Builder b=new Notification.Builder(this,"audio").setContentTitle(heading).setContentText(detail)
            .setSmallIcon(R.drawable.wave).setLargeIcon(artwork).setOnlyAlertOnce(true).setContentIntent(open)
            .setOngoing(running).setVisibility(Notification.VISIBILITY_PUBLIC)
            .setStyle(new Notification.MediaStyle().setMediaSession(session.getSessionToken()).setShowActionsInCompactView(0,1,2))
            .addAction(running?android.R.drawable.ic_media_pause:android.R.drawable.ic_media_play,running?"Pause":"Resume",Harbor.button(this,"toggle"))
            .addAction(android.R.drawable.ic_media_next,"Next mix",Harbor.button(this,"cycle"))
            .addAction(R.drawable.end,"End",Harbor.button(this,"stop"));
        if(clock.span>0)b.addAction(R.drawable.more,"+5 min",Harbor.button(this,"extend"));
        if(running)startForeground(61,b.build());
        else getSystemService(NotificationManager.class).notify(61,b.build());
        Card.sync(this);Panel.refresh();Harbor.refresh(this);
    }
    void dismiss(){
        h.removeCallbacks(expire);session.setActive(false);
        stopForeground(STOP_FOREGROUND_REMOVE);
        getSystemService(NotificationManager.class).cancel(61);Card.clear(this);
        stopSelf();
    }
    long nextWidget;
    // Field recordings have their own decoder. A song can play at the same time.
    MediaPlayer fieldPlayer,standby;
    boolean primed,overlap;
    int window,blendMs,loops;
    float blend;
    static int cross(Context c){return Mix.prefs(c).getInt("cross",6);}
    Field current;
    boolean fieldReady;
    float fieldGain;
    static Field pausedField;
    static int fieldPosition;
    long fieldStarted;
    void releaseField(){
        fieldReady=false;fieldGain=0;current=null;
        if(standby!=null){standby.release();standby=null;}
        blend=0;overlap=primed=false;
        if(fieldPlayer!=null){fieldPlayer.release();fieldPlayer=null;}
    }
    void fieldError(){
        releaseField();
        say(this,"Recording unavailable. Select it in Sound library to download it again.");
        end(true);
    }
    void volumes(){
        float fade=gain();
        if(ready&&loaded.equals(mix.uri)){
            float g=fade*mix.output(2)*.006f;mp.setVolume(g,g);
        }
        if(fieldReady&&current==mix.recording()){
            float rise=Math.min(1,(SystemClock.elapsedRealtime()-fieldStarted)/360f);
            fieldGain=fade*rise*mix.output(1)*.0095f;
            float tail=fieldGain*Cross.tail(blend);
            fieldPlayer.setVolume(tail,tail);
            if(overlap){
                float head=fieldGain*Cross.head(blend);
                standby.setVolume(head,head);
            }
        }
    }
    void nature(){
        Field f=mix.recording();
        if(f!=null&&!f.ready(this)&&mix.output(1)==0)f=null;
        if(current==f)return;
        releaseField();
        if(f==null)return;
        current=f;
        final int seek=pausedField==f?fieldPosition:0;
        pausedField=null;fieldPosition=0;
        window=cross(this)*1000;
        try{
            if(!f.ready(this))throw new java.io.IOException();
            prepareField(f,false,seek);
        }catch(Exception e){fieldError();}
    }
    void prepareField(Field f,boolean next,int seek)throws Exception{
        MediaPlayer player=new MediaPlayer();
        if(next)standby=player;else fieldPlayer=player;
        player.setAudioAttributes(attrs);
        if(f.included()){
            try(android.content.res.AssetFileDescriptor fd=getAssets().openFd(f.filename)){
                player.setDataSource(fd.getFileDescriptor(),fd.getStartOffset(),fd.getLength());
            }
        }else try(java.io.FileInputStream input=new java.io.FileInputStream(f.file(this))){
            player.setDataSource(input.getFD());
        }
        player.setVolume(0,0);
        player.setOnErrorListener((p,a,b)->{if(p==fieldPlayer||p==standby)fieldError();return true;});
        player.setOnCompletionListener(p->{
            if(p==fieldPlayer&&running){
                try{handoff();}catch(Exception e){fieldError();}
            }
        });
        player.setOnPreparedListener(p->{
            if(!running)return;
            if(p==standby){primed=true;return;}
            if(p!=fieldPlayer)return;
            try{
                if(seek>0)p.seekTo(seek,MediaPlayer.SEEK_CLOSEST);
                fieldStarted=SystemClock.elapsedRealtime();fieldReady=true;
                p.start();volumes();prepareField(f,true,0);
            }catch(Exception e){fieldError();}
        });
        player.prepareAsync();
    }
    // Keep an independent decoder cued. Use the actual playhead so that stalls
    // and a resumed session cannot shift the join. Leave 160 ms of end padding.
    void blendField()throws Exception{
        if(!primed||!fieldReady)return;
        int left=fieldPlayer.getDuration()-fieldPlayer.getCurrentPosition()-160;
        if(!overlap&&left<=window){
            blendMs=Math.max(1,left);
            standby.start();overlap=true;
        }
        if(!overlap)return;
        blend=Math.max(blend,Math.min(1,1-left/(float)blendMs));
        if(left<=0)handoff();
    }
    void handoff()throws Exception{
        if(!primed)throw new java.io.IOException();
        if(!overlap)standby.start();
        MediaPlayer old=fieldPlayer;
        fieldPlayer=standby;standby=null;primed=overlap=false;blend=0;loops++;
        old.release();volumes();
        prepareField(current,true,0);
    }
    void releaseSong(){if(mp!=null){mp.release();mp=null;}ready=false;}
    void broken(){
        releaseSong();say(this,"Can’t play this file. Pick another local audio file.");
        if(mix.output(0)+mix.output(1)==0)end(false);
    }
    void music(){
        if(Objects.equals(loaded,mix.uri))return;
        if(!loaded.isEmpty())position=0;
        releaseSong();loaded=mix.uri;
        if(loaded.isEmpty())return;
        try{
            mp=new MediaPlayer();mp.setAudioAttributes(attrs);
            mp.setDataSource(this,Uri.parse(loaded));mp.setLooping(true);
            mp.setVolume(0,0);
            mp.setOnErrorListener((p,a,b)->{if(p==mp)broken();return true;});
            mp.setOnPreparedListener(p->{if(p==mp&&running){
                try{if(position>0)p.seekTo(position);ready=true;p.start();}catch(Exception e){broken();}
            }});
            mp.prepareAsync();
        }catch(Exception e){broken();}
    }
    float gain(){
        long now=SystemClock.elapsedRealtime();
        return phaseLevel*Math.max(0,Math.min(1,Math.min((now-started)/850f,until==0?1:(until-now)/(float)fadeMs)));
    }
    final Runnable tick=new Runnable(){
        public void run(){
            if(!running)return;
            long now=SystemClock.elapsedRealtime();
            if(until!=0&&now>=until){
                int bell=clock.sleep?0:Mix.prefs(Player.this).getInt("bell",1);
                if(!clock.advance(now)){
                    finished=true;end(false);Chime.play(bell);return;
                }
                Chime.play(bell);
                phaseChanged();
            }
            if(now>=nextWidget){if(nextWidget!=0)Card.sync(Player.this);nextWidget=now+30000;Harbor.refresh(Player.this);}
            try{blendField();}catch(Exception e){fieldError();return;}
            volumes();
            h.postDelayed(this,overlap?22:ready||fieldPlayer!=null?95:220);
        }
    };
    void render(int token){
        android.os.Process.setThreadPriority(android.os.Process.THREAD_PRIORITY_AUDIO);
        AudioTrack track=null;
        try{
            int stereo=AudioFormat.CHANNEL_OUT_STEREO,pcm=AudioFormat.ENCODING_PCM_16BIT;
            track=new AudioTrack.Builder().setAudioAttributes(attrs)
                .setAudioFormat(new AudioFormat.Builder().setEncoding(pcm).setSampleRate(Sound.RATE).setChannelMask(stereo).build())
                .setBufferSizeInBytes(Math.max(8192,AudioTrack.getMinBufferSize(Sound.RATE,stereo,pcm))).build();
            Sound l=new Sound(45671231),r=new Sound(3891217);
            short[] wave=new short[1024];
            track.play();
            while(running&&generation==token){
                Mix m=mix;float g=gain()*.01f;
                l.levels(m.color,m.output(0)*g);
                r.levels(m.color,m.output(0)*g);
                for(int i=0;i<wave.length;){
                    float a=l.next(),b=r.next();
                    wave[i++]=Sound.pcm(.79f*a+.31f*b);wave[i++]=Sound.pcm(.79f*b+.31f*a);
                }
                int offset=0;
                while(offset<wave.length&&running&&generation==token){
                    int written=track.write(wave,offset,wave.length-offset);
                    if(written<=0)throw new IllegalStateException();
                    offset+=written;
                }
            }
        }catch(RuntimeException e){
            h.post(()->{if(generation==token&&running){say(this,"Audio output unavailable");end(true);}});
        }finally{if(track!=null){try{track.pause();track.flush();}catch(Exception ignored){}track.release();}}
    }
    void end(boolean pause){
        if(!running)return;
        if(pause)clock.pause(SystemClock.elapsedRealtime());
        rest=pause?remaining():-1;position=0;
        if(ready&&pause)try{position=mp.getCurrentPosition();}catch(Exception ignored){}
        pausedField=pause?current:null;fieldPosition=0;
        if(fieldReady&&pause)try{fieldPosition=(overlap&&blend>=.5f?standby:fieldPlayer).getCurrentPosition();}catch(Exception ignored){}
        releaseField();
        running=false;generation++;
        h.removeCallbacks(tick);releaseSong();loaded="";
        if(wake.isHeld())wake.release();
        if(focus!=null)getSystemService(AudioManager.class).abandonAudioFocusRequest(focus);
        focus=null;Chime.stop();
        if(pause){
            checkpoint(this);
            stopForeground(STOP_FOREGROUND_DETACH);
            publish();h.postDelayed(expire,10*60000L);
        }else{forget(this);dismiss();Panel.refresh();Harbor.refresh(this);}
    }
    public void onDestroy(){
        end(false);h.removeCallbacks(expire);getSystemService(NotificationManager.class).cancel(61);Card.clear(this);
        unregisterReceiver(unplug);session.release();live=null;super.onDestroy();
    }
}
