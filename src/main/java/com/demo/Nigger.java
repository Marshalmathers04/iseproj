package com.demo;

import com.demo.model.ChildAccount;
import com.demo.model.ParentAccount;
import com.demo.model.Task;
import com.demo.service.RepoService;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;

public class Nigger {
    public void main(String[] args){
        updateTasks();

    }
    public static void updateTasks(){
        RepoService repo = new RepoService();
        ParentAccount data = repo.getData();
        List<ChildAccount> children = data.getChildren();
        if (!children.isEmpty()){
            for (int i = 0;i<children.size();i++){
                List<Task> tasks = children.get(i).getTasks();
                for (int j = 0;j<tasks.size();j++){
                    LocalDate now = LocalDate.now();
                    int days = (int)ChronoUnit.DAYS.between(now,tasks.get(i).getDate())*-1;
                    if (days<=0){
                        System.out.println("No time for this one yet");
                    }else{
                        for (int a = 0;a<days;a++){
                            children.get(i).addToTaskHistory(tasks.get(j));
                        }
                        children.get(i).getTasks().get(j).setDate(now);
                        repo.save(data);
                    }
                }
            }
        }
    }
}

