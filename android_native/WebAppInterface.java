package io.github.soroka52.habbitlocal;

import android.content.Context;
import android.webkit.JavascriptInterface;
import java.util.Calendar;

public class WebAppInterface {
    private Context context;

    public WebAppInterface(Context context) {
        this.context = context;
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
        NotificationScheduler.schedule(context, habitId, cal.getTimeInMillis(), habitName);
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
        NotificationScheduler.schedule(context, 9999, cal.getTimeInMillis(), "Общее напоминание");
    }
}
