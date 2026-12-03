package com.example.studybuddy.subject;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;

import com.example.studybuddy.R;

public class SubjectDetailActivity extends AppCompatActivity {

    public static final String EXTRA_SUBJECT_ID = "com.example.studybuddy.SUBJECT_ID";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_subject_detail);

        long subjectId = getIntent().getLongExtra(EXTRA_SUBJECT_ID, -1);

        if (savedInstanceState == null) {
            getSupportFragmentManager().beginTransaction()
                    .replace(R.id.detail_activity_container,
                            SubjectDetailFragment.newInstance(subjectId))
                    .commit();
        }
    }
}