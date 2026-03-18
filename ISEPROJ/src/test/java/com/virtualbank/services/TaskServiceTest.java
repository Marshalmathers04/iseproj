package com.virtualbank.services;

import com.virtualbank.enums.TaskStatus;
import com.virtualbank.model.Account;
import com.virtualbank.model.Child;
import com.virtualbank.model.Task;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class TaskServiceTest {

    @Test
    void createTask_addsNewTaskToChild() {
        Child child = new Child();
        child.setAccount(new Account());

        TaskService.createTask(child, "Clean Room", 5.0);

        assertEquals(1, child.getAccount().getTasks().size());
        assertEquals(TaskStatus.TODO, child.getAccount().getTasks().get(0).getStatus());
    }

    @Test
    void markTaskDone_changesStatus() {
        Task task = new Task();
        task.setStatus(TaskStatus.TODO);

        TaskService.markTaskDone(task);

        assertEquals(TaskStatus.PENDING_APPROVAL, task.getStatus());
    }

    @Test
    void approveTask_depositsReward() {
        Child child = new Child();
        Account account = new Account();
        account.setBalance(0.0);
        child.setAccount(account);

        Task task = new Task();
        task.setStatus(TaskStatus.PENDING_APPROVAL);
        task.setReward(10.0);
        task.setDescription("Test task");

        TaskService.approveTask(child, task);

        assertEquals(TaskStatus.COMPLETED, task.getStatus());
        assertEquals(10.0, child.getAccount().getBalance());
    }
}
