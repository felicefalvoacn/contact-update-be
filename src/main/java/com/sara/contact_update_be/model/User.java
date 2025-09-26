package com.sara.contact_update_be.model;

public class User {
    private String email;
    private String mobile;

    public User() {}

    public User(String mobile, String email) {
        this.mobile = mobile;
        this.email = email;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getMobile() {
        return mobile;
    }

    public void setMobile(String mobile) {
        this.mobile = mobile;
    }
}
