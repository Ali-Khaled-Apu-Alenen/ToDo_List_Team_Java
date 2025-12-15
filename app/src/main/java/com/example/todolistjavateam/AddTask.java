package com.example.todolistjavateam;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.content.Intent;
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
    Spinner category;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_task);
        title=findViewById(R.id.enter_Text);
        details=findViewById(R.id.enter_details);
        category=findViewById(R.id.spinner);
        date=findViewById(R.id.editTextDate);

        EdgeToEdge.enable(this);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
    }
    public void backBotton(View v) {
        Intent i = new Intent(AddTask.this, MainActivity.class);
        startActivity(i);

    }
    public void saveTask(View v){
        String taskTitle=title.getText().toString();
        String taskDetails=details.getText().toString().trim();
        String taskDate=date.getText().toString().trim();
        String taskCategory=category.getSelectedItem().toString().trim();
        if(taskTitle.isEmpty()){
            Toast.makeText(this,"Please Enter Task Title",Toast.LENGTH_SHORT).show();
            return;
        }
        SharedPreferences prefs=getSharedPreferences("MyPrefs",MODE_PRIVATE);
        SharedPreferences.Editor editor=prefs.edit();
        String task =
                taskTitle+" | "+
                taskDetails+" | "+
                taskCategory+" | "+
                taskDate;

        String oldTasks=prefs.getString("tasks","");
        editor.putString("tasks",oldTasks+task+"\n");
        editor.apply();

        Toast.makeText(this,"Task Saved Successfully",Toast.LENGTH_SHORT).show();
        finish();





    }

}