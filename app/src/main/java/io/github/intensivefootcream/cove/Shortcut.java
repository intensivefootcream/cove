package io.github.intensivefootcream.cove;
/** Always available to the app icon menu. The separate Aster target is opt-in. */
public class Shortcut extends android.app.Activity {
    public void onCreate(android.os.Bundle b){
        super.onCreate(b);
        if(b==null)Player.send(this,"toggle");
        finish();
    }
}
