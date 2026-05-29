package com.example.utaste.ui;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.utaste.R;
import com.example.utaste.data.RecipeRepository;
import com.example.utaste.model.Recipe;
import com.example.utaste.ui.adapters.RecipeAdapter;
import com.example.utaste.ui.chef.AddIngredientQRActivity;
import com.example.utaste.ui.chef.EditRecipeActivity;
import com.example.utaste.ui.chef.RecipeDetailActivity;

import java.util.List;

public class RecipeListActivity extends AppCompatActivity implements RecipeAdapter.OnRecipeAction {

    private RecipeRepository repo;
    private RecipeAdapter adapter;
    private String mode; // "view" | "edit" | "delete"

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        if (getSupportActionBar() != null) getSupportActionBar().hide();


        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_recipe_list);

        repo = new RecipeRepository(this);
        mode = getIntent().getStringExtra("mode");

        RecyclerView rv = findViewById(R.id.rvRecipes);
        rv.setLayoutManager(new LinearLayoutManager(this));

        List<Recipe> items = repo.getAllRecipes();
        adapter = new RecipeAdapter(items, this);
        rv.setAdapter(adapter);
    }

    @Override
    protected void onResume() {
        super.onResume();
        adapter.submit(repo.getAllRecipes());
    }

    // === Actions depuis les boutons de item_recipe ===
    @Override public void onEdit(Recipe r) {
        if (r == null) return;
        Intent i = new Intent(this, EditRecipeActivity.class);
        i.putExtra("recipeId", r.getId());
        startActivity(i);
    }


    @Override public void onDelete(Recipe r) {
        if (r == null) return;
        int rows = repo.deleteRecipe(r.getId());
        if (rows > 0) {
            Toast.makeText(this, "Recipe deleted", Toast.LENGTH_SHORT).show();
            adapter.submit(repo.getAllRecipes());
        } else {
            Toast.makeText(this, "Delete failed", Toast.LENGTH_SHORT).show();
        }
    }

    @Override public void onAddIngredient(Recipe r) {
        if (r == null) return;
        Intent i = new Intent(this, AddIngredientQRActivity.class);
        i.putExtra("recipeId", r.getId());
        startActivity(i);
    }

    @Override public void onEditIngredient(Recipe r) {
        if (r == null) return;
        // On centralise gestion ingrédients (edit qty / remove) dans RecipeDetailActivity
        Intent i = new Intent(this, RecipeDetailActivity.class);
        i.putExtra("recipeId", r.getId());
        startActivity(i);
    }

    @Override public void onRemoveIngredient(Recipe r) {
        if (r == null) return;
        Intent i = new Intent(this, RecipeDetailActivity.class);
        i.putExtra("recipeId", r.getId());
        startActivity(i);
    }
}
