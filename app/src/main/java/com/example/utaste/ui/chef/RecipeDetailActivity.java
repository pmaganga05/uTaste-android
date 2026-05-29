package com.example.utaste.ui.chef;

import android.os.Bundle;
import android.text.InputType;
import android.widget.*;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.example.utaste.R;
import com.example.utaste.data.IngredientRepository;
import com.example.utaste.data.RecipeRepository;
import com.example.utaste.model.Ingredient;
import com.example.utaste.model.Recipe;

import java.util.ArrayList;
import java.util.List;
import android.widget.Button;

import com.example.utaste.data.IngredientRepository;
import com.example.utaste.data.NutritionCalculator;
import com.example.utaste.model.Ingredient;
import com.example.utaste.model.RecipeNutritionSummary;


public class RecipeDetailActivity extends AppCompatActivity {

    private TextView tvTitle;
    private ListView lv;
    private RecipeRepository recipeRepo;
    private IngredientRepository ingRepo;
    private Recipe recipe;
    private List<Ingredient> data = new ArrayList<>();
    private ArrayAdapter<String> adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        if (getSupportActionBar() != null) getSupportActionBar().hide();

        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_recipe_detail);

        Button buttonShowNutrition = findViewById(R.id.button_show_nutrition);

        buttonShowNutrition.setOnClickListener(v -> {
            // recupere les ingredients pour cette recette
            List<Ingredient> ingredients = ingRepo.findByRecipeId(recipe.getId());

            // calcule le bilan nutrition pour la recette
            RecipeNutritionSummary summary =
                    NutritionCalculator.computeRecipeSummary(ingredients);

            // construit un message lisible pour utilisateur
            String message = "Total carbohydrates for this recipe: " + summary.totalCarbohydrates + " g\n"
                    + "Total fat for this recipe: " + summary.totalFat + " g\n"
                    + "Total proteins for this recipe: " + summary.totalProteins + " g\n"
                    + "Total fibers for this recipe: " + summary.totalFibers + " g\n"
                    + "Total salt for this recipe: " + summary.totalSalt + " g";

            new AlertDialog.Builder(this)
                    .setTitle("Nutrition summary for this recipe")
                    .setMessage(message)
                    .setPositiveButton("OK", null)
                    .show();
        });


        tvTitle = findViewById(R.id.tvRecipeTitle);
        lv = findViewById(R.id.lvIngredients);

        int recipeId = getIntent().getIntExtra("recipeId", -1);
        if (recipeId == -1) {
            Toast.makeText(this, "Missing recipe ID", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        try {
            recipeRepo = new RecipeRepository(this);
            ingRepo = new IngredientRepository(this);
            recipe = recipeRepo.getRecipeById(recipeId);
        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(this, "Error loading recipe", Toast.LENGTH_LONG).show();
            finish();
            return;
        }

        if (recipe == null) {
            Toast.makeText(this, "Recipe not found in database", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        tvTitle.setText("Ingredients for: " + recipe.getName());
        setupList();
        loadIngredients();
    }

    private void setupList() {
        adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1);
        lv.setAdapter(adapter);

        lv.setOnItemClickListener((p, v, pos, id) -> {
            if (pos < 0 || pos >= data.size()) return;
            Ingredient ing = data.get(pos);

            // gere le nom affiche pour liste
            String displayName = ing.getName();
            if (displayName == null || displayName.trim().isEmpty()) {
                displayName = ing.getQrCode() != null ? ing.getQrCode() : "Ingredient";
            }

            String[] opts = {"Edit quantity", "View nutrition details", "Remove ingredient"};

            new AlertDialog.Builder(this)
                    .setTitle(displayName)
                    .setItems(opts, (d, which) -> {
                        if (which == 0) {
                            editQuantity(ing);
                        } else if (which == 1) {
                            showNutritionDetails(ing);
                        } else if (which == 2) {
                            confirmRemove(ing);
                        }
                    })
                    .show();
        });
    }

    private void loadIngredients() {
        try {
            data = ingRepo.findByRecipeId(recipe.getId());
            adapter.clear();
            if (data == null || data.isEmpty()) {
                adapter.add("No ingredients yet.");
            } else {
                for (Ingredient ing : data) {
                    // choisit nom ou code pour affichage
                    String displayName = ing.getName();
                    if (displayName == null || displayName.trim().isEmpty()) {
                        displayName = ing.getQrCode() != null ? ing.getQrCode() : "Ingredient";
                    }

                    String label = displayName + " — " + ing.getQuantity() + "%";
                    adapter.add(label);
                }
            }
            adapter.notifyDataSetChanged();
        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(this, "Error loading ingredients", Toast.LENGTH_SHORT).show();
        }
    }

    // affiche detail nutrition pour un ingredient
    private void showNutritionDetails(Ingredient ing) {

        String displayName = ing.getName();
        if (displayName == null || displayName.trim().isEmpty()) {
            displayName = ing.getQrCode() != null ? ing.getQrCode() : "Ingredient";
        }

        String message =
                "Ingredient name: " + displayName + "\n" +
                        "Quantity for this recipe: " + ing.getQuantity() + " %\n\n" +
                        "Carbohydrates for 100g: " + ing.getCarbohydrates100g() + " g\n" +
                        "Fat for 100g: " + ing.getFat100g() + " g\n" +
                        "Proteins for 100g: " + ing.getProteins100g() + " g\n" +
                        "Fibers for 100g: " + ing.getFibers100g() + " g\n" +
                        "Salt for 100g: " + ing.getSalt100g() + " g";

        new AlertDialog.Builder(this)
                .setTitle("Nutrition details")
                .setMessage(message)
                .setPositiveButton("OK", null)
                .show();
    }

    private void editQuantity(Ingredient ing) {
        final EditText input = new EditText(this);
        input.setHint("Quantity (%)");
        input.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL);
        input.setText(String.valueOf(ing.getQuantity()));

        new AlertDialog.Builder(this)
                .setTitle("Edit Ingredient Quantity")
                .setView(input)
                .setPositiveButton("Save", (d, w) -> {
                    try {
                        double newQty = Double.parseDouble(input.getText().toString().trim());
                        ing.setQuantity(newQty);

                        int rows = ingRepo.updateIngredient(ing);
                        if (rows > 0) {
                            Toast.makeText(this, "Quantity updated!", Toast.LENGTH_SHORT).show();
                            loadIngredients();
                        } else {
                            Toast.makeText(this, "Update failed (no change)", Toast.LENGTH_SHORT).show();
                        }

                    } catch (NumberFormatException nfe) {
                        Toast.makeText(this, "Invalid number", Toast.LENGTH_SHORT).show();
                    } catch (Exception e) {
                        e.printStackTrace();
                        Toast.makeText(this, "Error updating ingredient", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void confirmRemove(Ingredient ing) {
        new AlertDialog.Builder(this)
                .setTitle("Remove Ingredient")
                .setMessage("Do you want to remove this ingredient?")
                .setPositiveButton("Yes", (d, w) -> {
                    try {
                        if (ing == null || ing.getId() <= 0) {
                            Toast.makeText(this, "Invalid ingredient", Toast.LENGTH_SHORT).show();
                            return;
                        }

                        int rows = ingRepo.deleteIngredient(ing.getId());
                        if (rows > 0) {
                            Toast.makeText(this, "Ingredient removed", Toast.LENGTH_SHORT).show();
                            loadIngredients();
                        } else {
                            Toast.makeText(this, "No ingredient deleted", Toast.LENGTH_SHORT).show();
                        }

                    } catch (Exception e) {
                        e.printStackTrace();
                        Toast.makeText(this, "Error deleting ingredient", Toast.LENGTH_LONG).show();
                    }
                })
                .setNegativeButton("No", null)
                .show();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadIngredients();
    }
}
