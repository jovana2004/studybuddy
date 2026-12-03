package com.example.studybuddy.subject;

import android.app.AlertDialog;
import android.content.Context;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.studybuddy.R;
import com.example.studybuddy.db.Subject;

public class SubjectListFragment extends Fragment {

    public interface OnSubjectSelectedListener {
        void onSubjectSelected(long subjectId);
    }

    private OnSubjectSelectedListener callback;
    private SubjectViewModel viewModel;
    private SubjectAdapter adapter;

    @Override
    public void onAttach(@NonNull Context context) {
        super.onAttach(context);
        try {
            callback = (OnSubjectSelectedListener) context;
        } catch (ClassCastException e) {
            throw new ClassCastException(context
                    + " mora implementirati OnSubjectSelectedListener");
        }
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_subject_list, container, false);

        RecyclerView recyclerView = view.findViewById(R.id.recycler_subjects);
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        adapter = new SubjectAdapter(subject -> callback.onSubjectSelected(subject.getId()));
        recyclerView.setAdapter(adapter);

        Button addButton = view.findViewById(R.id.button_add_subject);
        addButton.setOnClickListener(v -> showAddSubjectDialog());

        viewModel = new ViewModelProvider(this).get(SubjectViewModel.class);
        viewModel.getAllSubjects().observe(getViewLifecycleOwner(),
                subjects -> adapter.setSubjects(subjects));

        return view;
    }

    private void showAddSubjectDialog() {
        View dialogView = LayoutInflater.from(getContext())
                .inflate(R.layout.dialog_add_subject, null);
        EditText nameEditText = dialogView.findViewById(R.id.edit_subject_name);

        new AlertDialog.Builder(requireContext())
                .setTitle(R.string.add_subject)
                .setView(dialogView)
                .setPositiveButton(R.string.add, (dialog, which) -> {
                    String name = nameEditText.getText().toString().trim();
                    if (!name.isEmpty()) {
                        viewModel.insert(new Subject(name));
                    } else {
                        Toast.makeText(getContext(),
                                R.string.empty_name_error, Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton(R.string.cancel, null)
                .show();
    }
}