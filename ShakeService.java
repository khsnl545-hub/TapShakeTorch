package com.example.morch;
import android.app.*;import android.content.*;import android.hardware.*;import android.os.*;
public class ShakeService extends Service implements SensorEventListener {
 private SensorManager sm; private long last; private static final String CHANNEL="morch_shake";
 @Override public void onCreate(){super.onCreate();if(Build.VERSION.SDK_INT>=26){NotificationChannel ch=new NotificationChannel(CHANNEL,"MORCH shake control",NotificationManager.IMPORTANCE_LOW);getSystemService(NotificationManager.class).createNotificationChannel(ch);}
  Notification.Builder b=Build.VERSION.SDK_INT>=26?new Notification.Builder(this,CHANNEL):new Notification.Builder(this);
  Intent i=new Intent(this,MainActivity.class);PendingIntent pi=PendingIntent.getActivity(this,0,i,PendingIntent.FLAG_IMMUTABLE|PendingIntent.FLAG_UPDATE_CURRENT);
  startForeground(72,b.setSmallIcon(R.drawable.ic_morch).setContentTitle("MORCH shake control active").setContentText("Shake to toggle flashlight").setContentIntent(pi).setOngoing(true).build());
  sm=(SensorManager)getSystemService(SENSOR_SERVICE);Sensor s=sm.getDefaultSensor(Sensor.TYPE_ACCELEROMETER);if(s!=null)sm.registerListener(this,s,SensorManager.SENSOR_DELAY_UI);
 }
 @Override public int onStartCommand(Intent i,int f,int id){return START_STICKY;}
 @Override public void onSensorChanged(SensorEvent e){float x=e.values[0],y=e.values[1],z=e.values[2];double a=Math.sqrt(x*x+y*y+z*z);long n=SystemClock.elapsedRealtime();if(Math.abs(a-SensorManager.GRAVITY_EARTH)>13&&n-last>900){last=n;TorchController.toggle(this);}}
 @Override public void onAccuracyChanged(Sensor s,int a){}
 @Override public void onDestroy(){if(sm!=null)sm.unregisterListener(this);super.onDestroy();}
 @Override public IBinder onBind(Intent i){return null;}
}
