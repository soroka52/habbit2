package io.github.soroka52.habbitlocal;

import android.content.Context;
import android.content.SharedPreferences;
import android.webkit.JavascriptInterface;

import java.util.Calendar;

public class WebAppInterface {
    private Context context;

    public WebAppInterface(Context context) {
        this.context = context;
    }

    @JavascriptInterface
    public void saveHabitsJson(String json) {
        SharedPreferences prefs = context.getSharedPreferences("habit_widget", Context.MODE_PRIVATE);
        prefs.edit().putString("habits_json", json).apply();
    }

    @JavascriptInterface
    public String consumeWidgetActions() {
        SharedPreferences prefs = context.getSharedPreferences("habit_widget", Context.MODE_PRIVATE);
        String actions = prefs.getString("widget_actions", "{}");
        prefs.edit().putString("widget_actions", "{}").apply();
        return actions;
    }

    @JavascriptInterface
    public void scheduleHabitReminder(int habitId, String habitName, int hour, int minute) {
        Calendar cal = Calendar.getInstance();
        cal.set(Calendar.HOUR_OF_DAY, hour);
        cal.set(Calendar.MINUTE, minute);
        cal.set(Calendar.SECOND, 0);
        if (cal.getTimeInMillis() < System.currentTimeMillis()) {
            cal.add(Calendar.DAY_OF_YEAR, 1);
        }
        NotificationScheduler.schedule(context, habitId, cal.getTimeInMillis(), habitName, hour, minute);
    }

    @JavascriptInterface
    public void cancelHabitReminder(int habitId) {
        NotificationScheduler.cancel(context, habitId);
    }

    @JavascriptInterface
    public void scheduleGlobalReminder(int hour, int minute) {
        Calendar cal = Calendar.getInstance();
        cal.set(Calendar.HOUR_OF_DAY, hour);
        cal.set(Calendar.MINUTE, minute);
        cal.set(Calendar.SECOND, 0);
        if (cal.getTimeInMillis() < System.currentTimeMillis()) {
            cal.add(Calendar.DAY_OF_YEAR, 1);
        }
        NotificationScheduler.schedule(context, 9999, cal.getTimeInMillis(), "Общие привычки", hour, minute);
    }

    @JavascriptInterface
    public void cancelGlobalReminder() {
        NotificationScheduler.cancel(context, 9999);
    }

    @JavascriptInterface
    public void saveGlobalReminder(int enabled, String time) {
        SharedPreferences prefs = context.getSharedPreferences("habit_alarms", Context.MODE_PRIVATE);
        prefs.edit().putInt("global_enabled", enabled).putString("global_time", time).apply();
    }
}
