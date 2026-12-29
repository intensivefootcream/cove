package io.github.intensivefootcream.cove;
public final class Toggle extends android.app.Activity {
    public void onCreate(android.os.Bundle b){
        super.onCreate(b);
        if(b==null)Player.send(this,"toggle");
        finish();
    }
}
