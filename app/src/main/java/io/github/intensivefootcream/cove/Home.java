package io.github.intensivefootcream.cove;

import android.app.*;
import android.content.*;
import android.content.pm.PackageManager;
import android.content.res.*;
import android.database.Cursor;
import android.graphics.*;
import android.graphics.drawable.*;
import android.net.Uri;
import android.os.*;
import android.provider.OpenableColumns;
import android.text.*;
import android.view.*;
import android.widget.*;
import java.util.*;
import java.util.concurrent.*;
import static android.view.ViewGroup.LayoutParams.*;

public final class Home extends Activity {
    SharedPreferences prefs;
    Mix m;
    Nature library;
    Updates updates;
    final ExecutorService pool=Executors.newSingleThreadExecutor();
    final Handler timer=new Handler(Looper.getMainLooper());
    int bg,card,fg,sub,accent,line,peach,lilac;
    static final int CREAM=0xfffff5e8,MINT=0xffa6ecd7,INK=0xff112632;
    boolean quiet,wide;
    FrameLayout root;
    TextView time,status,extend,stop;
    Glyph play;
    ScrollView scroll;
    final String[] looks={"Dusk","AMOLED black","Daylight","Use device theme"};
    public void onCreate(Bundle b){
        super.onCreate(b);
        prefs=Mix.prefs(this);m=Mix.load(this);updates=new Updates(this);
        quiet=b!=null&&b.getBoolean("quiet");
        if(Build.VERSION.SDK_INT>=30)getWindow().setDecorFitsSystemWindows(false);
        root=new FrameLayout(this);
        root.setOnApplyWindowInsetsListener((v,i)->{
            if(Build.VERSION.SDK_INT>=30){
                Insets s=i.getInsets(WindowInsets.Type.systemBars()|WindowInsets.Type.displayCutout());
                v.setPadding(s.left,s.top,s.right,s.bottom);
            }else v.setPadding(i.getSystemWindowInsetLeft(),i.getSystemWindowInsetTop(),i.getSystemWindowInsetRight(),i.getSystemWindowInsetBottom());
            return i;
        });
        setContentView(root);redraw();
    }
    protected void onSaveInstanceState(Bundle b){super.onSaveInstanceState(b);b.putBoolean("quiet",quiet);}
    protected void onResume(){super.onResume();Mix saved=Mix.load(this);if(!saved.toString().equals(m.toString())){m=saved;redraw();}pulse.run();updates.onOpen();}
    protected void onPause(){timer.removeCallbacks(pulse);timer.removeCallbacks(stopSilent);stopSilent.run();super.onPause();}
    protected void onDestroy(){if(library!=null)library.dialog.dismiss();pool.shutdownNow();super.onDestroy();}
    public void onBackPressed(){if(quiet){quiet=false;redraw();}else super.onBackPressed();}
    public boolean dispatchKeyEvent(KeyEvent e){
        if(e.getKeyCode()==KeyEvent.KEYCODE_SPACE&&e.hasNoModifiers()){
            if(e.getAction()==KeyEvent.ACTION_DOWN&&e.getRepeatCount()==0)toggle();
            return true;
        }
        return super.dispatchKeyEvent(e);
    }
    public boolean onKeyDown(int key,KeyEvent e){
        if(key==KeyEvent.KEYCODE_ESCAPE&&quiet){quiet=false;redraw();return true;}
        return super.onKeyDown(key,e);
    }
    void post(Runnable r){runOnUiThread(()->{if(!isFinishing()&&!isDestroyed())r.run();});}
    void open(String url){try{startActivity(new Intent(Intent.ACTION_VIEW,Uri.parse(url)));}catch(Exception e){toast("No browser found");}}
    void toast(String msg){Player.say(this,msg);}
    int dp(int value){return Math.round(value*getResources().getDisplayMetrics().density);}
    int dim(int x){return x>0?dp(x):x;}
    LinearLayout box(boolean row){
        LinearLayout l=new LinearLayout(this);l.setOrientation(row?0:1);
        l.setGravity(row?Gravity.CENTER_VERTICAL:Gravity.START);return l;
    }
    LinearLayout.LayoutParams lp(int w,int h,float weight){return new LinearLayout.LayoutParams(dim(w),dim(h),weight);}
    void add(LinearLayout parent,View child,int w,int h,float weight){parent.addView(child,lp(w,h,weight));}
    void full(LinearLayout p,View v){add(p,v,-1,-2,0);}
    void gap(LinearLayout p,int size){add(p,new Space(this),size,size,0);}
    void pad(View v,int x,int y){v.setPadding(dp(x),dp(y),dp(x),dp(y));}
    GradientDrawable shape(int color,int r){GradientDrawable d=new GradientDrawable();d.setColor(color);d.setCornerRadius(dp(r));return d;}
    void tap(View v,int fill,int radius,Runnable task){
        v.setBackground(new RippleDrawable(ColorStateList.valueOf(0x3379959f),shape(fill,radius),shape(-1,radius)));
        v.setOnClickListener(x->task.run());v.setFocusable(true);v.setMinimumHeight(dp(48));
    }
    TextView label(String t,int size,int color,boolean bold){
        TextView v=new TextView(this);v.setText(t);v.setTextSize(size);v.setTextColor(color);v.setGravity(Gravity.CENTER_VERTICAL);
        v.setTypeface(Typeface.create(bold?"sans-serif-medium":"sans-serif",0));v.setIncludeFontPadding(false);return v;
    }
    TextView button(String t,int ink,int fill,Runnable r){
        TextView v=label(t,15,ink,true);tap(v,fill,32,r);v.setGravity(Gravity.CENTER);pad(v,7,7);return v;
    }
    Glyph icon(String name,String hint,int ink,Runnable action){
        Glyph g=new Glyph(this,name,ink);g.setContentDescription(hint);g.setTooltipText(hint);tap(g,0,26,action);return g;
    }
    void overline(TextView v){v.setLetterSpacing(.15f);}
    void single(TextView v){v.setSingleLine();v.setEllipsize(TextUtils.TruncateAt.END);}
    TextView titleView,summaryView;
    final Runnable stopSilent=()->{if(!m.audible()&&Player.active())Player.send(this,"pause");};
    int tint(int colour){return (colour&0x00ffffff)|0x1c000000;}
    boolean small;
    void redraw(){
        int mode=prefs.getInt("look",0);
        boolean light=mode==2||mode==3&&(getResources().getConfiguration().uiMode&48)==16;
        bg=light?0xfff6f5f0:mode==1?Color.BLACK:0xff0a121b;
        card=light?0xffffffff:mode==1?0xff101214:0xff172431;
        fg=light?0xff102934:0xfff4f6fb;sub=light?0xff516471:0xffadc0d1;accent=light?0xff126457:MINT;
        line=light?0xffd5e0e2:0xff405265;peach=light?0xff99452d:0xffffb493;lilac=light?0xff664699:0xffcbb6ff;
        getWindow().setStatusBarColor(bg);getWindow().setNavigationBarColor(bg);
        getWindow().getDecorView().setSystemUiVisibility(light?8208:0);
        root.setBackgroundColor(bg);root.removeAllViews();
        int width=getResources().getConfiguration().screenWidthDp;
        wide=width>=800&&!quiet;small=width<365;
        int old=scroll==null?0:scroll.getScrollY();
        scroll=new ScrollView(this);scroll.setVerticalScrollBarEnabled(false);scroll.setFillViewport(true);
        root.addView(scroll,new FrameLayout.LayoutParams(Math.min(dp(wide?1176:560),dp(width)),MATCH_PARENT,Gravity.CENTER_HORIZONTAL));
        LinearLayout page=box(false);pad(page,wide?30:small?12:18,wide?20:8);page.setGravity(Gravity.CENTER_VERTICAL);
        scroll.addView(page,new ScrollView.LayoutParams(-1,-2));
        if(old>0&&!quiet)scroll.post(()->scroll.scrollTo(0,old));
        LinearLayout top=box(true);
        ImageView logo=new ImageView(this);logo.setImageResource(R.drawable.cove);add(top,logo,40,40,0);gap(top,10);
        TextView brand=label("Cove",28,fg,true);brand.setLetterSpacing(-.04f);add(top,brand,0,52,1);
        if(wide)add(top,button("Focus view",accent,tint(accent),()->{quiet=true;redraw();}),112,48,0);
        else add(top,icon("focus",quiet?"Show mixer":"Hide mixer and timer",quiet?accent:sub,()->{quiet=!quiet;redraw();}),48,48,0);
        if(!quiet){
            if(wide)gap(top,12);
            add(top,icon("info","Sound guide",sub,this::guide),48,48,0);
            add(top,icon("settings","Settings",sub,this::settings),48,48,0);
        }
        full(page,top);gap(page,wide?22:12);
        LinearLayout body=box(wide);full(page,body);body.setGravity(Gravity.TOP);
        LinearLayout left=box(false);
        if(wide)add(body,left,0,-2,1.08f);else full(body,left);
        hero(left);gap(left,wide?14:10);
        LinearLayout task=box(true);tap(task,card,18,this::task);pad(task,7,wide?9:4);
        add(task,new Glyph(this,"task",accent),44,44,0);
        String note=prefs.getString("task","");
        TextView prompt=label(note.isEmpty()?"What’s your next small step?":note,quiet?20:15,note.isEmpty()?sub:fg,false);
        prompt.setMaxLines(3);prompt.setEllipsize(TextUtils.TruncateAt.END);
        add(task,prompt,0,-2,1);add(task,new Glyph(this,note.isEmpty()?"plus":"arrow",sub),42,44,0);full(left,task);
        if(quiet){gap(left,14);full(left,button("Show mixer",accent,0,()->{quiet=false;redraw();}));sync();return;}
        LinearLayout right=box(false);
        if(wide){gap(body,26);add(body,right,0,-2,1);}else{gap(body,8);full(body,right);}
        LinearLayout head=box(true);
        add(head,label("Mixer",wide?25:22,fg,true),0,52,1);
        add(head,button("Mixes",accent,tint(accent),this::presets),80,48,0);
        gap(head,4);add(head,icon("save","Save this mix",accent,this::save),48,48,0);
        full(right,head);gap(right,wide?14:8);
        layer(right,0,Sound.colors[m.color]+" noise","noise",peach,m.color!=8,this::noise);
        String[] scenes={"nature","water","pine","fire","water","nature"};
        layer(right,1,m.scene==5?"Add nature":m.natureName(),scenes[m.landscape()],accent,m.scene!=5,this::nature);
        layer(right,2,m.alongside?"Other music app":m.uri.isEmpty()?"Add music":m.song,"music",lilac,!m.uri.isEmpty(),this::songs);
        if(wide){
            TextView hint=label("Solo plays one layer. Tap again to hear the mix.",14,sub,false);
            hint.setGravity(Gravity.CENTER);pad(hint,0,7);full(right,hint);
        }
        sync();
    }
    void hero(LinearLayout parent){
        FrameLayout hero=new FrameLayout(this);hero.setBackground(shape(0xff152337,28));hero.setClipToOutline(true);
        int art=m.landscape();int variant=art==1?1:art==2||art==4?2:0;
        hero.addView(new Coast(this,variant),new FrameLayout.LayoutParams(-1,-1));
        LinearLayout inside=box(false);pad(inside,wide?28:small?14:20,wide?27:18);hero.addView(inside,new FrameLayout.LayoutParams(-1,-1));
        status=label("READY",11,MINT,true);overline(status);full(inside,status);gap(inside,6);
        titleView=label(m.title,wide?43:32,CREAM,false);titleView.setTypeface(Typeface.SERIF);single(titleView);
        titleView.setShadowLayer(7,0,2,0x65132042);full(inside,titleView);
        summaryView=label(m.summary(),wide?16:14,CREAM,true);summaryView.setShadowLayer(6,0,1,0xef112239);
        single(summaryView);gap(inside,5);full(inside,summaryView);
        add(inside,new Space(this),1,0,1);
        LinearLayout control=box(true);
        play=icon("play","Play",INK,this::toggle);tap(play,MINT,40,this::toggle);add(control,play,wide?74:60,wide?74:60,0);gap(control,10);
        time=button("",CREAM,0xd0182a3c,this::duration);time.setContentDescription("Set session timer");time.setSingleLine();
        time.setAutoSizeTextTypeUniformWithConfiguration(11,17,1,android.util.TypedValue.COMPLEX_UNIT_SP);add(control,time,wide?121:0,50,wide?0:1);
        extend=button("+5",CREAM,0xd0182a3c,()->{Player.send(this,"extend");sync();});
        extend.setContentDescription("Add five minutes");LinearLayout.LayoutParams more=lp(48,48,0);more.leftMargin=dp(5);control.addView(extend,more);
        stop=button("End",CREAM,0xd0182a3c,()->{Player.send(this,"stop");sync();});LinearLayout.LayoutParams end=lp(52,48,0);end.leftMargin=dp(5);control.addView(stop,end);
        full(inside,control);
        int height=quiet?340:wide?(!m.uri.isEmpty()?440:382):205;
        height+=Math.max(0,Math.round((getResources().getConfiguration().fontScale-1)*110));
        add(parent,hero,-1,height,0);
    }
    void toggle(){Player.send(this,"toggle");sync();}
    final Runnable pulse=new Runnable(){public void run(){sync();timer.postDelayed(this,450);}};
    void sync(){
        boolean playing=Player.active(),paused=!playing&&Player.rest>=0;
        long ms=Player.remaining();
        String state=playing?"IN FOCUS":paused?"PAUSED":"READY";
        if(!status.getText().equals(state))status.setText(state);
        String value=quiet?(playing?"Playing":paused?"Resume":"Play"):
            ms>0?String.format(Locale.ROOT,"%02d:%02d",(ms+999)/60000,(ms+999)/1000%60):
            (ms==0||m.minutes==0?"No timer":m.minutes+" min")+"  ⌄";
        if(!time.getText().equals(value)){time.setText(value);time.setContentDescription(quiet?value:"Session timer, "+value);}
        time.setOnClickListener(v->{if(quiet)toggle();else duration();});
        extend.setVisibility(!quiet&&playing&&ms>0?View.VISIBLE:View.GONE);
        stop.setVisibility(playing||paused?View.VISIBLE:View.GONE);
        String kind=playing?"pause":"play";
        if(!play.kind.equals(kind)){play.kind=kind;play.invalidate();}
        play.setContentDescription(playing?"Pause":paused?"Resume":"Play");
        play.setTooltipText(play.getContentDescription());
    }
    final Runnable[] refresh=new Runnable[3];
    void layer(LinearLayout parent,int id,String name,String symbol,int color,boolean on,Runnable action){
        LinearLayout pane=box(false);pane.setBackground(shape(card,22));pad(pane,small?8:12,wide?12:6);
        LinearLayout row=box(true);
        LinearLayout choose=box(true);tap(choose,0,14,action);
        Glyph art=new Glyph(this,symbol,color);art.setBackground(shape(tint(color),14));
        add(choose,art,40,40,0);gap(choose,small?7:11);
        TextView t=label(name,wide?18:16,fg,true);single(t);
        if(on){
            // Keep the chevron next to the name while letting long song titles shrink.
            LinearLayout text=box(true);text.setGravity(Gravity.START|Gravity.CENTER_VERTICAL);
            if(id==1){
                LinearLayout caption=box(false);
                full(caption,t);gap(caption,2);
                TextView hint=label(m.recording()==null?"Nature library":"Field recording",12,accent,false);
                single(hint);full(caption,hint);
                add(text,caption,0,-2,1);
            }else add(text,t,0,48,1);
            add(text,new Glyph(this,"down",sub),32,36,0);
            if(id!=1)t.setMaxWidth(dp(wide?188:132));
            if(id==1)add(choose,text,0,48,1);
            else add(choose,text,-2,-2,0);
        }else{
            LinearLayout titles=box(false);full(titles,t);
            if(id==2&&wide){gap(titles,3);full(titles,label(m.alongside?"Control playback in your music app":"Choose a file or play alongside another app",13,sub,false));}
            add(choose,titles,0,-2,1);add(choose,new Glyph(this,m.alongside?"arrow":"plus",color),42,44,0);
        }
        add(row,choose,0,on?48:wide?54:48,1);
        full(pane,row);
        refresh[id]=null;
        if(on){
            TextView solo=button(m.solo==id?"Exit":"Solo",m.solo==id?card:color,m.solo==id?color:tint(color),()->{m.isolate(id);apply(false);});
            solo.setTextSize(14);solo.setContentDescription(m.solo==id?"Exit solo":"Solo "+name);
            add(row,solo,small?52:62,48,0);
            LinearLayout controls=box(true);
            Glyph speaker=icon("sound","Mute "+name,color,()->{m.toggleMute(id);custom();apply(false);});
            add(controls,speaker,48,48,0);
            Level slider=new Level(this,id,color,line,fg);
            slider.setContentDescription(name+" level");slider.setProgress(m.shown(id));add(controls,slider,0,48,1);
            TextView pct=label("",14,color,true);pct.setGravity(Gravity.CENTER_VERTICAL|Gravity.END);
            add(controls,pct,58,48,0);gap(controls,4);
            refresh[id]=()->{
                boolean silent=m.output(id)==0;
                pct.setText(silent?m.level(id)==0?"Muted":"Off":m.shown(id)+"%");
                pct.setTextColor(silent?sub:color);
                speaker.kind=silent?"mute":"sound";speaker.ink=silent?sub:color;speaker.invalidate();
                speaker.setContentDescription((silent?"Unmute ":"Mute ")+name);speaker.setTooltipText(speaker.getContentDescription());
                slider.silent=silent;slider.invalidate();
            };
            refresh[id].run();
            slider.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener(){
                int start=-1;
                public void onProgressChanged(SeekBar s,int val,boolean user){
                    if(!user)return;
                    int old=m.solo;
                    m.setLevel(id,val);
                    if(val==0&&start>0)m.remember(id,start);
                    custom();Player.adjust(m);m.save(Home.this);
                    titleView.setText(m.title);summaryView.setText(m.summary());
                    for(Runnable r:refresh)if(r!=null)r.run();
                    timer.removeCallbacks(stopSilent);
                    if(start<0&&!m.audible())timer.postDelayed(stopSilent,300);
                    if(old!=m.solo&&start<0)redraw();
                }
                int previous;
                public void onStartTrackingTouch(SeekBar s){start=m.shown(id);previous=m.solo;}
                public void onStopTrackingTouch(SeekBar s){
                    start=-1;stopSilent.run();
                    if(previous!=m.solo)redraw();
                }
            });
            if(wide)gap(pane,6);full(pane,controls);
        }
        full(parent,pane);gap(parent,wide?12:9);
    }
    AlertDialog.Builder dialog(String title){return new AlertDialog.Builder(this,bg==0xfff6f5f0?android.R.style.Theme_Material_Light_Dialog_Alert:android.R.style.Theme_Material_Dialog_Alert).setTitle(title);}
    interface Choice{void pick(int i);}
    void list(String title,String[] names,String[] notes,int current,Choice action){
        Dialog d=new Dialog(this,android.R.style.Theme_Material_Dialog_NoActionBar);
        ScrollView sc=new ScrollView(this);LinearLayout l=box(false);pad(l,14,14);sc.addView(l);sc.setBackground(shape(card,26));
        LinearLayout row=box(true);TextView header=label(title,23,fg,true);pad(header,10,6);add(row,header,0,-2,1);
        add(row,button("Close",accent,0,d::dismiss),-2,-2,0);full(l,row);gap(l,8);
        for(int i=0;i<names.length;i++){
            int n=i;LinearLayout item=box(false);boolean selected=i==current;
            tap(item,selected?0x2844ac93:0,16,()->{d.dismiss();action.pick(n);});pad(item,12,12);
            full(item,label((selected?"✓   ":"")+names[i],17,selected?accent:fg,true));
            if(notes!=null){gap(item,5);TextView detail=label(notes[i],14,sub,false);detail.setLineSpacing(dp(2),1);full(item,detail);}
            full(l,item);
        }
        d.setContentView(sc);d.getWindow().setBackgroundDrawable(new ColorDrawable(0));
        d.show();d.getWindow().setLayout(Math.min(dp(500),getResources().getDisplayMetrics().widthPixels-dp(24)),WRAP_CONTENT);
    }
    void apply(boolean reset){
        stopSilent.run();
        m.save(this);Player.edit(m,reset);redraw();
    }
    void noise(){list("Noise colour",Sound.colors,Sound.notes,m.color,i->{
        m.color=i;if(i==8&&m.solo==0)m.solo=-1;
        custom();apply(false);
        if(i!=8&&m.output(0)==0)toast(Sound.colors[i]+" is muted. Tap its speaker to listen.");
    });}
    void nature(){
        if(library!=null)library.dialog.dismiss();
        library=new Nature(this);library.show();
    }
    void custom(){m.title="My mix";}
    void duration(){
        int[] values={5,15,25,45,60,90,0,-1};int selected=-1;
        for(int i=0;i<values.length;i++)if(m.minutes==values[i])selected=i;
        list(Player.active()?"Restart timer":"Session length",new String[]{"5 min · Just start","15 min","25 min","45 min","60 min","90 min","No timer","Custom duration"},null,selected,i->{
            if(values[i]<0)input("Minutes · 1 to 720","",true,s->{
                try{int v=Integer.parseInt(s);if(v>=1&&v<=720){m.minutes=v;apply(true);return;}}catch(Exception ignored){}
                toast("Enter 1 to 720 minutes");
            });else{m.minutes=values[i];apply(true);}
        });
    }
    interface Answer{void accept(String s);}
    void input(String title,String text,boolean digits,Answer done){
        AlertDialog.Builder d=dialog(title);
        EditText e=new EditText(d.getContext());e.setSingleLine();e.setText(text);e.selectAll();
        e.setFilters(new InputFilter[]{new InputFilter.LengthFilter(digits?3:80)});
        if(digits)e.setInputType(InputType.TYPE_CLASS_NUMBER);
        LinearLayout wrapper=box(false);pad(wrapper,24,10);full(wrapper,e);
        d.setView(wrapper).setPositiveButton("Save",(a,b)->done.accept(e.getText().toString().trim())).setNegativeButton("Cancel",null);
        if(!digits&&!text.isEmpty())d.setNeutralButton("Clear",(a,b)->done.accept(""));
        d.show();
    }
    void task(){input("One small step",prefs.getString("task",""),false,v->{prefs.edit().putString("task",v).apply();redraw();});}
    void save(){
        input("Name this mix","",false,v->{
            if(v.isEmpty())return;
            m.title=v.substring(0,Math.min(v.length(),18));
            String key="saved."+m.title;
            Runnable save=()->{prefs.edit().putString(key,m.toString()).apply();apply(false);toast("Saved to Mixes");};
            if(prefs.contains(key))dialog("Replace "+m.title+"?").setPositiveButton("Replace",(x,y)->save.run()).setNegativeButton("Cancel",(x,y)->m=Mix.load(this)).setOnCancelListener(x->m=Mix.load(this)).show();
            else save.run();
        });
    }
    Mix preset(String title,int color,int scene,int base,int nature,int minutes){
        Mix a=new Mix();a.title=title;a.color=color;a.scene=scene;a.base=base;a.nature=nature;a.minutes=minutes;return a;
    }
    void presets(){
        ArrayList<Mix> items=new ArrayList<>();ArrayList<String> keys=new ArrayList<>();
        for(String key:prefs.getAll().keySet())if(key.startsWith("saved."))keys.add(key);
        Collections.sort(keys);
        for(String k:keys)items.add(new Mix(prefs.getString(k,"{}")));
        items.add(new Mix());items.add(preset("First five",0,2,47,25,5));items.add(preset("Low tide",0,1,44,48,45));
        items.add(preset("By the fire",3,3,28,44,25));items.add(preset("River walk",8,4,0,50,0));
        String[] names=new String[items.size()+(keys.isEmpty()?0:1)],desc=new String[names.length];
        for(int i=0;i<items.size();i++){
            Mix a=items.get(i);names[i]=a.title+(i<keys.size()?"  ·  Saved":"");
            desc[i]=a.summary()+"  ·  "+(a.minutes==0?"No timer":a.minutes+" min");
        }
        if(!keys.isEmpty()){names[items.size()]="Delete a mix";desc[items.size()]="Only your saved mixes can be deleted.";}
        list("Mixes",names,desc,-1,i->{
            if(i==items.size()){
                String[] saved=new String[keys.size()];for(int j=0;j<saved.length;j++)saved[j]=keys.get(j).substring(6);
                list("Delete a mix",saved,null,-1,j->dialog("Delete "+saved[j]+"?").setPositiveButton("Delete",(x,y)->{
                    prefs.edit().remove(keys.get(j)).apply();cleanGrants();}).setNegativeButton("Cancel",null).show());
                return;
            }
            Field clip=items.get(i).recording();
            if(clip!=null&&!clip.ready(this)){
                toast("Download "+clip.name+" first, then reopen this mix.");
                nature();return;
            }
            if(!items.get(i).uri.equals(m.uri))Player.position=0;
            m=items.get(i);apply(true);cleanGrants();
        });
    }
    void songs(){
        list("Music layer",new String[]{"Choose audio file","Play alongside another app","Remove music"},
            new String[]{"Loop a song from your device. Cove controls its level.","Start your music in its own app. Cove won’t request audio focus. Calls and other interruptions may behave differently. The timer only stops Cove.","Keep just the noise and nature layers."},
            m.alongside?1:m.uri.isEmpty()?2:0,i->{
                if(i==0){
                    try{startActivityForResult(new Intent(Intent.ACTION_OPEN_DOCUMENT).setType("audio/*").addCategory(Intent.CATEGORY_OPENABLE)
                        .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION|Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION),42);}
                    catch(Exception e){toast("No audio picker found");}
                }else{if(m.solo==2)m.solo=-1;m.alongside=i==1;m.uri=m.song="";Player.position=0;apply(false);cleanGrants();}
            });
    }
    void cleanGrants(){
        HashSet<String> keep=new HashSet<>();keep.add(m.uri);
        for(String key:prefs.getAll().keySet())if(key.startsWith("saved."))keep.add(new Mix(prefs.getString(key,"{}")).uri);
        for(UriPermission p:getContentResolver().getPersistedUriPermissions())if(!keep.contains(p.getUri().toString()))
            try{getContentResolver().releasePersistableUriPermission(p.getUri(),Intent.FLAG_GRANT_READ_URI_PERMISSION);}catch(Exception ignored){}
    }
    protected void onActivityResult(int request,int result,Intent data){
        super.onActivityResult(request,result,data);
        if(request==43&&result==RESULT_OK&&data!=null&&data.getData()!=null){
            nature();library.fetch(-1,data.getData());return;
        }
        if(request!=42||result!=RESULT_OK||data==null||data.getData()==null)return;
        Uri uri=data.getData();String name="Your music";
        try{getContentResolver().takePersistableUriPermission(uri,Intent.FLAG_GRANT_READ_URI_PERMISSION);}
        catch(Exception e){toast("Select this file again after restarting your device");}
        try(Cursor c=getContentResolver().query(uri,new String[]{OpenableColumns.DISPLAY_NAME},null,null,null)){
            if(c!=null&&c.moveToFirst()&&!c.isNull(0))name=c.getString(0);
        }catch(Exception ignored){}
        Player.position=0;m.uri=uri.toString();m.song=name;m.alongside=false;apply(false);cleanGrants();
    }
    void guide(){
        list("Sound guide",new String[]{"Try five minutes","Explore noise colours","Try nature","Less on screen","Focus and ADHD","Listening comfort"},
            new String[]{"Start Rainy desk and write one small action. Try five minutes. Tap a speaker to mute or restore a layer. Solo isolates a sound. Exit restores the mix. Changing colour keeps a muted layer silent.",
            "Compare nine textures, from deep brown to silence. Select one to use it.","Choose a field recording or a generated sound. Tap a download size to save that sound for offline use. Your music layer stays free.",
            "Use Focus view or the corners icon at the top to hide settings, sliders and countdown. Space toggles playback in DeX.",
            "A review found small task benefits from white or pink noise in some young people with ADHD. No brown noise studies qualified. Use what works for you. Tap for the research.",
            "Start with low device volume and take breaks. Slider percentages show mix levels, not sound pressure at your ears. Tap for WHO guidance."},-1,i->{
            if(i==0){m.minutes=5;apply(true);}else if(i==1)noise();else if(i==2)nature();else if(i==3){quiet=true;redraw();}
            else open(i==4?"https://pubmed.ncbi.nlm.nih.gov/38428577/":"https://cdn.who.int/media/docs/default-source/ncds/tips-for-safe-listening.pdf");
        });
    }
    void settings(){
        PackageManager pm=getPackageManager();ComponentName toggle=new ComponentName(this,Toggle.class);
        boolean enabled=pm.getComponentEnabledSetting(toggle)==PackageManager.COMPONENT_ENABLED_STATE_ENABLED;
        list("Settings",new String[]{"Appearance","Add Quick Settings tile","Aster shortcut","Automatic updates","Check now","About Cove"},
            new String[]{looks[prefs.getInt("look",0)],"Play or pause from your quick panel.",enabled?"On  ·  Cove Toggle":"Off  ·  Add a separate launcher action.",
            updates.modes[updates.mode()],"Version "+updates.current+"  ·  Check GitHub for a signed update.","Privacy, controls and source code"},-1,i->{
            switch(i){
                case 0:list("Appearance",looks,null,prefs.getInt("look",0),j->{prefs.edit().putInt("look",j).apply();redraw();});break;
                case 1:tile();break;
                case 2:dialog("Cove Toggle").setMessage("This adds a second icon to your launcher. Reopen Aster, search for Cove Toggle and long-press the result. Choose Set alias and enter focus. Then type focus and press Enter to play or pause.")
                    .setPositiveButton(enabled?"Disable":"Enable",(x,y)->{pm.setComponentEnabledSetting(toggle,enabled?2:1,PackageManager.DONT_KILL_APP);toast(enabled?"Shortcut removed":"Reopen Aster and search for Cove Toggle");})
                    .setNegativeButton("Close",null).show();break;
                case 3:updates.choose();break;
                case 4:updates.check(true);break;
                case 5:dialog("Cove "+updates.current).setMessage("Mixes and your next step stay on this device. No account or tracking. Cove reads only the audio files you select. Optional update checks and recording downloads contact GitHub. Import a Cove ZIP for offline setup.\n\nSpace plays or pauses. Esc leaves focus view. Pause keeps your place while Cove stays in memory. End resets the session.")
                    .setPositiveButton("Close",null).setNeutralButton("Source",(a,b)->open("https://github.com/intensivefootcream/cove")).show();
            }
        });
    }
    void tile(){
        String hint="Edit your Quick Settings panel and drag Cove into it.";
        if(Build.VERSION.SDK_INT>=33)try{
            getSystemService(StatusBarManager.class).requestAddTileService(new ComponentName(this,Panel.class),"Cove",
                Icon.createWithResource(this,R.drawable.wave),getMainExecutor(),r->toast(r==2?"Cove added":r==1?"Already added":hint));return;
        }catch(Exception ignored){}
        toast(hint);
    }
}
