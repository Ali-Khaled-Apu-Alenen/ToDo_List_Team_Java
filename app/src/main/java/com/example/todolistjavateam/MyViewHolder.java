package com.example.todolistjavateam;

import android.graphics.drawable.GradientDrawable;
import android.text.Layout;
import android.view.View;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

public class MyViewHolder extends RecyclerView.ViewHolder {
    TextView title,details;
    ImageButton remove;
    View priority;

    public MyViewHolder(@NonNull View itemView) {
        super(itemView);
        title=itemView.findViewById(R.id.item_title);
        details=itemView.findViewById(R.id.item_details);
        remove=itemView.findViewById(R.id.remove_button);
        priority=itemView.findViewById(R.id.priorityDot);


    }
}
