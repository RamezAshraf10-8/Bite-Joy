package com.example.project162.Domain;

import com.google.firebase.database.PropertyName;

public class Time {
    private int Id;
    private String Value;

    public Time() {
    }

    @Override
    public String toString() {
        return Value;
    }

    @PropertyName("Id")
    public int getId() { return Id; }

    @PropertyName("Id")
    public void setId(int id) { Id = id; }

    @PropertyName("Value")
    public String getValue() { return Value; }

    @PropertyName("Value")
    public void setValue(String value) { Value = value; }
}