package com.example.project162.Domain;

import com.google.firebase.database.PropertyName;

public class Category {
    private int Id;
    private String ImagePath;
    private String Name;

    // 1. THIS IS MANDATORY FOR FIREBASE
    public Category() {
    }

    // 2. Add PropertyName to match Database Capital letters
    @PropertyName("Id")
    public int getId() {
        return Id;
    }

    @PropertyName("Id")
    public void setId(int id) {
        this.Id = id;
    }

    @PropertyName("ImagePath")
    public String getImagePath() {
        return ImagePath;
    }

    @PropertyName("ImagePath")
    public void setImagePath(String imagePath) {
        ImagePath = imagePath;
    }

    @PropertyName("Name")
    public String getName() {
        return Name;
    }

    @PropertyName("Name")
    public void setName(String name) {
        Name = name;
    }
}