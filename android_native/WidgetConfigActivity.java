package io.github.soroka52.habbitlocal;

import android.app.Activity;
import android.appwidget.AppWidgetManager;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import org.json.JSONArray;
import org.json.JSONObject;

public class WidgetConfigActivity extends Activity {
    private int appWidgetId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setResult(RESULT_CANCELED);
        appWidgetId = getIntent().getIntExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, -1);
        if (appWidgetId == -1) {
            finish();
            return;
        }

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(Color.parseColor("#121214"));
        root.setPadding(40, 48, 40, 32);

        TextView title = new TextView(this);
        title.setText("Выбери привычку для виджета");
        title.setTextColor(Color.WHITE);
        title.setTextSize(20);
        title.setGravity(Gravity.CENTER);
        title.setPadding(0, 0, 0, 28);
        root.addView(title);

        ScrollView scroll = new ScrollView(this);
        LinearLayout list = new LinearLayout(this);
        list.setOrientation(LinearLayout.VERTICAL);
        scroll.addView(list);

        SharedPreferences prefs = getSharedPreferences("habit_widget", Context.MODE_PRIVATE);
        String json = prefs.getString("habits_json", "[]");

        try {
            JSONArray arr = new JSONArray(json);
            if (arr.length() == 0) {
                TextView empty = new TextView(this);
                empty.setText("Сначала создай привычку в приложении, потом добавь виджет.");
                empty.setTextColor(Color.parseColor("#A1A1AA"));
                empty.setTextSize(15);
                empty.setGravity(Gravity.CENTER);
                list.addView(empty);
            } else {
                for (int i = 0; i < arr.length(); i++) {
                    JSONObject h = arr.getJSONObject(i);
                    long id = h.optLong("id");
                    String icon = h.optString("icon", "🎯");
                    String name = h.optString("name", "Привычка");
                    String colorHex = h.optString("colorHex", "#3b82f6");

                    Button btn = new Button(this);
                    btn.setText(icon + "   " + name);
                    btn.setAllCaps(false);
                    btn.setTextColor(Color.WHITE);
                    btn.setTextSize(17);
                    btn.setGravity(Gravity.START | Gravity.CENTER_VERTICAL);
                    btn.setPadding(36, 28, 36, 28);
                    try { btn.setBackgroundColor(Color.parseColor(colorHex)); btn.getBackground().setAlpha(70); } catch (Exception e) {}
                    LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                    lp.setMargins(0, 0, 0, 20);
                    btn.setLayoutParams(lp);

                    final long habitId = id;
                    btn.setOnClickListener(v -> selectHabit(habitId));
                    list.addView(btn);
                }
            }
        } catch (Exception e) {
            TextView err = new TextView(this);
            err.setText("Ошибка чтения привычек");
            err.setTextColor(Color.RED);
            list.addView(err);
        }

        root.addView(scroll, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));

        Button cancel = new Button(this);
        cancel.setText("Отмена");
        cancel.setTextColor(Color.parseColor("#EF4444"));
        cancel.setBackgroundColor(Color.parseColor("#27272A"));
        cancel.setOnClickListener(v -> finish());
        root.addView(cancel, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        setContentView(root);
    }

    private void selectHabit(long habitId) {
        SharedPreferences cfg = getSharedPreferences("widget_config", Context.MODE_PRIVATE);
        cfg.edit().putLong("habit_" + appWidgetId, habitId).apply();

        AppWidgetManager manager = AppWidgetManager.getInstance(this);
        HabitWidgetProvider.updateSingleWidget(this, manager, appWidgetId);

        Intent result = new Intent();
        result.putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, appWidgetId);
        setResult(RESULT_OK, result);
        finish();
    }
}
