// Admin.java
package com.example.utaste.model;
public final class Admin extends User {
    public Admin(String email, String pwd, String fn, String ln) { super(email, pwd, fn, ln); }
    @Override public String role() { return "Administrator"; }
}
