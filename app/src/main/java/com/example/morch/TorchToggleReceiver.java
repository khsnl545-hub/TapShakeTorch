package com.example.morch;
import android.content.*;
public class TorchToggleReceiver extends BroadcastReceiver {
 @Override public void onReceive(Context c,Intent i){TorchController.toggle(c);}
}
