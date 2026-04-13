package com.example.sendandrecievecalls;
public class CallLogModel {
    String number;
    String type;

    public CallLogModel(String number, String type) {
        this.number = number;
        this.type = type;
    }

    public String getNumber() {
        return number;
    }

    public String getType() {
        return type;
    }
}