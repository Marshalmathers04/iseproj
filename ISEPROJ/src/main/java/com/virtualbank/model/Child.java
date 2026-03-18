package com.virtualbank.model;

public class Child {
    private String id;
    private String name;
    private String avatarPath;
    private Account account;

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getAvatarPath() { return avatarPath; }
    public void setAvatarPath(String avatarPath) { this.avatarPath = avatarPath; }
    public Account getAccount() { return account; }
    public void setAccount(Account account) { this.account = account; }
}
