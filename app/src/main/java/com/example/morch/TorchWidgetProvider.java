package com.example.morch;
import android.app.*;import android.appwidget.*;import android.content.*;import android.widget.*;
public class TorchWidgetProvider extends AppWidgetProvider {
 @Override public void onUpdate(Context c,AppWidgetManager m,int[] ids){for(int id:ids)update(c,m,id);}
 static void update(Context c,AppWidgetManager m,int id){
  RemoteViews v=new RemoteViews(c.getPackageName(),R.layout.morch_widget);
  v.setTextViewText(R.id.widget_button,TorchController.isOn(c)?"MORCH • ON":"MORCH • OFF");
  Intent i=new Intent(c,TorchToggleReceiver.class).setAction("com.example.morch.TOGGLE_TORCH");
  v.setOnClickPendingIntent(R.id.widget_button,PendingIntent.getBroadcast(c,1,i,PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE));
  m.updateAppWidget(id,v);
 }
 public static void refresh(Context c){AppWidgetManager m=AppWidgetManager.getInstance(c);for(int id:m.getAppWidgetIds(new ComponentName(c,TorchWidgetProvider.class)))update(c,m,id);}
}
