package com.example.todolistjavateam;

import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class MyAdapter extends RecyclerView.Adapter<MyViewHolder> {
    Context context;
    List<Tasks_Items>items;

    public MyAdapter(Context context, List<Tasks_Items> items) {
        this.context = context;
        this.items = items;
    }
    public void updateTasks(List<Tasks_Items> newTasks) {
        this.items.clear();
        this.items.addAll(newTasks);
        notifyDataSetChanged();
    }
    @NonNull
    @Override
    public MyViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new MyViewHolder(LayoutInflater.from(context).inflate(R.layout.tasks_layout,parent,false));
    }

    @Override
    public void onBindViewHolder(@NonNull MyViewHolder holder, int position) {
    holder.title.setText(items.get(position).getTask_title());
    holder.details.setText(items.get(position).getTask_details());
        GradientDrawable drawable =
                (GradientDrawable) holder.priority.getBackground();

        switch (items.get(position).getTask_priority()) {
            case "High":
                drawable.setColor(Color.RED);
                break;

            case "Medium":
                drawable.setColor(Color.YELLOW);
                break;

            case "Low":
                drawable.setColor(Color.GREEN);
                break;
        }

    }

    @Override
    public int getItemCount() {
        return items.size();
    }
}
