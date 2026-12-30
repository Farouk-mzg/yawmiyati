package dz.yawmiyati.app;

import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.Context;
import android.content.Intent;

public class PrayerWidget extends AppWidgetProvider {
    @Override public void onUpdate(Context c, AppWidgetManager m, int[] ids) { Widgets.refresh(c); }

    @Override public void onReceive(Context c, Intent i) {
        if ("toggle".equals(i.getAction())) {
            Store.cyclePrayer(c, i.getStringExtra("key"));
            Widgets.refresh(c);
        } else super.onReceive(c, i);
    }
}
