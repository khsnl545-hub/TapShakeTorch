package com.example.morch;
import android.Manifest;import android.app.*;import android.content.*;import android.content.pm.*;import android.os.*;import android.view.*;import android.widget.*;
public class MainActivity extends Activity {
 @Override public void onCreate(Bundle b){super.onCreate(b);
  if(checkSelfPermission(Manifest.permission.CAMERA)!=PackageManager.PERMISSION_GRANTED)requestPermissions(new String[]{Manifest.permission.CAMERA},1);
  if(Build.VERSION.SDK_INT>=33&&checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS)!=PackageManager.PERMISSION_GRANTED)requestPermissions(new String[]{Manifest.permission.POST_NOTIFICATIONS},2);
  LinearLayout l=new LinearLayout(this);l.setOrientation(1);l.setGravity(Gravity.CENTER);l.setPadding(28,28,28,28);l.setBackgroundColor(0xff101820);
  TextView title=new TextView(this);title.setText("MORCH");title.setTextSize(30);title.setTextColor(-1);title.setGravity(Gravity.CENTER);l.addView(title);
  Button b1=new Button(this);b1.setText("TOGGLE TORCH");b1.setOnClickListener(v->TorchController.toggle(this));l.addView(b1);
  Button b2=new Button(this);b2.setText("ENABLE SHAKE CONTROL");b2.setOnClickListener(v->{Intent i=new Intent(this,ShakeService.class);if(Build.VERSION.SDK_INT>=26)startForegroundService(i);else startService(i);Toast.makeText(this,"Shake control enabled. Ongoing notification required.",Toast.LENGTH_LONG).show();});l.addView(b2);
  TextView help=new TextView(this);help.setText("Add the MORCH widget to your home screen or add MORCH in Quick Settings > Edit tiles. Tap either to toggle without opening this screen. Enable shake control once; Android keeps an ongoing notification while it runs.");help.setTextColor(0xffb8c7d9);help.setGravity(Gravity.CENTER);help.setPadding(0,24,0,0);l.addView(help);setContentView(l);
 }
}
