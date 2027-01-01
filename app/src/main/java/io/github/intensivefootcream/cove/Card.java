package io.github.intensivefootcream.cove;
import android.app.*;
import android.content.*;
import android.os.Build;
import android.provider.Settings;

/** System media surfaces are separate from this optional, silent, expandable card. */
final class Card {
    static final int ID=62;
    static final String CHANNEL="timer";
    static NotificationManager manager(Context c){return c.getSystemService(NotificationManager.class);}
    static void channel(Context c){
        NotificationChannel n=new NotificationChannel(CHANNEL,"Session card",NotificationManager.IMPORTANCE_LOW);
        n.setSound(null,null);n.setShowBadge(false);n.enableVibration(false);
        manager(c).createNotificationChannel(n);
    }
    static boolean allowed(Context c){
        NotificationChannel n=manager(c).getNotificationChannel(CHANNEL);
        return manager(c).areNotificationsEnabled()&&(n==null||n.getImportance()!=NotificationManager.IMPORTANCE_NONE);
    }
    static boolean enabled(Context c){return Mix.prefs(c).getBoolean("card",true);}
    static void settings(Home h){
        Intent i=new Intent(manager(h).areNotificationsEnabled()?Settings.ACTION_CHANNEL_NOTIFICATION_SETTINGS:Settings.ACTION_APP_NOTIFICATION_SETTINGS);
        i.putExtra(Settings.EXTRA_APP_PACKAGE,h.getPackageName()).putExtra(Settings.EXTRA_CHANNEL_ID,CHANNEL);
        try{h.startActivity(i);}catch(ActivityNotFoundException e){h.toast("Open Android Settings → Notifications → Cove");}
    }
    static void enable(Home h){
        channel(h);
        h.prefs.edit().putBoolean("card",true).apply();
        if(Build.VERSION.SDK_INT>=33&&!manager(h).areNotificationsEnabled()&&
            (!h.prefs.getBoolean("asked",false)||h.shouldShowRequestPermissionRationale(android.Manifest.permission.POST_NOTIFICATIONS))){
            h.prefs.edit().putBoolean("asked",true).apply();
            h.requestPermissions(new String[]{android.Manifest.permission.POST_NOTIFICATIONS},ID);
        }else if(!allowed(h))settings(h);
        else sync(h);
    }
    static void clear(Context c){manager(c).cancel(ID);}
    static void sync(Context c){
        boolean active=Player.active();
        if(!enabled(c)||!allowed(c)||(!active&&Player.rest<0)){clear(c);return;}
        try{
            Notification.Builder b=new Notification.Builder(c,CHANNEL)
                .setContentTitle(Harbor.privateNames(c)?"Cove":Mix.load(c).title)
                .setContentText(active?Player.clock.label():"Paused")
                .setSmallIcon(R.drawable.wave).setOnlyAlertOnce(true).setShowWhen(false)
                .setVisibility(Notification.VISIBILITY_PUBLIC).setOngoing(active)
                .setCategory(Notification.CATEGORY_STATUS)
                .setContentIntent(PendingIntent.getActivity(c,26,new Intent(c,Home.class),Harbor.FLAGS))
                .setStyle(new Notification.DecoratedCustomViewStyle())
                .setCustomContentView(Harbor.make(c,true,300,48,R.layout.strip))
                .setCustomBigContentView(Harbor.make(c,false,305,134,R.layout.shade));
            if(!active)b.setTimeoutAfter(600000);
            manager(c).notify(ID,b.build());
        }catch(RuntimeException e){android.util.Log.w("Cove","Session card unavailable",e);}
    }
}
