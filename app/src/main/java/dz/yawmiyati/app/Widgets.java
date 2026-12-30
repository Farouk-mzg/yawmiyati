package dz.yawmiyati.app;

import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.widget.RemoteViews;
import org.json.JSONObject;

final class Widgets {
    static final String[] KEYS = {"fajr", "dhuhr", "asr", "maghrib", "isha"};
    static final String[] NAMES = {"الفجر", "الظهر", "العصر", "المغرب", "العشاء"};
    static final int[] IDS = {R.id.p0, R.id.p1, R.id.p2, R.id.p3, R.id.p4};

    static PendingIntent open(Context c) {
        return PendingIntent.getActivity(c, 0, new Intent(c, MainActivity.class),
            PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
    }

    static void refresh(Context c) {
        AppWidgetManager m = AppWidgetManager.getInstance(c);

        int[] p = Store.progress(c);
        RemoteViews a = new RemoteViews(c.getPackageName(), R.layout.widget_progress);
        a.setTextViewText(R.id.count, p[0] + " / " + p[1]);
        a.setTextViewText(R.id.hint, p[1] > 0 && p[0] == p[1] ? "ختمت يومك، الحمد لله" : "بقاو " + (p[1] - p[0]) + " أسئلة");
        a.setProgressBar(R.id.bar, Math.max(p[1], 1), p[0], false);
        a.setOnClickPendingIntent(R.id.root, open(c));
        m.updateAppWidget(new ComponentName(c, ProgressWidget.class), a);

        JSONObject d = Store.day(c);
        RemoteViews b = new RemoteViews(c.getPackageName(), R.layout.widget_prayers);
        for (int i = 0; i < 5; i++) {
            String v = d.optString(KEYS[i]);
            String mark = v.equals("on") ? "✅" : v.equals("late") ? "🕒" : v.equals("n") ? "❌" : "⚪";
            b.setTextViewText(IDS[i], mark + "\n" + NAMES[i]);
            Intent t = new Intent(c, PrayerWidget.class).setAction("toggle").putExtra("key", KEYS[i]);
            b.setOnClickPendingIntent(IDS[i], PendingIntent.getBroadcast(c, i + 1, t,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE));
        }
        m.updateAppWidget(new ComponentName(c, PrayerWidget.class), b);
    }
}
