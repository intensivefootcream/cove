package io.github.intensivefootcream.cove;

import android.content.Context;
import java.io.*;
import java.util.*;
import java.util.zip.*;
import java.net.URL;
import java.security.MessageDigest;
import javax.net.ssl.HttpsURLConnection;

/** Fixed, versioned CC0 catalogue. Playback never requires a network connection. */
final class Field {
    static final String CREDITS="https://github.com/intensivefootcream/cove/tree/main/docs/nature/v1";
    static final String ROOT="https://raw.githubusercontent.com/intensivefootcream/cove/73e66f50e2f0f41d62462e9dc3121b6166fd6450/docs/nature/v1/";
    static final Field[] items={
        new Field("01-High-pines.ogg","High pines","Slow gusts and faint birds","bruno.auzet","https://freesound.org/people/bruno.auzet/sounds/670307/",2,312,5104531,"14803c3534bcd2cfe3e6bc0bcebe839c4b04f60659bff0e37b11b8bed1d06425"),
        new Field("02-Island-wind.ogg","Island wind","Wind through Croatian pines","sinewave1kHz","https://freesound.org/people/sinewave1kHz/sounds/202989/",2,80,1412029,"beff222fb5ca6d6a4af99d364b911549f5a018770cf9411c86ab04da4724444f"),
        new Field("03-Country-rain.ogg","Country rain","Steady countryside showers","EduFigueres","https://freesound.org/people/EduFigueres/sounds/688896/",0,70,1410246,"3e031607b78aededa8abfd8439096f8fb0daff1ce50f0d3ff64946b8b7466f99"),
        new Field("04-Forest-brook.ogg","Forest brook","A stream in British Columbia","Funky_Audio","https://freesound.org/people/Funky_Audio/sounds/703167/",4,92,1849805,"90ef2ac878fc3e28ddd85e872f95b0c3b52f6cc1e5f51aeb823ab31827d5682f"),
        new Field("05-Quiet-shore.ogg","Quiet shore","Small waves on a Florida beach","amholma","https://freesound.org/people/amholma/sounds/376795/",1,70,1300708,"833b0fbf445a16031145ed80ee0071843ecccd94be6de91af373abbff5ac335b"),
        new Field("06-Wood-fire.ogg","Wood fire","A crackling fireplace","moxobna","https://freesound.org/people/moxobna/sounds/145774/",3,168,3700068,"b107f321abb79a1e19947a18737b9b13635c0c97c1236f9e365a748e4af9c529"),
        new Field("07-Window-rain.ogg","Window rain","Raindrops against glass","AderuMoro","https://freesound.org/people/AderuMoro/sounds/845591/",0,274,4437103,"e0b1dd4448fc008cb58a627d4e52a40fbc72e1c59ca039b0bb179cb4a7b6ea90"),
        new Field("08-Swedish-woods.ogg","Swedish woods","Creaking trees in Dalarna","Kristoffer_Andersson","https://freesound.org/people/Kristoffer_Andersson/sounds/687309/",2,125,2050990,"4e7b1ef1a8bbb0525b3c08a1b212cca00b5b0d272322078e77898e0b80ec49ad"),
        new Field("09-Night-crickets.ogg","Night crickets","Insects in rural Australia","OwlStorm","https://freesound.org/people/OwlStorm/sounds/320145/",2,70,1078942,"117d261b011441f3e879984d26baae3a4dd90676c8ccd46abb6a73c0df3be14b"),
        new Field("10-Distant-thunder.ogg","Distant thunder","Low rumbles through rain","RutgerMuller","https://freesound.org/people/RutgerMuller/sounds/158692/",0,76,1037459,"0c6282f4068217a2db9f434250239594b390903c3800f5dadff06a6f10ae4121"),
        new Field("11-Underwater.ogg","Underwater","Bubbles and waves in Peru","felix.blume","https://freesound.org/people/felix.blume/sounds/705054/",1,288,2986069,"6bf67ddbd7e7f4b224023ba982eca756f5605d997f4eff65ae59d01148f37990"),
        new Field("12-Sleeper-car.ogg","Sleeper car","A train moving through the night","Tineidae","https://freesound.org/people/Tineidae/sounds/244382/",6,25,295722,"faaab274cdca5d94ae5233a3e056dc2ac53794adbcdf769f5419dfff91157f71")
    };
    static Field from(int scene){return scene>=6&&scene<6+items.length?items[scene-6]:null;}
    final String filename,name,detail,author,source,sha;
    final int art,seconds,size;
    Field(String filename,String name,String detail,String author,String source,int art,int seconds,int size,String sha){
        this.filename=filename;this.name=name;this.detail=detail;this.author=author;
        this.source=source;this.art=art;this.seconds=seconds;this.size=size;this.sha=sha;
    }
    File file(Context c){return new File(c.getFilesDir(),filename);}
    boolean included(){return this==items[2]||this==items[11];}
    boolean ready(Context c){return included()||file(c).length()==size;}
    String length(){return String.format(Locale.ROOT,"%d:%02d",seconds/60,seconds%60);}
    String mb(){return String.format(Locale.ROOT,"%.1f MB",size/1e6);}
    interface Progress{void show(int pct) throws IOException;}
    void download(Context context,Progress p)throws Exception{
        HttpsURLConnection conn=(HttpsURLConnection)new URL(ROOT+filename).openConnection();
        conn.setConnectTimeout(16000);conn.setReadTimeout(25000);
        conn.setInstanceFollowRedirects(false);
        try{
            if(conn.getResponseCode()!=200)throw new IOException("Cannot reach the recording");
            try(InputStream in=conn.getInputStream()){store(context,in,p);}
        }finally{conn.disconnect();}
    }
    void store(Context context,InputStream in,Progress p)throws Exception{
        File part=File.createTempFile("clip-",".part",context.getCacheDir());
        try{
            MessageDigest hash=MessageDigest.getInstance("SHA-256");
            try(OutputStream out=new FileOutputStream(part)){
                int total=0,last=-1,read;byte[] buf=new byte[32768];
                while((read=in.read(buf))!=-1){
                    total+=read;
                    if(total>size||Thread.currentThread().isInterrupted())throw new IOException();
                    hash.update(buf,0,read);out.write(buf,0,read);
                    int pct=(int)(100L*total/size);
                    if(last!=pct){last=pct;p.show(pct);}
                }
                if(total!=size)throw new IOException("Incomplete recording");
            }
            String hex=String.format(Locale.ROOT,"%064x",new java.math.BigInteger(1,hash.digest()));
            if(!sha.equals(hex)||(!included()&&!part.renameTo(file(context))))throw new IOException("Verification failed");
        }finally{part.delete();}
    }
    // Read only exact catalogue entries. No archive path is used to write a file.
    static int unpack(Context c,InputStream input,Progress p)throws Exception{
        int count=0;HashSet<String> seen=new HashSet<>();
        try(ZipInputStream zip=new ZipInputStream(new BufferedInputStream(input))){
            for(ZipEntry e;(e=zip.getNextEntry())!=null;){
                String file=e.getName();
                if(!seen.add(file)||seen.size()>items.length+2)throw new IOException();
                if(file.equals("Read-me.txt")||file.equals("README.md")){
                    byte[] b=new byte[1024];int n=0,r;
                    while((r=zip.read(b))!=-1)if((n+=r)>32768)throw new IOException();
                    continue;
                }
                Field clip=null;
                for(Field f:items)if(f.filename.equals(file))clip=f;
                if(clip==null)throw new IOException();
                final int current=count;
                clip.store(c,zip,v->p.show((current*100+v)/items.length));count++;
            }
        }
        if(count==0)throw new IOException();
        return count;
    }
}
