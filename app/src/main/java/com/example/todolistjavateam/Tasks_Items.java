package com.example.todolistjavateam;

public class Tasks_Items {
    String task_title;
    String task_details;
    int task_priority;
    String task_date;

    public Tasks_Items(String task_details, String task_title, int task_periority, String date) {
        this.task_details = task_details;
        this.task_title = task_title;
        this.task_priority = task_periority;
        this.task_date = task_date;
    }

    public String getTask_title() {
        return task_title;
    }

    public void setTask_title(String task_title) {
        this.task_title = task_title;
    }

    public String getTask_date() {
        return task_date;
    }

    public void setTask_date(String task_date) {
        this.task_date = task_date;
    }

    public String getTask_priority() {
        switch (task_priority){
            case 1: return "High";
            case 2:return "Medium";
            case 3:return "Low";
            default:return "low";
        }
    }

    public void setTask_priority(int task_periority) {
        this.task_priority = task_periority;
    }

    public String getTask_details() {
        return task_details;
    }

    public void setTask_details(String task_details) {
        this.task_details = task_details;
    }
}
