package com.virtualbank.model;

import com.virtualbank.enums.TaskStatus;

public class Task {
    private String id;
    private String description;
    private double reward;
    private TaskStatus status;

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public double getReward() { return reward; }
    public void setReward(double reward) { this.reward = reward; }
    public TaskStatus getStatus() { return status; }
    public void setStatus(TaskStatus status) { this.status = status; }
}
