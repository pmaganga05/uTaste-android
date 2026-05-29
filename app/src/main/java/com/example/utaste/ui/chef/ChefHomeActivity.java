package com.example.utaste.ui.chef;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;

import com.example.utaste.R;
import com.example.utaste.ui.ChangePasswordActivity;
import com.example.utaste.ui.RecipeEditListActivity;
import com.example.utaste.ui.RecipeFormActivity;
import com.example.utaste.ui.RecipeListActivity;

public class ChefHomeActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        if (getSupportActionBar() != null) getSupportActionBar().hide();

        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_chef_home);

        final String currentEmail = getIntent().getStringExtra("email");

        // 🔹 Boutons de gestion du compte
        findViewById(R.id.btnChangePwd).setOnClickListener(v -> {
            Intent i = new Intent(this, ChangePasswordActivity.class);
            i.putExtra("email", currentEmail);
            startActivity(i);
        });



        findViewById(R.id.btnLogout).setOnClickListener(v -> finish());

        // 🔹 Boutons fonctionnels du Chef
        Button btnViewRecipes = findViewById(R.id.btnViewRecipes);
        Button btnCreateRecipe = findViewById(R.id.btnCreateRecipe);
        Button btnEditRecipe = findViewById(R.id.btnEditRecipe);
        Button btnDeleteRecipe = findViewById(R.id.btnDeleteRecipe);

        //  View Recipes  ouvre la liste de toutes les recettes
        if (btnViewRecipes != null) {
            btnViewRecipes.setEnabled(true);
            btnViewRecipes.setOnClickListener(v -> {
                Intent i = new Intent(this, RecipeListActivity.class);
                i.putExtra("mode", "view");
                startActivity(i);
            });
        }

        //  Create Recipe  ouvre le formulaire de création
        if (btnCreateRecipe != null) {
            btnCreateRecipe.setEnabled(true);
            btnCreateRecipe.setOnClickListener(v -> {
                Intent i = new Intent(this, RecipeFormActivity.class);
                i.putExtra("mode", "create");
                startActivity(i);
            });
        }

        //  Edit Recipe  ouvre la nouvelle liste d’édition (toutes les recettes)
        if (btnEditRecipe != null) {
            btnEditRecipe.setEnabled(true);
            btnEditRecipe.setOnClickListener(v -> {
                startActivity(new Intent(this, com.example.utaste.ui.RecipeEditListActivity.class));
            });

        }

        //  Delete Recipe  ouvre la liste pour supprimer
        if (btnDeleteRecipe != null) {
            btnDeleteRecipe.setEnabled(true);
            btnDeleteRecipe.setOnClickListener(v -> {
                Intent i = new Intent(this, RecipeListActivity.class);
                i.putExtra("mode", "delete");
                startActivity(i);
            });
        }
    }
}
