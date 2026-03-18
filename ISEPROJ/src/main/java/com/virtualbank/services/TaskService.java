package com.virtualbank.services;

import com.virtualbank.enums.TaskStatus;
import com.virtualbank.model.Child;
import com.virtualbank.model.Task;
import com.virtualbank.repository.DataStore;

import java.util.UUID;

public class TaskService {

    public static void createTask(Child child, String description, double reward) {
        if (reward <= 0) {
            throw new IllegalArgumentException("Reward must be positive");
        }
        Task task = new Task();
        task.setId(UUID.randomUUID().toString());
        task.setDescription(description);
        task.setReward(reward);
        task.setStatus(TaskStatus.TODO);
        
        child.getAccount().getTasks().add(task);
        DataStore.saveData();
    }

    public static void markTaskDone(Task task) {
        if (task.getStatus() == TaskStatus.TODO) {
            task.setStatus(TaskStatus.PENDING_APPROVAL);
            DataStore.saveData();
        } else {
            throw new IllegalStateException("Task is not in TODO state");
        }
    }

    public static void approveTask(Child child, Task task) {
        if (task.getStatus() == TaskStatus.PENDING_APPROVAL) {
            task.setStatus(TaskStatus.COMPLETED);
            AccountService.deposit(child, task.getReward(), "Task Completed: " + task.getDescription());
        } else {
            throw new IllegalStateException("Task is not pending approval");
        }
    }
}
