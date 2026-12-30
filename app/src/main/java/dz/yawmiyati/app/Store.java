package dz.yawmiyati.app;

import android.content.Context;
import android.content.SharedPreferences;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import org.json.JSONArray;
import org.json.JSONObject;

final class Store {
    static SharedPreferences prefs(Context c) { return c.getSharedPreferences("yawmiyati", Context.MODE_PRIVATE); }
    static String get(Context c, String k) { return prefs(c).getString(k, ""); }
    static void put(Context c, String k, String v) { prefs(c).edit().putString(k, v).apply(); }
    static String today() { return new SimpleDateFormat("yyyy-MM-dd", Locale.US).format(new Date()); }

    static JSONObject day(Context c) {
        try {
            JSONObject d = new JSONObject(get(c, "data")).optJSONObject(today());
            return d != null ? d : new JSONObject();
        } catch (Exception e) { return new JSONObject(); }
    }

    /** {answered, total} for today */
    static int[] progress(Context c) {
        try {
            JSONArray items = new JSONArray(get(c, "items"));
            JSONObject d = day(c);
            int done = 0;
            for (int i = 0; i < items.length(); i++)
                if (!d.optString(items.getJSONObject(i).getString("k")).isEmpty()) done++;
            return new int[]{done, items.length()};
        } catch (Exception e) { return new int[]{0, 0}; }
    }

    static void cyclePrayer(Context c, String key) {
        try {
            String raw = get(c, "data");
            JSONObject all = new JSONObject(raw.isEmpty() ? "{}" : raw);
            JSONObject d = all.optJSONObject(today());
            if (d == null) d = new JSONObject();
            String v = d.optString(key);
            String next = v.equals("") ? "on" : v.equals("on") ? "late" : v.equals("late") ? "n" : "";
            if (next.isEmpty()) d.remove(key); else d.put(key, next);
            if (next.equals("late")) d.put(key + "_at", new SimpleDateFormat("HH:mm", Locale.US).format(new Date()));
            else d.remove(key + "_at");
            all.put(today(), d);
            put(c, "data", all.toString());
        } catch (Exception ignored) { }
    }
}
