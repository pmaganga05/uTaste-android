package com.example.utaste.ui.waiter;

import android.content.Intent;
import android.os.Bundle;
import com.example.utaste.ui.seller.SalesReportActivity;

import androidx.appcompat.app.AppCompatActivity;

import com.example.utaste.R;
import com.example.utaste.ui.ChangePasswordActivity;
import com.example.utaste.ui.seller.SalesReportActivity;

public class WaiterHomeActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {

        if (getSupportActionBar() != null) getSupportActionBar().hide();

        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_waiter_home);

        // email courant envoye par l activite precedente
        final String currentEmail = getIntent().getStringExtra("email");

        // bouton changer mot de passe
        findViewById(R.id.btnChangePwd).setOnClickListener(v -> {
            Intent i = new Intent(this, ChangePasswordActivity.class);
            i.putExtra("email", currentEmail);
            startActivity(i);
        });

        // bouton enregistrer une vente
        findViewById(R.id.btnRecordSale).setOnClickListener(v -> {
            Intent i = new Intent(this, WaiterRecipeListActivity.class);
            startActivity(i);
        });

        // bouton afficher recettes et calories
        findViewById(R.id.btnSeeRecipesCalories).setOnClickListener(v -> {
            Intent i = new Intent(this, WaiterRecipesAndCaloriesActivity.class);
            startActivity(i);
        });

        // bouton pour voir le Sales Report
        findViewById(R.id.btnSalesReport).setOnClickListener(v -> {
            Intent i = new Intent(this, SalesReportActivity.class);
            startActivity(i);
        });

        // bouton logout
        findViewById(R.id.btnLogout).setOnClickListener(v -> finish());
    }
}
