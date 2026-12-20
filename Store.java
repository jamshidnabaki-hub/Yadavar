package ir.yadavar.app;

import android.content.Context;
import org.json.JSONArray;
import org.json.JSONObject;
import java.util.ArrayList;
import java.util.List;

public class Store {
    private static final String PREF="yadavar_local";
    public static List<Birthday> all(Context c) {
        ArrayList<Birthday> out=new ArrayList<>();
        try {
            JSONArray a=new JSONArray(c.getSharedPreferences(PREF,0).getString("birthdays","[]"));
            for(int i=0;i<a.length();i++) out.add(Birthday.fromJson(a.getJSONObject(i)));
        } catch(Exception ignored) {}
        return out;
    }
    public static void save(Context c, List<Birthday> items) {
        JSONArray a=new JSONArray();
        try { for(Birthday b:items) a.put(b.toJson()); } catch(Exception ignored) {}
        c.getSharedPreferences(PREF,0).edit().putString("birthdays",a.toString()).apply();
    }
    public static String time(Context c) {
        return c.getSharedPreferences(PREF,0).getString("alarm_time","09:00");
    }
    public static void setTime(Context c,String t) {
        c.getSharedPreferences(PREF,0).edit().putString("alarm_time",t).apply();
    }
}
