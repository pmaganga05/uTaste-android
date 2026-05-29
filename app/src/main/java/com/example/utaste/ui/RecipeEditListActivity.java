package com.example.utaste.ui;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.utaste.R;
import com.example.utaste.data.RecipeRepository;
import com.example.utaste.model.Recipe;
import com.example.utaste.ui.chef.EditRecipeActivity;

import java.util.ArrayList;
import java.util.List;

public class RecipeEditListActivity extends AppCompatActivity {

    private static final String TAG = "RecipeEditListActivity";

    private ListView lvRecipes;
    private RecipeRepository repo;
    private List<Recipe> recipes = new ArrayList<>();
    private ArrayAdapter<String> adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        if (getSupportActionBar() != null) getSupportActionBar().hide();

        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_recipe_list_for_edit);

        lvRecipes = findViewById(R.id.lvRecipes);
        repo = new RecipeRepository(this);

        try {
            recipes = repo.getAllRecipes();
            Log.d(TAG, "recipes count = " + (recipes == null ? 0 : recipes.size()));
        } catch (Exception e) {
            Log.e(TAG, "load recipes failed", e);
            Toast.makeText(this, "Erreur de chargement des recettes", Toast.LENGTH_LONG).show();
            return;
        }

        if (recipes == null || recipes.isEmpty()) {
            Toast.makeText(this, "Aucune recette enregistrée", Toast.LENGTH_SHORT).show();
            return;
        }

        List<String> names = new ArrayList<>();
        for (Recipe r : recipes) {
            names.add((names.size() + 1) + " • " + r.getName()); // affiche aussi l'ID
        }

        adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, names);
        lvRecipes.setAdapter(adapter);

        lvRecipes.setOnItemClickListener((parent, view, position, id) -> {
            if (position < 0 || position >= recipes.size()) {
                Toast.makeText(this, "Recette invalide", Toast.LENGTH_SHORT).show();
                return;
            }

            Recipe selected = recipes.get(position);
            if (selected == null) {
                Toast.makeText(this, "Recette introuvable", Toast.LENGTH_SHORT).show();
                return;
            }

            int recipeId = selected.getId();
            Log.d(TAG, "click recipe id=" + recipeId + " name=" + selected.getName());

            if (recipeId <= 0) {
                Toast.makeText(this, "ID de recette invalide", Toast.LENGTH_SHORT).show();
                return;
            }

            try {
                Intent i = new Intent(this, EditRecipeActivity.class);
                i.putExtra("recipeId", recipeId); // CLÉ = "recipeId"
                startActivity(i);
            } catch (Exception e) {
                Log.e(TAG, "start EditRecipeActivity failed", e);
                Toast.makeText(this, "Impossible d’ouvrir l’édition", Toast.LENGTH_LONG).show();
            }
        });
    }
}
