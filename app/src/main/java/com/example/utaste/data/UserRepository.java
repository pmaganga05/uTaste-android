package com.example.utaste.data;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

public class UserRepository {
    // Repository pour admin et chef
    private final DatabaseHelper dbHelper;

    public UserRepository(Context ctx) {
        this.dbHelper = new DatabaseHelper(ctx);
    }

    // Authentifier dans la table users
    public boolean authenticateCore(String email, String password) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor c = null;
        try {
            c = db.rawQuery("SELECT email FROM users WHERE email=? AND password=? LIMIT 1",
                    new String[]{email, password});
            return c.moveToFirst();
        } finally {
            if (c != null) c.close();
            db.close();
        }
    }

    // Recuperer le role depuis la table users
    public String findRoleInCore(String email) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor c = null;
        try {
            c = db.rawQuery("SELECT role FROM users WHERE email=? LIMIT 1", new String[]{email});
            if (c.moveToFirst()) return c.getString(0);
            return null;
        } finally {
            if (c != null) c.close();
            db.close();
        }
    }

    // Mettre a jour le mot de passe pour admin ou chef
    public boolean updateCorePassword(String email, String newPwd) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        try {
            ContentValues v = new ContentValues();
            v.put("password", newPwd);
            v.put("updated_at", System.currentTimeMillis());
            int rows = db.update("users", v, "email=?", new String[]{email});
            return rows > 0;
        } finally {
            db.close();
        }
    }

    // Reinitialiser le mot de passe par defaut selon role
    public boolean resetCoreToDefault(String email) {
        String role = findRoleInCore(email);
        if (role == null) return false;
        String def = "admin-pwd";
        if ("Chef".equals(role)) def = "chef-pwd";
        return updateCorePassword(email, def);
    }
}
