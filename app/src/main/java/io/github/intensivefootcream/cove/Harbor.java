package io.github.intensivefootcream.cove;

import android.app.*;
import android.appwidget.*;
import android.content.*;
import android.graphics.*;
import android.os.*;
import android.view.View;
import android.widget.RemoteViews;
import java.util.*;

/** Home screen and compatible keyguard hosts use the same local-only controls. */
public class Harbor extends AppWidgetProvider {
    static final int FLAGS=PendingIntent.FLAG_IMMUTABLE|PendingIntent.FLAG_UPDATE_CURRENT;
    static final Handler ui=new Handler(Looper.getMainLooper());
    static Runnable pending;
    static int revision;
    static void refresh(Context c){
        Context app=c.getApplicationContext();
        revision++;
        if(pending!=null)ui.removeCallbacks(pending);
        pending=()->{
            AppWidgetManager manager=AppWidgetManager.getInstance(app);
            if(manager==null)return;
            for(Class<?> type:new Class<?>[]{Harbor.class,Mini.class}){
                int[] ids=manager.getAppWidgetIds(new ComponentName(app,type));
                if(ids.length!=0)update(app,manager,ids,type==Mini.class);
            }
        };
        ui.postDelayed(pending,120);
    }
    public void onUpdate(Context c,AppWidgetManager manager,int[] ids){
        Player.recall(c);
        update(c,manager,ids,this instanceof Mini);
    }
    public void onAppWidgetOptionsChanged(Context c,AppWidgetManager manager,int id,Bundle options){
        onUpdate(c,manager,new int[]{id});
    }
    static void update(Context c,AppWidgetManager manager,int[] ids,boolean mini){
        for(int id:ids){
            Bundle b=manager.getAppWidgetOptions(id);
            int width=b.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH,320);
            int height=b.getInt(AppWidgetManager.OPTION_APPWIDGET_MAX_HEIGHT,145);
            RemoteViews view=make(c,mini||width<238,width,height);
            try{manager.updateAppWidget(id,view);}catch(IllegalArgumentException ex){
                android.util.Log.w("Cove","Widget host rejected this size",ex);
            }
        }
    }
    static PendingIntent button(Context c,String name){
        return PendingIntent.getBroadcast(c,0,new Intent(c,Harbor.class).setAction(name),FLAGS);
    }
    public void onReceive(Context c,Intent i){
        String name=i.getAction();
        Player.recall(c);
        if("cycle".equals(name)){cycle(c);return;}
        if("toggle".equals(name)||"stop".equals(name)||"extend".equals(name)){Player.send(c,name);return;}
        super.onReceive(c,i);
    }
    static void cycle(Context c){
        Mix old=Mix.load(c);SharedPreferences prefs=Mix.prefs(c);
        ArrayList<String> keys=new ArrayList<>();
        for(String key:prefs.getAll().keySet())if(key.startsWith("saved."))keys.add(key);
        Collections.sort(keys);
        ArrayList<Mix> list=new ArrayList<>();
        for(String key:keys){
            Mix a=new Mix(prefs.getString(key,"{}"));
            if((a.recording()==null||a.recording().ready(c))&&(a.output(0)+a.output(1)>0))list.add(a);
        }
        // External controls only change ambience. Never launch another song or reset the clock.
        if(list.size()<2){
            list.add(new Mix());
            Mix study=new Mix();study.title="Rain study";study.color=3;study.base=19;study.nature=58;list.add(study);
        }
        Mix next=list.get(0);
        for(int i=0;i<list.size();i++)if(list.get(i).title.equals(old.title)){next=list.get((i+1)%list.size());break;}
        next.uri=old.uri;next.song=old.song;next.music=old.output(2);next.lastMusic=old.lastMusic;
        next.sleep=old.sleep;next.alongside=old.alongside;next.minutes=old.minutes;next.restMinutes=old.restMinutes;next.rounds=old.rounds;
        next.base=next.output(0);next.nature=next.output(1);next.solo=-1;
        next.save(c);Player.edit(c,next,false);refresh(c);
    }
    static Bitmap cover(Context c,Mix m){
        View card=new Postcard(c,m);
        Bitmap art=Bitmap.createBitmap(320,320,Bitmap.Config.ARGB_8888);
        card.layout(0,0,320,320);card.draw(new Canvas(art));return art;
    }
    static float route(){
        if(!Player.active()&&Player.rest<0)return Player.finished?1:0;
        Session s=Player.clock;long now=SystemClock.elapsedRealtime();
        float f=s.span==0?s.elapsed(now)%3600000/3600000f:s.progress(now);
        return s.onBreak()?1-f:f;
    }
    static Bitmap scene(Context c,Mix m,boolean mini,int width,int height,boolean moving){
        int w=mini?300:640,h=mini?300:Math.max(216,Math.min(390,(int)(w*(float)Math.max(height,110)/Math.max(width,250))));
        Bitmap image=Bitmap.createBitmap(w,h,Bitmap.Config.ARGB_8888);
        Canvas canvas=new Canvas(image);
        if(Mix.prefs(c).getBoolean("blackWidget",false)){canvas.drawColor(Color.BLACK);return image;}
        int art=m.landscape();
        if(mini){
            canvas.drawBitmap(cover(c,m),null,new Rect(0,0,w,h),null);
            canvas.drawColor(0x9e07142a);return image;
        }
        if(art==6){
            Rail.draw(canvas,new Paint(Paint.ANTI_ALIAS_FLAG),new Path(),w,h,0,.49f+route()*.46f,false);
            return image;
        }
        Coast coast=new Coast(c,art==1?1:art==2||art==4?2:0);
        int heightArt=Math.round(h*1.14f);
        coast.layout(0,0,w,heightArt);
        canvas.save();canvas.translate(0,-h*.23f);coast.draw(canvas);canvas.restore();
        Paint paint=new Paint(Paint.ANTI_ALIAS_FLAG);
        paint.setShader(new LinearGradient(0,0,w*.7f,0,0xb3071425,0x00071425,Shader.TileMode.CLAMP));
        canvas.drawPaint(paint);
        paint.setShader(new LinearGradient(0,h*.45f,0,h,0x00071425,0xf2071425,Shader.TileMode.CLAMP));
        canvas.drawPaint(paint);
        if(!moving)boat(canvas,paint,w,h,0);
        return image;
    }
    static void boat(Canvas canvas,Paint paint,int w,int h,float t){
        canvas.save();canvas.translate(w*(.48f+route()*.29f),h*(.565f+.011f*Voyage.sin(t*1.57)));
        float scale=h/210f;canvas.scale(scale,scale);
        Voyage.boat(canvas,paint,new Path(),t,Player.clock.onBreak()&&(Player.active()||Player.rest>=0));canvas.restore();
    }
    // Android advances only the visible host's frames. Playback never posts a notification per frame.
    static RemoteViews drift(Context c,boolean rail){
        RemoteViews v=new RemoteViews(c.getPackageName(),R.layout.drift);
        int[] ids={R.id.frame0,R.id.frame1,R.id.frame2,R.id.frame3,R.id.frame4,R.id.frame5,R.id.frame6,R.id.frame7};
        Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);
        for(int i=0;i<8;i++){
            Bitmap b=Bitmap.createBitmap(256,112,Bitmap.Config.ARGB_8888);
            Canvas canvas=new Canvas(b);float t=i*.5f;
            if(!rail)boat(canvas,p,256,112,t);
            for(int n=0;n<12;n++){
                float light=Voyage.sin(i*Math.PI/4+n*1.8);
                p.setColor(0xfffeeaba);p.setAlpha(96+(int)(90*light));
                float x=108+n*53%139;
                if(rail)canvas.drawCircle(x,5+n*17%42,1.05f+.6f*light,p);
                else {float y=64+n*17%22;p.setStrokeWidth(.8f);canvas.drawLine(x,y,x+4+3*light,y,p);}
            }
            if(rail){
                float x=256*(201+171*(.49f+route()*.46f)+16)/420;
                p.setColor(0x55ffdb90);canvas.drawCircle(x,67,4+2*Voyage.sin(t*1.57),p);
            }
            v.setImageViewBitmap(ids[i],b);
        }
        return v;
    }
    static boolean privateNames(Context c){return Mix.prefs(c).getBoolean("hidden",false);}
    static RemoteViews make(Context c,boolean mini,int width,int height){
        return make(c,mini,width,height,mini?R.layout.shell:R.layout.harbor);
    }
    static RemoteViews make(Context c,boolean mini,int width,int height,int layout){
        Mix m=Mix.load(c);
        boolean active=Player.active(),paused=!active&&Player.rest>=0,session=active||paused;
        String state=paused?"PAUSED":active?Player.clock.label():Player.finished?"COMPLETE":"COVE";
        String title=privateNames(c)?"Cove":m.title;
        RemoteViews v=new RemoteViews(c.getPackageName(),layout);
        boolean moving=active&&!mini&&Mix.prefs(c).getBoolean("motion",true)&&android.animation.ValueAnimator.areAnimatorsEnabled()
            &&!Mix.prefs(c).getBoolean("blackWidget",false);
        if(!mini){
            v.removeAllViews(R.id.tide);
            if(moving)v.addView(R.id.tide,drift(c,m.scene==17));
        }
        v.setImageViewBitmap(R.id.sky,layout==R.layout.strip?Bitmap.createScaledBitmap(cover(c,m),88,88,true):scene(c,m,mini,width,height,moving));
        v.setOnClickPendingIntent(R.id.tile,PendingIntent.getActivity(c,26,new Intent(c,Home.class),FLAGS));
        v.setTextViewText(R.id.stage,layout==R.layout.strip?(paused?"Paused":title):mini&&!session&&!Player.finished?title:state);
        v.setOnClickPendingIntent(R.id.toggle,button(c,"toggle"));
        v.setImageViewResource(R.id.toggle,active?R.drawable.hold:R.drawable.go);
        v.setContentDescription(R.id.toggle,active?"Pause":paused?"Resume":"Play");
        v.setViewVisibility(R.id.clock,active?View.VISIBLE:View.GONE);
        v.setViewVisibility(R.id.still,active?View.GONE:View.VISIBLE);
        long seconds=paused?(Player.clock.span==0?Player.clock.held/1000:(Player.rest+999)/1000):m.minutes*60L;
        v.setTextViewText(R.id.still,!paused&&m.minutes==0?"Open":String.format(Locale.ROOT,"%02d:%02d",seconds/60,seconds%60));
        boolean down=Player.clock.span>0;
        v.setChronometerCountDown(R.id.clock,down);
        v.setChronometer(R.id.clock,active?Player.clock.anchor+Player.clock.span:SystemClock.elapsedRealtime(),null,active);
        if(!mini){
            v.setTextViewText(R.id.caption,title);v.setOnClickPendingIntent(R.id.cycle,button(c,"cycle"));
            v.setOnClickPendingIntent(R.id.finish,button(c,"stop"));v.setOnClickPendingIntent(R.id.extend,button(c,"extend"));
            v.setViewVisibility(R.id.finish,session?View.VISIBLE:View.GONE);
            v.setViewVisibility(R.id.extend,session&&down&&width>=272?View.VISIBLE:View.GONE);
        }
        return v;
    }
}
