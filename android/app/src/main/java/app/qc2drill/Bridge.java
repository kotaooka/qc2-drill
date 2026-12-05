package app.qc2drill;

import android.app.Activity;
import android.app.NotificationManager;
import android.content.Context;
import android.content.pm.PackageManager;
import android.os.Build;
import android.webkit.JavascriptInterface;

public class Bridge implements Runnable {
    private final Activity act;

    Bridge(Activity act) {
        this.act = act;
    }

    @JavascriptInterface
    public void setReminder(boolean on, int h, int m) {
        try {
            act.getSharedPreferences(Reminder.PREFS, Context.MODE_PRIVATE).edit()
                    .putBoolean("on", on).putInt("h", h).putInt("m", m).apply();
            Reminder.schedule(act);
            if (on) act.runOnUiThread(this);
        } catch (Throwable ignored) {
        }
    }

    @JavascriptInterface
    public void setStatus(String day, int today, int goal, int streak) {
        try {
            act.getSharedPreferences(Reminder.PREFS, Context.MODE_PRIVATE).edit()
                    .putString("day", day).putInt("today", today).putInt("goal", goal).putInt("streak", streak).apply();
        } catch (Throwable ignored) {
        }
    }

    @JavascriptInterface
    public boolean notifAllowed() {
        try {
            NotificationManager nm = (NotificationManager) act.getSystemService(Context.NOTIFICATION_SERVICE);
            return nm.areNotificationsEnabled();
        } catch (Throwable t) {
            return false;
        }
    }

    @JavascriptInterface
    public void testNotify() {
        try {
            Reminder.notify(act, "通知のテストです。毎日この形でお知らせします。");
        } catch (Throwable ignored) {
        }
    }

    @Override
    public void run() {
        if (Build.VERSION.SDK_INT >= 33
                && act.checkSelfPermission("android.permission.POST_NOTIFICATIONS") != PackageManager.PERMISSION_GRANTED) {
            act.requestPermissions(new String[]{"android.permission.POST_NOTIFICATIONS"}, 1);
        }
    }
}
