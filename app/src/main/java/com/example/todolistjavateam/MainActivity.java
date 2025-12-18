package com.example.todolistjavateam;

import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

public class MainActivity extends AppCompatActivity implements MyAdapter.TaskDeleteListener {

    RecyclerView recyclerView;
    LinearLayout emptyStateLayout;
    Button addButton;
    Button addButtonEmptyState;
    TextView tasksRemainingTextView;
    MyAdapter adapter;
    List<Tasks_Items> taskList = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        Locale locale = new Locale("en");
        Locale.setDefault(locale);

        Configuration config = new Configuration();
        config.setLocale(locale);

        getResources().updateConfiguration(
                config,
                getResources().getDisplayMetrics()
        );

        AppCompatDelegate.setDefaultNightMode(
                AppCompatDelegate.MODE_NIGHT_NO
        );
        setContentView(R.layout.activity_main);
        recyclerView = findViewById(R.id.recyclerView);
        emptyStateLayout = findViewById(R.id.empty_state_layout);
        addButton = findViewById(R.id.Add_button);
        addButtonEmptyState = findViewById(R.id.Add_button_empty_state);
        tasksRemainingTextView = findViewById(R.id.tasks_remaining_text);

        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        adapter = new MyAdapter(this, taskList, this);
        recyclerView.setAdapter(adapter);

        addButton.setOnClickListener(v -> addTask());

        addButtonEmptyState.setOnClickListener(v -> addTask());
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadTasks();
    }

    public void addTask() {
        Intent i = new Intent(MainActivity.this, AddTask.class);
        startActivity(i);
    }

    private void updateRemainingTasksCount(int count) {
        String remainingText = count + " tasks remaining";
        tasksRemainingTextView.setText(remainingText);
    }

    private void loadTasks() {
        taskList.clear();
        SharedPreferences sharedPreferences = getSharedPreferences("tasks_prefs", MODE_PRIVATE);
        Set<String> taskIds = sharedPreferences.getStringSet("task_ids", new HashSet<>());

        int remainingTasksCount = 0;

        if (taskIds.isEmpty()) {
            recyclerView.setVisibility(View.GONE);
            addButton.setVisibility(View.GONE);
            emptyStateLayout.setVisibility(View.VISIBLE);
        } else {
            recyclerView.setVisibility(View.VISIBLE);
            addButton.setVisibility(View.VISIBLE);
            emptyStateLayout.setVisibility(View.GONE);

            for (String id : taskIds) {
                String title = sharedPreferences.getString(id + "_title", "No Title");
                int priority = sharedPreferences.getInt(id + "_priority", 3);
                String details = sharedPreferences.getString(id + "_details", "No Details");
                String date = sharedPreferences.getString(id + "_date", "No Date");
                boolean isCompleted = sharedPreferences.getBoolean(id + "_completed", false);

                Tasks_Items task = new Tasks_Items(id, details, title, priority, date, isCompleted);
                taskList.add(task);

                if (!isCompleted) {
                    remainingTasksCount++;
                }
            }

            Collections.sort(taskList, new Comparator<Tasks_Items>() {
                @Override
                public int compare(Tasks_Items t1, Tasks_Items t2) {
                    if (t1.isCompleted() != t2.isCompleted()) {
                        return t1.isCompleted() ? 1 : -1;
                    }
                    return Integer.compare(t1.getTask_priority_value(), t2.getTask_priority_value());
                }
            });
        }

        updateRemainingTasksCount(remainingTasksCount);
        adapter.notifyDataSetChanged();
    }

    @Override
    public void onDeleteTask(String taskId, int position) {
        SharedPreferences sharedPreferences = getSharedPreferences("tasks_prefs", MODE_PRIVATE);
        SharedPreferences.Editor editor = sharedPreferences.edit();

        editor.remove(taskId + "_title");
        editor.remove(taskId + "_priority");
        editor.remove(taskId + "_details");
        editor.remove(taskId + "_date");
        editor.remove(taskId + "_completed");

        Set<String> currentTaskIds = sharedPreferences.getStringSet("task_ids", new HashSet<>());
        Set<String> newtaskIds = new HashSet<>(currentTaskIds);
        newtaskIds.remove(taskId);
        editor.putStringSet("task_ids", newtaskIds);

        editor.apply();

        // يجب تحديث العداد قبل إزالة العنصر أو استدعاء loadTasks()
        boolean wasCompleted = taskList.get(position).isCompleted();

        taskList.remove(position);
        adapter.notifyItemRemoved(position);
        adapter.notifyItemRangeChanged(position, taskList.size());

        Toast.makeText(this, "Task Deleted", Toast.LENGTH_SHORT).show();

        if (taskList.isEmpty()) {
            recyclerView.setVisibility(View.GONE);
            addButton.setVisibility(View.GONE);
            emptyStateLayout.setVisibility(View.VISIBLE);
        }

        if (!wasCompleted) {
            int currentRemaining = Integer.parseInt(tasksRemainingTextView.getText().toString().split(" ")[0]);
            updateRemainingTasksCount(currentRemaining - 1);
        }
    }

    @Override
    public void onTaskStatusChanged(boolean isCompleted) {
        // يتم استدعاء هذه الدالة عند تغيير حالة CheckBox
        int currentRemaining = Integer.parseInt(tasksRemainingTextView.getText().toString().split(" ")[0]);

        if (isCompleted) {
            updateRemainingTasksCount(currentRemaining - 1);
        } else {
            // المهمة أصبحت غير مكتملة، زيادة العداد
            updateRemainingTasksCount(currentRemaining + 1);
        }
    }
}