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
public class AddTask extends AppCompatActivity {
    EditText title, details, date;
    Button b1,back;
    int count;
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

        b1.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String taskTitle=title.getText().toString();
                String taskDetails=details.getText().toString();
                String taskDate=date.getText().toString();
//                String taskCategory=category.getSelectedItem().toString();
                if(taskTitle.isEmpty()){
                    Toast.makeText(AddTask.this,"Please Enter Task Title",Toast.LENGTH_SHORT).show();
                    return;
                }
                SharedPreferences prefs=getSharedPreferences("MyPrefs",MODE_PRIVATE);
                SharedPreferences.Editor editor=prefs.edit();
                String task =
                            (count + 1) + " | " +
                            taskTitle+" | "+
                            taskDetails+" | "+
                            taskDate;

                    String oldTasks=prefs.getString("tasks","");
                    editor.putString("tasks",oldTasks+task+"\n");
                    count++;
                    editor.putInt("task_count", count);
                    editor.apply();

                    Toast.makeText(AddTask.this,"Task Saved Successfully",Toast.LENGTH_SHORT).show();
                    finish();



            }
        });

    }
}