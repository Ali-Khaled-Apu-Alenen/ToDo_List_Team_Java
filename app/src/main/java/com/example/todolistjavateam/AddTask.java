package com.example.todolistjavateam;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.content.Intent;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;
import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

public class AddTask extends AppCompatActivity {
    EditText title, details, date;
    Button b1,periority1,periority2,periority3,back;
    int count;
    int per=1;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_task);
        title=findViewById(R.id.enter_Text);
        details=findViewById(R.id.enter_details);
//        category=findViewById(R.id.spinner);
        date=findViewById(R.id.editTextDate);
        b1=findViewById(R.id.save_bottun);
        back=findViewById(R.id.backButton);
        periority1=findViewById(R.id.low_periority_button);
        periority2=findViewById(R.id.Medium_periority_button);
        periority3=findViewById(R.id.btnHigh);
        SharedPreferences prefs = getSharedPreferences("MyPrefs", MODE_PRIVATE);
        count = prefs.getInt("task_count", 0);

        EdgeToEdge.enable(this);
        back.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent i = new Intent(AddTask.this, MainActivity.class);
                startActivity(i);
            }
        });
        periority1.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                per=1;
            }
        });
        periority2.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                per=2;
            }
        });
        periority3.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                per=3;
            }
        });
        b1.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String taskTitle=title.getText().toString();
                String taskDetails=details.getText().toString();
                String taskDate=date.getText().toString();
//                String taskCategory=category.getSelectedItem().toString();
                if(taskTitle.isEmpty()){
                    Toast.makeText(AddTask.this,"Please Enter Task Title",Toast.LENGTH_SHORT).show();

                }
               else{
                    SharedPreferences sharedPreferences =
                            getSharedPreferences("tasks_prefs", MODE_PRIVATE);

                    SharedPreferences.Editor editor = sharedPreferences.edit();
                    Set<String> currentTaskIds = sharedPreferences.getStringSet("task_ids", new HashSet<>());
                    Set<String> newtaskIds = new HashSet<>(currentTaskIds);

// 3. أنشئ ID فريدًا للمهمة الجديدة (باستخدام الوقت الحالي مثلاً)
                    String newTaskId = "task_" + System.currentTimeMillis();

// 4. أضف الـ ID الجديد إلى المجموعة
                    newtaskIds.add(newTaskId);


                    editor.putString(newTaskId + "_title", taskTitle);
                    editor.putInt(newTaskId + "_priority", per);
                    editor.putString(newTaskId + "_details", taskDetails);
                    editor.putString(newTaskId+"_date",taskDate);
                    editor.putStringSet("task_ids", newtaskIds);
                    editor.apply();
                    finish();
// مهم جدًا
                }

            }
        });

    }
}