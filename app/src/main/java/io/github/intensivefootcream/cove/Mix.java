package io.github.intensivefootcream.cove;

import android.content.*;
import org.json.*;

final class Mix {
    int color=1,scene=8,base=32,nature=53,music=25,minutes=25,restMinutes=0,rounds=1;
    String uri="",song="",title="Rainy desk";
    boolean alongside,sleep;
    int lastBase=44,lastNature=34,lastMusic=25,solo=-1;
    Mix(){}
    Mix(Mix from){
        sleep=from.sleep;restMinutes=from.restMinutes;rounds=from.rounds;
        color=from.color;scene=from.scene;base=from.base;nature=from.nature;
        music=from.music;minutes=from.minutes;uri=from.uri;song=from.song;
        title=from.title;alongside=from.alongside;solo=from.solo;
        lastBase=from.lastBase;lastNature=from.lastNature;lastMusic=from.lastMusic;
    }
    int level(int id){return id==0?base:id==1?nature:music;}
    int restored(int id){return id==0?lastBase:id==1?lastNature:lastMusic;}
    // Auditioning a muted layer must leave its original zero intact when Solo exits.
    int shown(int id){return solo==id&&level(id)==0?restored(id):level(id);}
    int output(int id){
        if(solo>=0&&solo!=id)return 0;
        if(id==0&&color==8||id==1&&scene==5||id==2&&uri.isEmpty())return 0;
        return shown(id);
    }
    void remember(int id,int level){if(id==0)lastBase=level;else if(id==1)lastNature=level;else lastMusic=level;}
    void setLevel(int id,int level){
        if(id==0){if(base>0)lastBase=base;base=level;}
        if(id==1){if(nature>0)lastNature=nature;nature=level;}
        if(id==2){if(music>0)lastMusic=music;music=level;}
        if((solo!=id&&level>0)||(solo==id&&level==0))solo=-1;
    }
    void toggleMute(int id){
        if(solo!=-1&&solo!=id){solo=-1;if(level(id)>0)return;}
        setLevel(id,shown(id)>0?0:restored(id));
    }
    void isolate(int id){
        if(solo==id){solo=-1;return;}
        solo=id;
    }
    Mix(String json){
        try{
            JSONObject o=new JSONObject(json);
            color=o.getInt("c");scene=o.getInt("s");
            if(scene>=0&&scene<5)scene=new int[]{8,10,6,11,9}[scene];
            if(scene<0||scene>=6+Field.items.length)scene=5;base=o.getInt("b");nature=o.getInt("n");
            sleep=o.optBoolean("sleep",false);restMinutes=o.optInt("rest",0);rounds=o.optInt("rounds",1);
            music=o.getInt("m");minutes=o.getInt("t");uri=o.getString("u");song=o.getString("f");
            lastBase=o.optInt("lb",44);lastNature=o.optInt("ln",34);lastMusic=o.optInt("lm",25);
            solo=o.optInt("solo",-1);title=o.getString("title");alongside=o.optBoolean("also");
        }catch(JSONException ignore){}
    }
    public String toString(){
        try{return new JSONObject().put("sleep",sleep).put("c",color).put("s",scene).put("b",base).put("n",nature)
            .put("m",music).put("t",minutes).put("rest",restMinutes).put("rounds",rounds).put("u",uri).put("f",song).put("title",title).put("also",alongside)
            .put("lb",lastBase).put("ln",lastNature).put("lm",lastMusic).put("solo",solo).toString();}
        catch(JSONException e){throw new AssertionError(e);}
    }
    static SharedPreferences prefs(Context c){return c.getSharedPreferences("cove",0);}
    static final int RAIL_NOISE=3, RAIL_TRAIN=70;
    static Mix load(Context c){
        SharedPreferences store=prefs(c);
        Mix a=new Mix(store.getString("mix","{}"));
        if(!store.getBoolean("train16",false)){
            SharedPreferences.Editor change=store.edit().putBoolean("train16",true);
            // Upgrade only the unedited 1.5 preset. Never change a user's named mix or timer.
            if(a.scene==17&&a.color==0&&a.base==14&&a.nature==44&&a.title.equals("Night train")
                    &&a.solo==-1&&a.music==0&&!store.contains("saved.Night train")){
                a.base=RAIL_NOISE;a.nature=RAIL_TRAIN;
                change.putString("mix",a.toString());
            }
            change.remove("asked").remove("card").apply();
            android.app.NotificationManager nm=c.getSystemService(android.app.NotificationManager.class);
            nm.cancel(62);
            if(nm.getNotificationChannel("timer")!=null)nm.deleteNotificationChannel("timer");
        }
        return a;
    }
    void save(Context c){prefs(c).edit().putString("mix",toString()).apply();}
    String timing(){
        if(sleep)return "Sleep · "+minutes+" min";
        if(restMinutes==0)return minutes==0?"Open focus":minutes+" min";
        if(minutes==25&&restMinutes==5&&rounds==4)return "Pomodoro";
        return minutes+" / "+restMinutes+" × "+rounds;
    }
    String timerButton(){return restMinutes==0?timing():minutes+" / "+restMinutes+" min";}
    Field recording(){return Field.from(scene);}
    String natureName(){return recording()!=null?recording().name:"Off";}
    int landscape(){return recording()!=null?recording().art:scene;}
    boolean audible(){return output(0)+output(1)+output(2)>0;}
    String summary(){
        String s=output(0)>0?Sound.colors[color]+" noise":"";
        if(output(1)>0)s+=(s.isEmpty()?"":"  ·  ")+natureName();
        if(output(2)>0)s+=(s.isEmpty()?"":"  ·  ")+"Music";
        if(solo!=-1&&!s.isEmpty())return s+" only";
        return s.isEmpty()?"All layers muted":s;
    }
}
