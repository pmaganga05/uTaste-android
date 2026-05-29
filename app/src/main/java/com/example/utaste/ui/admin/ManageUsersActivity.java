package com.example.utaste.ui.admin;

import android.content.ContentValues;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.widget.*;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.example.utaste.R;
import com.example.utaste.data.DatabaseHelper;

import java.util.ArrayList;
import java.util.List;

/**
 * Activité permettant à l'administrateur de voir et modifier
 * le nom, le prénom et l'adresse email de tous les utilisateurs.
 */
public class ManageUsersActivity extends AppCompatActivity {

    private ListView lvUsers;
    private List<UserItem> userList;
    private SQLiteDatabase db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        if (getSupportActionBar() != null) getSupportActionBar().hide();
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_manage_users);

        // Titre de la page
        if (getSupportActionBar() != null)
            getSupportActionBar().setTitle("Users Profile");

        // Initialise les éléments
        lvUsers = findViewById(R.id.lvUsers);

        // Connexion à la base SQLite
        DatabaseHelper helper = new DatabaseHelper(this);
        db = helper.getWritableDatabase();

        // Chargement initial de la liste
        loadUsers();

        // Lorsqu'on clique sur un utilisateur
        lvUsers.setOnItemClickListener((parent, view, position, id) -> {
            UserItem selected = userList.get(position);
            showEditDialog(selected);
        });
    }

    // Charge tous les utilisateurs depuis les tables users et waiters
    private void loadUsers() {
        userList = new ArrayList<>();

        //Lecture des Admin et Chef depuis la table users
        Cursor c1 = db.rawQuery(
                "SELECT email, first_name, last_name, role FROM users ORDER BY role, email", null);
        try {
            while (c1.moveToNext()) {
                userList.add(new UserItem(
                        c1.getString(0),
                        c1.getString(1),
                        c1.getString(2),
                        c1.getString(3)
                ));
            }
        } finally {
            c1.close();
        }

        //Lecture des Waiters depuis la table waiters
        Cursor c2 = db.rawQuery(
                "SELECT email, first_name, last_name, 'Waiter' AS role FROM waiters ORDER BY email", null);
        try {
            while (c2.moveToNext()) {
                userList.add(new UserItem(
                        c2.getString(0),
                        c2.getString(1),
                        c2.getString(2),
                        c2.getString(3)
                ));
            }
        } finally {
            c2.close();
        }

        //Affiche la liste combinée
        ArrayAdapter<UserItem> adapter = new ArrayAdapter<>(
                this, android.R.layout.simple_list_item_1, userList);
        lvUsers.setAdapter(adapter);
    }

    // Affiche la boîte de dialogue d’édition d’un utilisateur
    private void showEditDialog(UserItem user) {
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(50, 40, 50, 10);

        EditText etFirst = new EditText(this);
        etFirst.setHint("Firstname");
        etFirst.setText(user.firstName);
        layout.addView(etFirst);

        EditText etLast = new EditText(this);
        etLast.setHint("Name");
        etLast.setText(user.lastName);
        layout.addView(etLast);

        EditText etEmail = new EditText(this);
        etEmail.setHint("Email");
        etEmail.setText(user.email);
        layout.addView(etEmail);

        new AlertDialog.Builder(this)
                .setTitle("Edit " + user.role)
                .setView(layout)
                .setPositiveButton("Unregister", (d, w) -> {
                    String newFirst = etFirst.getText().toString().trim();
                    String newLast = etLast.getText().toString().trim();
                    String newEmail = etEmail.getText().toString().trim();
                    updateUser(user.email, newFirst, newLast, newEmail);
                    loadUsers();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    // Met à jour les champs modifiables (nom, prénom, email)
    private void updateUser(String oldEmail, String first, String last, String email) {
        ContentValues v = new ContentValues();
        v.put("first_name", first);
        v.put("last_name", last);
        v.put("email", email);
        v.put("updated_at", System.currentTimeMillis());

        // 🔹 Si c’est un Admin ou un Chef → table users
        // 🔹 Sinon → table waiters
        String table;
        if (oldEmail.equalsIgnoreCase("admin@utaste.app") ||
                oldEmail.equalsIgnoreCase("chef@utaste.app")) {
            table = "users";
        } else {
            table = "waiters";
        }

        int rows = db.update(table, v, "email=?", new String[]{oldEmail});
        if (rows > 0) {
            Toast.makeText(this, "Profile updated (" + table + ")", Toast.LENGTH_SHORT).show();
        } else {
            Toast.makeText(this, "Error while updating", Toast.LENGTH_SHORT).show();
        }
    }

    // Classe interne pour représenter un utilisateur
    private static class UserItem {
        String email, firstName, lastName, role;
        UserItem(String e, String f, String l, String r) {
            email = e; firstName = f; lastName = l; role = r;
        }
        @Override public String toString() {
            String full = ((firstName != null ? firstName : "") + " " + (lastName != null ? lastName : "")).trim();
            if (full.isEmpty()) full = "(nameless)";
            return role + " - " + full + " <" + email + ">";
        }
    }
}
