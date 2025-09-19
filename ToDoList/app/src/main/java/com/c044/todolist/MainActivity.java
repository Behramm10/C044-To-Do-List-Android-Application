package com.c044.todolist;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.ItemTouchHelper;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class MainActivity extends AppCompatActivity {

    private DatabaseReference database;
    private TaskAdapter taskAdapter;
    private RecyclerView recyclerView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Initialize Firebase Database reference to the "tasks" node
        database = FirebaseDatabase.getInstance().getReference("tasks");

        recyclerView = findViewById(R.id.recyclerView);
        FloatingActionButton fab = findViewById(R.id.fabAddTask);

        setupRecyclerView();
        setupSwipeToDelete();

        fab.setOnClickListener(view -> showAddOrUpdateDialog(null));

        // Start listening for data changes from Firebase
        fetchAndListenForTasks();
    }

    private void setupRecyclerView() {
        taskAdapter = new TaskAdapter(task -> showAddOrUpdateDialog(task));
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(taskAdapter);
    }

    private void fetchAndListenForTasks() {
        database.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                List<Task> tasks = new ArrayList<>();
                for (DataSnapshot dataSnapshot : snapshot.getChildren()) {
                    Task task = dataSnapshot.getValue(Task.class);
                    if (task != null) {
                        tasks.add(task);
                    }
                }
                sortAndSubmitList(tasks);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(MainActivity.this, "Failed to load tasks.", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void sortAndSubmitList(List<Task> tasks) {
        Map<String, Integer> priorityOrder = new HashMap<>();
        priorityOrder.put("High", 1);
        priorityOrder.put("Medium", 2);
        priorityOrder.put("Low", 3);

        Collections.sort(tasks, (t1, t2) -> {
            Integer p1 = priorityOrder.get(t1.getPriority());
            Integer p2 = priorityOrder.get(t2.getPriority());
            if (p1 == null) p1 = Integer.MAX_VALUE;
            if (p2 == null) p2 = Integer.MAX_VALUE;
            return p1.compareTo(p2);
        });

        taskAdapter.submitList(tasks);
    }

    private void showAddOrUpdateDialog(final Task taskToUpdate) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        View dialogView = getLayoutInflater().inflate(R.layout.dialog_add_update_task, null);
        builder.setView(dialogView);

        final EditText etTaskDescription = dialogView.findViewById(R.id.etTaskDescription);
        final Spinner spinnerPriority = dialogView.findViewById(R.id.spinnerPriority);

        ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(this,
                R.array.priorities, android.R.layout.simple_spinner_item);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerPriority.setAdapter(adapter);

        builder.setTitle((taskToUpdate == null) ? "Add New Task" : "Update Task");

        if (taskToUpdate != null) {
            etTaskDescription.setText(taskToUpdate.getDescription());
            spinnerPriority.setSelection(adapter.getPosition(taskToUpdate.getPriority()));
        }

        builder.setPositiveButton((taskToUpdate == null) ? "Add" : "Update", (dialog, which) -> {
            String description = etTaskDescription.getText().toString().trim();
            String priority = spinnerPriority.getSelectedItem().toString();

            if (description.isEmpty()) {
                Toast.makeText(this, "Description cannot be empty", Toast.LENGTH_SHORT).show();
                return;
            }

            if (taskToUpdate == null) {
                // Add new task to Firebase
                String taskId = database.push().getKey();
                Task newTask = new Task(taskId, description, priority);
                if (taskId != null) {
                    database.child(taskId).setValue(newTask);
                    Toast.makeText(this, "Task Added", Toast.LENGTH_SHORT).show();
                }
            } else {
                // Update existing task in Firebase
                Task updatedTask = new Task(taskToUpdate.getId(), description, priority);
                database.child(taskToUpdate.getId()).setValue(updatedTask);
                Toast.makeText(this, "Task Updated", Toast.LENGTH_SHORT).show();
            }
        });

        builder.setNegativeButton("Cancel", null);
        builder.create().show();
    }

    private void setupSwipeToDelete() {
        new ItemTouchHelper(new ItemTouchHelper.SimpleCallback(0, ItemTouchHelper.LEFT | ItemTouchHelper.RIGHT) {
            @Override
            public boolean onMove(@NonNull RecyclerView recyclerView, @NonNull RecyclerView.ViewHolder viewHolder, @NonNull RecyclerView.ViewHolder target) {
                return false;
            }

            @Override
            public void onSwiped(@NonNull RecyclerView.ViewHolder viewHolder, int direction) {
                int position = viewHolder.getAdapterPosition();
                Task taskToDelete = taskAdapter.getTaskAt(position);

                // Remove task from Firebase
                database.child(taskToDelete.getId()).removeValue()
                        .addOnSuccessListener(aVoid -> Toast.makeText(MainActivity.this, "Task Deleted", Toast.LENGTH_SHORT).show())
                        .addOnFailureListener(e -> Toast.makeText(MainActivity.this, "Failed to delete task", Toast.LENGTH_SHORT).show());
            }
        }).attachToRecyclerView(recyclerView);
    }
}