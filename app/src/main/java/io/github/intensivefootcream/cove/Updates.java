package io.github.intensivefootcream.cove;

import android.app.PendingIntent;
import android.content.*;
import android.content.pm.*;
import android.net.Uri;
import android.os.Build;
import android.provider.Settings;
import java.io.*;
import java.net.*;
import java.security.MessageDigest;
import java.util.*;
import javax.net.ssl.HttpsURLConnection;
import org.json.*;

final class Updates {
    static final String PAGE="https://github.com/intensivefootcream/cove/releases";
    static final String API="https://api.github.com/repos/intensivefootcream/cove/releases/latest";
    static final long DAILY=86400000L;
    static final int LIMIT=4*1024*1024;
    final Home a;
    final SharedPreferences prefs;
    final String current;
    final String[] modes={"Off","Check daily","Auto-install"};
    boolean busy;
    Updates(Home p) {
        a=p;prefs=a.prefs;
        try{current=a.getPackageManager().getPackageInfo(a.getPackageName(),0).versionName;}
        catch(Exception e){throw new IllegalStateException(e);}
    }
    int mode(){return prefs.getInt("updateMode",0);}
    void permission(){
        try{
            a.startActivity(new Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,Uri.parse("package:"+a.getPackageName())));
        }catch(Exception e){a.toast("Open Android’s Install unknown apps settings");}
    }
    void choose(){
        a.dialog("Automatic updates").setSingleChoiceItems(modes,mode(),(dialog,choice)->{
            dialog.dismiss();
            if(choice==0){set(0);return;}
            String desc="Cove checks public GitHub releases once a day when you open it. GitHub receives the request and your IP address. ";
            desc+=choice==1?"You choose whether to download and install each release.":
                "Cove will download and install newer releases signed with the same key. This can close Cove. Android may request approval. No background service runs.";
            a.dialog(modes[choice]).setMessage(desc).setNegativeButton("Cancel",null)
                .setPositiveButton("Enable",(d,i)->set(choice)).show();
        }).setNegativeButton("Cancel",null).show();
    }
    void set(int choice){
        prefs.edit().putInt("updateMode",choice).remove("checkedAt").apply();a.redraw();
        if(choice==2&&!a.getPackageManager().canRequestPackageInstalls()){
            a.dialog("Allow updates from Cove?").setMessage("Android requires permission to install packages from this source. You can also keep manual installation and download from GitHub.")
                .setPositiveButton("Open settings",(d,i)->permission()).setNegativeButton("Later",null).show();
        }else a.toast("Automatic updates  ·  "+modes[choice]);
    }
    void onOpen(){
        long age=System.currentTimeMillis()-prefs.getLong("checkedAt",0);
        if(mode()>0 && (age<0 || age>=DAILY))check(false);
    }
    static final class Release {
        String tag,hash,url;
        int size;
        Release(JSONObject obj) throws Exception {
            tag=obj.getString("tag_name");
            if(obj.optBoolean("draft")||obj.optBoolean("prerelease")||!tag.matches("v[0-9]{1,6}\\.[0-9]{1,6}(\\.[0-9]{1,6})?"))throw new IOException();
            JSONArray assets=obj.getJSONArray("assets");
            for(int i=0;i<assets.length();i++){
                JSONObject asset=assets.getJSONObject(i);
                if(!"Cove.apk".equals(asset.optString("name")))continue;
                url=asset.getString("browser_download_url");
                hash=asset.getString("digest");
                size=asset.getInt("size");
                if(!url.equals(PAGE+"/download/"+tag+"/Cove.apk")||size<1||size>LIMIT||!hash.matches("sha256:[0-9a-f]{64}"))throw new IOException();
                return;
            }
            throw new IOException();
        }
    }
    void check(boolean manual){
        if(busy){if(manual)a.toast("An update check is already running");return;}
        busy=true;
        if(manual)a.toast("Checking GitHub…");
        a.pool.execute(()->{
            try {
                Release release=new Release(new JSONObject(fetch()));
                a.post(()->{
                    busy=false;
                    if(!manual&&mode()==0)return;
                    prefs.edit().putLong("checkedAt",System.currentTimeMillis()).apply();
                    if(!newer(release.tag.substring(1),current)){
                        if(manual)a.toast("Cove "+current+" is up to date");
                        return;
                    }
                    if(!manual&&(!a.hasWindowFocus()||Player.active())){
                        prefs.edit().remove("checkedAt").apply();return;
                    }
                    if(!manual && mode()==2 && a.getPackageManager().canRequestPackageInstalls())download(release,true);
                    else offer(release);
                });
            }catch(Exception e){failure(manual,"Couldn’t check GitHub for a verified release.");}
        });
    }
    void offer(Release release){
        boolean allowed=a.getPackageManager().canRequestPackageInstalls();
        a.dialog("Cove "+release.tag+" is available").setMessage(allowed?"Download and verify the signed update? Android may ask for confirmation.":
                "Allow installation from Cove, then choose Check now again. You can also download the APK from GitHub.")
            .setPositiveButton(allowed?"Install":"Allow source",(d,i)->{if(allowed)download(release,false);else permission();})
            .setNeutralButton("GitHub",(d,i)->a.open(PAGE+"/tag/"+release.tag))
            .setNegativeButton("Later",null).show();
    }
    void failure(boolean notify,String text){
        a.post(()->{
            busy=false;
            if(notify)a.dialog("Update unavailable").setMessage(text).setPositiveButton("Close",null)
                .setNeutralButton("GitHub",(d,i)->a.open(PAGE+"/latest")).show();
            else prefs.edit().putLong("checkedAt",System.currentTimeMillis()).apply();
        });
    }
    void download(Release release,boolean auto){
        if(busy)return;
        busy=true;
        a.pool.execute(()->{
            File apk=null;
            try{
                apk=File.createTempFile("update-",".apk",a.getCacheDir());
                fetchApk(release,apk);
                PackageManager pm=a.getPackageManager();
                PackageInfo local=pm.getPackageInfo(a.getPackageName(),PackageManager.GET_SIGNING_CERTIFICATES);
                PackageInfo next=pm.getPackageArchiveInfo(apk.getAbsolutePath(),PackageManager.GET_SIGNING_CERTIFICATES);
                if(next==null||!local.packageName.equals(next.packageName)||next.getLongVersionCode()<=local.getLongVersionCode()
                    ||!release.tag.equals("v"+next.versionName)||next.signingInfo==null||local.signingInfo==null)throw new IOException();
                Signature[] from=local.signingInfo.getApkContentsSigners(),to=next.signingInfo.getApkContentsSigners();
                if(from.length!=1||to.length!=1||!from[0].equals(to[0]))throw new IOException();
                if(auto&&Player.active()){prefs.edit().remove("checkedAt").apply();return;} if(a.isDestroyed()||a.isFinishing()||Thread.currentThread().isInterrupted()||auto&&mode()!=2)return;
                install(apk,auto);
                a.post(()->busy=false);
            }catch(Exception e){failure(true,"Update could not be verified or installed. Your existing app is unchanged.");}
            finally{if(apk!=null)apk.delete();}
        });
    }
    static void fetchApk(Release rel,File out) throws Exception {
        URL target=new URL(rel.url);
        for(int hops=0;hops<4;hops++){
            String host=target.getHost();
            if(!"https".equals(target.getProtocol()) || target.getUserInfo()!=null ||
               !("github.com".equals(host)||"release-assets.githubusercontent.com".equals(host)||"objects.githubusercontent.com".equals(host)))throw new IOException();
            HttpsURLConnection c=(HttpsURLConnection)target.openConnection();
            c.setInstanceFollowRedirects(false);c.setConnectTimeout(12000);c.setReadTimeout(20000);
            c.setRequestProperty("Accept-Encoding","identity");
            try{
                int code=c.getResponseCode();
                if(code==301||code==302||code==303||code==307||code==308){
                    target=new URL(target,c.getHeaderField("Location"));continue;
                }
                if(code!=200)throw new IOException();
                MessageDigest digest=MessageDigest.getInstance("SHA-256");
                try(InputStream in=c.getInputStream();OutputStream os=new FileOutputStream(out)){
                    byte[] b=new byte[16384];int n,total=0;
                    while((n=in.read(b))!=-1){
                        if((total+=n)>rel.size||Thread.currentThread().isInterrupted())throw new IOException();
                        os.write(b,0,n);digest.update(b,0,n);
                    }
                    if(total!=rel.size)throw new IOException();
                }
                StringBuilder hash=new StringBuilder("sha256:");
                for(byte b:digest.digest())hash.append(String.format(Locale.ROOT,"%02x",b&255));
                if(!rel.hash.equals(hash.toString()))throw new IOException();
                return;
            }finally{c.disconnect();}
        }
        throw new IOException();
    }
    void install(File apk,boolean auto) throws Exception {
        PackageInstaller pi=a.getPackageManager().getPackageInstaller();
        PackageInstaller.SessionParams params=new PackageInstaller.SessionParams(PackageInstaller.SessionParams.MODE_FULL_INSTALL);
        params.setAppPackageName(a.getPackageName());params.setSize(apk.length());
        if(Build.VERSION.SDK_INT>=31)params.setRequireUserAction(auto?
            PackageInstaller.SessionParams.USER_ACTION_NOT_REQUIRED:PackageInstaller.SessionParams.USER_ACTION_REQUIRED);
        int id=pi.createSession(params);
        boolean committed=false;
        try(PackageInstaller.Session session=pi.openSession(id)){
            try(InputStream in=new FileInputStream(apk);OutputStream out=session.openWrite("base.apk",0,apk.length())){
                byte[] b=new byte[16384];int n;
                while((n=in.read(b))!=-1)out.write(b,0,n);
                session.fsync(out);
            }
            if(a.isFinishing()||a.isDestroyed()||auto&&mode()!=2)return;
            Intent result=new Intent(a,UpdateResult.class).setAction(a.getPackageName()+".UPDATE_STATUS");
            int flags=PendingIntent.FLAG_UPDATE_CURRENT|(Build.VERSION.SDK_INT>=31?PendingIntent.FLAG_MUTABLE:0);
            session.commit(PendingIntent.getBroadcast(a,id,result,flags).getIntentSender());
            committed=true;
        }finally{if(!committed)pi.abandonSession(id);}
    }
    static boolean newer(String candidate,String current){
        if(!candidate.matches("[0-9]{1,6}\\.[0-9]{1,6}(\\.[0-9]{1,6})?") ||
           !current.matches("[0-9]{1,6}\\.[0-9]{1,6}(\\.[0-9]{1,6})?"))return false;
        String[] x=candidate.split("\\."),y=current.split("\\.");
        for(int i=0;i<3;i++){
            int a=i<x.length?Integer.parseInt(x[i]):0,b=i<y.length?Integer.parseInt(y[i]):0;
            if(a!=b)return a>b;
        }
        return false;
    }
    static String fetch() throws Exception{
        HttpsURLConnection c=(HttpsURLConnection)new URL(API).openConnection();
        c.setRequestProperty("User-Agent","Cove-Android");
        c.setConnectTimeout(12000);c.setReadTimeout(12000);c.setInstanceFollowRedirects(false);
        try{
            if(c.getResponseCode()!=200)throw new IOException();
            try(InputStream input=c.getInputStream();ByteArrayOutputStream data=new ByteArrayOutputStream()){
                byte[] buf=new byte[4096];int n;
                while((n=input.read(buf))!=-1){if(data.size()+n>1000000)throw new IOException();data.write(buf,0,n);}
                return data.toString("UTF-8");
            }
        }finally{c.disconnect();}
    }
}
