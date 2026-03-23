package com.example.reminder_assignment;

import android.content.Context;
import androidx.annotation.NonNull;
import androidx.work.Worker;
import androidx.work.WorkerParameters;
import java.util.List;

public class ReminderWorker extends Worker {

    public ReminderWorker(@NonNull Context context, @NonNull WorkerParameters workerParams) {
        super(context, workerParams);
    }

    @NonNull
    @Override
    public Result doWork() {
        DBHelper dbHelper = new DBHelper(getApplicationContext());
        List<ReminderModel> reminders = dbHelper.getAllReminders();

        if (!reminders.isEmpty()) {
            // Notification message: "Alert: You have a pending reminder" because last digit of roll 46 is 6
            NotificationHelper.showNotification(
                    getApplicationContext(),
                    "Smart Reminder",
                    "Alert: You have a pending reminder"
            );
        }

        return Result.success();
    }
}
