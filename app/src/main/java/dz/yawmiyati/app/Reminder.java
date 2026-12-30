package dz.yawmiyati.app;

import android.app.AlarmManager;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import java.util.Calendar;

public class Reminder extends BroadcastReceiver {
    static void schedule(Context c) {
        AlarmManager am = c.getSystemService(AlarmManager.class);
        PendingIntent pi = PendingIntent.getBroadcast(c, 100,
            new Intent(c, Reminder.class).setAction("remind"),
            PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        am.cancel(pi);
        if ("0".equals(Store.get(c, "notif_on"))) return;
        String t = Store.get(c, "notif_time");
        String[] hm = (t.matches("\\d\\d:\\d\\d") ? t : "21:00").split(":");
        Calendar when = Calendar.getInstance();
        when.set(Calendar.HOUR_OF_DAY, Integer.parseInt(hm[0]));
        when.set(Calendar.MINUTE, Integer.parseInt(hm[1]));
        when.set(Calendar.SECOND, 0);
        if (when.getTimeInMillis() <= System.currentTimeMillis()) when.add(Calendar.DAY_OF_YEAR, 1);
        am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, when.getTimeInMillis(), pi);
    }

    @Override public void onReceive(Context c, Intent intent) {
        if ("remind".equals(intent.getAction())) {
            int[] p = Store.progress(c);
            if (p[0] < p[1]) {
                NotificationManager nm = c.getSystemService(NotificationManager.class);
                nm.createNotificationChannel(new NotificationChannel("evening", "تذكير المساء", NotificationManager.IMPORTANCE_DEFAULT));
                nm.notify(1, new Notification.Builder(c, "evening")
                    .setSmallIcon(R.drawable.ic_notif)
                    .setContentTitle("يومياتي")
                    .setContentText("مازال " + (p[1] - p[0]) + " خانات فارغين، عمّرهم قبل ما ترقد")
                    .setContentIntent(Widgets.open(c))
                    .setAutoCancel(true)
                    .build());
            }
            Widgets.refresh(c);
        }
        schedule(c);
    }
}
