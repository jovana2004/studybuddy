package com.example.studybuddy.subject;

import android.Manifest;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.example.studybuddy.R;
import com.example.studybuddy.SettingsActivity;
import com.example.studybuddy.timer.TimerService;

import java.util.Locale;

public class FocusSessionActivity extends AppCompatActivity {

    public static final String EXTRA_SUBJECT_ID = "com.example.studybuddy.SUBJECT_ID";
    public static final String EXTRA_SUBJECT_NAME = "com.example.studybuddy.SUBJECT_NAME";

    private static final int NOTIFICATION_PERMISSION_REQUEST = 100;

    private TextView timerTextView;
    private TextView statusTextView;
    private Button startButton;
    private Button cancelButton;

    private long subjectId;
    private String subjectName;
    private int durationMinutes;

    private final BroadcastReceiver timerReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            if (TimerService.ACTION_TICK.equals(intent.getAction())) {
                long millisLeft = intent.getLongExtra(TimerService.EXTRA_MILLIS_LEFT, 0);
                timerTextView.setText(formatTime(millisLeft));
            } else if (TimerService.ACTION_FINISHED.equals(intent.getAction())) {
                timerTextView.setText(formatTime(0));
                statusTextView.setText(R.string.session_finished);
                startButton.setEnabled(true);
                cancelButton.setEnabled(false);
            }
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_focus_session);

        subjectId = getIntent().getLongExtra(EXTRA_SUBJECT_ID, -1);
        subjectName = getIntent().getStringExtra(EXTRA_SUBJECT_NAME);

        TextView subjectTextView = findViewById(R.id.text_focus_subject);
        timerTextView = findViewById(R.id.text_timer);
        statusTextView = findViewById(R.id.text_session_status);
        startButton = findViewById(R.id.button_start_timer);
        cancelButton = findViewById(R.id.button_cancel_timer);

        subjectTextView.setText(subjectName);

        SharedPreferences sharedPref =
                getSharedPreferences(SettingsActivity.PREFS_NAME, Context.MODE_PRIVATE);
        durationMinutes = sharedPref.getInt(SettingsActivity.KEY_SESSION_DURATION,
                SettingsActivity.DEFAULT_DURATION);

        timerTextView.setText(formatTime(durationMinutes * 60000L));
        statusTextView.setText(R.string.session_ready);
        cancelButton.setEnabled(false);

        startButton.setOnClickListener(v -> checkPermissionAndStart());

        cancelButton.setOnClickListener(v -> {
            stopService(new Intent(this, TimerService.class));
            timerTextView.setText(formatTime(durationMinutes * 60000L));
            statusTextView.setText(R.string.session_cancelled);
            startButton.setEnabled(true);
            cancelButton.setEnabled(false);
        });
    }

    @Override
    protected void onStart() {
        super.onStart();
        IntentFilter filter = new IntentFilter();
        filter.addAction(TimerService.ACTION_TICK);
        filter.addAction(TimerService.ACTION_FINISHED);
        ContextCompat.registerReceiver(this, timerReceiver, filter,
                ContextCompat.RECEIVER_NOT_EXPORTED);
    }

    @Override
    protected void onStop() {
        super.onStop();
        unregisterReceiver(timerReceiver);
    }

    private void checkPermissionAndStart() {
        if (Build.VERSION.SDK_INT >= 33 && ContextCompat.checkSelfPermission(this,
                Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.POST_NOTIFICATIONS},
                    NOTIFICATION_PERMISSION_REQUEST);
        } else {
            startFocusSession();
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode,
                                           @NonNull String[] permissions,
                                           @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == NOTIFICATION_PERMISSION_REQUEST) {
            if (grantResults.length > 0
                    && grantResults[0] != PackageManager.PERMISSION_GRANTED) {
                Toast.makeText(this, R.string.notification_denied,
                        Toast.LENGTH_LONG).show();
            }
            startFocusSession();
        }
    }

    private void startFocusSession() {
        Intent serviceIntent = new Intent(this, TimerService.class);
        serviceIntent.putExtra(TimerService.EXTRA_SUBJECT_ID, subjectId);
        serviceIntent.putExtra(TimerService.EXTRA_SUBJECT_NAME, subjectName);
        serviceIntent.putExtra(TimerService.EXTRA_DURATION_MIN, durationMinutes);
        ContextCompat.startForegroundService(this, serviceIntent);

        statusTextView.setText(R.string.session_in_progress_status);
        startButton.setEnabled(false);
        cancelButton.setEnabled(true);
    }

    private String formatTime(long millis) {
        long totalSeconds = millis / 1000;
        long minutes = totalSeconds / 60;
        long seconds = totalSeconds % 60;
        return String.format(Locale.getDefault(), "%02d:%02d", minutes, seconds);
    }
}