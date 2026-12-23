package com.spideralarm;
import android.app.*; import android.content.*; import android.media.*; import android.os.*;
public class Ring extends Service {
 static volatile boolean active=false; MediaPlayer player; PowerManager.WakeLock lock;
 public IBinder onBind(Intent i){return null;}
 public int onStartCommand(Intent i,int flags,int id){ if(active)return START_NOT_STICKY; active=true;
 NotificationManager n=getSystemService(NotificationManager.class); NotificationChannel ch=new NotificationChannel("alarm","المنبه",NotificationManager.IMPORTANCE_HIGH);ch.setSound(null,null);n.createNotificationChannel(ch);
 Intent open=new Intent(this,Main.class).putExtra("ring",true).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK|Intent.FLAG_ACTIVITY_CLEAR_TOP|Intent.FLAG_ACTIVITY_SINGLE_TOP); PendingIntent pi=PendingIntent.getActivity(this,2,open,PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE);
 Notification.Builder b=new Notification.Builder(this,"alarm").setSmallIcon(android.R.drawable.ic_lock_idle_alarm).setContentTitle("وقت المنبه").setContentText("افتح لعبة Spiderette لإيقاف المنبه").setContentIntent(pi).setFullScreenIntent(pi,true).setOngoing(true);startForeground(2,b.build());
 try{lock=getSystemService(PowerManager.class).newWakeLock(PowerManager.PARTIAL_WAKE_LOCK,"SpiderAlarm:ring");lock.acquire(10*60*1000L);player=new MediaPlayer();player.setAudioAttributes(new AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_ALARM).setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION).build());player.setDataSource(this,android.provider.Settings.System.DEFAULT_ALARM_ALERT_URI);player.setLooping(true);player.prepare();player.start();}catch(Exception e){} try{startActivity(open);}catch(Exception e){} return START_NOT_STICKY; }
 public void onDestroy(){active=false;if(player!=null){player.release();player=null;}if(lock!=null&&lock.isHeld())lock.release();stopForeground(true);super.onDestroy();}
}
