package io.github.intensivefootcream.cove;
import android.media.*;
import android.os.*;

/** A single ceramic tap using media volume. No notification or alarm channel. */
final class Chime {
    static AudioTrack player;
    static final int RATE=24000;
    static void stop(){
        if(player!=null){player.release();player=null;}
    }
    static short[] tone(int level){
        short[] pcm=new short[42000];
        for(int i=0;i<pcm.length;i++){
            double t=i/(double)RATE,p=t*2*Math.PI*528;
            double envelope=(1-Math.exp(-t*48))*Math.exp(-t*2.9)*Math.min(1,(pcm.length-i)/4800.);
            double y=Math.sin(p)+.20*Math.sin(2.013*p)*Math.exp(-4*t)+.07*Math.sin(2.75*p)*Math.exp(-7*t);
            pcm[i]=(short)((level==1?990:1890)*envelope*y);
        }
        return pcm;
    }
    static void play(int level){
        stop();if(level==0)return;
        try{
            short[] samples=tone(level);
            AudioTrack track=new AudioTrack.Builder().setAudioAttributes(new AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_MEDIA).setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION).build())
                .setAudioFormat(new AudioFormat.Builder().setSampleRate(RATE).setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                .setChannelMask(AudioFormat.CHANNEL_OUT_MONO).build()).setBufferSizeInBytes(samples.length*2)
                .setTransferMode(AudioTrack.MODE_STATIC).build();
            player=track;track.write(samples,0,samples.length);track.play();
            new Handler(Looper.getMainLooper()).postDelayed(()->{if(player==track)stop();},2100);
        }catch(RuntimeException e){stop();}
    }
}
