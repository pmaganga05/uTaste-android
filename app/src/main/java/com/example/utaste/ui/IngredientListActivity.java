package com.example.utaste.ui;

import android.content.DialogInterface;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.utaste.R;
import com.example.utaste.data.IngredientRepository;
import com.example.utaste.data.RecipeRepository;
import com.example.utaste.model.Ingredient;
import com.example.utaste.model.Recipe;

import java.util.ArrayList;
import java.util.List;

public class IngredientListActivity extends AppCompatActivity {

    private RecyclerView rv;
    private IngredientAdapter adapter;
    private IngredientRepository ingredientRepo;
    private Recipe recipe;
    private int recipeId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_ingredient_list);

        rv = findViewById(R.id.rvIngredients);
        rv.setLayoutManager(new LinearLayoutManager(this));

        ingredientRepo = new IngredientRepository(this);
        RecipeRepository recipeRepo = new RecipeRepository(this);

        // récupérer l'id de la recette passée en paramètre
        recipeId = getIntent().getIntExtra("recipeId", -1);
        if (recipeId == -1) {
            Toast.makeText(this, "Recipe not found", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        recipe = recipeRepo.getRecipeById(recipeId);

        TextView tvTitle = findViewById(R.id.tvRecipeTitle);
        tvTitle.setText("Ingredients for: " + recipe.getName());

        adapter = new IngredientAdapter(new ArrayList<>(), new IngredientAdapter.OnIngredientAction() {
            @Override
            public void onEdit(Ingredient ing) {
                openEditDialog(ing);
            }

            @Override
            public void onDelete(Ingredient ing) {
                new AlertDialog.Builder(IngredientListActivity.this)
                        .setTitle("Delete Ingredient")
                        .setMessage("Remove this ingredient?")
                        .setPositiveButton("Delete", (DialogInterface d, int w) -> {
                            int n = ingredientRepo.deleteIngredient(ing.getId());
                            if (n > 0) {
                                Toast.makeText(IngredientListActivity.this, "Deleted", Toast.LENGTH_SHORT).show();
                                refreshData();
                            }
                        })
                        .setNegativeButton("Cancel", null)
                        .show();
            }
        });

        rv.setAdapter(adapter);

        refreshData();
    }

    private void refreshData() {
        List<Ingredient> list = ingredientRepo.findByRecipeId(recipeId);
        adapter.submit(list);
    }

    private void openEditDialog(Ingredient ing) {
        View dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_edit_quantity, null);
        EditText etQty = dialogView.findViewById(R.id.etNewQty);
        etQty.setText(String.valueOf(ing.getQuantity()));

        new AlertDialog.Builder(this)
                .setTitle("Edit Quantity")
                .setView(dialogView)
                .setPositiveButton("Save", (d, w) -> {
                    try {
                        double newQty = Double.parseDouble(etQty.getText().toString().trim());
                        if (newQty < 0 || newQty > 100) {
                            Toast.makeText(this, "Quantity must be between 0 and 100", Toast.LENGTH_SHORT).show();
                            return;
                        }
                        ing.setQuantity(newQty);
                        int n = ingredientRepo.updateIngredient(ing);
                        if (n > 0) {
                            Toast.makeText(this, "Updated", Toast.LENGTH_SHORT).show();
                            refreshData();
                        }
                    } catch (NumberFormatException e) {
                        Toast.makeText(this, "Invalid quantity", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }
}
