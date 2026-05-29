package com.example.utaste.data;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.example.utaste.model.Waiter;

import java.util.ArrayList;
import java.util.List;

public class WaiterRepository {
    // Repository pour la table waiters
    private final DatabaseHelper dbHelper;

    public WaiterRepository(Context context) {
        this.dbHelper = new DatabaseHelper(context);
    }

    // Verifier existence par email
    public boolean existsByEmail(String email) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor c = null;
        try {
            c = db.rawQuery("SELECT email FROM waiters WHERE email=? LIMIT 1", new String[]{email});
            return c.moveToFirst();
        } finally {
            if (c != null) c.close();
            db.close();
        }
    }

    // Ajouter waiter avec mot de passe par defaut
    public boolean addWaiter(String email, String firstName, String lastName) {
        if (existsByEmail(email)) return false;
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        try {
            ContentValues values = new ContentValues();
            values.put("email", email);
            values.put("password", "waiter-pwd");
            values.put("first_name", firstName);
            values.put("last_name", lastName);
            values.put("created_at", System.currentTimeMillis());
            values.put("updated_at", System.currentTimeMillis());
            long id = db.insert("waiters", null, values);
            return id != -1;
        } finally {
            db.close();
        }
    }

    // Mettre a jour noms
    public boolean updateNames(String email, String firstName, String lastName) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        try {
            ContentValues values = new ContentValues();
            values.put("first_name", firstName);
            values.put("last_name", lastName);
            values.put("updated_at", System.currentTimeMillis());
            int rows = db.update("waiters", values, "email=?", new String[]{email});
            return rows > 0;
        } finally {
            db.close();
        }
    }

    // Mettre a jour mot de passe
    public boolean updatePassword(String email, String newPassword) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        try {
            ContentValues values = new ContentValues();
            values.put("password", newPassword);
            values.put("updated_at", System.currentTimeMillis());
            int rows = db.update("waiters", values, "email=?", new String[]{email});
            return rows > 0;
        } finally {
            db.close();
        }
    }

    // Supprimer waiter
    public void deleteWaiter(String email) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        try {
            db.delete("waiters", "email=?", new String[]{email});
        } finally {
            db.close();
        }
    }

    // Lister waiters
    public List<Waiter> getAllWaiters() {
        List<Waiter> waiters = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = null;
        try {
            cursor = db.rawQuery("SELECT email, password, first_name, last_name FROM waiters", null);
            if (cursor.moveToFirst()) {
                do {
                    String email = cursor.getString(0);
                    String pwd = cursor.getString(1);
                    String first = cursor.getString(2);
                    String last = cursor.getString(3);
                    waiters.add(new Waiter(email, pwd, first, last));
                } while (cursor.moveToNext());
            }
            return waiters;
        } finally {
            if (cursor != null) cursor.close();
            db.close();
        }
    }

    // Authentifier waiter
    public boolean authenticateWaiter(String email, String password) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor c = null;
        try {
            c = db.rawQuery("SELECT email FROM waiters WHERE email=? AND password=? LIMIT 1",
                    new String[]{email, password});
            return c.moveToFirst();
        } finally {
            if (c != null) c.close();
            db.close();
        }
    }
}
