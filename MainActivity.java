package ir.yadavar.app;

import android.app.Activity;
import android.app.TimePickerDialog;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.*;
import android.graphics.Color;
import android.view.View;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class MainActivity extends Activity {
    LinearLayout root, listBox;
    EditText name, day, month, year;
    TextView timeLabel;
    @Override public void onCreate(Bundle b) {
        super.onCreate(b);
        getWindow().getDecorView().setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        root=new LinearLayout(this); root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(28,32,28,24); root.setBackgroundColor(Color.rgb(255,247,232));
        ScrollView scroll=new ScrollView(this); scroll.addView(root); setContentView(scroll);
        TextView title=new TextView(this); title.setText("یادآور 🌿"); title.setTextSize(30); title.setTextColor(Color.rgb(23,61,50)); title.setGravity(Gravity.CENTER); root.addView(title);
        TextView sub=new TextView(this); sub.setText("تولدهایت را فراموش نکن"); sub.setTextSize(16); sub.setGravity(Gravity.CENTER); root.addView(sub);
        addLabel("ثبت تولد جدید");
        name=field("نام شخص");
        day=field("روز شمسی (۱ تا ۳۱)");
        month=field("ماه شمسی (۱ تا ۱۲)");
        year=field("سال تولد (اختیاری)");
        Button add=button("ذخیره تولد");
        add.setOnClickListener(v->addBirthday());
        root.addView(add);
        timeLabel=new TextView(this); timeLabel.setText("ساعت یادآوری: "+Store.time(this)); timeLabel.setTextSize(16); timeLabel.setPadding(0,20,0,8); root.addView(timeLabel);
        Button time=button("انتخاب ساعت هشدار"); time.setOnClickListener(v->{
            String[] hm=Store.time(this).split(":");
            new TimePickerDialog(this,(view,h,m)->{
                String t=String.format(java.util.Locale.US,"%02d:%02d",h,m);
                Store.setTime(this,t); timeLabel.setText("ساعت یادآوری: "+t); AlarmScheduler.scheduleAll(this);
            },Integer.parseInt(hm[0]),Integer.parseInt(hm[1]),true).show();
        }); root.addView(time);
        addLabel("تولدهای ثبت‌شده");
        listBox=new LinearLayout(this); listBox.setOrientation(LinearLayout.VERTICAL); root.addView(listBox);
        refresh();
        if(android.os.Build.VERSION.SDK_INT>=33 && checkSelfPermission("android.permission.POST_NOTIFICATIONS")!=android.content.pm.PackageManager.PERMISSION_GRANTED)
            requestPermissions(new String[]{"android.permission.POST_NOTIFICATIONS"},7);
    }
    EditText field(String hint) {
        EditText e=new EditText(this); e.setSingleLine(true); e.setHint(hint); e.setTextSize(16);
        root.addView(e); return e;
    }
    void addLabel(String s) { TextView t=new TextView(this); t.setText(s); t.setTextSize(20); t.setTextColor(Color.rgb(23,61,50)); t.setPadding(0,22,0,8); root.addView(t); }
    Button button(String s) { Button b=new Button(this); b.setText(s); return b; }
    void addBirthday() {
        try {
            String n=name.getText().toString().trim();
            int d=Integer.parseInt(day.getText().toString().trim());
            int m=Integer.parseInt(month.getText().toString().trim());
            String ys=year.getText().toString().trim();
            Integer y=ys.isEmpty()?null:Integer.parseInt(ys);
            if(n.isEmpty()||m<1||m>12||d<1||d>(m<=6?31:(m<=11?30:30))) throw new Exception();
            List<Birthday> all=Store.all(this);
            all.add(new Birthday(UUID.randomUUID().toString(),n,m,d,y));
            Store.save(this,all); AlarmScheduler.scheduleAll(this);
            name.setText(""); day.setText(""); month.setText(""); year.setText("");
            refresh(); Toast.makeText(this,"تولد ذخیره شد 🌷",Toast.LENGTH_SHORT).show();
            android.appwidget.AppWidgetManager.getInstance(this).notifyAppWidgetViewDataChanged(new int[0],R.id.widget_text);
        } catch(Exception e) { Toast.makeText(this,"نام، روز و ماه را درست وارد کن.",Toast.LENGTH_LONG).show(); }
    }
    void refresh() {
        listBox.removeAllViews();
        for(Birthday b:Store.all(this)) {
            TextView t=new TextView(this);
            t.setText("🎂  "+b.name+"  —  "+b.day+"/"+b.month+(b.year==null?"":" / "+b.year));
            t.setTextSize(17); t.setPadding(8,12,8,12); t.setTextColor(Color.rgb(23,61,50));
            listBox.addView(t);
        }
        if(Store.all(this).isEmpty()) {
            TextView t=new TextView(this); t.setText("هنوز تولدی ثبت نکرده‌ای."); t.setTextSize(16); listBox.addView(t);
        }
    }
}
