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
    static long rest=-1;
    static int position;
    static boolean active(){return live!=null&&live.running;}
    static long remaining(){
        return active()?(live.until==0?0:Math.max(1,live.until-SystemClock.elapsedRealtime())):rest;
    }
    static void send(Context c,String action){
        if(active()){live.command(action);return;}
        if("stop".equals(action)){rest=-1;position=0;pausedField=null;return;}
        if(!"toggle".equals(action)&&!"play".equals(action))return;
        if(!Mix.load(c).audible()){say(c,"Turn up a sound or choose a song in Cove");return;}
        try{c.startForegroundService(new Intent(c,Player.class).setAction("play"));}
        catch(RuntimeException e){say(c,"Open Cove to start playback");}
    }
    static void say(Context c,String text){Toast.makeText(c,text,Toast.LENGTH_SHORT).show();}
    static void edit(Mix m,boolean reset){
        if(reset)rest=-1;
        if(reset||m.recording()!=pausedField)pausedField=null;
        if(active()){
            boolean changed=live.mix.alongside!=m.alongside;
            live.setMix(m);
            if(reset)live.setEnd(m.minutes*60000L);
            if(changed&&!live.focus())return;
            live.nature();if(live.running)live.music();live.publish();
        }
    }
    void setMix(Mix m){
        mix=new Mix(m);
        volumes();
    }
    static void adjust(Mix m){
        if(!active())return;
        boolean refresh=!live.mix.title.equals(m.title)||!live.mix.summary().equals(m.summary());
        live.setMix(m);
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
        super.onCreate();live=this;
        getSystemService(NotificationManager.class).createNotificationChannel(new NotificationChannel("audio","Playback",NotificationManager.IMPORTANCE_LOW));
        wake=getSystemService(PowerManager.class).newWakeLock(PowerManager.PARTIAL_WAKE_LOCK,"Cove:Audio");
        session=new MediaSession(this,"Cove");
        session.setCallback(new MediaSession.Callback(){
            public void onPause(){end(true);}
            public void onPlay(){send(Player.this,"play");}
            public void onStop(){end(false);}
            public void onSkipToNext(){command("extend");}
        });
        IntentFilter filter=new IntentFilter(AudioManager.ACTION_AUDIO_BECOMING_NOISY);
        if(Build.VERSION.SDK_INT>=33)registerReceiver(unplug,filter,RECEIVER_EXPORTED);else registerReceiver(unplug,filter);
    }
    public IBinder onBind(Intent intent){return null;}
    void setEnd(long ms){until=ms<=0?0:SystemClock.elapsedRealtime()+ms;}
    public int onStartCommand(Intent intent,int flags,int id){
        String action=intent==null?"stop":intent.getAction();
        if(running){command(action);return START_NOT_STICKY;}
        if(!"play".equals(action)){stopSelf();return START_NOT_STICKY;}
        mix=Mix.load(this);running=true;started=SystemClock.elapsedRealtime();
        setEnd(rest<0?mix.minutes*60000L:rest);rest=-1;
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
        else if("stop".equals(action))end(false);
        else if("extend".equals(action)&&until!=0){until+=300000;publish();}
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
    PendingIntent action(String action){
        return PendingIntent.getService(this,0,new Intent(this,Player.class).setAction(action),PendingIntent.FLAG_IMMUTABLE|PendingIntent.FLAG_UPDATE_CURRENT);
    }
    void publish(){
        if(!running)return;
        long actions=PlaybackState.ACTION_PAUSE|PlaybackState.ACTION_PLAY_PAUSE|PlaybackState.ACTION_STOP;
        session.setMetadata(new MediaMetadata.Builder().putString(MediaMetadata.METADATA_KEY_TITLE,mix.title)
            .putString(MediaMetadata.METADATA_KEY_ARTIST,mix.summary()).build());
        session.setPlaybackState(new PlaybackState.Builder().setState(PlaybackState.STATE_PLAYING,PlaybackState.PLAYBACK_POSITION_UNKNOWN,1).setActions(actions).build());
        session.setActive(true);
        PendingIntent open=PendingIntent.getActivity(this,0,new Intent(this,Home.class),PendingIntent.FLAG_IMMUTABLE);
        session.setSessionActivity(open);
        Notification.Builder b=new Notification.Builder(this,"audio").setContentTitle(mix.title).setContentText(mix.summary())
            .setSmallIcon(R.drawable.wave).setOnlyAlertOnce(true).setContentIntent(open).setOngoing(true)
            .setStyle(new Notification.MediaStyle().setMediaSession(session.getSessionToken()).setShowActionsInCompactView(0,1))
            .addAction(android.R.drawable.ic_media_pause,"Pause",action("pause"))
            .addAction(android.R.drawable.ic_delete,"End",action("stop"));
        if(until>0)b.addAction(android.R.drawable.ic_input_add,"+5 min",action("extend"));
        startForeground(61,b.build());
        Panel.refresh();
    }
    // Field recordings have their own decoder. A song can play at the same time.
    MediaPlayer fieldPlayer;
    Field current;
    boolean fieldReady;
    float fieldGain;
    static Field pausedField;
    static int fieldPosition;
    long fieldStarted;
    void releaseField(){
        fieldReady=false;fieldGain=0;current=null;
        if(fieldPlayer!=null){fieldPlayer.release();fieldPlayer=null;}
    }
    void fieldError(){
        releaseField();
        say(this,"Recording unavailable. Select it in Nature library to download it again.");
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
            fieldPlayer.setVolume(fieldGain,fieldGain);
        }
    }
    void nature(){
        Field f=mix.recording();
        if(current==f)return;
        releaseField();
        if(f==null)return;
        current=f;
        final int seek=pausedField==f?fieldPosition:0;
        pausedField=null;fieldPosition=0;
        try{
            if(!f.ready(this))throw new java.io.IOException();
            MediaPlayer player=new MediaPlayer();fieldPlayer=player;
            player.setAudioAttributes(attrs);
            try(java.io.FileInputStream input=new java.io.FileInputStream(f.file(this))){
                player.setDataSource(input.getFD());
            }
            player.setLooping(true);player.setVolume(0,0);
            player.setOnErrorListener((p,a,b)->{if(p==fieldPlayer)fieldError();return true;});
            player.setOnPreparedListener(p->{
                if(p!=fieldPlayer||!running)return;
                try{
                    if(seek>0)p.seekTo(seek);
                    fieldStarted=SystemClock.elapsedRealtime();fieldReady=true;
                    p.start();volumes();
                }catch(Exception e){fieldError();}
            });
            player.prepareAsync();
        }catch(Exception e){fieldError();}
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
        return Math.max(0,Math.min(1,Math.min((now-started)/850f,until==0?1:(until-now)/12000f)));
    }
    final Runnable tick=new Runnable(){
        public void run(){
            if(!running)return;
            if(until!=0&&SystemClock.elapsedRealtime()>=until){end(false);return;}
            volumes();
            h.postDelayed(this,ready||fieldPlayer!=null?60:250);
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
            short[] wave=new short[1024];double time=0;
            track.play();
            while(running&&generation==token){
                Mix m=mix;float g=gain()*.01f;
                int generated=m.scene<5?m.scene:5;
                float nature=generated==5?0:m.output(1)*g;
                l.levels(m.color,generated,m.output(0)*g,nature,time);
                r.levels(m.color,generated,m.output(0)*g,nature,time);
                for(int i=0;i<wave.length;){
                    float a=l.next(),b=r.next();
                    wave[i++]=Sound.pcm(.79f*a+.31f*b);wave[i++]=Sound.pcm(.79f*b+.31f*a);
                }
                time+=512.0/Sound.RATE;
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
        rest=pause?remaining():-1;position=0;
        if(ready&&pause)try{position=mp.getCurrentPosition();}catch(Exception ignored){}
        pausedField=pause?current:null;fieldPosition=0;
        if(fieldReady&&pause)try{fieldPosition=fieldPlayer.getCurrentPosition();}catch(Exception ignored){}
        releaseField();
        running=false;generation++;
        h.removeCallbacks(tick);releaseSong();loaded="";
        if(wake.isHeld())wake.release();
        if(focus!=null)getSystemService(AudioManager.class).abandonAudioFocusRequest(focus);
        focus=null;session.setActive(false);
        stopForeground(STOP_FOREGROUND_REMOVE);Panel.refresh();stopSelf();
    }
    public void onDestroy(){
        end(false);unregisterReceiver(unplug);session.release();live=null;super.onDestroy();
    }
}
