package com.demo.model;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.demo.service.DateUpdateService;
import com.fasterxml.jackson.annotation.JsonIgnore;

public class ParentAccount {
    private String name;
    private String password;
    private List<ChildAccount> children;
    private List<String> codes;
    private List<StoreItem> storeCatalogs;
    private LocalDate globalLastDate;

    public ParentAccount() {
        this.children = new ArrayList<>();
        this.codes = new ArrayList<>();
        this.storeCatalogs = new ArrayList<>();
    }


    public ParentAccount(String name,String password){
        this.name = name;
        this.password = password;
        this.children = new ArrayList<>();
        this.codes = new ArrayList<>();
        this.storeCatalogs = new ArrayList<>();
        this.globalLastDate = LocalDate.now();
    }

    @JsonIgnore
    public boolean isEmpty(){
        return name==null;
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
    public List<ChildAccount> getChildren(){
        return children;
    }
    public void setChildren(List<ChildAccount> children) {
        this.children = children;
    }
    public List<String> getCodes() {
        return codes;
    }
    public void addToCodes(String code) {
        this.codes.add(code);
    }
    public void resetCodes(){
        this.codes.clear();
    }
    
    public void addChild(ChildAccount child){
        if (children == null) children = new ArrayList<>();
        children.add(child);
    }
    
    public List<StoreItem> getStoreCatalogs() {
        return storeCatalogs;
    }
    
    public void setStoreCatalogs(List<StoreItem> storeCatalogs) {
        this.storeCatalogs = storeCatalogs;
    }

    public LocalDate getGlobalLastDate(){
        return globalLastDate;
    }
    public void setGlobalLastDate(LocalDate date){
        globalLastDate = date;
    }

    @Override
    public String toString(){
        return "children='"+children+"'";
    }



}
