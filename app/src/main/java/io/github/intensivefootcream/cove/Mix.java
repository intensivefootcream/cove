package io.github.intensivefootcream.cove;

import android.content.*;
import org.json.*;

final class Mix {
    int color=1,scene=0,base=54,nature=34,music=25,minutes=25;
    String uri="",song="",title="Rainy desk";
    boolean alongside;
    Mix(){}
    Mix(String json){
        try{
            JSONObject o=new JSONObject(json);
            color=o.getInt("c");scene=o.getInt("s");base=o.getInt("b");nature=o.getInt("n");
            music=o.getInt("m");minutes=o.getInt("t");uri=o.getString("u");song=o.getString("f");
            title=o.getString("title");alongside=o.optBoolean("also");
        }catch(JSONException ignore){}
    }
    public String toString(){
        try{return new JSONObject().put("c",color).put("s",scene).put("b",base).put("n",nature)
            .put("m",music).put("t",minutes).put("u",uri).put("f",song).put("title",title).put("also",alongside).toString();}
        catch(JSONException e){throw new AssertionError(e);}
    }
    static SharedPreferences prefs(Context c){return c.getSharedPreferences("cove",0);}
    static Mix load(Context c){return new Mix(prefs(c).getString("mix","{}"));}
    void save(Context c){prefs(c).edit().putString("mix",toString()).apply();}
    boolean audible(){return (base>0&&color!=8)||(nature>0&&scene!=5)||(!uri.isEmpty()&&music>0);}
    String summary(){return (color==8?"No noise":Sound.colors[color]+" noise")+(scene==5?"":"  ·  "+Sound.places[scene]);}
}
