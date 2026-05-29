package com.example.utaste.ui.admin;

import android.content.Intent;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import com.example.utaste.R;
import com.example.utaste.data.AuthService;
import com.example.utaste.data.DatabaseHelper;
import com.example.utaste.model.User;



public class AdminHomeActivity extends AppCompatActivity {
    AuthService auth;

    @Override protected void onCreate(Bundle savedInstanceState) {
        auth = new com.example.utaste.data.AuthService(this);
        if (getSupportActionBar() != null) getSupportActionBar().hide();

        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_home);   // <-- D'ABORD on attache le layout

        final String currentEmail = getIntent().getStringExtra("email");

        // Puis on récupère les vues et on met les listeners (une seule fois)
        findViewById(R.id.btnChangePwd).setOnClickListener(v -> {
            Intent i = new Intent(this, com.example.utaste.ui.ChangePasswordActivity.class);
            i.putExtra("email", currentEmail);
            startActivity(i);
        });

        findViewById(R.id.btnManageWaiters).setOnClickListener(v -> {
            Intent i = new Intent(this, com.example.utaste.ui.AdminManageWaitersActivity.class);
            i.putExtra("email", currentEmail);
            startActivity(i);
        });

        // Bouton : gérer les profils utilisateurs (Admin, Chef, Waiter)
        findViewById(R.id.btnEditUserProfile).setOnClickListener(v -> {
            Intent i = new Intent(this, ManageUsersActivity.class);
            startActivity(i);
        });
        findViewById(R.id.btnResetUserPwd).setOnClickListener(v -> promptUserEmail());
        findViewById(R.id.btnResetDb).setOnClickListener(v -> DatabaseResetWithAlert());



        findViewById(R.id.btnLogout).setOnClickListener(v -> finish());
    }

    private void promptUserEmail() {
        EditText input = new EditText(this);
        input.setHint("Enter the e-mail address");

        new AlertDialog.Builder(this)
                .setTitle("Reset password")
                .setMessage("Enter the e-mail address whose password you want to reset :")
                .setView(input)
                .setPositiveButton("Reset", (dialog, which) -> {
                    String email = input.getText().toString().trim();
                    if (email.isEmpty()) {
                        Toast.makeText(this, "Enter an e-mail address", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    User u = new User(email, "", "", "") {
                        @Override public String role() { return ""; }
                    };

                    resetPassword(u);
                })
                .setNegativeButton("Cancel", null)
                .show();
    }


    private void resetPassword(User u) {

        if (  u == null ||u.email == null || u.email.isEmpty() ) {
            Toast.makeText(this, "Invalid user", Toast.LENGTH_SHORT).show();
            return;
        }

        String role;
        try {
            role = auth.resolveRole(u.email);
        } catch (Exception e) {
            Toast.makeText(this, "Error while resolving user: " + e.getMessage(), Toast.LENGTH_SHORT).show();
            return;
        }
        if (role == null || role.isEmpty()) {
            Toast.makeText(this, "User not found: " + u.email, Toast.LENGTH_SHORT).show();
            return;
        }
        boolean reset = auth.resetToDefault(u.email);

        if (reset) {
            Toast.makeText(this, "The password of " + u.email + " has been reinitialized successfully ", Toast.LENGTH_SHORT).show();
        } else {
            Toast.makeText(this, "Error : could not reset the password ", Toast.LENGTH_SHORT).show();

        }

    }

    private void DatabaseResetWithAlert(){
        new AlertDialog.Builder(this)
                .setTitle("Reset database")
                .setMessage(" Are you sure you want to reset the database?")
                .setPositiveButton("Yes", (d, w) -> resetDatabase())
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void resetDatabase() {
        try {
            DatabaseHelper dbHelper = new DatabaseHelper(this);
            SQLiteDatabase db = dbHelper.getWritableDatabase();
            db.execSQL("DELETE FROM users WHERE role = 'Waiter'");
            db.execSQL("DELETE FROM waiters") ;
            db.execSQL("DELETE FROM recipes" ) ;
            db.execSQL("DELETE FROM ingredients") ;
            db.execSQL("UPDATE users SET password = 'admin-pwd' WHERE email = 'admin@utaste.app'") ;
            db.execSQL("UPDATE users SET password = 'chef-pwd' WHERE email = 'chef@utaste.app'") ;
            db.execSQL("INSERT OR IGNORE INTO users (email, password, first_name, last_name, role)" + "VALUES ('admin@utaste.app', 'admin-pwd', '', '', 'Administrator')") ;
            db.execSQL("INSERT OR IGNORE INTO users (email, password, first_name, last_name, role)" + "VALUES ('chef@utaste.app', 'chef-pwd', '', '', 'Chef')") ;
            db.execSQL("VACUUM") ;
            Toast.makeText(this,"The database has been reinitialized", Toast.LENGTH_SHORT).show();

        } catch (   Exception e){
            e.printStackTrace() ;
            Toast.makeText(this, "Error : " + e.getMessage(), Toast.LENGTH_SHORT).show();

        }
    }
}
