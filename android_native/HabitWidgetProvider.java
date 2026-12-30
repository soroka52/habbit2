package io.github.soroka52.habbitlocal;

import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.widget.RemoteViews;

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
            updateWidget(context, appWidgetManager, appWidgetId);
        }
    }

    @Override
    public void onReceive(Context context, Intent intent) {
        super.onReceive(context, intent);
        if (ACTION_WIDGET_TAP.equals(intent.getAction())) {
            int widgetId = intent.getIntExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, -1);
            markNextHabit(context, widgetId);
            AppWidgetManager manager = AppWidgetManager.getInstance(context);
            ComponentName component = new ComponentName(context, HabitWidgetProvider.class);
            int[] ids = manager.getAppWidgetIds(component);
            for (int id : ids) {
                updateWidget(context, manager, id);
            }
        }
    }

    private void markNextHabit(Context context, int widgetId) {
        SharedPreferences prefs = context.getSharedPreferences("habit_widget", Context.MODE_PRIVATE);
        String json = prefs.getString("habits_json", "[]");
        String today = todayStr();
        try {
            JSONArray arr = new JSONArray(json);
            if (arr.length() == 0) return;

            // Выбираем первую невыполненную привычку сегодня
            int targetIndex = -1;
            for (int i = 0; i < arr.length(); i++) {
                JSONObject obj = arr.getJSONObject(i);
                if (!obj.optBoolean("doneToday", false)) {
                    targetIndex = i;
                    break;
                }
            }
            if (targetIndex == -1) targetIndex = 0;

            JSONObject target = arr.getJSONObject(targetIndex);
            long habitId = target.optLong("id", -1);
            target.put("doneToday", true);
            target.put("justMarked", true);
            prefs.edit().putString("habits_json", arr.toString()).apply();

            // Сохраняем отметку для WebView
            String marksJson = prefs.getString("widget_marks", "{}");
            JSONObject marks = new JSONObject(marksJson);
            marks.put(String.valueOf(habitId), today);
            prefs.edit().putString("widget_marks", marks.toString()).apply();

        } catch (Exception e) {
        }
    }

    private void updateWidget(Context context, AppWidgetManager manager, int appWidgetId) {
        RemoteViews views = new RemoteViews(context.getPackageName(), R.layout.widget_habit);
        SharedPreferences prefs = context.getSharedPreferences("habit_widget", Context.MODE_PRIVATE);
        String json = prefs.getString("habits_json", "[]");

        String emoji = "🎯";
        boolean done = false;
        try {
            JSONArray arr = new JSONArray(json);
            if (arr.length() > 0) {
                int idx = 0;
                for (int i = 0; i < arr.length(); i++) {
                    if (!arr.getJSONObject(i).optBoolean("doneToday", false)) {
                        idx = i;
                        break;
                    }
                }
                JSONObject h = arr.getJSONObject(idx);
                emoji = h.optString("icon", "🎯");
                done = h.optBoolean("doneToday", false);
            }
        } catch (Exception e) {}

        views.setTextViewText(R.id.widget_emoji, emoji);
        views.setTextViewText(R.id.widget_status, done ? "✓" : "+");
        views.setTextColor(R.id.widget_status, done ? 0xFF000000 : 0xFF22C55E);
        if (done) {
            views.setInt(R.id.widget_root, "setBackgroundResource", R.drawable.widget_bg);
        }

        Intent tapIntent = new Intent(context, HabitWidgetProvider.class);
        tapIntent.setAction(ACTION_WIDGET_TAP);
        tapIntent.putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, appWidgetId);
        PendingIntent pi = PendingIntent.getBroadcast(context, appWidgetId, tapIntent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        views.setOnClickPendingIntent(R.id.widget_root, pi);

        manager.updateAppWidget(appWidgetId, views);
    }

    private String todayStr() {
        return new SimpleDateFormat("yyyy-MM-dd", Locale.US).format(new Date());
    }
}
