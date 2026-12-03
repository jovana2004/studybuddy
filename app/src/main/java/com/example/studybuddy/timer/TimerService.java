package com.example.studybuddy.timer;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.Intent;
import android.os.Build;
import android.os.CountDownTimer;
import android.os.IBinder;

import androidx.annotation.Nullable;
import androidx.core.app.NotificationCompat;

import com.example.studybuddy.MainActivity;
import com.example.studybuddy.R;
import com.example.studybuddy.StudyRepository;
import com.example.studybuddy.db.StudySession;

import java.util.Locale;

public class TimerService extends Service {

    public static final String ACTION_TICK = "com.example.studybuddy.ACTION_TICK";
    public static final String ACTION_FINISHED = "com.example.studybuddy.ACTION_FINISHED";
    public static final String EXTRA_MILLIS_LEFT = "millis_left";
    public static final String EXTRA_SUBJECT_ID = "subject_id";
    public static final String EXTRA_SUBJECT_NAME = "subject_name";
    public static final String EXTRA_DURATION_MIN = "duration_min";

    private static final String CHANNEL_ID = "focus_session_channel";
    private static final int RUNNING_NOTIFICATION_ID = 1;
    private static final int FINISHED_NOTIFICATION_ID = 2;

    private CountDownTimer countDownTimer;

    @Override
    public void onCreate() {
        super.onCreate();
        createNotificationChannel();
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        final long subjectId = intent.getLongExtra(EXTRA_SUBJECT_ID, -1);
        final String subjectName = intent.getStringExtra(EXTRA_SUBJECT_NAME);
        final int durationMinutes = intent.getIntExtra(EXTRA_DURATION_MIN, 25);

        long durationMillis = durationMinutes * 60000L;

        startForeground(RUNNING_NOTIFICATION_ID,
                buildRunningNotification(subjectName, formatTime(durationMillis)));

        if (countDownTimer != null) {
            countDownTimer.cancel();
        }

        countDownTimer = new CountDownTimer(durationMillis, 1000) {
            @Override
            public void onTick(long millisUntilFinished) {
                Intent tickIntent = new Intent(ACTION_TICK);
                tickIntent.setPackage(getPackageName());
                tickIntent.putExtra(EXTRA_MILLIS_LEFT, millisUntilFinished);
                sendBroadcast(tickIntent);

                NotificationManager manager = getSystemService(NotificationManager.class);
                manager.notify(RUNNING_NOTIFICATION_ID,
                        buildRunningNotification(subjectName, formatTime(millisUntilFinished)));
            }

            @Override
            public void onFinish() {
                StudyRepository repository = new StudyRepository(getApplication());
                repository.insertSession(new StudySession(subjectId, durationMinutes,
                        System.currentTimeMillis()));

                showFinishedNotification(subjectName);

                Intent finishedIntent = new Intent(ACTION_FINISHED);
                finishedIntent.setPackage(getPackageName());
                sendBroadcast(finishedIntent);

                stopSelf();
            }
        }.start();

        return START_NOT_STICKY;
    }

    @Override
    public void onDestroy() {
        if (countDownTimer != null) {
            countDownTimer.cancel();
        }
        super.onDestroy();
    }

    @Nullable
    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }

    private void createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(CHANNEL_ID,
                    getString(R.string.notification_channel_name),
                    NotificationManager.IMPORTANCE_DEFAULT);
            NotificationManager manager = getSystemService(NotificationManager.class);
            manager.createNotificationChannel(channel);
        }
    }

    private Notification buildRunningNotification(String subjectName, String timeLeft) {
        Intent intent = new Intent(this, MainActivity.class);
        PendingIntent pendingIntent = PendingIntent.getActivity(this, 0, intent,
                PendingIntent.FLAG_IMMUTABLE);

        return new NotificationCompat.Builder(this, CHANNEL_ID)
                .setContentTitle(getString(R.string.session_in_progress, subjectName))
                .setContentText(getString(R.string.time_left, timeLeft))
                .setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
                .setContentIntent(pendingIntent)
                .setOnlyAlertOnce(true)
                .build();
    }

    private void showFinishedNotification(String subjectName) {
        Intent intent = new Intent(this, MainActivity.class);
        PendingIntent pendingIntent = PendingIntent.getActivity(this, 0, intent,
                PendingIntent.FLAG_IMMUTABLE);

        Notification notification = new NotificationCompat.Builder(this, CHANNEL_ID)
                .setContentTitle(getString(R.string.session_finished))
                .setContentText(getString(R.string.session_finished_text, subjectName))
                .setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
                .setContentIntent(pendingIntent)
                .setAutoCancel(true)
                .build();

        NotificationManager manager = getSystemService(NotificationManager.class);
        manager.notify(FINISHED_NOTIFICATION_ID, notification);
    }

    private String formatTime(long millis) {
        long totalSeconds = millis / 1000;
        return String.format(Locale.getDefault(), "%02d:%02d",
                totalSeconds / 60, totalSeconds % 60);
    }
}