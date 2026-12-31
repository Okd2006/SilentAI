package com.silentai.app;
import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
public class RetentionReceiver extends BroadcastReceiver {
    static void schedule(Context c,long expiry){
        AlarmManager am=c.getSystemService(AlarmManager.class);
        if(am==null)return;
        PendingIntent task=PendingIntent.getBroadcast(c,74,new Intent(c,RetentionReceiver.class),PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE);
        if(expiry==Long.MAX_VALUE){am.cancel(task);return;}
        am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP,expiry,task);
    }
    @Override public void onReceive(Context c,Intent i){Store.all(c);}
}
