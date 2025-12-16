package com.example.todolistjavateam;

import android.app.DatePickerDialog;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;

public class AddTask extends AppCompatActivity {
    EditText title, details, date;
    Button b1, periority1, periority2, periority3, back;
    int per = 1;
    final Calendar myCalendar = Calendar.getInstance();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_task);
        title = findViewById(R.id.enter_Text);
        details = findViewById(R.id.enter_details);
        date = findViewById(R.id.editTextDate);
        b1 = findViewById(R.id.save_bottun);
        back = findViewById(R.id.backButton);
        periority1 = findViewById(R.id.low_periority_button);
        periority2 = findViewById(R.id.Medium_periority_button);
        periority3 = findViewById(R.id.btnHigh);

        EdgeToEdge.enable(this);

        setPriorityButtonState(periority3, true);

        back.setOnClickListener(v -> finish());

        // 1. تعريف DatePickerDialog
        DatePickerDialog.OnDateSetListener dateSetListener = (view, year, monthOfYear, dayOfMonth) -> {
            myCalendar.set(Calendar.YEAR, year);
            myCalendar.set(Calendar.MONTH, monthOfYear);
            myCalendar.set(Calendar.DAY_OF_MONTH, dayOfMonth);
            updateLabel();
        };

        // 2. تفعيل منتقي التاريخ عند الضغط على حقل التاريخ
        date.setOnClickListener(v -> {
            new DatePickerDialog(AddTask.this, dateSetListener, myCalendar
                    .get(Calendar.YEAR), myCalendar.get(Calendar.MONTH),
                    myCalendar.get(Calendar.DAY_OF_MONTH)).show();
        });


        periority1.setOnClickListener(v -> {
            per = 3;
            setPriorityButtonState(periority1, true);
            setPriorityButtonState(periority2, false);
            setPriorityButtonState(periority3, false);
            Toast.makeText(AddTask.this, "Priority: Low", Toast.LENGTH_SHORT).show();
        });
        periority2.setOnClickListener(v -> {
            per = 2;
            setPriorityButtonState(periority1, false);
            setPriorityButtonState(periority2, true);
            setPriorityButtonState(periority3, false);
            Toast.makeText(AddTask.this, "Priority: Medium", Toast.LENGTH_SHORT).show();
        });
        periority3.setOnClickListener(v -> {
            per = 1;
            setPriorityButtonState(periority1, false);
            setPriorityButtonState(periority2, false);
            setPriorityButtonState(periority3, true);
            Toast.makeText(AddTask.this, "Priority: High", Toast.LENGTH_SHORT).show();
        });

        b1.setOnClickListener(v -> {
            String taskTitle = title.getText().toString().trim();
            String taskDetails = details.getText().toString();
            String taskDate = date.getText().toString();

            if(taskTitle.isEmpty()){
                Toast.makeText(AddTask.this, "Please Enter Task Title", Toast.LENGTH_SHORT).show();
            } else {
                SharedPreferences sharedPreferences = getSharedPreferences("tasks_prefs", MODE_PRIVATE);
                SharedPreferences.Editor editor = sharedPreferences.edit();

                Set<String> currentTaskIds = sharedPreferences.getStringSet("task_ids", new HashSet<>());
                Set<String> newtaskIds = new HashSet<>(currentTaskIds);

                String newTaskId = "task_" + System.currentTimeMillis();
                newtaskIds.add(newTaskId);

                editor.putString(newTaskId + "_title", taskTitle);
                editor.putInt(newTaskId + "_priority", per);
                editor.putString(newTaskId + "_details", taskDetails);
                editor.putString(newTaskId + "_date", taskDate);
                editor.putStringSet("task_ids", newtaskIds);
                editor.putBoolean(newTaskId + "_completed", false);

                editor.apply();
                Toast.makeText(AddTask.this, "Task Saved Successfully", Toast.LENGTH_SHORT).show();
                finish();
            }
        });
    }

    // دالة لتحديث حقل التاريخ بالتنسيق المطلوب
    private void updateLabel() {
        String myFormat = "dd/MM/yyyy"; // يمكنك تغيير التنسيق حسب الرغبة (مثلاً: MM/dd/yyyy)
        SimpleDateFormat sdf = new SimpleDateFormat(myFormat, Locale.US);
        date.setText(sdf.format(myCalendar.getTime()));
    }

    private void setPriorityButtonState(Button button, boolean isSelected) {
        if (isSelected) {
            button.setTextColor(ContextCompat.getColor(this, android.R.color.white));
            button.setAlpha(1.0f);
        } else {
            button.setTextColor(ContextCompat.getColor(this, android.R.color.black));
            button.setAlpha(0.5f);
        }
    }
}