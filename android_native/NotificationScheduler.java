package io.github.soroka52.habbitlocal;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Build;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.Calendar;

public class NotificationScheduler {

    public static void schedule(Context context, int id, long triggerAtMillis, String habitName, int hour, int minute) {
        AlarmManager am = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
        Intent intent = new Intent(context, ReminderReceiver.class);
        intent.putExtra("alarm_id", id);
        intent.putExtra("habit_name", habitName);
        intent.putExtra("hour", hour);
        intent.putExtra("minute", minute);
        PendingIntent pi = PendingIntent.getBroadcast(context, id, intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            if (am.canScheduleExactAlarms()) {
                am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMillis, pi);
            } else {
                am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMillis, pi);
            }
        } else {
            am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMillis, pi);
        }

        saveAlarm(context, id, habitName, hour, minute);
    }

    public static void cancel(Context context, int id) {
        AlarmManager am = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
        Intent intent = new Intent(context, ReminderReceiver.class);
        PendingIntent pi = PendingIntent.getBroadcast(context, id, intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        am.cancel(pi);
        removeAlarm(context, id);
    }

    private static void saveAlarm(Context context, int id, String name, int hour, int minute) {
        SharedPreferences prefs = context.getSharedPreferences("habit_alarms", Context.MODE_PRIVATE);
        String raw = prefs.getString("list", "[]");
        try {
            JSONArray arr = new JSONArray(raw);
            JSONArray next = new JSONArray();
            for (int i = 0; i < arr.length(); i++) {
                JSONObject o = arr.getJSONObject(i);
                if (o.optInt("id", -1) != id) next.put(o);
            }
            JSONObject obj = new JSONObject();
            obj.put("id", id);
            obj.put("name", name);
            obj.put("hour", hour);
            obj.put("minute", minute);
            next.put(obj);
            prefs.edit().putString("list", next.toString()).apply();
        } catch (Exception e) {}
    }

    private static void removeAlarm(Context context, int id) {
        SharedPreferences prefs = context.getSharedPreferences("habit_alarms", Context.MODE_PRIVATE);
        String raw = prefs.getString("list", "[]");
        try {
            JSONArray arr = new JSONArray(raw);
            JSONArray next = new JSONArray();
            for (int i = 0; i < arr.length(); i++) {
                JSONObject o = arr.getJSONObject(i);
                if (o.optInt("id", -1) != id) next.put(o);
            }
            prefs.edit().putString("list", next.toString()).apply();
        } catch (Exception e) {}
    }

    public static void rescheduleAll(Context context) {
        SharedPreferences prefs = context.getSharedPreferences("habit_alarms", Context.MODE_PRIVATE);
        String raw = prefs.getString("list", "[]");
        try {
            JSONArray arr = new JSONArray(raw);
            for (int i = 0; i < arr.length(); i++) {
                JSONObject o = arr.getJSONObject(i);
                int id = o.optInt("id");
                String name = o.optString("name", "Привычка");
                int hour = o.optInt("hour", 9);
                int minute = o.optInt("minute", 0);

                Calendar cal = Calendar.getInstance();
                cal.set(Calendar.HOUR_OF_DAY, hour);
                cal.set(Calendar.MINUTE, minute);
                cal.set(Calendar.SECOND, 0);
                if (cal.getTimeInMillis() < System.currentTimeMillis()) {
                    cal.add(Calendar.DAY_OF_YEAR, 1);
                }
                schedule(context, id, cal.getTimeInMillis(), name, hour, minute);
            }
        } catch (Exception e) {}
    }
}
