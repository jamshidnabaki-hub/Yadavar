package ir.yadavar.app;

import org.json.JSONObject;

public class Birthday {
    public String id, name;
    public int month, day;
    public Integer year;

    public Birthday(String id, String name, int month, int day, Integer year) {
        this.id=id; this.name=name; this.month=month; this.day=day; this.year=year;
    }
    public JSONObject toJson() throws Exception {
        JSONObject o=new JSONObject(); o.put("id",id); o.put("name",name);
        o.put("month",month); o.put("day",day);
        if(year!=null) o.put("year",year); else o.put("year",JSONObject.NULL);
        return o;
    }
    public static Birthday fromJson(JSONObject o) throws Exception {
        Object y=o.opt("year");
        return new Birthday(o.getString("id"),o.getString("name"),o.getInt("month"),
                o.getInt("day"), y==null || y==JSONObject.NULL ? null : ((Number)y).intValue());
    }
}
