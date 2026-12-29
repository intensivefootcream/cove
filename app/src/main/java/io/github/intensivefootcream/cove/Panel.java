package io.github.intensivefootcream.cove;

import android.service.quicksettings.*;
public final class Panel extends TileService {
    static Panel shown;
    public void onStartListening(){shown=this;refresh();}
    public void onStopListening(){shown=null;}
    public void onClick(){Player.send(this,"toggle");}
    static void refresh(){
        if(shown==null)return;
        Tile tile=shown.getQsTile();
        if(tile==null)return;
        tile.setLabel("Cove");
        tile.setSubtitle(Player.active()?Mix.load(shown).title:"Play mix");
        tile.setState(Player.active()?Tile.STATE_ACTIVE:Tile.STATE_INACTIVE);
        tile.updateTile();
    }
}
