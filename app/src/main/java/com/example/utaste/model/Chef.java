// app/src/main/java/com/example/utaste/model/Chef.java
package com.example.utaste.model;

public final class Chef extends User {
    public Chef(String email, String pwd, String fn, String ln) {
        super(email, pwd, fn, ln);
    }
    @Override public String role() { return "Chef"; }
}
