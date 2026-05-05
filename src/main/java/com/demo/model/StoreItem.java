package com.demo.model;

public class StoreItem {
    private String name;
    private Double price;
    private String imageURL;
    private String childName;

    public StoreItem(){

    }

    public StoreItem(String name,Double price,String imageURL){
        this.name = name;
        this.price = price;
        this.imageURL = imageURL;
    }

    public StoreItem(String name,Double price,String imageURL, String childName){
        this.name = name;
        this.price = price;
        this.imageURL = imageURL;
        this.childName = childName;
    }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    
    public Double getPrice() { return price; }
    public void setPrice(Double price) { this.price = price; }
    
    public String getImageURL() { return imageURL; }
    public void setImageURL(String imageURL) { this.imageURL = imageURL; }

    public String getChildName() { return childName; }
    public void setChildName(String childName) { this.childName = childName; }
}
