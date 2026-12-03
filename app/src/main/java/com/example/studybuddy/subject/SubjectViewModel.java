package com.example.studybuddy.subject;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;

import com.example.studybuddy.StudyRepository;
import com.example.studybuddy.db.Subject;

import java.util.List;

public class SubjectViewModel extends AndroidViewModel {

    private final StudyRepository repository;
    private final LiveData<List<Subject>> allSubjects;

    public SubjectViewModel(@NonNull Application application) {
        super(application);
        repository = new StudyRepository(application);
        allSubjects = repository.getAllSubjects();
    }

    public LiveData<List<Subject>> getAllSubjects() {
        return allSubjects;
    }

    public void insert(Subject subject) {
        repository.insertSubject(subject);
    }
}