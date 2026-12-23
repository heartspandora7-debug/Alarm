package com.spideralarm;
import android.content.*;
public class Boot extends BroadcastReceiver { public void onReceive(Context c,Intent i){Alarm.plan(c);} }
