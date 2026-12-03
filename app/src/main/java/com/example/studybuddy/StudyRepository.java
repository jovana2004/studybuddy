package com.example.studybuddy;

import android.app.Application;

import androidx.lifecycle.LiveData;

import com.example.studybuddy.db.AppDatabase;
import com.example.studybuddy.db.SessionDAO;
import com.example.studybuddy.db.StudySession;
import com.example.studybuddy.db.Subject;
import com.example.studybuddy.db.SubjectDAO;

import java.util.List;

public class StudyRepository {

    private final SubjectDAO subjectDao;
    private final SessionDAO sessionDao;
    private final LiveData<List<Subject>> allSubjects;

    public StudyRepository(Application application) {
        AppDatabase db = AppDatabase.getDatabase(application);
        subjectDao = db.subjectDao();
        sessionDao = db.sessionDao();
        allSubjects = subjectDao.getAllSubjects();
    }

    public LiveData<List<Subject>> getAllSubjects() {
        return allSubjects;
    }

    public LiveData<Subject> getSubject(long id) {
        return subjectDao.getSubjectById(id);
    }

    public LiveData<List<StudySession>> getSessionsForSubject(long subjectId) {
        return sessionDao.getSessionsForSubject(subjectId);
    }

    public LiveData<Integer> getTotalMinutes(long subjectId) {
        return sessionDao.getTotalMinutes(subjectId);
    }

    public void insertSubject(Subject subject) {
        AppDatabase.databaseWriteExecutor.execute(() -> subjectDao.insert(subject));
    }

    public void deleteSubject(Subject subject) {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            sessionDao.deleteSessionsForSubject(subject.getId());
            subjectDao.delete(subject);
        });
    }

    public void insertSession(StudySession session) {
        AppDatabase.databaseWriteExecutor.execute(() -> sessionDao.insert(session));
    }
}