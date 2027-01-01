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
    Voyage voyage;
    ScrollView scroll;
    final String[] looks={"Dusk","AMOLED black","Daylight","Use device theme"};
    public void onCreate(Bundle b){
        super.onCreate(b);
        Player.recall(this);prefs=Mix.prefs(this);m=Mix.load(this);updates=new Updates(this);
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
    protected void onResume(){super.onResume();Card.channel(this);if(Player.live!=null)Card.sync(this);Mix saved=Mix.load(this);if(!saved.toString().equals(m.toString())){m=saved;redraw();}pulse.run();updates.onOpen();}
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
        v.setTypeface(Typeface.create(bold?"sans-serif-medium":"sans-serif",0));v.setIncludeFontPadding(false);v.setLineSpacing(dp(2),1.04f);return v;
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
    boolean small,compact;
    CharSequence summary(){
        SpannableString result=new SpannableString(m.summary());
        if(m.output(0)>0)result.setSpan(new android.text.style.ForegroundColorSpan(Level.colour(false,m.color)),0,
            Sound.colors[m.color].length()+" noise".length(),Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        return result;
    }
    void redraw(){
        int mode=prefs.getInt("look",0);
        boolean light=mode==2||mode==3&&(getResources().getConfiguration().uiMode&48)==16;
        bg=light?0xfff6f5f0:mode==1?Color.BLACK:0xff0a121b;
        card=light?0xffffffff:mode==1?0xff101214:0xff172431;
        fg=light?0xff102934:0xfff4f6fb;sub=light?0xff516471:0xffadc0d1;accent=light?0xff126457:MINT;
        line=light?0xffd5e0e2:0xff405265;peach=light?0xff99452d:0xffffb493;lilac=light?0xff664699:0xffcbb6ff;
        getWindow().setStatusBarColor(bg);getWindow().setNavigationBarColor(bg);
        if(Build.VERSION.SDK_INT>=30){
            int mask=WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS|WindowInsetsController.APPEARANCE_LIGHT_NAVIGATION_BARS;
            WindowInsetsController bar=getWindow().getInsetsController();
            if(bar!=null)bar.setSystemBarsAppearance(light?mask:0,mask);
        }else getWindow().getDecorView().setSystemUiVisibility(light?8208:0);
        root.setBackgroundColor(bg);root.removeAllViews();
        int width=getResources().getConfiguration().screenWidthDp;
        wide=width>=800&&!quiet;small=width<365;compact=!wide&&!quiet&&getResources().getConfiguration().screenHeightDp<=835;
        int old=scroll==null?0:scroll.getScrollY();
        scroll=new ScrollView(this);scroll.setVerticalScrollBarEnabled(false);scroll.setFillViewport(true);
        root.addView(scroll,new FrameLayout.LayoutParams(MATCH_PARENT,MATCH_PARENT,Gravity.CENTER_HORIZONTAL));
        LinearLayout page=box(false);pad(page,wide?Math.max(28,width/24):small?12:18,wide?20:compact?4:8);page.setGravity(Gravity.CENTER_VERTICAL);
        scroll.addView(page,new ScrollView.LayoutParams(-1,-2));
        if(old>0&&!quiet)scroll.post(()->scroll.scrollTo(0,old));
        LinearLayout top=box(true);
        ImageView logo=new ImageView(this);logo.setImageResource(R.drawable.cove);add(top,logo,40,40,0);gap(top,12);
        TextView brand=label("Cove",28,fg,true);brand.setLetterSpacing(-.04f);add(top,brand,0,52,1);
        if(wide)add(top,button("Focus view",accent,tint(accent),()->{quiet=true;redraw();}),112,48,0);
        else add(top,icon("focus",quiet?"Show mixer":"Hide mixer and timer",quiet?accent:sub,()->{quiet=!quiet;redraw();}),48,48,0);
        if(!quiet){
            if(wide)gap(top,12);
            add(top,icon("info","Sound guide",sub,this::guide),48,48,0);
            add(top,icon("settings","Settings",sub,this::settings),48,48,0);
        }
        full(page,top);gap(page,wide?20:compact?8:14);
        LinearLayout body=box(wide);full(page,body);body.setGravity(Gravity.TOP);
        LinearLayout left=box(false);
        if(wide)add(body,left,0,-2,1.08f);else full(body,left);
        hero(left);gap(left,wide?16:compact?8:12);
        if(m.sleep){
            LinearLayout sleep=box(true);sleep.setBackground(shape(card,18));pad(sleep,10,6);
            add(sleep,new Glyph(this,"moon",lilac),40,42,0);gap(sleep,5);
            add(sleep,label("Two-minute fade at the end. No chime.",14,sub,false),0,-2,1);
            full(left,sleep);
        }else{
        LinearLayout task=box(true);tap(task,card,18,this::task);pad(task,7,wide?9:4);
        add(task,new Glyph(this,"task",accent),44,44,0);
        String note=prefs.getString("task","");
        TextView prompt=label(note.isEmpty()?"What’s your next small step?":note,quiet?20:15,note.isEmpty()?sub:fg,false);
        prompt.setMaxLines(3);prompt.setEllipsize(TextUtils.TruncateAt.END);
        add(task,prompt,0,-2,1);add(task,new Glyph(this,note.isEmpty()?"plus":"arrow",sub),42,44,0);full(left,task);
        }
        if(quiet){gap(left,14);full(left,button("Show mixer",accent,0,()->{quiet=false;redraw();}));sync();return;}
        LinearLayout right=box(false);
        if(wide){gap(body,24);add(body,right,0,-2,1);}else{gap(body,compact?4:10);full(body,right);}
        LinearLayout head=box(true);
        add(head,label("Mixer",wide?25:22,fg,true),0,52,1);
        add(head,button("Mixes",accent,tint(accent),this::presets),80,48,0);
        gap(head,4);add(head,icon("save","Save this mix",accent,this::save),48,48,0);
        full(right,head);gap(right,wide?12:compact?4:8);
        layer(right,0,Sound.colors[m.color]+" noise","noise",Level.colour(light,m.color),m.color!=8,this::noise);
        String[] scenes={"nature","water","pine","fire","water","nature","train"};
        layer(right,1,m.scene==5?"Add recording":m.natureName(),scenes[m.landscape()],accent,m.scene!=5,this::nature);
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
        if(art!=6)hero.addView(new Coast(this,variant),new FrameLayout.LayoutParams(-1,-1));
        voyage=new Voyage(this);hero.addView(voyage,new FrameLayout.LayoutParams(-1,-1));
        LinearLayout inside=box(false);pad(inside,wide?28:small?14:20,wide?27:compact?14:18);hero.addView(inside,new FrameLayout.LayoutParams(-1,-1));
        status=label("READY",11,MINT,true);overline(status);full(inside,status);gap(inside,6);
        titleView=label(m.title,wide?43:32,CREAM,false);titleView.setTypeface(Typeface.SERIF);single(titleView);
        titleView.setShadowLayer(7,0,2,0x65132042);full(inside,titleView);
        summaryView=label(m.summary(),wide?16:14,CREAM,true);summaryView.setShadowLayer(6,0,1,0xef112239);
        summaryView.setText(summary());single(summaryView);gap(inside,6);full(inside,summaryView);
        add(inside,new Space(this),1,0,1);
        LinearLayout control=box(true);
        play=icon("play","Play",INK,this::toggle);tap(play,MINT,40,this::toggle);add(control,play,wide?74:60,wide?74:60,0);gap(control,10);
        time=button("",CREAM,0xd0182a3c,this::duration);time.setFontFeatureSettings("tnum");time.setContentDescription("Set session timer");time.setSingleLine();
        time.setAutoSizeTextTypeUniformWithConfiguration(11,17,1,android.util.TypedValue.COMPLEX_UNIT_SP);add(control,time,wide?121:0,50,wide?0:1);
        extend=button("+5",CREAM,0xd0182a3c,()->{Player.send(this,"extend");sync();});
        extend.setContentDescription("Add five minutes");LinearLayout.LayoutParams more=lp(48,48,0);more.leftMargin=dp(5);control.addView(extend,more);
        stop=button("End",CREAM,0xd0182a3c,()->{Player.send(this,"stop");sync();});LinearLayout.LayoutParams end=lp(52,48,0);end.leftMargin=dp(5);control.addView(stop,end);
        full(inside,control);
        int height=quiet?340:wide?(!m.uri.isEmpty()?440:382):compact?244:260;
        height+=Math.max(0,Math.round((getResources().getConfiguration().fontScale-1)*110));
        add(parent,hero,-1,height,0);
    }
    public void onRequestPermissionsResult(int code,String[] p,int[] result){
        super.onRequestPermissionsResult(code,p,result);
        if(code==Card.ID){
            if(Card.allowed(this)){Card.sync(this);toast(Player.active()?"Expand Cove in notifications":"Press Play to show the session card");}
            else toast("Playback still works. Enable the card in Settings → Widgets.");
        }
    }
    void toggle(){
        Field f=m.recording();
        if(!Player.active()&&m.output(1)>0&&f!=null&&!f.ready(this)){
            download(f,this::toggle);return;
        }
        boolean starting=!Player.active()&&m.audible();
        Player.send(this,"toggle");sync();
        if(starting&&Card.enabled(this)&&!Card.allowed(this)&&!prefs.getBoolean("asked",false)&&Build.VERSION.SDK_INT>=33){
            Card.enable(this);
        }
    }
    int revision;
    final Runnable pulse=new Runnable(){public void run(){
        if(revision!=Harbor.revision){
            revision=Harbor.revision;
            Mix latest=Mix.load(Home.this);
            if(!m.toString().equals(latest.toString())){m=latest;redraw();}
        }
        sync();timer.postDelayed(this,450);
    }};
    void sync(){
        boolean playing=Player.active(),paused=!playing&&Player.rest>=0;
        long ms=Player.remaining();
        Session clock=Player.clock;
        boolean engaged=playing||paused;
        long now=SystemClock.elapsedRealtime();
        String state=engaged?((paused?"PAUSED  ·  ":"")+(quiet&&!m.sleep?"IN SESSION":clock.label())):
            Player.finished?"SESSION COMPLETE":m.sleep?"SLEEP  ·  SILENT END":!quiet&&m.restMinutes>0?m.timing().toUpperCase(Locale.ROOT)+"  ·  "+m.rounds+" ROUNDS":"READY";
        if(!status.getText().equals(state))status.setText(state);
        float route=engaged?clock.span==0?clock.elapsed(now)%3600000/3600000f:clock.progress(now):Player.finished?1:0;
        boolean returning=engaged&&clock.onBreak();
        if(!voyage.motion)route=(float)Math.floor(route*12)/12;
        voyage.update(playing,returning?1-route:route,returning);
        long seconds=ms>0?(ms+999)/1000:clock.elapsed(now)/1000;
        String value=quiet?(playing?"Playing":paused?"Resume":"Play"):
            engaged?String.format(Locale.ROOT,"%02d:%02d",seconds/60,seconds%60):m.timerButton()+"  ⌄";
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
        LinearLayout pane=box(false);pane.setBackground(shape(card,22));pad(pane,small?8:wide?16:12,wide?12:compact?5:9);
        LinearLayout row=box(true);
        LinearLayout choose=box(true);tap(choose,0,14,action);
        Glyph art=new Glyph(this,symbol,color);art.setBackground(shape(tint(color),14));
        add(choose,art,40,40,0);gap(choose,small?7:11);
        TextView t=label(name,wide?18:16,on?color:fg,true);single(t);
        if(on){
            // Keep the chevron next to the name while letting long song titles shrink.
            LinearLayout text=box(true);text.setGravity(Gravity.START|Gravity.CENTER_VERTICAL);
            if(id!=2){
                LinearLayout caption=box(false);
                full(caption,t);gap(caption,3);
                String[] textures={"Deep rumble","Warm wash","Even hiss","Leafy midrange","Soft contour","Bright mist","High shimmer","Gentle patter","Silence"};
                TextView hint=label(id==0?textures[m.color]:m.recording()==null?"Sound library":m.recording().ready(this)?"Field recording":"Tap to download",12,sub,false);
                single(hint);full(caption,hint);
                add(text,caption,0,-2,1);
            }else add(text,t,0,48,1);
            add(text,new Glyph(this,"down",sub),32,36,0);
            add(choose,text,0,-2,1);
        }else{
            LinearLayout titles=box(false);full(titles,t);
            if(id==2&&wide){gap(titles,3);full(titles,label(m.alongside?"Control playback in your music app":"Choose a file or play alongside another app",13,sub,false));}
            add(choose,titles,0,-2,1);add(choose,new Glyph(this,m.alongside?"arrow":"plus",color),42,44,0);
        }
        add(row,choose,0,-2,1);
        full(pane,row);
        refresh[id]=null;
        if(on){
            TextView solo=button(m.solo==id?"Exit":"Solo",m.solo==id?card:color,m.solo==id?color:tint(color),()->{m.isolate(id);apply(false);});
            solo.setTextSize(14);solo.setContentDescription(m.solo==id?"Exit solo":"Solo "+name);
            gap(row,4);add(row,solo,small?54:64,48,0);
            LinearLayout controls=box(true);
            Glyph speaker=icon("sound","Mute "+name,color,()->{m.toggleMute(id);custom();apply(false);});
            add(controls,speaker,48,48,0);
            Level slider=new Level(this,id,color,line,fg);
            slider.setContentDescription(name+" level");slider.setProgress(m.shown(id));add(controls,slider,0,48,1);
            TextView pct=label("",14,color,true);pct.setFontFeatureSettings("tnum");pct.setGravity(Gravity.CENTER_VERTICAL|Gravity.END);
            add(controls,pct,58,48,0);gap(controls,4);
            refresh[id]=()->{
                boolean silent=m.output(id)==0;
                pct.setText(silent?m.level(id)==0?"Muted":"Off":m.shown(id)+"%");
                pct.setTextColor(silent?sub:color);
                if(Build.VERSION.SDK_INT>=30)slider.setStateDescription(pct.getText());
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
                    custom();m.save(Home.this);Player.adjust(Home.this,m);
                    titleView.setText(m.title);summaryView.setText(summary());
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
            if(!compact)gap(pane,wide?8:4);full(pane,controls);
        }
        full(parent,pane);gap(parent,wide?14:compact?8:12);
    }
    AlertDialog.Builder dialog(String title){return new AlertDialog.Builder(this,bg==0xfff6f5f0?android.R.style.Theme_Material_Light_Dialog_Alert:android.R.style.Theme_Material_Dialog_Alert).setTitle(title);}
    interface Choice{void pick(int i);}
    void list(String title,String[] names,String[] notes,int current,Choice action){
        Dialog d=new Dialog(this,android.R.style.Theme_Material_Dialog_NoActionBar);
        ScrollView sc=new ScrollView(this);LinearLayout l=box(false);pad(l,16,16);sc.addView(l);sc.setBackground(shape(card,26));
        LinearLayout row=box(true);TextView header=label(title,23,fg,true);pad(header,10,6);add(row,header,0,-2,1);
        add(row,button("Close",accent,0,d::dismiss),-2,-2,0);full(l,row);gap(l,10);
        for(int i=0;i<names.length;i++){
            int n=i;LinearLayout item=box(false);boolean selected=i==current;
            tap(item,selected?0x2844ac93:0,16,()->{d.dismiss();action.pick(n);});pad(item,12,12);
            int ink=names==Sound.colors?Level.colour(bg==0xfff6f5f0,i):selected?accent:fg;
            LinearLayout heading=box(true);
            if(names==Sound.colors){
                View dot=new View(this);dot.setBackground(shape(i==2?Color.WHITE:i==8?Color.BLACK:ink,8));
                GradientDrawable circle=(GradientDrawable)dot.getBackground();circle.setStroke(dp(1),ink);
                add(heading,dot,15,15,0);gap(heading,10);
            }
            add(heading,label(names[i],17,ink,true),0,-2,1);
            if(selected)add(heading,label("✓",18,ink,true),-2,-2,0);
            full(item,heading);item.setSelected(selected);
            if(notes!=null){gap(item,6);TextView detail=label(notes[i],14,sub,false);detail.setLineSpacing(dp(3),1.03f);full(item,detail);}
            full(l,item);
        }
        d.setContentView(sc);d.getWindow().setBackgroundDrawable(new ColorDrawable(0));
        d.show();d.getWindow().setLayout(Math.min(dp(500),getResources().getDisplayMetrics().widthPixels-dp(24)),WRAP_CONTENT);
    }
    void apply(boolean reset){
        stopSilent.run();
        m.save(this);Player.edit(this,m,reset);redraw();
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
    void setTimer(int minutes,int rest,int rounds){
        m.sleep=false;m.minutes=minutes;m.restMinutes=rest;m.rounds=rounds;apply(true);
    }
    void duration(){
        boolean skip=Player.active()&&Player.clock.cycles()&&!Player.clock.last();
        ArrayList<String> names=new ArrayList<>(Arrays.asList("Pomodoro","Quick sprints","Deep work","Just start","Countdown","Open focus","Custom intervals","Sleep timer","Timer chime"));
        ArrayList<String> hints=new ArrayList<>(Arrays.asList(
            "25 min focus + 5 min rest, four rounds. The final break lasts 15 min.",
            "10 min focus + 2 min rest, three rounds.",
            "50 min focus + 10 min rest, two rounds.",
            "One 5-minute crossing. Stop or add five more.",
            "15, 25, 45, 60, 90 minutes or your own length.",
            "Count up without a deadline. One crossing per hour.",
            "Choose focus time, break length and rounds. Cove plays more quietly during breaks.","Fade out gently with no end chime.",m.sleep?"Sleep ignores this sound. Set it for focus timers.":"Choose or preview a quiet sound at each change."));
        int current=m.sleep?7:m.restMinutes>0?(m.timing().equals("Pomodoro")?0:m.minutes==10&&m.restMinutes==2&&m.rounds==3?1:
            m.minutes==50&&m.restMinutes==10&&m.rounds==2?2:6):m.minutes==5?3:m.minutes==0?5:4;
        if(skip){names.add(0,Player.clock.onBreak()?"Start next round":"Take a break now");hints.add(0,"Skip the rest of this phase.");current++;}
        list(Player.active()?"Change timer":"Focus timer",names.toArray(new String[0]),hints.toArray(new String[0]),current,n->{
            switch(n-(skip?1:0)){
                case -1:Player.send(this,"next");sync();break;
                case 0:setTimer(25,5,4);break;
                case 1:setTimer(10,2,3);break;
                case 2:setTimer(50,10,2);break;
                case 3:setTimer(5,0,1);break;
                case 4:
                    int[] times={15,25,45,60,90};
                    list("Countdown",new String[]{"15 min","25 min","45 min","60 min","90 min","Custom duration"},null,-1,i->{
                        if(i<times.length)setTimer(times[i],0,1);
                        else input("Minutes · 1 to 720","",true,v->{
                            try{int t=Integer.parseInt(v);if(t>=1&&t<=720){setTimer(t,0,1);return;}}catch(Exception ignored){}
                            toast("Enter 1 to 720 minutes");
                        });
                    });break;
                case 5:setTimer(0,0,1);break;
                case 6:intervals();break;
                case 7:
                    int[] bed={15,30,45,60,90,120};
                    list("Sleep timer",new String[]{"15 minutes","30 minutes","45 minutes","60 minutes","90 minutes","2 hours"},
                        null,m.sleep?Arrays.asList(15,30,45,60,90,120).indexOf(m.minutes):-1,i->{
                            m.sleep=true;m.minutes=bed[i];m.restMinutes=0;m.rounds=1;apply(true);
                            toast("Fades over the last two minutes. No chime.");
                        });break;
                case 8:bells();break;
            }
        });
    }
    void intervals(){
        AlertDialog.Builder d=dialog("Custom intervals");
        LinearLayout form=box(false);pad(form,24,12);
        String[] names={"Focus · minutes","Break · minutes","Rounds"};
        int[] values={m.minutes>0?m.minutes:25,m.restMinutes>0?m.restMinutes:5,m.restMinutes>0?m.rounds:4};
        int[] max={720,120,24};EditText[] fields=new EditText[3];
        for(int i=0;i<3;i++){
            LinearLayout row=box(true);add(row,label(names[i],16,fg,true),0,-2,1);
            EditText field=fields[i]=new EditText(d.getContext());field.setContentDescription(names[i]);
            field.setInputType(InputType.TYPE_CLASS_NUMBER);field.setText(""+values[i]);field.setSelectAllOnFocus(true);
            add(row,field,80,54,0);full(form,row);
        }
        full(form,label("Every round ends with a quieter break. In a 25 / 5 × 4 Pomodoro the last break is 15 min.",14,sub,false));
        AlertDialog a=d.setView(form).setPositiveButton("Use timer",null).setNegativeButton("Cancel",null).show();
        a.getButton(-1).setOnClickListener(v->{
            for(int i=0;i<3;i++){
                try{values[i]=Integer.parseInt(fields[i].getText().toString());}catch(Exception e){values[i]=0;}
                if(values[i]<1||values[i]>max[i]){fields[i].setError("Enter 1 to "+max[i]);fields[i].requestFocus();return;}
            }
            a.dismiss();setTimer(values[0],values[1],values[2]);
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
            Runnable save=()->{prefs.edit().putString(key,m.toString()).apply();apply(false);toast("Saved to Mixes and widget rotation");};
            if(prefs.contains(key))dialog("Replace "+m.title+"?").setPositiveButton("Replace",(x,y)->save.run()).setNegativeButton("Cancel",(x,y)->m=Mix.load(this)).setOnCancelListener(x->m=Mix.load(this)).show();
            else save.run();
        });
    }
    void presets(){new CollectionView(this).show();}
    void download(Field f,Runnable done){
        dialog("Download "+f.name+"?").setMessage(f.mb()+" from GitHub. Then it works offline.")
            .setNegativeButton("Cancel",null).setPositiveButton("Download",(d,w)->{
                AlertDialog progress=dialog(f.name).setMessage("Downloading…").setNegativeButton("Cancel",null).show();
                java.util.concurrent.atomic.AtomicBoolean cancelled=new java.util.concurrent.atomic.AtomicBoolean();
                progress.setOnDismissListener(x->cancelled.set(true));
                pool.execute(()->{
                    try{
                        f.download(this,pct->{
                            if(cancelled.get())throw new java.io.InterruptedIOException();
                            post(()->{if(progress.isShowing())progress.setMessage("Downloading  ·  "+pct+"%");});
                        });
                        post(()->{if(progress.isShowing()){
                            boolean here=progress.getWindow().getDecorView().hasWindowFocus();
                            progress.dismiss();if(here)done.run();else toast(f.name+" saved");
                        }});
                    }catch(Exception e){post(()->{if(progress.isShowing()){progress.dismiss();toast("Download failed. Try Import ZIP in Sound library.");}});}
                });
            }).show();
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
        list("Sound guide",new String[]{"Try five minutes","Explore noise colours","Try field recordings","Less on screen","Focus and ADHD","Listening comfort"},
            new String[]{"Start Rainy desk and write one small action. Try five minutes. Tap a speaker to mute or restore a layer. Solo isolates a sound. Exit restores the mix. Changing colour keeps a muted layer silent.",
            "Compare nine textures, from deep brown to silence. Select one to use it.","Country rain and Sleeper car are included. Tap a download size to save that sound for offline use. Your music layer stays free.",
            "Use Focus view or the corners icon at the top to hide settings, sliders and countdown. Space toggles playback in DeX.",
            "A review found small task benefits from white or pink noise in some young people with ADHD. No brown noise studies qualified. Use what works for you. Tap for the research.",
            "Start with low device volume and take breaks. Slider percentages show mix levels, not sound pressure at your ears. Tap for WHO guidance."},-1,i->{
            if(i==0){setTimer(5,0,1);}else if(i==1)noise();else if(i==2)nature();else if(i==3){quiet=true;redraw();}
            else open(i==4?"https://pubmed.ncbi.nlm.nih.gov/38428577/":"https://cdn.who.int/media/docs/default-source/ncds/tips-for-safe-listening.pdf");
        });
    }
    void bells(){
        list("Timer chime",new String[]{"Off","Whisper","Soft"},
            new String[]{"Finish in silence.","A quiet ceramic tap. Select to preview.","The same short sound, a little louder. Uses media volume."},
            prefs.getInt("bell",1),n->{prefs.edit().putInt("bell",n).apply();Chime.play(n);});
    }
    void settings(){
        PackageManager pm=getPackageManager();ComponentName toggle=new ComponentName(this,Toggle.class);
        boolean enabled=pm.getComponentEnabledSetting(toggle)==PackageManager.COMPONENT_ENABLED_STATE_ENABLED;
        list("Settings",new String[]{"Widgets","Timer chime","Appearance","Add Quick Settings tile","Aster launcher icon","Automatic updates","Check now","About Cove","Gentle motion","Loop crossfade"},
            new String[]{"Notification card, lock screen and Home widgets.",new String[]{"Off","Whisper","Soft"}[prefs.getInt("bell",1)]+"  ·  Preview the sound at the end of each interval.",looks[prefs.getInt("look",0)],"Play or pause from your quick panel.",enabled?"On  ·  Cove Toggle":"Off  ·  Long-press Cove for Play / Pause.",
            updates.modes[updates.mode()],"Version "+updates.current+"  ·  Check GitHub for a signed update.","Privacy, controls and source code",
            (prefs.getBoolean("motion",true)?"On":"Off")+"  ·  Birds, waves and a bobbing boat.",
            Player.cross(this)+" seconds  ·  Blend the end into the beginning."},-1,i->{
            switch(i-2){
                case -2:new WidgetSheet(this).show();break;
                case -1:bells();break;
                case 6:list("Gentle motion",new String[]{"On","Off"},new String[]{"Animate the coast during playback when Android allows motion.","Still scenery. The boat marks progress in steps."},prefs.getBoolean("motion",true)?0:1,n->{prefs.edit().putBoolean("motion",n==0).apply();redraw();Card.sync(this);Harbor.refresh(this);});break;
                case 7:crossfade();break;
                case 0:list("Appearance",looks,null,prefs.getInt("look",0),j->{prefs.edit().putInt("look",j).apply();redraw();});break;
                case 1:tile();break;
                case 2:dialog("Cove Toggle").setMessage("Cove works with one icon. Long-press it for Play / Pause. Only enable the second icon if you want a direct Aster alias. Reopen Aster, search for Cove Toggle and long-press the result. Choose Set alias and enter focus. Then type focus and press Enter to play or pause.")
                    .setPositiveButton(enabled?"Hide icon":"Add icon",(x,y)->{pm.setComponentEnabledSetting(toggle,enabled?2:1,PackageManager.DONT_KILL_APP);toast(enabled?"Shortcut removed":"Reopen Aster and search for Cove Toggle");})
                    .setNegativeButton("Close",null).show();break;
                case 3:updates.choose();break;
                case 4:updates.check(true);break;
                case 5:dialog("Cove "+updates.current).setMessage("Mixes and your next step stay on this device. No account or tracking. Cove reads only the audio files you select. Optional update checks and recording downloads contact GitHub. Import a Cove ZIP for offline setup.\n\nSpace plays or pauses. Esc leaves focus view. Pause saves your place on this device. End resets the session.")
                    .setPositiveButton("Close",null).setNeutralButton("Source",(a,b)->open("https://github.com/intensivefootcream/cove")).show();
            }
        });
    }
    void crossfade(){
        int[] choices={2,6,12};
        list("Loop crossfade",new String[]{"2 seconds","6 seconds","12 seconds"},
            new String[]{"Short blend for distinct sounds like birds.","Balanced overlap for most recordings.","Long blend for wind, rain and waves."},
            Player.cross(this)==2?0:Player.cross(this)==6?1:2,i->{
                prefs.edit().putInt("cross",choices[i]).apply();
                if(Player.active())Player.live.window=choices[i]*1000;
                toast("Next loop  ·  "+choices[i]+" second crossfade");
            });
    }
    public void onWindowFocusChanged(boolean focused){
        super.onWindowFocusChanged(focused);
        if(focused&&Build.VERSION.SDK_INT>=30){
            WindowInsetsController bars=getWindow().getInsetsController();
            int mask=WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS|WindowInsetsController.APPEARANCE_LIGHT_NAVIGATION_BARS;
            if(bars!=null)bars.setSystemBarsAppearance(bg==0xfff6f5f0?mask:0,mask);
        }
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
