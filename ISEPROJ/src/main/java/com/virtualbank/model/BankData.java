package com.virtualbank.model;

import java.util.ArrayList;
import java.util.List;

public class BankData {
    private Parent parent;
    private List<Child> children = new ArrayList<>();

    public Parent getParent() { return parent; }
    public void setParent(Parent parent) { this.parent = parent; }
    public List<Child> getChildren() { return children; }
    public void setChildren(List<Child> children) { this.children = children; }
}
