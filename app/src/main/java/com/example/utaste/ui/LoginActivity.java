package com.example.utaste.ui;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.utaste.R;
import com.example.utaste.data.AuthService;
import com.example.utaste.ui.admin.AdminHomeActivity;
import com.example.utaste.ui.chef.ChefHomeActivity;
import com.example.utaste.ui.waiter.WaiterHomeActivity;

public class LoginActivity extends AppCompatActivity {
    // Vues
    private EditText etEmail;
    private EditText etPassword;
    private Button btnLogin;

    // Auth service
    private AuthService auth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        if (getSupportActionBar() != null) getSupportActionBar().hide();

        // Initialisation
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        auth = new AuthService(this);

        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        btnLogin = findViewById(R.id.btnLogin);

        btnLogin.setOnClickListener(v -> doLogin());
    }

    private void doLogin() {
        String email = norm(etEmail.getText());
        String pwd = norm(etPassword.getText());

        if (email.isEmpty() || pwd.isEmpty()) {
            toast("Enter email and password");
            return;
        }

        boolean ok = auth.login(email, pwd);
        if (!ok) {
            toast("Invalid credentials");
            return;
        }

        String role = auth.resolveRole(email);
        if (role == null) {
            toast("Unknown role");
            return;
        }

        if ("Administrator".equals(role)) {
            startActivity(new Intent(this, AdminHomeActivity.class));
        } else if ("Chef".equals(role)) {
            startActivity(new Intent(this, ChefHomeActivity.class));
        } else if ("Waiter".equals(role)) {
            startActivity(new Intent(this, WaiterHomeActivity.class));
        } else {
            toast("Unknown role");
        }
    }

    private static String norm(CharSequence cs) { return cs == null ? "" : cs.toString().trim(); }
    private void toast(String m) { Toast.makeText(this, m, Toast.LENGTH_SHORT).show(); }
}
