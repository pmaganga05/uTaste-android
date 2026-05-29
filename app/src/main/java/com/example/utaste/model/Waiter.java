// app/src/main/java/com/example/utaste/model/Waiter.java
package com.example.utaste.model;

public final class Waiter extends User {
    public Waiter(String email, String pwd, String fn, String ln) {
        super(email, pwd, fn, ln);
    }
    @Override public String role() { return "Waiter"; }
}
