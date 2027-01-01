package io.github.intensivefootcream.cove;
import android.app.Dialog;
import android.graphics.drawable.ColorDrawable;
import android.widget.*;
import java.util.*;

final class CollectionView {
    final Home h;
    final Dialog d;
    final LinearLayout body;
    LinearLayout row;
    final ArrayList<Mix> items=new ArrayList<>();
    final ArrayList<String> keys=new ArrayList<>();
    CollectionView(Home h){
        this.h=h;d=new Dialog(h,android.R.style.Theme_Material_Dialog_NoActionBar);body=h.box(false);
        for(String key:h.prefs.getAll().keySet())if(key.startsWith("saved."))keys.add(key);
        Collections.sort(keys);
        for(String key:keys)items.add(new Mix(h.prefs.getString(key,"{}")));
        items.add(new Mix());
        add("First five",0,6,30,55,5,0,1);
        add("Night train",0,17,Mix.RAIL_NOISE,Mix.RAIL_TRAIN,45,0,1);
        items.get(items.size()-1).sleep=true;
        add("Rain study",3,8,19,58,25,5,4);
        add("Low tide",0,10,22,57,45,0,1);
        add("By the fire",1,11,26,48,25,5,4);
        add("River walk",8,9,0,59,0,0,1);
        add("Window seat",4,12,16,56,10,2,3);
        add("Nordic morning",3,13,22,51,50,10,2);
        add("Night shift",0,14,30,32,25,0,1);
        add("Island breeze",1,7,18,54,15,0,1);
        add("Distant skies",8,15,0,42,0,0,1);
        add("Drift below",0,16,17,51,50,10,2);
    }
    void add(String name,int color,int scene,int base,int nature,int work,int rest,int rounds){
        Mix a=new Mix();a.title=name;a.color=color;a.scene=scene;a.base=base;a.nature=nature;
        a.minutes=work;a.restMinutes=rest;a.rounds=rounds;items.add(a);
    }
    void show(){
        LinearLayout wrap=h.box(false);h.pad(wrap,16,14);wrap.setBackground(h.shape(h.card,26));
        LinearLayout bar=h.box(true);h.gap(bar,6);
        h.add(bar,h.label("Mixes",25,h.fg,true),0,-2,1);
        if(!keys.isEmpty())h.add(bar,h.button("Delete",h.sub,0,this::remove),-2,-2,0);
        h.add(bar,h.button("Close",h.accent,0,d::dismiss),-2,-2,0);h.full(wrap,bar);
        ScrollView sc=new ScrollView(h);sc.setVerticalScrollBarEnabled(false);sc.addView(body);h.add(wrap,sc,-1,0,1);
        boolean wide=h.wide&&h.getResources().getConfiguration().fontScale<1.3f;
        boolean second=false;
        for(int i=0;i<items.size();i++){
            if(!keys.isEmpty()&&(i==0||i==keys.size())){
                if(second)h.add(row,new Space(h),0,1,1);
                second=false;
                TextView group=h.label(i==0?"YOURS":"COVE COLLECTION",12,h.sub,true);h.overline(group);h.pad(group,6,10);h.full(body,group);
            }
            if(!second){row=h.box(true);h.gap(body,8);h.full(body,row);}else h.gap(row,10);
            Mix a=items.get(i);boolean saved=i<keys.size();
            LinearLayout item=h.box(true);
            h.tap(item,a.title.equals(h.m.title)?h.tint(h.accent):h.bg,20,()->{d.dismiss();choose(a,saved);});h.pad(item,10,10);
            int size=h.small?62:78;
            h.add(item,new Postcard(h,a),size,size,0);h.gap(item,14);
            LinearLayout text=h.box(false);
            h.full(text,h.label(a.title,18,h.fg,true));h.gap(text,5);
            h.full(text,h.label(a.summary(),13,h.sub,false));h.gap(text,6);
            Field f=a.recording();String note=a.sleep?a.timing()+"  ·  Silent end":a.timing()+(f!=null&&!f.ready(h)?"    ↓  "+f.mb():"    ·  Offline");
            h.full(text,h.label(note,13,h.accent,true));
            item.setContentDescription(a.title+", "+a.summary()+", "+note);
            h.add(item,text,0,-2,1);h.add(row,item,0,-2,1);
            second=wide&&!second;
        }
        if(second)h.add(row,new Space(h),0,1,1);
        d.setContentView(wrap);d.getWindow().setBackgroundDrawable(new ColorDrawable(0));d.show();
        d.getWindow().setLayout(Math.min(h.dp(wide?870:490),h.root.getWidth()-h.dp(18)),
            Math.min(h.dp(825),h.root.getHeight()-h.root.getPaddingTop()-h.root.getPaddingBottom()-h.dp(18)));
    }
    void choose(Mix a,boolean saved){
        Field f=a.recording();
        if(f!=null&&!f.ready(h)){h.download(f,()->choose(a,saved));return;}
        if(!saved){
            a.uri=h.m.uri;a.music=h.m.music;a.song=h.m.song;a.alongside=h.m.alongside;a.lastMusic=h.m.lastMusic;
            if(a.sleep){a.setLevel(2,0);a.alongside=false;}
        }
        if(!a.uri.equals(h.m.uri))Player.position=0;
        h.m=a;h.apply(true);h.cleanGrants();
    }
    void remove(){
        d.dismiss();String[] saved=new String[keys.size()];
        for(int i=0;i<saved.length;i++)saved[i]=keys.get(i).substring(6);
        h.list("Delete a mix",saved,null,-1,j->h.dialog("Delete "+saved[j]+"?").setPositiveButton("Delete",(x,y)->{
            h.prefs.edit().remove(keys.get(j)).apply();h.cleanGrants();h.presets();
        }).setNegativeButton("Cancel",null).show());
    }
}
