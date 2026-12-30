package io.github.soroka52.habbitlocal;

import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.os.VibrationEffect;
import android.os.Vibrator;
import android.widget.RemoteViews;
import android.widget.Toast;

import org.json.JSONArray;
import org.json.JSONObject;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class HabitWidgetProvider extends AppWidgetProvider {

    public static final String ACTION_WIDGET_TAP = "io.github.soroka52.habbitlocal.ACTION_WIDGET_TAP";

    @Override
    public void onUpdate(Context context, AppWidgetManager appWidgetManager, int[] appWidgetIds) {
        for (int appWidgetId : appWidgetIds) {
            updateSingleWidget(context, appWidgetManager, appWidgetId);
        }
    }

    @Override
    public void onDeleted(Context context, int[] appWidgetIds) {
        SharedPreferences cfg = context.getSharedPreferences("widget_config", Context.MODE_PRIVATE);
        SharedPreferences.Editor ed = cfg.edit();
        for (int id : appWidgetIds) ed.remove("habit_" + id);
        ed.apply();
    }

    @Override
    public void onReceive(Context context, Intent intent) {
        super.onReceive(context, intent);
        if (ACTION_WIDGET_TAP.equals(intent.getAction())) {
            int widgetId = intent.getIntExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, -1);
            toggleHabitForWidget(context, widgetId);
            AppWidgetManager manager = AppWidgetManager.getInstance(context);
            ComponentName component = new ComponentName(context, HabitWidgetProvider.class);
            int[] ids = manager.getAppWidgetIds(component);
            for (int id : ids) {
                updateSingleWidget(context, manager, id);
            }
        }
    }

    private void toggleHabitForWidget(Context context, int widgetId) {
        if (widgetId == -1) return;
        SharedPreferences cfg = context.getSharedPreferences("widget_config", Context.MODE_PRIVATE);
        long habitId = cfg.getLong("habit_" + widgetId, -1);
        if (habitId == -1) return;

        SharedPreferences prefs = context.getSharedPreferences("habit_widget", Context.MODE_PRIVATE);
        String json = prefs.getString("habits_json", "[]");
        String today = todayStr();

        try {
            JSONArray arr = new JSONArray(json);
            for (int i = 0; i < arr.length(); i++) {
                JSONObject h = arr.getJSONObject(i);
                if (h.optLong("id", -1) == habitId) {
                    JSONArray doneDates = h.optJSONArray("doneDates");
                    if (doneDates == null) doneDates = new JSONArray();
                    boolean wasDone = false;
                    JSONArray next = new JSONArray();
                    for (int j = 0; j < doneDates.length(); j++) {
                        String d = doneDates.optString(j);
                        if (d.equals(today)) {
                            wasDone = true;
                        } else {
                            next.put(d);
                        }
                    }
                    boolean nowDone = !wasDone;
                    if (nowDone) next.put(today);
                    h.put("doneDates", next);
                    h.put("doneToday", nowDone);
                    arr.put(i, h);

                    prefs.edit().putString("habits_json", arr.toString()).apply();

                    // Очередь действий для WebView
                    String actionsRaw = prefs.getString("widget_actions", "{}");
                    JSONObject actions = new JSONObject(actionsRaw);
                    JSONObject act = new JSONObject();
                    act.put("date", today);
                    act.put("done", nowDone);
                    actions.put(String.valueOf(habitId), act);
                    prefs.edit().putString("widget_actions", actions.toString()).apply();

                    String name = h.optString("name", "Привычка");
                    Toast.makeText(context, nowDone ? "✓ Выполнено: " + name : "↺ Снята отметка: " + name, Toast.LENGTH_SHORT).show();

                    try {
                        Vibrator v = (Vibrator) context.getSystemService(Context.VIBRATOR_SERVICE);
                        if (v != null && v.hasVibrator()) {
                            v.vibrate(VibrationEffect.createOneShot(35, VibrationEffect.DEFAULT_AMPLITUDE));
                        }
                    } catch (Exception e) {}

                    break;
                }
            }
        } catch (Exception e) {}
    }

    public static void updateSingleWidget(Context context, AppWidgetManager manager, int appWidgetId) {
        SharedPreferences cfg = context.getSharedPreferences("widget_config", Context.MODE_PRIVATE);
        long habitId = cfg.getLong("habit_" + appWidgetId, -1);

        SharedPreferences prefs = context.getSharedPreferences("habit_widget", Context.MODE_PRIVATE);
        String json = prefs.getString("habits_json", "[]");
        String today = todayStr();

        String emoji = "🎯";
        String colorHex = "#3b82f6";
        boolean doneToday = false;

        try {
            JSONArray arr = new JSONArray(json);
            JSONObject target = null;
            for (int i = 0; i < arr.length(); i++) {
                JSONObject h = arr.getJSONObject(i);
                if (h.optLong("id", -1) == habitId) {
                    target = h;
                    break;
                }
            }
            if (target == null && arr.length() > 0) {
                target = arr.getJSONObject(0);
                if (habitId == -1) {
                    cfg.edit().putLong("habit_" + appWidgetId, target.optLong("id", 1)).apply();
                }
            }
            if (target != null) {
                emoji = target.optString("icon", "🎯");
                colorHex = target.optString("colorHex", "#3b82f6");
                JSONArray doneDates = target.optJSONArray("doneDates");
                if (doneDates != null) {
                    for (int j = 0; j < doneDates.length(); j++) {
                        if (today.equals(doneDates.optString(j))) {
                            doneToday = true;
                            break;
                        }
                    }
                }
            }
        } catch (Exception e) {}

        int baseColor;
        try { baseColor = Color.parseColor(colorHex); } catch (Exception e) { baseColor = 0xFF3B82F6; }

        RemoteViews views = new RemoteViews(context.getPackageName(), R.layout.widget_habit);
        views.setTextViewText(R.id.widget_emoji, emoji);

        if (doneToday) {
            views.setInt(R.id.widget_fill, "setColorFilter", baseColor);
            views.setInt(R.id.widget_fill, "setImageAlpha", 255);
            views.setInt(R.id.widget_border, "setColorFilter", baseColor);
            views.setTextViewText(R.id.widget_badge, "✓");
            views.setTextColor(R.id.widget_badge, Color.BLACK);
        } else {
            views.setInt(R.id.widget_fill, "setColorFilter", Color.parseColor("#1A1A1E"));
            views.setInt(R.id.widget_fill, "setImageAlpha", 220);
            views.setInt(R.id.widget_border, "setColorFilter", baseColor);
            views.setTextViewText(R.id.widget_badge, "+");
            views.setTextColor(R.id.widget_badge, baseColor);
        }

        Intent tapIntent = new Intent(context, HabitWidgetProvider.class);
        tapIntent.setAction(ACTION_WIDGET_TAP);
        tapIntent.putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, appWidgetId);
        PendingIntent pi = PendingIntent.getBroadcast(context, appWidgetId, tapIntent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        views.setOnClickPendingIntent(R.id.widget_root, pi);
        views.setOnClickPendingIntent(R.id.widget_emoji, pi);

        manager.updateAppWidget(appWidgetId, views);
    }

    private static String todayStr() {
        return new SimpleDateFormat("yyyy-MM-dd", Locale.US).format(new Date());
    }
}
