package com.example.utaste.ui;

import android.os.Bundle;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.utaste.R;
import com.example.utaste.data.InMemoryUserStore;
import com.example.utaste.model.User;

/**
 * Page de menu par rôle (L1: juste afficher le rôle).
 */
public class RoleMenuActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        if (getSupportActionBar() != null) getSupportActionBar().hide();

        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_role_menu);

        // on récupère l'email passé par LoginActivity
        String email = getIntent().getStringExtra("email");
        User u = InMemoryUserStore.get().find(email);

        // on affiche le rôle
        TextView tv = findViewById(R.id.tvRole);
        tv.setText(u != null ? ("Logged as: " + u.role()) : "Unknown user");
    }
}
