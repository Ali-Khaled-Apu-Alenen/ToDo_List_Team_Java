package com.example.todolistjavateam;

import android.view.View;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.CheckBox;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

public class MyViewHolder extends RecyclerView.ViewHolder {
    TextView title, details, date;
    ImageButton remove;
    CheckBox isCompletedCheckBox;

    View priority;


    public MyViewHolder(@NonNull View itemView) {
        super(itemView);
        title = itemView.findViewById(R.id.item_title);
        details = itemView.findViewById(R.id.item_description);
        date = itemView.findViewById(R.id.item_date); //
        remove = itemView.findViewById(R.id.remove_button);
        priority = itemView.findViewById(R.id.priorityDot);
        isCompletedCheckBox = itemView.findViewById(R.id.radioButton);


    }
}