package io.github.intensivefootcream.cove;

import android.app.Dialog;
import android.content.Intent;
import android.graphics.drawable.ColorDrawable;
import android.net.Uri;
import android.view.*;
import android.widget.*;
import java.io.*;

/** Single-purpose picker. Browsing and downloading alone never start playback. */
final class Nature {
    final Home h;
    final Dialog dialog;
    final LinearLayout body;
    final ScrollView sc;
    TextView info,recorded,builtin;
    boolean fields=true,manage;
    volatile boolean cancelled;
    boolean loading;
    Nature(Home h){
        this.h=h;dialog=new Dialog(h,android.R.style.Theme_Material_Dialog_NoActionBar);
        LinearLayout all=h.box(false);h.pad(all,14,14);all.setBackground(h.shape(h.card,26));
        LinearLayout bar=h.box(true);
        TextView title=h.label("Nature library",23,h.fg,true);h.pad(title,5,4);
        h.add(bar,title,0,-2,1);
        h.add(bar,h.button("Close",h.accent,0,dialog::dismiss),-2,-2,0);
        h.full(all,bar);h.gap(all,9);
        LinearLayout tabs=h.box(true);
        recorded=h.button("Recordings",h.fg,0,()->select(true));
        builtin=h.button("Generated",h.fg,0,()->select(false));
        h.add(tabs,recorded,0,48,1);h.gap(tabs,8);h.add(tabs,builtin,0,48,1);h.full(all,tabs);
        info=h.label("",14,h.sub,false);h.pad(info,6,12);h.full(all,info);
        sc=new ScrollView(h);sc.setVerticalScrollBarEnabled(false);
        body=h.box(false);sc.addView(body);h.add(all,sc,-1,0,1);
        LinearLayout foot=h.box(true);
        TextView get=h.button("Import ZIP",h.accent,0,this::pickZip);
        TextView manageButton=h.button("Manage",h.accent,0,()->{
            if(loading)return;
            fields=true;manage=!manage;draw();
        });
        h.add(foot,get,0,48,1);h.add(foot,manageButton,0,48,1);
        h.add(foot,h.button("Off",h.sub,0,()->choose(5)),68,48,0);
        h.gap(all,4);h.full(all,foot);
        dialog.setContentView(all);dialog.getWindow().setBackgroundDrawable(new ColorDrawable(0));
        dialog.setOnDismissListener(d->{cancelled=true;if(h.library==this)h.library=null;});
    }
    void show(){
        dialog.show();
        View root=h.root;
        dialog.getWindow().setLayout(Math.min(h.dp(540),root.getWidth()-h.dp(18)),
            Math.min(h.dp(790),root.getHeight()-root.getPaddingTop()-root.getPaddingBottom()-h.dp(20)));
        draw();
    }
    void select(boolean real){
        if(loading)return;
        fields=real;manage=false;draw();
    }
    void tab(TextView t,boolean selected){
        t.setTextColor(selected? h.bg:h.sub);
        h.tap(t,selected?h.accent:h.bg,18,()->select(t==recorded));t.setSelected(selected);
    }
    void draw(){
        tab(recorded,fields);tab(builtin,!fields);
        body.removeAllViews();sc.scrollTo(0,0);
        int count=0,total=0;
        for(Field f:Field.items)if(f.ready(h)){count++;total+=f.size;}
        info.setText(manage?String.format(java.util.Locale.ROOT,"%d offline  ·  %.1f MB on this device",count,total/1e6):
            fields?"Tap a size to download and select. Saved sounds work offline.":"Made on your device. No downloads needed.");
        if(fields){
            for(int i=0;i<Field.items.length;i++){
                Field f=Field.items[i];
                if(!manage||f.ready(h))row(i+6,f.name,f.length()+"  ·  "+f.detail,f);
            }
            if(manage&&count==0){
                TextView empty=h.label("No downloads yet. Tap Recordings to explore.",15,h.sub,false);
                h.pad(empty,12,16);h.full(body,empty);
            }
            h.full(body,h.button("Recording credits  ↗",h.sub,0,()->h.open(Field.CREDITS)));
        }else for(int i=0;i<5;i++)row(i,Sound.places[i],Sound.details[i],null);
    }
    void row(int scene,String name,String detail,Field f){
        int art=f==null?scene:f.art;
        String[] glyph={"nature","water","pine","fire","water"};
        int[] shades={h.lilac,h.accent,h.accent,h.peach,h.lilac};
        int color=shades[art];
        boolean ready=f==null||f.ready(h),selected=h.m.scene==scene;
        LinearLayout line=h.box(true);
        h.tap(line,selected?h.tint(h.accent):h.bg,18,()->{
            if(loading)return;
            if(manage){remove(f,scene);return;}
            if(ready)choose(scene);else fetch(scene,null);
        });
        h.pad(line,10,12);
        Glyph artView=new Glyph(h,glyph[art],color);artView.setBackground(h.shape(h.tint(color),14));
        h.add(line,artView,40,40,0);h.gap(line,10);
        LinearLayout labels=h.box(false);
        h.full(labels,h.label(name,16,selected?h.accent:h.fg,true));h.gap(labels,4);
        h.full(labels,h.label(detail,13,h.sub,false));h.add(line,labels,0,-2,1);
        h.gap(line,5);
        if(f!=null||selected){
            String action=manage?"Remove":!ready?f.mb():selected?"Selected":"Offline";
            TextView btn=h.label(action,12,manage?h.peach:ready?h.accent:h.fg,true);
            btn.setGravity(Gravity.CENTER);btn.setBackground(h.shape(h.tint(manage?h.peach:ready?h.accent:h.sub),12));
            h.pad(btn,6,9);h.add(line,btn,-2,-2,0);
            line.setContentDescription(name+", "+detail+", "+(!ready?"Download ":"")+action);
        }
        h.full(body,line);h.gap(body,7);
    }
    void remove(Field f,int scene){
        if(h.m.scene==scene){h.toast("Choose another nature sound or tap Off first");return;}
        h.dialog("Remove "+f.name+"?").setMessage("Saved mixes using this sound will need to download it again.")
            .setPositiveButton("Remove",(a,b)->{if(!f.file(h).delete())h.toast("Could not remove file");draw();})
            .setNegativeButton("Keep",null).show();
    }
    void choose(int scene){
        if(loading)return;
        dialog.dismiss();h.m.scene=scene;
        if(scene==5&&h.m.solo==1)h.m.solo=-1;
        h.custom();h.apply(false);
        if(scene!=5&&h.m.output(1)==0)h.toast("Nature is muted. Tap its speaker to listen.");
    }
    void pickZip(){
        if(loading)return;
        try{
            h.startActivityForResult(new Intent(Intent.ACTION_OPEN_DOCUMENT).setType("application/zip")
                .addCategory(Intent.CATEGORY_OPENABLE),43);dialog.dismiss();
        }catch(Exception e){h.toast("No file picker found");}
    }
    void fetch(int scene,Uri pack){
        if(loading)return;
        loading=true;
        Field f=Field.from(scene);
        String task=f==null?"Importing recordings":"Downloading "+f.name;
        info.setText(task+"…");
        Field.Progress progress=pct->{
            if(cancelled)throw new InterruptedIOException();
            h.post(()->{if(!cancelled&&loading)info.setText(task+"  ·  "+pct+"%");});
        };
        h.pool.execute(()->{
            try{
                if(f!=null)f.download(h,progress);
                else try(InputStream input=h.getContentResolver().openInputStream(pack)){
                    if(input==null)throw new IOException();
                    Field.unpack(h,input,progress);
                }
                h.post(()->{
                    loading=false;if(cancelled)return;
                    if(f!=null){if(h.hasWindowFocus()||dialog.getWindow().getDecorView().hasWindowFocus())choose(scene);
                        else {draw();info.setText(f.name+" saved. Tap to select.");}}
                    else{draw();info.setText("Import complete. Tap a recording to use it.");}
                });
            }catch(Exception e){
                h.post(()->{
                    loading=false;if(cancelled)return;draw();
                    info.setText(f==null?"Couldn’t finish. Use the original Cove recordings ZIP.":"Download failed. Tap to retry or import the Cove ZIP.");
                });
            }
        });
    }
}
