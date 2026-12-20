package ir.yadavar.app;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.Build;

public class BirthdayAlarmReceiver extends BroadcastReceiver {
    @Override public void onReceive(Context c,Intent intent) {
        String name=intent.getStringExtra("name");
        NotificationManager nm=(NotificationManager)c.getSystemService(Context.NOTIFICATION_SERVICE);
        if(Build.VERSION.SDK_INT>=26) nm.createNotificationChannel(new NotificationChannel("birthdays","یادآوری تولدها",NotificationManager.IMPORTANCE_HIGH));
        Intent open=new Intent(c,MainActivity.class);
        PendingIntent pi=PendingIntent.getActivity(c,0,open,PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE);
        android.app.Notification.Builder b=Build.VERSION.SDK_INT>=26 ? new android.app.Notification.Builder(c,"birthdays") : new android.app.Notification.Builder(c);
        b.setSmallIcon(android.R.drawable.ic_dialog_info).setContentTitle("یادآوری تولد 🎂")
         .setContentText("فردا تولد "+name+" است").setAutoCancel(true).setContentIntent(pi);
        nm.notify(name==null?1:name.hashCode(),b.build());
        AlarmScheduler.scheduleAll(c);
    }
}
