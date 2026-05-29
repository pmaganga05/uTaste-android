package com.example.utaste.validation;

public class UserValidator {

    // Validate email field
    public static void validateEmail(String email) {
        if (email == null || email.trim().isEmpty()) {
            throw new IllegalArgumentException("Email cannot be empty.");
        }
        if (!email.contains("@")) {
            throw new IllegalArgumentException("Email must contain '@'.");
        }
    }
    // Validate password field
    public static void validatePassword(String pwd) {
        if (pwd == null || pwd.trim().isEmpty()) {
            throw new IllegalArgumentException("Password cannot be empty.");
        }
    }
    // Validate first name field
    public static void validateFirstName(String fn) {
        if (fn == null || fn.trim().isEmpty()) {
            throw new IllegalArgumentException("First name cannot be empty.");
        }
    }
    // Validate last name field
    public static void validateLastName(String ln) {
        if (ln == null || ln.trim().isEmpty()) {
            throw new IllegalArgumentException("Last name cannot be empty.");
        }
    }

}
