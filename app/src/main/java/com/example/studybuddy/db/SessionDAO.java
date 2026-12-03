package com.example.studybuddy.db;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;

import java.util.List;

@Dao
public interface SessionDAO {

    @Insert
    void insert(StudySession session);

    @Query("SELECT * FROM study_sessions WHERE subjectId = :subjectId ORDER BY timestamp DESC")
    LiveData<List<StudySession>> getSessionsForSubject(long subjectId);

    @Query("SELECT SUM(durationMinutes) FROM study_sessions WHERE subjectId = :subjectId")
    LiveData<Integer> getTotalMinutes(long subjectId);

    @Query("DELETE FROM study_sessions WHERE subjectId = :subjectId")
    void deleteSessionsForSubject(long subjectId);
}