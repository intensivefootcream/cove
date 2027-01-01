package io.github.intensivefootcream.cove;

/** Monotonic time, shared by the playback service, notification and visible scene. */
final class Session {
    static final long MINUTE=60000L;
    int work,shortBreak,rounds,phase;
    long span,anchor,held;
    boolean paused,sleep;
    void start(int work,int rest,int rounds,long now){
        sleep=false;this.work=work;shortBreak=rest;this.rounds=rest==0?1:rounds;phase=0;
        paused=false;anchor=now;held=0;span=length();
    }
    boolean cycles(){return shortBreak>0;}
    boolean onBreak(){return (phase&1)!=0;}
    boolean last(){return phase==(cycles()?rounds*2-1:0);}
    int round(){return phase/2+1;}
    long length(){
        if(!onBreak())return work*MINUTE;
        return MINUTE*(last()&&isPomodoro()?15:shortBreak);
    }
    boolean isPomodoro(){return work==25&&shortBreak==5&&rounds==4;}
    String label(){
        if(sleep)return "SLEEP";
        if(!cycles())return work==0?"OPEN FOCUS":"IN FOCUS";
        return (onBreak()?last()&&isPomodoro()?"LONG BREAK":"BREAK":"FOCUS")+"  ·  "+round()+" / "+rounds;
    }
    long elapsed(long now){return paused?held:Math.max(0,now-anchor);}
    long left(long now){return span==0?0:Math.max(0,span-elapsed(now));}
    float progress(long now){return span==0?0:Math.min(1,elapsed(now)/(float)span);}
    void pause(long now){held=elapsed(now);paused=true;}
    void resume(long now){if(paused){anchor=now-held;paused=false;}}
    void extend(){if(span>0)span+=5*MINUTE;}
    boolean next(long now){
        if(last())return false;
        phase++;anchor=now;held=0;span=length();return true;
    }
    boolean advance(long now){
        if(paused)return true;
        while(span>0&&left(now)==0)if(!next(anchor+span))return false;
        return true;
    }
}
