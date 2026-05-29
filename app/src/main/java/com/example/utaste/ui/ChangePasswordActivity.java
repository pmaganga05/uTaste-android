package com.example.utaste.ui;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.utaste.R;
import com.example.utaste.data.AuthService;

public class ChangePasswordActivity extends AppCompatActivity {

    // Champs de saisie
    private EditText etEmail;
    private EditText etNewPwd;
    private Button btnChange;

    // Service d'authentification
    private AuthService auth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        if (getSupportActionBar() != null) getSupportActionBar().hide();

        super.onCreate(savedInstanceState);
        // Lier à la vue XML
        setContentView(R.layout.activity_change_password);

        // Initialiser le service d'authentification
        auth = new AuthService(this);

        // Récupération des vues
        etEmail = findViewById(R.id.etEmail);
        etNewPwd = findViewById(R.id.etNewPassword);
        btnChange = findViewById(R.id.btnChange);

        // Action du bouton
        btnChange.setOnClickListener(v -> doChange());
    }

    // Exécuter le changement de mot de passe
    private void doChange() {
        String email = norm(etEmail.getText());
        String newPwd = norm(etNewPwd.getText());

        if (email.isEmpty() || newPwd.isEmpty()) {
            toast("Please enter both email and new password");
            return;
        }

        boolean ok = auth.changePassword(email, newPwd);
        if (ok) {
            toast("Password updated successfully");
            finish(); // Ferme l'écran et retourne à la page précédente
        } else {
            toast("Error: user not found or update failed");
        }
    }

    // Nettoyer une saisie
    private static String norm(CharSequence cs) {
        return cs == null ? "" : cs.toString().trim();
    }

    // Afficher un toast
    private void toast(String m) {
        Toast.makeText(this, m, Toast.LENGTH_SHORT).show();
    }
}
