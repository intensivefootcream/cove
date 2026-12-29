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
    protected void onResume(){super.onResume();pulse.run();updates.onOpen();}
    protected void onPause(){timer.removeCallbacks(pulse);super.onPause();}
    protected void onDestroy(){pool.shutdownNow();super.onDestroy();}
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
    void redraw(){
        int mode=prefs.getInt("look",0);
        boolean light=mode==2||mode==3&&(getResources().getConfiguration().uiMode&48)==16;
        bg=light?0xfff6f5f0:mode==1?Color.BLACK:0xff0d141e;
        card=light?0xffffffff:mode==1?0xff101214:0xff19232f;
        fg=light?0xff102934:0xfff3f5f6;sub=light?0xff516471:0xffafbfcd;accent=light?0xff16695e:MINT;
        line=light?0xffdae5e5:0xff394651;peach=light?0xff9d4829:0xffffb38c;lilac=light?0xff7151a2:0xffcbb6ff;
        getWindow().setStatusBarColor(bg);getWindow().setNavigationBarColor(bg);
        getWindow().getDecorView().setSystemUiVisibility(light?8208:0);
        root.setBackgroundColor(bg);root.removeAllViews();
        int width=getResources().getConfiguration().screenWidthDp;
        wide=width>=800&&!quiet;
        scroll=new ScrollView(this);scroll.setVerticalScrollBarEnabled(false);scroll.setFillViewport(true);
        root.addView(scroll,new FrameLayout.LayoutParams(Math.min(dp(wide?1110:560),dp(width)),MATCH_PARENT,Gravity.CENTER_HORIZONTAL));
        LinearLayout page=box(false);pad(page,width<365?12:20,10);scroll.addView(page,new ScrollView.LayoutParams(-1,-2));
        LinearLayout top=box(true);
        ImageView logo=new ImageView(this);logo.setImageResource(R.drawable.cove);add(top,logo,36,36,0);gap(top,10);
        TextView brand=label("Cove",27,fg,true);brand.setLetterSpacing(-.04f);add(top,brand,0,52,1);
        if(!quiet)add(top,icon("info","Sound guide",sub,this::guide),48,48,0);
        add(top,icon("focus",quiet?"Show mixer":"Hide mixer and timer",quiet?accent:sub,()->{quiet=!quiet;redraw();}),48,48,0);
        if(!quiet)add(top,icon("settings","Settings",sub,this::settings),48,48,0);
        full(page,top);gap(page,wide?20:12);
        LinearLayout body=box(wide);full(page,body);
        LinearLayout left=box(false);
        if(wide)add(body,left,0,-2,1);else full(body,left);
        hero(left);gap(left,12);
        LinearLayout task=box(true);tap(task,card,19,this::task);pad(task,6,2);
        add(task,new Glyph(this,"task",accent),44,44,0);
        String note=prefs.getString("task","");
        TextView prompt=label(note.isEmpty()?"What’s your next small step?":note,quiet?20:15,note.isEmpty()?sub:fg,false);
        prompt.setMaxLines(3);prompt.setEllipsize(TextUtils.TruncateAt.END);
        add(task,prompt,0,-2,1);add(task,new Glyph(this,note.isEmpty()?"plus":"arrow",sub),42,44,0);full(left,task);
        if(quiet){gap(left,14);full(left,button("Show mixer",accent,0,()->{quiet=false;redraw();}));sync();return;}
        LinearLayout right=box(false);
        if(wide){gap(body,30);add(body,right,0,-2,1);}else{gap(body,6);full(body,right);}
        LinearLayout head=box(true);
        add(head,label("Sound layers",21,fg,true),0,52,1);
        add(head,button("Mixes",accent,0,this::presets),-2,-2,0);
        add(head,icon("save","Save this mix",accent,this::save),48,48,0);
        full(right,head);gap(right,4);
        layer(right,0,Sound.colors[m.color]+" noise","noise",peach,m.base,m.color!=8,this::noise);
        layer(right,1,m.scene==5?"Add nature":Sound.places[m.scene],"nature",accent,m.nature,m.scene!=5,this::nature);
        layer(right,2,m.alongside?"Other music app":m.uri.isEmpty()?"Add music":m.song,"music",lilac,m.music,!m.uri.isEmpty(),this::songs);
        TextView hint=label("Start low. Adjust each layer to taste.",13,sub,false);hint.setGravity(Gravity.CENTER);pad(hint,0,3);full(right,hint);
        sync();
    }
    void hero(LinearLayout parent){
        FrameLayout hero=new FrameLayout(this);hero.setBackground(shape(0xff152337,28));hero.setClipToOutline(true);
        int variant=m.scene==1?1:m.scene==2||m.scene==4?2:0;
        hero.addView(new Coast(this,variant),new FrameLayout.LayoutParams(-1,-1));
        LinearLayout inside=box(false);pad(inside,22,20);hero.addView(inside,new FrameLayout.LayoutParams(-1,-1));
        
        status=label("READY",11,MINT,true);overline(status);full(inside,status);gap(inside,7);
        TextView name=label(m.title,wide?39:33,CREAM,false);name.setTypeface(Typeface.SERIF);single(name);
        name.setShadowLayer(7,0,2,0x65132042);full(inside,name);
        TextView desc=label(m.summary(),14,CREAM,true);desc.setShadowLayer(6,0,1,0xef112239);gap(inside,5);full(inside,desc);
        add(inside,new Space(this),1,0,1);
        LinearLayout control=box(true);
        play=icon("play","Play",INK,this::toggle);tap(play,MINT,40,this::toggle);add(control,play,64,64,0);gap(control,12);
        time=button("",CREAM,0xad122337,this::duration);time.setContentDescription("Set session timer");time.setSingleLine();time.setAutoSizeTextTypeUniformWithConfiguration(11,15,1,android.util.TypedValue.COMPLEX_UNIT_SP);add(control,time,0,48,1);
        extend=button("+5",CREAM,0xad122337,()->{Player.send(this,"extend");sync();});
        extend.setContentDescription("Add five minutes");LinearLayout.LayoutParams more=lp(48,48,0);more.leftMargin=dp(5);control.addView(extend,more);
        stop=button("End",CREAM,0xad122337,()->{Player.send(this,"stop");sync();});LinearLayout.LayoutParams end=lp(52,48,0);end.leftMargin=dp(5);control.addView(stop,end);
        full(inside,control);
        int height=quiet?340:wide?304:224;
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
    void layer(LinearLayout parent,int id,String name,String symbol,int color,int amount,boolean on,Runnable action){
        LinearLayout pane=box(false);pane.setBackground(shape(card,20));pad(pane,10,on?3:7);
        LinearLayout row=box(true);tap(row,0,14,action);
        add(row,new Glyph(this,symbol,color),42,44,0);
        TextView t=label(name,16,fg,true);single(t);add(row,t,0,48,1);
        TextView pct=label(amount+"%",14,color,true);
        if(on)add(row,pct,-2,48,0);
        add(row,new Glyph(this,on?"arrow":"plus",sub),40,42,0);
        full(pane,row);
        if(on){
            SeekBar slider=new SeekBar(this);slider.setContentDescription(name+" level");
            slider.setProgress(amount);slider.setProgressTintList(ColorStateList.valueOf(color));
            slider.setProgressBackgroundTintList(ColorStateList.valueOf(line));slider.setThumbTintList(ColorStateList.valueOf(color));
            slider.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener(){
                public void onProgressChanged(SeekBar s,int val,boolean user){
                    if(!user)return;pct.setText(val+"%");
                    if(id==0)m.base=val;else if(id==1)m.nature=val;else m.music=val;
                    if(Player.active())Player.live.mix=new Mix(m.toString());m.save(Home.this);
                }
                public void onStartTrackingTouch(SeekBar s){}
                public void onStopTrackingTouch(SeekBar s){if(!m.audible()&&Player.active())Player.send(Home.this,"pause");}
            });
            LinearLayout.LayoutParams sl=lp(-1,48,0);sl.topMargin=-dp(9);pane.addView(slider,sl);
        }
        full(parent,pane);gap(parent,8);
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
        if(!m.audible()&&Player.active())Player.send(this,"stop");
        m.save(this);Player.edit(m,reset);redraw();
    }
    void noise(){list("Noise colour",Sound.colors,Sound.notes,m.color,i->{m.color=i;if(m.base==0)m.base=38;custom();apply(false);});}
    void nature(){list("Nature",Sound.places,Sound.details,m.scene,i->{m.scene=i;if(m.nature==0)m.nature=32;custom();apply(false);});}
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
            desc[i]=a.summary()+"  ·  "+(a.minutes==0?"No timer":a.minutes+" min")+(!a.uri.isEmpty()?"  +  Music":"");
        }
        if(!keys.isEmpty()){names[items.size()]="Delete a mix";desc[items.size()]="Only your saved mixes can be deleted.";}
        list("Mixes",names,desc,-1,i->{
            if(i==items.size()){
                String[] saved=new String[keys.size()];for(int j=0;j<saved.length;j++)saved[j]=keys.get(j).substring(6);
                list("Delete a mix",saved,null,-1,j->dialog("Delete "+saved[j]+"?").setPositiveButton("Delete",(x,y)->{
                    prefs.edit().remove(keys.get(j)).apply();cleanGrants();}).setNegativeButton("Cancel",null).show());
                return;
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
                }else{m.alongside=i==1;m.uri=m.song="";Player.position=0;apply(false);cleanGrants();}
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
        if(request!=42||result!=RESULT_OK||data==null||data.getData()==null)return;
        Uri uri=data.getData();String name="Your music";
        try{getContentResolver().takePersistableUriPermission(uri,Intent.FLAG_GRANT_READ_URI_PERMISSION);}
        catch(Exception e){toast("Select this file again after restarting your device");}
        try(Cursor c=getContentResolver().query(uri,new String[]{OpenableColumns.DISPLAY_NAME},null,null,null)){
            if(c!=null&&c.moveToFirst()&&!c.isNull(0))name=c.getString(0);
        }catch(Exception ignored){}
        Player.position=0;m.uri=uri.toString();m.song=name;m.alongside=false;if(m.music==0)m.music=25;apply(false);cleanGrants();
    }
    void guide(){
        list("Sound guide",new String[]{"Try five minutes","Explore noise colours","Try nature","Less on screen","Focus and ADHD","Listening comfort"},
            new String[]{"Start Rainy desk and write one small action. Try five minutes. If a layer distracts you, slide it to zero.",
            "Compare nine textures, from deep brown to silence. Select one to use it.","Five continuously generated soundscapes. Select one to change the nature layer.",
            "Tap the four corners at the top to hide settings, sliders and countdown. Space toggles playback in DeX.",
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
                case 5:dialog("Cove "+updates.current).setMessage("Mixes and your next step stay on this device. No account or tracking. Cove reads only the audio files you select. Optional update checks contact GitHub.\n\nSpace plays or pauses. Esc leaves focus view. Pause keeps your place while Cove stays in memory. End resets the session.")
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
