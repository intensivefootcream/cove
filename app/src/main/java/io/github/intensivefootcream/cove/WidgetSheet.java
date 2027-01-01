package io.github.intensivefootcream.cove;
import android.app.*;
import android.appwidget.AppWidgetManager;
import android.content.ComponentName;
import android.graphics.drawable.ColorDrawable;
import android.view.*;
import android.widget.*;

/** Use the actual RemoteViews as an interactive preview, including their pending intents. */
final class WidgetSheet {
    final Home h;
    final Dialog dialog;
    final LinearLayout body;
    FrameLayout wide,mini;
    int width;
    int revision=-1;
    TextView action,settings;
    WidgetSheet(Home home){
        h=home;dialog=new Dialog(h,android.R.style.Theme_Material_Dialog_NoActionBar);
        ScrollView sc=new ScrollView(h);sc.setBackground(h.shape(h.card,26));
        body=h.box(false);h.pad(body,18,14);sc.addView(body);
        LinearLayout top=h.box(true);
        h.add(top,h.label("Widgets",24,h.fg,true),0,-2,1);
        h.add(top,h.button("Close",h.accent,0,dialog::dismiss),-2,-2,0);h.full(body,top);
        h.gap(body,8);wide=new FrameLayout(h);h.add(body,wide,-1,154,0);
        width=Math.max(254,Math.min(460,h.getResources().getConfiguration().screenWidthDp-62));
        h.gap(body,6);h.full(body,h.button("Add Panorama to Home",h.accent,h.tint(h.accent),()->pin(Harbor.class)));
        h.gap(body,18);LinearLayout row=h.box(true);
        mini=new FrameLayout(h);h.add(row,mini,124,134,0);h.gap(row,16);
        LinearLayout copy=h.box(false);h.full(copy,h.label("Mini",19,h.fg,true));h.gap(copy,4);
        h.full(copy,h.label("Just the clock and playback.",14,h.sub,false));h.gap(copy,8);
        h.full(copy,h.button("Add Mini",h.accent,h.tint(h.accent),()->pin(Mini.class)));
        h.add(row,copy,0,-2,1);h.full(body,row);
        h.gap(body,14);h.full(body,h.label("Notifications & lock screen",17,h.fg,true));h.gap(body,5);
        h.full(body,h.label("Play a mix, then expand Cove in notifications for the moving scene and controls.",14,h.sub,false));
        h.gap(body,6);
        action=h.button("Enable session card",h.accent,h.tint(h.accent),()->{
            if(Card.enabled(h)&&Card.allowed(h)){h.prefs.edit().putBoolean("card",false).apply();Card.clear(h);}
            else Card.enable(h);
        });
        h.full(body,action);h.gap(body,2);
        settings=h.button("Android notification settings",h.accent,0,()->Card.settings(h));h.full(body,settings);
        h.gap(body,4);
        check("Hide mix names on widgets and media controls","hidden");
        check("Use a black widget background","blackWidget");
        h.full(body,h.label("On Galaxy, allow lock screen notifications and choose Cards if available. Turn on Media player in Now Bar for Samsung’s own controls. For a separate widget, try Good Lock → LockStar → App widgets on supported devices.",14,h.sub,false));
        h.gap(body,12);h.full(body,h.label("The arrow cycles saved sound layers without changing your music or timer. Your task always stays in Cove.",14,h.sub,false));

        dialog.setContentView(sc);dialog.getWindow().setBackgroundDrawable(new ColorDrawable(0));
        dialog.setOnDismissListener(d->h.timer.removeCallbacks(refresh));
    }
    void check(String label,String key){
        CheckBox b=new CheckBox(h);b.setText(label);b.setTextColor(h.fg);b.setTextSize(15);
        b.setMinHeight(h.dp(50));b.setChecked(h.prefs.getBoolean(key,false));
        b.setButtonTintList(android.content.res.ColorStateList.valueOf(h.accent));
        b.setOnCheckedChangeListener((v,on)->{
            h.prefs.edit().putBoolean(key,on).apply();
            if(Player.live!=null)Player.live.publish();Harbor.refresh(h);draw();
        });
        h.full(body,b);
    }
    void pin(Class<?> type){
        AppWidgetManager manager=h.getSystemService(AppWidgetManager.class);
        try{
            if(manager.isRequestPinAppWidgetSupported()&&manager.requestPinAppWidget(new ComponentName(h,type),null,null))return;
        }catch(RuntimeException ignored){}
        h.toast("Long-press Home, then choose Widgets → Cove");
    }
    void draw(){
        revision=Harbor.revision;
        wide.removeAllViews();mini.removeAllViews();
        wide.addView(Harbor.make(h,false,width,154).apply(h,wide));
        mini.addView(Harbor.make(h,true,124,134).apply(h,mini));
    }
    final Runnable refresh=new Runnable(){public void run(){
        if(!dialog.isShowing()||h.isFinishing()||h.isDestroyed())return;
        String label=Card.allowed(h)&&Card.enabled(h)?"Turn off session card":"Enable session card";
        if(!label.equals(action.getText()))action.setText(label);
        if(revision!=Harbor.revision)draw();
        h.timer.postDelayed(this,350);
    }};
    void show(){
        dialog.show();dialog.getWindow().setLayout(Math.min(h.dp(496),h.root.getWidth()-h.dp(24)),-2);
        refresh.run();
    }
}
