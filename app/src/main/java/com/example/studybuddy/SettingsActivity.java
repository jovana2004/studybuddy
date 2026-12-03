package com.example.studybuddy;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class SettingsActivity extends AppCompatActivity {

    public static final String PREFS_NAME = "study_buddy_prefs";
    public static final String KEY_SESSION_DURATION = "session_duration";
    public static final int DEFAULT_DURATION = 25;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);

        EditText durationEditText = findViewById(R.id.edit_session_duration);
        Button saveButton = findViewById(R.id.button_save_settings);

        SharedPreferences sharedPref = getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        int duration = sharedPref.getInt(KEY_SESSION_DURATION, DEFAULT_DURATION);
        durationEditText.setText(String.valueOf(duration));

        saveButton.setOnClickListener(v -> {
            String text = durationEditText.getText().toString().trim();
            if (text.isEmpty()) {
                Toast.makeText(this, R.string.duration_error, Toast.LENGTH_SHORT).show();
                return;
            }
            int newDuration = Integer.parseInt(text);
            if (newDuration <= 0 || newDuration > 180) {
                Toast.makeText(this, R.string.duration_error, Toast.LENGTH_SHORT).show();
                return;
            }
            SharedPreferences.Editor editor = sharedPref.edit();
            editor.putInt(KEY_SESSION_DURATION, newDuration);
            editor.apply();
            Toast.makeText(this, R.string.settings_saved, Toast.LENGTH_SHORT).show();
            finish();
        });
    }
}