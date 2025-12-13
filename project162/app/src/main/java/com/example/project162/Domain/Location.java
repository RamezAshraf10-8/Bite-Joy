package com.example.project162.Domain;

import com.google.firebase.database.PropertyName; // 1. Add this import

public class Location {
    private int Id;
    private String Loc;

    public Location() {
    }

    @Override
    public String toString() {
        return Loc;
    }


    @PropertyName("Id")
    public int getId() {
        return Id;
    }

    @PropertyName("Id")
    public void setId(int id) {
        Id = id;
    }

    @PropertyName("loc")
    public String getLoc() {
        return Loc;
    }

    @PropertyName("loc")
    public void setLoc(String loc) {
        Loc = loc;
    }
}