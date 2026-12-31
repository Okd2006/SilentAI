package com.silentai.app;
import android.app.*;
import android.content.*;
import java.util.Calendar;
public class MorningReceiver extends BroadcastReceiver {
    static void schedule(Context c){
        Calendar next=Calendar.getInstance();next.set(Calendar.HOUR_OF_DAY,8); next.set(Calendar.MINUTE,0); next.set(Calendar.SECOND,0);next.set(Calendar.MILLISECOND,0);
        if(next.getTimeInMillis()<=System.currentTimeMillis())next.add(Calendar.DATE,1);
        AlarmManager alarm=c.getSystemService(AlarmManager.class);
        if(alarm!=null)alarm.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP,next.getTimeInMillis(),PendingIntent.getBroadcast(c,71,new Intent(c,MorningReceiver.class),PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE));
    }
    @Override public void onReceive(Context c,Intent i){
        schedule(c);
        if(Intent.ACTION_BOOT_COMPLETED.equals(i.getAction())||!Store.enabled(c))return;
        NotificationManager nm=c.getSystemService(NotificationManager.class);
        if(nm==null)return;
        nm.createNotificationChannel(new NotificationChannel("morning","Morning summary",NotificationManager.IMPORTANCE_DEFAULT));
        PendingIntent open=PendingIntent.getActivity(c,72,new Intent(c,MainActivity.class),PendingIntent.FLAG_IMMUTABLE|PendingIntent.FLAG_UPDATE_CURRENT);
        Notification n=new Notification.Builder(c,"morning").setSmallIcon(android.R.drawable.ic_dialog_info).setContentTitle("Your SilentAI morning summary").setContentText(Store.digest(c)).setStyle(new Notification.BigTextStyle().bigText(Store.digest(c))).setContentIntent(open).setAutoCancel(true).setVisibility(Notification.VISIBILITY_PRIVATE).build();
        try{nm.notify(71,n);}catch(SecurityException ignored){}
    }
}
