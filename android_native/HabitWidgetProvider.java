package io.github.soroka52.habbitlocal;

import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.widget.RemoteViews;

public class HabitWidgetProvider extends AppWidgetProvider {

    @Override
    public void onUpdate(Context context, AppWidgetManager appWidgetManager, int[] appWidgetIds) {
        for (int appWidgetId : appWidgetIds) {
            updateWidget(context, appWidgetManager, appWidgetId);
        }
    }

    private void updateWidget(Context context, AppWidgetManager manager, int appWidgetId) {
        RemoteViews views = new RemoteViews(context.getPackageName(), R.layout.widget_habit);
        // Иконка и название (можно заменить на конкретную привычку)
        views.setTextViewText(R.id.widget_name, "Привычка");
        views.setImageViewResource(R.id.widget_icon, R.drawable.ic_launcher);

        SharedPreferences prefs = context.getSharedPreferences("habit_widget", Context.MODE_PRIVATE);
        String today = todayKey();
        boolean done = prefs.getBoolean("done_" + appWidgetId + "_" + today, false);
        views.setTextViewText(R.id.widget_status, done ? "✓" : "+");

        // При нажатии открываем приложение с флагом отметки
        Intent intent = new Intent(context, MainActivity.class);
        intent.putExtra("widget_habit_id", appWidgetId);
        PendingIntent pending = PendingIntent.getActivity(context, appWidgetId, intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        views.setOnClickPendingIntent(R.id.widget_root, pending);

        manager.updateAppWidget(appWidgetId, views);
    }

    private String todayKey() {
        java.util.Calendar c = java.util.Calendar.getInstance();
        return c.get(java.util.Calendar.YEAR) + "-" + (c.get(java.util.Calendar.MONTH) + 1) + "-" + c.get(java.util.Calendar.DAY_OF_MONTH);
    }
}
