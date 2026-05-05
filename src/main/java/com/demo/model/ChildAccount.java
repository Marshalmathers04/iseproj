package com.demo.model;

import java.util.ArrayList;
import java.util.List;


public class ChildAccount {
    private String name;
    private String password;
    private List<Task> tasks;
    private List<Transaction> transactions;
    private List<Task> tasksHistory;
    private Double balance;
    public Double loan;
    public Double loanOwed;
    public java.time.LocalDate loanDate;
    public boolean loanApproved;
    private Integer score;
    private List<String> plans;
    private List<String> purchasedItems;

    public ChildAccount(){

    }

    public ChildAccount(String name,String password){
        this.name = name;
        this.password = password;
        this.tasks = new ArrayList<>();
        this.transactions = new ArrayList<>();
        this.plans = new ArrayList<>();
        this.purchasedItems = new ArrayList<>();
        this.balance = 0.0;
        this.loan = 0.0;
        this.loanOwed = 0.0;
        this.score = 0;
        this.loanApproved = false;
        this.tasksHistory = new ArrayList<>();
    }

    public String getName(){
        return name;
    }
    public void setName(String name) {
        this.name = name;
    }
    public String getPassword(){
        return password;
    }
    public void setPassword(String password) {
        this.password = password;
    }
    public List<Task> getTasks() {
        return tasks;
    }
    public void setTasks(List<Task> tasks) {
        this.tasks = tasks;
    }
    public List<Transaction> getTransactions() {
        return transactions;
    }
    public void setTransactions(List<Transaction> transactions) {
        this.transactions = transactions;
    }
    public Double getBalance() {
        return balance;
    }
    public void setBalance(Double balance) {
        this.balance = balance;
    }
    public List<String> getPurchasedItems() {
        return purchasedItems;
    }
    public void setPurchasedItems(List<String> purchasedItems) {
        this.purchasedItems = purchasedItems;
    }
    public Integer getScore() {
        return score;
    }
    public void setScore(Integer score) {
        this.score = score;
    }
    public List<String> getPlans() {
        return plans;
    }
    public void setPlans(List<String> plans) {
        this.plans = plans;
    }
    
    public void addFeature(Task task){
        if (tasks == null) tasks = new ArrayList<>();
        tasks.add(task);
    }
    public Double getLoan(){
        return loan;
    }

    public List<Task> getTasksHistory() {
        if (tasksHistory == null) {
            tasksHistory = new ArrayList<>();
        }
        return tasksHistory;
    }

    public void takeLoan(Double l){
        loan = l;
    }

    public void setLoan(Double n){
        loan = n;
    }

    public void addTask(Task task){
        tasks.add(task);
    }

    public void addToTaskHistory(Task task){
        tasksHistory.add(task);
    }

    public void addTransaction(Transaction tx){
        if (transactions == null) {
            transactions = new ArrayList<>();
        }
        transactions.add(tx);
    }
    public void updateScore(){
        int totalEarned = 0;
        int totalPossible = 0;
        for (Task t : tasksHistory) {
            totalPossible += t.getReward();
            if (t.isDone) {
                totalEarned += t.getReward();
            }
        }
        if (totalPossible > 0) {
            score = (totalEarned * 100) / totalPossible;
        } else {
            score = 0;
        }
    }

    @Override
    public String toString() {
        return "ChildAccount{" +
                "name='" + name + '\'' +
                ", password='" + password + '\'' +
                ", tasks=" + (tasks != null ? tasks : "[]") +
                ", transactions=" + (transactions != null ? transactions : "[]") +
                ", tasksHistory=" + (tasksHistory != null ? tasksHistory : "[]") +
                ", balance=" + balance +
                ", loan=" + loan +
                ", loanApproved=" + loanApproved +
                ", score=" + score +
                ", plans=" + (plans != null ? plans : "[]") +
                ", purchasedItems=" + (purchasedItems != null ? purchasedItems : "[]") +
                '}';
    }
}


