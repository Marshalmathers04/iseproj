package com.demo.service;

import com.demo.model.ChildAccount;
import com.demo.model.ParentAccount;
import com.demo.model.Task;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;

public class DateUpdateService {
    private RepoService repo;
    private ParentAccount data;
    private List<ChildAccount> children;
    private LocalDate lastGlobalData;
    public DateUpdateService(){
        this.repo = new RepoService();

        this.data = repo.getData();
        this.children = data.getChildren();
        this.lastGlobalData = data.getGlobalLastDate();
    }
    public void updateEverything(){
        updateTasks();
        updateLoans();

        data.setGlobalLastDate(LocalDate.now());
        repo.save(data);
    }
    private void updateTasks(){

        if (children != null && !children.isEmpty()){
            for (int i = 0;i<children.size();i++){
                List<Task> tasks = children.get(i).getTasks();
                if (tasks != null) {
                    for (int j = 0;j<tasks.size();j++){
                        LocalDate now = LocalDate.now();
                        if (lastGlobalData == null) {
                            lastGlobalData = now;
                            tasks.get(j).setDate(now);
                        }
                        int days;
                        if (tasks.get(i).isDone){
                            days = (int)ChronoUnit.DAYS.between(lastGlobalData.plusDays(1), now);

                        }else{
                            days = (int)ChronoUnit.DAYS.between(lastGlobalData, now);
                        }
                        if (days>0){
                            tasks.get(i).isDone = false;
                            for (int a = 0;a<days;a++){
                                children.get(i).addToTaskHistory(tasks.get(j));
                            }
                            children.get(i).getTasks().get(j).setDate(lastGlobalData.plusDays(i));
                            repo.save(data);
                        }
                    }
                }
            }
        }
    }
    private void updateLoans(){
        LocalDate now = LocalDate.now();
        long days = (int)ChronoUnit.DAYS.between(lastGlobalData,now);

        for (ChildAccount child:children){
            double val = Math.round(Math.pow(1.1,days)*child.getLoan()*100.0)/100.0;
            child.setLoan(val);
        }
    }


}
