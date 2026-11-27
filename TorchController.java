package com.example.morch;
import android.content.Context;
import android.hardware.camera2.*;
public final class TorchController {
 private TorchController(){}
 public static boolean isOn(Context c){return c.getSharedPreferences("morch",0).getBoolean("on",false);}
 public static boolean toggle(Context c){return set(c,!isOn(c));}
 public static boolean set(Context c,boolean on){
  CameraManager m=(CameraManager)c.getSystemService(Context.CAMERA_SERVICE);
  try { for(String id:m.getCameraIdList()){Boolean f=m.getCameraCharacteristics(id).get(CameraCharacteristics.FLASH_INFO_AVAILABLE); if(Boolean.TRUE.equals(f)){m.setTorchMode(id,on);c.getSharedPreferences("morch",0).edit().putBoolean("on",on).apply();TorchWidgetProvider.refresh(c);return true;}}}
  catch(Exception ignored){} return false;
 }
}
