// app/src/main/java/com/example/utaste/model/User.java
package com.example.utaste.model;

public abstract class User {
    public String email;
    public String password;
    public String firstName;
    public String lastName;

    public User(String email, String pwd, String fn, String ln) {
        this.email = email;
        this.password = pwd;
        this.firstName = fn;
        this.lastName = ln;
    }

    public abstract String role();
}
