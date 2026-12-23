package com.spideralarm;
import android.app.*; import android.content.*; import android.os.*; import android.webkit.*; import android.provider.Settings; import android.net.Uri; import java.util.*;
public class Main extends Activity {
 WebView web; boolean ringing;
 public void onCreate(Bundle b){super.onCreate(b); ringing=Ring.active || getIntent().getBooleanExtra("ring",false); if(ringing) wake();
 web=new WebView(this); setContentView(web); web.getSettings().setJavaScriptEnabled(true); web.getSettings().setDomStorageEnabled(true); web.getSettings().setAllowFileAccess(false); web.addJavascriptInterface(new Bridge(),"Android"); web.setWebViewClient(new WebViewClient(){public void onPageFinished(WebView v,String url){v.evaluateJavascript("init("+ringing+")",null);}}); web.loadUrl("file:///android_asset/index.html");
 if(Build.VERSION.SDK_INT>=33 && checkSelfPermission("android.permission.POST_NOTIFICATIONS")!=0) requestPermissions(new String[]{"android.permission.POST_NOTIFICATIONS"},1);
 }
 void wake(){if(Build.VERSION.SDK_INT>=27){setShowWhenLocked(true);setTurnScreenOn(true);} else getWindow().addFlags(0x680000);}
 protected void onNewIntent(Intent i){super.onNewIntent(i); if(i.getBooleanExtra("ring",false)){ringing=true;wake();web.evaluateJavascript("init(true)",null);}}
 public class Bridge {
 @JavascriptInterface public String schedule(int h,int m){ if(h<0||h>23||m<0||m>59)return "وقت غير صحيح"; AlarmManager a=(AlarmManager)getSystemService(ALARM_SERVICE); if(Build.VERSION.SDK_INT>=31&&!a.canScheduleExactAlarms()){runOnUiThread(()->startActivity(new Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM,Uri.parse("package:"+getPackageName()))));return "فعّل إذن المنبهات ثم احفظ الوقت مجدداً";} getSharedPreferences("alarm",0).edit().putInt("h",h).putInt("m",m).putBoolean("on",true).apply(); Alarm.plan(Main.this);return "تم ضبط المنبه اليوم أو غداً حسب الوقت"; }
 @JavascriptInterface public void cancel(){AlarmManager a=(AlarmManager)getSystemService(ALARM_SERVICE); a.cancel(Alarm.pi(Main.this));getSharedPreferences("alarm",0).edit().putBoolean("on",false).apply();}
 @JavascriptInterface public String saved(){android.content.SharedPreferences p=getSharedPreferences("alarm",0);return p.getBoolean("on",false)?String.format(Locale.US,"%02d:%02d",p.getInt("h",7),p.getInt("m",0)):"";}
 @JavascriptInterface public void stop(){runOnUiThread(()->{stopService(new Intent(Main.this,Ring.class));ringing=false;getWindow().clearFlags(128); if(Build.VERSION.SDK_INT>=27){setShowWhenLocked(false);setTurnScreenOn(false);} });}
 }
}
