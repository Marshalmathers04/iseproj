package com.demo.model;

import java.time.LocalDate;

public class Task {
    private String name;
    private int reward;
    private boolean isCompleted;
    private String frequency;
    private String dueDate;
    private LocalDate date;
    private String nigga;

    public boolean isDone;

    public Task() {}

    public Task(String name, int reward, String frequency, String dueDate) {
        this.name = name;
        this.reward = reward;
        this.isCompleted = false;
        this.frequency = frequency;
        this.dueDate = dueDate;
        this.date = LocalDate.now();
        this.nigga = "HOHO youre a hoe";
    }

    public String getDescription() { return name; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public int getReward() { return reward; }
    public void setReward(int reward) { this.reward = reward; }

    public boolean isCompleted() { return isCompleted; }
    public void setCompleted(boolean completed) { isCompleted = completed; }
    
    public String getFrequency() { return frequency; }
    public void setFrequency(String frequency) { this.frequency = frequency; }
    
    public String getDueDate() { return dueDate; }
    public LocalDate getDate(){
        return date;
    }
    public void setDate(LocalDate date){
        this.date = date;
    }

    public void setDueDate(String dueDate) { this.dueDate = dueDate; }

    @Override
    public String toString() {
        return "Task{" +
                "name='" + name + '\'' +
                ", reward=" + reward +
                ", isCompleted=" + isCompleted +
                ", isDone=" + isDone +
                ", frequency='" + frequency + '\'' +
                ", dueDate='" + dueDate + '\'' +
                ", date=" + date +
                '}';
    }

}
