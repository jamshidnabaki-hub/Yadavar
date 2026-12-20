package ir.yadavar.app;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.icu.util.PersianCalendar;
import java.util.Calendar;
import java.util.List;

public class AlarmScheduler {
    public static void scheduleAll(Context c) {
        AlarmManager am=(AlarmManager)c.getSystemService(Context.ALARM_SERVICE);
        if(am==null) return;
        for(Birthday b:Store.all(c)) {
            try {
                Calendar now=Calendar.getInstance();
                PersianCalendar pc=new PersianCalendar();
                pc.setTimeInMillis(now.getTimeInMillis());
                int currentYear=pc.get(PersianCalendar.YEAR);
                long next=0;
                for(int offset=0;offset<3;offset++) {
                    PersianCalendar candidate=new PersianCalendar();
                    candidate.clear();
                    candidate.set(PersianCalendar.YEAR,currentYear+offset);
                    candidate.set(PersianCalendar.MONTH,b.month-1);
                    candidate.set(PersianCalendar.DAY_OF_MONTH,b.day);
                    candidate.set(PersianCalendar.HOUR_OF_DAY,9);
                    candidate.set(PersianCalendar.MINUTE,0);
                    candidate.set(PersianCalendar.SECOND,0);
                    long birthday=candidate.getTimeInMillis();
                    Calendar alarm=Calendar.getInstance();
                    alarm.setTimeInMillis(birthday);
                    alarm.add(Calendar.DAY_OF_YEAR,-1);
                    String[] hm=Store.time(c).split(":");
                    alarm.set(Calendar.HOUR_OF_DAY,Integer.parseInt(hm[0]));
                    alarm.set(Calendar.MINUTE,Integer.parseInt(hm[1]));
                    alarm.set(Calendar.SECOND,0);
                    if(alarm.getTimeInMillis()>System.currentTimeMillis()) { next=alarm.getTimeInMillis(); break; }
                }
                if(next>0) {
                    Intent i=new Intent(c,BirthdayAlarmReceiver.class);
                    i.putExtra("name",b.name);
                    int request=b.id.hashCode();
                    PendingIntent pi=PendingIntent.getBroadcast(c,request,i,PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE);
                    if(android.os.Build.VERSION.SDK_INT>=31 && !am.canScheduleExactAlarms()) {
                        am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP,next,pi);
                    } else {
                        am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP,next,pi);
                    }
                }
            } catch(Exception ignored) {}
        }
    }
}
