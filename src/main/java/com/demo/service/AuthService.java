package com.demo.service;
import com.demo.model.ChildAccount;
import com.demo.model.ParentAccount;

public class AuthService {
    private String currentUserName;
    private RepoService repo;
    public AuthService(){
        this.repo = new RepoService();
    }





    public boolean registerParent(String name,String password){
        if (!repo.getData().isEmpty()){
            return false;
        }
        currentUserName = name;
        repo.setParent(name,password);
        return true;
    }

    public ParentAccount loginParent(String name,String password){
        ParentAccount data = repo.getData();
        if (data!=null&&data.getName().equals(name)&&data.getPassword().equals(password)){
            currentUserName = data.getName();
            return data;
        }else {
            return null;
        }
    }
    public ChildAccount loginChild(String name,String password){
        ChildAccount child = repo.findChild(name);
        if (child!=null&&child.getPassword().equals(password)){
            currentUserName = child.getName();

            return child;
        }
        return null;
    }




}
