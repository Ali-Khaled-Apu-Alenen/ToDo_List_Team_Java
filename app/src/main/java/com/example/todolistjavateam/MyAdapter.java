package com.example.todolistjavateam;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.drawable.GradientDrawable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CompoundButton;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class MyAdapter extends RecyclerView.Adapter<MyViewHolder> {
    Context context;
    List<Tasks_Items> items;
    private TaskDeleteListener deleteListener;

    public MyAdapter(Context context, List<Tasks_Items> items, TaskDeleteListener deleteListener) {
        this.context = context;
        this.items = items;
        this.deleteListener = deleteListener;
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


    private void applyStrikethrough(TextView textView, boolean isCompleted) {
        if (isCompleted) {
            textView.setPaintFlags(textView.getPaintFlags() | Paint.STRIKE_THRU_TEXT_FLAG);
            textView.setTextColor(Color.GRAY);
        } else {
            textView.setPaintFlags(textView.getPaintFlags() & (~Paint.STRIKE_THRU_TEXT_FLAG));
            textView.setTextColor(Color.BLACK);
        }
    }


    private void saveTaskCompletionState(String taskId, boolean isCompleted) {
        SharedPreferences sharedPreferences = context.getSharedPreferences("tasks_prefs", Context.MODE_PRIVATE);
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.putBoolean(taskId + "_completed", isCompleted);
        editor.apply();
    }

    @Override
    public void onBindViewHolder(@NonNull MyViewHolder holder, int position) {
        Tasks_Items currentItem = items.get(position);

        holder.title.setText(currentItem.getTask_title());
        holder.details.setText(currentItem.getTask_details());

        String dateText = currentItem.getTask_date().isEmpty() ? "No Due Date" : "Due: " + currentItem.getTask_date();
        holder.date.setText(dateText);


        boolean completed = currentItem.isCompleted();
        holder.isCompletedCheckBox.setChecked(completed);
        applyStrikethrough(holder.title, completed);
        applyStrikethrough(holder.details, completed);
        applyStrikethrough(holder.date, completed);


        final int currentPosition = position;

        holder.isCompletedCheckBox.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {

                currentItem.setCompleted(isChecked);


                applyStrikethrough(holder.title, isChecked);
                applyStrikethrough(holder.details, isChecked);
                applyStrikethrough(holder.date, isChecked);


                saveTaskCompletionState(currentItem.getTaskId(), isChecked);

                // إضافة الاستدعاء الجديد هنا لتحديث العداد في MainActivity
                if (deleteListener != null) {
                    deleteListener.onTaskStatusChanged(isChecked);
                }
            }
        });


        GradientDrawable drawable = (GradientDrawable) holder.priority.getBackground();

        switch (currentItem.getTask_priority()) {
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


        holder.remove.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (deleteListener != null) {
                    deleteListener.onDeleteTask(currentItem.getTaskId(), currentPosition);
                }
            }
        });
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    public interface TaskDeleteListener {
        void onDeleteTask(String taskId, int position);
        // إضافة دالة جديدة لتحديث حالة المهام المتبقية
        void onTaskStatusChanged(boolean isCompleted);
    }
}