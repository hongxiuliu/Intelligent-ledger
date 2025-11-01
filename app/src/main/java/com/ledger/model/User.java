package com.ledger.model;

public class User {
    private String id;
    private String name;
    private String phoneNum;
    private String passwd;

    public User(String id, String name, String phoneNum, String passwd) {
        this.id = id;
        this.name = name;
        this.phoneNum = phoneNum;
        this.passwd = passwd;
    }

    public boolean changePasswd(String newPasswd) {
        if (newPasswd.length() < 6) return false;
        this.passwd = newPasswd;
        return true;
    }

    public String getId() { return id; }
    public String getName() { return name; }
}
