package com.example.utaste.data;

import android.content.Context;

public class AuthService {
    // Service d authentification centralise
    private final UserRepository coreUsers;
    private final WaiterRepository waiters;

    public AuthService(Context ctx) {
        this.coreUsers = new UserRepository(ctx.getApplicationContext());
        this.waiters = new WaiterRepository(ctx.getApplicationContext());
    }

    // Connexion unique
    public boolean login(String email, String password) {
        // Tente core users
        if (coreUsers.authenticateCore(email, password)) return true;
        // Tente waiters
        return waiters.authenticateWaiter(email, password);
    }

    // Role pour routage
    public String resolveRole(String email) {
        String role = coreUsers.findRoleInCore(email);
        if (role != null) return role;
        // Si present dans waiters alors role waiter
        if (waiters.existsByEmail(email)) return "Waiter";
        return null;
    }

    // Changer mot de passe selon role
    public boolean changePassword(String email, String newPwd) {
        String role = resolveRole(email);
        if (role == null) return false;
        if ("Administrator".equals(role) || "Chef".equals(role)) {
            return coreUsers.updateCorePassword(email, newPwd);
        } else {
            return waiters.updatePassword(email, newPwd);
        }
    }

    // Reinitialiser mot de passe par defaut
    public boolean resetToDefault(String email) {
        String role = resolveRole(email);
        if (role == null) return false;
        if ("Administrator".equals(role)) {
            return coreUsers.updateCorePassword(email, "admin-pwd");
        } else if ("Chef".equals(role)) {
            return coreUsers.updateCorePassword(email, "chef-pwd");
        } else {
            return waiters.updatePassword(email, "waiter-pwd");
        }
    }
}
