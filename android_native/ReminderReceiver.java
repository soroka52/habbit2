package io.github.soroka52.habbitlocal;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import androidx.core.app.NotificationCompat;

import java.util.Calendar;

public class ReminderReceiver extends BroadcastReceiver {
    @Override
    public void onReceive(Context context, Intent intent) {
        String habitName = intent.getStringExtra("habit_name");
        if (habitName == null) habitName = "Привычка";
        int alarmId = intent.getIntExtra("alarm_id", 0);
        int hour = intent.getIntExtra("hour", 9);
        int minute = intent.getIntExtra("minute", 0);

        NotificationManager nm = (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);
        String channelId = "habit_reminder";
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                    channelId, "Напоминания о привычках", NotificationManager.IMPORTANCE_HIGH);
            nm.createNotificationChannel(channel);
        }

        Intent openApp = new Intent(context, MainActivity.class);
        PendingIntent pi = PendingIntent.getActivity(context, alarmId, openApp,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

        NotificationCompat.Builder builder = new NotificationCompat.Builder(context, channelId)
                .setSmallIcon(R.drawable.ic_launcher)
                .setContentTitle("Пора выполнить: " + habitName)
                .setContentText("Нажми, чтобы отметить привычку")
                .setContentIntent(pi)
                .setAutoCancel(true);

        nm.notify(alarmId, builder.build());

        // Перепланировать на следующий день
        Calendar next = Calendar.getInstance();
        next.set(Calendar.HOUR_OF_DAY, hour);
        next.set(Calendar.MINUTE, minute);
        next.set(Calendar.SECOND, 0);
        next.add(Calendar.DAY_OF_YEAR, 1);
        NotificationScheduler.schedule(context, alarmId, next.getTimeInMillis(), habitName, hour, minute);
    }
}
