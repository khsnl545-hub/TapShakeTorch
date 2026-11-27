package com.example.morch;
import android.content.*;import android.os.*;import android.service.quicksettings.*;
public class MorchTileService extends TileService {
 @Override public void onClick(){super.onClick();TorchController.toggle(this);try{if(Build.VERSION.SDK_INT>=26)startForegroundService(new Intent(this,ShakeService.class));else startService(new Intent(this,ShakeService.class));}catch(Exception ignored){}refresh();}
 @Override public void onStartListening(){super.onStartListening();refresh();}
 private void refresh(){Tile t=getQsTile();if(t!=null){boolean on=TorchController.isOn(this);t.setState(on?Tile.STATE_ACTIVE:Tile.STATE_INACTIVE);t.setLabel(on?"MORCH ON":"MORCH OFF");t.updateTile();}}
}
