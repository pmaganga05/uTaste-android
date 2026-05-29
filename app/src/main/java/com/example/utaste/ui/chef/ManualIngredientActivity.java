package com.example.utaste.ui.chef;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.utaste.R;
import com.example.utaste.data.IngredientRepository;
import com.example.utaste.model.Ingredient;

// cette activite donne formulaire simple quand api ne trouve pas ingredient
public class ManualIngredientActivity extends AppCompatActivity {

    private int recipeId;
    private String qrCode;
    private IngredientRepository ingredientRepo;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_manual_ingredient);

        // recupere info recette et qr code
        recipeId = getIntent().getIntExtra("recipeId", -1);
        qrCode = getIntent().getStringExtra("qrCode");

        ingredientRepo = new IngredientRepository(this);

        EditText etName = findViewById(R.id.etIngredientName);
        EditText etQuantity = findViewById(R.id.etIngredientQuantity);
        Button btnSave = findViewById(R.id.btnSaveManualIngredient);
        Button btnCancel = findViewById(R.id.btnCancelManualIngredient);

        btnSave.setOnClickListener(v -> {
            // verifie et enregistre ingredient saisie
            String name = etName.getText().toString().trim();
            String qtyText = etQuantity.getText().toString().trim();

            if (name.isEmpty() || qtyText.isEmpty()) {
                Toast.makeText(
                        ManualIngredientActivity.this,
                        "Please enter ingredient name and quantity",
                        Toast.LENGTH_SHORT
                ).show();
                return;
            }

            try {
                double quantity = Double.parseDouble(qtyText);

                Ingredient ing = new Ingredient(recipeId, qrCode, quantity);
                ing.setName(name);
                // nutritions reste a zero ici car pas connu

                long id = ingredientRepo.addIngredient(ing);

                if (id != -1) {
                    Toast.makeText(
                            ManualIngredientActivity.this,
                            "Ingredient saved",
                            Toast.LENGTH_SHORT
                    ).show();
                    setResult(RESULT_OK);
                } else {
                    Toast.makeText(
                            ManualIngredientActivity.this,
                            "Error saving ingredient",
                            Toast.LENGTH_SHORT
                    ).show();
                    setResult(RESULT_CANCELED);
                }

                finish();

            } catch (NumberFormatException ex) {
                Toast.makeText(
                        ManualIngredientActivity.this,
                        "Invalid quantity value",
                        Toast.LENGTH_SHORT
                ).show();
            }
        });

        btnCancel.setOnClickListener(v -> {
            // utilisateur annule saisi
            setResult(RESULT_CANCELED);
            finish();
        });
    }
}
