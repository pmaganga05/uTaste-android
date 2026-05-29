// InMemoryUserStore.java
package com.example.utaste.data;
import android.content.Context;
import com.example.utaste.model.Waiter;
import java.util.List;

import com.example.utaste.model.*;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public final class InMemoryUserStore {
    private static final InMemoryUserStore INSTANCE = new InMemoryUserStore();
    public static InMemoryUserStore get() { return INSTANCE; }

    public static final String DEFAULT_ADMIN_EMAIL = "admin@utaste.app";
    public static final String DEFAULT_ADMIN_PWD   = "admin-pwd";
    public static final String DEFAULT_CHEF_EMAIL  = "chef@utaste.app";
    public static final String DEFAULT_CHEF_PWD    = "chef-pwd";
    public static final String DEFAULT_WAITER_PWD  = "waiter-pwd";

    private final Map<String, User> byEmail = new ConcurrentHashMap<>();

    private InMemoryUserStore() {
        byEmail.putIfAbsent(DEFAULT_ADMIN_EMAIL, new Admin(DEFAULT_ADMIN_EMAIL, DEFAULT_ADMIN_PWD, "admin", "user"));
        byEmail.putIfAbsent(DEFAULT_CHEF_EMAIL,  new Chef (DEFAULT_CHEF_EMAIL,  DEFAULT_CHEF_PWD,  "chef",  "user"));
    }

    public synchronized void addUser(User u) {
        String key = u.email;
        if (byEmail.containsKey(key))
            throw new IllegalStateException("Email already exists: " + key);

        if (u instanceof Admin) {
            if (hasAdmin()) throw new IllegalStateException("Only one Administrator is allowed.");
        } else if (u instanceof Chef) {
            if (hasChef())  throw new IllegalStateException("Only one Chef is allowed.");
        } else if (!(u instanceof Waiter)) {
            throw new IllegalStateException("Unsupported role for L1.");
        }
        byEmail.put(key, u);
    }

    public synchronized void remove(String email) {
        User u = byEmail.get(email);
        if (u == null) return;
        if (u instanceof Admin) throw new IllegalStateException("Cannot remove the only Administrator.");
        if (u instanceof Chef)  throw new IllegalStateException("Cannot remove the only Chef.");
        byEmail.remove(email);
    }

    public User find(String email) { return byEmail.get(email); }
    public Collection<User> all() { return byEmail.values(); }

    public boolean hasAdmin() { return byEmail.values().stream().anyMatch(a -> a instanceof Admin); }
    public boolean hasChef()  { return byEmail.values().stream().anyMatch(c -> c instanceof Chef); }

    public void loadWaitersFromDatabase(Context context) {
        WaiterRepository repo = new WaiterRepository(context);
        List<Waiter> list = repo.getAllWaiters();
        for (Waiter w : list) {
            if (find(w.email) == null) {
                addUser(w);
            }
        }
    }

    // Added for JUnit tests (safe, does not affect app)

    // Clear all users from memory (only used for unit testing)
    public void clearAll() {
        byEmail.clear();
    }

    // Recreate the default Admin and Chef for clean test setup
    public void ensureCoreUsers() {
        addUser(new Admin(DEFAULT_ADMIN_EMAIL, DEFAULT_ADMIN_PWD, "Admin", "User"));
        addUser(new Chef(DEFAULT_CHEF_EMAIL, DEFAULT_CHEF_PWD, "Chef", "User"));
    }

}
