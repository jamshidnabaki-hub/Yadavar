package ir.yadavar.app;

import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.Context;
import android.widget.RemoteViews;
import java.util.List;

public class BirthdayWidget extends AppWidgetProvider {
    @Override public void onUpdate(Context c,AppWidgetManager m,int[] ids) {
        List<Birthday> all=Store.all(c);
        StringBuilder s=new StringBuilder("یادآور\n");
        if(all.isEmpty()) s.append("هنوز تولدی ثبت نشده");
        else {
            int n=Math.min(4,all.size());
            for(int i=0;i<n;i++) s.append("🎂 ").append(all.get(i).name).append("\n");
            if(all.size()>4) s.append("و ").append(all.size()-4).append(" تولد دیگر");
        }
        for(int id:ids) {
            RemoteViews v=new RemoteViews(c.getPackageName(),R.layout.birthday_widget);
            v.setTextViewText(R.id.widget_text,s.toString());
            m.updateAppWidget(id,v);
        }
    }
}
