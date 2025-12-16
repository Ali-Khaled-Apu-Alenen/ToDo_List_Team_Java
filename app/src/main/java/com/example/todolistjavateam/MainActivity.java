package com.example.todolistjavateam;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.Button; // <-- إضافة مهمة
import android.widget.LinearLayout;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
//        getSharedPreferences("tasks_prefs", MODE_PRIVATE).edit().clear().apply();
        super.onCreate(savedInstanceState);
         EdgeToEdge.enable(this); // يمكنك إزالة هذا السطر إذا سبب مشاكل أو الإبقاء عليه حسب تصميمك
        setContentView(R.layout.activity_main);

        Button addButton = findViewById(R.id.Add_button);
        addButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                Intent i = new Intent(MainActivity.this, AddTask.class);
                startActivity(i);
            }
        });


        RecyclerView recyclerView = findViewById(R.id.recycleView);
        LinearLayout layoutEmpty = findViewById(R.id.no_task_layout);

        List<Tasks_Items> taskList = getTasksFromSharedPrefs();

        if (taskList.isEmpty()) {
            layoutEmpty.setVisibility(View.VISIBLE);
            recyclerView.setVisibility(View.GONE);
        } else {
            layoutEmpty.setVisibility(View.GONE);
            recyclerView.setVisibility(View.VISIBLE);
            recyclerView.setLayoutManager(new LinearLayoutManager(this));
            recyclerView.setAdapter(new MyAdapter(getApplicationContext(), taskList));
        }
    }


    @Override
    protected void onResume() {
        super.onResume();

        RecyclerView recyclerView = findViewById(R.id.recycleView);
        LinearLayout layoutEmpty = findViewById(R.id.no_task_layout);
        List<Tasks_Items> taskList = getTasksFromSharedPrefs();

        if (taskList.isEmpty()) {
            layoutEmpty.setVisibility(View.VISIBLE);
            recyclerView.setVisibility(View.GONE);
        } else {
            layoutEmpty.setVisibility(View.GONE);
            recyclerView.setVisibility(View.VISIBLE);

            if (recyclerView.getAdapter() == null) {
                recyclerView.setLayoutManager(new LinearLayoutManager(this));
                recyclerView.setAdapter(new MyAdapter(getApplicationContext(), taskList));
            } else {
                ((MyAdapter) recyclerView.getAdapter()).updateTasks(taskList);
            }
        }
    }



    private List<Tasks_Items> getTasksFromSharedPrefs() {
        List<Tasks_Items> taskList = new ArrayList<>();
        SharedPreferences sp = getSharedPreferences("tasks_prefs", MODE_PRIVATE);
        Set<String> taskIds = sp.getStringSet("task_ids", new HashSet<>());

        if (taskIds != null) {
            for (String id : taskIds) {
                if (id != null) {
                    String title = sp.getString(id + "_title", "");
                    String details = sp.getString(id + "_details", "");
                    int priority = sp.getInt(id + "_priority", 3);
                    String date = sp.getString(id + "_date", "");

                    Tasks_Items task = new Tasks_Items(details, title, priority, date);
                    taskList.add(task);
                }
            }
        }
        return taskList;
    }



}
