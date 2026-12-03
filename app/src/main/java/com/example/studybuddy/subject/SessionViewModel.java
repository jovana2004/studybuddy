package com.example.studybuddy.subject;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;

import com.example.studybuddy.StudyRepository;
import com.example.studybuddy.db.StudySession;
import com.example.studybuddy.db.Subject;

import java.util.List;

public class SessionViewModel extends AndroidViewModel {

    private final StudyRepository repository;

    public SessionViewModel(@NonNull Application application) {
        super(application);
        repository = new StudyRepository(application);
    }

    public LiveData<Subject> getSubject(long id) {
        return repository.getSubject(id);
    }

    public LiveData<List<StudySession>> getSessions(long subjectId) {
        return repository.getSessionsForSubject(subjectId);
    }

    public LiveData<Integer> getTotalMinutes(long subjectId) {
        return repository.getTotalMinutes(subjectId);
    }

    public void deleteSubject(Subject subject) {
        repository.deleteSubject(subject);
    }
}