package com.spideralarm;
import android.os.Build;
import android.app.*; import android.content.*; import java.util.*;
public class Alarm extends BroadcastReceiver {
 static PendingIntent pi(Context c){return PendingIntent.getBroadcast(c,0,new Intent(c,Alarm.class),PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE);}
 static void plan(Context c){android.content.SharedPreferences p=c.getSharedPreferences("alarm",0); if(!p.getBoolean("on",false))return; Calendar t=Calendar.getInstance(); t.set(Calendar.HOUR_OF_DAY,p.getInt("h",7));t.set(Calendar.MINUTE,p.getInt("m",0));t.set(Calendar.SECOND,0);t.set(Calendar.MILLISECOND,0); if(t.getTimeInMillis()<=System.currentTimeMillis())t.add(Calendar.DAY_OF_YEAR,1); AlarmManager a=(AlarmManager)c.getSystemService(Context.ALARM_SERVICE); if(Build.VERSION.SDK_INT>=31&&!a.canScheduleExactAlarms())return; a.setAlarmClock(new AlarmManager.AlarmClockInfo(t.getTimeInMillis(),PendingIntent.getActivity(c,1,new Intent(c,Main.class),PendingIntent.FLAG_IMMUTABLE|PendingIntent.FLAG_UPDATE_CURRENT)),pi(c));}
 public void onReceive(Context c,Intent i){c.startForegroundService(new Intent(c,Ring.class));plan(c);}
}
