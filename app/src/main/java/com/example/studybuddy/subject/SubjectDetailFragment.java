package com.example.studybuddy.subject;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.studybuddy.R;
import com.example.studybuddy.db.Subject;

public class SubjectDetailFragment extends Fragment {

    private static final String ARG_SUBJECT_ID = "subject_id";

    private SessionViewModel viewModel;
    private Subject currentSubject;

    public static SubjectDetailFragment newInstance(long subjectId) {
        SubjectDetailFragment fragment = new SubjectDetailFragment();
        Bundle args = new Bundle();
        args.putLong(ARG_SUBJECT_ID, subjectId);
        fragment.setArguments(args);
        return fragment;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_subject_detail, container, false);

        long subjectId = getArguments() != null
                ? getArguments().getLong(ARG_SUBJECT_ID, -1) : -1;

        TextView nameTextView = view.findViewById(R.id.text_subject_name);
        TextView totalTextView = view.findViewById(R.id.text_total_time);
        Button startButton = view.findViewById(R.id.button_start_session);
        Button deleteButton = view.findViewById(R.id.button_delete_subject);

        RecyclerView recyclerView = view.findViewById(R.id.recycler_sessions);
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        SessionAdapter adapter = new SessionAdapter();
        recyclerView.setAdapter(adapter);

        viewModel = new ViewModelProvider(this).get(SessionViewModel.class);

        viewModel.getSubject(subjectId).observe(getViewLifecycleOwner(), subject -> {
            currentSubject = subject;
            if (subject != null) {
                nameTextView.setText(subject.getName());
            }
        });

        viewModel.getTotalMinutes(subjectId).observe(getViewLifecycleOwner(), total ->
                totalTextView.setText(getString(R.string.total_time,
                        total == null ? 0 : total)));

        viewModel.getSessions(subjectId).observe(getViewLifecycleOwner(),
                adapter::setSessions);

        startButton.setOnClickListener(v -> {
            if (currentSubject != null) {
                Intent intent = new Intent(getActivity(), FocusSessionActivity.class);
                intent.putExtra(FocusSessionActivity.EXTRA_SUBJECT_ID, currentSubject.getId());
                intent.putExtra(FocusSessionActivity.EXTRA_SUBJECT_NAME, currentSubject.getName());
                startActivity(intent);
            }
        });

        deleteButton.setOnClickListener(v -> {
            if (currentSubject != null) {
                viewModel.deleteSubject(currentSubject);
                if (getActivity() instanceof SubjectDetailActivity) {
                    getActivity().finish();
                } else {
                    getParentFragmentManager().beginTransaction()
                            .remove(this).commit();
                }
            }
        });

        return view;
    }
}