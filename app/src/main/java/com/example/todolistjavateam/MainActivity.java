package com.example.todolistjavateam;

import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.app.AlarmManager;
import android.app.AlertDialog;
import android.content.Context;
import android.os.Build;
import android.provider.Settings;
import android.content.pm.PackageManager;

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
        checkReminderPermissions();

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
        int currentRemaining = Integer.parseInt(tasksRemainingTextView.getText().toString().split(" ")[0]);

        if (isCompleted) {
            updateRemainingTasksCount(currentRemaining - 1);
        } else {
            updateRemainingTasksCount(currentRemaining + 1);
        }
    }
    private void checkReminderPermissions() {

        boolean notificationsEnabled = true;
        boolean exactAlarmAllowed = true;

        // Check notification permission (Android 13+)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS)
                    != PackageManager.PERMISSION_GRANTED) {
                notificationsEnabled = false;
            }
        }

        // Check exact alarm permission (Android 12+)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            AlarmManager alarmManager = (AlarmManager) getSystemService(Context.ALARM_SERVICE);
            if (alarmManager != null && !alarmManager.canScheduleExactAlarms()) {
                exactAlarmAllowed = false;
            }
        }

        if (!notificationsEnabled || !exactAlarmAllowed) {
            showReminderPermissionDialog();
        }
    }
    private void showReminderPermissionDialog() {

        new AlertDialog.Builder(this)
                .setTitle("Enable Reminder Notifications")
                .setMessage("To receive task reminders on time, please enable notifications and exact alarm permission.")
                .setCancelable(false)
                .setPositiveButton("Go to Settings", (dialog, which) -> openReminderSettings())
                .setNegativeButton("Cancel", null)
                .show();
    }
    private void openReminderSettings() {

        // Open notification settings
        Intent intent;

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            intent = new Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS);
            intent.putExtra(Settings.EXTRA_APP_PACKAGE, getPackageName());
        } else {
            intent = new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS);
            intent.setData(android.net.Uri.parse("package:" + getPackageName()));
        }

        startActivity(intent);

        // Open exact alarm settings (Android 12+)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            Intent alarmIntent = new Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM);
            startActivity(alarmIntent);
        }
    }

}