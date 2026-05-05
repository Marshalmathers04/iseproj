package com.demo.service;

import com.demo.model.ChildAccount;
import com.demo.model.ParentAccount;
import com.fasterxml.jackson.core.type.TypeReference;

import java.util.List;

public class RepoService {

    private JsonStorage<ParentAccount> storage;

    public RepoService(){
        this.storage = new JsonStorage<>("data.json", new TypeReference<ParentAccount>() {});
    }

    public ParentAccount getData(){
        ParentAccount data = storage.load();
        if(data==null){
            data = new ParentAccount();
        }
        return data;
    }
    public ChildAccount findChild(String name){
        List<ChildAccount> data = getData().getChildren();
        for (int i = 0;i<data.size();i++){
            if (data.get(i).getName().equals(name)){
                return data.get(i);
            }
        }
        return null;
    }
    public void setParent(String name, String password){
        storage.save(new ParentAccount(name,password));
    }

    public void addChild(String name,String password){
        ParentAccount data = getData();
        data.addChild(new ChildAccount(name,password));
        storage.save(data);
    }
    
    public void save(ParentAccount data){
        storage.save(data);
    }

}
